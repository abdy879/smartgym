package business.services;

import business.models.*;
import data.dao.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for handling booking operations.
 * Implements UC-02: Book Training Session with trainer availability and conflict checking.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class BookingService {
    
    private final BookingDAO bookingDAO;
    private final TrainerDAO trainerDAO;
    private final EquipmentDAO equipmentDAO;
    
    /**
     * Constructor
     */
    public BookingService(BookingDAO bookingDAO, TrainerDAO trainerDAO, EquipmentDAO equipmentDAO) {
        this.bookingDAO = bookingDAO;
        this.trainerDAO = trainerDAO;
        this.equipmentDAO = equipmentDAO;
    }
    
    /**
     * Books a training session (UC-02)
     * 
     * @param memberId the member ID
     * @param trainerId the trainer ID
     * @param startDateTime the start time
     * @param endDateTime the end time
     * @param notes additional notes
     * @return the created booking, or null if booking fails
     */
    public Booking bookTrainingSession(int memberId, int trainerId, LocalDateTime startDateTime, 
                                     LocalDateTime endDateTime, String notes) {
        try {
            // Validate inputs
            if (startDateTime == null || endDateTime == null || startDateTime.isAfter(endDateTime)) {
                return null;
            }
            
            // Check if trainer exists and is available
            Trainer trainer = trainerDAO.findById(trainerId);
            if (trainer == null) {
                return null;
            }
            
            // Check for trainer availability conflicts
            if (bookingDAO.hasBookingConflict(trainerId, null, startDateTime, endDateTime)) {
                return null;
            }
            
            // Create booking
            Booking booking = new Booking(memberId, startDateTime, endDateTime, "TrainingSession");
            booking.setTrainerId(trainerId);
            booking.setNotes(notes);
            
            booking = bookingDAO.create(booking);
            if (booking != null) {
                booking.setTrainer(trainer);
            }
            
            return booking;
        } catch (Exception e) {
            System.err.println("Training session booking error: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Gets available trainers for a specific date and time
     * 
     * @param dateTime the date and time
     * @return list of available trainers
     */
    public List<Trainer> getAvailableTrainers(LocalDateTime dateTime) {
        try {
            return trainerDAO.findAvailableTrainers(dateTime);
        } catch (Exception e) {
            System.err.println("Error getting available trainers: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Gets upcoming bookings for a member
     * 
     * @param memberId the member ID
     * @return list of upcoming bookings
     */
    public List<Booking> getUpcomingBookingsForMember(int memberId) {
        try {
            return bookingDAO.findUpcomingBookingsForMember(memberId);
        } catch (Exception e) {
            System.err.println("Error getting upcoming bookings: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Cancels a booking
     * 
     * @param bookingId the booking ID
     * @return true if cancelled successfully, false otherwise
     */
    public boolean cancelBooking(int bookingId) {
        try {
            return bookingDAO.updateBookingStatus(bookingId, "Cancelled");
        } catch (Exception e) {
            System.err.println("Booking cancellation error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Reserves equipment
     * 
     * @param memberId the member ID
     * @param equipmentId the equipment ID
     * @param startDateTime the start time
     * @param endDateTime the end time
     * @return the created booking, or null if booking fails
     */
    public Booking reserveEquipment(int memberId, int equipmentId, LocalDateTime startDateTime, LocalDateTime endDateTime) {
        try {
            if (startDateTime == null || endDateTime == null || startDateTime.isAfter(endDateTime)) {
                return null;
            }
            Booking booking = new Booking(memberId, startDateTime, endDateTime, "EquipmentReservation");
            booking.setNotes("Equipment ID: " + equipmentId);
            return bookingDAO.create(booking);
        } catch (Exception e) {
            System.err.println("Equipment reservation error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Gets all bookings for a member
     */
    public List<Booking> getMemberBookings(int memberId) {
        try {
            return bookingDAO.findByMemberId(memberId);
        } catch (Exception e) {
            System.err.println("Error getting member bookings: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Gets all bookings for a trainer
     */
    public List<Booking> getTrainerBookings(int trainerId) {
        try {
            return bookingDAO.findByTrainerId(trainerId);
        } catch (Exception e) {
            System.err.println("Error getting trainer bookings: " + e.getMessage());
            return List.of();
        }
    }
}
