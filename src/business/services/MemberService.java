package business.services;

import business.models.Member;
import data.dao.MemberDAO;

import java.util.List;

/**
 * Service for handling member operations.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class MemberService {
    
    private final MemberDAO memberDAO;
    private final data.dao.UserDAO userDAO;
    
    /**
     * Constructor
     */
    public MemberService(MemberDAO memberDAO, data.dao.UserDAO userDAO) {
        this.memberDAO = memberDAO;
        this.userDAO = userDAO;
    }
    
    /**
     * Gets all members
     * 
     * @return list of all members
     */
    public List<Member> getAllMembers() {
        try {
            return memberDAO.findAll();
        } catch (Exception e) {
            System.err.println("Error getting all members: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Searches members by name or email
     * 
     * @param searchTerm the search term
     * @return list of matching members
     */
    public List<Member> searchMembers(String searchTerm) {
        try {
            // Try searching by name first
            List<Member> results = memberDAO.findByName(searchTerm, "");
            
            if (results.isEmpty() && searchTerm.contains("@")) {
                // If no results and search term looks like an email, search by email
                // This would require implementing findByEmail in MemberDAO
                // For now, return empty list
            }
            
            return results;
        } catch (Exception e) {
            System.err.println("Error searching members: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Creates a new member
     * 
     * @param member the member to create
     * @return the created member, or null if creation fails
     */
    public Member createMember(Member member) {
        try {
            if (member == null || !member.validate()) {
                return null;
            }
            
            // UC-01 Fix: First create the User record to get a valid UserID
            // Member extends User, so we can pass it to userDAO.create
            business.models.User createdUser = userDAO.create(member);
            if (createdUser == null) {
                System.err.println("Failed to create user record for member.");
                return null;
            }
            
            // Update member with the new UserID
            member.setUserId(createdUser.getUserId());
            
            // Now create the Member record linked to this UserID
            return memberDAO.create(member);
        } catch (Exception e) {
            System.err.println("Error creating member: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Updates a member
     * 
     * @param member the member to update
     * @return the updated member, or null if update fails
     */
    public Member updateMember(Member member) {
        try {
            if (member == null || !member.validate()) {
                return null;
            }
            
            return memberDAO.update(member);
        } catch (Exception e) {
            System.err.println("Error updating member: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Deletes a member
     * 
     * @param memberId the member ID
     * @return true if deleted successfully, false otherwise
     */
    public boolean deleteMember(int memberId) {
        try {
            return memberDAO.delete(memberId);
        } catch (Exception e) {
            System.err.println("Error deleting member: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Gets a member by ID
     * 
     * @param memberId the member ID
     * @return the member, or null if not found
     */
    public Member getMemberById(int memberId) {
        try {
            return memberDAO.findById(memberId);
        } catch (Exception e) {
            System.err.println("Error getting member by ID: " + e.getMessage());
            return null;
        }
    }
}
