package data.mssql;

import business.models.Member;
import data.dao.MemberDAO;
import data.db.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

/**
 * Microsoft SQL Server implementation of MemberDAO.
 * Handles database operations for member entities.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class MemberDAOImpl implements MemberDAO {
    
    private final DatabaseConnection dbConnection;
    
    /**
     * Constructor
     */
    public MemberDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public Member create(Member member) throws SQLException {
        String sql = "INSERT INTO Member (UserID, FirstName, LastName, DateOfBirth, Address, EmergencyContact, JoinDate) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, member.getUserId());
            pstmt.setString(2, member.getFirstName());
            pstmt.setString(3, member.getLastName());
            pstmt.setDate(4, Date.valueOf(member.getDateOfBirth()));
            pstmt.setString(5, member.getAddress());
            pstmt.setString(6, member.getEmergencyContact());
            pstmt.setDate(7, Date.valueOf(member.getJoinDate()));
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating member failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    member.setMemberId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating member failed, no ID obtained.");
                }
            }
            
            return member;
        }
    }
    
    @Override
    public Member findById(Integer id) throws SQLException {
        String sql = "SELECT m.*, u.Username, u.Email, u.PhoneNumber, u.IsActive " +
                     "FROM Member m INNER JOIN Users u ON m.UserID = u.UserID " +
                     "WHERE m.MemberID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMember(rs);
                }
            }
        }
        
        return null;
    }
    
    @Override
    public List<Member> findAll() throws SQLException {
        String sql = "SELECT m.*, u.Username, u.Email, u.PhoneNumber, u.IsActive " +
                     "FROM Member m INNER JOIN Users u ON m.UserID = u.UserID " +
                     "ORDER BY m.LastName, m.FirstName";
        List<Member> members = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                members.add(mapResultSetToMember(rs));
            }
        }
        
        return members;
    }
    
    @Override
    public Member update(Member member) throws SQLException {
        String sql = "UPDATE Member SET FirstName = ?, LastName = ?, DateOfBirth = ?, " +
                     "Address = ?, EmergencyContact = ? WHERE MemberID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, member.getFirstName());
            pstmt.setString(2, member.getLastName());
            pstmt.setDate(3, Date.valueOf(member.getDateOfBirth()));
            pstmt.setString(4, member.getAddress());
            pstmt.setString(5, member.getEmergencyContact());
            pstmt.setInt(6, member.getMemberId());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Updating member failed, no rows affected.");
            }
            
            return member;
        }
    }
    
    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM Member WHERE MemberID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    @Override
    public boolean exists(Integer id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Member WHERE MemberID = ?";
        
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
        String sql = "SELECT COUNT(*) FROM Member";
        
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
    public Member findByUserId(int userId) throws SQLException {
        String sql = "SELECT m.*, u.Username, u.Email, u.PhoneNumber, u.IsActive " +
                     "FROM Member m INNER JOIN Users u ON m.UserID = u.UserID " +
                     "WHERE m.UserID = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMember(rs);
                }
            }
        }
        
        return null;
    }
    
    @Override
    public List<Member> findByName(String firstName, String lastName) throws SQLException {
        String sql = "SELECT m.*, u.Username, u.Email, u.PhoneNumber, u.IsActive " +
                     "FROM Member m INNER JOIN Users u ON m.UserID = u.UserID " +
                     "WHERE m.FirstName LIKE ? AND m.LastName LIKE ? " +
                     "ORDER BY m.LastName, m.FirstName";
        List<Member> members = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + (firstName != null ? firstName : "") + "%");
            pstmt.setString(2, "%" + (lastName != null ? lastName : "") + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    members.add(mapResultSetToMember(rs));
                }
            }
        }
        
        return members;
    }
    
    @Override
    public List<Member> findByJoinDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = "SELECT m.*, u.Username, u.Email, u.PhoneNumber, u.IsActive " +
                     "FROM Member m INNER JOIN Users u ON m.UserID = u.UserID " +
                     "WHERE m.JoinDate BETWEEN ? AND ? " +
                     "ORDER BY m.JoinDate DESC";
        List<Member> members = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    members.add(mapResultSetToMember(rs));
                }
            }
        }
        
        return members;
    }
    
    @Override
    public List<Member> findByAgeRange(int minAge, int maxAge) throws SQLException {
        String sql = "SELECT m.*, u.Username, u.Email, u.PhoneNumber, u.IsActive " +
                     "FROM Member m INNER JOIN Users u ON m.UserID = u.UserID " +
                     "WHERE DATEDIFF(YEAR, m.DateOfBirth, GETDATE()) BETWEEN ? AND ? " +
                     "ORDER BY m.LastName, m.FirstName";
        List<Member> members = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, minAge);
            pstmt.setInt(2, maxAge);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    members.add(mapResultSetToMember(rs));
                }
            }
        }
        
        return members;
    }
    
    @Override
    public List<Member> findActiveMembers() throws SQLException {
        String sql = "SELECT m.*, u.Username, u.Email, u.PhoneNumber, u.IsActive " +
                     "FROM Member m INNER JOIN Users u ON m.UserID = u.UserID " +
                     "WHERE u.IsActive = 1 " +
                     "ORDER BY m.LastName, m.FirstName";
        List<Member> members = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                members.add(mapResultSetToMember(rs));
            }
        }
        
        return members;
    }
    
    @Override
    public int getMemberCountByAgeGroup(String ageGroup) throws SQLException {
        String sql;
        int minAge, maxAge;
        
        // Parse age group string (e.g., "18-25", "26-35", etc.)
        if (ageGroup.contains("-")) {
            String[] parts = ageGroup.split("-");
            minAge = Integer.parseInt(parts[0]);
            maxAge = Integer.parseInt(parts[1]);
        } else {
            // Single age or invalid format
            return 0;
        }
        
        sql = "SELECT COUNT(*) FROM Member " +
               "WHERE DATEDIFF(YEAR, DateOfBirth, GETDATE()) BETWEEN ? AND ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, minAge);
            pstmt.setInt(2, maxAge);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return 0;
    }
    
    @Override
    public boolean updateContactInfo(int memberId, String phone, String address, String emergencyContact) throws SQLException {
        String sql = "UPDATE Member SET Address = ?, EmergencyContact = ? WHERE MemberID = ?; " +
                     "UPDATE Users SET PhoneNumber = ? WHERE UserID IN (SELECT UserID FROM Member WHERE MemberID = ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, address);
            pstmt.setString(2, emergencyContact);
            pstmt.setInt(3, memberId);
            pstmt.setString(4, phone);
            pstmt.setInt(5, memberId);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    /**
     * Maps a ResultSet to a Member object
     * 
     * @param rs ResultSet
     * @return Member object
     * @throws SQLException if database error occurs
     */
    private Member mapResultSetToMember(ResultSet rs) throws SQLException {
        Member member = new Member();
        member.setMemberId(rs.getInt("MemberID"));
        member.setUserId(rs.getInt("UserID"));
        member.setFirstName(rs.getString("FirstName"));
        member.setLastName(rs.getString("LastName"));
        
        Date dob = rs.getDate("DateOfBirth");
        if (dob != null) {
            member.setDateOfBirth(dob.toLocalDate());
        }
        
        member.setAddress(rs.getString("Address"));
        member.setEmergencyContact(rs.getString("EmergencyContact"));
        
        Date joinDate = rs.getDate("JoinDate");
        if (joinDate != null) {
            member.setJoinDate(joinDate.toLocalDate());
        }
        
        // Set user-related fields
        member.setUsername(rs.getString("Username"));
        member.setEmail(rs.getString("Email"));
        member.setPhoneNumber(rs.getString("PhoneNumber"));
        member.setActive(rs.getBoolean("IsActive"));
        member.setRole("Member");
        
        return member;
    }
}
