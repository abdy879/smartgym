package data.mssql;

import business.models.Exercise;
import data.dao.ExerciseDAO;
import data.db.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExerciseDAOImpl implements ExerciseDAO {
    private final DatabaseConnection dbConnection;

    public ExerciseDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    @Override
    public Exercise create(Exercise exercise) throws SQLException {
        String sql = "INSERT INTO Exercise (Name, Description, MuscleGroup, EquipmentRequired, DifficultyLevel, Instructions) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, exercise.getName());
            pstmt.setString(2, exercise.getDescription());
            pstmt.setString(3, exercise.getMuscleGroup());
            pstmt.setString(4, exercise.getEquipmentRequired());
            pstmt.setString(5, exercise.getDifficultyLevel());
            pstmt.setString(6, exercise.getInstructions());
            pstmt.executeUpdate();
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    exercise.setExerciseId(generatedKeys.getInt(1));
                }
            }
            return exercise;
        }
    }

    @Override
    public Exercise findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM Exercise WHERE ExerciseID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapResultSet(rs) : null;
            }
        }
    }

    @Override
    public List<Exercise> findAll() throws SQLException {
        return findBySql("SELECT * FROM Exercise ORDER BY Name");
    }

    @Override
    public Exercise update(Exercise exercise) throws SQLException {
        String sql = "UPDATE Exercise SET Name=?, Description=?, MuscleGroup=?, EquipmentRequired=?, DifficultyLevel=?, Instructions=? WHERE ExerciseID=?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, exercise.getName());
            pstmt.setString(2, exercise.getDescription());
            pstmt.setString(3, exercise.getMuscleGroup());
            pstmt.setString(4, exercise.getEquipmentRequired());
            pstmt.setString(5, exercise.getDifficultyLevel());
            pstmt.setString(6, exercise.getInstructions());
            pstmt.setInt(7, exercise.getExerciseId());
            pstmt.executeUpdate();
            return exercise;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM Exercise WHERE ExerciseID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean exists(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Exercise WHERE ExerciseID = ?";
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
        String sql = "SELECT COUNT(*) FROM Exercise";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    @Override
    public List<Exercise> findByName(String name) throws SQLException {
        return findByLike("SELECT * FROM Exercise WHERE Name LIKE ? ORDER BY Name", name);
    }

    @Override
    public List<Exercise> findByMuscleGroup(String muscleGroup) throws SQLException {
        return findByLike("SELECT * FROM Exercise WHERE MuscleGroup LIKE ? ORDER BY Name", muscleGroup);
    }

    @Override
    public List<Exercise> findByDifficulty(String difficulty) throws SQLException {
        String sql = "SELECT * FROM Exercise WHERE DifficultyLevel = ? ORDER BY Name";
        List<Exercise> exercises = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, difficulty);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    exercises.add(mapResultSet(rs));
                }
            }
        }
        return exercises;
    }

    @Override
    public List<Exercise> findBodyweightExercises() throws SQLException {
        return findBySql("SELECT * FROM Exercise WHERE EquipmentRequired IS NULL OR EquipmentRequired IN ('', 'None', 'Bodyweight') ORDER BY Name");
    }

    @Override
    public List<String> getAllMuscleGroups() throws SQLException {
        String sql = "SELECT DISTINCT MuscleGroup FROM Exercise WHERE MuscleGroup IS NOT NULL ORDER BY MuscleGroup";
        List<String> groups = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                groups.add(rs.getString(1));
            }
        }
        return groups;
    }

    @Override
    public int getExerciseCountByMuscleGroup(String muscleGroup) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Exercise WHERE MuscleGroup = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, muscleGroup);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private List<Exercise> findBySql(String sql) throws SQLException {
        List<Exercise> exercises = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                exercises.add(mapResultSet(rs));
            }
        }
        return exercises;
    }

    private List<Exercise> findByLike(String sql, String term) throws SQLException {
        List<Exercise> exercises = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + term + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    exercises.add(mapResultSet(rs));
                }
            }
        }
        return exercises;
    }

    private Exercise mapResultSet(ResultSet rs) throws SQLException {
        return new Exercise(
            rs.getInt("ExerciseID"),
            rs.getString("Name"),
            rs.getString("Description"),
            rs.getString("MuscleGroup"),
            rs.getString("EquipmentRequired"),
            rs.getString("DifficultyLevel"),
            rs.getString("Instructions")
        );
    }
}
