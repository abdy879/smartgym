package data.dao;

import business.models.Notification;
import java.sql.SQLException;
import java.util.List;

public interface NotificationDAO extends BaseDAO<Notification, Integer> {
    List<Notification> findByUserId(int userId) throws SQLException;
    List<Notification> findUnreadByUserId(int userId) throws SQLException;
    void markAsRead(int notificationId) throws SQLException;
    void markAllAsRead(int userId) throws SQLException;
}
