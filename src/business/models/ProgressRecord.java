package business.models;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents a progress record for a member in the MuscleForge system.
 * Tracks physical progress measurements over time.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class ProgressRecord {
    private int recordId;
    private int memberId;
    private LocalDate recordDate;
    private BigDecimal weight;
    private BigDecimal bodyFatPercentage;
    private BigDecimal muscleMass;
    private String measurements;
    private String notes;
    
    // Associated object
    private Member member;

    /**
     * Default constructor
     */
    public ProgressRecord() {
        this.recordDate = LocalDate.now();
    }

    /**
     * Constructor with essential fields
     * 
     * @param memberId the member ID
     * @param weight the weight
     */
    public ProgressRecord(int memberId, BigDecimal weight) {
        this();
        this.memberId = memberId;
        this.weight = weight;
    }

    /**
     * Full constructor
     * 
     * @param recordId the record ID
     * @param memberId the member ID
     * @param recordDate the record date
     * @param weight the weight
     * @param bodyFatPercentage the body fat percentage
     * @param muscleMass the muscle mass
     * @param measurements the body measurements
     * @param notes additional notes
     */
    public ProgressRecord(int recordId, int memberId, LocalDate recordDate, BigDecimal weight, 
                          BigDecimal bodyFatPercentage, BigDecimal muscleMass, String measurements, String notes) {
        this.recordId = recordId;
        this.memberId = memberId;
        this.recordDate = recordDate;
        this.weight = weight;
        this.bodyFatPercentage = bodyFatPercentage;
        this.muscleMass = muscleMass;
        this.measurements = measurements;
        this.notes = notes;
    }

    // Getters and Setters
    public int getRecordId() {
        return recordId;
    }

    public void setRecordId(int recordId) {
        this.recordId = recordId;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(LocalDate recordDate) {
        this.recordDate = recordDate;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public BigDecimal getBodyFatPercentage() {
        return bodyFatPercentage;
    }

    public void setBodyFatPercentage(BigDecimal bodyFatPercentage) {
        this.bodyFatPercentage = bodyFatPercentage;
    }

    public BigDecimal getMuscleMass() {
        return muscleMass;
    }

    public void setMuscleMass(BigDecimal muscleMass) {
        this.muscleMass = muscleMass;
    }

    public String getMeasurements() {
        return measurements;
    }

    public void setMeasurements(String measurements) {
        this.measurements = measurements;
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

    /**
     * Gets the BMI (Body Mass Index) if height is available
     * Note: This would need height information, which is not currently in the model
     * 
     * @param heightInInches the height in inches
     * @return the BMI, or null if weight is not available
     */
    public BigDecimal getBMI(double heightInInches) {
        if (weight == null) return null;
        double heightInMeters = heightInInches * 0.0254;
        double bmi = weight.doubleValue() / (heightInMeters * heightInMeters);
        return new BigDecimal(String.format("%.1f", bmi));
    }

    /**
     * Gets the lean body mass
     * 
     * @return lean body mass, or null if calculations cannot be performed
     */
    public BigDecimal getLeanBodyMass() {
        if (weight == null || bodyFatPercentage == null) return null;
        BigDecimal fatMass = weight.multiply(bodyFatPercentage.divide(new BigDecimal("100")));
        return weight.subtract(fatMass);
    }

    /**
     * Checks if weight data is available
     * 
     * @return true if weight is available, false otherwise
     */
    public boolean hasWeight() {
        return weight != null;
    }

    /**
     * Checks if body fat percentage data is available
     * 
     * @return true if body fat percentage is available, false otherwise
     */
    public boolean hasBodyFat() {
        return bodyFatPercentage != null;
    }

    /**
     * Checks if muscle mass data is available
     * 
     * @return true if muscle mass is available, false otherwise
     */
    public boolean hasMuscleMass() {
        return muscleMass != null;
    }

    /**
     * Checks if measurements data is available
     * 
     * @return true if measurements are available, false otherwise
     */
    public boolean hasMeasurements() {
        return measurements != null && !measurements.trim().isEmpty();
    }

    /**
     * Calculates weight change from another progress record
     * 
     * @param previousRecord the previous record to compare against
     * @return weight change, or null if either record lacks weight data
     */
    public BigDecimal getWeightChange(ProgressRecord previousRecord) {
        if (previousRecord == null || this.weight == null || previousRecord.getWeight() == null) {
            return null;
        }
        return this.weight.subtract(previousRecord.getWeight());
    }

    /**
     * Calculates body fat percentage change from another progress record
     * 
     * @param previousRecord the previous record to compare against
     * @return body fat change, or null if either record lacks body fat data
     */
    public BigDecimal getBodyFatChange(ProgressRecord previousRecord) {
        if (previousRecord == null || this.bodyFatPercentage == null || previousRecord.getBodyFatPercentage() == null) {
            return null;
        }
        return this.bodyFatPercentage.subtract(previousRecord.getBodyFatPercentage());
    }

    /**
     * Validates the progress record data
     * 
     * @return true if valid, false otherwise
     */
    public boolean validate() {
        return memberId > 0 &&
               recordDate != null &&
               !recordDate.isAfter(LocalDate.now()) &&
               (weight == null || weight.compareTo(BigDecimal.ZERO) > 0) &&
               (bodyFatPercentage == null || 
                (bodyFatPercentage.compareTo(BigDecimal.ZERO) >= 0 && 
                 bodyFatPercentage.compareTo(new BigDecimal("100")) <= 0)) &&
               (muscleMass == null || muscleMass.compareTo(BigDecimal.ZERO) >= 0);
    }

    @Override
    public String toString() {
        return "ProgressRecord{" +
                "recordId=" + recordId +
                ", memberId=" + memberId +
                ", recordDate=" + recordDate +
                ", weight=" + weight +
                ", bodyFatPercentage=" + bodyFatPercentage +
                ", muscleMass=" + muscleMass +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProgressRecord that = (ProgressRecord) o;
        return recordId == that.recordId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(recordId);
    }
}
