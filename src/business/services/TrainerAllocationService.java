package business.services;

import business.models.Booking;
import business.models.Trainer;
import data.dao.BookingDAO;
import data.dao.TrainerDAO;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * UC-13: Dynamic trainer allocation and reassignment.
 */
public class TrainerAllocationService {
    private final TrainerDAO trainerDAO;
    private final BookingDAO bookingDAO;

    public TrainerAllocationService(TrainerDAO trainerDAO, BookingDAO bookingDAO) {
        this.trainerDAO = trainerDAO;
        this.bookingDAO = bookingDAO;
    }

    public AllocationResult allocateSubstitute(int originalTrainerId, String specialization, LocalDateTime start, LocalDateTime end) {
        try {
            List<Trainer> candidates = trainerDAO.findBySpecialization(specialization);
            candidates = candidates.stream()
                .filter(t -> t.getTrainerId() != originalTrainerId)
                .filter(Trainer::isActive)
                .filter(t -> isAvailable(t.getTrainerId(), start, end))
                .sorted(Comparator
                    .comparingInt((Trainer t) -> Math.abs(getCurrentLoad(t.getTrainerId())))
                    .thenComparing(Trainer::getHourlyRate))
                .toList();

            if (candidates.isEmpty()) {
                return AllocationResult.failed("No available substitute trainer found.");
            }
            return AllocationResult.success(candidates.get(0), "Substitute ranked and selected.");
        } catch (Exception e) {
            return AllocationResult.failed("Allocation error: " + e.getMessage());
        }
    }

    public boolean reassignSession(int bookingId, int substituteTrainerId) {
        try {
            Booking booking = bookingDAO.findById(bookingId);
            if (booking == null) return false;
            booking.setTrainerId(substituteTrainerId);
            bookingDAO.update(booking);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isAvailable(int trainerId, LocalDateTime start, LocalDateTime end) {
        try {
            return !bookingDAO.hasBookingConflict(trainerId, null, start, end);
        } catch (Exception e) {
            return false;
        }
    }

    private int getCurrentLoad(int trainerId) {
        try {
            return bookingDAO.findByTrainerId(trainerId).size();
        } catch (Exception e) {
            return Integer.MAX_VALUE;
        }
    }

    public record AllocationResult(boolean ok, Trainer substitute, String message) {
        public static AllocationResult failed(String message) {
            return new AllocationResult(false, null, message);
        }

        public static AllocationResult success(Trainer substitute, String message) {
            return new AllocationResult(true, substitute, message);
        }
    }
}
