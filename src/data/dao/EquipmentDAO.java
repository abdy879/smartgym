package data.dao;

import business.models.Equipment;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object for Equipment entities.
 * Handles database operations for equipment management.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public interface EquipmentDAO extends BaseDAO<Equipment, Integer> {
    
    /**
     * Finds equipment by name
     * 
     * @param name the equipment name to search for
     * @return list of matching equipment
     * @throws SQLException if database error occurs
     */
    List<Equipment> findByName(String name) throws SQLException;
    
    /**
     * Finds equipment by type
     * 
     * @param type the equipment type
     * @return list of equipment of the specified type
     * @throws SQLException if database error occurs
     */
    List<Equipment> findByType(String type) throws SQLException;
    
    /**
     * Finds equipment by status
     * 
     * @param status the equipment status
     * @return list of equipment with the specified status
     * @throws SQLException if database error occurs
     */
    List<Equipment> findByStatus(String status) throws SQLException;
    
    /**
     * Finds equipment by location
     * 
     * @param location the equipment location
     * @return list of equipment at the specified location
     * @throws SQLException if database error occurs
     */
    List<Equipment> findByLocation(String location) throws SQLException;
    
    /**
     * Gets all available equipment
     * 
     * @return list of available equipment
     * @throws SQLException if database error occurs
     */
    List<Equipment> findAvailableEquipment() throws SQLException;
    
    /**
     * Gets equipment that needs maintenance
     * 
     * @return list of equipment needing maintenance
     * @throws SQLException if database error occurs
     */
    List<Equipment> findEquipmentNeedingMaintenance() throws SQLException;
    
    /**
     * Gets equipment available at a specific date and time
     * 
     * @param dateTime the date and time to check availability
     * @return list of available equipment
     * @throws SQLException if database error occurs
     */
    List<Equipment> findAvailableEquipment(java.time.LocalDateTime dateTime) throws SQLException;
    
    /**
     * Updates equipment status
     * 
     * @param equipmentId the equipment ID
     * @param status the new status
     * @return true if updated, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean updateStatus(int equipmentId, String status) throws SQLException;
    
    /**
     * Updates equipment usage count
     * 
     * @param equipmentId the equipment ID
     * @param increment the amount to increment usage count by
     * @return true if updated, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean incrementUsageCount(int equipmentId, int increment) throws SQLException;
    
    /**
     * Updates maintenance information
     * 
     * @param equipmentId the equipment ID
     * @param lastMaintenanceDate the last maintenance date
     * @return true if updated, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean updateMaintenanceInfo(int equipmentId, java.time.LocalDate lastMaintenanceDate) throws SQLException;
    
    /**
     * Gets equipment count by type
     * 
     * @param type the equipment type
     * @return number of equipment of the specified type
     * @throws SQLException if database error occurs
     */
    int getEquipmentCountByType(String type) throws SQLException;
    
    /**
     * Gets equipment count by status
     * 
     * @param status the equipment status
     * @return number of equipment with the specified status
     * @throws SQLException if database error occurs
     */
    int getEquipmentCountByStatus(String status) throws SQLException;

    /**
     * Updates available quantity
     */
    boolean updateAvailableQuantity(int equipmentId, int availableQuantity) throws SQLException;

    /**
     * Restocks all equipment
     */
    boolean restockAll() throws SQLException;
}
