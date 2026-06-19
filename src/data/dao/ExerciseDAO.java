package data.dao;

import business.models.Exercise;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object for Exercise entities.
 * Handles database operations for exercise management.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public interface ExerciseDAO extends BaseDAO<Exercise, Integer> {
    
    /**
     * Finds exercises by name
     * 
     * @param name the exercise name
     * @return list of matching exercises
     * @throws SQLException if database error occurs
     */
    List<Exercise> findByName(String name) throws SQLException;
    
    /**
     * Finds exercises by muscle group
     * 
     * @param muscleGroup the muscle group
     * @return list of exercises for the muscle group
     * @throws SQLException if database error occurs
     */
    List<Exercise> findByMuscleGroup(String muscleGroup) throws SQLException;
    
    /**
     * Finds exercises by difficulty level
     * 
     * @param difficulty the difficulty level
     * @return list of exercises with the specified difficulty
     * @throws SQLException if database error occurs
     */
    List<Exercise> findByDifficulty(String difficulty) throws SQLException;
    
    /**
     * Finds exercises that don't require equipment
     * 
     * @return list of bodyweight exercises
     * @throws SQLException if database error occurs
     */
    List<Exercise> findBodyweightExercises() throws SQLException;
    
    /**
     * Gets all muscle groups
     * 
     * @return list of unique muscle groups
     * @throws SQLException if database error occurs
     */
    List<String> getAllMuscleGroups() throws SQLException;
    
    /**
     * Gets exercise count by muscle group
     * 
     * @param muscleGroup the muscle group
     * @return number of exercises for the muscle group
     * @throws SQLException if database error occurs
     */
    int getExerciseCountByMuscleGroup(String muscleGroup) throws SQLException;
}
