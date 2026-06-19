package data.dao;

import business.models.MaintenanceAlert;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object for MaintenanceAlert entities.
 * Handles database operations for maintenance alert management.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public interface MaintenanceAlertDAO extends BaseDAO<MaintenanceAlert, Integer> {
    
    /**
     * Finds maintenance alerts by equipment ID
     * 
     * @param equipmentId the equipment ID
     * @return list of maintenance alerts for the equipment
     * @throws SQLException if database error occurs
     */
    List<MaintenanceAlert> findByEquipmentId(int equipmentId) throws SQLException;
    
    /**
     * Finds maintenance alerts by status
     * 
     * @param status the alert status
     * @return list of maintenance alerts with the specified status
     * @throws SQLException if database error occurs
     */
    List<MaintenanceAlert> findByStatus(String status) throws SQLException;
    
    /**
     * Finds maintenance alerts by priority
     * 
     * @param priority the alert priority
     * @return list of maintenance alerts with the specified priority
     * @throws SQLException if database error occurs
     */
    List<MaintenanceAlert> findByPriority(String priority) throws SQLException;
    
    /**
     * Finds maintenance alerts by alert type
     * 
     * @param alertType the alert type
     * @return list of maintenance alerts of the specified type
     * @throws SQLException if database error occurs
     */
    List<MaintenanceAlert> findByAlertType(String alertType) throws SQLException;
    
    /**
     * Finds open maintenance alerts ordered by priority
     * 
     * @return list of open maintenance alerts ordered by priority
     * @throws SQLException if database error occurs
     */
    List<MaintenanceAlert> findOpenAlertsOrderByPriority() throws SQLException;
    
    /**
     * Updates maintenance alert status
     * 
     * @param alertId the alert ID
     * @param status the new status
     * @return true if updated, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean updateStatus(int alertId, String status) throws SQLException;
    
    /**
     * Gets maintenance alert count by status
     * 
     * @param status the alert status
     * @return number of maintenance alerts with the specified status
     * @throws SQLException if database error occurs
     */
    int getAlertCountByStatus(String status) throws SQLException;
    
    /**
     * Gets maintenance alert count by priority
     * 
     * @param priority the alert priority
     * @return number of maintenance alerts with the specified priority
     * @throws SQLException if database error occurs
     */
    int getAlertCountByPriority(String priority) throws SQLException;
}
