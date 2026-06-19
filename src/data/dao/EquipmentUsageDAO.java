package data.dao;

import business.models.EquipmentUsage;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object for EquipmentUsage entities.
 * Handles database operations for equipment usage tracking.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public interface EquipmentUsageDAO extends BaseDAO<EquipmentUsage, Integer> {
    
    /**
     * Finds equipment usage by equipment ID
     * 
     * @param equipmentId the equipment ID
     * @return list of usage records for the equipment
     * @throws SQLException if database error occurs
     */
    List<EquipmentUsage> findByEquipmentId(int equipmentId) throws SQLException;
    
    /**
     * Finds equipment usage by member ID
     * 
     * @param memberId the member ID
     * @return list of usage records for the member
     * @throws SQLException if database error occurs
     */
    List<EquipmentUsage> findByMemberId(int memberId) throws SQLException;
    
    /**
     * Finds equipment usage within a date range
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @return list of usage records within the date range
     * @throws SQLException if database error occurs
     */
    List<EquipmentUsage> findByDateRange(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate) throws SQLException;
    
    /**
     * Finds equipment usage for a specific date
     * 
     * @param date the date
     * @return list of usage records for the date
     * @throws SQLException if database error occurs
     */
    List<EquipmentUsage> findByDate(java.time.LocalDate date) throws SQLException;
    
    /**
     * Gets total usage count for equipment
     * 
     * @param equipmentId the equipment ID
     * @return total usage count
     * @throws SQLException if database error occurs
     */
    int getTotalUsageCount(int equipmentId) throws SQLException;
    
    /**
     * Gets usage statistics for equipment
     * 
     * @param equipmentId the equipment ID
     * @return map containing usage statistics
     * @throws SQLException if database error occurs
     */
    java.util.Map<String, Object> getUsageStatistics(int equipmentId) throws SQLException;
}
