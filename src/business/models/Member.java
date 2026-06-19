package business.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a gym member in the MuscleForge system.
 * Extends the User class with member-specific attributes.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class Member extends User {
    private int memberId;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String address;
    private String emergencyContact;
    private LocalDate joinDate;

    /**
     * Default constructor
     */
    public Member() {
        super();
        this.setRole("Member");
        this.joinDate = LocalDate.now();
    }

    /**
     * Constructor with essential fields
     * 
     * @param username the unique username
     * @param passwordHash the hashed password
     * @param email the member's email
     * @param firstName the member's first name
     * @param lastName the member's last name
     * @param dateOfBirth the member's date of birth
     */
    public Member(String username, String passwordHash, String email, 
                  String firstName, String lastName, LocalDate dateOfBirth) {
        super(username, passwordHash, email, "Member");
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.joinDate = LocalDate.now();
    }

    /**
     * Full constructor
     * 
     * @param userId the user ID
     * @param memberId the member ID
     * @param username the username
     * @param passwordHash the hashed password
     * @param email the email
     * @param phoneNumber the phone number
     * @param firstName the first name
     * @param lastName the last name
     * @param dateOfBirth the date of birth
     * @param address the address
     * @param emergencyContact the emergency contact
     * @param joinDate the join date
     * @param createdAt the account creation timestamp
     * @param isActive whether the account is active
     */
    public Member(int userId, int memberId, String username, String passwordHash, 
                   String email, String phoneNumber, String firstName, String lastName, 
                   LocalDate dateOfBirth, String address, String emergencyContact, 
                   LocalDate joinDate, LocalDateTime createdAt, boolean isActive) {
        super(userId, username, passwordHash, email, phoneNumber, "Member", createdAt, isActive);
        this.memberId = memberId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.address = address;
        this.emergencyContact = emergencyContact;
        this.joinDate = joinDate;
    }

    // Getters and Setters
    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(LocalDate joinDate) {
        this.joinDate = joinDate;
    }

    /**
     * Gets the full name of the member
     * 
     * @return the full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Calculates the age of the member
     * 
     * @return the age in years
     */
    public int getAge() {
        if (dateOfBirth == null) return 0;
        return LocalDate.now().getYear() - dateOfBirth.getYear();
    }

    /**
     * Validates the member data
     * 
     * @return true if valid, false otherwise
     */
    @Override
    public boolean validate() {
        return super.validate() &&
               firstName != null && !firstName.trim().isEmpty() &&
               lastName != null && !lastName.trim().isEmpty() &&
               dateOfBirth != null &&
               dateOfBirth.isBefore(LocalDate.now()) &&
               getAge() >= 16; // Minimum age requirement
    }

    @Override
    public String toString() {
        return "Member{" +
                "memberId=" + memberId +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + getEmail() + '\'' +
                ", joinDate=" + joinDate +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Member member = (Member) o;
        return memberId == member.memberId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(memberId);
    }
}
