package data.dao;

import business.models.WorkoutPlan;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object for WorkoutPlan entities.
 * Handles database operations for workout plan management.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public interface WorkoutPlanDAO extends BaseDAO<WorkoutPlan, Integer> {
    
    /**
     * Finds workout plans by member ID
     * 
     * @param memberId the member ID
     * @return list of workout plans for the member
     * @throws SQLException if database error occurs
     */
    List<WorkoutPlan> findByMemberId(int memberId) throws SQLException;
    
    /**
     * Finds workout plans by trainer ID
     * 
     * @param trainerId the trainer ID
     * @return list of workout plans created by the trainer
     * @throws SQLException if database error occurs
     */
    List<WorkoutPlan> findByTrainerId(int trainerId) throws SQLException;
    
    /**
     * Finds workout plans by difficulty level
     * 
     * @param difficulty the difficulty level
     * @return list of workout plans with the specified difficulty
     * @throws SQLException if database error occurs
     */
    List<WorkoutPlan> findByDifficulty(String difficulty) throws SQLException;
    
    /**
     * Finds active workout plans for a member
     * 
     * @param memberId the member ID
     * @return list of active workout plans for the member
     * @throws SQLException if database error occurs
     */
    List<WorkoutPlan> findActivePlansForMember(int memberId) throws SQLException;
    
    /**
     * Finds workout plans created within a date range
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @return list of workout plans created within the date range
     * @throws SQLException if database error occurs
     */
    List<WorkoutPlan> findByCreationDateRange(java.time.LocalDate startDate, java.time.LocalDate endDate) throws SQLException;
    
    /**
     * Gets workout plan count by difficulty
     * 
     * @param difficulty the difficulty level
     * @return number of workout plans with the specified difficulty
     * @throws SQLException if database error occurs
     */
    int getWorkoutPlanCountByDifficulty(String difficulty) throws SQLException;
    
    /**
     * Gets workout plan count by trainer
     * 
     * @param trainerId the trainer ID
     * @return number of workout plans created by the trainer
     * @throws SQLException if database error occurs
     */
    int getWorkoutPlanCountByTrainer(int trainerId) throws SQLException;
}
