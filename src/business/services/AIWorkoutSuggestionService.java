package business.services;

import business.models.Exercise;
import business.models.Member;
import business.models.WorkoutPlan;
import data.dao.ExerciseDAO;
import data.dao.WorkoutPlanDAO;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * UC-11: Generate AI workout suggestions.
 * Uses simple heuristics to rank 3 plan variants.
 */
public class AIWorkoutSuggestionService {
    private final ExerciseDAO exerciseDAO;
    private final WorkoutPlanDAO workoutPlanDAO;

    public AIWorkoutSuggestionService(ExerciseDAO exerciseDAO, WorkoutPlanDAO workoutPlanDAO) {
        this.exerciseDAO = exerciseDAO;
        this.workoutPlanDAO = workoutPlanDAO;
    }

    public List<PlanVariant> generateRankedSuggestions(Member member, String goal) {
        try {
            List<Exercise> pool = exerciseDAO.findAll();
            if (pool.isEmpty()) {
                return List.of();
            }

            String normalizedGoal = goal == null ? "general fitness" : goal.toLowerCase();
            int historicalPlanCount = workoutPlanDAO.findByMemberId(member.getMemberId()).size();

            List<PlanVariant> variants = new ArrayList<>();
            variants.add(buildVariant("Balanced Foundation", "Beginner", normalizedGoal, pool, historicalPlanCount, 1));
            variants.add(buildVariant("Performance Builder", "Intermediate", normalizedGoal, pool, historicalPlanCount, 2));
            variants.add(buildVariant("Athlete Intensity", "Advanced", normalizedGoal, pool, historicalPlanCount, 3));

            variants.sort(Comparator.comparingDouble(PlanVariant::score).reversed());
            return variants;
        } catch (Exception e) {
            System.err.println("AI suggestion generation error: " + e.getMessage());
            return List.of();
        }
    }

    private PlanVariant buildVariant(String name, String difficulty, String goal, List<Exercise> pool, int planHistory, int rankSeed) {
        long matchedDifficulty = pool.stream().filter(e -> difficulty.equals(e.getDifficultyLevel())).count();
        long goalMatch = pool.stream().filter(e -> {
            String mg = e.getMuscleGroup() == null ? "" : e.getMuscleGroup().toLowerCase();
            return goal.contains("strength") ? mg.contains("chest") || mg.contains("legs")
                : goal.contains("fat") || goal.contains("cardio") ? mg.contains("cardio")
                : true;
        }).count();

        double noveltyBonus = Math.max(0.0, 4.0 - Math.min(4.0, planHistory));
        double score = (matchedDifficulty * 0.2) + (goalMatch * 0.4) + noveltyBonus + (4 - rankSeed);
        String rationale = "Goal alignment: " + goal + ", difficulty fit: " + difficulty + ", history-aware novelty bonus applied.";
        return new PlanVariant(name, difficulty, Math.round(score * 100.0) / 100.0, rationale);
    }

    public record PlanVariant(String planName, String difficulty, double score, String rationale) {}
}
