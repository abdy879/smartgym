package business.models;

import java.time.LocalDateTime;

/**
 * Represents equipment usage in the MuscleForge system.
 * Tracks when and how long equipment is used by members.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class EquipmentUsage {
    private int usageId;
    private int equipmentId;
    private int memberId;
    private LocalDateTime usageDate;
    private Integer durationMinutes;
    
    // Associated objects
    private Equipment equipment;
    private Member member;

    /**
     * Default constructor
     */
    public EquipmentUsage() {
        this.usageDate = LocalDateTime.now();
    }

    /**
     * Constructor with essential fields
     * 
     * @param equipmentId the equipment ID
     * @param memberId the member ID
     */
    public EquipmentUsage(int equipmentId, int memberId) {
        this();
        this.equipmentId = equipmentId;
        this.memberId = memberId;
    }

    /**
     * Full constructor
     * 
     * @param usageId the usage ID
     * @param equipmentId the equipment ID
     * @param memberId the member ID
     * @param usageDate the usage date
     * @param durationMinutes the duration in minutes
     */
    public EquipmentUsage(int usageId, int equipmentId, int memberId, 
                          LocalDateTime usageDate, Integer durationMinutes) {
        this.usageId = usageId;
        this.equipmentId = equipmentId;
        this.memberId = memberId;
        this.usageDate = usageDate;
        this.durationMinutes = durationMinutes;
    }

    // Getters and Setters
    public int getUsageId() {
        return usageId;
    }

    public void setUsageId(int usageId) {
        this.usageId = usageId;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(int equipmentId) {
        this.equipmentId = equipmentId;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public LocalDateTime getUsageDate() {
        return usageDate;
    }

    public void setUsageDate(LocalDateTime usageDate) {
        this.usageDate = usageDate;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Equipment getEquipment() {
        return equipment;
    }

    public void setEquipment(Equipment equipment) {
        this.equipment = equipment;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    /**
     * Checks if duration information is available
     * 
     * @return true if duration is available, false otherwise
     */
    public boolean hasDuration() {
        return durationMinutes != null && durationMinutes > 0;
    }

    /**
     * Gets the duration in hours
     * 
     * @return duration in hours, or null if not available
     */
    public Double getDurationHours() {
        if (!hasDuration()) return null;
        return durationMinutes / 60.0;
    }

    /**
     * Checks if this usage occurred today
     * 
     * @return true if today, false otherwise
     */
    public boolean isToday() {
        return usageDate.toLocalDate().equals(LocalDateTime.now().toLocalDate());
    }

    /**
     * Checks if this usage occurred within the last 24 hours
     * 
     * @return true if within last 24 hours, false otherwise
     */
    public boolean isWithinLast24Hours() {
        return usageDate.isAfter(LocalDateTime.now().minusHours(24));
    }

    /**
     * Gets the number of hours since this usage
     * 
     * @return hours since usage
     */
    public long getHoursSinceUsage() {
        return java.time.temporal.ChronoUnit.HOURS.between(usageDate, LocalDateTime.now());
    }

    /**
     * Gets the number of days since this usage
     * 
     * @return days since usage
     */
    public long getDaysSinceUsage() {
        return java.time.temporal.ChronoUnit.DAYS.between(usageDate.toLocalDate(), LocalDateTime.now().toLocalDate());
    }

    /**
     * Ends the usage session and records the duration
     * 
     * @param endDateTime the end time
     */
    public void endUsage(LocalDateTime endDateTime) {
        if (durationMinutes == null && endDateTime != null) {
            this.durationMinutes = (int) java.time.temporal.ChronoUnit.MINUTES.between(usageDate, endDateTime);
        }
    }

    /**
     * Creates a usage record for a specific duration
     * 
     * @param equipmentId the equipment ID
     * @param memberId the member ID
     * @param durationMinutes the duration in minutes
     * @return a new equipment usage record
     */
    public static EquipmentUsage createWithDuration(int equipmentId, int memberId, int durationMinutes) {
        EquipmentUsage usage = new EquipmentUsage(equipmentId, memberId);
        usage.setDurationMinutes(durationMinutes);
        return usage;
    }

    /**
     * Validates the equipment usage data
     * 
     * @return true if valid, false otherwise
     */
    public boolean validate() {
        return equipmentId > 0 &&
               memberId > 0 &&
               usageDate != null &&
               !usageDate.isAfter(LocalDateTime.now()) &&
               (durationMinutes == null || durationMinutes >= 0);
    }

    @Override
    public String toString() {
        return "EquipmentUsage{" +
                "usageId=" + usageId +
                ", equipmentId=" + equipmentId +
                ", memberId=" + memberId +
                ", usageDate=" + usageDate +
                ", durationMinutes=" + durationMinutes +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EquipmentUsage that = (EquipmentUsage) o;
        return usageId == that.usageId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(usageId);
    }
}
