package data.mssql;

import business.models.ProgressRecord;
import data.dao.ProgressRecordDAO;
import data.db.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProgressRecordDAOImpl implements ProgressRecordDAO {
    private final DatabaseConnection dbConnection;

    public ProgressRecordDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    @Override
    public ProgressRecord create(ProgressRecord record) throws SQLException {
        String sql = "INSERT INTO ProgressRecord (MemberID, RecordDate, Weight, BodyFatPercentage, MuscleMass, Measurements, Notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, record.getMemberId());
            pstmt.setDate(2, Date.valueOf(record.getRecordDate()));
            pstmt.setBigDecimal(3, record.getWeight());
            pstmt.setBigDecimal(4, record.getBodyFatPercentage());
            pstmt.setBigDecimal(5, record.getMuscleMass());
            pstmt.setString(6, record.getMeasurements());
            pstmt.setString(7, record.getNotes());
            pstmt.executeUpdate();
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    record.setRecordId(generatedKeys.getInt(1));
                }
            }
            return record;
        }
    }

    @Override
    public ProgressRecord findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM ProgressRecord WHERE RecordID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapResultSet(rs) : null;
            }
        }
    }

    @Override
    public List<ProgressRecord> findAll() throws SQLException {
        return findBySql("SELECT * FROM ProgressRecord ORDER BY RecordDate DESC");
    }

    @Override
    public ProgressRecord update(ProgressRecord record) throws SQLException {
        String sql = "UPDATE ProgressRecord SET MemberID=?, RecordDate=?, Weight=?, BodyFatPercentage=?, MuscleMass=?, Measurements=?, Notes=? WHERE RecordID=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, record.getMemberId());
            pstmt.setDate(2, Date.valueOf(record.getRecordDate()));
            pstmt.setBigDecimal(3, record.getWeight());
            pstmt.setBigDecimal(4, record.getBodyFatPercentage());
            pstmt.setBigDecimal(5, record.getMuscleMass());
            pstmt.setString(6, record.getMeasurements());
            pstmt.setString(7, record.getNotes());
            pstmt.setInt(8, record.getRecordId());
            pstmt.executeUpdate();
            return record;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM ProgressRecord WHERE RecordID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean exists(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ProgressRecord WHERE RecordID = ?";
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
        String sql = "SELECT COUNT(*) FROM ProgressRecord";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    @Override
    public List<ProgressRecord> findByMemberIdOrderByDate(int memberId) throws SQLException {
        String sql = "SELECT * FROM ProgressRecord WHERE MemberID = ? ORDER BY RecordDate DESC";
        List<ProgressRecord> records = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSet(rs));
                }
            }
        }
        return records;
    }

    @Override
    public List<ProgressRecord> findByMemberIdAndDateRange(int memberId, LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = "SELECT * FROM ProgressRecord WHERE MemberID = ? AND RecordDate BETWEEN ? AND ? ORDER BY RecordDate DESC";
        List<ProgressRecord> records = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, memberId);
            pstmt.setDate(2, Date.valueOf(startDate));
            pstmt.setDate(3, Date.valueOf(endDate));
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSet(rs));
                }
            }
        }
        return records;
    }

    @Override
    public ProgressRecord findLatestByMemberId(int memberId) throws SQLException {
        String sql = "SELECT TOP 1 * FROM ProgressRecord WHERE MemberID = ? ORDER BY RecordDate DESC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapResultSet(rs) : null;
            }
        }
    }

    @Override
    public List<ProgressRecord> findByDate(LocalDate date) throws SQLException {
        String sql = "SELECT * FROM ProgressRecord WHERE RecordDate = ?";
        List<ProgressRecord> records = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(date));
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSet(rs));
                }
            }
        }
        return records;
    }

    private List<ProgressRecord> findBySql(String sql) throws SQLException {
        List<ProgressRecord> records = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                records.add(mapResultSet(rs));
            }
        }
        return records;
    }

    private ProgressRecord mapResultSet(ResultSet rs) throws SQLException {
        return new ProgressRecord(
            rs.getInt("RecordID"),
            rs.getInt("MemberID"),
            rs.getDate("RecordDate").toLocalDate(),
            rs.getBigDecimal("Weight"),
            rs.getBigDecimal("BodyFatPercentage"),
            rs.getBigDecimal("MuscleMass"),
            rs.getString("Measurements"),
            rs.getString("Notes")
        );
    }
}
