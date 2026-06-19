package data.mssql;

import business.models.Membership;
import data.dao.MembershipDAO;
import data.db.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MembershipDAOImpl implements MembershipDAO {
    private final DatabaseConnection dbConnection;

    public MembershipDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    @Override
    public Membership create(Membership membership) throws SQLException {
        String sql = "INSERT INTO Membership (MemberID, TierID, StartDate, EndDate, Status, AutoRenew) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, membership.getMemberId());
            pstmt.setInt(2, membership.getTierId());
            pstmt.setDate(3, Date.valueOf(membership.getStartDate()));
            pstmt.setDate(4, Date.valueOf(membership.getEndDate()));
            pstmt.setString(5, membership.getStatus());
            pstmt.setBoolean(6, membership.isAutoRenew());
            pstmt.executeUpdate();
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    membership.setMembershipId(generatedKeys.getInt(1));
                }
            }
            return membership;
        }
    }

    @Override
    public Membership findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM Membership WHERE MembershipID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapResultSet(rs) : null;
            }
        }
    }

    @Override
    public List<Membership> findAll() throws SQLException {
        String sql = "SELECT * FROM Membership ORDER BY StartDate DESC";
        List<Membership> memberships = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                memberships.add(mapResultSet(rs));
            }
        }
        return memberships;
    }

    @Override
    public Membership update(Membership membership) throws SQLException {
        String sql = "UPDATE Membership SET MemberID=?, TierID=?, StartDate=?, EndDate=?, Status=?, AutoRenew=? WHERE MembershipID=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, membership.getMemberId());
            pstmt.setInt(2, membership.getTierId());
            pstmt.setDate(3, Date.valueOf(membership.getStartDate()));
            pstmt.setDate(4, Date.valueOf(membership.getEndDate()));
            pstmt.setString(5, membership.getStatus());
            pstmt.setBoolean(6, membership.isAutoRenew());
            pstmt.setInt(7, membership.getMembershipId());
            pstmt.executeUpdate();
            return membership;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM Membership WHERE MembershipID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean exists(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Membership WHERE MembershipID = ?";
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
        String sql = "SELECT COUNT(*) FROM Membership";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    @Override
    public List<Membership> findByMemberId(int memberId) throws SQLException {
        String sql = "SELECT * FROM Membership WHERE MemberID = ? ORDER BY StartDate DESC";
        List<Membership> memberships = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    memberships.add(mapResultSet(rs));
                }
            }
        }
        return memberships;
    }

    @Override
    public List<Membership> findActiveMemberships() throws SQLException {
        String sql = "SELECT * FROM Membership WHERE Status='Active' AND EndDate >= CAST(GETDATE() AS DATE)";
        return findBySql(sql);
    }

    @Override
    public List<Membership> findExpiredMemberships() throws SQLException {
        String sql = "SELECT * FROM Membership WHERE EndDate < CAST(GETDATE() AS DATE) OR Status='Expired'";
        return findBySql(sql);
    }

    @Override
    public List<Membership> findByTierId(int tierId) throws SQLException {
        String sql = "SELECT * FROM Membership WHERE TierID = ?";
        List<Membership> memberships = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, tierId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    memberships.add(mapResultSet(rs));
                }
            }
        }
        return memberships;
    }

    @Override
    public List<Membership> findExpiringInRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = "SELECT * FROM Membership WHERE EndDate BETWEEN ? AND ?";
        List<Membership> memberships = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    memberships.add(mapResultSet(rs));
                }
            }
        }
        return memberships;
    }

    private List<Membership> findBySql(String sql) throws SQLException {
        List<Membership> memberships = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                memberships.add(mapResultSet(rs));
            }
        }
        return memberships;
    }

    private Membership mapResultSet(ResultSet rs) throws SQLException {
        return new Membership(
            rs.getInt("MembershipID"),
            rs.getInt("MemberID"),
            rs.getInt("TierID"),
            rs.getDate("StartDate").toLocalDate(),
            rs.getDate("EndDate").toLocalDate(),
            rs.getString("Status"),
            rs.getBoolean("AutoRenew")
        );
    }
}
