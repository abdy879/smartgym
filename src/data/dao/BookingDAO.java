package data.dao;

import business.models.Booking;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object for Booking entities.
 * Handles database operations for booking management.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public interface BookingDAO extends BaseDAO<Booking, Integer> {
    
    /**
     * Finds bookings by member ID
     * 
     * @param memberId the member ID
     * @return list of bookings for the member
     * @throws SQLException if database error occurs
     */
    List<Booking> findByMemberId(int memberId) throws SQLException;
    
    /**
     * Finds bookings by trainer ID
     * 
     * @param trainerId the trainer ID
     * @return list of bookings for the trainer
     * @throws SQLException if database error occurs
     */
    List<Booking> findByTrainerId(int trainerId) throws SQLException;
    
    /**
     * Finds bookings by equipment ID
     * 
     * @param equipmentId the equipment ID
     * @return list of bookings for the equipment
     * @throws SQLException if database error occurs
     */
    List<Booking> findByEquipmentId(int equipmentId) throws SQLException;
    
    /**
     * Finds bookings by status
     * 
     * @param status the booking status
     * @return list of bookings with the specified status
     * @throws SQLException if database error occurs
     */
    List<Booking> findByStatus(String status) throws SQLException;
    
    /**
     * Finds bookings by booking type
     * 
     * @param bookingType the booking type
     * @return list of bookings of the specified type
     * @throws SQLException if database error occurs
     */
    List<Booking> findByBookingType(String bookingType) throws SQLException;
    
    /**
     * Finds bookings within a date range
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @return list of bookings within the date range
     * @throws SQLException if database error occurs
     */
    List<Booking> findByDateRange(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate) throws SQLException;
    
    /**
     * Finds bookings for a specific date
     * 
     * @param date the date to search for
     * @return list of bookings for the date
     * @throws SQLException if database error occurs
     */
    List<Booking> findByDate(java.time.LocalDate date) throws SQLException;
    
    /**
     * Finds upcoming bookings for a member
     * 
     * @param memberId the member ID
     * @return list of upcoming bookings
     * @throws SQLException if database error occurs
     */
    List<Booking> findUpcomingBookingsForMember(int memberId) throws SQLException;
    
    /**
     * Finds upcoming bookings for a trainer
     * 
     * @param trainerId the trainer ID
     * @return list of upcoming bookings
     * @throws SQLException if database error occurs
     */
    List<Booking> findUpcomingBookingsForTrainer(int trainerId) throws SQLException;
    
    /**
     * Finds past bookings for a member
     * 
     * @param memberId the member ID
     * @return list of past bookings
     * @throws SQLException if database error occurs
     */
    List<Booking> findPastBookingsForMember(int memberId) throws SQLException;
    
    /**
     * Checks for booking conflicts
     * 
     * @param trainerId the trainer ID (can be null)
     * @param equipmentId the equipment ID (can be null)
     * @param startDateTime the start time
     * @param endDateTime the end time
     * @return true if there's a conflict, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean hasBookingConflict(Integer trainerId, Integer equipmentId, 
                            java.time.LocalDateTime startDateTime, java.time.LocalDateTime endDateTime) throws SQLException;
    
    /**
     * Updates booking status
     * 
     * @param bookingId the booking ID
     * @param status the new status
     * @return true if updated, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean updateBookingStatus(int bookingId, String status) throws SQLException;
    
    /**
     * Gets booking count by status
     * 
     * @param status the booking status
     * @return number of bookings with the specified status
     * @throws SQLException if database error occurs
     */
    int getBookingCountByStatus(String status) throws SQLException;
    
    /**
     * Gets booking count by booking type
     * 
     * @param bookingType the booking type
     * @return number of bookings of the specified type
     * @throws SQLException if database error occurs
     */
    int getBookingCountByType(String bookingType) throws SQLException;
}
