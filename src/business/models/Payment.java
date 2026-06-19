package business.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a payment in the MuscleForge system.
 * Tracks payment transactions for memberships and services.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class Payment {
    private int paymentId;
    private int memberId;
    private BigDecimal amount;
    private LocalDateTime paymentDate;
    private String paymentMethod;
    private String paymentStatus;
    private String transactionId;
    private String description;
    
    // Associated object
    private Member member;

    /**
     * Default constructor
     */
    public Payment() {
        this.paymentDate = LocalDateTime.now();
        this.paymentStatus = "Pending";
        this.paymentMethod = "CreditCard";
    }

    /**
     * Constructor with essential fields
     * 
     * @param memberId the member ID
     * @param amount the payment amount
     * @param paymentMethod the payment method
     */
    public Payment(int memberId, BigDecimal amount, String paymentMethod) {
        this();
        this.memberId = memberId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
    }

    /**
     * Full constructor
     * 
     * @param paymentId the payment ID
     * @param memberId the member ID
     * @param amount the payment amount
     * @param paymentDate the payment date
     * @param paymentMethod the payment method
     * @param paymentStatus the payment status
     * @param transactionId the transaction ID
     * @param description the payment description
     */
    public Payment(int paymentId, int memberId, BigDecimal amount, LocalDateTime paymentDate, 
                   String paymentMethod, String paymentStatus, String transactionId, String description) {
        this.paymentId = paymentId;
        this.memberId = memberId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.transactionId = transactionId;
        this.description = description;
    }

    // Getters and Setters
    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    /**
     * Checks if the payment is completed successfully
     * 
     * @return true if completed, false otherwise
     */
    public boolean isCompleted() {
        return "Completed".equals(paymentStatus);
    }

    /**
     * Checks if the payment is pending
     * 
     * @return true if pending, false otherwise
     */
    public boolean isPending() {
        return "Pending".equals(paymentStatus);
    }

    /**
     * Checks if the payment failed
     * 
     * @return true if failed, false otherwise
     */
    public boolean isFailed() {
        return "Failed".equals(paymentStatus);
    }

    /**
     * Checks if the payment is refunded
     * 
     * @return true if refunded, false otherwise
     */
    public boolean isRefunded() {
        return "Refunded".equals(paymentStatus);
    }

    /**
     * Marks the payment as completed
     */
    public void complete() {
        this.paymentStatus = "Completed";
        this.paymentDate = LocalDateTime.now();
    }

    /**
     * Marks the payment as failed
     */
    public void fail() {
        this.paymentStatus = "Failed";
    }

    /**
     * Marks the payment as refunded
     */
    public void refund() {
        this.paymentStatus = "Refunded";
    }

    /**
     * Generates a unique transaction ID
     * 
     * @return a unique transaction ID
     */
    public String generateTransactionId() {
        if (transactionId == null || transactionId.trim().isEmpty()) {
            this.transactionId = "TXN" + System.currentTimeMillis();
        }
        return transactionId;
    }

    /**
     * Validates the payment data
     * 
     * @return true if valid, false otherwise
     */
    public boolean validate() {
        return memberId > 0 &&
               amount != null && amount.compareTo(BigDecimal.ZERO) > 0 &&
               paymentMethod != null && (
                   paymentMethod.equals("Cash") ||
                   paymentMethod.equals("CreditCard") ||
                   paymentMethod.equals("DebitCard") ||
                   paymentMethod.equals("BankTransfer")
               ) &&
               paymentStatus != null && (
                   paymentStatus.equals("Pending") ||
                   paymentStatus.equals("Completed") ||
                   paymentStatus.equals("Failed") ||
                   paymentStatus.equals("Refunded")
               );
    }

    @Override
    public String toString() {
        return "Payment{" +
                "paymentId=" + paymentId +
                ", memberId=" + memberId +
                ", amount=" + amount +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", paymentStatus='" + paymentStatus + '\'' +
                ", transactionId='" + transactionId + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Payment payment = (Payment) o;
        return paymentId == payment.paymentId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(paymentId);
    }
}
