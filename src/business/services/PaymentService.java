package business.services;

import business.models.Payment;
import data.dao.PaymentDAO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service for handling payment operations.
 * Implements UC-10: Process Fee Payment with payment gateway simulation.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class PaymentService {
    
    private final PaymentDAO paymentDAO;
    
    /**
     * Constructor
     */
    public PaymentService(PaymentDAO paymentDAO) {
        this.paymentDAO = paymentDAO;
    }
    
    /**
     * Processes a payment with payment gateway simulation (UC-10)
     * 
     * @param memberId the member ID
     * @param amount the payment amount
     * @param paymentMethod the payment method
     * @param description the payment description
     * @param cardNumber simulated card number for validation
     * @return the processed payment, or null if payment fails
     */
    public Payment processPayment(int memberId, BigDecimal amount, String paymentMethod, String description, String cardNumber) {
        try {
            // Validate inputs
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                return null;
            }
            
            // Create payment record
            Payment payment = new Payment(memberId, amount, paymentMethod);
            payment.setDescription(description);
            payment.setTransactionId("TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            
            // Simulate payment gateway processing
            boolean paymentSuccess = simulatePaymentGateway(payment, cardNumber);
            
            if (paymentSuccess) {
                payment.complete();
                payment = paymentDAO.create(payment);
            } else {
                payment.fail();
                payment = paymentDAO.create(payment);
            }
            
            return payment;
        } catch (Exception e) {
            System.err.println("Payment processing error: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Simulates payment gateway processing
     * 
     * @param payment the payment to process
     * @param cardNumber the card number to validate
     * @return true if payment succeeds, false otherwise
     */
    private boolean simulatePaymentGateway(Payment payment, String cardNumber) {
        try {
            // Simulate network delay
            Thread.sleep(100 + (int)(Math.random() * 200));
            
            // Negative test case: Card number starting with 4444 fails
            if (cardNumber != null && cardNumber.startsWith("4444")) {
                return false;
            }
            
            // Simulate payment success rate (95% success rate for other cards)
            return Math.random() < 0.95;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
    
    /**
     * Gets payment history for a member
     * 
     * @param memberId the member ID
     * @return list of payments
     */
    public java.util.List<Payment> getPaymentHistory(int memberId) {
        try {
            return paymentDAO.findByMemberId(memberId);
        } catch (Exception e) {
            System.err.println("Error getting payment history: " + e.getMessage());
            return java.util.List.of();
        }
    }
}
