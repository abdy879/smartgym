package business.models;

import java.time.LocalDate;

/**
 * Represents a member's membership in the MuscleForge system.
 * Links a member to a specific membership tier with time constraints.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class Membership {
    private int membershipId;
    private int memberId;
    private int tierId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private boolean autoRenew;
    private MembershipTier tier; // Associated tier object
    private Member member; // Associated member object

    // Getter and setter for member added here:
    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    /**
     * Default constructor
     */
    public Membership() {
        this.status = "Active";
        this.autoRenew = false;
    }

    /**
     * Constructor with essential fields
     * 
     * @param memberId the member ID
     * @param tierId the tier ID
     * @param startDate the start date
     * @param endDate the end date
     */
    public Membership(int memberId, int tierId, LocalDate startDate, LocalDate endDate) {
        this();
        this.memberId = memberId;
        this.tierId = tierId;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    /**
     * Full constructor
     * 
     * @param membershipId the membership ID
     * @param memberId the member ID
     * @param tierId the tier ID
     * @param startDate the start date
     * @param endDate the end date
     * @param status the membership status
     * @param autoRenew whether auto-renew is enabled
     */
    public Membership(int membershipId, int memberId, int tierId, LocalDate startDate, 
                      LocalDate endDate, String status, boolean autoRenew) {
        this.membershipId = membershipId;
        this.memberId = memberId;
        this.tierId = tierId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.autoRenew = autoRenew;
    }

    // Getters and Setters
    public int getMembershipId() {
        return membershipId;
    }

    public void setMembershipId(int membershipId) {
        this.membershipId = membershipId;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public int getTierId() {
        return tierId;
    }

    public void setTierId(int tierId) {
        this.tierId = tierId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isAutoRenew() {
        return autoRenew;
    }

    public void setAutoRenew(boolean autoRenew) {
        this.autoRenew = autoRenew;
    }

    public MembershipTier getTier() {
        return tier;
    }

    public void setTier(MembershipTier tier) {
        this.tier = tier;
    }

    /**
     * Checks if the membership is currently active
     * 
     * @return true if active, false otherwise
     */
    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return ("Active".equals(status) || "Pending Cancellation".equals(status)) && 
               !today.isBefore(startDate) && 
               !today.isAfter(endDate);
    }

    /**
     * Checks if the membership is expired
     * 
     * @return true if expired, false otherwise
     */
    public boolean isExpired() {
        return LocalDate.now().isAfter(endDate);
    }

    /**
     * Gets the number of days remaining in the membership
     * 
     * @return days remaining, or 0 if expired
     */
    public long getDaysRemaining() {
        if (isExpired()) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), endDate);
    }

    /**
     * Extends the membership by the specified number of months
     * 
     * @param months the number of months to extend
     */
    public void extendMembership(int months) {
        if (endDate != null) {
            endDate = endDate.plusMonths(months);
            if (isExpired()) {
                status = "Active";
            }
        }
    }

    /**
     * Cancels the membership
     */
    public void cancelMembership() {
        this.status = "Pending Cancellation";
        this.autoRenew = false;
    }

    /**
     * Validates the membership data
     * 
     * @return true if valid, false otherwise
     */
    public boolean validate() {
        return memberId > 0 &&
               tierId > 0 &&
               startDate != null &&
               endDate != null &&
               !endDate.isBefore(startDate) &&
               status != null && (
                   status.equals("Active") ||
                   status.equals("Expired") ||
                   status.equals("Cancelled") ||
                   status.equals("Suspended") ||
                   status.equals("Pending Cancellation")
               );
    }

    @Override
    public String toString() {
        return "Membership{" +
                "membershipId=" + membershipId +
                ", memberId=" + memberId +
                ", tierId=" + tierId +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", status='" + status + '\'' +
                ", autoRenew=" + autoRenew +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Membership that = (Membership) o;
        return membershipId == that.membershipId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(membershipId);
    }
}
