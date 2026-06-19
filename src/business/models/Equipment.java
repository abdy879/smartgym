package business.models;

import java.time.LocalDate;

/**
 * Represents gym equipment in the MuscleForge system.
 * Tracks equipment status, location, and maintenance information.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class Equipment {
    private int equipmentId;
    private String name;
    private String type;
    private String status;
    private String location;
    private LocalDate purchaseDate;
    private LocalDate lastMaintenanceDate;
    private int maintenanceIntervalMonths;
    private int usageCount;
    private int stockQuantity;
    private int availableQuantity;

    /**
     * Default constructor
     */
    public Equipment() {
        this.status = "Available";
        this.maintenanceIntervalMonths = 3;
        this.usageCount = 0;
        this.stockQuantity = 10;
        this.availableQuantity = 10;
    }

    /**
     * Constructor with essential fields
     * 
     * @param name the equipment name
     * @param type the equipment type
     * @param location the equipment location
     */
    public Equipment(String name, String type, String location) {
        this();
        this.name = name;
        this.type = type;
        this.location = location;
    }

    /**
     * Full constructor
     * 
     * @param equipmentId the equipment ID
     * @param name the equipment name
     * @param type the equipment type
     * @param status the current status
     * @param location the equipment location
     * @param purchaseDate the purchase date
     * @param lastMaintenanceDate the last maintenance date
     * @param maintenanceIntervalMonths the maintenance interval in months
     * @param usageCount the total usage count
     */
    public Equipment(int equipmentId, String name, String type, String status, 
                     String location, LocalDate purchaseDate, LocalDate lastMaintenanceDate, 
                     int maintenanceIntervalMonths, int usageCount) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.type = type;
        this.status = status;
        this.location = location;
        this.purchaseDate = purchaseDate;
        this.lastMaintenanceDate = lastMaintenanceDate;
        this.maintenanceIntervalMonths = maintenanceIntervalMonths;
        this.usageCount = usageCount;
    }

    // Getters and Setters
    public int getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(int equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public LocalDate getLastMaintenanceDate() {
        return lastMaintenanceDate;
    }

    public void setLastMaintenanceDate(LocalDate lastMaintenanceDate) {
        this.lastMaintenanceDate = lastMaintenanceDate;
    }

    public int getMaintenanceIntervalMonths() {
        return maintenanceIntervalMonths;
    }

    public void setMaintenanceIntervalMonths(int maintenanceIntervalMonths) {
        this.maintenanceIntervalMonths = maintenanceIntervalMonths;
    }

    public int getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(int usageCount) {
        this.usageCount = usageCount;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    /**
     * Checks if the equipment is currently available for use
     * 
     * @return true if available, false otherwise
     */
    public boolean isAvailable() {
        return "Available".equals(status);
    }

    /**
     * Checks if the equipment is currently in use
     * 
     * @return true if in use, false otherwise
     */
    public boolean isInUse() {
        return "InUse".equals(status);
    }

    /**
     * Checks if the equipment needs maintenance
     * 
     * @return true if maintenance is needed, false otherwise
     */
    public boolean needsMaintenance() {
        if (lastMaintenanceDate == null) return true;
        
        LocalDate nextMaintenanceDate = lastMaintenanceDate.plusMonths(maintenanceIntervalMonths);
        return LocalDate.now().isAfter(nextMaintenanceDate) || 
               "Maintenance".equals(status) || 
               "OutOfOrder".equals(status);
    }

    /**
     * Gets the number of days until next maintenance
     * 
     * @return days until maintenance, or negative if overdue
     */
    public long getDaysUntilMaintenance() {
        if (lastMaintenanceDate == null) return 0;
        
        LocalDate nextMaintenanceDate = lastMaintenanceDate.plusMonths(maintenanceIntervalMonths);
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), nextMaintenanceDate);
    }

    /**
     * Marks the equipment as in use
     */
    public void markInUse() {
        this.status = "InUse";
    }

    /**
     * Marks the equipment as available
     */
    public void markAvailable() {
        this.status = "Available";
    }

    /**
     * Puts the equipment in maintenance status
     */
    public void markForMaintenance() {
        this.status = "Maintenance";
    }

    /**
     * Marks the equipment as out of order
     */
    public void markOutOfOrder() {
        this.status = "OutOfOrder";
    }

    /**
     * Records maintenance completion
     */
    public void completeMaintenance() {
        this.lastMaintenanceDate = LocalDate.now();
        this.status = "Available";
    }

    /**
     * Increments the usage count
     */
    /**
     * Decrements the available quantity
     */
    public boolean decrementAvailable() {
        if (availableQuantity > 0) {
            this.availableQuantity--;
            if (availableQuantity == 0) {
                this.status = "InUse";
            }
            return true;
        }
        return false;
    }

    /**
     * Increments the available quantity
     */
    public void incrementAvailable() {
        if (availableQuantity < stockQuantity) {
            this.availableQuantity++;
            if (availableQuantity > 0 && "InUse".equals(status)) {
                this.status = "Available";
            }
        }
    }

    /**
     * Restocks the equipment to full capacity
     */
    public void restock() {
        this.availableQuantity = stockQuantity;
        if ("InUse".equals(status)) {
            this.status = "Available";
        }
    }

    /**
     * Validates the equipment data
     * 
     * @return true if valid, false otherwise
     */
    public boolean validate() {
        return name != null && !name.trim().isEmpty() &&
               type != null && !type.trim().isEmpty() &&
               status != null && (
                   status.equals("Available") ||
                   status.equals("InUse") ||
                   status.equals("Maintenance") ||
                   status.equals("OutOfOrder")
               ) &&
               location != null && !location.trim().isEmpty() &&
               maintenanceIntervalMonths > 0 &&
               usageCount >= 0;
    }

    @Override
    public String toString() {
        return "Equipment{" +
                "equipmentId=" + equipmentId +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", status='" + status + '\'' +
                ", location='" + location + '\'' +
                ", usageCount=" + usageCount +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Equipment equipment = (Equipment) o;
        return equipmentId == equipment.equipmentId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(equipmentId);
    }
}
