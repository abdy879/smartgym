package business.services;

import business.models.User;
import data.dao.UserDAO;

/**
 * Service for handling user authentication and authorization.
 * Implements business logic for login and user management.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class AuthenticationService {
    
    private final UserDAO userDAO;
    
    /**
     * Constructor
     * 
     * @param userDAO the user DAO
     */
    public AuthenticationService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }
    
    /**
     * Authenticates a user with username and password
     * 
     * @param username the username
     * @param password the plain text password
     * @return the authenticated user, or null if authentication fails
     */
    public User authenticate(String username, String password) {
        try {
            if (username == null || password == null || 
                username.trim().isEmpty() || password.trim().isEmpty()) {
                return null;
            }
            
            // Hash the password for comparison
            String passwordHash = hashPassword(password);
            
            // Validate credentials against database
            User user = userDAO.validateLogin(username, passwordHash);
            
            if (user != null && user.isActive()) {
                return user;
            }
            
            return null;
        } catch (Exception e) {
            System.err.println("Authentication error: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Registers a new user
     * 
     * @param user the user to register
     * @param plainPassword the plain text password
     * @return the registered user with ID, or null if registration fails
     */
    public User registerUser(User user, String plainPassword) {
        try {
            // Validate user data
            if (!user.validate()) {
                return null;
            }
            
            // Check if username or email already exists
            if (userDAO.usernameExists(user.getUsername()) || 
                userDAO.emailExists(user.getEmail())) {
                return null;
            }
            
            // Hash the password
            String passwordHash = hashPassword(plainPassword);
            user.setPasswordHash(passwordHash);
            
            // Create user in database
            return userDAO.create(user);
        } catch (Exception e) {
            System.err.println("Registration error: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Changes user password
     * 
     * @param userId the user ID
     * @param currentPassword the current plain text password
     * @param newPassword the new plain text password
     * @return true if password changed successfully, false otherwise
     */
    public boolean changePassword(int userId, String currentPassword, String newPassword) {
        try {
            // Validate inputs
            if (currentPassword == null || newPassword == null || 
                currentPassword.trim().isEmpty() || newPassword.trim().isEmpty()) {
                return false;
            }
            
            // Get current user
            User user = userDAO.findById(userId);
            if (user == null) {
                return false;
            }
            
            // Verify current password
            String currentPasswordHash = hashPassword(currentPassword);
            if (!currentPasswordHash.equals(user.getPasswordHash())) {
                return false;
            }
            
            // Hash and update new password
            String newPasswordHash = hashPassword(newPassword);
            return userDAO.updatePassword(userId, newPasswordHash);
        } catch (Exception e) {
            System.err.println("Password change error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Hashes a password using SHA-256
     * 
     * @param password the plain text password
     * @return the hashed password
     */
    private String hashPassword(String password) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }
}
