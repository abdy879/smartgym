package data.dao;

import business.models.ProgressRecord;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object for ProgressRecord entities.
 * Handles database operations for progress tracking.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public interface ProgressRecordDAO extends BaseDAO<ProgressRecord, Integer> {
    
    /**
     * Finds progress records by member ID ordered by date
     * 
     * @param memberId the member ID
     * @return list of progress records ordered by date (newest first)
     * @throws SQLException if database error occurs
     */
    List<ProgressRecord> findByMemberIdOrderByDate(int memberId) throws SQLException;
    
    /**
     * Finds progress records by member ID within a date range
     * 
     * @param memberId the member ID
     * @param startDate the start date
     * @param endDate the end date
     * @return list of progress records within the date range
     * @throws SQLException if database error occurs
     */
    List<ProgressRecord> findByMemberIdAndDateRange(int memberId, java.time.LocalDate startDate, 
                                                   java.time.LocalDate endDate) throws SQLException;
    
    /**
     * Gets the latest progress record for a member
     * 
     * @param memberId the member ID
     * @return the latest progress record, or null if none exists
     * @throws SQLException if database error occurs
     */
    ProgressRecord findLatestByMemberId(int memberId) throws SQLException;
    
    /**
     * Gets progress records for a specific date
     * 
     * @param date the date
     * @return list of progress records for the date
     * @throws SQLException if database error occurs
     */
    List<ProgressRecord> findByDate(java.time.LocalDate date) throws SQLException;
}
