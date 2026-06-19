package data.dao;

import business.models.MembershipTier;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object for MembershipTier entities.
 * Handles database operations for membership tier management.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public interface MembershipTierDAO extends BaseDAO<MembershipTier, Integer> {
    
    /**
     * Finds a membership tier by name
     * 
     * @param tierName the tier name
     * @return the membership tier if found, null otherwise
     * @throws SQLException if database error occurs
     */
    MembershipTier findByName(String tierName) throws SQLException;
    
    /**
     * Gets all membership tiers ordered by monthly fee
     * 
     * @return list of membership tiers ordered by price
     * @throws SQLException if database error occurs
     */
    List<MembershipTier> findAllOrderByPrice() throws SQLException;
}
