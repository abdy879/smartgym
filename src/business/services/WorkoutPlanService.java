package business.services;

import business.models.*;
import data.dao.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Service for handling workout plan operations.
 * Implements UC-03: Generate Workout Plan with trainer creating custom plan with exercises.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class WorkoutPlanService {
    
    private final WorkoutPlanDAO workoutPlanDAO;
    private final ExerciseDAO exerciseDAO;
    private final TrainerDAO trainerDAO;
    private final ExerciseInPlanDAO exerciseInPlanDAO;
    private final NotificationDAO notificationDAO;
    private final MemberDAO memberDAO;
    
    /**
     * Constructor
     */
    public WorkoutPlanService(WorkoutPlanDAO workoutPlanDAO, ExerciseDAO exerciseDAO, 
                              TrainerDAO trainerDAO, ExerciseInPlanDAO exerciseInPlanDAO,
                              NotificationDAO notificationDAO, MemberDAO memberDAO) {
        this.workoutPlanDAO = workoutPlanDAO;
        this.exerciseDAO = exerciseDAO;
        this.trainerDAO = trainerDAO;
        this.exerciseInPlanDAO = exerciseInPlanDAO;
        this.notificationDAO = notificationDAO;
        this.memberDAO = memberDAO;
    }
    
    /**
     * Creates a new workout plan (UC-03) with exercises
     * 
     * @param memberId the member ID
     * @param trainerId the trainer ID
     * @param planName the plan name
     * @param description the plan description
     * @param durationWeeks the duration in weeks
     * @param difficulty the difficulty level
     * @param exercises the list of exercises to add
     * @return the created workout plan, or null if creation fails
     */
    public WorkoutPlan createWorkoutPlan(int memberId, int trainerId, String planName, 
                                        String description, int durationWeeks, String difficulty,
                                        List<ExerciseInPlan> exercises) {
        try {
            // Validate inputs
            if (planName == null || planName.trim().isEmpty() || durationWeeks <= 0) {
                return null;
            }
            
            // Check if trainer exists
            Trainer trainer = trainerDAO.findById(trainerId);
            if (trainer == null) {
                return null;
            }
            
            // Create workout plan
            WorkoutPlan workoutPlan = new WorkoutPlan(memberId, trainerId, planName);
            workoutPlan.setDescription(description);
            workoutPlan.setDurationWeeks(durationWeeks);
            workoutPlan.setDifficulty(difficulty);
            
            workoutPlan = workoutPlanDAO.create(workoutPlan);
            if (workoutPlan != null) {
                workoutPlan.setTrainer(trainer);
                
                // Add exercises
                if (exercises != null && !exercises.isEmpty()) {
                    for (ExerciseInPlan eip : exercises) {
                        eip.setPlanId(workoutPlan.getPlanId());
                        exerciseInPlanDAO.create(eip);
                    }
                }
                
                // Notify member
                Member member = memberDAO.findById(memberId);
                if (member != null) {
                    Notification notification = new Notification(
                        member.getUserId(),
                        "New workout plan '" + planName + "' has been created for you by trainer " + trainer.getFullName() + "."
                    );
                    notificationDAO.create(notification);
                }
            }
            
            return workoutPlan;
        } catch (Exception e) {
            System.err.println("Workout plan creation error: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Gets workout plans for a member
     * 
     * @param memberId the member ID
     * @return list of workout plans
     */
    public List<WorkoutPlan> getWorkoutPlansForMember(int memberId) {
        try {
            List<WorkoutPlan> plans = workoutPlanDAO.findByMemberId(memberId);
            for (WorkoutPlan plan : plans) {
                loadPlanDetails(plan);
            }
            return plans;
        } catch (Exception e) {
            System.err.println("Error getting workout plans: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Gets active workout plans for a member
     * 
     * @param memberId the member ID
     * @return list of active workout plans
     */
    public List<WorkoutPlan> getActiveWorkoutPlansForMember(int memberId) {
        try {
            List<WorkoutPlan> plans = workoutPlanDAO.findActivePlansForMember(memberId);
            for (WorkoutPlan plan : plans) {
                loadPlanDetails(plan);
            }
            return plans;
        } catch (Exception e) {
            System.err.println("Error getting active workout plans: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Loads exercises and trainer for a workout plan
     * 
     * @param plan the workout plan
     */
    private void loadPlanDetails(WorkoutPlan plan) throws java.sql.SQLException {
        if (plan == null) return;
        
        // Load trainer
        if (plan.getTrainerId() > 0) {
            plan.setTrainer(trainerDAO.findById(plan.getTrainerId()));
        }
        
        // Load exercises
        List<ExerciseInPlan> exercises = exerciseInPlanDAO.findByPlanId(plan.getPlanId());
        for (ExerciseInPlan eip : exercises) {
            eip.setExercise(exerciseDAO.findById(eip.getExerciseId()));
        }
        plan.setExercises(exercises);
    }
}
