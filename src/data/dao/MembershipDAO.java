package data.dao;

import business.models.Membership;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object for Membership entities.
 * Handles database operations for membership management.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public interface MembershipDAO extends BaseDAO<Membership, Integer> {
    
    /**
     * Finds memberships by member ID
     * 
     * @param memberId the member ID
     * @return list of memberships for the member
     * @throws SQLException if database error occurs
     */
    List<Membership> findByMemberId(int memberId) throws SQLException;
    
    /**
     * Finds active memberships
     * 
     * @return list of active memberships
     * @throws SQLException if database error occurs
     */
    List<Membership> findActiveMemberships() throws SQLException;
    
    /**
     * Finds expired memberships
     * 
     * @return list of expired memberships
     * @throws SQLException if database error occurs
     */
    List<Membership> findExpiredMemberships() throws SQLException;
    
    /**
     * Finds memberships by tier ID
     * 
     * @param tierId the tier ID
     * @return list of memberships with the specified tier
     * @throws SQLException if database error occurs
     */
    List<Membership> findByTierId(int tierId) throws SQLException;
    
    /**
     * Finds memberships expiring within a date range
     * 
     * @param startDate the start date
     * @param endDate the end date
     * @return list of memberships expiring in the date range
     * @throws SQLException if database error occurs
     */
    List<Membership> findExpiringInRange(java.time.LocalDate startDate, java.time.LocalDate endDate) throws SQLException;
}
