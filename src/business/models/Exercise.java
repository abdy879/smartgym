package business.models;

/**
 * Represents an exercise in the MuscleForge system.
 * Defines exercise details including muscle groups and equipment requirements.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class Exercise {
    private int exerciseId;
    private String name;
    private String description;
    private String muscleGroup;
    private String equipmentRequired;
    private String difficultyLevel;
    private String instructions;

    /**
     * Default constructor
     */
    public Exercise() {
        this.difficultyLevel = "Beginner";
    }

    /**
     * Constructor with essential fields
     * 
     * @param name the exercise name
     * @param muscleGroup the primary muscle group
     * @param difficultyLevel the difficulty level
     */
    public Exercise(String name, String muscleGroup, String difficultyLevel) {
        this();
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.difficultyLevel = difficultyLevel;
    }

    /**
     * Full constructor
     * 
     * @param exerciseId the exercise ID
     * @param name the exercise name
     * @param description the exercise description
     * @param muscleGroup the primary muscle group
     * @param equipmentRequired the required equipment
     * @param difficultyLevel the difficulty level
     * @param instructions the exercise instructions
     */
    public Exercise(int exerciseId, String name, String description, String muscleGroup, 
                     String equipmentRequired, String difficultyLevel, String instructions) {
        this.exerciseId = exerciseId;
        this.name = name;
        this.description = description;
        this.muscleGroup = muscleGroup;
        this.equipmentRequired = equipmentRequired;
        this.difficultyLevel = difficultyLevel;
        this.instructions = instructions;
    }

    // Getters and Setters
    public int getExerciseId() {
        return exerciseId;
    }

    public void setExerciseId(int exerciseId) {
        this.exerciseId = exerciseId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getMuscleGroup() {
        return muscleGroup;
    }

    public void setMuscleGroup(String muscleGroup) {
        this.muscleGroup = muscleGroup;
    }

    public String getEquipmentRequired() {
        return equipmentRequired;
    }

    public void setEquipmentRequired(String equipmentRequired) {
        this.equipmentRequired = equipmentRequired;
    }

    public String getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(String difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    /**
     * Checks if the exercise requires equipment
     * 
     * @return true if equipment is required, false otherwise
     */
    public boolean requiresEquipment() {
        return equipmentRequired != null && !equipmentRequired.trim().isEmpty() && 
               !"None".equalsIgnoreCase(equipmentRequired) && 
               !"Bodyweight".equalsIgnoreCase(equipmentRequired);
    }

    /**
     * Checks if the exercise is suitable for beginners
     * 
     * @return true if beginner level, false otherwise
     */
    public boolean isBeginnerFriendly() {
        return "Beginner".equals(difficultyLevel);
    }

    /**
     * Checks if the exercise is advanced
     * 
     * @return true if advanced level, false otherwise
     */
    public boolean isAdvanced() {
        return "Advanced".equals(difficultyLevel);
    }

    /**
     * Validates the exercise data
     * 
     * @return true if valid, false otherwise
     */
    public boolean validate() {
        return name != null && !name.trim().isEmpty() &&
               muscleGroup != null && !muscleGroup.trim().isEmpty() &&
               difficultyLevel != null && (
                   difficultyLevel.equals("Beginner") ||
                   difficultyLevel.equals("Intermediate") ||
                   difficultyLevel.equals("Advanced")
               );
    }

    @Override
    public String toString() {
        return "Exercise{" +
                "exerciseId=" + exerciseId +
                ", name='" + name + '\'' +
                ", muscleGroup='" + muscleGroup + '\'' +
                ", difficultyLevel='" + difficultyLevel + '\'' +
                ", equipmentRequired='" + equipmentRequired + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Exercise exercise = (Exercise) o;
        return exerciseId == exercise.exerciseId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(exerciseId);
    }
}
