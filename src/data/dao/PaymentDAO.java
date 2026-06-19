package data.dao;

import business.models.Payment;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object for Payment entities.
 * Handles database operations for payment management.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public interface PaymentDAO extends BaseDAO<Payment, Integer> {
    
    /**
     * Finds payments by member ID
     * 
     * @param memberId the member ID
     * @return list of payments for the member
     * @throws SQLException if database error occurs
     */
    List<Payment> findByMemberId(int memberId) throws SQLException;
    
    /**
     * Finds payments by status
     * 
     * @param status the payment status
     * @return list of payments with the specified status
     * @throws SQLException if database error occurs
     */
    List<Payment> findByStatus(String status) throws SQLException;
    
    /**
     * Finds payments by payment method
     * 
     * @param paymentMethod the payment method
     * @return list of payments using the specified method
     * @throws SQLException if database error occurs
     */
    List<Payment> findByPaymentMethod(String paymentMethod) throws SQLException;
    
    /**
     * Finds payments within a date range
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @return list of payments within the date range
     * @throws SQLException if database error occurs
     */
    List<Payment> findByDateRange(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate) throws SQLException;
    
    /**
     * Finds payments by transaction ID
     * 
     * @param transactionId the transaction ID
     * @return the payment if found, null otherwise
     * @throws SQLException if database error occurs
     */
    Payment findByTransactionId(String transactionId) throws SQLException;
    
    /**
     * Gets total payments amount for a member
     * 
     * @param memberId the member ID
     * @return total amount paid by the member
     * @throws SQLException if database error occurs
     */
    java.math.BigDecimal getTotalPaymentsForMember(int memberId) throws SQLException;
    
    /**
     * Gets total payments amount by status
     * 
     * @param status the payment status
     * @return total amount for payments with the specified status
     * @throws SQLException if database error occurs
     */
    java.math.BigDecimal getTotalPaymentsByStatus(String status) throws SQLException;
    
    /**
     * Gets total payments amount by payment method
     * 
     * @param paymentMethod the payment method
     * @return total amount for payments using the specified method
     * @throws SQLException if database error occurs
     */
    java.math.BigDecimal getTotalPaymentsByMethod(String paymentMethod) throws SQLException;
    
    /**
     * Gets total payments amount within date range
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @return total amount for payments within the date range
     * @throws SQLException if database error occurs
     */
    java.math.BigDecimal getTotalPaymentsInDateRange(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate) throws SQLException;
    
    /**
     * Updates payment status
     * 
     * @param paymentId the payment ID
     * @param status the new status
     * @return true if updated, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean updatePaymentStatus(int paymentId, String status) throws SQLException;
    
    /**
     * Gets payment count by status
     * 
     * @param status the payment status
     * @return number of payments with the specified status
     * @throws SQLException if database error occurs
     */
    int getPaymentCountByStatus(String status) throws SQLException;
    
    /**
     * Gets payment count by payment method
     * 
     * @param paymentMethod the payment method
     * @return number of payments using the specified method
     * @throws SQLException if database error occurs
     */
    int getPaymentCountByMethod(String paymentMethod) throws SQLException;
}
