package business.models;

import java.math.BigDecimal;

/**
 * Represents a membership tier in the MuscleForge system.
 * Defines different membership levels with their benefits and pricing.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class MembershipTier {
    private int tierId;
    private String tierName;
    private BigDecimal monthlyFee;
    private int durationMonths;
    private String benefits;
    private int maxSessionsPerMonth;

    /**
     * Default constructor
     */
    public MembershipTier() {
        this.monthlyFee = BigDecimal.ZERO;
        this.durationMonths = 1;
        this.maxSessionsPerMonth = 0;
    }

    /**
     * Constructor with essential fields
     * 
     * @param tierName the name of the tier
     * @param monthlyFee the monthly fee
     * @param durationMonths the duration in months
     */
    public MembershipTier(String tierName, BigDecimal monthlyFee, int durationMonths) {
        this();
        this.tierName = tierName;
        this.monthlyFee = monthlyFee;
        this.durationMonths = durationMonths;
    }

    /**
     * Full constructor
     * 
     * @param tierId the tier ID
     * @param tierName the name of the tier
     * @param monthlyFee the monthly fee
     * @param durationMonths the duration in months
     * @param benefits the benefits description
     * @param maxSessionsPerMonth maximum sessions per month
     */
    public MembershipTier(int tierId, String tierName, BigDecimal monthlyFee, 
                          int durationMonths, String benefits, int maxSessionsPerMonth) {
        this.tierId = tierId;
        this.tierName = tierName;
        this.monthlyFee = monthlyFee;
        this.durationMonths = durationMonths;
        this.benefits = benefits;
        this.maxSessionsPerMonth = maxSessionsPerMonth;
    }

    // Getters and Setters
    public int getTierId() {
        return tierId;
    }

    public void setTierId(int tierId) {
        this.tierId = tierId;
    }

    public String getTierName() {
        return tierName;
    }

    public void setTierName(String tierName) {
        this.tierName = tierName;
    }

    public BigDecimal getMonthlyFee() {
        return monthlyFee;
    }

    public void setMonthlyFee(BigDecimal monthlyFee) {
        this.monthlyFee = monthlyFee;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public void setDurationMonths(int durationMonths) {
        this.durationMonths = durationMonths;
    }

    public String getBenefits() {
        return benefits;
    }

    public void setBenefits(String benefits) {
        this.benefits = benefits;
    }

    public int getMaxSessionsPerMonth() {
        return maxSessionsPerMonth;
    }

    public void setMaxSessionsPerMonth(int maxSessionsPerMonth) {
        this.maxSessionsPerMonth = maxSessionsPerMonth;
    }

    /**
     * Checks if this tier includes personal training sessions
     * 
     * @return true if sessions are included, false otherwise
     */
    public boolean hasTrainingSessions() {
        return maxSessionsPerMonth > 0;
    }

    /**
     * Gets the total cost for the duration
     * 
     * @return the total cost
     */
    public BigDecimal getTotalCost() {
        return monthlyFee.multiply(new BigDecimal(durationMonths));
    }

    /**
     * Validates the membership tier data
     * 
     * @return true if valid, false otherwise
     */
    public boolean validate() {
        return tierName != null && !tierName.trim().isEmpty() &&
               monthlyFee != null && monthlyFee.compareTo(BigDecimal.ZERO) >= 0 &&
               durationMonths > 0 &&
               maxSessionsPerMonth >= 0;
    }

    @Override
    public String toString() {
        return "MembershipTier{" +
                "tierId=" + tierId +
                ", tierName='" + tierName + '\'' +
                ", monthlyFee=" + monthlyFee +
                ", durationMonths=" + durationMonths +
                ", maxSessionsPerMonth=" + maxSessionsPerMonth +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MembershipTier that = (MembershipTier) o;
        return tierId == that.tierId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(tierId);
    }
}
