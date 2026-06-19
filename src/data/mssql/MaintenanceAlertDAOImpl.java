package data.mssql;

import business.models.MaintenanceAlert;
import data.dao.MaintenanceAlertDAO;
import data.db.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceAlertDAOImpl implements MaintenanceAlertDAO {
    private final DatabaseConnection dbConnection;

    public MaintenanceAlertDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    @Override
    public MaintenanceAlert create(MaintenanceAlert alert) throws SQLException {
        String sql = "INSERT INTO MaintenanceAlert (EquipmentID, AlertType, Message, AlertDate, Status, Priority) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, alert.getEquipmentId());
            pstmt.setString(2, alert.getAlertType());
            pstmt.setString(3, alert.getMessage());
            pstmt.setTimestamp(4, Timestamp.valueOf(alert.getAlertDate()));
            pstmt.setString(5, alert.getStatus());
            pstmt.setString(6, alert.getPriority());
            pstmt.executeUpdate();
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    alert.setAlertId(generatedKeys.getInt(1));
                }
            }
            return alert;
        }
    }

    @Override
    public MaintenanceAlert findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM MaintenanceAlert WHERE AlertID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapResultSet(rs) : null;
            }
        }
    }

    @Override
    public List<MaintenanceAlert> findAll() throws SQLException {
        return findBySql("SELECT * FROM MaintenanceAlert ORDER BY AlertDate DESC");
    }

    @Override
    public MaintenanceAlert update(MaintenanceAlert alert) throws SQLException {
        String sql = "UPDATE MaintenanceAlert SET EquipmentID=?, AlertType=?, Message=?, AlertDate=?, Status=?, Priority=? WHERE AlertID=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, alert.getEquipmentId());
            pstmt.setString(2, alert.getAlertType());
            pstmt.setString(3, alert.getMessage());
            pstmt.setTimestamp(4, Timestamp.valueOf(alert.getAlertDate()));
            pstmt.setString(5, alert.getStatus());
            pstmt.setString(6, alert.getPriority());
            pstmt.setInt(7, alert.getAlertId());
            pstmt.executeUpdate();
            return alert;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM MaintenanceAlert WHERE AlertID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean exists(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM MaintenanceAlert WHERE AlertID = ?";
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
        String sql = "SELECT COUNT(*) FROM MaintenanceAlert";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    @Override
    public List<MaintenanceAlert> findByEquipmentId(int equipmentId) throws SQLException {
        return findByInt("SELECT * FROM MaintenanceAlert WHERE EquipmentID = ? ORDER BY AlertDate DESC", equipmentId);
    }

    @Override
    public List<MaintenanceAlert> findByStatus(String status) throws SQLException {
        return findByString("SELECT * FROM MaintenanceAlert WHERE Status = ? ORDER BY AlertDate DESC", status);
    }

    @Override
    public List<MaintenanceAlert> findByPriority(String priority) throws SQLException {
        return findByString("SELECT * FROM MaintenanceAlert WHERE Priority = ? ORDER BY AlertDate DESC", priority);
    }

    @Override
    public List<MaintenanceAlert> findByAlertType(String alertType) throws SQLException {
        return findByString("SELECT * FROM MaintenanceAlert WHERE AlertType = ? ORDER BY AlertDate DESC", alertType);
    }

    @Override
    public List<MaintenanceAlert> findOpenAlertsOrderByPriority() throws SQLException {
        return findBySql("SELECT * FROM MaintenanceAlert WHERE Status = 'Open' ORDER BY CASE Priority WHEN 'Critical' THEN 1 WHEN 'High' THEN 2 WHEN 'Medium' THEN 3 ELSE 4 END, AlertDate DESC");
    }

    @Override
    public boolean updateStatus(int alertId, String status) throws SQLException {
        String sql = "UPDATE MaintenanceAlert SET Status = ? WHERE AlertID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, alertId);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public int getAlertCountByStatus(String status) throws SQLException {
        return getCountByString("SELECT COUNT(*) FROM MaintenanceAlert WHERE Status = ?", status);
    }

    @Override
    public int getAlertCountByPriority(String priority) throws SQLException {
        return getCountByString("SELECT COUNT(*) FROM MaintenanceAlert WHERE Priority = ?", priority);
    }

    private List<MaintenanceAlert> findBySql(String sql) throws SQLException {
        List<MaintenanceAlert> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    private List<MaintenanceAlert> findByString(String sql, String value) throws SQLException {
        List<MaintenanceAlert> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, value);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        }
        return list;
    }

    private List<MaintenanceAlert> findByInt(String sql, int value) throws SQLException {
        List<MaintenanceAlert> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, value);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        }
        return list;
    }

    private int getCountByString(String sql, String value) throws SQLException {
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, value);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private MaintenanceAlert mapResultSet(ResultSet rs) throws SQLException {
        MaintenanceAlert alert = new MaintenanceAlert(
            rs.getInt("AlertID"),
            rs.getInt("EquipmentID"),
            rs.getString("AlertType"),
            rs.getString("Message"),
            rs.getTimestamp("AlertDate").toLocalDateTime(),
            rs.getString("Status"),
            rs.getString("Priority")
        );
        return alert;
    }
}
