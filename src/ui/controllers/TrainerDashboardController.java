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
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.scene.control.Alert;
import javafx.scene.layout.GridPane;
import javafx.scene.Node;
import ui.models.ProgressRecord;import java.util.List;
import java.util.ResourceBundle;
import javafx.scene.control.Alert;
import ui.models.ProgressRecord;

/**
 * Controller for the Trainer Dashboard view.
 * Handles trainer-specific operations and navigation.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class TrainerDashboardController extends DashboardController implements Initializable {
    
    // UI Components for Dashboard
    @FXML private Label currentDateTimeLabel;
    @FXML private Label todaySessionsLabel;
    @FXML private Label totalClientsLabel;
    @FXML private Label weeklyHoursLabel;
    @FXML private TableView<ScheduleRecord> todayScheduleTable;
    @FXML private TableColumn<ScheduleRecord, String> scheduleTimeColumn;
    @FXML private TableColumn<ScheduleRecord, String> scheduleClientColumn;
    @FXML private TableColumn<ScheduleRecord, String> scheduleTypeColumn;
    @FXML private TableColumn<ScheduleRecord, String> scheduleStatusColumn;
    @FXML private TableColumn<ScheduleRecord, String> scheduleActionsColumn;
    @FXML private TableView<ClientUpdateRecord> recentUpdatesTable;
    @FXML private TableColumn<ClientUpdateRecord, String> updateClientColumn;
    @FXML private TableColumn<ClientUpdateRecord, String> updateTypeColumn;
    @FXML private TableColumn<ClientUpdateRecord, String> updateDateColumn;
    @FXML private TableColumn<ClientUpdateRecord, String> updateNotesColumn;
    
    // UI Components for Workout Plan Creation
    @FXML private VBox workoutPlanCreationContent;
    @FXML private ComboBox<Member> clientComboBox;
    @FXML private TextField planNameField;
    @FXML private TextArea planDescriptionArea;
    @FXML private TextField durationField;
    @FXML private ComboBox<String> difficultyComboBox;
    
    // UI Components for Exercises in Plan
    @FXML private ComboBox<Exercise> exerciseComboBox;
    @FXML private ComboBox<String> dayComboBox;
    @FXML private TextField setsField;
    @FXML private TextField repsField;
    @FXML private TextField weightField;
    @FXML private TextField restField;
    @FXML private TableView<ExerciseInPlanRecord> planExercisesTable;
    @FXML private TableColumn<ExerciseInPlanRecord, String> planExerciseNameColumn;
    @FXML private TableColumn<ExerciseInPlanRecord, String> planExerciseDayColumn;
    @FXML private TableColumn<ExerciseInPlanRecord, String> planExerciseSetsColumn;
    @FXML private TableColumn<ExerciseInPlanRecord, String> planExerciseRepsColumn;
    @FXML private TableColumn<ExerciseInPlanRecord, String> planExerciseWeightColumn;
    @FXML private TableColumn<ExerciseInPlanRecord, String> planExerciseActionsColumn;

    private List<ExerciseInPlan> draftExercises = new ArrayList<>();
    
    // UI Components for Client Progress
    @FXML private VBox clientProgressContent;
    @FXML private ComboBox<Member> progressClientComboBox;
    @FXML private Label progressWeightLabel;
    @FXML private Label progressBodyFatLabel;
    @FXML private Label progressMuscleLabel;
    @FXML private Label progressScoreLabel;
    @FXML private TableView<ProgressRecord> progressHistoryTable;
    @FXML private TableColumn<ProgressRecord, String> progressDateColumn;
    @FXML private TableColumn<ProgressRecord, String> progressWeightColumn;
    @FXML private TableColumn<ProgressRecord, String> progressBodyFatColumn;
    @FXML private TableColumn<ProgressRecord, String> progressMuscleColumn;
    @FXML private TableColumn<ProgressRecord, String> progressNotesColumn;
    @FXML private TableColumn<ProgressRecord, String> progressActionsColumn;
    
    // Content containers
    @FXML private VBox dashboardContent;
    
    // Services
    private final BookingService bookingService;
    private final WorkoutPlanService workoutPlanService;
    private final ProgressService progressService;
    private final MemberDAO memberDAO;
    private final TrainerDAO trainerDAO;
    private final AIWorkoutSuggestionService aiWorkoutSuggestionService;
    
    /**
     * Constructor
     */
    public TrainerDashboardController() {
        this.bookingService = new BookingService(
            DAOFactory.createBookingDAO(),
            DAOFactory.createTrainerDAO(),
            DAOFactory.createEquipmentDAO()
        );
        this.workoutPlanService = new WorkoutPlanService(
            DAOFactory.createWorkoutPlanDAO(),
            DAOFactory.createExerciseDAO(),
            DAOFactory.createTrainerDAO(),
            DAOFactory.createExerciseInPlanDAO(),
            DAOFactory.createNotificationDAO(),
            DAOFactory.createMemberDAO()
        );
        this.progressService = new ProgressService(DAOFactory.createProgressRecordDAO());
        this.memberDAO = DAOFactory.createMemberDAO();
        this.trainerDAO = DAOFactory.createTrainerDAO();
        this.aiWorkoutSuggestionService = new AIWorkoutSuggestionService(
            DAOFactory.createExerciseDAO(),
            DAOFactory.createWorkoutPlanDAO()
        );
    }
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize table columns
        initializeTables();
        
        // Initialize combo boxes
        initializeComboBoxes();
        
        // Start date/time update timer
        startDateTimeUpdate();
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
        // Today's Schedule Table
        scheduleTimeColumn.setCellValueFactory(data -> data.getValue().timeProperty());
        scheduleClientColumn.setCellValueFactory(data -> data.getValue().clientProperty());
        scheduleTypeColumn.setCellValueFactory(data -> data.getValue().typeProperty());
        scheduleStatusColumn.setCellValueFactory(data -> data.getValue().statusProperty());
        scheduleActionsColumn.setCellValueFactory(data -> data.getValue().actionsProperty());

        // Plan Exercises Table
        planExerciseNameColumn.setCellValueFactory(data -> data.getValue().nameProperty());
        planExerciseDayColumn.setCellValueFactory(data -> data.getValue().dayProperty());
        planExerciseSetsColumn.setCellValueFactory(data -> data.getValue().setsProperty());
        planExerciseRepsColumn.setCellValueFactory(data -> data.getValue().repsProperty());
        planExerciseWeightColumn.setCellValueFactory(data -> data.getValue().weightProperty());
        planExerciseActionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button removeBtn = new Button("Remove");
            {
                removeBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-size: 11px;");
                removeBtn.setOnAction(event -> {
                    ExerciseInPlanRecord record = getTableView().getItems().get(getIndex());
                    draftExercises.remove(record.getEip());
                    updateDraftTable();
                });
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : removeBtn);
            }
        });
        
        // Recent Updates Table
        updateClientColumn.setCellValueFactory(data -> data.getValue().clientProperty());
        updateTypeColumn.setCellValueFactory(data -> data.getValue().typeProperty());
        updateDateColumn.setCellValueFactory(data -> data.getValue().dateProperty());
        updateNotesColumn.setCellValueFactory(data -> data.getValue().notesProperty());
    }
    
    /**
     * Initializes combo boxes
     */
    private void initializeComboBoxes() {
        // Difficulty levels
        difficultyComboBox.getItems().addAll("Beginner", "Intermediate", "Advanced");
        
        // Days of week
        dayComboBox.getItems().addAll("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday", "Full Body");
        
        // Load Exercises
        try {
            exerciseComboBox.getItems().setAll(DAOFactory.createExerciseDAO().findAll());
            exerciseComboBox.setCellFactory(lv -> new ListCell<>() {
                @Override protected void updateItem(Exercise item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : item.getName());
                }
            });
            exerciseComboBox.setButtonCell(new ListCell<>() {
                @Override protected void updateItem(Exercise item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : item.getName());
                }
            });
        } catch (Exception e) {
            System.err.println("Error loading exercises: " + e.getMessage());
        }
    }
    
    /**
     * Loads dashboard data
     */
    private void loadDashboardData() {
        try {
            // Load trainer statistics
            loadTrainerStats();
            
            // Load today's schedule
            loadTodaySchedule();
            
            // Load recent client updates
            loadRecentUpdates();
            
        } catch (Exception e) {
            System.err.println("Error loading dashboard data: " + e.getMessage());
        }
    }
    
    /**
     * Loads trainer statistics
     */
    private void loadTrainerStats() {
        try {
            int trainerId = resolveCurrentTrainerId();
            if (trainerId <= 0) return;

            List<Booking> todayBookings = bookingService.getTrainerBookings(trainerId).stream()
                .filter(b -> b.getStartDateTime().toLocalDate().equals(LocalDateTime.now().toLocalDate()))
                .collect(java.util.stream.Collectors.toList());
            
            todaySessionsLabel.setText(String.valueOf(todayBookings.size()));
            
            // Total clients can be estimated from unique member IDs in bookings
            long uniqueClients = bookingService.getTrainerBookings(trainerId).stream()
                .map(Booking::getMemberId)
                .distinct()
                .count();
            totalClientsLabel.setText(String.valueOf(uniqueClients));
            
            weeklyHoursLabel.setText(String.valueOf(todayBookings.size() * 1.5)); // Estimate
            
        } catch (Exception e) {
            System.err.println("Error loading trainer stats: " + e.getMessage());
        }
    }
    
    /**
     * Loads today's schedule
     */
    private void loadTodaySchedule() {
        try {
            int trainerId = resolveCurrentTrainerId();
            if (trainerId <= 0) return;

            todayScheduleTable.getItems().clear();
            List<Booking> bookings = bookingService.getTrainerBookings(trainerId).stream()
                .filter(b -> b.getStartDateTime().toLocalDate().equals(LocalDateTime.now().toLocalDate()))
                .collect(java.util.stream.Collectors.toList());

            for (Booking b : bookings) {
                String memberName = "Member #" + b.getMemberId();
                Member m = memberDAO.findById(b.getMemberId());
                if (m != null) memberName = m.getFullName();

                todayScheduleTable.getItems().add(new ScheduleRecord(
                    b.getStartDateTime().toLocalTime().toString(),
                    memberName,
                    b.getBookingType(),
                    b.getStatus(),
                    "Start"
                ));
            }
        } catch (Exception e) {
            System.err.println("Error loading today's schedule: " + e.getMessage());
        }
    }
    
    /**
     * Loads recent client updates
     */
    private void loadRecentUpdates() {
        try {
            // Mock data for demonstration
            recentUpdatesTable.getItems().addAll(
                new ClientUpdateRecord("Mike Johnson", "Progress Update", "2024-04-20", "Weight loss of 2 lbs this week"),
                new ClientUpdateRecord("Jane Smith", "Workout Plan", "2024-04-19", "New cardio plan created"),
                new ClientUpdateRecord("Alex Brown", "Goal Achievement", "2024-04-18", "Completed 5K run goal")
            );
        } catch (Exception e) {
            System.err.println("Error loading recent updates: " + e.getMessage());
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
    private void showSchedule(ActionEvent event) {
        showInfo("My Schedule", "Schedule management feature coming soon!");
    }
    
    @FXML
    private void showWorkoutPlanCreation(ActionEvent event) {
        hideAllContent();
        workoutPlanCreationContent.setVisible(true);
        workoutPlanCreationContent.setManaged(true);
        loadClients();
    }
    
    @FXML
    private void showClientProgress(ActionEvent event) {
        hideAllContent();
        clientProgressContent.setVisible(true);
        clientProgressContent.setManaged(true);
        loadTrainerClients();
        loadClientProgress();
    }
    
    @FXML
    private void showClients(ActionEvent event) {
        showInfo("My Clients", "Client management feature coming soon!");
    }
    
    @FXML
    private void showEquipmentStatus(ActionEvent event) {
        showInfo("Equipment Status", "Equipment status feature coming soon!");
    }
    
    @FXML
    private void handleLogout(ActionEvent event) {
        logout();
    }
    
    // Quick Action Methods
    @FXML
    private void quickCreateWorkout(ActionEvent event) {
        showWorkoutPlanCreation(event);
    }
    
    @FXML
    private void quickViewSchedule(ActionEvent event) {
        showSchedule(event);
    }
    
    @FXML
    private void quickUpdateProgress(ActionEvent event) {
        showClientProgress(event);
    }
    
    @FXML
    private void quickClientReports(ActionEvent event) {
        showInfo("Client Reports", "Client reports feature coming soon!");
    }
    
    // Workout Plan Creation Methods
    @FXML
    private void createWorkoutPlan(ActionEvent event) {
        try {
            Member selectedClient = clientComboBox.getValue();
            String planName = planNameField.getText().trim();
            String description = planDescriptionArea.getText().trim();
            String durationText = durationField.getText().trim();
            String difficulty = difficultyComboBox.getValue();
            
            if (selectedClient == null || planName.isEmpty() || durationText.isEmpty() || difficulty == null) {
                showError("Please fill in all required fields");
                return;
            }
            
            int duration = Integer.parseInt(durationText);
            if (duration <= 0) {
                showError("Duration must be greater than 0");
                return;
            }
            
            // Create workout plan (UC-03)
            Trainer trainer = trainerDAO.findByUserId(getCurrentUser().getUserId());
            if (trainer == null) {
                showError("Trainer profile was not found for current user.");
                return;
            }
            WorkoutPlan workoutPlan = workoutPlanService.createWorkoutPlan(
                selectedClient.getMemberId(),
                trainer.getTrainerId(),
                planName,
                description,
                duration,
                difficulty,
                draftExercises
            );
            
            if (workoutPlan != null) {
                showSuccess("Workout plan created and published! Member has been notified.");
                clearWorkoutPlanForm();
                showDashboard(event);
            } else {
                showError("Failed to create workout plan");
            }
            
        } catch (NumberFormatException e) {
            showError("Please enter a valid number for duration");
        } catch (Exception e) {
            showError("Error creating workout plan: " + e.getMessage());
        }
    }
    
    @FXML
    private void addExercises(ActionEvent event) {
        try {
            Member selectedClient = clientComboBox.getValue();
            if (selectedClient == null) {
                showError("Select a client first to generate AI suggestions.");
                return;
            }
            List<AIWorkoutSuggestionService.PlanVariant> variants =
                aiWorkoutSuggestionService.generateRankedSuggestions(selectedClient, planDescriptionArea.getText());
            if (variants.isEmpty()) {
                showInfo("AI Suggestions", "No suggestions available with current data.");
                return;
            }
            AIWorkoutSuggestionService.PlanVariant top = variants.get(0);
            planNameField.setText(top.planName());
            if (difficultyComboBox.getItems().contains(top.difficulty())) {
                difficultyComboBox.setValue(top.difficulty());
            }
            showInfo("AI Suggestions", "Top suggestion applied: " + top.planName() + " (score " + top.score() + ")");
        } catch (Exception e) {
            showError("Failed to generate AI suggestions: " + e.getMessage());
        }
    }
    
    // Helper Methods
    private void hideAllContent() {
        dashboardContent.setVisible(false);
        dashboardContent.setManaged(false);
        workoutPlanCreationContent.setVisible(false);
        workoutPlanCreationContent.setManaged(false);
        clientProgressContent.setVisible(false);
        clientProgressContent.setManaged(false);
    }
    
    private void loadTrainerClients() {
        try {
            // Get current trainer's clients - using existing method
            List<Member> clients = memberDAO.findActiveMembers();
            progressClientComboBox.getItems().clear();
            progressClientComboBox.getItems().addAll(clients);
            
            if (!clients.isEmpty()) {
                progressClientComboBox.setPromptText("No clients assigned");
            } else {
                progressClientComboBox.setValue(clients.get(0));
            }
        } catch (Exception e) {
            System.err.println("Error loading trainer clients: " + e.getMessage());
        }
    }
    
    private void loadClientProgress() {
        try {
            Member selectedClient = progressClientComboBox.getValue();
            if (selectedClient == null) {
                return;
            }
            
            // Fetch actual progress records
            List<business.models.ProgressRecord> progressRecords = progressService.getMemberProgress(selectedClient.getMemberId());
            
            if (progressRecords != null && !progressRecords.isEmpty()) {
                // Update labels with latest record
                business.models.ProgressRecord latest = progressRecords.get(0);
                progressWeightLabel.setText(latest.getWeight() != null ? latest.getWeight().toString() + " lbs" : "N/A");
                progressBodyFatLabel.setText(latest.getBodyFatPercentage() != null ? latest.getBodyFatPercentage().toString() + "%" : "N/A");
                progressMuscleLabel.setText(latest.getMuscleMass() != null ? latest.getMuscleMass().toString() + " lbs" : "N/A");
                progressScoreLabel.setText("N/A");
            } else {
                progressWeightLabel.setText("N/A");
                progressBodyFatLabel.setText("N/A");
                progressMuscleLabel.setText("N/A");
                progressScoreLabel.setText("N/A");
            }
            
            loadProgressHistoryTable(progressRecords);
            
        } catch (Exception e) {
            System.err.println("Error loading client progress: " + e.getMessage());
        }
    }
    
    private void loadProgressHistoryTable(List<business.models.ProgressRecord> progressRecords) {
        try {
            List<ProgressRecord> viewRecords = new ArrayList<>();
            
            if (progressRecords != null) {
                for (business.models.ProgressRecord rec : progressRecords) {
                    viewRecords.add(new ProgressRecord(
                        rec.getRecordId(),
                        rec.getRecordDate() != null ? rec.getRecordDate().toString() : "N/A",
                        rec.getWeight() != null ? rec.getWeight().toString() + " lbs" : "N/A",
                        rec.getBodyFatPercentage() != null ? rec.getBodyFatPercentage().toString() + "%" : "N/A",
                        rec.getMuscleMass() != null ? rec.getMuscleMass().toString() + " lbs" : "N/A",
                        rec.getNotes() != null ? rec.getNotes() : ""
                    ));
                }
            }
            
            progressHistoryTable.getItems().setAll(viewRecords);
            
            // Set up table columns
            progressDateColumn.setCellValueFactory(data -> data.getValue().dateProperty());
            progressWeightColumn.setCellValueFactory(data -> data.getValue().weightProperty());
            progressBodyFatColumn.setCellValueFactory(data -> data.getValue().bodyFatProperty());
            progressMuscleColumn.setCellValueFactory(data -> data.getValue().muscleProperty());
            progressNotesColumn.setCellValueFactory(data -> data.getValue().notesProperty());
            
            // Add action buttons
            progressActionsColumn.setCellFactory(param -> new TableCell<>() {
                private final Button editButton = new Button("Edit");
                private final Button viewButton = new Button("View");
                
                {
                    editButton.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-size: 11px; margin-right: 5px;");
                    viewButton.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-size: 11px;");
                    
                    editButton.setOnAction(event -> {
                        ProgressRecord record = getTableView().getItems().get(getIndex());
                        editProgressRecord(record);
                    });
                    
                    viewButton.setOnAction(event -> {
                        ProgressRecord record = getTableView().getItems().get(getIndex());
                        viewProgressDetails(record);
                    });
                }
                
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        javafx.scene.layout.HBox buttonBox = new javafx.scene.layout.HBox(5, viewButton, editButton);
                        setGraphic(buttonBox);
                    }
                }
            });
            
        } catch (Exception e) {
            System.err.println("Error loading progress history table: " + e.getMessage());
        }
    }
    
    @FXML
    private void loadClientProgress(ActionEvent event) {
        loadClientProgress();
        showSuccess("Client progress loaded successfully!");
    }
    
    @FXML
    private void updateClientProgress(ActionEvent event) {
        try {
            Member selectedClient = progressClientComboBox.getValue();
            if (selectedClient == null) {
                showError("Please select a client first.");
                return;
            }
            
            Dialog<business.models.ProgressRecord> dialog = new Dialog<>();
            dialog.setTitle("Update Progress");
            dialog.setHeaderText("Log new progress for " + selectedClient.getFullName());
            
            ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);
            
            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));
            
            TextField weightField = new TextField();
            weightField.setPromptText("e.g. 180.5");
            TextField bodyFatField = new TextField();
            bodyFatField.setPromptText("e.g. 15.2");
            TextField muscleMassField = new TextField();
            muscleMassField.setPromptText("e.g. 140.0");
            TextArea notesArea = new TextArea();
            notesArea.setPromptText("Add any progress notes here...");
            notesArea.setPrefRowCount(3);
            
            grid.add(new Label("Weight (lbs):"), 0, 0);
            grid.add(weightField, 1, 0);
            grid.add(new Label("Body Fat (%):"), 0, 1);
            grid.add(bodyFatField, 1, 1);
            grid.add(new Label("Muscle Mass (lbs):"), 0, 2);
            grid.add(muscleMassField, 1, 2);
            grid.add(new Label("Notes:"), 0, 3);
            grid.add(notesArea, 1, 3);
            
            dialog.getDialogPane().setContent(grid);
            
            // Enable/Disable save button depending on whether a weight was entered.
            Node saveButton = dialog.getDialogPane().lookupButton(saveButtonType);
            saveButton.setDisable(true);
            weightField.textProperty().addListener((observable, oldValue, newValue) -> {
                saveButton.setDisable(newValue.trim().isEmpty());
            });
            
            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    try {
                        BigDecimal weight = new BigDecimal(weightField.getText().trim());
                        BigDecimal bodyFat = bodyFatField.getText().trim().isEmpty() ? null : new BigDecimal(bodyFatField.getText().trim());
                        BigDecimal muscleMass = muscleMassField.getText().trim().isEmpty() ? null : new BigDecimal(muscleMassField.getText().trim());
                        String notes = notesArea.getText().trim();
                        
                        return progressService.recordProgress(selectedClient.getMemberId(), weight, bodyFat, muscleMass, null, notes);
                    } catch (NumberFormatException e) {
                        showError("Invalid number format. Please check your inputs.");
                        return null;
                    }
                }
                return null;
            });
            
            dialog.showAndWait().ifPresent(record -> {
                showSuccess("Progress updated successfully!");
                loadClientProgress();
            });
            
        } catch (Exception e) {
            showError("Error opening progress update dialog: " + e.getMessage());
        }
    }
    
    private void editProgressRecord(ProgressRecord record) {
        // Placeholder for editing individual progress records
        showInfo("Edit Progress", "Edit progress feature coming soon!");
    }
    
    private void viewProgressDetails(ProgressRecord record) {
        String details = "Progress Details:\n\n" +
            "Date: " + record.getDate() + "\n" +
            "Weight: " + record.getWeight() + "\n" +
            "Body Fat: " + record.getBodyFat() + "\n" +
            "Muscle Mass: " + record.getMuscle() + "\n" +
            "Notes: " + record.getNotes();
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Progress Details");
        alert.setHeaderText(null);
        alert.setContentText(details);
        alert.showAndWait();
    }
    
    private int resolveCurrentTrainerId() {
        try {
            Trainer trainer = trainerDAO.findByUserId(getCurrentUser().getUserId());
            return trainer != null ? trainer.getTrainerId() : -1;
        } catch (Exception e) {
            return -1;
        }
    }
    
    private void loadClients() {
        try {
            clientComboBox.getItems().setAll(memberDAO.findActiveMembers());
            clientComboBox.setCellFactory(listView -> new ListCell<>() {
                @Override
                protected void updateItem(Member item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : item.getFullName());
                }
            });
            clientComboBox.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(Member item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "" : item.getFullName());
                }
            });
        } catch (Exception e) {
            showError("Error loading clients: " + e.getMessage());
        }
    }
    
    @FXML
    private void clearWorkoutPlanForm(ActionEvent event) {
        clearWorkoutPlanForm();
    }

    private void clearWorkoutPlanForm() {
        planNameField.clear();
        planDescriptionArea.clear();
        durationField.clear();
        difficultyComboBox.setValue(null);
        draftExercises.clear();
        updateDraftTable();
        exerciseComboBox.setValue(null);
        dayComboBox.setValue(null);
        setsField.clear();
        repsField.clear();
        weightField.clear();
        restField.clear();
    }

    @FXML
    private void handleAddExercise(ActionEvent event) {
        try {
            Exercise selected = exerciseComboBox.getValue();
            String day = dayComboBox.getValue();
            String setsText = setsField.getText().trim();
            String repsText = repsField.getText().trim();
            String weightText = weightField.getText().trim();
            String restText = restField.getText().trim();

            if (selected == null || day == null || setsText.isEmpty() || repsText.isEmpty()) {
                showError("Please select exercise, day, sets, and reps.");
                return;
            }

            ExerciseInPlan eip = new ExerciseInPlan();
            eip.setExerciseId(selected.getExerciseId());
            eip.setExercise(selected);
            eip.setDayOfWeek(day);
            eip.setSets(Integer.parseInt(setsText));
            eip.setReps(Integer.parseInt(repsText));
            eip.setWeight(weightText.isEmpty() ? java.math.BigDecimal.ZERO : new java.math.BigDecimal(weightText));
            eip.setRestTimeSeconds(restText.isEmpty() ? 60 : Integer.parseInt(restText));
            eip.setOrderIndex(draftExercises.size() + 1);

            draftExercises.add(eip);
            updateDraftTable();

            // Clear exercise inputs
            exerciseComboBox.setValue(null);
            setsField.clear();
            repsField.clear();
            weightField.clear();
            restField.clear();

        } catch (NumberFormatException e) {
            showError("Please enter valid numbers for sets, reps, weight, and rest.");
        }
    }

    private void updateDraftTable() {
        planExercisesTable.getItems().clear();
        for (ExerciseInPlan eip : draftExercises) {
            planExercisesTable.getItems().add(new ExerciseInPlanRecord(eip));
        }
    }

    /**
     * Helper class for exercise draft table
     */
    public static class ExerciseInPlanRecord {
        private final ExerciseInPlan eip;
        public ExerciseInPlanRecord(ExerciseInPlan eip) { this.eip = eip; }
        public ExerciseInPlan getEip() { return eip; }
        public javafx.beans.property.StringProperty nameProperty() { return new javafx.beans.property.SimpleStringProperty(eip.getExercise() != null ? eip.getExercise().getName() : "Unknown"); }
        public javafx.beans.property.StringProperty dayProperty() { return new javafx.beans.property.SimpleStringProperty(eip.getDayOfWeek()); }
        public javafx.beans.property.StringProperty setsProperty() { return new javafx.beans.property.SimpleStringProperty(String.valueOf(eip.getSets())); }
        public javafx.beans.property.StringProperty repsProperty() { return new javafx.beans.property.SimpleStringProperty(String.valueOf(eip.getReps())); }
        public javafx.beans.property.StringProperty weightProperty() { return new javafx.beans.property.SimpleStringProperty(eip.getWeight() + " lbs"); }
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
    
    // Helper class for schedule records
    public static class ScheduleRecord {
        private final String time;
        private final String client;
        private final String type;
        private final String status;
        private final String actions;
        
        public ScheduleRecord(String time, String client, String type, String status, String actions) {
            this.time = time;
            this.client = client;
            this.type = type;
            this.status = status;
            this.actions = actions;
        }
        
        public javafx.beans.property.StringProperty timeProperty() {
            return new javafx.beans.property.SimpleStringProperty(time);
        }
        
        public javafx.beans.property.StringProperty clientProperty() {
            return new javafx.beans.property.SimpleStringProperty(client);
        }
        
        public javafx.beans.property.StringProperty typeProperty() {
            return new javafx.beans.property.SimpleStringProperty(type);
        }
        
        public javafx.beans.property.StringProperty statusProperty() {
            return new javafx.beans.property.SimpleStringProperty(status);
        }
        
        public javafx.beans.property.StringProperty actionsProperty() {
            return new javafx.beans.property.SimpleStringProperty(actions);
        }
    }
    
    // Helper class for client update records
    public static class ClientUpdateRecord {
        private final String client;
        private final String type;
        private final String date;
        private final String notes;
        
        public ClientUpdateRecord(String client, String type, String date, String notes) {
            this.client = client;
            this.type = type;
            this.date = date;
            this.notes = notes;
        }
        
        public javafx.beans.property.StringProperty clientProperty() {
            return new javafx.beans.property.SimpleStringProperty(client);
        }
        
        public javafx.beans.property.StringProperty typeProperty() {
            return new javafx.beans.property.SimpleStringProperty(type);
        }
        
        public javafx.beans.property.StringProperty dateProperty() {
            return new javafx.beans.property.SimpleStringProperty(date);
        }
        
        public javafx.beans.property.StringProperty notesProperty() {
            return new javafx.beans.property.SimpleStringProperty(notes);
        }
    }
}
