package business.services;

import business.models.ProgressRecord;
import data.dao.ProgressRecordDAO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Service for handling progress tracking operations.
 * Implements UC-06: View Member Progress with visual progress charts.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class ProgressService {
    
    private final ProgressRecordDAO progressRecordDAO;
    
    /**
     * Constructor
     */
    public ProgressService(ProgressRecordDAO progressRecordDAO) {
        this.progressRecordDAO = progressRecordDAO;
    }
    
    /**
     * Records a new progress entry
     * 
     * @param memberId the member ID
     * @param weight the weight
     * @param bodyFatPercentage the body fat percentage
     * @param muscleMass the muscle mass
     * @param measurements the measurements
     * @param notes additional notes
     * @return the created progress record, or null if creation fails
     */
    public ProgressRecord recordProgress(int memberId, BigDecimal weight, BigDecimal bodyFatPercentage, 
                                       BigDecimal muscleMass, String measurements, String notes) {
        try {
            // Create progress record
            ProgressRecord record = new ProgressRecord(memberId, weight);
            record.setBodyFatPercentage(bodyFatPercentage);
            record.setMuscleMass(muscleMass);
            record.setMeasurements(measurements);
            record.setNotes(notes);
            
            return progressRecordDAO.create(record);
        } catch (Exception e) {
            System.err.println("Progress recording error: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Gets progress history for a member (UC-06)
     * 
     * @param memberId the member ID
     * @return list of progress records
     */
    public List<ProgressRecord> getProgressHistory(int memberId) {
        try {
            return progressRecordDAO.findByMemberIdOrderByDate(memberId);
        } catch (Exception e) {
            System.err.println("Error getting progress history: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Gets progress records for a date range
     * 
     * @param memberId the member ID
     * @param startDate the start date
     * @param endDate the end date
     * @return list of progress records
     */
    public List<ProgressRecord> getProgressHistoryInRange(int memberId, LocalDate startDate, LocalDate endDate) {
        try {
            return progressRecordDAO.findByMemberIdAndDateRange(memberId, startDate, endDate);
        } catch (Exception e) {
            System.err.println("Error getting progress history in range: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Calculates weight progress for a member
     * 
     * @param memberId the member ID
     * @return weight change over time, or null if insufficient data
     */
    public BigDecimal calculateWeightProgress(int memberId) {
        try {
            List<ProgressRecord> records = getProgressHistory(memberId);
            if (records.size() < 2) {
                return null;
            }
            
            ProgressRecord first = records.get(0);
            ProgressRecord last = records.get(records.size() - 1);
            
            return last.getWeightChange(first);
        } catch (Exception e) {
            System.err.println("Error calculating weight progress: " + e.getMessage());
            return null;
        }
    }

    /**
     * Gets all progress records for a member
     */
    public List<ProgressRecord> getMemberProgress(int memberId) {
        try {
            return progressRecordDAO.findByMemberIdOrderByDate(memberId);
        } catch (Exception e) {
            System.err.println("Error getting progress: " + e.getMessage());
            return List.of();
        }
    }
}
