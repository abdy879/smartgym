package business.models;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents an invoice in the MuscleForge system.
 * Tracks billing information for members.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class Invoice {
    private int invoiceId;
    private int memberId;
    private LocalDate invoiceDate;
    private LocalDate dueDate;
    private BigDecimal totalAmount;
    private String status;
    private String description;
    private Integer paymentId;
    
    // Associated objects
    private Member member;
    private Payment payment;

    /**
     * Default constructor
     */
    public Invoice() {
        this.invoiceDate = LocalDate.now();
        this.dueDate = LocalDate.now().plusDays(15);
        this.status = "Unpaid";
    }

    /**
     * Constructor with essential fields
     * 
     * @param memberId the member ID
     * @param totalAmount the total amount due
     * @param description the invoice description
     */
    public Invoice(int memberId, BigDecimal totalAmount, String description) {
        this();
        this.memberId = memberId;
        this.totalAmount = totalAmount;
        this.description = description;
    }

    /**
     * Full constructor
     * 
     * @param invoiceId the invoice ID
     * @param memberId the member ID
     * @param invoiceDate the invoice date
     * @param dueDate the due date
     * @param totalAmount the total amount
     * @param status the invoice status
     * @param description the description
     * @param paymentId the associated payment ID
     */
    public Invoice(int invoiceId, int memberId, LocalDate invoiceDate, LocalDate dueDate, 
                   BigDecimal totalAmount, String status, String description, Integer paymentId) {
        this.invoiceId = invoiceId;
        this.memberId = memberId;
        this.invoiceDate = invoiceDate;
        this.dueDate = dueDate;
        this.totalAmount = totalAmount;
        this.status = status;
        this.description = description;
        this.paymentId = paymentId;
    }

    // Getters and Setters
    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Integer paymentId) {
        this.paymentId = paymentId;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    /**
     * Checks if the invoice is paid
     * 
     * @return true if paid, false otherwise
     */
    public boolean isPaid() {
        return "Paid".equals(status);
    }

    /**
     * Checks if the invoice is unpaid
     * 
     * @return true if unpaid, false otherwise
     */
    public boolean isUnpaid() {
        return "Unpaid".equals(status);
    }

    /**
     * Checks if the invoice is overdue
     * 
     * @return true if overdue, false otherwise
     */
    public boolean isOverdue() {
        return "Unpaid".equals(status) && LocalDate.now().isAfter(dueDate);
    }

    /**
     * Checks if the invoice is cancelled
     * 
     * @return true if cancelled, false otherwise
     */
    public boolean isCancelled() {
        return "Cancelled".equals(status);
    }

    /**
     * Marks the invoice as paid
     * 
     * @param paymentId the payment ID that settled this invoice
     */
    public void markAsPaid(Integer paymentId) {
        this.status = "Paid";
        this.paymentId = paymentId;
    }

    /**
     * Marks the invoice as overdue
     */
    public void markAsOverdue() {
        if ("Unpaid".equals(status)) {
            this.status = "Overdue";
        }
    }

    /**
     * Cancels the invoice
     */
    public void cancel() {
        this.status = "Cancelled";
    }

    /**
     * Gets the number of days until the due date
     * 
     * @return days until due, or negative if overdue
     */
    public long getDaysUntilDue() {
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
    }

    /**
     * Gets the number of days overdue
     * 
     * @return days overdue, or 0 if not overdue
     */
    public long getDaysOverdue() {
        if (!isOverdue()) return 0;
        return Math.abs(getDaysUntilDue());
    }

    /**
     * Validates the invoice data
     * 
     * @return true if valid, false otherwise
     */
    public boolean validate() {
        return memberId > 0 &&
               invoiceDate != null &&
               dueDate != null &&
               !dueDate.isBefore(invoiceDate) &&
               totalAmount != null && totalAmount.compareTo(BigDecimal.ZERO) > 0 &&
               status != null && (
                   status.equals("Paid") ||
                   status.equals("Unpaid") ||
                   status.equals("Overdue") ||
                   status.equals("Cancelled")
               );
    }

    @Override
    public String toString() {
        return "Invoice{" +
                "invoiceId=" + invoiceId +
                ", memberId=" + memberId +
                ", totalAmount=" + totalAmount +
                ", dueDate=" + dueDate +
                ", status='" + status + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Invoice invoice = (Invoice) o;
        return invoiceId == invoice.invoiceId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(invoiceId);
    }
}
