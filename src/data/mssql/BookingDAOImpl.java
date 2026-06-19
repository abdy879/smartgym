package data.mssql;

import business.models.Booking;
import data.dao.BookingDAO;
import data.db.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Microsoft SQL Server implementation of BookingDAO.
 * Handles database operations for booking entities.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class BookingDAOImpl implements BookingDAO {
    
    private final DatabaseConnection dbConnection;
    
    /**
     * Constructor
     */
    public BookingDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public Booking create(Booking booking) throws SQLException {
        String sql = "INSERT INTO Booking (MemberID, TrainerID, EquipmentID, BookingType, " +
                     "StartDateTime, EndDateTime, Status, Notes) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, booking.getMemberId());
            if (booking.getTrainerId() != null) {
                pstmt.setInt(2, booking.getTrainerId());
            } else {
                pstmt.setNull(2, Types.INTEGER);
            }
            if (booking.getEquipmentId() != null) {
                pstmt.setInt(3, booking.getEquipmentId());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }
            pstmt.setString(4, booking.getBookingType());
            pstmt.setTimestamp(5, Timestamp.valueOf(booking.getStartDateTime()));
            pstmt.setTimestamp(6, Timestamp.valueOf(booking.getEndDateTime()));
            pstmt.setString(7, booking.getStatus());
            pstmt.setString(8, booking.getNotes());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating booking failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    booking.setBookingId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating booking failed, no ID obtained.");
                }
            }
            
            return booking;
        }
    }
    
    @Override
    public Booking findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM Booking WHERE BookingID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBooking(rs);
                }
            }
        }
        
        return null;
    }
    
    @Override
    public List<Booking> findAll() throws SQLException {
        String sql = "SELECT * FROM Booking ORDER BY StartDateTime DESC";
        List<Booking> bookings = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                bookings.add(mapResultSetToBooking(rs));
            }
        }
        
        return bookings;
    }
    
    @Override
    public Booking update(Booking booking) throws SQLException {
        String sql = "UPDATE Booking SET MemberID = ?, TrainerID = ?, EquipmentID = ?, " +
                     "BookingType = ?, StartDateTime = ?, EndDateTime = ?, Status = ?, Notes = ? " +
                     "WHERE BookingID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, booking.getMemberId());
            if (booking.getTrainerId() != null) {
                pstmt.setInt(2, booking.getTrainerId());
            } else {
                pstmt.setNull(2, Types.INTEGER);
            }
            if (booking.getEquipmentId() != null) {
                pstmt.setInt(3, booking.getEquipmentId());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }
            pstmt.setString(4, booking.getBookingType());
            pstmt.setTimestamp(5, Timestamp.valueOf(booking.getStartDateTime()));
            pstmt.setTimestamp(6, Timestamp.valueOf(booking.getEndDateTime()));
            pstmt.setString(7, booking.getStatus());
            pstmt.setString(8, booking.getNotes());
            pstmt.setInt(9, booking.getBookingId());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Updating booking failed, no rows affected.");
            }
            
            return booking;
        }
    }
    
    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM Booking WHERE BookingID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    @Override
    public boolean exists(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Booking WHERE BookingID = ?";
        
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
        String sql = "SELECT COUNT(*) FROM Booking";
        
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
    public List<Booking> findByMemberId(int memberId) throws SQLException {
        String sql = "SELECT * FROM Booking WHERE MemberID = ? ORDER BY StartDateTime DESC";
        List<Booking> bookings = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, memberId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        }
        
        return bookings;
    }
    
    @Override
    public List<Booking> findByTrainerId(int trainerId) throws SQLException {
        String sql = "SELECT * FROM Booking WHERE TrainerID = ? ORDER BY StartDateTime DESC";
        List<Booking> bookings = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, trainerId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        }
        
        return bookings;
    }
    
    @Override
    public List<Booking> findByEquipmentId(int equipmentId) throws SQLException {
        String sql = "SELECT * FROM Booking WHERE EquipmentID = ? ORDER BY StartDateTime DESC";
        List<Booking> bookings = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, equipmentId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        }
        
        return bookings;
    }
    
    @Override
    public List<Booking> findByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM Booking WHERE Status = ? ORDER BY StartDateTime DESC";
        List<Booking> bookings = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        }
        
        return bookings;
    }
    
    @Override
    public List<Booking> findByBookingType(String bookingType) throws SQLException {
        String sql = "SELECT * FROM Booking WHERE BookingType = ? ORDER BY StartDateTime DESC";
        List<Booking> bookings = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, bookingType);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        }
        
        return bookings;
    }
    
    @Override
    public List<Booking> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) throws SQLException {
        String sql = "SELECT * FROM Booking WHERE StartDateTime BETWEEN ? AND ? " +
                     "ORDER BY StartDateTime";
        List<Booking> bookings = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setTimestamp(1, Timestamp.valueOf(startDate));
            pstmt.setTimestamp(2, Timestamp.valueOf(endDate));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        }
        
        return bookings;
    }
    
    @Override
    public List<Booking> findByDate(java.time.LocalDate date) throws SQLException {
        String sql = "SELECT * FROM Booking WHERE CAST(StartDateTime AS DATE) = ? " +
                     "ORDER BY StartDateTime";
        List<Booking> bookings = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDate(1, Date.valueOf(date));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        }
        
        return bookings;
    }
    
    @Override
    public List<Booking> findUpcomingBookingsForMember(int memberId) throws SQLException {
        String sql = "SELECT * FROM Booking WHERE MemberID = ? AND StartDateTime > GETDATE() " +
                     "AND Status = 'Scheduled' ORDER BY StartDateTime";
        List<Booking> bookings = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, memberId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        }
        
        return bookings;
    }
    
    @Override
    public List<Booking> findUpcomingBookingsForTrainer(int trainerId) throws SQLException {
        String sql = "SELECT * FROM Booking WHERE TrainerID = ? AND StartDateTime > GETDATE() " +
                     "AND Status = 'Scheduled' ORDER BY StartDateTime";
        List<Booking> bookings = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, trainerId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        }
        
        return bookings;
    }
    
    @Override
    public List<Booking> findPastBookingsForMember(int memberId) throws SQLException {
        String sql = "SELECT * FROM Booking WHERE MemberID = ? AND EndDateTime < GETDATE() " +
                     "ORDER BY StartDateTime DESC";
        List<Booking> bookings = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, memberId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSetToBooking(rs));
                }
            }
        }
        
        return bookings;
    }
    
    @Override
    public boolean hasBookingConflict(Integer trainerId, Integer equipmentId, 
                                   LocalDateTime startDateTime, LocalDateTime endDateTime) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Booking WHERE " +
                     "Status = 'Scheduled' AND " +
                     "((TrainerID = ? AND TrainerID IS NOT NULL) OR " +
                     "(EquipmentID = ? AND EquipmentID IS NOT NULL)) AND " +
                     "((StartDateTime <= ? AND EndDateTime > ?) OR " +
                     "(StartDateTime < ? AND EndDateTime >= ?))";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (trainerId != null) {
                pstmt.setInt(1, trainerId);
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            if (equipmentId != null) {
                pstmt.setInt(2, equipmentId);
            } else {
                pstmt.setNull(2, Types.INTEGER);
            }
            pstmt.setTimestamp(3, Timestamp.valueOf(startDateTime));
            pstmt.setTimestamp(4, Timestamp.valueOf(startDateTime));
            pstmt.setTimestamp(5, Timestamp.valueOf(endDateTime));
            pstmt.setTimestamp(6, Timestamp.valueOf(endDateTime));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
    
    @Override
    public boolean updateBookingStatus(int bookingId, String status) throws SQLException {
        String sql = "UPDATE Booking SET Status = ? WHERE BookingID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, bookingId);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    @Override
    public int getBookingCountByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Booking WHERE Status = ?";
        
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
    
    @Override
    public int getBookingCountByType(String bookingType) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Booking WHERE BookingType = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, bookingType);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return 0;
    }
    
    /**
     * Maps a ResultSet to a Booking object
     * 
     * @param rs ResultSet
     * @return Booking object
     * @throws SQLException if database error occurs
     */
    private Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingId(rs.getInt("BookingID"));
        booking.setMemberId(rs.getInt("MemberID"));
        
        Integer trainerId = rs.getObject("TrainerID", Integer.class);
        booking.setTrainerId(trainerId);
        
        Integer equipmentId = rs.getObject("EquipmentID", Integer.class);
        booking.setEquipmentId(equipmentId);
        
        booking.setBookingType(rs.getString("BookingType"));
        
        Timestamp startDateTime = rs.getTimestamp("StartDateTime");
        if (startDateTime != null) {
            booking.setStartDateTime(startDateTime.toLocalDateTime());
        }
        
        Timestamp endDateTime = rs.getTimestamp("EndDateTime");
        if (endDateTime != null) {
            booking.setEndDateTime(endDateTime.toLocalDateTime());
        }
        
        booking.setStatus(rs.getString("Status"));
        booking.setNotes(rs.getString("Notes"));
        
        return booking;
    }
}
