package business.services;

import business.models.*;
import data.dao.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for handling equipment operations.
 * Implements UC-07: Reserve Equipment with real-time availability and time-slot booking.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class EquipmentService {
    
    private final EquipmentDAO equipmentDAO;
    private final BookingDAO bookingDAO;
    
    /**
     * Constructor
     */
    public EquipmentService(EquipmentDAO equipmentDAO, BookingDAO bookingDAO) {
        this.equipmentDAO = equipmentDAO;
        this.bookingDAO = bookingDAO;
    }
    
    /**
     * Reserves equipment for a specific time slot (UC-07)
     * 
     * @param memberId the member ID
     * @param equipmentId the equipment ID
     * @param startDateTime the start time
     * @param endDateTime the end time
     * @return the created booking, or null if reservation fails
     */
    public Booking reserveEquipment(int memberId, int equipmentId, LocalDateTime startDateTime, LocalDateTime endDateTime) {
        try {
            // Validate inputs
            if (startDateTime == null || endDateTime == null || startDateTime.isAfter(endDateTime)) {
                return null;
            }
            
            // Check if equipment exists and has available quantity
            Equipment equipment = equipmentDAO.findById(equipmentId);
            if (equipment == null || equipment.getAvailableQuantity() <= 0) {
                return null;
            }

            // PREVENT RESERVATION IF UNDER MAINTENANCE
            if ("Maintenance".equals(equipment.getStatus())) {
                return null;
            }
            
            // Check for booking conflicts
            if (bookingDAO.hasBookingConflict(null, equipmentId, startDateTime, endDateTime)) {
                return null;
            }
            
            // Create booking
            Booking booking = new Booking(memberId, startDateTime, endDateTime, "EquipmentReservation");
            booking.setEquipmentId(equipmentId);
            booking.setNotes("Equipment reservation for " + equipment.getName());
            
            booking = bookingDAO.create(booking);
            if (booking != null) {
                // Reduce available quantity
                int newQuantity = equipment.getAvailableQuantity() - 1;
                equipment.setAvailableQuantity(newQuantity);
                equipmentDAO.updateAvailableQuantity(equipmentId, newQuantity);
                
                booking.setEquipment(equipment);
            }
            
            return booking;
        } catch (Exception e) {
            System.err.println("Equipment reservation error: " + e.getMessage());
            return null;
        }
    }

    public List<Equipment> getAllEquipment() {
        try {
            return equipmentDAO.findAll();
        } catch (Exception e) {
            System.err.println("Error getting all equipment: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Gets available equipment for a specific time slot
     * 
     * @param dateTime the date and time
     * @return list of available equipment
     */
    public List<Equipment> getAvailableEquipment(LocalDateTime dateTime) {
        try {
            return equipmentDAO.findAvailableEquipment(dateTime);
        } catch (Exception e) {
            System.err.println("Error getting available equipment: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Gets all available equipment
     * 
     * @return list of available equipment
     */
    public List<Equipment> getAllAvailableEquipment() {
        try {
            return equipmentDAO.findAvailableEquipment();
        } catch (Exception e) {
            System.err.println("Error getting all available equipment: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Gets equipment by ID
     */
    public Equipment getEquipmentById(int equipmentId) {
        try {
            return equipmentDAO.findById(equipmentId);
        } catch (Exception e) {
            System.err.println("Error getting equipment: " + e.getMessage());
            return null;
        }
    }

    public boolean returnToStock(int equipmentId) {
        try {
            Equipment equipment = equipmentDAO.findById(equipmentId);
            if (equipment != null) {
                int newQuantity = Math.min(equipment.getStockQuantity(), equipment.getAvailableQuantity() + 1);
                return equipmentDAO.updateAvailableQuantity(equipmentId, newQuantity);
            }
            return false;
        } catch (Exception e) {
            System.err.println("Error returning equipment to stock: " + e.getMessage());
            return false;
        }
    }

    public boolean restockAll() {
        try {
            return equipmentDAO.restockAll();
        } catch (Exception e) {
            System.err.println("Error restocking all equipment: " + e.getMessage());
            return false;
        }
    }
}
