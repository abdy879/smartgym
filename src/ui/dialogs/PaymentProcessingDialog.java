package ui.dialogs;

import business.models.Member;
import business.models.Payment;
import business.models.Membership;
import business.services.PaymentService;
import business.services.MemberService;
import business.services.MembershipService;
import business.services.InvoiceService;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Enhanced payment processing dialog with better UI/UX.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class PaymentProcessingDialog {
    
    private final Stage stage;
    private final PaymentService paymentService;
    private final MemberService memberService;
    private final MembershipService membershipService;
    
    // Form fields
    private ComboBox<Member> memberComboBox;
    private ComboBox<String> paymentTypeComboBox;
    private TextField amountField;
    private ComboBox<String> paymentMethodComboBox;
    private TextArea descriptionArea;
    private Label statusLabel;
    private ProgressBar progressBar;
    private Button processButton;
    
    private Payment processedPayment;
    private boolean success = false;
    
    public PaymentProcessingDialog() {
        this.stage = new Stage();
        this.paymentService = new PaymentService(DAOFactory.createPaymentDAO());
        this.memberService = new MemberService(DAOFactory.createMemberDAO(), DAOFactory.createUserDAO());
        this.membershipService = new MembershipService(
            DAOFactory.createMemberDAO(),
            DAOFactory.createMembershipTierDAO(),
            DAOFactory.createMembershipDAO(),
            new PaymentService(DAOFactory.createPaymentDAO()),
            new InvoiceService(DAOFactory.createInvoiceDAO())
        );
        
        initializeDialog();
    }
    
    private void initializeDialog() {
        stage.setTitle("Process Fee Payment");
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setResizable(true);
        
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: white;");
        
        // Title
        Label titleLabel = new Label("Process Fee Payment");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Form
        GridPane formGrid = createFormGrid();
        
        // Status section
        VBox statusBox = createStatusSection();
        
        // Buttons
        HBox buttonBox = createButtonBox();
        
        content.getChildren().addAll(titleLabel, formGrid, statusBox, buttonBox);
        
        // Wrap in ScrollPane for scrolling
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
        scrollPane.setStyle("-fx-background-color: white;");
        
        Scene scene = new Scene(scrollPane, 520, 500);
        scene.getStylesheets().add(getClass().getResource("/ui/resources/styles.css").toExternalForm());
        stage.setScene(scene);
    }
    
    private GridPane createFormGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(10));
        
        // Member Selection
        Label memberLabel = new Label("Member:");
        GridPane.setConstraints(memberLabel, 0, 0);
        memberComboBox = new ComboBox<>();
        loadMembers();
        memberComboBox.setOnAction(e -> updateAmountBasedOnSelection());
        GridPane.setConstraints(memberComboBox, 1, 0);
        
        // Payment Type
        Label typeLabel = new Label("Payment Type:");
        GridPane.setConstraints(typeLabel, 0, 1);
        paymentTypeComboBox = new ComboBox<>();
        paymentTypeComboBox.getItems().addAll(
            "Membership Fee", "Training Session", "Equipment Rental", 
            "Late Fee", "Other"
        );
        paymentTypeComboBox.setValue("Membership Fee");
        paymentTypeComboBox.setOnAction(e -> updateAmountBasedOnSelection());
        GridPane.setConstraints(paymentTypeComboBox, 1, 1);
        
        // Amount
        Label amountLabel = new Label("Amount ($):");
        GridPane.setConstraints(amountLabel, 0, 2);
        amountField = new TextField();
        amountField.setPromptText("0.00");
        amountField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*(\\.\\d*)?")) {
                amountField.setText(oldVal);
            }
        });
        GridPane.setConstraints(amountField, 1, 2);
        
        // Payment Method
        Label methodLabel = new Label("Payment Method:");
        GridPane.setConstraints(methodLabel, 0, 3);
        paymentMethodComboBox = new ComboBox<>();
        paymentMethodComboBox.getItems().addAll("CreditCard", "DebitCard", "BankTransfer", "Cash");
        paymentMethodComboBox.setValue("CreditCard");
        GridPane.setConstraints(paymentMethodComboBox, 1, 3);
        
        // Description
        Label descLabel = new Label("Description:");
        GridPane.setConstraints(descLabel, 0, 4);
        descriptionArea = new TextArea();
        descriptionArea.setPromptText("Enter payment description...");
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setWrapText(true);
        GridPane.setConstraints(descriptionArea, 1, 4);
        
        grid.getChildren().addAll(
            memberLabel, memberComboBox, typeLabel, paymentTypeComboBox,
            amountLabel, amountField, methodLabel, paymentMethodComboBox,
            descLabel, descriptionArea
        );
        
        return grid;
    }
    
    private VBox createStatusSection() {
        VBox statusBox = new VBox(10);
        statusBox.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 15; -fx-border-radius: 5;");
        
        Label statusTitle = new Label("Payment Status:");
        statusTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #495057;");
        
        statusLabel = new Label("Ready to process payment");
        statusLabel.setStyle("-fx-text-fill: #6c757d;");
        
        progressBar = new ProgressBar();
        progressBar.setVisible(false);
        progressBar.setPrefWidth(Double.MAX_VALUE);
        
        statusBox.getChildren().addAll(statusTitle, statusLabel, progressBar);
        return statusBox;
    }
    
    private HBox createButtonBox() {
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        
        processButton = new Button("Process Payment");
        processButton.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-padding: 10 20;");
        processButton.setOnAction(e -> processPayment());
        
        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-padding: 10 20;");
        cancelButton.setOnAction(e -> stage.close());
        
        buttonBox.getChildren().addAll(processButton, cancelButton);
        return buttonBox;
    }
    
    private void loadMembers() {
        try {
            List<Member> members = memberService.getAllMembers();
            memberComboBox.getItems().clear();
            memberComboBox.getItems().addAll(members);
            if (!members.isEmpty()) {
                memberComboBox.setValue(members.get(0));
            }
        } catch (Exception e) {
            System.err.println("Error loading members: " + e.getMessage());
        }
    }
    
    private void updateAmountBasedOnSelection() {
        Member selectedMember = memberComboBox.getValue();
        String paymentType = paymentTypeComboBox.getValue();
        
        if (selectedMember != null && paymentType != null) {
            try {
                // Use mock data for membership fee calculation
                if (paymentType.equals("Membership Fee")) {
                    amountField.setText("29.99");
                    descriptionArea.setText("Monthly membership fee for " + selectedMember.getFullName());
                } else if (paymentType.equals("Training Session")) {
                    amountField.setText("50.00");
                    descriptionArea.setText("Personal training session with trainer");
                } else if (paymentType.equals("Equipment Rental")) {
                    amountField.setText("10.00");
                    descriptionArea.setText("Equipment rental fee");
                } else {
                    descriptionArea.setText(paymentType + " payment for " + selectedMember.getFullName());
                }
            } catch (Exception e) {
                System.err.println("Error updating amount: " + e.getMessage());
            }
        }
    }
    
    private void processPayment() {
        if (!validateForm()) {
            return;
        }
        
        // Disable button and show progress
        processButton.setDisable(true);
        progressBar.setVisible(true);
        progressBar.setProgress(-1); // Indeterminate progress
        statusLabel.setText("Processing payment...");
        statusLabel.setStyle("-fx-text-fill: #007bff;");
        
        // Process in background thread
        new Thread(() -> {
            try {
                Member selectedMember = memberComboBox.getValue();
                BigDecimal amount = new BigDecimal(amountField.getText());
                String paymentMethod = paymentMethodComboBox.getValue();
                String description = descriptionArea.getText();
                
                // Process payment
                Payment payment = paymentService.processPayment(
                    selectedMember.getMemberId(),
                    amount,
                    paymentMethod,
                    description,
                    "1234-5678-9012-3456" // Dummy card for manual processing
                );
                
                // Update UI on JavaFX thread
                javafx.application.Platform.runLater(() -> {
                    progressBar.setVisible(false);
                    
                    if (payment != null && payment.isCompleted()) {
                        processedPayment = payment;
                        success = true;
                        statusLabel.setText("Payment processed successfully!");
                        statusLabel.setStyle("-fx-text-fill: #28a745;");
                        
                        showAlert(Alert.AlertType.INFORMATION, "Payment Successful", 
                            "Payment processed successfully!\n\n" +
                            "Member: " + selectedMember.getFullName() + "\n" +
                            "Amount: $" + amount + "\n" +
                            "Method: " + paymentMethod + "\n" +
                            "Transaction ID: " + payment.getTransactionId() + "\n" +
                            "Date: " + payment.getPaymentDate());
                        
                        stage.close();
                    } else {
                        statusLabel.setText("Payment failed!");
                        statusLabel.setStyle("-fx-text-fill: #dc3545;");
                        showAlert(Alert.AlertType.ERROR, "Payment Failed", 
                            "Payment processing failed. Please try again.");
                    }
                    
                    processButton.setDisable(false);
                });
                
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    progressBar.setVisible(false);
                    statusLabel.setText("Payment error!");
                    statusLabel.setStyle("-fx-text-fill: #dc3545;");
                    showAlert(Alert.AlertType.ERROR, "Payment Error", 
                        "Payment processing error: " + e.getMessage());
                    processButton.setDisable(false);
                });
            }
        }).start();
    }
    
    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();
        
        if (memberComboBox.getValue() == null) {
            errors.append("Please select a member.\n");
        }
        
        if (paymentTypeComboBox.getValue() == null) {
            errors.append("Please select a payment type.\n");
        }
        
        if (amountField.getText().trim().isEmpty()) {
            errors.append("Amount is required.\n");
        } else {
            try {
                BigDecimal amount = new BigDecimal(amountField.getText());
                if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                    errors.append("Amount must be greater than 0.\n");
                }
            } catch (NumberFormatException e) {
                errors.append("Invalid amount format.\n");
            }
        }
        
        if (paymentMethodComboBox.getValue() == null) {
            errors.append("Please select a payment method.\n");
        }
        
        if (errors.length() > 0) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", errors.toString());
            return false;
        }
        
        return true;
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
    
    public Payment getProcessedPayment() {
        return processedPayment;
    }
}
