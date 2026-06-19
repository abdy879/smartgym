package business.services;

import business.models.MaintenanceAlert;
import business.models.Equipment;
import data.dao.MaintenanceAlertDAO;
import data.dao.EquipmentDAO;
import data.dao.EquipmentUsageDAO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for handling maintenance operations.
 * Implements UC-08: Generate Maintenance Alert with usage-based alert generation.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class MaintenanceService {
    
    private final MaintenanceAlertDAO maintenanceAlertDAO;
    private final EquipmentDAO equipmentDAO;
    private final EquipmentUsageDAO equipmentUsageDAO;
    
    /**
     * Constructor
     */
    public MaintenanceService(MaintenanceAlertDAO maintenanceAlertDAO, EquipmentDAO equipmentDAO, 
                            EquipmentUsageDAO equipmentUsageDAO) {
        this.maintenanceAlertDAO = maintenanceAlertDAO;
        this.equipmentDAO = equipmentDAO;
        this.equipmentUsageDAO = equipmentUsageDAO;
    }
    
    /**
     * Generates a maintenance alert (UC-08)
     * 
     * @param equipmentId the equipment ID
     * @param alertType the alert type
     * @param message the alert message
     * @return the created maintenance alert, or null if creation fails
     */
    public MaintenanceAlert generateMaintenanceAlert(int equipmentId, String alertType, String message) {
        try {
            // Validate inputs
            if (message == null || message.trim().isEmpty()) {
                return null;
            }
            
            // Check if equipment exists
            Equipment equipment = equipmentDAO.findById(equipmentId);
            if (equipment == null) {
                return null;
            }
            
            // Create maintenance alert
            MaintenanceAlert alert = new MaintenanceAlert(equipmentId, alertType, message);
            
            // Set priority based on alert type
            if ("Emergency".equals(alertType)) {
                alert.setPriority("Critical");
            } else if ("UsageBased".equals(alertType)) {
                alert.setPriority("Medium");
            } else {
                alert.setPriority("Low");
            }
            
            alert = maintenanceAlertDAO.create(alert);
            if (alert != null) {
                alert.setEquipment(equipment);
            }
            
            return alert;
        } catch (Exception e) {
            System.err.println("Maintenance alert generation error: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Generates usage-based maintenance alerts
     * 
     * @return list of generated alerts
     */
    public List<MaintenanceAlert> generateUsageBasedAlerts() {
        try {
            List<MaintenanceAlert> alerts = List.of();
            
            // Get all equipment
            List<Equipment> equipmentList = equipmentDAO.findAll();
            
            for (Equipment equipment : equipmentList) {
                // Check if equipment needs maintenance based on usage
                if (equipment.getUsageCount() > 500) { // Threshold for usage-based maintenance
                    String message = "High usage detected (" + equipment.getUsageCount() + " uses) - inspection recommended";
                    MaintenanceAlert alert = generateMaintenanceAlert(
                        equipment.getEquipmentId(), 
                        "UsageBased", 
                        message
                    );
                    if (alert != null) {
                        alerts.add(alert);
                    }
                }
            }
            
            return alerts;
        } catch (Exception e) {
            System.err.println("Error generating usage-based alerts: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Gets open maintenance alerts
     * 
     * @return list of open maintenance alerts
     */
    public List<MaintenanceAlert> getOpenMaintenanceAlerts() {
        try {
            return maintenanceAlertDAO.findByStatus("Open");
        } catch (Exception e) {
            System.err.println("Error getting open maintenance alerts: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Resolves a maintenance alert
     * 
     * @param alertId the alert ID
     * @return true if resolved successfully, false otherwise
     */
    public boolean resolveMaintenanceAlert(int alertId) {
        try {
            return maintenanceAlertDAO.updateStatus(alertId, "Resolved");
        } catch (Exception e) {
            System.err.println("Error resolving maintenance alert: " + e.getMessage());
            return false;
        }
    }
}
