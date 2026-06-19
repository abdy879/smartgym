package data.dao;

import business.models.Trainer;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object for Trainer entities.
 * Handles database operations for trainer management.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public interface TrainerDAO extends BaseDAO<Trainer, Integer> {
    
    /**
     * Finds a trainer by user ID
     * 
     * @param userId the user ID
     * @return the trainer if found, null otherwise
     * @throws SQLException if database error occurs
     */
    Trainer findByUserId(int userId) throws SQLException;
    
    /**
     * Searches for trainers by name
     * 
     * @param firstName the first name to search for
     * @param lastName the last name to search for
     * @return list of matching trainers
     * @throws SQLException if database error occurs
     */
    List<Trainer> findByName(String firstName, String lastName) throws SQLException;
    
    /**
     * Finds trainers by specialization
     * 
     * @param specialization the specialization to search for
     * @return list of trainers with the specified specialization
     * @throws SQLException if database error occurs
     */
    List<Trainer> findBySpecialization(String specialization) throws SQLException;
    
    /**
     * Gets all active trainers
     * 
     * @return list of active trainers
     * @throws SQLException if database error occurs
     */
    List<Trainer> findActiveTrainers() throws SQLException;
    
    /**
     * Gets trainers available at a specific date and time
     * 
     * @param dateTime the date and time to check availability
     * @return list of available trainers
     * @throws SQLException if database error occurs
     */
    List<Trainer> findAvailableTrainers(java.time.LocalDateTime dateTime) throws SQLException;
    
    /**
     * Gets trainers by hourly rate range
     * 
     * @param minRate minimum hourly rate
     * @param maxRate maximum hourly rate
     * @return list of trainers within the rate range
     * @throws SQLException if database error occurs
     */
    List<Trainer> findByHourlyRateRange(java.math.BigDecimal minRate, java.math.BigDecimal maxRate) throws SQLException;
    
    /**
     * Updates trainer certification information
     * 
     * @param trainerId the trainer ID
     * @param certification the new certification
     * @return true if updated, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean updateCertification(int trainerId, String certification) throws SQLException;
    
    /**
     * Updates trainer hourly rate
     * 
     * @param trainerId the trainer ID
     * @param hourlyRate the new hourly rate
     * @return true if updated, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean updateHourlyRate(int trainerId, java.math.BigDecimal hourlyRate) throws SQLException;
    
    /**
     * Gets trainer count by specialization
     * 
     * @param specialization the specialization
     * @return number of trainers with the specialization
     * @throws SQLException if database error occurs
     */
    int getTrainerCountBySpecialization(String specialization) throws SQLException;
}
