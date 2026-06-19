package data.mssql;

import business.models.Notification;
import data.dao.NotificationDAO;
import data.db.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAOImpl implements NotificationDAO {
    private final DatabaseConnection dbConnection;

    public NotificationDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    @Override
    public Notification create(Notification notification) throws SQLException {
        String sql = "INSERT INTO Notification (UserID, Message, IsRead, CreatedAt) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, notification.getUserId());
            pstmt.setString(2, notification.getMessage());
            pstmt.setBoolean(3, notification.isRead());
            pstmt.setTimestamp(4, Timestamp.valueOf(notification.getCreatedAt()));
            pstmt.executeUpdate();
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    notification.setNotificationId(generatedKeys.getInt(1));
                }
            }
            return notification;
        }
    }

    @Override
    public Notification findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM Notification WHERE NotificationID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapResultSet(rs) : null;
            }
        }
    }

    @Override
    public List<Notification> findAll() throws SQLException {
        String sql = "SELECT * FROM Notification ORDER BY CreatedAt DESC";
        List<Notification> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    @Override
    public Notification update(Notification notification) throws SQLException {
        String sql = "UPDATE Notification SET UserID=?, Message=?, IsRead=?, CreatedAt=? WHERE NotificationID=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, notification.getUserId());
            pstmt.setString(2, notification.getMessage());
            pstmt.setBoolean(3, notification.isRead());
            pstmt.setTimestamp(4, Timestamp.valueOf(notification.getCreatedAt()));
            pstmt.setInt(5, notification.getNotificationId());
            pstmt.executeUpdate();
            return notification;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM Notification WHERE NotificationID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean exists(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Notification WHERE NotificationID = ?";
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
        String sql = "SELECT COUNT(*) FROM Notification";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    @Override
    public List<Notification> findByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM Notification WHERE UserID = ? ORDER BY CreatedAt DESC";
        List<Notification> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        }
        return list;
    }

    @Override
    public List<Notification> findUnreadByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM Notification WHERE UserID = ? AND IsRead = 0 ORDER BY CreatedAt DESC";
        List<Notification> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        }
        return list;
    }

    @Override
    public void markAsRead(int notificationId) throws SQLException {
        String sql = "UPDATE Notification SET IsRead = 1 WHERE NotificationID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, notificationId);
            pstmt.executeUpdate();
        }
    }

    @Override
    public void markAllAsRead(int userId) throws SQLException {
        String sql = "UPDATE Notification SET IsRead = 1 WHERE UserID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
        }
    }

    private Notification mapResultSet(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setNotificationId(rs.getInt("NotificationID"));
        n.setUserId(rs.getInt("UserID"));
        n.setMessage(rs.getString("Message"));
        n.setRead(rs.getBoolean("IsRead"));
        n.setCreatedAt(rs.getTimestamp("CreatedAt").toLocalDateTime());
        return n;
    }
}
