package ui.dialogs;

import business.models.Member;
import business.models.MembershipTier;
import business.services.MemberService;
import business.services.MembershipService;
import data.dao.DAOFactory;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.LocalDate;

/**
 * Dialog for registering a new member with their details and membership.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class MemberRegistrationDialog {
    
    private final Stage stage;
    private final MemberService memberService;
    private final MembershipService membershipService;
    
    // Form fields
    private TextField usernameField;
    private TextField firstNameField;
    private TextField lastNameField;
    private TextField emailField;
    private TextField phoneField;
    private DatePicker dobPicker;
    private TextField addressField;
    private TextField emergencyContactField;
    private ComboBox<MembershipTier> tierComboBox;
    private ComboBox<String> paymentMethodComboBox;
    private PasswordField passwordField;
    private PasswordField confirmPasswordField;
    private TextField initialPaymentField;
    private Label costLabel;
    
    private Member registeredMember;
    private boolean success = false;
    
    public MemberRegistrationDialog() {
        this.stage = new Stage();
        this.memberService = new MemberService(DAOFactory.createMemberDAO(), DAOFactory.createUserDAO());
        this.membershipService = new MembershipService(
            DAOFactory.createMemberDAO(),
            DAOFactory.createMembershipTierDAO(),
            DAOFactory.createMembershipDAO(),
            new business.services.PaymentService(DAOFactory.createPaymentDAO()),
            new business.services.InvoiceService(DAOFactory.createInvoiceDAO())
        );
        
        initializeDialog();
    }
    
    private void initializeDialog() {
        stage.setTitle("Register New Member");
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(true);
        
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: white;");
        
        // Title
        Label titleLabel = new Label("Register New Member");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Form
        GridPane formGrid = createFormGrid();
        
        // Buttons
        HBox buttonBox = createButtonBox();
        
        content.getChildren().addAll(titleLabel, formGrid, buttonBox);
        
        // Wrap in ScrollPane for scrolling
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
        scrollPane.setStyle("-fx-background-color: white;");
        
        Scene scene = new Scene(scrollPane, 520, 650);
        scene.getStylesheets().add(getClass().getResource("/ui/resources/styles.css").toExternalForm());
        stage.setScene(scene);
    }
    
    private GridPane createFormGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(10));
        
        // Personal Information
        Label personalLabel = new Label("Personal Information");
        personalLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #3498db;");
        GridPane.setConstraints(personalLabel, 0, 0, 2, 1);
        
        // Username
        Label usernameLabel = new Label("Username:");
        GridPane.setConstraints(usernameLabel, 0, 1);
        usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        GridPane.setConstraints(usernameField, 1, 1);
        
        // Password
        Label passwordLabel = new Label("Password:");
        GridPane.setConstraints(passwordLabel, 0, 2);
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        GridPane.setConstraints(passwordField, 1, 2);
        
        // Confirm Password
        Label confirmPasswordLabel = new Label("Confirm Password:");
        GridPane.setConstraints(confirmPasswordLabel, 0, 3);
        confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm password");
        GridPane.setConstraints(confirmPasswordField, 1, 3);
        
        // First Name
        Label firstNameLabel = new Label("First Name:");
        GridPane.setConstraints(firstNameLabel, 0, 4);
        firstNameField = new TextField();
        firstNameField.setPromptText("Enter first name");
        GridPane.setConstraints(firstNameField, 1, 4);
        
        // Last Name
        Label lastNameLabel = new Label("Last Name:");
        GridPane.setConstraints(lastNameLabel, 0, 5);
        lastNameField = new TextField();
        lastNameField.setPromptText("Enter last name");
        GridPane.setConstraints(lastNameField, 1, 5);
        
        // Email
        Label emailLabel = new Label("Email:");
        GridPane.setConstraints(emailLabel, 0, 6);
        emailField = new TextField();
        emailField.setPromptText("Enter email address");
        GridPane.setConstraints(emailField, 1, 6);
        
        // Phone
        Label phoneLabel = new Label("Phone:");
        GridPane.setConstraints(phoneLabel, 0, 7);
        phoneField = new TextField();
        phoneField.setPromptText("Enter phone number");
        GridPane.setConstraints(phoneField, 1, 7);
        
        // Date of Birth
        Label dobLabel = new Label("Date of Birth:");
        GridPane.setConstraints(dobLabel, 0, 8);
        dobPicker = new DatePicker();
        dobPicker.setPromptText("Select date of birth");
        dobPicker.setValue(LocalDate.now().minusYears(25)); // Default to 25 years ago
        GridPane.setConstraints(dobPicker, 1, 8);
        
        // Address
        Label addressLabel = new Label("Address:");
        GridPane.setConstraints(addressLabel, 0, 9);
        addressField = new TextField();
        addressField.setPromptText("Enter address");
        GridPane.setConstraints(addressField, 1, 9);
        
        // Emergency Contact
        Label emergencyLabel = new Label("Emergency Contact:");
        GridPane.setConstraints(emergencyLabel, 0, 10);
        emergencyContactField = new TextField();
        emergencyContactField.setPromptText("Enter emergency contact");
        GridPane.setConstraints(emergencyContactField, 1, 10);
        
        // Membership Information
        Label membershipLabel = new Label("Membership Information");
        membershipLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #3498db;");
        GridPane.setConstraints(membershipLabel, 0, 11, 2, 1);
        
        // Membership Tier
        Label tierLabel = new Label("Membership Tier:");
        GridPane.setConstraints(tierLabel, 0, 12);
        tierComboBox = new ComboBox<>();
        loadMembershipTiers();
        tierComboBox.setOnAction(e -> updateCostDisplay());
        GridPane.setConstraints(tierComboBox, 1, 12);
        
        // Total Cost Display
        Label costTitleLabel = new Label("Total Fee:");
        GridPane.setConstraints(costTitleLabel, 0, 13);
        costLabel = new Label("$0.00");
        costLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #e67e22;");
        GridPane.setConstraints(costLabel, 1, 13);
        
        // Initial Payment
        Label initialPaymentLabel = new Label("Initial Payment:");
        GridPane.setConstraints(initialPaymentLabel, 0, 14);
        initialPaymentField = new TextField();
        initialPaymentField.setPromptText("Amount paid today");
        GridPane.setConstraints(initialPaymentField, 1, 14);
        
        // Payment Method
        Label paymentLabel = new Label("Payment Method:");
        GridPane.setConstraints(paymentLabel, 0, 15);
        paymentMethodComboBox = new ComboBox<>();
        paymentMethodComboBox.getItems().addAll("CreditCard", "DebitCard", "BankTransfer", "Cash");
        paymentMethodComboBox.setValue("CreditCard");
        GridPane.setConstraints(paymentMethodComboBox, 1, 15);
        
        grid.getChildren().addAll(
            personalLabel, usernameLabel, usernameField, passwordLabel, passwordField,
            confirmPasswordLabel, confirmPasswordField, firstNameLabel, firstNameField,
            lastNameLabel, lastNameField, emailLabel, emailField, phoneLabel, phoneField,
            dobLabel, dobPicker, addressLabel, addressField, emergencyLabel, emergencyContactField,
            membershipLabel, tierLabel, tierComboBox, costTitleLabel, costLabel, 
            initialPaymentLabel, initialPaymentField, paymentLabel, paymentMethodComboBox
        );
        
        updateCostDisplay();
        return grid;
    }
    
    private void updateCostDisplay() {
        MembershipTier tier = tierComboBox.getValue();
        if (tier != null) {
            java.math.BigDecimal total = tier.getMonthlyFee().multiply(new java.math.BigDecimal(tier.getDurationMonths()));
            costLabel.setText(String.format("$%.2f", total));
            initialPaymentField.setText(total.toString()); // Default to full payment
        }
    }
    
    private HBox createButtonBox() {
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button registerButton = new Button("Register Member");
        registerButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 10 20;");
        registerButton.setOnAction(e -> handleRegister());
        
        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 10 20;");
        cancelButton.setOnAction(e -> stage.close());
        
        buttonBox.getChildren().addAll(registerButton, cancelButton);
        return buttonBox;
    }
    
    private void loadMembershipTiers() {
        try {
            tierComboBox.getItems().clear();
            tierComboBox.getItems().addAll(membershipService.getAvailableTiers());
            if (!tierComboBox.getItems().isEmpty()) {
                tierComboBox.setValue(tierComboBox.getItems().get(0));
            }
        } catch (Exception e) {
            System.err.println("Error loading membership tiers: " + e.getMessage());
        }
    }
    
    private void handleRegister() {
        if (!validateForm()) {
            return;
        }
        
        try {
            // Create new member
            Member member = new Member();
            member.setUsername(usernameField.getText().trim());
            member.setPasswordHash(hashPassword(passwordField.getText()));
            member.setEmail(emailField.getText().trim());
            member.setPhoneNumber(phoneField.getText().trim());
            member.setFirstName(firstNameField.getText().trim());
            member.setLastName(lastNameField.getText().trim());
            member.setDateOfBirth(dobPicker.getValue());
            member.setAddress(addressField.getText().trim());
            member.setEmergencyContact(emergencyContactField.getText().trim());
            
            // Register member
            registeredMember = memberService.createMember(member);
            
            if (registeredMember != null) {
                // Create membership
                MembershipTier selectedTier = tierComboBox.getValue();
                java.math.BigDecimal initialPayment = new java.math.BigDecimal(initialPaymentField.getText().trim());
                
                business.models.Membership membership = membershipService.registerNewMembership(
                    registeredMember,
                    selectedTier.getTierId(),
                    selectedTier.getDurationMonths(),
                    paymentMethodComboBox.getValue(),
                    initialPayment
                );
                
                if (membership != null) {
                    success = true;
                    showAlert(Alert.AlertType.INFORMATION, "Success", 
                        "Member registered successfully!\n\n" +
                        "Name: " + registeredMember.getFullName() + "\n" +
                        "Email: " + registeredMember.getEmail() + "\n" +
                        "Membership: " + selectedTier.getTierName() + "\n" +
                        "Valid Until: " + membership.getEndDate());
                    stage.close();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to create membership for the member.");
                }
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to register member. Please check the details and try again.");
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Registration failed: " + e.getMessage());
        }
    }
    
    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();
        
        if (usernameField.getText().trim().isEmpty()) {
            errors.append("Username is required.\n");
        }
        
        if (passwordField.getText().isEmpty()) {
            errors.append("Password is required.\n");
        } else if (passwordField.getText().length() < 6) {
            errors.append("Password must be at least 6 characters.\n");
        }
        
        if (!passwordField.getText().equals(confirmPasswordField.getText())) {
            errors.append("Passwords do not match.\n");
        }
        
        if (firstNameField.getText().trim().isEmpty()) {
            errors.append("First name is required.\n");
        }
        
        if (lastNameField.getText().trim().isEmpty()) {
            errors.append("Last name is required.\n");
        }
        
        if (emailField.getText().trim().isEmpty()) {
            errors.append("Email is required.\n");
        } else if (!emailField.getText().contains("@")) {
            errors.append("Invalid email format.\n");
        }
        
        if (dobPicker.getValue() == null) {
            errors.append("Date of birth is required.\n");
        } else if (dobPicker.getValue().isAfter(LocalDate.now())) {
            errors.append("Date of birth cannot be in the future.\n");
        }
        
        if (tierComboBox.getValue() == null) {
            errors.append("Membership tier is required.\n");
        }

        try {
            String initialPayStr = initialPaymentField.getText().trim();
            if (initialPayStr.isEmpty()) {
                initialPaymentField.setText("0");
            } else {
                new java.math.BigDecimal(initialPayStr);
            }
        } catch (NumberFormatException e) {
            errors.append("Initial payment must be a valid number.\n");
        }
        
        if (errors.length() > 0) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", errors.toString());
            return false;
        }
        
        return true;
    }
    
    private String hashPassword(String password) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return password; // Fallback (not recommended for production)
        }
    }
    
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public boolean showAndWait() {
        stage.showAndWait();
        return success;
    }
    
    public Member getRegisteredMember() {
        return registeredMember;
    }
}
