package ui.controllers;

import business.models.User;
import business.models.Member;
import business.models.Membership;
import business.services.AuthenticationService;
import business.services.MembershipService;
import data.dao.DAOFactory;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * Controller for the Login view.
 * Handles user authentication and navigation to appropriate dashboards.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class LoginController {
    
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;
    
    private final AuthenticationService authService;
    
    /**
     * Constructor
     */
    public LoginController() {
        this.authService = new AuthenticationService(DAOFactory.createUserDAO());
    }
    
    /**
     * Initializes the controller
     */
    @FXML
    public void initialize() {
        // Set default role selection
        roleComboBox.setValue("Member");
        
        // Clear error label
        errorLabel.setText("");
        
        // Set up enter key login
        passwordField.setOnAction(this::handleLogin);
        usernameField.setOnAction(this::handleLogin);
    }
    
    /**
     * Handles login button click
     * 
     * @param event the action event
     */
    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String selectedRole = roleComboBox.getValue();
        
        // Clear previous error
        errorLabel.setText("");
        
        // Validate input
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password");
            return;
        }
        
        if (selectedRole == null) {
            showError("Please select a role");
            return;
        }
        
        try {
            // Authenticate user
            User user = authService.authenticate(username, password);
            
            if (user == null) {
                showError("Invalid username or password");
                return;
            }
            
            // Check role match
            if (!selectedRole.equals(user.getRole())) {
                showError("Selected role doesn't match user role: " + user.getRole());
                return;
            }

            // For Members, check if membership is expired
            if ("Member".equals(user.getRole())) {
                business.services.MembershipService membershipService = new business.services.MembershipService(
                    data.dao.DAOFactory.createMemberDAO(),
                    data.dao.DAOFactory.createMembershipTierDAO(),
                    data.dao.DAOFactory.createMembershipDAO(),
                    new business.services.PaymentService(data.dao.DAOFactory.createPaymentDAO()),
                    new business.services.InvoiceService(data.dao.DAOFactory.createInvoiceDAO())
                );
                
                // We need the member ID. For now, assume user.getUserId() corresponds to the Member record's UserID.
                data.dao.MemberDAO memberDAO = data.dao.DAOFactory.createMemberDAO();
                Member member = null;
                try {
                    member = memberDAO.findByUserId(user.getUserId());
                } catch (Exception e) {
                    // Ignore, we will handle null member below
                }
                
                if (member != null) {
                    java.util.List<Membership> memberships = membershipService.getMemberMemberships(member.getMemberId());
                    boolean hasActive = false;
                    boolean hasAny = !memberships.isEmpty();
                    
                    for (Membership m : memberships) {
                        if (m.isActive()) {
                            hasActive = true;
                            break;
                        }
                    }
                    
                    if (hasAny && !hasActive) {
                        showError("Login blocked: Membership expired.");
                        return;
                    }
                }
            }
            
            // Navigate to appropriate dashboard
            navigateToDashboard(user);
            
        } catch (Exception e) {
            showError("Login failed: " + e.getMessage());
            System.err.println("Login error: " + e.getMessage());
        }
    }
    
    /**
     * Shows an error message
     * 
     * @param message the error message
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: #d32f2f;");
    }
    
    /**
     * Navigates to the appropriate dashboard based on user role
     * 
     * @param user the authenticated user
     */
    private void navigateToDashboard(User user) {
        try {
            String fxmlPath = "";
            String title = "";
            
            switch (user.getRole()) {
                case "Admin":
                    fxmlPath = "/ui/fxml/AdminDashboard.fxml";
                    title = "Admin Dashboard - MuscleForge";
                    break;
                case "Trainer":
                    fxmlPath = "/ui/fxml/TrainerDashboard.fxml";
                    title = "Trainer Dashboard - MuscleForge";
                    break;
                case "Member":
                    fxmlPath = "/ui/fxml/MemberDashboard.fxml";
                    title = "Member Dashboard - MuscleForge";
                    break;
                default:
                    showError("Unknown user role");
                    return;
            }
            
            // Load the dashboard
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            
            // Get the controller and pass user data
            Object controller = loader.getController();
            if (controller instanceof DashboardController) {
                ((DashboardController) controller).setUser(user);
            }
            
            // Create new scene
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/ui/resources/styles.css").toExternalForm());
            
            // Get current stage and set new scene
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setTitle(title);
            stage.setScene(scene);
            stage.centerOnScreen();
            
        } catch (Exception e) {
            showError("Failed to load dashboard: " + e.getMessage());
            System.err.println("Dashboard loading error: " + e.getMessage());
        }
    }

    @FXML
    private void handleCloseApp(ActionEvent event) {
        javafx.application.Platform.exit();
    }
}
