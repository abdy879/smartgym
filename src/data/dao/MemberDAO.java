package data.dao;

import business.models.Member;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object for Member entities.
 * Handles database operations for member management.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public interface MemberDAO extends BaseDAO<Member, Integer> {
    
    /**
     * Finds a member by user ID
     * 
     * @param userId the user ID
     * @return the member if found, null otherwise
     * @throws SQLException if database error occurs
     */
    Member findByUserId(int userId) throws SQLException;
    
    /**
     * Searches for members by name
     * 
     * @param firstName the first name to search for
     * @param lastName the last name to search for
     * @return list of matching members
     * @throws SQLException if database error occurs
     */
    List<Member> findByName(String firstName, String lastName) throws SQLException;
    
    /**
     * Finds members who joined within a date range
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @return list of members who joined in the date range
     * @throws SQLException if database error occurs
     */
    List<Member> findByJoinDateRange(java.time.LocalDate startDate, java.time.LocalDate endDate) throws SQLException;
    
    /**
     * Finds members within an age range
     * 
     * @param minAge minimum age
     * @param maxAge maximum age
     * @return list of members within the age range
     * @throws SQLException if database error occurs
     */
    List<Member> findByAgeRange(int minAge, int maxAge) throws SQLException;
    
    /**
     * Gets all active members
     * 
     * @return list of active members
     * @throws SQLException if database error occurs
     */
    List<Member> findActiveMembers() throws SQLException;
    
    /**
     * Gets member count by age group
     * 
     * @param ageGroup the age group (e.g., "18-25", "26-35", etc.)
     * @return number of members in the age group
     * @throws SQLException if database error occurs
     */
    int getMemberCountByAgeGroup(String ageGroup) throws SQLException;
    
    /**
     * Updates member contact information
     * 
     * @param memberId the member ID
     * @param phone the new phone number
     * @param address the new address
     * @param emergencyContact the new emergency contact
     * @return true if updated, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean updateContactInfo(int memberId, String phone, String address, String emergencyContact) throws SQLException;
}
