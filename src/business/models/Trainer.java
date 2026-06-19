package business.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a gym trainer in the MuscleForge system.
 * Extends the User class with trainer-specific attributes.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class Trainer extends User {
    private int trainerId;
    private String firstName;
    private String lastName;
    private String specialization;
    private String certification;
    private LocalDate hireDate;
    private BigDecimal hourlyRate;

    /**
     * Default constructor
     */
    public Trainer() {
        super();
        this.setRole("Trainer");
        this.hireDate = LocalDate.now();
        this.hourlyRate = BigDecimal.ZERO;
    }

    /**
     * Constructor with essential fields
     * 
     * @param username the unique username
     * @param passwordHash the hashed password
     * @param email the trainer's email
     * @param firstName the trainer's first name
     * @param lastName the trainer's last name
     * @param specialization the trainer's specialization
     */
    public Trainer(String username, String passwordHash, String email, 
                   String firstName, String lastName, String specialization) {
        super(username, passwordHash, email, "Trainer");
        this.firstName = firstName;
        this.lastName = lastName;
        this.specialization = specialization;
        this.hireDate = LocalDate.now();
        this.hourlyRate = new BigDecimal("50.00");
    }

    /**
     * Full constructor
     * 
     * @param userId the user ID
     * @param trainerId the trainer ID
     * @param username the username
     * @param passwordHash the hashed password
     * @param email the email
     * @param phoneNumber the phone number
     * @param firstName the first name
     * @param lastName the last name
     * @param specialization the specialization
     * @param certification the certification
     * @param hireDate the hire date
     * @param hourlyRate the hourly rate
     * @param createdAt the account creation timestamp
     * @param isActive whether the account is active
     */
    public Trainer(int userId, int trainerId, String username, String passwordHash, 
                   String email, String phoneNumber, String firstName, String lastName, 
                   String specialization, String certification, LocalDate hireDate, 
                   BigDecimal hourlyRate, LocalDateTime createdAt, boolean isActive) {
        super(userId, username, passwordHash, email, phoneNumber, "Trainer", createdAt, isActive);
        this.trainerId = trainerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.specialization = specialization;
        this.certification = certification;
        this.hireDate = hireDate;
        this.hourlyRate = hourlyRate;
    }

    // Getters and Setters
    public int getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(int trainerId) {
        this.trainerId = trainerId;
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

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getCertification() {
        return certification;
    }

    public void setCertification(String certification) {
        this.certification = certification;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(BigDecimal hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    /**
     * Gets the full name of the trainer
     * 
     * @return the full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Calculates the years of experience since hire date
     * 
     * @return the years of experience
     */
    public int getYearsOfExperience() {
        if (hireDate == null) return 0;
        return LocalDate.now().getYear() - hireDate.getYear();
    }

    /**
     * Validates the trainer data
     * 
     * @return true if valid, false otherwise
     */
    @Override
    public boolean validate() {
        return super.validate() &&
               firstName != null && !firstName.trim().isEmpty() &&
               lastName != null && !lastName.trim().isEmpty() &&
               specialization != null && !specialization.trim().isEmpty() &&
               hourlyRate != null && hourlyRate.compareTo(BigDecimal.ZERO) >= 0;
    }

    @Override
    public String toString() {
        return "Trainer{" +
                "trainerId=" + trainerId +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", specialization='" + specialization + '\'' +
                ", email='" + getEmail() + '\'' +
                ", hourlyRate=" + hourlyRate +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Trainer trainer = (Trainer) o;
        return trainerId == trainer.trainerId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(trainerId);
    }
}
