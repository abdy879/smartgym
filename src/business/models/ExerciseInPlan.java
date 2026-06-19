package business.models;

import java.math.BigDecimal;

/**
 * Represents an exercise within a workout plan in the MuscleForge system.
 * Junction table that links exercises to workout plans with specific parameters.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class ExerciseInPlan {
    private int planExerciseId;
    private int planId;
    private int exerciseId;
    private int sets;
    private int reps;
    private BigDecimal weight;
    private int restTimeSeconds;
    private String dayOfWeek;
    private int orderIndex;
    
    // Associated objects
    private Exercise exercise;

    /**
     * Default constructor
     */
    public ExerciseInPlan() {
        this.restTimeSeconds = 60;
        this.orderIndex = 1;
    }

    /**
     * Constructor with essential fields
     * 
     * @param planId the plan ID
     * @param exerciseId the exercise ID
     * @param sets the number of sets
     * @param reps the number of repetitions
     */
    public ExerciseInPlan(int planId, int exerciseId, int sets, int reps) {
        this();
        this.planId = planId;
        this.exerciseId = exerciseId;
        this.sets = sets;
        this.reps = reps;
    }

    /**
     * Full constructor
     * 
     * @param planExerciseId the plan exercise ID
     * @param planId the plan ID
     * @param exerciseId the exercise ID
     * @param sets the number of sets
     * @param reps the number of repetitions
     * @param weight the weight to use
     * @param restTimeSeconds the rest time between sets
     * @param dayOfWeek the day of week for this exercise
     * @param orderIndex the order in the workout
     */
    public ExerciseInPlan(int planExerciseId, int planId, int exerciseId, int sets, int reps, 
                           BigDecimal weight, int restTimeSeconds, String dayOfWeek, int orderIndex) {
        this.planExerciseId = planExerciseId;
        this.planId = planId;
        this.exerciseId = exerciseId;
        this.sets = sets;
        this.reps = reps;
        this.weight = weight;
        this.restTimeSeconds = restTimeSeconds;
        this.dayOfWeek = dayOfWeek;
        this.orderIndex = orderIndex;
    }

    // Getters and Setters
    public int getPlanExerciseId() {
        return planExerciseId;
    }

    public void setPlanExerciseId(int planExerciseId) {
        this.planExerciseId = planExerciseId;
    }

    public int getPlanId() {
        return planId;
    }

    public void setPlanId(int planId) {
        this.planId = planId;
    }

    public int getExerciseId() {
        return exerciseId;
    }

    public void setExerciseId(int exerciseId) {
        this.exerciseId = exerciseId;
    }

    public int getSets() {
        return sets;
    }

    public void setSets(int sets) {
        this.sets = sets;
    }

    public int getReps() {
        return reps;
    }

    public void setReps(int reps) {
        this.reps = reps;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public int getRestTimeSeconds() {
        return restTimeSeconds;
    }

    public void setRestTimeSeconds(int restTimeSeconds) {
        this.restTimeSeconds = restTimeSeconds;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public int getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }

    public Exercise getExercise() {
        return exercise;
    }

    public void setExercise(Exercise exercise) {
        this.exercise = exercise;
    }

    /**
     * Gets the rest time in minutes
     * 
     * @return rest time in minutes
     */
    public double getRestTimeMinutes() {
        return restTimeSeconds / 60.0;
    }

    /**
     * Gets the total volume (sets × reps × weight)
     * 
     * @return total volume, or 0 if weight is null
     */
    public BigDecimal getTotalVolume() {
        if (weight == null) return BigDecimal.ZERO;
        return weight.multiply(new BigDecimal(sets * reps));
    }

    /**
     * Gets the total number of repetitions
     * 
     * @return total repetitions
     */
    public int getTotalReps() {
        return sets * reps;
    }

    /**
     * Checks if this is a cardio exercise (no weight)
     * 
     * @return true if cardio, false otherwise
     */
    public boolean isCardio() {
        return weight == null || weight.compareTo(BigDecimal.ZERO) == 0;
    }

    /**
     * Gets a formatted description of the exercise parameters
     * 
     * @return formatted description
     */
    public String getFormattedDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append(sets).append(" sets × ").append(reps).append(" reps");
        
        if (weight != null && weight.compareTo(BigDecimal.ZERO) > 0) {
            sb.append(" @ ").append(weight).append(" lbs");
        }
        
        if (restTimeSeconds > 0) {
            sb.append(" (").append(restTimeSeconds).append("s rest)");
        }
        
        return sb.toString();
    }

    /**
     * Validates the exercise in plan data
     * 
     * @return true if valid, false otherwise
     */
    public boolean validate() {
        return planId > 0 &&
               exerciseId > 0 &&
               sets > 0 &&
               reps > 0 &&
               (weight == null || weight.compareTo(BigDecimal.ZERO) >= 0) &&
               restTimeSeconds >= 0 &&
               orderIndex > 0;
    }

    @Override
    public String toString() {
        return "ExerciseInPlan{" +
                "planExerciseId=" + planExerciseId +
                ", planId=" + planId +
                ", exerciseId=" + exerciseId +
                ", sets=" + sets +
                ", reps=" + reps +
                ", weight=" + weight +
                ", dayOfWeek='" + dayOfWeek + '\'' +
                ", orderIndex=" + orderIndex +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ExerciseInPlan that = (ExerciseInPlan) o;
        return planExerciseId == that.planExerciseId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(planExerciseId);
    }
}
