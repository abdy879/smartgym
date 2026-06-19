package data.dao;

import business.models.User;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for User entities.
 * Handles database operations for user authentication and management.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public interface UserDAO extends BaseDAO<User, Integer> {
    
    /**
     * Finds a user by username
     * 
     * @param username the username to search for
     * @return the user if found, null otherwise
     * @throws SQLException if database error occurs
     */
    User findByUsername(String username) throws SQLException;
    
    /**
     * Finds a user by email
     * 
     * @param email the email to search for
     * @return the user if found, null otherwise
     * @throws SQLException if database error occurs
     */
    User findByEmail(String email) throws SQLException;
    
    /**
     * Validates user credentials for login
     * 
     * @param username the username
     * @param passwordHash the hashed password
     * @return the user if credentials are valid, null otherwise
     * @throws SQLException if database error occurs
     */
    User validateLogin(String username, String passwordHash) throws SQLException;
    
    /**
     * Finds users by role
     * 
     * @param role the role to filter by
     * @return list of users with the specified role
     * @throws SQLException if database error occurs
     */
    List<User> findByRole(String role) throws SQLException;
    
    /**
     * Finds all active users
     * 
     * @return list of active users
     * @throws SQLException if database error occurs
     */
    List<User> findActiveUsers() throws SQLException;
    
    /**
     * Updates user password
     * 
     * @param userId the user ID
     * @param newPasswordHash the new hashed password
     * @return true if updated, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean updatePassword(int userId, String newPasswordHash) throws SQLException;
    
    /**
     * Activates or deactivates a user account
     * 
     * @param userId the user ID
     * @param active the active status
     * @return true if updated, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean setUserActiveStatus(int userId, boolean active) throws SQLException;
    
    /**
     * Checks if username already exists
     * 
     * @param username the username to check
     * @return true if exists, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean usernameExists(String username) throws SQLException;
    
    /**
     * Checks if email already exists
     * 
     * @param email the email to check
     * @return true if exists, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean emailExists(String email) throws SQLException;
}
