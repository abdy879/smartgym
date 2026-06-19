package ui.models;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Record class for displaying maintenance alerts in TableView.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class MaintenanceAlertRecord {
    private final StringProperty priority;
    private final StringProperty equipmentName;
    private final StringProperty message;
    private final StringProperty alertDate;
    private final StringProperty status;
    private final int alertId;
    
    public MaintenanceAlertRecord(int alertId, String priority, String equipmentName, 
                             String message, String alertDate, String status) {
        this.alertId = alertId;
        this.priority = new SimpleStringProperty(priority);
        this.equipmentName = new SimpleStringProperty(equipmentName);
        this.message = new SimpleStringProperty(message);
        this.alertDate = new SimpleStringProperty(alertDate);
        this.status = new SimpleStringProperty(status);
    }
    
    public int getAlertId() {
        return alertId;
    }
    
    public StringProperty priorityProperty() {
        return priority;
    }
    
    public String getPriority() {
        return priority.get();
    }
    
    public StringProperty equipmentNameProperty() {
        return equipmentName;
    }
    
    public String getEquipmentName() {
        return equipmentName.get();
    }
    
    public StringProperty messageProperty() {
        return message;
    }
    
    public String getMessage() {
        return message.get();
    }
    
    public StringProperty alertDateProperty() {
        return alertDate;
    }
    
    public String getAlertDate() {
        return alertDate.get();
    }
    
    public StringProperty statusProperty() {
        return status;
    }
    
    public String getStatus() {
        return status.get();
    }
}
