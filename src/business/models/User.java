package business.models;

import java.time.LocalDateTime;

/**
 * Base class for all users in the MuscleForge system.
 * Implements inheritance hierarchy for Member, Trainer, and Admin.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public abstract class User {
    private int userId;
    private String username;
    private String passwordHash;
    private String email;
    private String phoneNumber;
    private String role;
    private LocalDateTime createdAt;
    private boolean isActive;

    /**
     * Default constructor
     */
    public User() {
        this.createdAt = LocalDateTime.now();
        this.isActive = true;
    }

    /**
     * Constructor with essential fields
     * 
     * @param username the unique username
     * @param passwordHash the hashed password
     * @param email the user's email
     * @param role the user role (Admin, Trainer, Member)
     */
    public User(String username, String passwordHash, String email, String role) {
        this();
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.role = role;
    }

    /**
     * Full constructor
     * 
     * @param userId the unique user ID
     * @param username the unique username
     * @param passwordHash the hashed password
     * @param email the user's email
     * @param phoneNumber the user's phone number
     * @param role the user role
     * @param createdAt the account creation timestamp
     * @param isActive whether the account is active
     */
    public User(int userId, String username, String passwordHash, String email, 
                String phoneNumber, String role, LocalDateTime createdAt, boolean isActive) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.role = role;
        this.createdAt = createdAt;
        this.isActive = isActive;
    }

    // Getters and Setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    /**
     * Validates the user data
     * 
     * @return true if valid, false otherwise
     */
    public boolean validate() {
        return username != null && !username.trim().isEmpty() &&
               passwordHash != null && !passwordHash.trim().isEmpty() &&
               email != null && email.contains("@") &&
               role != null && (role.equals("Admin") || role.equals("Trainer") || role.equals("Member"));
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                ", isActive=" + isActive +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return userId == user.userId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(userId);
    }
}
