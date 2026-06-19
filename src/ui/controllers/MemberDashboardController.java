package ui.controllers;

import business.models.*;
import business.services.*;
import data.dao.*;
import data.mssql.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller for the Member Dashboard view.
 * Handles member-specific operations and navigation.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class MemberDashboardController extends DashboardController implements Initializable {
    
    // UI Components for Dashboard
    @FXML private Label currentDateTimeLabel;
    @FXML private Label membershipStatusLabel;
    @FXML private Label membershipTierLabel;
    @FXML private Label membershipExpiryLabel;
    @FXML private Label sessionsRemainingLabel;
    @FXML private Label upcomingSessionsLabel;
    @FXML private Label currentWeightLabel;
    @FXML private Label bodyFatLabel;
    @FXML private Label lastProgressUpdateLabel;
    @FXML private Button cancelMembershipButton;
    @FXML private TableView<BookingRecord> recentBookingsTable;
    @FXML private TableColumn<BookingRecord, String> bookingTypeColumn;
    @FXML private TableColumn<BookingRecord, String> bookingDateColumn;
    @FXML private TableColumn<BookingRecord, String> bookingTimeColumn;
    @FXML private TableColumn<BookingRecord, String> bookingTrainerColumn;
    @FXML private TableColumn<BookingRecord, String> bookingStatusColumn;
    @FXML private TableColumn<BookingRecord, String> bookingActionsColumn;
    
    // UI Components for Training Booking
    @FXML private VBox trainingBookingContent;
    @FXML private ComboBox<Trainer> trainerComboBox;
    @FXML private DatePicker trainingDatePicker;
    @FXML private ComboBox<String> trainingTimeComboBox;
    @FXML private TextArea trainingNotesArea;
    
    // UI Components for Equipment Reservation
    @FXML private VBox equipmentReservationContent;
    @FXML private TableView<BookingRecord> reservedEquipmentTable;
    @FXML private TableColumn<BookingRecord, String> reservedEquipmentNameColumn;
    @FXML private TableColumn<BookingRecord, String> reservedDateColumn;
    @FXML private TableColumn<BookingRecord, String> reservedTimeColumn;
    @FXML private TableColumn<BookingRecord, String> reservedStatusColumn;
    @FXML private TableColumn<BookingRecord, String> reservedActionsColumn;
    @FXML private TableView<Equipment> availableEquipmentTable;
    @FXML private TableColumn<Equipment, String> equipmentNameColumn;
    @FXML private TableColumn<Equipment, String> equipmentTypeColumn;
    @FXML private TableColumn<Equipment, String> equipmentLocationColumn;
    @FXML private TableColumn<Equipment, String> equipmentStatusColumn;
    @FXML private DatePicker equipmentDatePicker;
    @FXML private ComboBox<String> equipmentStartTimeComboBox;
    @FXML private ComboBox<String> equipmentEndTimeComboBox;
    
    // Content containers
    @FXML private VBox dashboardContent;
    @FXML private VBox billingContent;
    @FXML private VBox workoutPlanContent;
    @FXML private VBox progressContent;
    @FXML private VBox progressEmptyState;
    @FXML private VBox progressDataContent;
    @FXML private javafx.scene.chart.LineChart<String, Number> progressWeightChart;
    @FXML private TableView<business.models.ProgressRecord> fullProgressHistoryTable;
    @FXML private TableColumn<business.models.ProgressRecord, String> fullProgressDateColumn;
    @FXML private TableColumn<business.models.ProgressRecord, String> fullProgressWeightColumn;
    @FXML private TableColumn<business.models.ProgressRecord, String> fullProgressBodyFatColumn;
    @FXML private TableColumn<business.models.ProgressRecord, String> fullProgressMuscleColumn;
    @FXML private TableColumn<business.models.ProgressRecord, String> fullProgressNotesColumn;

    // UI Components for Workout Plans
    @FXML private TableView<WorkoutPlanRecord> workoutPlansTable;
    @FXML private TableColumn<WorkoutPlanRecord, String> planNameColumn;
    @FXML private TableColumn<WorkoutPlanRecord, String> planTrainerColumn;
    @FXML private TableColumn<WorkoutPlanRecord, String> planStatusColumn;
    @FXML private TableView<ExerciseDetailRecord> planDetailExercisesTable;
    @FXML private TableColumn<ExerciseDetailRecord, String> detailExerciseNameColumn;
    @FXML private TableColumn<ExerciseDetailRecord, String> detailExerciseDayColumn;
    @FXML private TableColumn<ExerciseDetailRecord, String> detailExerciseSetsColumn;
    @FXML private TableColumn<ExerciseDetailRecord, String> detailExerciseRepsColumn;
    @FXML private TableColumn<ExerciseDetailRecord, String> detailExerciseWeightColumn;
    @FXML private TableColumn<ExerciseDetailRecord, String> detailExerciseRestColumn;
    @FXML private Label planDescriptionLabel;
    @FXML private Label planDurationLabel;
    @FXML private Label planDifficultyLabel;

    // UI Components for Billing
    @FXML private Label outstandingBalanceLabel;
    @FXML private Label lastPaymentLabel;
    @FXML private Label lastPaymentDateLabel;
    @FXML private TableView<InvoiceRecord> invoicesTable;
    @FXML private TableColumn<InvoiceRecord, String> invoiceIdColumn;
    @FXML private TableColumn<InvoiceRecord, String> invoiceDateColumn;
    @FXML private TableColumn<InvoiceRecord, String> invoiceDueColumn;
    @FXML private TableColumn<InvoiceRecord, String> invoiceAmountColumn;
    @FXML private TableColumn<InvoiceRecord, String> invoiceStatusColumn;
    @FXML private TableColumn<InvoiceRecord, String> invoiceActionsColumn;
    @FXML private TextField simulatedCardField;
    
    // Services
    private final BookingService bookingService;
    private final EquipmentService equipmentService;
    private final ProgressService progressService;
    private final MembershipService membershipService;
    private final PaymentService paymentService;
    private final InvoiceService invoiceService;
    private final WorkoutPlanService workoutPlanService;
    private final MemberDAO memberDAO;
    private final TrainerDAO trainerDAO;
    private final BookingDAO bookingDAO;
    
    /**
     * Constructor
     */
    public MemberDashboardController() {
        this.bookingService = new BookingService(
            DAOFactory.createBookingDAO(),
            DAOFactory.createTrainerDAO(),
            DAOFactory.createEquipmentDAO()
        );
        this.equipmentService = new EquipmentService(
            DAOFactory.createEquipmentDAO(),
            DAOFactory.createBookingDAO()
        );
        this.progressService = new ProgressService(DAOFactory.createProgressRecordDAO());
        this.paymentService = new PaymentService(DAOFactory.createPaymentDAO());
        this.invoiceService = new InvoiceService(DAOFactory.createInvoiceDAO());
        this.workoutPlanService = new WorkoutPlanService(
            DAOFactory.createWorkoutPlanDAO(),
            DAOFactory.createExerciseDAO(),
            DAOFactory.createTrainerDAO(),
            DAOFactory.createExerciseInPlanDAO(),
            DAOFactory.createNotificationDAO(),
            DAOFactory.createMemberDAO()
        );
        this.membershipService = new MembershipService(
            DAOFactory.createMemberDAO(),
            DAOFactory.createMembershipTierDAO(),
            DAOFactory.createMembershipDAO(),
            this.paymentService,
            this.invoiceService
        );
        this.memberDAO = DAOFactory.createMemberDAO();
        this.trainerDAO = DAOFactory.createTrainerDAO();
        this.bookingDAO = DAOFactory.createBookingDAO();
    }
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize table columns
        initializeTables();
        
        // Initialize combo boxes
        initializeComboBoxes();
        
        // Start date/time update timer
        startDateTimeUpdate();

        // Set initial values
        if (outstandingBalanceLabel != null) outstandingBalanceLabel.setText("$0.00");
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
        // Recent Bookings Table
        bookingTypeColumn.setCellValueFactory(data -> data.getValue().typeProperty());
        bookingDateColumn.setCellValueFactory(data -> data.getValue().dateProperty());
        bookingTimeColumn.setCellValueFactory(data -> data.getValue().timeProperty());
        bookingTrainerColumn.setCellValueFactory(data -> data.getValue().trainerProperty());
        bookingStatusColumn.setCellValueFactory(data -> data.getValue().statusProperty());
        bookingActionsColumn.setCellValueFactory(data -> data.getValue().actionsProperty());
        
        // Available Equipment Table
        equipmentNameColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        equipmentTypeColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getType()));
        equipmentLocationColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getLocation()));
        equipmentStatusColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus()));
        equipmentStatusColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    setText(status);
                    if ("Maintenance".equals(status)) {
                        setStyle("-fx-text-fill: #dc3545; -fx-font-weight: bold;");
                    } else if ("Available".equals(status)) {
                        setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #6c757d;");
                    }
                }
            }
        });

        // Invoices Table
        invoiceIdColumn.setCellValueFactory(data -> data.getValue().idProperty());
        invoiceDateColumn.setCellValueFactory(data -> data.getValue().dateProperty());
        invoiceDueColumn.setCellValueFactory(data -> data.getValue().dueProperty());
        invoiceAmountColumn.setCellValueFactory(data -> data.getValue().amountProperty());
        invoiceStatusColumn.setCellValueFactory(data -> data.getValue().statusProperty());
        invoiceActionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button payButton = new Button("Pay Now");
            {
                payButton.getStyleClass().add("success-button");
                payButton.setOnAction(event -> {
                    InvoiceRecord record = getTableView().getItems().get(getIndex());
                    handlePayInvoice(record.getInvoice());
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    InvoiceRecord record = getTableView().getItems().get(getIndex());
                    if (record.getInvoice().isUnpaid() || record.getInvoice().isOverdue()) {
                        setGraphic(payButton);
                    } else {
                        Label paidLabel = new Label("Paid");
                        paidLabel.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-padding: 3 8; -fx-background-radius: 4; -fx-font-size: 11px;");
                        setGraphic(paidLabel);
                    }
                }
            }
        });

        // Workout Plans Tables
        planNameColumn.setCellValueFactory(data -> data.getValue().nameProperty());
        planTrainerColumn.setCellValueFactory(data -> data.getValue().trainerProperty());
        planStatusColumn.setCellValueFactory(data -> data.getValue().statusProperty());

        detailExerciseNameColumn.setCellValueFactory(data -> data.getValue().nameProperty());
        detailExerciseDayColumn.setCellValueFactory(data -> data.getValue().dayProperty());
        detailExerciseSetsColumn.setCellValueFactory(data -> data.getValue().setsProperty());
        detailExerciseRepsColumn.setCellValueFactory(data -> data.getValue().repsProperty());
        detailExerciseWeightColumn.setCellValueFactory(data -> data.getValue().weightProperty());
        detailExerciseRestColumn.setCellValueFactory(data -> data.getValue().restProperty());

        workoutPlansTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                showPlanDetails(newVal.getPlan());
            }
        });

        // Progress History Table
        fullProgressDateColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getRecordDate().toString()));
        fullProgressWeightColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getWeight().toString()));
        fullProgressBodyFatColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
            data.getValue().getBodyFatPercentage() != null ? data.getValue().getBodyFatPercentage().toString() : "N/A"));
        fullProgressMuscleColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
            data.getValue().getMuscleMass() != null ? data.getValue().getMuscleMass().toString() : "N/A"));
        fullProgressNotesColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getNotes()));
    }
    
    /**
     * Initializes combo boxes
     */
    private void initializeComboBoxes() {
        // Training time slots
        trainingTimeComboBox.getItems().addAll(
            "08:00", "09:00", "10:00", "11:00", "12:00",
            "13:00", "14:00", "15:00", "16:00", "17:00", "18:00", "19:00"
        );
        
        // Equipment time slots
        equipmentStartTimeComboBox.getItems().addAll(
            "08:00", "09:00", "10:00", "11:00", "12:00",
            "13:00", "14:00", "15:00", "16:00", "17:00", "18:00", "19:00"
        );
        
        equipmentEndTimeComboBox.getItems().addAll(
            "08:30", "09:30", "10:30", "11:30", "12:30",
            "13:30", "14:30", "15:30", "16:30", "17:30", "18:30", "19:30"
        );
    }
    
    /**
     * Loads dashboard data
     */
    private void loadDashboardData() {
        try {
            // Load membership information
            loadMembershipInfo();
            
            // Load recent bookings
            loadRecentBookings();
            
            // Load progress information
            loadProgressInfo();
            
            // Check for unread notifications
            checkNotifications();
            
        } catch (Exception e) {
            System.err.println("Error loading dashboard data: " + e.getMessage());
        }
    }
    
    /**
     * Loads membership information
     */
    private void loadMembershipInfo() {
        try {
            int memberId = resolveCurrentMemberId();
            if (memberId <= 0) return;

            List<Membership> memberships = membershipService.getMemberMemberships(memberId);
            if (!memberships.isEmpty()) {
                Membership current = memberships.get(0);
                membershipStatusLabel.setText(current.getStatus());
                membershipExpiryLabel.setText("Expires: " + current.getEndDate());
                
                MembershipTier tier = membershipService.getTierById(current.getTierId());
                if (tier != null) {
                    membershipTierLabel.setText(tier.getTierName());
                }

                if ("Pending Cancellation".equals(current.getStatus()) || "Cancelled".equals(current.getStatus()) || "Expired".equals(current.getStatus())) {
                    if (cancelMembershipButton != null) {
                        cancelMembershipButton.setVisible(false);
                        cancelMembershipButton.setManaged(false);
                    }
                } else {
                    if (cancelMembershipButton != null) {
                        cancelMembershipButton.setVisible(true);
                        cancelMembershipButton.setManaged(true);
                    }
                }
            } else {
                if (cancelMembershipButton != null) {
                    cancelMembershipButton.setVisible(false);
                    cancelMembershipButton.setManaged(false);
                }
            }

            List<Booking> upcoming = bookingService.getMemberBookings(memberId).stream()
                .filter(b -> "Scheduled".equals(b.getStatus()))
                .collect(java.util.stream.Collectors.toList());
            upcomingSessionsLabel.setText(String.valueOf(upcoming.size()));
            
        } catch (Exception e) {
            System.err.println("Error loading membership info: " + e.getMessage());
        }
    }
    
    /**
     * Loads recent bookings
     */
    private void loadRecentBookings() {
        try {
            int memberId = resolveCurrentMemberId();
            if (memberId <= 0) return;

            recentBookingsTable.getItems().clear();
            List<Booking> bookings = bookingService.getMemberBookings(memberId);
            for (Booking b : bookings) {
                String trainerName = "N/A";
                if (b.getTrainerId() != null && b.getTrainerId() > 0) {
                    Trainer t = trainerDAO.findById(b.getTrainerId());
                    if (t != null) trainerName = t.getFullName();
                } else if (b.getEquipmentId() > 0) {
                    Equipment e = equipmentService.getEquipmentById(b.getEquipmentId());
                    if (e != null) trainerName = e.getName();
                }
                
                recentBookingsTable.getItems().add(new BookingRecord(
                    b.getBookingId(),
                    b.getBookingType(),
                    b.getStartDateTime().toLocalDate().toString(),
                    b.getStartDateTime().toLocalTime().toString(),
                    trainerName,
                    b.getStatus()
                ));
            }
        } catch (Exception e) {
            System.err.println("Error loading recent bookings: " + e.getMessage());
        }
    }
    
    /**
     * Loads progress information
     */
    private void loadProgressInfo() {
        try {
            int memberId = resolveCurrentMemberId();
            if (memberId <= 0) return;

            List<business.models.ProgressRecord> records = progressService.getMemberProgress(memberId);
            if (!records.isEmpty()) {
                business.models.ProgressRecord latest = records.get(0);
                currentWeightLabel.setText(latest.getWeight() + " kg");
                bodyFatLabel.setText(latest.getBodyFatPercentage() + "%");
                lastProgressUpdateLabel.setText(latest.getRecordDate().toString());
            } else {
                currentWeightLabel.setText("N/A");
                bodyFatLabel.setText("N/A");
                lastProgressUpdateLabel.setText("No updates");
            }
        } catch (Exception e) {
            System.err.println("Error loading progress info: " + e.getMessage());
        }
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
    private void showProfile(ActionEvent event) {
        showInfo("My Profile", "Profile management feature coming soon!");
    }
    
    @FXML
    private void showTrainingBooking(ActionEvent event) {
        hideAllContent();
        trainingBookingContent.setVisible(true);
        trainingBookingContent.setManaged(true);
        loadTrainers();
    }
    
    @FXML
    private void showEquipmentReservation(ActionEvent event) {
        hideAllContent();
        equipmentReservationContent.setVisible(true);
        equipmentReservationContent.setManaged(true);
        loadAvailableEquipment();
        loadReservedEquipment();
    }
    
    @FXML
    private void showProgress(ActionEvent event) {
        hideAllContent();
        progressContent.setVisible(true);
        progressContent.setManaged(true);
        loadFullProgressHistory();
    }
    
    @FXML
    private void showWorkoutPlans(ActionEvent event) {
        hideAllContent();
        workoutPlanContent.setVisible(true);
        workoutPlanContent.setManaged(true);
        loadWorkoutPlans();
    }
    
    @FXML
    private void showPaymentHistory(ActionEvent event) {
        showInfo("Payment History", "Payment history feature coming soon!");
    }
    
    @FXML
    private void handleLogout(ActionEvent event) {
        logout();
    }
    
    // Quick Action Methods
    @FXML
    private void quickBookTraining(ActionEvent event) {
        showTrainingBooking(event);
    }
    
    @FXML
    private void quickReserveEquipment(ActionEvent event) {
        showEquipmentReservation(event);
    }
    
    @FXML
    private void quickViewProgress(ActionEvent event) {
        showProgress(event);
    }
    
    @FXML
    private void quickUpdateProfile(ActionEvent event) {
        showProfile(event);
    }
    
    @FXML
    private void cancelMembership(ActionEvent event) {
        try {
            int memberId = resolveCurrentMemberId();
            if (memberId <= 0) return;

            List<Membership> memberships = membershipService.getMemberMemberships(memberId);
            if (memberships.isEmpty()) {
                showError("No active membership found to cancel.");
                return;
            }

            Membership current = memberships.get(0);
            if (!"Active".equals(current.getStatus())) {
                showError("Membership is already cancelled or expired.");
                return;
            }

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Cancel Membership");
            alert.setHeaderText("Are you sure you want to cancel your membership?");
            alert.setContentText("Your membership will remain active until your current billing cycle ends on " + 
                current.getEndDate() + ". After this date, you will lose access to MuscleForge.");

            java.util.Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                boolean success = membershipService.cancelMembership(current.getMembershipId(), "User requested cancellation");
                if (success) {
                    showSuccess("Membership cancellation requested. You will retain access until " + current.getEndDate() + ".");
                    loadMembershipInfo();
                } else {
                    showError("Failed to process cancellation. Please try again or contact support.");
                }
            }
        } catch (Exception e) {
            showError("Error cancelling membership: " + e.getMessage());
        }
    }
    
    // Training Booking Methods
    @FXML
    private void bookTrainingSession(ActionEvent event) {
        try {
            Trainer selectedTrainer = trainerComboBox.getValue();
            String selectedDate = trainingDatePicker.getValue() != null ? 
                trainingDatePicker.getValue().toString() : "";
            String selectedTime = trainingTimeComboBox.getValue();
            String notes = trainingNotesArea.getText();
            
            if (selectedTrainer == null || selectedDate.isEmpty() || selectedTime == null) {
                showError("Please select trainer, date, and time");
                return;
            }
            
            // Parse date and time
            LocalDateTime startDateTime = LocalDateTime.parse(selectedDate + "T" + selectedTime + ":00");
            LocalDateTime endDateTime = startDateTime.plusHours(1);
            
            // Book training session (UC-02)
            int memberId = resolveCurrentMemberId();
            if (memberId <= 0) {
                showError("Unable to resolve member profile for current user.");
                return;
            }
            Booking booking = bookingService.bookTrainingSession(
                memberId,
                selectedTrainer.getTrainerId(),
                startDateTime,
                endDateTime,
                notes
            );
            
            if (booking != null) {
                showSuccess("Training session booked successfully!");
                showDashboard(event);
            } else {
                showError("Failed to book training session. Please check availability.");
            }
            
        } catch (Exception e) {
            showError("Error booking training session: " + e.getMessage());
        }
    }
    
    @FXML
    private void checkTrainerAvailability(ActionEvent event) {
        try {
            if (trainingDatePicker.getValue() == null || trainingTimeComboBox.getValue() == null) {
                showError("Select date and time to check trainer availability.");
                return;
            }
            LocalDateTime dateTime = LocalDateTime.parse(trainingDatePicker.getValue() + "T" + trainingTimeComboBox.getValue() + ":00");
            List<Trainer> available = bookingService.getAvailableTrainers(dateTime);
            trainerComboBox.getItems().setAll(available);
            showInfo("Trainer Availability", "Available trainers found: " + available.size());
        } catch (Exception e) {
            showError("Failed to check trainer availability: " + e.getMessage());
        }
    }
    
    // Equipment Reservation Methods
    @FXML
    private void reserveEquipment(ActionEvent event) {
        try {
            Equipment selectedEquipment = availableEquipmentTable.getSelectionModel().getSelectedItem();
            String selectedDate = equipmentDatePicker.getValue() != null ? 
                equipmentDatePicker.getValue().toString() : "";
            String startTime = equipmentStartTimeComboBox.getValue();
            String endTime = equipmentEndTimeComboBox.getValue();
            
            if (selectedEquipment == null || selectedDate.isEmpty() || startTime == null || endTime == null) {
                showError("Please select equipment, date, start time, and end time");
                return;
            }

            if ("Maintenance".equals(selectedEquipment.getStatus())) {
                showError("This equipment is currently under maintenance and cannot be reserved.");
                return;
            }
            
            // Parse date and time
            LocalDateTime startDateTime = LocalDateTime.parse(selectedDate + "T" + startTime + ":00");
            LocalDateTime endDateTime = LocalDateTime.parse(selectedDate + "T" + endTime + ":00");
            
            // Reserve equipment (UC-07)
            int memberId = resolveCurrentMemberId();
            if (memberId <= 0) {
                showError("Unable to resolve member profile for current user.");
                return;
            }
            Booking booking = equipmentService.reserveEquipment(
                memberId,
                selectedEquipment.getEquipmentId(),
                startDateTime,
                endDateTime
            );
            
            if (booking != null) {
                showSuccess("Equipment reserved successfully!");
                loadReservedEquipment(); // Refresh reserved equipment table
                showDashboard(event);
            } else {
                showError("Failed to reserve equipment. Please check availability.");
            }
            
        } catch (Exception e) {
            showError("Equipment reservation failed: " + e.getMessage());
        }
    }
    
    private void loadReservedEquipment() {
        try {
            int memberId = resolveCurrentMemberId();
            if (memberId <= 0) return;

            reservedEquipmentTable.getItems().clear();
            List<Booking> bookings = bookingService.getMemberBookings(memberId);
            List<BookingRecord> reservationRecords = new ArrayList<>();

            for (Booking b : bookings) {
                if ("EquipmentReservation".equals(b.getBookingType())) {
                    String equipmentName = "Unknown Equipment";
                    if (b.getEquipmentId() != null) {
                        Equipment e = equipmentService.getEquipmentById(b.getEquipmentId());
                        if (e != null) equipmentName = e.getName();
                    }
                    
                    reservationRecords.add(new BookingRecord(
                        b.getBookingId(),
                        b.getBookingType(),
                        b.getStartDateTime().toLocalDate().toString(),
                        b.getStartDateTime().toLocalTime().toString() + " - " + b.getEndDateTime().toLocalTime().toString(),
                        equipmentName,
                        b.getStatus()
                    ));
                }
            }
            
            reservedEquipmentTable.getItems().setAll(reservationRecords);
            
            // Set up table columns
            reservedEquipmentNameColumn.setCellValueFactory(data -> data.getValue().trainerNameProperty());
            reservedDateColumn.setCellValueFactory(data -> data.getValue().dateProperty());
            reservedTimeColumn.setCellValueFactory(data -> data.getValue().timeProperty());
            reservedStatusColumn.setCellValueFactory(data -> data.getValue().statusProperty());
            
            // Add action buttons for reservations
            reservedActionsColumn.setCellFactory(param -> new TableCell<>() {
                private final Button cancelButton = new Button("Cancel");
                
                {
                    cancelButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-size: 11px;");
                    cancelButton.setOnAction(event -> {
                        BookingRecord record = getTableView().getItems().get(getIndex());
                        cancelEquipmentReservation(record);
                    });
                }
                
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        BookingRecord record = getTableView().getItems().get(getIndex());
                        // Only show cancel button for future reservations
                        if ("Scheduled".equals(record.getStatus())) {
                            setGraphic(cancelButton);
                        } else {
                            setGraphic(null);
                        }
                    }
                }
            });
            
        } catch (Exception e) {
            System.err.println("Error loading reserved equipment: " + e.getMessage());
        }
    }
    
    private void cancelEquipmentReservation(BookingRecord record) {
        try {
            // Find the booking to get the equipment ID
            Booking booking = bookingDAO.findById(record.getBookingId());
            if (booking != null && "EquipmentReservation".equals(booking.getBookingType())) {
                // Cancel the booking
                boolean cancelled = bookingService.cancelBooking(record.getBookingId());
                if (cancelled && booking.getEquipmentId() != null) {
                    // Return equipment to stock
                    equipmentService.returnToStock(booking.getEquipmentId());
                    showSuccess("Equipment reservation cancelled and returned to stock!");
                } else if (cancelled) {
                    showSuccess("Reservation cancelled successfully!");
                } else {
                    showError("Failed to cancel reservation.");
                }
            }
            
            // Refresh tables
            loadReservedEquipment();
            loadAvailableEquipment();
            loadDashboardData();
        } catch (Exception e) {
            showError("Error cancelling reservation: " + e.getMessage());
        }
    }
    
    @FXML
    private void refreshReservedEquipment(ActionEvent event) {
        loadReservedEquipment();
        showSuccess("Reservations refreshed!");
    }
    
    @FXML
    private void checkEquipmentAvailability(ActionEvent event) {
        try {
            if (equipmentDatePicker.getValue() == null || equipmentStartTimeComboBox.getValue() == null) {
                loadAvailableEquipment();
                showInfo("Equipment Availability", "Showing currently available equipment.");
                return;
            }
            LocalDateTime dateTime = LocalDateTime.parse(equipmentDatePicker.getValue() + "T" + equipmentStartTimeComboBox.getValue() + ":00");
            List<Equipment> equipment = equipmentService.getAvailableEquipment(dateTime);
            availableEquipmentTable.getItems().setAll(equipment);
            showInfo("Equipment Availability", "Available equipment found: " + equipment.size());
        } catch (Exception e) {
            showError("Failed to check equipment availability: " + e.getMessage());
        }
    }
    @FXML
    private void showBilling(ActionEvent event) {
        hideAllContent();
        billingContent.setVisible(true);
        billingContent.setManaged(true);
        loadInvoices();
    }

    /**
     * Loads invoices for the current member
     */
    private void loadInvoices() {
        try {
            int memberId = resolveCurrentMemberId();
            if (memberId <= 0) return;

            invoicesTable.getItems().clear();
            List<Invoice> invoices = invoiceService.getInvoicesForMember(memberId);
            
            java.math.BigDecimal totalUnpaid = java.math.BigDecimal.ZERO;
            Payment lastPayment = null;
            
            for (Invoice inv : invoices) {
                if (inv.isUnpaid() || inv.isOverdue()) {
                    totalUnpaid = totalUnpaid.add(inv.getTotalAmount());
                }
                
                String actions = inv.isUnpaid() || inv.isOverdue() ? "PAY NOW" : "N/A";
                invoicesTable.getItems().add(new InvoiceRecord(inv, actions));
            }
            
            outstandingBalanceLabel.setText(String.format("$%.2f", totalUnpaid));
            
            List<Payment> history = paymentService.getPaymentHistory(memberId);
            if (!history.isEmpty()) {
                lastPayment = history.get(0);
                lastPaymentLabel.setText(String.format("$%.2f", lastPayment.getAmount()));
                lastPaymentDateLabel.setText("on " + lastPayment.getPaymentDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            } else {
                lastPaymentLabel.setText("N/A");
                lastPaymentDateLabel.setText("");
            }
            
        } catch (Exception e) {
            showError("Failed to load invoices: " + e.getMessage());
        }
    }

    @FXML
    private void handlePayInvoice(Invoice invoice) {
        if (invoice == null) return;
        
        String cardNumber = simulatedCardField.getText();
        if (cardNumber == null || cardNumber.trim().isEmpty()) {
            showError("Please enter a card number for simulation.");
            return;
        }

        try {
            // Process payment
            Payment payment = paymentService.processPayment(
                invoice.getMemberId(),
                invoice.getTotalAmount(),
                "CreditCard",
                "Payment for Invoice #" + invoice.getInvoiceId(),
                cardNumber
            );

            if (payment != null && payment.isCompleted()) {
                // Settle invoice
                boolean success = invoiceService.settleInvoice(invoice.getInvoiceId(), payment.getPaymentId());
                if (success) {
                    showSuccess("Payment successful! Invoice #" + invoice.getInvoiceId() + " is now paid.");
                    loadInvoices();
                } else {
                    showError("Payment recorded but failed to update invoice status. Please contact admin.");
                }
            } else {
                showError("Payment failed! Check card number or try again.");
            }
        } catch (Exception e) {
            showError("Payment error: " + e.getMessage());
        }
    }

    @FXML
    private void handlePayBalance(ActionEvent event) {
        try {
            int memberId = resolveCurrentMemberId();
            if (memberId <= 0) return;

            List<Invoice> unpaid = invoiceService.getInvoicesForMember(memberId).stream()
                .filter(inv -> inv.isUnpaid() || inv.isOverdue())
                .collect(java.util.stream.Collectors.toList());

            if (unpaid.isEmpty()) {
                showInfo("No Balance", "You have no outstanding fees to pay.");
                return;
            }

            java.math.BigDecimal total = unpaid.stream()
                .map(Invoice::getTotalAmount)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

            String cardNumber = simulatedCardField.getText();
            if (cardNumber == null || cardNumber.trim().isEmpty()) {
                showError("Please enter a card number for simulation.");
                return;
            }

            // Process one big payment for total amount
            Payment payment = paymentService.processPayment(
                memberId,
                total,
                "CreditCard",
                "Total Balance Payment",
                cardNumber
            );

            if (payment != null && payment.isCompleted()) {
                // Settle all unpaid invoices
                for (Invoice inv : unpaid) {
                    invoiceService.settleInvoice(inv.getInvoiceId(), payment.getPaymentId());
                }
                showSuccess("Total balance of $" + total + " paid successfully!");
                loadInvoices();
            } else {
                showError("Payment failed! Check card number.");
            }
        } catch (Exception e) {
            showError("Payment error: " + e.getMessage());
        }
    }

    /**
     * Hides all content sections
     */
    private void hideAllContent() {
        dashboardContent.setVisible(false);
        dashboardContent.setManaged(false);
        trainingBookingContent.setVisible(false);
        trainingBookingContent.setManaged(false);
        equipmentReservationContent.setVisible(false);
        equipmentReservationContent.setManaged(false);
        if (billingContent != null) {
            billingContent.setVisible(false);
            billingContent.setManaged(false);
        }
        if (workoutPlanContent != null) {
            workoutPlanContent.setVisible(false);
            workoutPlanContent.setManaged(false);
        }
        if (progressContent != null) {
            progressContent.setVisible(false);
            progressContent.setManaged(false);
        }
    }

    private void checkNotifications() {
        try {
            int memberId = resolveCurrentMemberId();
            if (memberId <= 0) return;
            
            Member member = memberDAO.findById(memberId);
            if (member == null) return;

            NotificationDAO notificationDAO = DAOFactory.createNotificationDAO();
            List<Notification> unread = notificationDAO.findUnreadByUserId(member.getUserId());
            
            if (!unread.isEmpty()) {
                StringBuilder sb = new StringBuilder("You have new notifications:\n\n");
                for (Notification n : unread) {
                    sb.append("• ").append(n.getMessage()).append("\n");
                }
                showInfo("New Notifications", sb.toString());
                notificationDAO.markAllAsRead(member.getUserId());
            }
        } catch (Exception e) {
            System.err.println("Notification check error: " + e.getMessage());
        }
    }

    private void loadWorkoutPlans() {
        try {
            int memberId = resolveCurrentMemberId();
            if (memberId <= 0) return;

            workoutPlansTable.getItems().clear();
            List<WorkoutPlan> plans = workoutPlanService.getWorkoutPlansForMember(memberId);
            for (WorkoutPlan p : plans) {
                workoutPlansTable.getItems().add(new WorkoutPlanRecord(p));
            }
            
            if (!plans.isEmpty()) {
                workoutPlansTable.getSelectionModel().select(0);
            }
        } catch (Exception e) {
            showError("Failed to load workout plans: " + e.getMessage());
        }
    }

    private void showPlanDetails(WorkoutPlan plan) {
        if (plan == null) return;
        
        planDescriptionLabel.setText(plan.getDescription());
        planDurationLabel.setText("Duration: " + plan.getDurationWeeks() + " weeks");
        planDifficultyLabel.setText("Difficulty: " + plan.getDifficulty());
        
        planDetailExercisesTable.getItems().clear();
        if (plan.getExercises() != null) {
            for (ExerciseInPlan eip : plan.getExercises()) {
                planDetailExercisesTable.getItems().add(new ExerciseDetailRecord(eip));
            }
        }
    }

    private void loadFullProgressHistory() {
        try {
            int memberId = resolveCurrentMemberId();
            if (memberId <= 0) return;

            List<business.models.ProgressRecord> records = progressService.getMemberProgress(memberId);
            
            if (records == null || records.isEmpty()) {
                progressEmptyState.setVisible(true);
                progressEmptyState.setManaged(true);
                progressDataContent.setVisible(false);
                progressDataContent.setManaged(false);
                return;
            }

            // Show data
            progressEmptyState.setVisible(false);
            progressEmptyState.setManaged(false);
            progressDataContent.setVisible(true);
            progressDataContent.setManaged(true);

            // Populate Table (sort descending implicitly from DAO)
            fullProgressHistoryTable.getItems().setAll(records);

            // Populate Chart (needs chronological order)
            progressWeightChart.getData().clear();
            javafx.scene.chart.XYChart.Series<String, Number> series = new javafx.scene.chart.XYChart.Series<>();
            series.setName("Weight Progress");

            // Create a sorted list for chronological charting
            List<business.models.ProgressRecord> chronological = new ArrayList<>(records);
            chronological.sort(java.util.Comparator.comparing(business.models.ProgressRecord::getRecordDate));

            for (business.models.ProgressRecord record : chronological) {
                if (record.getWeight() != null) {
                    series.getData().add(new javafx.scene.chart.XYChart.Data<>(
                        record.getRecordDate().toString(),
                        record.getWeight().doubleValue()
                    ));
                }
            }
            progressWeightChart.getData().add(series);

        } catch (Exception e) {
            showError("Failed to load progress history: " + e.getMessage());
        }
    }

    /**
     * Helper class for workout plan table
     */
    public static class WorkoutPlanRecord {
        private final WorkoutPlan plan;
        public WorkoutPlanRecord(WorkoutPlan plan) { this.plan = plan; }
        public WorkoutPlan getPlan() { return plan; }
        public javafx.beans.property.StringProperty nameProperty() { return new javafx.beans.property.SimpleStringProperty(plan.getPlanName()); }
        public javafx.beans.property.StringProperty trainerProperty() { return new javafx.beans.property.SimpleStringProperty(plan.getTrainer() != null ? plan.getTrainer().getFullName() : "N/A"); }
        public javafx.beans.property.StringProperty statusProperty() { return new javafx.beans.property.SimpleStringProperty(plan.isActive() ? "Active" : "Completed"); }
    }

    /**
     * Helper class for exercise detail table
     */
    public static class ExerciseDetailRecord {
        private final ExerciseInPlan eip;
        public ExerciseDetailRecord(ExerciseInPlan eip) { this.eip = eip; }
        public javafx.beans.property.StringProperty nameProperty() { return new javafx.beans.property.SimpleStringProperty(eip.getExercise() != null ? eip.getExercise().getName() : "Unknown"); }
        public javafx.beans.property.StringProperty dayProperty() { return new javafx.beans.property.SimpleStringProperty(eip.getDayOfWeek()); }
        public javafx.beans.property.StringProperty setsProperty() { return new javafx.beans.property.SimpleStringProperty(String.valueOf(eip.getSets())); }
        public javafx.beans.property.StringProperty repsProperty() { return new javafx.beans.property.SimpleStringProperty(String.valueOf(eip.getReps())); }
        public javafx.beans.property.StringProperty weightProperty() { return new javafx.beans.property.SimpleStringProperty(eip.getWeight() + " lbs"); }
        public javafx.beans.property.StringProperty restProperty() { return new javafx.beans.property.SimpleStringProperty(eip.getRestTimeSeconds() + "s"); }
    }
    
    private void loadTrainers() {
        try {
            trainerComboBox.getItems().setAll(trainerDAO.findActiveTrainers());
            trainerComboBox.setCellFactory(listView -> new ListCell<>() {
                @Override
                protected void updateItem(Trainer item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : item.getFullName() + " (" + item.getSpecialization() + ")");
                }
            });
            trainerComboBox.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(Trainer item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : item.getFullName());
                }
            });
        } catch (Exception e) {
            showError("Error loading trainers: " + e.getMessage());
        }
    }

    private int resolveCurrentMemberId() {
        try {
            Member member = memberDAO.findByUserId(getCurrentUser().getUserId());
            return member != null ? member.getMemberId() : -1;
        } catch (Exception e) {
            return -1;
        }
    }
    
    private void loadAvailableEquipment() {
        try {
            List<Equipment> equipment = equipmentService.getAllEquipment();
            availableEquipmentTable.getItems().setAll(equipment);
        } catch (Exception e) {
            showError("Error loading available equipment: " + e.getMessage());
        }
    }
    
    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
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
    /**
     * Helper class for invoice table records
     */
    public class InvoiceRecord {
        private final Invoice invoice;
        private final String actions;
        
        public InvoiceRecord(Invoice invoice, String actions) {
            this.invoice = invoice;
            this.actions = actions;
        }
        
        public javafx.beans.property.StringProperty idProperty() {
            return new javafx.beans.property.SimpleStringProperty("#" + invoice.getInvoiceId());
        }
        
        public javafx.beans.property.StringProperty dateProperty() {
            return new javafx.beans.property.SimpleStringProperty(invoice.getInvoiceDate().toString());
        }
        
        public javafx.beans.property.StringProperty dueProperty() {
            return new javafx.beans.property.SimpleStringProperty(invoice.getDueDate().toString());
        }
        
        public javafx.beans.property.StringProperty amountProperty() {
            return new javafx.beans.property.SimpleStringProperty(String.format("$%.2f", invoice.getTotalAmount()));
        }
        
        public javafx.beans.property.StringProperty statusProperty() {
            return new javafx.beans.property.SimpleStringProperty(invoice.getStatus());
        }
        
        public javafx.beans.property.StringProperty actionsProperty() {
            return new javafx.beans.property.SimpleStringProperty(actions);
        }
        
        public Invoice getInvoice() {
            return invoice;
        }
    }

    /**
     * Helper class for booking table records
     */
    public static class BookingRecord {
        private final int bookingId;
        private final String type;
        private final String date;
        private final String time;
        private final String trainer;
        private final String status;
        private final String actions;
        
        public BookingRecord(String type, String date, String time, String trainer, String status, String actions) {
            this.bookingId = 0;
            this.type = type;
            this.date = date;
            this.time = time;
            this.trainer = trainer;
            this.status = status;
            this.actions = actions;
        }
        
        public BookingRecord(int bookingId, String type, String date, String time, String trainer, String status) {
            this.bookingId = bookingId;
            this.type = type;
            this.date = date;
            this.time = time;
            this.trainer = trainer;
            this.status = status;
            this.actions = "";
        }
        
        public int getBookingId() {
            return bookingId;
        }
        
        public String getStatus() {
            return status;
        }
        
        public javafx.beans.property.StringProperty typeProperty() {
            return new javafx.beans.property.SimpleStringProperty(type);
        }
        
        public javafx.beans.property.StringProperty dateProperty() {
            return new javafx.beans.property.SimpleStringProperty(date);
        }
        
        public javafx.beans.property.StringProperty timeProperty() {
            return new javafx.beans.property.SimpleStringProperty(time);
        }
        
        public javafx.beans.property.StringProperty trainerProperty() {
            return new javafx.beans.property.SimpleStringProperty(trainer);
        }
        
        public javafx.beans.property.StringProperty trainerNameProperty() {
            return new javafx.beans.property.SimpleStringProperty(trainer);
        }
        
        public javafx.beans.property.StringProperty statusProperty() {
            return new javafx.beans.property.SimpleStringProperty(status);
        }
        
        public javafx.beans.property.StringProperty actionsProperty() {
            return new javafx.beans.property.SimpleStringProperty(actions);
        }
    }
}
