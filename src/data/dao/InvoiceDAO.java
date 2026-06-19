package data.dao;

import business.models.Invoice;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object for Invoice entities.
 * Handles database operations for invoice management.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public interface InvoiceDAO extends BaseDAO<Invoice, Integer> {
    
    /**
     * Finds invoices by member ID
     * 
     * @param memberId the member ID
     * @return list of invoices for the member
     * @throws SQLException if database error occurs
     */
    List<Invoice> findByMemberId(int memberId) throws SQLException;
    
    /**
     * Finds invoices by status
     * 
     * @param status the invoice status
     * @return list of invoices with the specified status
     * @throws SQLException if database error occurs
     */
    List<Invoice> findByStatus(String status) throws SQLException;
    
    /**
     * Finds overdue invoices
     * 
     * @return list of overdue invoices
     * @throws SQLException if database error occurs
     */
    List<Invoice> findOverdueInvoices() throws SQLException;
    
    /**
     * Finds invoices within a date range
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @return list of invoices within the date range
     * @throws SQLException if database error occurs
     */
    List<Invoice> findByDateRange(java.time.LocalDate startDate, java.time.LocalDate endDate) throws SQLException;
    
    /**
     * Finds invoices due within a date range
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @return list of invoices due within the date range
     * @throws SQLException if database error occurs
     */
    List<Invoice> findDueInRange(java.time.LocalDate startDate, java.time.LocalDate endDate) throws SQLException;
    
    /**
     * Gets total invoice amount by status
     * 
     * @param status the invoice status
     * @return total amount for invoices with the specified status
     * @throws SQLException if database error occurs
     */
    java.math.BigDecimal getTotalAmountByStatus(String status) throws SQLException;
    
    /**
     * Gets invoice count by status
     * 
     * @param status the invoice status
     * @return number of invoices with the specified status
     * @throws SQLException if database error occurs
     */
    int getInvoiceCountByStatus(String status) throws SQLException;
}
