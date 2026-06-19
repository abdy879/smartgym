package data.mssql;

import business.models.Trainer;
import data.dao.TrainerDAO;
import data.db.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Microsoft SQL Server implementation of TrainerDAO.
 * Handles database operations for trainer entities.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class TrainerDAOImpl implements TrainerDAO {
    
    private final DatabaseConnection dbConnection;
    
    /**
     * Constructor
     */
    public TrainerDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public Trainer create(Trainer trainer) throws SQLException {
        String sql = "INSERT INTO Trainer (UserID, FirstName, LastName, Specialization, Certification, HireDate, HourlyRate) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, trainer.getUserId());
            pstmt.setString(2, trainer.getFirstName());
            pstmt.setString(3, trainer.getLastName());
            pstmt.setString(4, trainer.getSpecialization());
            pstmt.setString(5, trainer.getCertification());
            pstmt.setDate(6, Date.valueOf(trainer.getHireDate()));
            pstmt.setBigDecimal(7, trainer.getHourlyRate());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating trainer failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    trainer.setTrainerId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating trainer failed, no ID obtained.");
                }
            }
            
            return trainer;
        }
    }
    
    @Override
    public Trainer findById(Integer id) throws SQLException {
        String sql = "SELECT t.*, u.Username, u.Email, u.PhoneNumber, u.IsActive " +
                     "FROM Trainer t INNER JOIN Users u ON t.UserID = u.UserID " +
                     "WHERE t.TrainerID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTrainer(rs);
                }
            }
        }
        
        return null;
    }
    
    @Override
    public List<Trainer> findAll() throws SQLException {
        String sql = "SELECT t.*, u.Username, u.Email, u.PhoneNumber, u.IsActive " +
                     "FROM Trainer t INNER JOIN Users u ON t.UserID = u.UserID " +
                     "ORDER BY t.LastName, t.FirstName";
        List<Trainer> trainers = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                trainers.add(mapResultSetToTrainer(rs));
            }
        }
        
        return trainers;
    }
    
    @Override
    public Trainer update(Trainer trainer) throws SQLException {
        String sql = "UPDATE Trainer SET FirstName = ?, LastName = ?, Specialization = ?, " +
                     "Certification = ?, HourlyRate = ? WHERE TrainerID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, trainer.getFirstName());
            pstmt.setString(2, trainer.getLastName());
            pstmt.setString(3, trainer.getSpecialization());
            pstmt.setString(4, trainer.getCertification());
            pstmt.setBigDecimal(5, trainer.getHourlyRate());
            pstmt.setInt(6, trainer.getTrainerId());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Updating trainer failed, no rows affected.");
            }
            
            return trainer;
        }
    }
    
    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM Trainer WHERE TrainerID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    @Override
    public boolean exists(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Trainer WHERE TrainerID = ?";
        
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
        String sql = "SELECT COUNT(*) FROM Trainer";
        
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
    public Trainer findByUserId(int userId) throws SQLException {
        String sql = "SELECT t.*, u.Username, u.Email, u.PhoneNumber, u.IsActive " +
                     "FROM Trainer t INNER JOIN Users u ON t.UserID = u.UserID " +
                     "WHERE t.UserID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTrainer(rs);
                }
            }
        }
        
        return null;
    }
    
    @Override
    public List<Trainer> findByName(String firstName, String lastName) throws SQLException {
        String sql = "SELECT t.*, u.Username, u.Email, u.PhoneNumber, u.IsActive " +
                     "FROM Trainer t INNER JOIN Users u ON t.UserID = u.UserID " +
                     "WHERE t.FirstName LIKE ? AND t.LastName LIKE ? " +
                     "ORDER BY t.LastName, t.FirstName";
        List<Trainer> trainers = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + (firstName != null ? firstName : "") + "%");
            pstmt.setString(2, "%" + (lastName != null ? lastName : "") + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    trainers.add(mapResultSetToTrainer(rs));
                }
            }
        }
        
        return trainers;
    }
    
    @Override
    public List<Trainer> findBySpecialization(String specialization) throws SQLException {
        String sql = "SELECT t.*, u.Username, u.Email, u.PhoneNumber, u.IsActive " +
                     "FROM Trainer t INNER JOIN Users u ON t.UserID = u.UserID " +
                     "WHERE t.Specialization LIKE ? " +
                     "ORDER BY t.LastName, t.FirstName";
        List<Trainer> trainers = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + specialization + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    trainers.add(mapResultSetToTrainer(rs));
                }
            }
        }
        
        return trainers;
    }
    
    @Override
    public List<Trainer> findActiveTrainers() throws SQLException {
        String sql = "SELECT t.*, u.Username, u.Email, u.PhoneNumber, u.IsActive " +
                     "FROM Trainer t INNER JOIN Users u ON t.UserID = u.UserID " +
                     "WHERE u.IsActive = 1 " +
                     "ORDER BY t.LastName, t.FirstName";
        List<Trainer> trainers = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                trainers.add(mapResultSetToTrainer(rs));
            }
        }
        
        return trainers;
    }
    
    @Override
    public List<Trainer> findAvailableTrainers(java.time.LocalDateTime dateTime) throws SQLException {
        String sql = "SELECT t.*, u.Username, u.Email, u.PhoneNumber, u.IsActive " +
                     "FROM Trainer t INNER JOIN Users u ON t.UserID = u.UserID " +
                     "WHERE u.IsActive = 1 AND t.TrainerID NOT IN (" +
                     "    SELECT DISTINCT TrainerID FROM Booking " +
                     "    WHERE BookingType = 'TrainingSession' AND Status = 'Scheduled' " +
                     "    AND ? BETWEEN StartDateTime AND EndDateTime" +
                     ") " +
                     "ORDER BY t.LastName, t.FirstName";
        List<Trainer> trainers = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setTimestamp(1, Timestamp.valueOf(dateTime));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    trainers.add(mapResultSetToTrainer(rs));
                }
            }
        }
        
        return trainers;
    }
    
    @Override
    public List<Trainer> findByHourlyRateRange(BigDecimal minRate, BigDecimal maxRate) throws SQLException {
        String sql = "SELECT t.*, u.Username, u.Email, u.PhoneNumber, u.IsActive " +
                     "FROM Trainer t INNER JOIN Users u ON t.UserID = u.UserID " +
                     "WHERE t.HourlyRate BETWEEN ? AND ? " +
                     "ORDER BY t.HourlyRate, t.LastName, t.FirstName";
        List<Trainer> trainers = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setBigDecimal(1, minRate);
            pstmt.setBigDecimal(2, maxRate);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    trainers.add(mapResultSetToTrainer(rs));
                }
            }
        }
        
        return trainers;
    }
    
    @Override
    public boolean updateCertification(int trainerId, String certification) throws SQLException {
        String sql = "UPDATE Trainer SET Certification = ? WHERE TrainerID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, certification);
            pstmt.setInt(2, trainerId);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    @Override
    public boolean updateHourlyRate(int trainerId, BigDecimal hourlyRate) throws SQLException {
        String sql = "UPDATE Trainer SET HourlyRate = ? WHERE TrainerID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setBigDecimal(1, hourlyRate);
            pstmt.setInt(2, trainerId);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    @Override
    public int getTrainerCountBySpecialization(String specialization) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Trainer WHERE Specialization LIKE ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + specialization + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return 0;
    }
    
    /**
     * Maps a ResultSet to a Trainer object
     * 
     * @param rs ResultSet
     * @return Trainer object
     * @throws SQLException if database error occurs
     */
    private Trainer mapResultSetToTrainer(ResultSet rs) throws SQLException {
        Trainer trainer = new Trainer();
        trainer.setTrainerId(rs.getInt("TrainerID"));
        trainer.setUserId(rs.getInt("UserID"));
        trainer.setFirstName(rs.getString("FirstName"));
        trainer.setLastName(rs.getString("LastName"));
        trainer.setSpecialization(rs.getString("Specialization"));
        trainer.setCertification(rs.getString("Certification"));
        
        Date hireDate = rs.getDate("HireDate");
        if (hireDate != null) {
            trainer.setHireDate(hireDate.toLocalDate());
        }
        
        trainer.setHourlyRate(rs.getBigDecimal("HourlyRate"));
        
        // Set user-related fields
        trainer.setUsername(rs.getString("Username"));
        trainer.setEmail(rs.getString("Email"));
        trainer.setPhoneNumber(rs.getString("PhoneNumber"));
        trainer.setActive(rs.getBoolean("IsActive"));
        trainer.setRole("Trainer");
        
        return trainer;
    }
}
