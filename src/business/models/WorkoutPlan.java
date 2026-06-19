package business.models;

import java.time.LocalDate;
import java.util.List;

/**
 * Represents a workout plan in the MuscleForge system.
 * Links a member with a trainer for a structured workout program.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class WorkoutPlan {
    private int planId;
    private int memberId;
    private int trainerId;
    private String planName;
    private String description;
    private LocalDate createdDate;
    private int durationWeeks;
    private String difficulty;
    
    // Associated objects
    private Member member;
    private Trainer trainer;
    private List<ExerciseInPlan> exercises;

    /**
     * Default constructor
     */
    public WorkoutPlan() {
        this.createdDate = LocalDate.now();
        this.durationWeeks = 8;
        this.difficulty = "Beginner";
    }

    /**
     * Constructor with essential fields
     * 
     * @param memberId the member ID
     * @param trainerId the trainer ID
     * @param planName the plan name
     */
    public WorkoutPlan(int memberId, int trainerId, String planName) {
        this();
        this.memberId = memberId;
        this.trainerId = trainerId;
        this.planName = planName;
    }

    /**
     * Full constructor
     * 
     * @param planId the plan ID
     * @param memberId the member ID
     * @param trainerId the trainer ID
     * @param planName the plan name
     * @param description the plan description
     * @param createdDate the creation date
     * @param durationWeeks the duration in weeks
     * @param difficulty the difficulty level
     */
    public WorkoutPlan(int planId, int memberId, int trainerId, String planName, 
                       String description, LocalDate createdDate, int durationWeeks, String difficulty) {
        this.planId = planId;
        this.memberId = memberId;
        this.trainerId = trainerId;
        this.planName = planName;
        this.description = description;
        this.createdDate = createdDate;
        this.durationWeeks = durationWeeks;
        this.difficulty = difficulty;
    }

    // Getters and Setters
    public int getPlanId() {
        return planId;
    }

    public void setPlanId(int planId) {
        this.planId = planId;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public int getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(int trainerId) {
        this.trainerId = trainerId;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    public int getDurationWeeks() {
        return durationWeeks;
    }

    public void setDurationWeeks(int durationWeeks) {
        this.durationWeeks = durationWeeks;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public Trainer getTrainer() {
        return trainer;
    }

    public void setTrainer(Trainer trainer) {
        this.trainer = trainer;
    }

    public List<ExerciseInPlan> getExercises() {
        return exercises;
    }

    public void setExercises(List<ExerciseInPlan> exercises) {
        this.exercises = exercises;
    }

    /**
     * Gets the end date of the workout plan
     * 
     * @return the end date
     */
    public LocalDate getEndDate() {
        return createdDate.plusWeeks(durationWeeks);
    }

    /**
     * Checks if the workout plan is currently active
     * 
     * @return true if active, false otherwise
     */
    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return !today.isBefore(createdDate) && !today.isAfter(getEndDate());
    }

    /**
     * Gets the number of weeks remaining in the plan
     * 
     * @return weeks remaining, or 0 if completed
     */
    public long getWeeksRemaining() {
        if (!isActive()) return 0;
        return java.time.temporal.ChronoUnit.WEEKS.between(LocalDate.now(), getEndDate());
    }

    /**
     * Gets the total number of exercises in the plan
     * 
     * @return the number of exercises
     */
    public int getExerciseCount() {
        return exercises != null ? exercises.size() : 0;
    }

    /**
     * Checks if the plan is suitable for beginners
     * 
     * @return true if beginner level, false otherwise
     */
    public boolean isBeginnerPlan() {
        return "Beginner".equals(difficulty);
    }

    /**
     * Checks if the plan is advanced
     * 
     * @return true if advanced level, false otherwise
     */
    public boolean isAdvancedPlan() {
        return "Advanced".equals(difficulty);
    }

    /**
     * Validates the workout plan data
     * 
     * @return true if valid, false otherwise
     */
    public boolean validate() {
        return memberId > 0 &&
               trainerId > 0 &&
               planName != null && !planName.trim().isEmpty() &&
               createdDate != null &&
               durationWeeks > 0 &&
               difficulty != null && (
                   difficulty.equals("Beginner") ||
                   difficulty.equals("Intermediate") ||
                   difficulty.equals("Advanced")
               );
    }

    @Override
    public String toString() {
        return "WorkoutPlan{" +
                "planId=" + planId +
                ", planName='" + planName + '\'' +
                ", memberId=" + memberId +
                ", trainerId=" + trainerId +
                ", durationWeeks=" + durationWeeks +
                ", difficulty='" + difficulty + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkoutPlan that = (WorkoutPlan) o;
        return planId == that.planId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(planId);
    }
}
