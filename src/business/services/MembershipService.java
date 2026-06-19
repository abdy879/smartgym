package business.services;

import business.models.*;
import data.dao.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Service for handling membership operations.
 * Implements UC-01: Register New Membership with payment processing and tier selection.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class MembershipService {
    
    private final MemberDAO memberDAO;
    private final MembershipTierDAO tierDAO;
    private final MembershipDAO membershipDAO;
    private final PaymentService paymentService;
    private final InvoiceService invoiceService;
    
    /**
     * Constructor
     */
    public MembershipService(MemberDAO memberDAO, MembershipTierDAO tierDAO, 
                        MembershipDAO membershipDAO, PaymentService paymentService, 
                        InvoiceService invoiceService) {
        this.memberDAO = memberDAO;
        this.tierDAO = tierDAO;
        this.membershipDAO = membershipDAO;
        this.paymentService = paymentService;
        this.invoiceService = invoiceService;
    }
    
    /**
     * Registers a new membership for a member (UC-01) with support for partial initial payment.
     * 
     * @param member the member
     * @param tierId the membership tier ID
     * @param durationMonths the duration in months
     * @param paymentMethod the payment method
     * @param initialPayment the amount paid upfront
     * @return the created membership, or null if registration fails
     */
    public Membership registerNewMembership(Member member, int tierId, int durationMonths, String paymentMethod, BigDecimal initialPayment) {
        try {
            // Validate member data
            if (member == null || !member.validate()) {
                return null;
            }
            
            // Get membership tier
            MembershipTier tier = tierDAO.findById(tierId);
            if (tier == null) {
                return null;
            }
            
            // Create member if not exists
            if (member.getMemberId() == 0) {
                member = memberDAO.create(member);
                if (member == null) {
                    return null;
                }
            }
            
            // Calculate membership dates
            LocalDate startDate = LocalDate.now();
            LocalDate endDate = startDate.plusMonths(durationMonths);
            
            // Create membership
            Membership membership = new Membership(member.getMemberId(), tierId, startDate, endDate);
            membership.setAutoRenew(durationMonths >= 12); // Auto-renew for yearly memberships
            
            membership = membershipDAO.create(membership);
            if (membership == null) {
                return null;
            }
            
            // Calculate total cost
            BigDecimal totalCost = tier.getMonthlyFee().multiply(new BigDecimal(durationMonths));
            
            // Ensure initial payment doesn't exceed total cost
            if (initialPayment.compareTo(totalCost) > 0) {
                initialPayment = totalCost;
            }

            // Process payment for the initial amount if > 0
            Payment payment = null;
            if (initialPayment.compareTo(BigDecimal.ZERO) > 0) {
                payment = paymentService.processPayment(
                    member.getMemberId(), 
                    initialPayment, 
                    paymentMethod, 
                    "Initial Membership Payment - " + tier.getTierName(),
                    "1234-5678-9012-3456" // Dummy card
                );
            }
            
            // Create invoice for total cost
            Invoice invoice = new Invoice(
                member.getMemberId(), 
                totalCost, 
                "Membership Registration Fee - " + tier.getTierName() + " (" + durationMonths + " months)"
            );

            if (payment != null) {
                // If initial payment covers everything, mark as paid
                if (initialPayment.compareTo(totalCost) >= 0) {
                    invoice.setPaymentId(payment.getPaymentId());
                    invoice.setStatus("Paid");
                } else {
                    // Partial payment - we still link it but status remains unpaid
                    // Wait, usually an invoice is either Paid or Unpaid.
                    // For partial, we should create a payment record and link it, but status remains unpaid if balance exists.
                    // However, our Invoice model might not support partial payments easily.
                    // Let's create an invoice for the FULL amount and link the payment if it exists.
                    invoice.setPaymentId(payment.getPaymentId());
                    invoice.setStatus("Unpaid");
                }
            } else {
                invoice.setStatus("Unpaid");
            }
            
            invoice = invoiceService.createInvoice(invoice);
            
            // Set associated objects
            membership.setTier(tier);
            membership.setMember(member);
            
            return membership;
        } catch (Exception e) {
            System.err.println("Membership registration error: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Renews an existing membership
     * 
     * @param membershipId the membership ID
     * @param durationMonths the renewal duration
     * @param paymentMethod the payment method
     * @return the renewed membership, or null if renewal fails
     */
    public Membership renewMembership(int membershipId, int durationMonths, String paymentMethod) {
        try {
            // Get existing membership
            Membership membership = membershipDAO.findById(membershipId);
            if (membership == null) {
                return null;
            }
            
            // Get membership tier
            MembershipTier tier = tierDAO.findById(membership.getTierId());
            if (tier == null) {
                return null;
            }
            
            // Extend membership dates
            LocalDate newEndDate = membership.getEndDate().plusMonths(durationMonths);
            membership.setEndDate(newEndDate);
            
            // Update membership
            membership = membershipDAO.update(membership);
            if (membership == null) {
                return null;
            }
            
            // Process renewal payment
            BigDecimal renewalCost = tier.getMonthlyFee().multiply(new BigDecimal(durationMonths));
            Payment payment = paymentService.processPayment(
                membership.getMemberId(), 
                renewalCost, 
                paymentMethod, 
                "Membership Renewal - " + tier.getTierName() + " (" + durationMonths + " months)",
                "1234-5678-9012-3456" // Dummy card for renewal
            );
            
            if (payment != null) {
                // Create renewal invoice
                Invoice invoice = new Invoice(
                    membership.getMemberId(), 
                    renewalCost, 
                    "Membership Renewal - " + tier.getTierName() + " (" + durationMonths + " months)"
                );
                invoice.setPaymentId(payment.getPaymentId());
                invoiceService.createInvoice(invoice);
            }
            
            return membership;
        } catch (Exception e) {
            System.err.println("Membership renewal error: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Cancels a membership (UC-15)
     * 
     * @param membershipId the membership ID
     * @param reason the cancellation reason
     * @return true if cancelled successfully, false otherwise
     */
    public boolean cancelMembership(int membershipId, String reason) {
        try {
            // Get membership
            Membership membership = membershipDAO.findById(membershipId);
            if (membership == null) {
                return false;
            }
            
            // Cancel membership
            membership.cancelMembership();
            membership = membershipDAO.update(membership);
            
            if (membership != null) {
                // Create final invoice for any outstanding fees
                createFinalInvoice(membership, reason);
                return true;
            }
            
            return false;
        } catch (Exception e) {
            System.err.println("Membership cancellation error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Gets all available membership tiers
     * 
     * @return list of membership tiers
     */
    public List<MembershipTier> getAvailableTiers() {
        try {
            return tierDAO.findAll();
        } catch (Exception e) {
            System.err.println("Error getting membership tiers: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Gets active memberships for a member
     * 
     * @param memberId the member ID
     * @return list of active memberships
     */
    public List<Membership> getActiveMembershipsForMember(int memberId) {
        try {
            return membershipDAO.findByMemberId(memberId).stream()
                .filter(Membership::isActive)
                .toList();
        } catch (Exception e) {
            System.err.println("Error getting active memberships: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Creates a final invoice for cancelled membership
     */
    private void createFinalInvoice(Membership membership, String reason) {
        try {
            // Calculate any prorated fees or cancellation charges
            BigDecimal finalAmount = BigDecimal.ZERO; // Simplified - could add cancellation fees
            
            if (finalAmount.compareTo(BigDecimal.ZERO) > 0) {
                Invoice finalInvoice = new Invoice(
                    membership.getMemberId(),
                    finalAmount,
                    "Membership Cancellation Fee - " + reason
                );
                invoiceService.createInvoice(finalInvoice);
            }
        } catch (Exception e) {
            System.err.println("Error creating final invoice: " + e.getMessage());
        }
    }

    /**
     * Gets all memberships for a member
     */
    public List<Membership> getMemberMemberships(int memberId) {
        try {
            return membershipDAO.findByMemberId(memberId);
        } catch (Exception e) {
            System.err.println("Error getting memberships: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Gets a membership tier by ID
     */
    public MembershipTier getTierById(int tierId) {
        try {
            return tierDAO.findById(tierId);
        } catch (Exception e) {
            System.err.println("Error getting tier: " + e.getMessage());
            return null;
        }
    }
}
