package data.dao;

import data.mssql.*;

/**
 * Factory class for creating DAO instances.
 * Implements Factory pattern for DAO creation.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class DAOFactory {
    
    /**
     * Creates a new UserDAO instance
     * 
     * @return UserDAO instance
     */
    public static UserDAO createUserDAO() {
        return new UserDAOImpl();
    }
    
    /**
     * Creates a new MemberDAO instance
     * 
     * @return MemberDAO instance
     */
    public static MemberDAO createMemberDAO() {
        return new MemberDAOImpl();
    }
    
    /**
     * Creates a new TrainerDAO instance
     * 
     * @return TrainerDAO instance
     */
    public static TrainerDAO createTrainerDAO() {
        return new TrainerDAOImpl();
    }
    
    /**
     * Creates a new EquipmentDAO instance
     * 
     * @return EquipmentDAO instance
     */
    public static EquipmentDAO createEquipmentDAO() {
        return new EquipmentDAOImpl();
    }
    
    /**
     * Creates a new BookingDAO instance
     * 
     * @return BookingDAO instance
     */
    public static BookingDAO createBookingDAO() {
        return new BookingDAOImpl();
    }
    
    /**
     * Creates a new PaymentDAO instance
     * 
     * @return PaymentDAO instance
     */
    public static PaymentDAO createPaymentDAO() {
        return new PaymentDAOImpl();
    }
    
    /**
     * Creates a new WorkoutPlanDAO instance
     * 
     * @return WorkoutPlanDAO instance
     */
    public static WorkoutPlanDAO createWorkoutPlanDAO() {
        return new WorkoutPlanDAOImpl();
    }

    public static MembershipDAO createMembershipDAO() {
        return new MembershipDAOImpl();
    }

    public static ProgressRecordDAO createProgressRecordDAO() {
        return new ProgressRecordDAOImpl();
    }

    public static InvoiceDAO createInvoiceDAO() {
        return new InvoiceDAOImpl();
    }

    public static MembershipTierDAO createMembershipTierDAO() {
        return new MembershipTierDAOImpl();
    }

    public static ExerciseDAO createExerciseDAO() {
        return new ExerciseDAOImpl();
    }

    public static MaintenanceAlertDAO createMaintenanceAlertDAO() {
        return new MaintenanceAlertDAOImpl();
    }

    public static ExerciseInPlanDAO createExerciseInPlanDAO() {
        return new ExerciseInPlanDAOImpl();
    }

    public static NotificationDAO createNotificationDAO() {
        return new NotificationDAOImpl();
    }
}
