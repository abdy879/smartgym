package data.dao;

import business.models.ExerciseInPlan;
import java.sql.SQLException;
import java.util.List;

public interface ExerciseInPlanDAO extends BaseDAO<ExerciseInPlan, Integer> {
    List<ExerciseInPlan> findByPlanId(int planId) throws SQLException;
    void deleteByPlanId(int planId) throws SQLException;
}
