package data.mssql;

import business.models.Invoice;
import data.dao.InvoiceDAO;
import data.db.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAOImpl implements InvoiceDAO {
    private final DatabaseConnection dbConnection;

    public InvoiceDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    @Override
    public Invoice create(Invoice invoice) throws SQLException {
        String sql = "INSERT INTO Invoice (MemberID, InvoiceDate, DueDate, TotalAmount, Status, Description, PaymentID) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, invoice.getMemberId());
            pstmt.setDate(2, Date.valueOf(invoice.getInvoiceDate()));
            pstmt.setDate(3, Date.valueOf(invoice.getDueDate()));
            pstmt.setBigDecimal(4, invoice.getTotalAmount());
            pstmt.setString(5, invoice.getStatus());
            pstmt.setString(6, invoice.getDescription());
            if (invoice.getPaymentId() == null) {
                pstmt.setNull(7, Types.INTEGER);
            } else {
                pstmt.setInt(7, invoice.getPaymentId());
            }
            pstmt.executeUpdate();
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    invoice.setInvoiceId(generatedKeys.getInt(1));
                }
            }
            return invoice;
        }
    }

    @Override
    public Invoice findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM Invoice WHERE InvoiceID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapResultSet(rs) : null;
            }
        }
    }

    @Override
    public List<Invoice> findAll() throws SQLException {
        return findBySql("SELECT * FROM Invoice ORDER BY InvoiceDate DESC");
    }

    @Override
    public Invoice update(Invoice invoice) throws SQLException {
        String sql = "UPDATE Invoice SET MemberID=?, InvoiceDate=?, DueDate=?, TotalAmount=?, Status=?, Description=?, PaymentID=? WHERE InvoiceID=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, invoice.getMemberId());
            pstmt.setDate(2, Date.valueOf(invoice.getInvoiceDate()));
            pstmt.setDate(3, Date.valueOf(invoice.getDueDate()));
            pstmt.setBigDecimal(4, invoice.getTotalAmount());
            pstmt.setString(5, invoice.getStatus());
            pstmt.setString(6, invoice.getDescription());
            if (invoice.getPaymentId() == null) {
                pstmt.setNull(7, Types.INTEGER);
            } else {
                pstmt.setInt(7, invoice.getPaymentId());
            }
            pstmt.setInt(8, invoice.getInvoiceId());
            pstmt.executeUpdate();
            return invoice;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM Invoice WHERE InvoiceID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean exists(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Invoice WHERE InvoiceID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Invoice";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    @Override
    public List<Invoice> findByMemberId(int memberId) throws SQLException {
        String sql = "SELECT * FROM Invoice WHERE MemberID = ? ORDER BY InvoiceDate DESC";
        List<Invoice> invoices = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    invoices.add(mapResultSet(rs));
                }
            }
        }
        return invoices;
    }

    @Override
    public List<Invoice> findByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM Invoice WHERE Status = ? ORDER BY InvoiceDate DESC";
        List<Invoice> invoices = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    invoices.add(mapResultSet(rs));
                }
            }
        }
        return invoices;
    }

    @Override
    public List<Invoice> findOverdueInvoices() throws SQLException {
        return findBySql("SELECT * FROM Invoice WHERE Status IN ('Unpaid','Overdue') AND DueDate < CAST(GETDATE() AS DATE)");
    }

    @Override
    public List<Invoice> findByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = "SELECT * FROM Invoice WHERE InvoiceDate BETWEEN ? AND ?";
        return findByDateParams(sql, startDate, endDate);
    }

    @Override
    public List<Invoice> findDueInRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = "SELECT * FROM Invoice WHERE DueDate BETWEEN ? AND ?";
        return findByDateParams(sql, startDate, endDate);
    }

    @Override
    public BigDecimal getTotalAmountByStatus(String status) throws SQLException {
        String sql = "SELECT COALESCE(SUM(TotalAmount), 0) FROM Invoice WHERE Status = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        }
    }

    @Override
    public int getInvoiceCountByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Invoice WHERE Status = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private List<Invoice> findBySql(String sql) throws SQLException {
        List<Invoice> invoices = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                invoices.add(mapResultSet(rs));
            }
        }
        return invoices;
    }

    private List<Invoice> findByDateParams(String sql, LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Invoice> invoices = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    invoices.add(mapResultSet(rs));
                }
            }
        }
        return invoices;
    }

    private Invoice mapResultSet(ResultSet rs) throws SQLException {
        return new Invoice(
            rs.getInt("InvoiceID"),
            rs.getInt("MemberID"),
            rs.getDate("InvoiceDate").toLocalDate(),
            rs.getDate("DueDate").toLocalDate(),
            rs.getBigDecimal("TotalAmount"),
            rs.getString("Status"),
            rs.getString("Description"),
            (Integer) rs.getObject("PaymentID")
        );
    }
}
