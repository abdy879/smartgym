package business.models;

import java.time.LocalDateTime;

/**
 * Represents a booking in the MuscleForge system.
 * Can be for training sessions or equipment reservations.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class Booking {
    private int bookingId;
    private int memberId;
    private Integer trainerId;
    private Integer equipmentId;
    private String bookingType;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private String status;
    private String notes;
    
    // Associated objects
    private Member member;
    private Trainer trainer;
    private Equipment equipment;

    /**
     * Default constructor
     */
    public Booking() {
        this.status = "Scheduled";
        this.bookingType = "TrainingSession";
    }

    /**
     * Constructor with essential fields
     * 
     * @param memberId the member ID
     * @param startDateTime the start time
     * @param endDateTime the end time
     * @param bookingType the booking type
     */
    public Booking(int memberId, LocalDateTime startDateTime, LocalDateTime endDateTime, String bookingType) {
        this();
        this.memberId = memberId;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.bookingType = bookingType;
    }

    /**
     * Full constructor
     * 
     * @param bookingId the booking ID
     * @param memberId the member ID
     * @param trainerId the trainer ID
     * @param equipmentId the equipment ID
     * @param bookingType the booking type
     * @param startDateTime the start time
     * @param endDateTime the end time
     * @param status the booking status
     * @param notes additional notes
     */
    public Booking(int bookingId, int memberId, Integer trainerId, Integer equipmentId, 
                   String bookingType, LocalDateTime startDateTime, LocalDateTime endDateTime, 
                   String status, String notes) {
        this.bookingId = bookingId;
        this.memberId = memberId;
        this.trainerId = trainerId;
        this.equipmentId = equipmentId;
        this.bookingType = bookingType;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.status = status;
        this.notes = notes;
    }

    // Getters and Setters
    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public Integer getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(Integer trainerId) {
        this.trainerId = trainerId;
    }

    public Integer getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Integer equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getBookingType() {
        return bookingType;
    }

    public void setBookingType(String bookingType) {
        this.bookingType = bookingType;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public void setStartDateTime(LocalDateTime startDateTime) {
        this.startDateTime = startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    public void setEndDateTime(LocalDateTime endDateTime) {
        this.endDateTime = endDateTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public Trainer getTrainer() {
        return trainer;
    }

    public void setTrainer(Trainer trainer) {
        this.trainer = trainer;
    }

    public Equipment getEquipment() {
        return equipment;
    }

    public void setEquipment(Equipment equipment) {
        this.equipment = equipment;
    }

    /**
     * Gets the duration of the booking in minutes
     * 
     * @return duration in minutes
     */
    public long getDurationMinutes() {
        if (startDateTime == null || endDateTime == null) return 0;
        return java.time.temporal.ChronoUnit.MINUTES.between(startDateTime, endDateTime);
    }

    /**
     * Checks if the booking is currently active
     * 
     * @return true if active, false otherwise
     */
    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return "Scheduled".equals(status) && 
               !now.isBefore(startDateTime) && 
               now.isBefore(endDateTime);
    }

    /**
     * Checks if the booking is in the future
     * 
     * @return true if in the future, false otherwise
     */
    public boolean isFuture() {
        return startDateTime != null && LocalDateTime.now().isBefore(startDateTime);
    }

    /**
     * Checks if the booking is in the past
     * 
     * @return true if in the past, false otherwise
     */
    public boolean isPast() {
        return endDateTime != null && LocalDateTime.now().isAfter(endDateTime);
    }

    /**
     * Checks if this is a training session booking
     * 
     * @return true if training session, false otherwise
     */
    public boolean isTrainingSession() {
        return "TrainingSession".equals(bookingType);
    }

    /**
     * Checks if this is an equipment reservation
     * 
     * @return true if equipment reservation, false otherwise
     */
    public boolean isEquipmentReservation() {
        return "EquipmentReservation".equals(bookingType);
    }

    /**
     * Cancels the booking
     */
    public void cancel() {
        this.status = "Cancelled";
    }

    /**
     * Marks the booking as completed
     */
    public void complete() {
        this.status = "Completed";
    }

    /**
     * Marks the booking as no-show
     */
    public void markNoShow() {
        this.status = "NoShow";
    }

    /**
     * Checks if the booking conflicts with another booking
     * 
     * @param other the other booking to check against
     * @return true if there's a conflict, false otherwise
     */
    public boolean conflictsWith(Booking other) {
        if (this.bookingId == other.bookingId) return false;
        
        // Check if same equipment is booked at overlapping times
        if (this.equipmentId != null && this.equipmentId.equals(other.equipmentId)) {
            return timeOverlaps(this.startDateTime, this.endDateTime, 
                              other.startDateTime, other.endDateTime);
        }
        
        // Check if same trainer is booked at overlapping times
        if (this.trainerId != null && this.trainerId.equals(other.trainerId)) {
            return timeOverlaps(this.startDateTime, this.endDateTime, 
                              other.startDateTime, other.endDateTime);
        }
        
        return false;
    }

    /**
     * Helper method to check if two time ranges overlap
     */
    private boolean timeOverlaps(LocalDateTime start1, LocalDateTime end1, 
                                LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    /**
     * Validates the booking data
     * 
     * @return true if valid, false otherwise
     */
    public boolean validate() {
        return memberId > 0 &&
               bookingType != null && (
                   bookingType.equals("TrainingSession") ||
                   bookingType.equals("EquipmentReservation")
               ) &&
               startDateTime != null &&
               endDateTime != null &&
               startDateTime.isBefore(endDateTime) &&
               status != null && (
                   status.equals("Scheduled") ||
                   status.equals("Completed") ||
                   status.equals("Cancelled") ||
                   status.equals("NoShow")
               ) &&
               (trainerId != null || equipmentId != null); // Must have either trainer or equipment
    }

    @Override
    public String toString() {
        return "Booking{" +
                "bookingId=" + bookingId +
                ", memberId=" + memberId +
                ", trainerId=" + trainerId +
                ", equipmentId=" + equipmentId +
                ", bookingType='" + bookingType + '\'' +
                ", startDateTime=" + startDateTime +
                ", status='" + status + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Booking booking = (Booking) o;
        return bookingId == booking.bookingId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(bookingId);
    }
}
