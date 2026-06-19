package business.models;

import java.time.LocalDateTime;

/**
 * Represents a maintenance alert in the MuscleForge system.
 * Tracks maintenance needs for gym equipment.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class MaintenanceAlert {
    private int alertId;
    private int equipmentId;
    private String alertType;
    private String message;
    private LocalDateTime alertDate;
    private String status;
    private String priority;
    
    // Associated object
    private Equipment equipment;

    /**
     * Default constructor
     */
    public MaintenanceAlert() {
        this.alertDate = LocalDateTime.now();
        this.status = "Open";
        this.priority = "Medium";
    }

    /**
     * Constructor with essential fields
     * 
     * @param equipmentId the equipment ID
     * @param alertType the alert type
     * @param message the alert message
     */
    public MaintenanceAlert(int equipmentId, String alertType, String message) {
        this();
        this.equipmentId = equipmentId;
        this.alertType = alertType;
        this.message = message;
    }

    /**
     * Full constructor
     * 
     * @param alertId the alert ID
     * @param equipmentId the equipment ID
     * @param alertType the alert type
     * @param message the alert message
     * @param alertDate the alert date
     * @param status the alert status
     * @param priority the alert priority
     */
    public MaintenanceAlert(int alertId, int equipmentId, String alertType, String message, 
                           LocalDateTime alertDate, String status, String priority) {
        this.alertId = alertId;
        this.equipmentId = equipmentId;
        this.alertType = alertType;
        this.message = message;
        this.alertDate = alertDate;
        this.status = status;
        this.priority = priority;
    }

    // Getters and Setters
    public int getAlertId() {
        return alertId;
    }

    public void setAlertId(int alertId) {
        this.alertId = alertId;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(int equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getAlertType() {
        return alertType;
    }

    public void setAlertType(String alertType) {
        this.alertType = alertType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getAlertDate() {
        return alertDate;
    }

    public void setAlertDate(LocalDateTime alertDate) {
        this.alertDate = alertDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public Equipment getEquipment() {
        return equipment;
    }

    public void setEquipment(Equipment equipment) {
        this.equipment = equipment;
    }

    /**
     * Checks if the alert is open
     * 
     * @return true if open, false otherwise
     */
    public boolean isOpen() {
        return "Open".equals(status);
    }

    /**
     * Checks if the alert is in progress
     * 
     * @return true if in progress, false otherwise
     */
    public boolean isInProgress() {
        return "InProgress".equals(status);
    }

    /**
     * Checks if the alert is resolved
     * 
     * @return true if resolved, false otherwise
     */
    public boolean isResolved() {
        return "Resolved".equals(status);
    }

    /**
     * Checks if this is a scheduled maintenance alert
     * 
     * @return true if scheduled, false otherwise
     */
    public boolean isScheduled() {
        return "Scheduled".equals(alertType);
    }

    /**
     * Checks if this is a usage-based maintenance alert
     * 
     * @return true if usage-based, false otherwise
     */
    public boolean isUsageBased() {
        return "UsageBased".equals(alertType);
    }

    /**
     * Checks if this is an emergency maintenance alert
     * 
     * @return true if emergency, false otherwise
     */
    public boolean isEmergency() {
        return "Emergency".equals(alertType);
    }

    /**
     * Checks if the alert has high priority
     * 
     * @return true if high priority, false otherwise
     */
    public boolean isHighPriority() {
        return "High".equals(priority) || "Critical".equals(priority);
    }

    /**
     * Checks if the alert has critical priority
     * 
     * @return true if critical priority, false otherwise
     */
    public boolean isCritical() {
        return "Critical".equals(priority);
    }

    /**
     * Marks the alert as in progress
     */
    public void markInProgress() {
        this.status = "InProgress";
    }

    /**
     * Resolves the alert
     */
    public void resolve() {
        this.status = "Resolved";
    }

    /**
     * Reopens the alert
     */
    public void reopen() {
        this.status = "Open";
    }

    /**
     * Gets the number of days since the alert was created
     * 
     * @return days since creation
     */
    public long getDaysSinceCreation() {
        return java.time.temporal.ChronoUnit.DAYS.between(alertDate.toLocalDate(), LocalDateTime.now().toLocalDate());
    }

    /**
     * Creates a scheduled maintenance alert
     * 
     * @param equipmentId the equipment ID
     * @param message the message
     * @return a new scheduled maintenance alert
     */
    public static MaintenanceAlert createScheduledAlert(int equipmentId, String message) {
        return new MaintenanceAlert(equipmentId, "Scheduled", message);
    }

    /**
     * Creates a usage-based maintenance alert
     * 
     * @param equipmentId the equipment ID
     * @param message the message
     * @return a new usage-based maintenance alert
     */
    public static MaintenanceAlert createUsageBasedAlert(int equipmentId, String message) {
        MaintenanceAlert alert = new MaintenanceAlert(equipmentId, "UsageBased", message);
        alert.setPriority("Low");
        return alert;
    }

    /**
     * Creates an emergency maintenance alert
     * 
     * @param equipmentId the equipment ID
     * @param message the message
     * @return a new emergency maintenance alert
     */
    public static MaintenanceAlert createEmergencyAlert(int equipmentId, String message) {
        MaintenanceAlert alert = new MaintenanceAlert(equipmentId, "Emergency", message);
        alert.setPriority("Critical");
        return alert;
    }

    /**
     * Validates the maintenance alert data
     * 
     * @return true if valid, false otherwise
     */
    public boolean validate() {
        return equipmentId > 0 &&
               alertType != null && (
                   alertType.equals("Scheduled") ||
                   alertType.equals("UsageBased") ||
                   alertType.equals("Emergency")
               ) &&
               message != null && !message.trim().isEmpty() &&
               alertDate != null &&
               status != null && (
                   status.equals("Open") ||
                   status.equals("InProgress") ||
                   status.equals("Resolved")
               ) &&
               priority != null && (
                   priority.equals("Low") ||
                   priority.equals("Medium") ||
                   priority.equals("High") ||
                   priority.equals("Critical")
               );
    }

    @Override
    public String toString() {
        return "MaintenanceAlert{" +
                "alertId=" + alertId +
                ", equipmentId=" + equipmentId +
                ", alertType='" + alertType + '\'' +
                ", priority='" + priority + '\'' +
                ", status='" + status + '\'' +
                ", alertDate=" + alertDate +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MaintenanceAlert that = (MaintenanceAlert) o;
        return alertId == that.alertId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(alertId);
    }
}
