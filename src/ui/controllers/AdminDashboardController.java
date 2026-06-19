package ui.controllers;

import business.models.*;
import business.services.*;
import data.dao.DAOFactory;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ui.dialogs.MemberRegistrationDialog;
import ui.dialogs.PaymentProcessingDialog;
import ui.models.MaintenanceAlertRecord;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileWriter;
import java.time.LocalDate;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import javafx.scene.chart.LineChart;
import javafx.scene.layout.HBox;
import data.dao.BookingDAO;
import data.dao.TrainerDAO;
import data.dao.EquipmentDAO;
import data.dao.MembershipDAO;

/**
 * Controller for the Admin Dashboard view.
 * Handles admin-specific operations and navigation.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class AdminDashboardController extends DashboardController implements Initializable {
    
    // UI Components for Dashboard
    @FXML private Label currentDateTimeLabel;
    @FXML private Label totalMembersLabel;
    @FXML private Label totalTrainersLabel;
    @FXML private Label totalEquipmentLabel;
    @FXML private Label monthlyRevenueLabel;
    @FXML private TableView<ActivityRecord> recentActivityTable;
    @FXML private TableColumn<ActivityRecord, String> activityTypeColumn;
    @FXML private TableColumn<ActivityRecord, String> activityDescriptionColumn;
    @FXML private TableColumn<ActivityRecord, String> activityDateColumn;
    @FXML private TableColumn<ActivityRecord, String> activityUserColumn;
    
    // UI Components for Member Management
    @FXML private VBox memberManagementContent;
    @FXML private TableView<Member> membersTable;
    @FXML private TableColumn<Member, Integer> memberIdColumn;
    @FXML private TableColumn<Member, String> memberNameColumn;
    @FXML private TableColumn<Member, String> memberEmailColumn;
    @FXML private TableColumn<Member, String> memberJoinDateColumn;
    @FXML private TableColumn<Member, String> memberStatusColumn;
    @FXML private TableColumn<Member, String> memberActionsColumn;
    @FXML private TextField memberSearchField;
    
    // Content containers
    @FXML private VBox dashboardContent;
    @FXML private VBox trainerAllocationContent;
    @FXML private VBox equipmentMonitoringContent;
    @FXML private VBox membershipRenewalContent;
    @FXML private VBox analyticsContent;

    // UC-13 controls
    @FXML private ComboBox<Booking> allocationBookingComboBox;
    @FXML private Label allocationResultLabel;

    // UC-05 controls
    @FXML private ComboBox<Equipment> monitorEquipmentComboBox;
    @FXML private ComboBox<String> monitorStatusComboBox;
    @FXML private Spinner<Integer> usageIncrementSpinner;
    @FXML private Label alertCountLabel;
    @FXML private TableView<MaintenanceAlertRecord> maintenanceAlertsTable;
    @FXML private TableColumn<MaintenanceAlertRecord, String> alertPriorityColumn;
    @FXML private TableColumn<MaintenanceAlertRecord, String> alertEquipmentColumn;
    @FXML private TableColumn<MaintenanceAlertRecord, String> alertMessageColumn;
    @FXML private TableColumn<MaintenanceAlertRecord, String> alertDateColumn;
    @FXML private TableColumn<MaintenanceAlertRecord, String> alertStatusColumn;
    @FXML private TableColumn<MaintenanceAlertRecord, String> alertActionsColumn;

    // UC-04 controls
    @FXML private ComboBox<Membership> renewalMembershipComboBox;
    @FXML private ComboBox<Integer> renewalMonthsComboBox;
    @FXML private ComboBox<String> renewalPaymentMethodComboBox;
    @FXML private Label renewalStatusLabel;

    // UC-14 controls
    @FXML private PieChart tierDistributionChart;
    @FXML private BarChart<String, Number> bookingTypeChart;
    @FXML private LineChart<String, Number> revenueTrendChart;
    @FXML private DatePicker analyticsStartDate;
    @FXML private DatePicker analyticsEndDate;
    @FXML private ComboBox<String> analyticsTierFilter;
    @FXML private ComboBox<String> analyticsDataType;
    @FXML private ComboBox<String> chartTypeSelector;
    @FXML private Label analyticsTotalMembers;
    @FXML private Label analyticsActiveMembers;
    @FXML private Label analyticsMonthlyRevenue;
    @FXML private Label analyticsNewMembers;
    @FXML private Label analyticsMemberGrowth;
    @FXML private Label analyticsActivePercentage;
    @FXML private Label analyticsRevenueGrowth;
    @FXML private Label analyticsNewMemberTrend;
    @FXML private TextArea analyticsSummaryText;
    @FXML private Label analyticsSummaryLabel;
    
    // Services
    private final AnalyticsService analyticsService;
    private final MemberService memberService;
    private final MembershipService membershipService;
    private final MembershipRenewalService renewalService;
    private final EquipmentUsageMonitoringService usageMonitoringService;
    private final TrainerAllocationService trainerAllocationService;
    
    // DAOs
    private final BookingDAO bookingDAO;
    private final TrainerDAO trainerDAO;
    private final EquipmentDAO equipmentDAO;
    private final MembershipDAO membershipDAO;
    
    private Map<String, Object> currentAnalytics;

    /**
     * Constructor
     */
    public AdminDashboardController() {
        this.bookingDAO = DAOFactory.createBookingDAO();
        this.trainerDAO = DAOFactory.createTrainerDAO();
        this.equipmentDAO = DAOFactory.createEquipmentDAO();
        this.membershipDAO = DAOFactory.createMembershipDAO();
        this.analyticsService = new AnalyticsService(
            DAOFactory.createMemberDAO(),
            DAOFactory.createMembershipDAO(),
            DAOFactory.createMembershipTierDAO(),
            DAOFactory.createPaymentDAO(),
            DAOFactory.createBookingDAO()
        );
        this.memberService = new MemberService(DAOFactory.createMemberDAO(), DAOFactory.createUserDAO());
        this.membershipService = new MembershipService(
            DAOFactory.createMemberDAO(),
            DAOFactory.createMembershipTierDAO(),
            DAOFactory.createMembershipDAO(),
            new PaymentService(DAOFactory.createPaymentDAO()),
            new InvoiceService(DAOFactory.createInvoiceDAO())
        );
        this.renewalService = new MembershipRenewalService(
            DAOFactory.createMembershipDAO(),
            DAOFactory.createMembershipTierDAO(),
            new PaymentService(DAOFactory.createPaymentDAO()),
            new InvoiceService(DAOFactory.createInvoiceDAO())
        );
        this.usageMonitoringService = new EquipmentUsageMonitoringService(
            DAOFactory.createEquipmentDAO(),
            DAOFactory.createMaintenanceAlertDAO()
        );
        this.trainerAllocationService = new TrainerAllocationService(
            DAOFactory.createTrainerDAO(),
            DAOFactory.createBookingDAO()
        );
    }
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize table columns
        initializeTables();
        initializeUcControls();
        initializeAnalyticsControls();
        
        // Start date/time update timer
        startDateTimeUpdate();

        // Set initial values
        if (monthlyRevenueLabel != null) monthlyRevenueLabel.setText("$0.00");
    }
    
    @Override
    protected void initializeDashboard() {
        // Load dashboard data
        loadDashboardData();
    }
    
    /**
     * Initializes table columns
     */
    private void initializeTables() {
        // Recent Activity Table
        activityTypeColumn.setCellValueFactory(data -> data.getValue().typeProperty());
        activityDescriptionColumn.setCellValueFactory(data -> data.getValue().descriptionProperty());
        activityDateColumn.setCellValueFactory(data -> data.getValue().dateProperty());
        activityUserColumn.setCellValueFactory(data -> data.getValue().userProperty());
        
        // Members Table
        memberIdColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getMemberId()));
        memberNameColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getFullName()));
        memberEmailColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getEmail()));
        memberJoinDateColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getJoinDate() != null ? data.getValue().getJoinDate().toString() : ""));
        memberStatusColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().isActive() ? "Active" : "Inactive"));
        
        memberActionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button cancelNowBtn = new Button("Cancel Now");
            
            {
                cancelNowBtn.getStyleClass().add("danger-button");
                cancelNowBtn.setStyle("-fx-font-size: 11px;");
                cancelNowBtn.setOnAction(event -> {
                    Member member = getTableView().getItems().get(getIndex());
                    forceCancelMembership(member);
                });
            }
            
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Member member = (Member) getTableRow().getItem();
                    boolean hasPending = false;
                    try {
                        java.util.List<business.models.Membership> memberships = membershipService.getMemberMemberships(member.getMemberId());
                        if (memberships != null) {
                            for (business.models.Membership m : memberships) {
                                if ("Pending Cancellation".equals(m.getStatus())) {
                                    hasPending = true;
                                    break;
                                }
                            }
                        }
                    } catch(Exception e) {}
                    
                    if (hasPending) {
                        setGraphic(cancelNowBtn);
                    } else {
                        setGraphic(null);
                    }
                }
            }
        });
        
        // Maintenance Alerts Table
        alertPriorityColumn.setCellValueFactory(new PropertyValueFactory<>("priority"));
        alertEquipmentColumn.setCellValueFactory(new PropertyValueFactory<>("equipmentName"));
        alertMessageColumn.setCellValueFactory(new PropertyValueFactory<>("message"));
        alertDateColumn.setCellValueFactory(new PropertyValueFactory<>("alertDate"));
        alertStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        // Add resolve button to maintenance alerts
        alertActionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button resolveButton = new Button("Resolve");
            private final Button detailsButton = new Button("Details");
            private final HBox container = new HBox(5, resolveButton, detailsButton);
            
            {
                resolveButton.getStyleClass().add("success-button");
                resolveButton.setStyle("-fx-font-size: 11px;");
                resolveButton.setOnAction(event -> {
                    MaintenanceAlertRecord record = getTableView().getItems().get(getIndex());
                    resolveMaintenanceAlert(record.getAlertId());
                });
                
                detailsButton.getStyleClass().add("secondary-button");
                detailsButton.setStyle("-fx-font-size: 11px;");
                detailsButton.setOnAction(event -> {
                    MaintenanceAlertRecord record = getTableView().getItems().get(getIndex());
                    viewMaintenanceAlertDetails(record);
                });
            }
            
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(container);
                }
            }
        });
    }
    
    /**
     * Loads dashboard data
     */
    private void loadDashboardData() {
        try {
            // Load analytics data
            var analytics = analyticsService.getMembershipAnalytics();
            
            totalMembersLabel.setText(String.valueOf(analytics.get("totalMembers")));
            totalTrainersLabel.setText(String.valueOf(trainerDAO.count()));
            totalEquipmentLabel.setText(String.valueOf(equipmentDAO.count()));
            
            // Monthly revenue
            var revenueAnalytics = (java.util.Map<String, Object>) analytics.get("revenueAnalytics");
            monthlyRevenueLabel.setText("$" + revenueAnalytics.get("monthlyRevenue"));
            
            // Load recent activity
            loadRecentActivity();
            
        } catch (Exception e) {
            System.err.println("Error loading dashboard data: " + e.getMessage());
        }
    }
    
    /**
     * Loads recent activity
     */
    private void loadRecentActivity() {
        // Mock data for demonstration
        recentActivityTable.getItems().addAll(
            new ActivityRecord("Membership", "New member registered", LocalDateTime.now().minusMinutes(30), "john_doe"),
            new ActivityRecord("Payment", "Monthly payment processed", LocalDateTime.now().minusHours(2), "jane_smith"),
            new ActivityRecord("Booking", "Training session booked", LocalDateTime.now().minusHours(3), "mike_johnson")
        );
    }
    
    /**
     * Starts date/time update timer
     */
    private void startDateTimeUpdate() {
        java.util.Timer timer = new java.util.Timer();
        timer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                javafx.application.Platform.runLater(() -> {
                    currentDateTimeLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                });
            }
        }, 0, 1000);
    }
    
    // Navigation Methods
    @FXML
    private void showDashboard(ActionEvent event) {
        hideAllContent();
        dashboardContent.setVisible(true);
        dashboardContent.setManaged(true);
        loadDashboardData();
    }
    
    @FXML
    private void showMemberManagement(ActionEvent event) {
        hideAllContent();
        memberManagementContent.setVisible(true);
        memberManagementContent.setManaged(true);
        loadMembers();
    }
    
    @FXML
    private void showTrainerManagement(ActionEvent event) {
        hideAllContent();
        trainerAllocationContent.setVisible(true);
        trainerAllocationContent.setManaged(true);
        loadAllocationBookings();
    }
    
    @FXML
    private void showEquipmentManagement(ActionEvent event) {
        hideAllContent();
        equipmentMonitoringContent.setVisible(true);
        equipmentMonitoringContent.setManaged(true);
        loadEquipmentMonitoringData();
    }
    
    @FXML
    private void showMembershipAnalytics(ActionEvent event) {
        hideAllContent();
        analyticsContent.setVisible(true);
        analyticsContent.setManaged(true);
        refreshAnalyticsView(event);
    }
    
    @FXML
    private void showMaintenanceAlerts(ActionEvent event) {
        showEquipmentManagement(event);
    }
    
    @FXML
    private void showPaymentHistory(ActionEvent event) {
        hideAllContent();
        membershipRenewalContent.setVisible(true);
        membershipRenewalContent.setManaged(true);
        loadRenewalData();
    }
    
    // Action Methods
    @FXML
    private void registerNewMember(ActionEvent event) {
        try {
            MemberRegistrationDialog dialog = new MemberRegistrationDialog();
            boolean success = dialog.showAndWait();
            
            if (success) {
                Member registeredMember = dialog.getRegisteredMember();
                showInfo("Success", "New member registered successfully!\n\n" +
                    "Name: " + registeredMember.getFullName() + "\n" +
                    "Email: " + registeredMember.getEmail() + "\n" +
                    "Join Date: " + registeredMember.getJoinDate());
                
                // Refresh data
                loadDashboardData();
                loadMembers();
            }
        } catch (Exception e) {
            showError("Registration error: " + e.getMessage());
        }
    }
    
    @FXML
    private void processFeePayment(ActionEvent event) {
        try {
            PaymentProcessingDialog dialog = new PaymentProcessingDialog();
            boolean success = dialog.showAndWait();
            
            if (success) {
                Payment processedPayment = dialog.getProcessedPayment();
                showInfo("Payment Processed", 
                    "Payment processed successfully!\n\n" +
                    "Transaction ID: " + processedPayment.getTransactionId() + "\n" +
                    "Amount: $" + processedPayment.getAmount() + "\n" +
                    "Method: " + processedPayment.getPaymentMethod() + "\n" +
                    "Status: " + processedPayment.getPaymentStatus());
                
                // Refresh dashboard data
                loadDashboardData();
            }
        } catch (Exception e) {
            showError("Payment processing error: " + e.getMessage());
        }
    }
    
    @FXML
    private void addEquipment(ActionEvent event) {
        showInfo("Add Equipment", "Add equipment feature coming soon!");
    }
    
    @FXML
    private void generateReports(ActionEvent event) {
        showInfo("Generate Reports", "Report generation feature coming soon!");
    }
    
    @FXML
    private void viewMaintenance(ActionEvent event) {
        showInfo("View Maintenance", "Maintenance view feature coming soon!");
    }
    
    @FXML
    private void addMember(ActionEvent event) {
        showInfo("Add Member", "Add member feature coming soon!");
    }
    
    @FXML
    private void refreshMembers(ActionEvent event) {
        loadMembers();
    }
    
    @FXML
    private void searchMembers(ActionEvent event) {
        String searchTerm = memberSearchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadMembers();
        } else {
            // Search members
            try {
                List<Member> members = memberService.searchMembers(searchTerm);
                membersTable.getItems().setAll(members);
            } catch (Exception e) {
                showError("Error searching members: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void handleLogout(ActionEvent event) {
        logout();
    }
    
    // Helper Methods
    private void hideAllContent() {
        dashboardContent.setVisible(false);
        dashboardContent.setManaged(false);
        memberManagementContent.setVisible(false);
        memberManagementContent.setManaged(false);
        if (trainerAllocationContent != null) {
            trainerAllocationContent.setVisible(false);
            trainerAllocationContent.setManaged(false);
        }
        if (equipmentMonitoringContent != null) {
            equipmentMonitoringContent.setVisible(false);
            equipmentMonitoringContent.setManaged(false);
        }
        if (membershipRenewalContent != null) {
            membershipRenewalContent.setVisible(false);
            membershipRenewalContent.setManaged(false);
        }
        if (analyticsContent != null) {
            analyticsContent.setVisible(false);
            analyticsContent.setManaged(false);
        }
    }
    
    private void loadMembers() {
        try {
            List<Member> members = memberService.getAllMembers();
            // Filter to only show active members as per requirement to "remove their record from admin panel"
            List<Member> activeMembers = members.stream()
                .filter(Member::isActive)
                .collect(java.util.stream.Collectors.toList());
            membersTable.getItems().setAll(activeMembers);
        } catch (Exception e) {
            showError("Error loading members: " + e.getMessage());
        }
    }

    private void forceCancelMembership(Member member) {
        try {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Cancellation");
            alert.setHeaderText("Immediately cancel membership for " + member.getFullName() + "?");
            alert.setContentText("This will immediately revoke their login access and remove them from the active members list.");
            
            java.util.Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                // Set pending memberships to cancelled
                List<business.models.Membership> memberships = membershipService.getMemberMemberships(member.getMemberId());
                for (business.models.Membership m : memberships) {
                    if ("Pending Cancellation".equals(m.getStatus())) {
                        m.setStatus("Cancelled");
                        membershipDAO.update(m);
                    }
                }
                
                // Snatch login access
                data.dao.UserDAO userDAO = data.dao.DAOFactory.createUserDAO();
                userDAO.setUserActiveStatus(member.getUserId(), false);
                
                showSuccess("Member access revoked successfully.");
                loadDashboardData();
                loadMembers();
            }
        } catch (Exception e) {
            showError("Error revoking access: " + e.getMessage());
        }
    }
    
    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private int getAsInt(Map<String, Object> map, String key, int defaultValue) {
        Object val = map.get(key);
        if (val instanceof Number) return ((Number) val).intValue();
        return defaultValue;
    }

    private double getAsDouble(Map<String, Object> map, String key, double defaultValue) {
        Object val = map.get(key);
        if (val instanceof Number) return ((Number) val).doubleValue();
        return defaultValue;
    }
    
    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void initializeUcControls() {
        if (monitorStatusComboBox != null) {
            monitorStatusComboBox.getItems().setAll("Available", "InUse", "Reserved", "Maintenance");
            monitorStatusComboBox.setValue("Available");
        }
        if (usageIncrementSpinner != null) {
            usageIncrementSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 200, 10));
        }
        if (renewalMonthsComboBox != null) {
            renewalMonthsComboBox.getItems().setAll(1, 3, 6, 12);
            renewalMonthsComboBox.setValue(1);
        }
        if (renewalPaymentMethodComboBox != null) {
            renewalPaymentMethodComboBox.getItems().setAll("Cash", "CreditCard", "DebitCard", "BankTransfer");
            renewalPaymentMethodComboBox.setValue("CreditCard");
        }
    }

    private void initializeAnalyticsControls() {
        if (analyticsTierFilter != null) {
            analyticsTierFilter.getItems().setAll("All", "Basic", "Premium", "Elite");
            analyticsTierFilter.setValue("All");
        }
        if (chartTypeSelector != null) {
            chartTypeSelector.getItems().setAll("Revenue Trend", "Member Growth");
            chartTypeSelector.setValue("Revenue Trend");
        }
        if (analyticsDataType != null) {
            analyticsDataType.getItems().setAll("All", "Memberships", "Bookings", "Revenue");
            analyticsDataType.setValue("All");
        }
        
        // Set default date range (last 30 days)
        if (analyticsStartDate != null && analyticsEndDate != null) {
            analyticsEndDate.setValue(LocalDate.now());
            analyticsStartDate.setValue(LocalDate.now().minusDays(30));
        }
    }

    @FXML
    private void findSubstituteTrainer(ActionEvent event) {
        try {
            Booking booking = allocationBookingComboBox.getValue();
            if (booking == null || booking.getTrainerId() == null) {
                showError("Select a scheduled training booking.");
                return;
            }
            Trainer currentTrainer = trainerDAO.findById(booking.getTrainerId());
            if (currentTrainer == null) {
                showError("Current trainer not found.");
                return;
            }

            var result = trainerAllocationService.allocateSubstitute(
                currentTrainer.getTrainerId(),
                currentTrainer.getSpecialization(),
                booking.getStartDateTime(),
                booking.getEndDateTime()
            );
            if (result.ok()) {
                allocationResultLabel.setText("Candidate: " + result.substitute().getFullName() + " (" + result.substitute().getSpecialization() + ")");
                allocationResultLabel.setUserData(result.substitute().getTrainerId());
            } else {
                allocationResultLabel.setText(result.message());
                allocationResultLabel.setUserData(null);
            }
        } catch (Exception e) {
            showError("Failed to find substitute: " + e.getMessage());
        }
    }

    @FXML
    private void assignSubstituteTrainer(ActionEvent event) {
        try {
            Booking booking = allocationBookingComboBox.getValue();
            Object substituteIdObj = allocationResultLabel.getUserData();
            if (booking == null || substituteIdObj == null) {
                showError("Find a substitute trainer first.");
                return;
            }
            int substituteId = (int) substituteIdObj;
            boolean ok = trainerAllocationService.reassignSession(booking.getBookingId(), substituteId);
            if (ok) {
                showInfo("Trainer Allocation", "Session reassigned successfully and notifications queued.");
                loadAllocationBookings();
            } else {
                showError("Failed to reassign session.");
            }
        } catch (Exception e) {
            showError("Reassignment error: " + e.getMessage());
        }
    }

    @FXML
    private void processEquipmentEvent(ActionEvent event) {
        try {
            Equipment equipment = monitorEquipmentComboBox.getValue();
            if (equipment == null) {
                showError("Select equipment.");
                return;
            }
            String status = monitorStatusComboBox.getValue();
            int increment = usageIncrementSpinner.getValue();
            var result = usageMonitoringService.processUsageEvent(equipment.getEquipmentId(), status, increment);
            
            if (!result.ok()) {
                showError(result.message());
                return;
            }

            showSuccess("Equipment event processed successfully!");
            loadEquipmentMonitoringData(); // This also refreshes maintenance alerts
        } catch (Exception e) {
            showError("Equipment event failed: " + e.getMessage());
        }
    }

    @FXML
    private void refreshMaintenanceAlerts(ActionEvent event) {
        try {
            List<business.models.MaintenanceAlert> alerts = DAOFactory.createMaintenanceAlertDAO().findOpenAlertsOrderByPriority();
            List<MaintenanceAlertRecord> alertRecords = new ArrayList<>();
            
            for (business.models.MaintenanceAlert alert : alerts) {
                String equipmentName = "Unknown Equipment";
                try {
                    Equipment equipment = DAOFactory.createEquipmentDAO().findById(alert.getEquipmentId());
                    if (equipment != null) {
                        equipmentName = equipment.getName();
                    }
                } catch (Exception e) {
                    System.err.println("Error loading equipment for alert: " + e.getMessage());
                }
                
                MaintenanceAlertRecord record = new MaintenanceAlertRecord(
                    alert.getAlertId(),
                    alert.getPriority(),
                    equipmentName,
                    alert.getMessage(),
                    alert.getAlertDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    alert.getStatus()
                );
                alertRecords.add(record);
            }
            
            maintenanceAlertsTable.getItems().setAll(alertRecords);
            alertCountLabel.setText(alertRecords.size() + " Active");
            
            // Set up table columns
            alertPriorityColumn.setCellValueFactory(data -> data.getValue().priorityProperty());
            alertEquipmentColumn.setCellValueFactory(data -> data.getValue().equipmentNameProperty());
            alertMessageColumn.setCellValueFactory(data -> data.getValue().messageProperty());
            alertDateColumn.setCellValueFactory(data -> data.getValue().alertDateProperty());
            alertStatusColumn.setCellValueFactory(data -> data.getValue().statusProperty());
            
            // Add action buttons for alerts
            alertActionsColumn.setCellFactory(param -> new TableCell<>() {
                private final Button resolveButton = new Button("Resolve");
                private final Button viewButton = new Button("View");
                
                {
                    resolveButton.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 11px;");
                    viewButton.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-size: 11px; margin-right: 5px;");
                    
                    HBox buttonBox = new HBox(5, viewButton, resolveButton);
                    
                    resolveButton.setOnAction(event -> {
                        MaintenanceAlertRecord record = getTableView().getItems().get(getIndex());
                        resolveMaintenanceAlert(record.getAlertId());
                    });
                    
                    viewButton.setOnAction(event -> {
                        MaintenanceAlertRecord record = getTableView().getItems().get(getIndex());
                        viewMaintenanceAlertDetails(record);
                    });
                }
                
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        HBox buttonBox = new HBox(5, viewButton, resolveButton);
                        setGraphic(buttonBox);
                    }
                }
            });
            
            if (alertRecords.isEmpty()) {
                showInfo("Maintenance Alerts", "No active maintenance alerts found.");
            }
            
        } catch (Exception e) {
            showError("Failed to refresh alerts: " + e.getMessage());
        }
    }
    
    private void resolveMaintenanceAlert(int alertId) {
        try {
            boolean success = usageMonitoringService.resolveMaintenance(alertId);
            if (success) {
                showSuccess("Maintenance alert resolved successfully and equipment is now Available!");
                refreshMaintenanceAlerts(null); // Refresh the table
                loadEquipmentMonitoringData(); // Refresh the equipment list too
            } else {
                showError("Failed to resolve maintenance alert.");
            }
        } catch (Exception e) {
            showError("Error resolving alert: " + e.getMessage());
        }
    }
    
    private void viewMaintenanceAlertDetails(MaintenanceAlertRecord record) {
        String details = "Alert Details:\n\n" +
            "Priority: " + record.getPriority() + "\n" +
            "Equipment: " + record.getEquipmentName() + "\n" +
            "Message: " + record.getMessage() + "\n" +
            "Date: " + record.getAlertDate() + "\n" +
            "Status: " + record.getStatus();
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Maintenance Alert Details");
        alert.setHeaderText(null);
        alert.setContentText(details);
        alert.showAndWait();
    }
    
    @FXML
    private void generateTestAlert(ActionEvent event) {
        try {
            Equipment selectedEquipment = monitorEquipmentComboBox.getValue();
            if (selectedEquipment == null) {
                showError("Please select equipment to generate test alert.");
                return;
            }
            
            business.models.MaintenanceAlert testAlert = new business.models.MaintenanceAlert();
            testAlert.setEquipmentId(selectedEquipment.getEquipmentId());
            testAlert.setMessage("Test alert generated for " + selectedEquipment.getName());
            testAlert.setPriority("Medium");
            testAlert.setStatus("Open");
            
            business.models.MaintenanceAlert created = DAOFactory.createMaintenanceAlertDAO().create(testAlert);
            if (created != null) {
                showSuccess("Test alert generated successfully!");
                refreshMaintenanceAlerts(null);
            } else {
                showError("Failed to generate test alert.");
            }
        } catch (Exception e) {
            showError("Error generating test alert: " + e.getMessage());
        }
    }

    @FXML
    private void processMembershipRenewal(ActionEvent event) {
        try {
            Membership membership = renewalMembershipComboBox.getValue();
            Integer months = renewalMonthsComboBox.getValue();
            String paymentMethod = renewalPaymentMethodComboBox.getValue();
            if (membership == null || months == null || paymentMethod == null) {
                showError("Select membership, months, and payment method.");
                return;
            }
            var result = renewalService.processRenewal(membership.getMembershipId(), months, paymentMethod);
            renewalStatusLabel.setText(result.message());
            if (result.ok()) {
                loadRenewalData();
            }
        } catch (Exception e) {
            showError("Renewal failed: " + e.getMessage());
        }
    }

    @FXML
    private void refreshAnalyticsView(ActionEvent event) {
        try {
            currentAnalytics = analyticsService.getMembershipAnalytics();
            updateAnalyticsDisplay(currentAnalytics);
        } catch (Exception e) {
            showError("Failed to refresh analytics: " + e.getMessage());
        }
    }
    
    @FXML
    private void applyAnalyticsFilters(ActionEvent event) {
        try {
            LocalDate start = analyticsStartDate.getValue();
            LocalDate end = analyticsEndDate.getValue();
            String tierFilter = analyticsTierFilter.getValue();
            String dataType = analyticsDataType.getValue();
            
            currentAnalytics = analyticsService.getFilteredAnalytics(start, end, tierFilter, dataType);
            
            updateAnalyticsDisplay(currentAnalytics);
            showSuccess("Filters applied successfully!");
        } catch (Exception e) {
            showError("Failed to apply filters: " + e.getMessage());
        }
    }
    
    @FXML
    private void resetAnalyticsFilters(ActionEvent event) {
        try {
            analyticsStartDate.setValue(null);
            analyticsEndDate.setValue(null);
            analyticsTierFilter.setValue("All");
            analyticsDataType.setValue("All");
            
            refreshAnalyticsView(event);
            showSuccess("Filters reset successfully!");
        } catch (Exception e) {
            showError("Failed to reset filters: " + e.getMessage());
        }
    }
    
    @FXML
    private void toggleChartView(ActionEvent event) {
        try {
            String currentChartType = chartTypeSelector.getValue();
            if ("Revenue Trend".equals(currentChartType)) {
                loadRevenueTrendChart();
            } else {
                loadMemberGrowthChart();
            }
        } catch (Exception e) {
            showError("Failed to toggle chart view: " + e.getMessage());
        }
    }
    
    private void updateAnalyticsDisplay(Map<String, Object> analytics) {
        if (analytics == null) return;
        this.currentAnalytics = analytics;
        try {
            int totalMembers = getAsInt(analytics, "totalMembers", 0);
            int activeMembers = getAsInt(analytics, "activeMembers", 0);
            int newMembers = getAsInt(analytics, "newMembers", 0);
            
            Map<String, Object> revenue = (Map<String, Object>) analytics.getOrDefault("revenueAnalytics", new java.util.HashMap<String, Object>());
            double monthlyRevenue = getAsDouble(revenue, "monthlyRevenue", 0.0);
            
            analyticsTotalMembers.setText(String.valueOf(totalMembers));
            analyticsActiveMembers.setText(String.valueOf(activeMembers));
            analyticsMonthlyRevenue.setText(String.format("$%.2f", monthlyRevenue));
            analyticsNewMembers.setText(String.valueOf(newMembers));
            
            double activePercentage = totalMembers > 0 ? (activeMembers * 100.0 / totalMembers) : 0;
            analyticsActivePercentage.setText(String.format("%.1f%%", activePercentage));
            
            Map<String, Integer> tierDistribution = (Map<String, Integer>) analytics.get("tierDistribution");
            Map<String, Object> bookingAnalytics = (Map<String, Object>) analytics.get("bookingAnalytics");
            Map<String, Integer> bookingType = (Map<String, Integer>) bookingAnalytics.get("typeDistribution");

            tierDistributionChart.getData().clear();
            for (Map.Entry<String, Integer> entry : tierDistribution.entrySet()) {
                tierDistributionChart.getData().add(new PieChart.Data(entry.getKey(), entry.getValue()));
            }

            bookingTypeChart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Booking Types");
            for (Map.Entry<String, Integer> entry : bookingType.entrySet()) {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            }
            bookingTypeChart.getData().add(series);
            
            loadRevenueTrendChart();
            
            String summary = String.format(
                "=== MEMBERSHIP ANALYTICS SUMMARY ===\n\n" +
                "📊 OVERVIEW:\n" +
                "• Total Members: %d\n" +
                "• Active Members: %d (%.1f%%)\n" +
                "• Monthly Revenue: $%.2f\n" +
                "• New Members (This Month): %d\n\n" +
                "📈 MEMBERSHIP DISTRIBUTION:\n",
                totalMembers, activeMembers, activePercentage, monthlyRevenue, newMembers
            );
            
            for (Map.Entry<String, Integer> entry : tierDistribution.entrySet()) {
                summary += String.format("• %s: %d members\n", entry.getKey(), entry.getValue());
            }
            
            summary += String.format(
                "\n📋 BOOKING STATISTICS:\n" +
                "• Total Bookings: %d\n" +
                "• Training Sessions: %d\n" +
                "• Equipment Reservations: %d\n\n" +
                "💰 REVENUE BREAKDOWN:\n" +
                "• Membership Fees: $%.2f\n" +
                "• Training Sessions: $%.2f\n" +
                "• Equipment Rentals: $%.2f\n\n" +
                "📅 DATA PERIOD: %s to %s",
                bookingAnalytics.get("totalBookings"),
                bookingAnalytics.get("trainingSessions"),
                bookingAnalytics.get("equipmentReservations"),
                revenue.get("membershipRevenue"),
                revenue.get("trainingRevenue"),
                revenue.get("equipmentRevenue"),
                analytics.get("periodStart"),
                analytics.get("periodEnd")
            );
            
            analyticsSummaryText.setText(summary);
            
        } catch (Exception e) {
            System.err.println("Error updating analytics display: " + e.getMessage());
        }
    }
    
    private void loadRevenueTrendChart() {
        try {
            Map<String, Double> revenueTrend = (Map<String, Double>) currentAnalytics.get("revenueTrend");
            revenueTrendChart.getData().clear();
            revenueTrendChart.setTitle("Revenue Trend (" + currentAnalytics.get("periodStart") + " to " + currentAnalytics.get("periodEnd") + ")");
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Revenue");
            for (Map.Entry<String, Double> entry : revenueTrend.entrySet()) {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            }
            revenueTrendChart.getData().add(series);
        } catch (Exception e) {
            System.err.println("Error loading revenue trend chart: " + e.getMessage());
        }
    }
    
    private void loadMemberGrowthChart() {
        try {
            Map<String, Integer> memberGrowth = (Map<String, Integer>) currentAnalytics.get("memberGrowth");
            revenueTrendChart.getData().clear();
            revenueTrendChart.setTitle("Member Growth (" + currentAnalytics.get("periodStart") + " to " + currentAnalytics.get("periodEnd") + ")");
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("New Members");
            for (Map.Entry<String, Integer> entry : memberGrowth.entrySet()) {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            }
            revenueTrendChart.getData().add(series);
        } catch (Exception e) {
            System.err.println("Error loading member growth chart: " + e.getMessage());
        }
    }

    @FXML
    private void exportAnalyticsCsv(ActionEvent event) {
        if (currentAnalytics == null) return;
        try {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Export Analytics CSV");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV files", "*.csv"));
            chooser.setInitialFileName("MuscleForge_Analytics_" + LocalDate.now() + ".csv");
            File file = chooser.showSaveDialog(currentDateTimeLabel.getScene().getWindow());
            if (file == null) return;
            
            try (FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
                writer.write("MuscleForge Analytics Report\n");
                writer.write("Period," + currentAnalytics.get("periodStart") + " to " + currentAnalytics.get("periodEnd") + "\n\n");
                
                writer.write("Category,Metric,Value\n");
                writer.write("Overview,Total Members," + currentAnalytics.get("totalMembers") + "\n");
                writer.write("Overview,Active Members," + currentAnalytics.get("activeMembers") + "\n");
                writer.write("Overview,New Members," + currentAnalytics.get("newMembers") + "\n");
                
                Map<String, Object> revenue = (Map<String, Object>) currentAnalytics.get("revenueAnalytics");
                writer.write("Revenue,Period Revenue," + revenue.get("monthlyRevenue") + "\n");
                writer.write("Revenue,Total Revenue," + revenue.get("totalRevenue") + "\n");
                
                Map<String, Integer> tiers = (Map<String, Integer>) currentAnalytics.get("tierDistribution");
                for (Map.Entry<String, Integer> entry : tiers.entrySet()) {
                    writer.write("Membership Tier," + entry.getKey() + "," + entry.getValue() + "\n");
                }
            }
            showInfo("Export Successful", "Analytics data exported to CSV.");
        } catch (Exception e) {
            showError("CSV export failed: " + e.getMessage());
        }
    }

    @FXML
    private void exportAnalyticsPdf(ActionEvent event) {
        if (currentAnalytics == null) return;
        try {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Export Analytics PDF");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF files", "*.pdf"));
            chooser.setInitialFileName("MuscleForge_Report_" + LocalDate.now() + ".pdf");
            File file = chooser.showSaveDialog(currentDateTimeLabel.getScene().getWindow());
            if (file == null) return;
            
            StringBuilder content = new StringBuilder();
            content.append("==========================================\n");
            content.append("       MUSCLEFORGE GYM ANALYTICS REPORT    \n");
            content.append("==========================================\n\n");
            content.append("Period: ").append(currentAnalytics.get("periodStart")).append(" to ").append(currentAnalytics.get("periodEnd")).append("\n");
            content.append("Generated On: ").append(LocalDateTime.now()).append("\n\n");
            
            content.append("--- OVERVIEW ---\n");
            content.append("Total Members: ").append(currentAnalytics.get("totalMembers")).append("\n");
            content.append("Active Members: ").append(currentAnalytics.get("activeMembers")).append("\n");
            content.append("New Members in Period: ").append(currentAnalytics.get("newMembers")).append("\n\n");
            
            @SuppressWarnings("unchecked")
            Map<String, Object> revenue = (Map<String, Object>) currentAnalytics.get("revenueAnalytics");
            content.append("--- FINANCIALS ---\n");
            content.append("Period Revenue: $").append(revenue.get("monthlyRevenue")).append("\n");
            content.append("Total Historical Revenue: $").append(revenue.get("totalRevenue")).append("\n\n");
            
            content.append("--- TIER DISTRIBUTION ---\n");
            @SuppressWarnings("unchecked")
            Map<String, Integer> tiers = (Map<String, Integer>) currentAnalytics.get("tierDistribution");
            for (Map.Entry<String, Integer> entry : tiers.entrySet()) {
                content.append(entry.getKey()).append(": ").append(entry.getValue()).append(" members\n");
            }
            
            Files.writeString(file.toPath(), content.toString(), StandardCharsets.UTF_8);
            showInfo("Export Successful", "Report exported successfully.");
        } catch (Exception e) {
            showError("Report export failed: " + e.getMessage());
        }
    }

    private void loadAllocationBookings() {
        try {
            List<Booking> bookings = bookingDAO.findByStatus("Scheduled").stream()
                .filter(b -> "TrainingSession".equals(b.getBookingType()))
                .collect(Collectors.toList());
            allocationBookingComboBox.getItems().setAll(bookings);
            allocationBookingComboBox.setCellFactory(listView -> new ListCell<>() {
                @Override
                protected void updateItem(Booking item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : "Booking #" + item.getBookingId() + " at " + item.getStartDateTime());
                }
            });
            allocationBookingComboBox.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(Booking item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : "Booking #" + item.getBookingId());
                }
            });
            allocationResultLabel.setText("No substitute allocated yet.");
            allocationResultLabel.setUserData(null);
        } catch (Exception e) {
            showError("Failed to load bookings: " + e.getMessage());
        }
    }

    private void loadEquipmentMonitoringData() {
        try {
            monitorEquipmentComboBox.getItems().setAll(equipmentDAO.findAll());
            monitorEquipmentComboBox.setCellFactory(listView -> new ListCell<>() {
                @Override
                protected void updateItem(Equipment item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : item.getName() + " (" + item.getStatus() + ")");
                }
            });
            monitorEquipmentComboBox.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(Equipment item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : item.getName());
                }
            });
            refreshMaintenanceAlerts(null);
        } catch (Exception e) {
            showError("Failed to load equipment data: " + e.getMessage());
        }
    }

    private void loadRenewalData() {
        try {
            List<Membership> memberships = membershipDAO.findAll().stream()
                .filter(m -> "Active".equalsIgnoreCase(m.getStatus()))
                .collect(Collectors.toList());
            renewalMembershipComboBox.getItems().setAll(memberships);
            renewalMembershipComboBox.setCellFactory(listView -> new ListCell<>() {
                @Override
                protected void updateItem(Membership item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : "Membership #" + item.getMembershipId() + " (member #" + item.getMemberId() + ", expires " + item.getEndDate() + ")");
                }
            });
            renewalMembershipComboBox.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(Membership item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : "Membership #" + item.getMembershipId());
                }
            });
            renewalStatusLabel.setText("Renewal status will appear here.");
        } catch (Exception e) {
            showError("Failed to load memberships: " + e.getMessage());
        }
    }
    
    @FXML
    private void restockAllEquipment(ActionEvent event) {
        try {
            boolean success = equipmentDAO.restockAll();
            if (success) {
                showSuccess("All equipment restocked to full capacity!");
                loadEquipmentMonitoringData();
                loadDashboardData();
            } else {
                showError("Failed to restock equipment.");
            }
        } catch (Exception e) {
            showError("Restock error: " + e.getMessage());
        }
    }

    // Helper class for activity records
    public static class ActivityRecord {
        private final String type;
        private final String description;
        private final LocalDateTime date;
        private final String user;
        
        public ActivityRecord(String type, String description, LocalDateTime date, String user) {
            this.type = type;
            this.description = description;
            this.date = date;
            this.user = user;
        }
        
        public javafx.beans.property.StringProperty typeProperty() {
            return new javafx.beans.property.SimpleStringProperty(type);
        }
        
        public javafx.beans.property.StringProperty descriptionProperty() {
            return new javafx.beans.property.SimpleStringProperty(description);
        }
        
        public javafx.beans.property.StringProperty dateProperty() {
            return new javafx.beans.property.SimpleStringProperty(date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        }
        
        public javafx.beans.property.StringProperty userProperty() {
            return new javafx.beans.property.SimpleStringProperty(user);
        }
    }
}
