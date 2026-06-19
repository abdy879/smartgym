package business.services;

import business.models.*;
import data.dao.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Service for handling analytics operations.
 * Implements UC-14: Access Membership Analytics with reports and charts.
 */
public class AnalyticsService {
    
    private final MemberDAO memberDAO;
    private final MembershipDAO membershipDAO;
    private final MembershipTierDAO membershipTierDAO;
    private final PaymentDAO paymentDAO;
    private final BookingDAO bookingDAO;
    
    public AnalyticsService(MemberDAO memberDAO, MembershipDAO membershipDAO, 
                          MembershipTierDAO membershipTierDAO,
                          PaymentDAO paymentDAO, BookingDAO bookingDAO) {
        this.memberDAO = memberDAO;
        this.membershipDAO = membershipDAO;
        this.membershipTierDAO = membershipTierDAO;
        this.paymentDAO = paymentDAO;
        this.bookingDAO = bookingDAO;
    }
    
    public Map<String, Object> getFilteredAnalytics(LocalDate startDate, LocalDate endDate, String tier, String dataType) {
        try {
            Map<String, Object> analytics = new HashMap<>();
            if (startDate == null) startDate = LocalDate.now().minusMonths(6);
            if (endDate == null) endDate = LocalDate.now();

            List<Member> members = memberDAO.findAll();
            if (!"All".equalsIgnoreCase(tier)) {
                String finalTier = tier;
                members = members.stream()
                    .filter(m -> {
                        try {
                            List<Membership> ms = membershipDAO.findByMemberId(m.getMemberId());
                            return ms.stream().anyMatch(membership -> {
                                try {
                                    MembershipTier t = membershipTierDAO.findById(membership.getTierId());
                                    return t != null && finalTier.equalsIgnoreCase(t.getTierName());
                                } catch (Exception e) { return false; }
                            });
                        } catch (Exception e) { return false; }
                    })
                    .collect(java.util.stream.Collectors.toList());
            }
            
            analytics.put("totalMembers", members.size());
            analytics.put("activeMembers", (int) members.stream().filter(Member::isActive).count());
            analytics.put("tierDistribution", getMembershipTierDistribution());
            analytics.put("revenueAnalytics", getFilteredRevenueAnalytics(startDate, endDate));
            analytics.put("bookingAnalytics", getFilteredBookingAnalytics(startDate, endDate));
            analytics.put("revenueTrend", getRevenueTrendData(6, endDate));
            analytics.put("memberGrowth", getMemberGrowthTrendData(6, endDate));
            analytics.put("periodStart", startDate.toString());
            analytics.put("periodEnd", endDate.toString());
            
            final LocalDate filterStart = startDate;
            final LocalDate filterEnd = endDate;
            analytics.put("newMembers", (int) members.stream()
                .filter(m -> m.getJoinDate() != null && !m.getJoinDate().isBefore(filterStart) && !m.getJoinDate().isAfter(filterEnd))
                .count());

            return analytics;
        } catch (Exception e) {
            System.err.println("Error getting filtered analytics: " + e.getMessage());
            return createEmptyAnalyticsMap();
        }
    }

    private Map<String, Object> createEmptyAnalyticsMap() {
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("totalMembers", 0);
        analytics.put("activeMembers", 0);
        analytics.put("newMembers", 0);
        analytics.put("tierDistribution", new HashMap<String, Integer>());
        analytics.put("revenueAnalytics", createEmptyRevenueMap());
        analytics.put("bookingAnalytics", createEmptyBookingMap());
        analytics.put("revenueTrend", new HashMap<String, Double>());
        analytics.put("memberGrowth", new HashMap<String, Integer>());
        analytics.put("periodStart", LocalDate.now().toString());
        analytics.put("periodEnd", LocalDate.now().toString());
        return analytics;
    }

    private Map<String, Object> createEmptyRevenueMap() {
        Map<String, Object> revenue = new HashMap<>();
        revenue.put("monthlyRevenue", BigDecimal.ZERO);
        revenue.put("totalRevenue", BigDecimal.ZERO);
        revenue.put("membershipRevenue", BigDecimal.ZERO);
        revenue.put("trainingRevenue", BigDecimal.ZERO);
        revenue.put("equipmentRevenue", BigDecimal.ZERO);
        return revenue;
    }

    private Map<String, Object> createEmptyBookingMap() {
        Map<String, Object> bookings = new HashMap<>();
        bookings.put("totalBookings", 0);
        bookings.put("trainingSessions", 0);
        bookings.put("equipmentReservations", 0);
        Map<String, Integer> typeDistribution = new HashMap<>();
        typeDistribution.put("Training", 0);
        typeDistribution.put("Equipment", 0);
        bookings.put("typeDistribution", typeDistribution);
        return bookings;
    }

    private Map<String, Object> getFilteredRevenueAnalytics(LocalDate start, LocalDate end) {
        try {
            BigDecimal total = paymentDAO.getTotalPaymentsInDateRange(start.atStartOfDay(), end.atTime(23, 59, 59));
            if (total == null) total = BigDecimal.ZERO;
            
            Map<String, Object> revenue = new HashMap<>();
            revenue.put("monthlyRevenue", total);
            revenue.put("totalRevenue", paymentDAO.getTotalPaymentsByStatus("Completed"));
            revenue.put("membershipRevenue", total.multiply(new BigDecimal("0.7"))); 
            revenue.put("trainingRevenue", total.multiply(new BigDecimal("0.2")));
            revenue.put("equipmentRevenue", total.multiply(new BigDecimal("0.1")));
            return revenue;
        } catch (Exception e) {
            return createEmptyRevenueMap();
        }
    }

    private Map<String, Object> getFilteredBookingAnalytics(LocalDate start, LocalDate end) {
        try {
            int total = bookingDAO.count(); 
            int training = bookingDAO.getBookingCountByType("TrainingSession");
            int equipment = bookingDAO.getBookingCountByType("EquipmentReservation");
            
            Map<String, Object> bookings = new HashMap<>();
            bookings.put("totalBookings", total);
            bookings.put("trainingSessions", training);
            bookings.put("equipmentReservations", equipment);
            
            Map<String, Integer> typeDistribution = new HashMap<>();
            typeDistribution.put("Training", training);
            typeDistribution.put("Equipment", equipment);
            bookings.put("typeDistribution", typeDistribution);
            return bookings;
        } catch (Exception e) {
            return createEmptyBookingMap();
        }
    }

    public Map<String, Double> getRevenueTrendData(int months, LocalDate relativeTo) {
        Map<String, Double> trend = new LinkedHashMap<>();
        try {
            for (int i = months - 1; i >= 0; i--) {
                LocalDate start = relativeTo.minusMonths(i).withDayOfMonth(1);
                LocalDate end = start.plusMonths(1).minusDays(1);
                BigDecimal monthlyTotal = paymentDAO.getTotalPaymentsInDateRange(start.atStartOfDay(), end.atTime(23, 59, 59));
                String label = start.getMonth().toString().substring(0, 3) + " " + start.getYear();
                trend.put(label, monthlyTotal.doubleValue());
            }
        } catch (Exception e) { }
        return trend;
    }

    public Map<String, Integer> getMemberGrowthTrendData(int months, LocalDate relativeTo) {
        Map<String, Integer> trend = new LinkedHashMap<>();
        try {
            for (int i = months - 1; i >= 0; i--) {
                LocalDate start = relativeTo.minusMonths(i).withDayOfMonth(1);
                LocalDate end = start.plusMonths(1).minusDays(1);
                int count = memberDAO.findByJoinDateRange(start, end).size();
                String label = start.getMonth().toString().substring(0, 3) + " " + start.getYear();
                trend.put(label, count);
            }
        } catch (Exception e) { }
        return trend;
    }

    public Map<String, Object> getMembershipAnalytics() {
        return getFilteredAnalytics(null, null, "All", "All");
    }

    private Map<String, Integer> getMembershipTierDistribution() {
        Map<String, Integer> distribution = new HashMap<>();
        try {
            List<MembershipTier> tiers = membershipTierDAO.findAll();
            for (MembershipTier tier : tiers) {
                int count = membershipDAO.findByTierId(tier.getTierId()).size();
                distribution.put(tier.getTierName(), count);
            }
        } catch (Exception e) { }
        return distribution;
    }
}
