package data.mssql;

import business.models.ExerciseInPlan;
import data.dao.ExerciseInPlanDAO;
import data.db.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExerciseInPlanDAOImpl implements ExerciseInPlanDAO {
    private final DatabaseConnection dbConnection;

    public ExerciseInPlanDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    @Override
    public ExerciseInPlan create(ExerciseInPlan exerciseInPlan) throws SQLException {
        String sql = "INSERT INTO ExerciseInPlan (PlanID, ExerciseID, Sets, Reps, Weight, RestTimeSeconds, DayOfWeek, OrderIndex) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, exerciseInPlan.getPlanId());
            pstmt.setInt(2, exerciseInPlan.getExerciseId());
            pstmt.setInt(3, exerciseInPlan.getSets());
            pstmt.setInt(4, exerciseInPlan.getReps());
            pstmt.setBigDecimal(5, exerciseInPlan.getWeight());
            pstmt.setInt(6, exerciseInPlan.getRestTimeSeconds());
            pstmt.setString(7, exerciseInPlan.getDayOfWeek());
            pstmt.setInt(8, exerciseInPlan.getOrderIndex());
            pstmt.executeUpdate();
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    exerciseInPlan.setPlanExerciseId(generatedKeys.getInt(1));
                }
            }
            return exerciseInPlan;
        }
    }

    @Override
    public ExerciseInPlan findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM ExerciseInPlan WHERE PlanExerciseID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapResultSet(rs) : null;
            }
        }
    }

    @Override
    public List<ExerciseInPlan> findAll() throws SQLException {
        String sql = "SELECT * FROM ExerciseInPlan ORDER BY OrderIndex";
        List<ExerciseInPlan> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    @Override
    public ExerciseInPlan update(ExerciseInPlan exerciseInPlan) throws SQLException {
        String sql = "UPDATE ExerciseInPlan SET PlanID=?, ExerciseID=?, Sets=?, Reps=?, Weight=?, RestTimeSeconds=?, DayOfWeek=?, OrderIndex=? " +
                     "WHERE PlanExerciseID=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, exerciseInPlan.getPlanId());
            pstmt.setInt(2, exerciseInPlan.getExerciseId());
            pstmt.setInt(3, exerciseInPlan.getSets());
            pstmt.setInt(4, exerciseInPlan.getReps());
            pstmt.setBigDecimal(5, exerciseInPlan.getWeight());
            pstmt.setInt(6, exerciseInPlan.getRestTimeSeconds());
            pstmt.setString(7, exerciseInPlan.getDayOfWeek());
            pstmt.setInt(8, exerciseInPlan.getOrderIndex());
            pstmt.setInt(9, exerciseInPlan.getPlanExerciseId());
            pstmt.executeUpdate();
            return exerciseInPlan;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM ExerciseInPlan WHERE PlanExerciseID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean exists(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ExerciseInPlan WHERE PlanExerciseID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM ExerciseInPlan";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    @Override
    public List<ExerciseInPlan> findByPlanId(int planId) throws SQLException {
        String sql = "SELECT * FROM ExerciseInPlan WHERE PlanID = ? ORDER BY OrderIndex";
        List<ExerciseInPlan> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, planId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        }
        return list;
    }

    @Override
    public void deleteByPlanId(int planId) throws SQLException {
        String sql = "DELETE FROM ExerciseInPlan WHERE PlanID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, planId);
            pstmt.executeUpdate();
        }
    }

    private ExerciseInPlan mapResultSet(ResultSet rs) throws SQLException {
        ExerciseInPlan e = new ExerciseInPlan();
        e.setPlanExerciseId(rs.getInt("PlanExerciseID"));
        e.setPlanId(rs.getInt("PlanID"));
        e.setExerciseId(rs.getInt("ExerciseID"));
        e.setSets(rs.getInt("Sets"));
        e.setReps(rs.getInt("Reps"));
        e.setWeight(rs.getBigDecimal("Weight"));
        e.setRestTimeSeconds(rs.getInt("RestTimeSeconds"));
        e.setDayOfWeek(rs.getString("DayOfWeek"));
        e.setOrderIndex(rs.getInt("OrderIndex"));
        return e;
    }
}
