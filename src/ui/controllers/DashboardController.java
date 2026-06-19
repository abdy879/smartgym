package ui.controllers;

import business.models.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Base controller for dashboard views.
 * Provides common functionality for all dashboard types.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public abstract class DashboardController {
    
    protected User currentUser;
    
    @FXML protected Label welcomeLabel;
    @FXML protected Label userRoleLabel;
    @FXML protected Label userInfoLabel;
    
    /**
     * Sets the current user
     * 
     * @param user the current user
     */
    public void setUser(User user) {
        this.currentUser = user;
        initializeUserInfo();
        initializeDashboard();
    }
    
    /**
     * Initializes user information display
     */
    protected void initializeUserInfo() {
        if (currentUser != null) {
            if (welcomeLabel != null) {
                welcomeLabel.setText("Welcome, " + currentUser.getUsername() + "!");
            }
            
            if (userRoleLabel != null) {
                userRoleLabel.setText("Role: " + currentUser.getRole());
            }
            
            if (userInfoLabel != null) {
                userInfoLabel.setText(currentUser.getEmail());
            }
        }
    }
    
    /**
     * Initializes dashboard-specific content
     * To be implemented by subclasses
     */
    protected abstract void initializeDashboard();
    
    /**
     * Gets the current user
     * 
     * @return the current user
     */
    protected User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Logs out the user and returns to login screen
     */
    protected void logout() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/ui/fxml/LoginView.fxml"));
            javafx.scene.Parent root = loader.load();
            
            javafx.scene.Scene scene = new javafx.scene.Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/ui/resources/styles.css").toExternalForm());
            
            javafx.stage.Stage stage = (javafx.stage.Stage) welcomeLabel.getScene().getWindow();
            stage.setTitle("MuscleForge - Login");
            stage.setScene(scene);
            stage.centerOnScreen();
            
        } catch (Exception e) {
            System.err.println("Logout error: " + e.getMessage());
        }
    }

    @FXML
    protected void handleCloseApp(ActionEvent event) {
        javafx.application.Platform.exit();
    }
}
