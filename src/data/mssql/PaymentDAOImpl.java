package data.mssql;

import business.models.Payment;
import data.dao.PaymentDAO;
import data.db.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Microsoft SQL Server implementation of PaymentDAO.
 * Handles database operations for payment entities.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class PaymentDAOImpl implements PaymentDAO {
    
    private final DatabaseConnection dbConnection;
    
    /**
     * Constructor
     */
    public PaymentDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public Payment create(Payment payment) throws SQLException {
        String sql = "INSERT INTO Payment (MemberID, Amount, PaymentDate, PaymentMethod, " +
                     "PaymentStatus, TransactionID, Description) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, payment.getMemberId());
            pstmt.setBigDecimal(2, payment.getAmount());
            pstmt.setTimestamp(3, Timestamp.valueOf(payment.getPaymentDate()));
            pstmt.setString(4, payment.getPaymentMethod());
            pstmt.setString(5, payment.getPaymentStatus());
            pstmt.setString(6, payment.getTransactionId());
            pstmt.setString(7, payment.getDescription());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating payment failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    payment.setPaymentId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating payment failed, no ID obtained.");
                }
            }
            
            return payment;
        }
    }
    
    @Override
    public Payment findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM Payment WHERE PaymentID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPayment(rs);
                }
            }
        }
        
        return null;
    }
    
    @Override
    public List<Payment> findAll() throws SQLException {
        String sql = "SELECT * FROM Payment ORDER BY PaymentDate DESC";
        List<Payment> payments = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
        }
        
        return payments;
    }
    
    @Override
    public Payment update(Payment payment) throws SQLException {
        String sql = "UPDATE Payment SET MemberID = ?, Amount = ?, PaymentDate = ?, " +
                     "PaymentMethod = ?, PaymentStatus = ?, TransactionID = ?, Description = ? " +
                     "WHERE PaymentID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, payment.getMemberId());
            pstmt.setBigDecimal(2, payment.getAmount());
            pstmt.setTimestamp(3, Timestamp.valueOf(payment.getPaymentDate()));
            pstmt.setString(4, payment.getPaymentMethod());
            pstmt.setString(5, payment.getPaymentStatus());
            pstmt.setString(6, payment.getTransactionId());
            pstmt.setString(7, payment.getDescription());
            pstmt.setInt(8, payment.getPaymentId());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Updating payment failed, no rows affected.");
            }
            
            return payment;
        }
    }
    
    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM Payment WHERE PaymentID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    @Override
    public boolean exists(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Payment WHERE PaymentID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
    
    @Override
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Payment";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        
        return 0;
    }
    
    @Override
    public List<Payment> findByMemberId(int memberId) throws SQLException {
        String sql = "SELECT * FROM Payment WHERE MemberID = ? ORDER BY PaymentDate DESC";
        List<Payment> payments = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, memberId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapResultSetToPayment(rs));
                }
            }
        }
        
        return payments;
    }
    
    @Override
    public List<Payment> findByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM Payment WHERE PaymentStatus = ? ORDER BY PaymentDate DESC";
        List<Payment> payments = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapResultSetToPayment(rs));
                }
            }
        }
        
        return payments;
    }
    
    @Override
    public List<Payment> findByPaymentMethod(String paymentMethod) throws SQLException {
        String sql = "SELECT * FROM Payment WHERE PaymentMethod = ? ORDER BY PaymentDate DESC";
        List<Payment> payments = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, paymentMethod);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapResultSetToPayment(rs));
                }
            }
        }
        
        return payments;
    }
    
    @Override
    public List<Payment> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) throws SQLException {
        String sql = "SELECT * FROM Payment WHERE PaymentDate BETWEEN ? AND ? " +
                     "ORDER BY PaymentDate DESC";
        List<Payment> payments = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setTimestamp(1, Timestamp.valueOf(startDate));
            pstmt.setTimestamp(2, Timestamp.valueOf(endDate));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapResultSetToPayment(rs));
                }
            }
        }
        
        return payments;
    }
    
    @Override
    public Payment findByTransactionId(String transactionId) throws SQLException {
        String sql = "SELECT * FROM Payment WHERE TransactionID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, transactionId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPayment(rs);
                }
            }
        }
        
        return null;
    }
    
    @Override
    public BigDecimal getTotalPaymentsForMember(int memberId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(Amount), 0) FROM Payment " +
                     "WHERE MemberID = ? AND PaymentStatus = 'Completed'";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, memberId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        }
        
        return BigDecimal.ZERO;
    }
    
    @Override
    public BigDecimal getTotalPaymentsByStatus(String status) throws SQLException {
        String sql = "SELECT COALESCE(SUM(Amount), 0) FROM Payment WHERE PaymentStatus = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        }
        
        return BigDecimal.ZERO;
    }
    
    @Override
    public BigDecimal getTotalPaymentsByMethod(String paymentMethod) throws SQLException {
        String sql = "SELECT COALESCE(SUM(Amount), 0) FROM Payment " +
                     "WHERE PaymentMethod = ? AND PaymentStatus = 'Completed'";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, paymentMethod);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        }
        
        return BigDecimal.ZERO;
    }
    
    @Override
    public BigDecimal getTotalPaymentsInDateRange(LocalDateTime startDate, LocalDateTime endDate) throws SQLException {
        String sql = "SELECT COALESCE(SUM(Amount), 0) FROM Payment " +
                     "WHERE PaymentDate BETWEEN ? AND ? AND PaymentStatus = 'Completed'";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setTimestamp(1, Timestamp.valueOf(startDate));
            pstmt.setTimestamp(2, Timestamp.valueOf(endDate));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        }
        
        return BigDecimal.ZERO;
    }
    
    @Override
    public boolean updatePaymentStatus(int paymentId, String status) throws SQLException {
        String sql = "UPDATE Payment SET PaymentStatus = ? WHERE PaymentID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, paymentId);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    @Override
    public int getPaymentCountByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Payment WHERE PaymentStatus = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return 0;
    }
    
    @Override
    public int getPaymentCountByMethod(String paymentMethod) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Payment WHERE PaymentMethod = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, paymentMethod);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return 0;
    }
    
    /**
     * Maps a ResultSet to a Payment object
     * 
     * @param rs ResultSet
     * @return Payment object
     * @throws SQLException if database error occurs
     */
    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setPaymentId(rs.getInt("PaymentID"));
        payment.setMemberId(rs.getInt("MemberID"));
        payment.setAmount(rs.getBigDecimal("Amount"));
        
        Timestamp paymentDate = rs.getTimestamp("PaymentDate");
        if (paymentDate != null) {
            payment.setPaymentDate(paymentDate.toLocalDateTime());
        }
        
        payment.setPaymentMethod(rs.getString("PaymentMethod"));
        payment.setPaymentStatus(rs.getString("PaymentStatus"));
        payment.setTransactionId(rs.getString("TransactionID"));
        payment.setDescription(rs.getString("Description"));
        
        return payment;
    }
}
