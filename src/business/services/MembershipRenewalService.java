package business.services;

import business.models.Invoice;
import business.models.Membership;
import business.models.MembershipTier;
import business.models.Payment;
import data.dao.MembershipDAO;
import data.dao.MembershipTierDAO;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * UC-04: Process membership renewal with alert, payment, expiry extension and receipt generation.
 */
public class MembershipRenewalService {
    private final MembershipDAO membershipDAO;
    private final MembershipTierDAO tierDAO;
    private final PaymentService paymentService;
    private final InvoiceService invoiceService;

    public MembershipRenewalService(MembershipDAO membershipDAO, MembershipTierDAO tierDAO, PaymentService paymentService, InvoiceService invoiceService) {
        this.membershipDAO = membershipDAO;
        this.tierDAO = tierDAO;
        this.paymentService = paymentService;
        this.invoiceService = invoiceService;
    }

    public RenewalResult processRenewal(int membershipId, int months, String paymentMethod) {
        try {
            Membership membership = membershipDAO.findById(membershipId);
            if (membership == null || months <= 0) {
                return RenewalResult.failed("Invalid membership or duration.");
            }

            MembershipTier tier = tierDAO.findById(membership.getTierId());
            if (tier == null) {
                return RenewalResult.failed("Membership tier was not found.");
            }

            LocalDate oldEndDate = membership.getEndDate();
            BigDecimal renewalFee = tier.getMonthlyFee().multiply(BigDecimal.valueOf(months));
            Payment payment = paymentService.processPayment(membership.getMemberId(), renewalFee, paymentMethod, "Membership renewal", "1234-5678-9012-3456");
            if (payment == null || !"Completed".equals(payment.getPaymentStatus())) {
                return RenewalResult.failed("Renewal payment failed.");
            }

            LocalDate baseDate = oldEndDate.isAfter(LocalDate.now()) ? oldEndDate : LocalDate.now();
            membership.setEndDate(baseDate.plusMonths(months));
            membership.setStatus("Active");
            membershipDAO.update(membership);

            Invoice receipt = new Invoice(membership.getMemberId(), renewalFee, "Membership renewal receipt");
            receipt.setStatus("Paid");
            receipt.setPaymentId(payment.getPaymentId());
            invoiceService.createInvoice(receipt);

            String receiptText = "Renewal receipt: membership " + membershipId + ", old expiry " + oldEndDate +
                ", new expiry " + membership.getEndDate() + ", amount $" + renewalFee;
            return RenewalResult.success(receiptText, membership);
        } catch (Exception e) {
            return RenewalResult.failed("Renewal error: " + e.getMessage());
        }
    }

    public String buildRenewalAlert(Membership membership) {
        return "Membership " + membership.getMembershipId() + " is expiring on " + membership.getEndDate() + ". Please renew to avoid service interruption.";
    }

    public record RenewalResult(boolean ok, String message, Membership membership) {
        public static RenewalResult failed(String message) {
            return new RenewalResult(false, message, null);
        }

        public static RenewalResult success(String message, Membership membership) {
            return new RenewalResult(true, message, membership);
        }
    }
}
