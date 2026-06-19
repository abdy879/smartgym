package data.mssql;

import business.models.Equipment;
import data.dao.EquipmentDAO;
import data.db.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Microsoft SQL Server implementation of EquipmentDAO.
 * Handles database operations for equipment entities.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class EquipmentDAOImpl implements EquipmentDAO {
    
    private final DatabaseConnection dbConnection;
    
    /**
     * Constructor
     */
    public EquipmentDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public Equipment create(Equipment equipment) throws SQLException {
        String sql = "INSERT INTO Equipment (Name, Type, Status, Location, PurchaseDate, " +
                     "LastMaintenanceDate, MaintenanceIntervalMonths, UsageCount, StockQuantity, AvailableQuantity) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, equipment.getName());
            pstmt.setString(2, equipment.getType());
            pstmt.setString(3, equipment.getStatus());
            pstmt.setString(4, equipment.getLocation());
            pstmt.setDate(5, equipment.getPurchaseDate() != null ? Date.valueOf(equipment.getPurchaseDate()) : null);
            pstmt.setDate(6, equipment.getLastMaintenanceDate() != null ? Date.valueOf(equipment.getLastMaintenanceDate()) : null);
            pstmt.setInt(7, equipment.getMaintenanceIntervalMonths());
            pstmt.setInt(8, equipment.getUsageCount());
            pstmt.setInt(9, equipment.getStockQuantity());
            pstmt.setInt(10, equipment.getAvailableQuantity());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating equipment failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    equipment.setEquipmentId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating equipment failed, no ID obtained.");
                }
            }
            
            return equipment;
        }
    }
    
    @Override
    public Equipment findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM Equipment WHERE EquipmentID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEquipment(rs);
                }
            }
        }
        
        return null;
    }
    
    @Override
    public List<Equipment> findAll() throws SQLException {
        String sql = "SELECT * FROM Equipment ORDER BY Type, Name";
        List<Equipment> equipmentList = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                equipmentList.add(mapResultSetToEquipment(rs));
            }
        }
        
        return equipmentList;
    }
    
    @Override
    public Equipment update(Equipment equipment) throws SQLException {
        String sql = "UPDATE Equipment SET Name = ?, Type = ?, Status = ?, Location = ?, " +
                     "PurchaseDate = ?, LastMaintenanceDate = ?, MaintenanceIntervalMonths = ?, " +
                     "UsageCount = ?, StockQuantity = ?, AvailableQuantity = ? WHERE EquipmentID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, equipment.getName());
            pstmt.setString(2, equipment.getType());
            pstmt.setString(3, equipment.getStatus());
            pstmt.setString(4, equipment.getLocation());
            pstmt.setDate(5, equipment.getPurchaseDate() != null ? Date.valueOf(equipment.getPurchaseDate()) : null);
            pstmt.setDate(6, equipment.getLastMaintenanceDate() != null ? Date.valueOf(equipment.getLastMaintenanceDate()) : null);
            pstmt.setInt(7, equipment.getMaintenanceIntervalMonths());
            pstmt.setInt(8, equipment.getUsageCount());
            pstmt.setInt(9, equipment.getStockQuantity());
            pstmt.setInt(10, equipment.getAvailableQuantity());
            pstmt.setInt(11, equipment.getEquipmentId());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Updating equipment failed, no rows affected.");
            }
            
            return equipment;
        }
    }
    
    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM Equipment WHERE EquipmentID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    @Override
    public boolean exists(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Equipment WHERE EquipmentID = ?";
        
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
        String sql = "SELECT COUNT(*) FROM Equipment";
        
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
    public List<Equipment> findByName(String name) throws SQLException {
        String sql = "SELECT * FROM Equipment WHERE Name LIKE ? ORDER BY Type, Name";
        List<Equipment> equipmentList = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + name + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    equipmentList.add(mapResultSetToEquipment(rs));
                }
            }
        }
        
        return equipmentList;
    }
    
    @Override
    public List<Equipment> findByType(String type) throws SQLException {
        String sql = "SELECT * FROM Equipment WHERE Type LIKE ? ORDER BY Name";
        List<Equipment> equipmentList = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + type + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    equipmentList.add(mapResultSetToEquipment(rs));
                }
            }
        }
        
        return equipmentList;
    }
    
    @Override
    public List<Equipment> findByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM Equipment WHERE Status = ? ORDER BY Type, Name";
        List<Equipment> equipmentList = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    equipmentList.add(mapResultSetToEquipment(rs));
                }
            }
        }
        
        return equipmentList;
    }
    
    @Override
    public List<Equipment> findByLocation(String location) throws SQLException {
        String sql = "SELECT * FROM Equipment WHERE Location LIKE ? ORDER BY Type, Name";
        List<Equipment> equipmentList = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + location + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    equipmentList.add(mapResultSetToEquipment(rs));
                }
            }
        }
        
        return equipmentList;
    }
    
    @Override
    public List<Equipment> findAvailableEquipment() throws SQLException {
        String sql = "SELECT * FROM Equipment WHERE Status = 'Available' ORDER BY Type, Name";
        List<Equipment> equipmentList = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                equipmentList.add(mapResultSetToEquipment(rs));
            }
        }
        
        return equipmentList;
    }
    
    @Override
    public List<Equipment> findEquipmentNeedingMaintenance() throws SQLException {
        String sql = "SELECT * FROM Equipment WHERE " +
                     "(Status = 'Maintenance' OR Status = 'OutOfOrder') OR " +
                     "(LastMaintenanceDate IS NULL OR " +
                     "DATEADD(MONTH, MaintenanceIntervalMonths, LastMaintenanceDate) <= GETDATE()) " +
                     "ORDER BY Type, Name";
        List<Equipment> equipmentList = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                equipmentList.add(mapResultSetToEquipment(rs));
            }
        }
        
        return equipmentList;
    }
    
    @Override
    public List<Equipment> findAvailableEquipment(java.time.LocalDateTime dateTime) throws SQLException {
        String sql = "SELECT * FROM Equipment WHERE Status = 'Available' AND EquipmentID NOT IN (" +
                     "    SELECT DISTINCT EquipmentID FROM Booking " +
                     "    WHERE BookingType = 'EquipmentReservation' AND Status = 'Scheduled' " +
                     "    AND ? BETWEEN StartDateTime AND EndDateTime" +
                     ") " +
                     "ORDER BY Type, Name";
        List<Equipment> equipmentList = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setTimestamp(1, Timestamp.valueOf(dateTime));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    equipmentList.add(mapResultSetToEquipment(rs));
                }
            }
        }
        
        return equipmentList;
    }
    
    @Override
    public boolean updateStatus(int equipmentId, String status) throws SQLException {
        String sql = "UPDATE Equipment SET Status = ? WHERE EquipmentID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, equipmentId);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    @Override
    public boolean incrementUsageCount(int equipmentId, int increment) throws SQLException {
        String sql = "UPDATE Equipment SET UsageCount = UsageCount + ? WHERE EquipmentID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, increment);
            pstmt.setInt(2, equipmentId);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    @Override
    public boolean updateMaintenanceInfo(int equipmentId, LocalDate lastMaintenanceDate) throws SQLException {
        String sql = "UPDATE Equipment SET LastMaintenanceDate = ?, Status = 'Available' " +
                     "WHERE EquipmentID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDate(1, Date.valueOf(lastMaintenanceDate));
            pstmt.setInt(2, equipmentId);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    @Override
    public int getEquipmentCountByType(String type) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Equipment WHERE Type LIKE ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + type + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return 0;
    }
    
    @Override
    public int getEquipmentCountByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Equipment WHERE Status = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return 0;
    }
    
    /**
     * Maps a ResultSet to an Equipment object
     * 
     * @param rs ResultSet
     * @return Equipment object
     * @throws SQLException if database error occurs
     */
    private Equipment mapResultSetToEquipment(ResultSet rs) throws SQLException {
        Equipment equipment = new Equipment();
        equipment.setEquipmentId(rs.getInt("EquipmentID"));
        equipment.setName(rs.getString("Name"));
        equipment.setType(rs.getString("Type"));
        equipment.setStatus(rs.getString("Status"));
        equipment.setLocation(rs.getString("Location"));
        
        Date purchaseDate = rs.getDate("PurchaseDate");
        if (purchaseDate != null) {
            equipment.setPurchaseDate(purchaseDate.toLocalDate());
        }
        
        Date lastMaintenanceDate = rs.getDate("LastMaintenanceDate");
        if (lastMaintenanceDate != null) {
            equipment.setLastMaintenanceDate(lastMaintenanceDate.toLocalDate());
        }
        
        equipment.setMaintenanceIntervalMonths(rs.getInt("MaintenanceIntervalMonths"));
        equipment.setUsageCount(rs.getInt("UsageCount"));
        equipment.setStockQuantity(rs.getInt("StockQuantity"));
        equipment.setAvailableQuantity(rs.getInt("AvailableQuantity"));
        
        return equipment;
    }

    @Override
    public boolean updateAvailableQuantity(int equipmentId, int availableQuantity) throws SQLException {
        String sql = "UPDATE Equipment SET AvailableQuantity = ?, Status = CASE WHEN ? > 0 THEN 'Available' ELSE 'InUse' END WHERE EquipmentID = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, availableQuantity);
            pstmt.setInt(2, availableQuantity);
            pstmt.setInt(3, equipmentId);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean restockAll() throws SQLException {
        // Restock available quantity to stock quantity, but only set status to 'Available' 
        // if the equipment is not currently under maintenance or out of order.
        String sql = "UPDATE Equipment SET AvailableQuantity = StockQuantity, " +
                     "Status = CASE WHEN Status IN ('Maintenance', 'OutOfOrder') THEN Status ELSE 'Available' END";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            return pstmt.executeUpdate() > 0;
        }
    }
}
