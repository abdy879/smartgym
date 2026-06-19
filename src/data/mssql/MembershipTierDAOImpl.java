package data.mssql;

import business.models.MembershipTier;
import data.dao.MembershipTierDAO;
import data.db.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MembershipTierDAOImpl implements MembershipTierDAO {
    private final DatabaseConnection dbConnection;

    public MembershipTierDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    @Override
    public MembershipTier create(MembershipTier tier) throws SQLException {
        String sql = "INSERT INTO MembershipTier (TierName, MonthlyFee, DurationMonths, Benefits, MaxSessionsPerMonth) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, tier.getTierName());
            pstmt.setBigDecimal(2, tier.getMonthlyFee());
            pstmt.setInt(3, tier.getDurationMonths());
            pstmt.setString(4, tier.getBenefits());
            pstmt.setInt(5, tier.getMaxSessionsPerMonth());
            pstmt.executeUpdate();
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    tier.setTierId(generatedKeys.getInt(1));
                }
            }
            return tier;
        }
    }

    @Override
    public MembershipTier findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM MembershipTier WHERE TierID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapResultSet(rs) : null;
            }
        }
    }

    @Override
    public List<MembershipTier> findAll() throws SQLException {
        String sql = "SELECT * FROM MembershipTier ORDER BY TierID";
        List<MembershipTier> tiers = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                tiers.add(mapResultSet(rs));
            }
        }
        return tiers;
    }

    @Override
    public MembershipTier update(MembershipTier tier) throws SQLException {
        String sql = "UPDATE MembershipTier SET TierName=?, MonthlyFee=?, DurationMonths=?, Benefits=?, MaxSessionsPerMonth=? WHERE TierID=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tier.getTierName());
            pstmt.setBigDecimal(2, tier.getMonthlyFee());
            pstmt.setInt(3, tier.getDurationMonths());
            pstmt.setString(4, tier.getBenefits());
            pstmt.setInt(5, tier.getMaxSessionsPerMonth());
            pstmt.setInt(6, tier.getTierId());
            pstmt.executeUpdate();
            return tier;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM MembershipTier WHERE TierID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean exists(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM MembershipTier WHERE TierID = ?";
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
        String sql = "SELECT COUNT(*) FROM MembershipTier";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    @Override
    public MembershipTier findByName(String tierName) throws SQLException {
        String sql = "SELECT * FROM MembershipTier WHERE TierName = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tierName);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapResultSet(rs) : null;
            }
        }
    }

    @Override
    public List<MembershipTier> findAllOrderByPrice() throws SQLException {
        String sql = "SELECT * FROM MembershipTier ORDER BY MonthlyFee";
        List<MembershipTier> tiers = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                tiers.add(mapResultSet(rs));
            }
        }
        return tiers;
    }

    private MembershipTier mapResultSet(ResultSet rs) throws SQLException {
        return new MembershipTier(
            rs.getInt("TierID"),
            rs.getString("TierName"),
            rs.getBigDecimal("MonthlyFee"),
            rs.getInt("DurationMonths"),
            rs.getString("Benefits"),
            rs.getInt("MaxSessionsPerMonth")
        );
    }
}
