package data.mssql;

import business.models.WorkoutPlan;
import data.dao.WorkoutPlanDAO;
import data.db.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Microsoft SQL Server implementation of WorkoutPlanDAO.
 * Handles database operations for workout plan entities.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class WorkoutPlanDAOImpl implements WorkoutPlanDAO {
    
    private final DatabaseConnection dbConnection;
    
    /**
     * Constructor
     */
    public WorkoutPlanDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public WorkoutPlan create(WorkoutPlan workoutPlan) throws SQLException {
        String sql = "INSERT INTO WorkoutPlan (MemberID, TrainerID, PlanName, Description, " +
                     "CreatedDate, DurationWeeks, Difficulty) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, workoutPlan.getMemberId());
            pstmt.setInt(2, workoutPlan.getTrainerId());
            pstmt.setString(3, workoutPlan.getPlanName());
            pstmt.setString(4, workoutPlan.getDescription());
            pstmt.setDate(5, Date.valueOf(workoutPlan.getCreatedDate()));
            pstmt.setInt(6, workoutPlan.getDurationWeeks());
            pstmt.setString(7, workoutPlan.getDifficulty());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating workout plan failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    workoutPlan.setPlanId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating workout plan failed, no ID obtained.");
                }
            }
            
            return workoutPlan;
        }
    }
    
    @Override
    public WorkoutPlan findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM WorkoutPlan WHERE PlanID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToWorkoutPlan(rs);
                }
            }
        }
        
        return null;
    }
    
    @Override
    public List<WorkoutPlan> findAll() throws SQLException {
        String sql = "SELECT * FROM WorkoutPlan ORDER BY CreatedDate DESC";
        List<WorkoutPlan> workoutPlans = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                workoutPlans.add(mapResultSetToWorkoutPlan(rs));
            }
        }
        
        return workoutPlans;
    }
    
    @Override
    public WorkoutPlan update(WorkoutPlan workoutPlan) throws SQLException {
        String sql = "UPDATE WorkoutPlan SET MemberID = ?, TrainerID = ?, PlanName = ?, " +
                     "Description = ?, DurationWeeks = ?, Difficulty = ? " +
                     "WHERE PlanID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, workoutPlan.getMemberId());
            pstmt.setInt(2, workoutPlan.getTrainerId());
            pstmt.setString(3, workoutPlan.getPlanName());
            pstmt.setString(4, workoutPlan.getDescription());
            pstmt.setInt(5, workoutPlan.getDurationWeeks());
            pstmt.setString(6, workoutPlan.getDifficulty());
            pstmt.setInt(7, workoutPlan.getPlanId());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Updating workout plan failed, no rows affected.");
            }
            
            return workoutPlan;
        }
    }
    
    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM WorkoutPlan WHERE PlanID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    @Override
    public boolean exists(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM WorkoutPlan WHERE PlanID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
    
    @Override
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM WorkoutPlan";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        
        return 0;
    }
    
    @Override
    public List<WorkoutPlan> findByMemberId(int memberId) throws SQLException {
        String sql = "SELECT * FROM WorkoutPlan WHERE MemberID = ? ORDER BY CreatedDate DESC";
        List<WorkoutPlan> workoutPlans = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, memberId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    workoutPlans.add(mapResultSetToWorkoutPlan(rs));
                }
            }
        }
        
        return workoutPlans;
    }
    
    @Override
    public List<WorkoutPlan> findByTrainerId(int trainerId) throws SQLException {
        String sql = "SELECT * FROM WorkoutPlan WHERE TrainerID = ? ORDER BY CreatedDate DESC";
        List<WorkoutPlan> workoutPlans = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, trainerId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    workoutPlans.add(mapResultSetToWorkoutPlan(rs));
                }
            }
        }
        
        return workoutPlans;
    }
    
    @Override
    public List<WorkoutPlan> findByDifficulty(String difficulty) throws SQLException {
        String sql = "SELECT * FROM WorkoutPlan WHERE Difficulty = ? ORDER BY CreatedDate DESC";
        List<WorkoutPlan> workoutPlans = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, difficulty);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    workoutPlans.add(mapResultSetToWorkoutPlan(rs));
                }
            }
        }
        
        return workoutPlans;
    }
    
    @Override
    public List<WorkoutPlan> findActivePlansForMember(int memberId) throws SQLException {
        String sql = "SELECT * FROM WorkoutPlan WHERE MemberID = ? " +
                     "AND DATEADD(WEEK, DurationWeeks, CreatedDate) >= GETDATE() " +
                     "ORDER BY CreatedDate DESC";
        List<WorkoutPlan> workoutPlans = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, memberId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    workoutPlans.add(mapResultSetToWorkoutPlan(rs));
                }
            }
        }
        
        return workoutPlans;
    }
    
    @Override
    public List<WorkoutPlan> findByCreationDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = "SELECT * FROM WorkoutPlan WHERE CreatedDate BETWEEN ? AND ? " +
                     "ORDER BY CreatedDate DESC";
        List<WorkoutPlan> workoutPlans = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    workoutPlans.add(mapResultSetToWorkoutPlan(rs));
                }
            }
        }
        
        return workoutPlans;
    }
    
    @Override
    public int getWorkoutPlanCountByDifficulty(String difficulty) throws SQLException {
        String sql = "SELECT COUNT(*) FROM WorkoutPlan WHERE Difficulty = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, difficulty);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return 0;
    }
    
    @Override
    public int getWorkoutPlanCountByTrainer(int trainerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM WorkoutPlan WHERE TrainerID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, trainerId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return 0;
    }
    
    /**
     * Maps a ResultSet to a WorkoutPlan object
     * 
     * @param rs ResultSet
     * @return WorkoutPlan object
     * @throws SQLException if database error occurs
     */
    private WorkoutPlan mapResultSetToWorkoutPlan(ResultSet rs) throws SQLException {
        WorkoutPlan workoutPlan = new WorkoutPlan();
        workoutPlan.setPlanId(rs.getInt("PlanID"));
        workoutPlan.setMemberId(rs.getInt("MemberID"));
        workoutPlan.setTrainerId(rs.getInt("TrainerID"));
        workoutPlan.setPlanName(rs.getString("PlanName"));
        workoutPlan.setDescription(rs.getString("Description"));
        
        Date createdDate = rs.getDate("CreatedDate");
        if (createdDate != null) {
            workoutPlan.setCreatedDate(createdDate.toLocalDate());
        }
        
        workoutPlan.setDurationWeeks(rs.getInt("DurationWeeks"));
        workoutPlan.setDifficulty(rs.getString("Difficulty"));
        
        return workoutPlan;
    }
}
