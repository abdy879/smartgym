-- MuscleForge Database Initialization Script
-- Compatible with SQL Server Management Studio 2022
-- Version 2.0 - Error Free

-- Drop database if it exists
IF EXISTS (SELECT name FROM sys.databases WHERE name = 'MuscleForgeDB')
BEGIN
    ALTER DATABASE MuscleForgeDB SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE MuscleForgeDB;
END
GO

-- Create the database
CREATE DATABASE MuscleForgeDB;
GO

-- Use the database
USE MuscleForgeDB;
GO

-- Create Users table
CREATE TABLE Users (
    UserID INT IDENTITY(1,1) PRIMARY KEY,
    Username NVARCHAR(50) NOT NULL UNIQUE,
    Email NVARCHAR(100) NOT NULL UNIQUE,
    PasswordHash NVARCHAR(256) NOT NULL,
    Role NVARCHAR(20) NOT NULL CHECK (Role IN ('Admin', 'Trainer', 'Member')),
    IsActive BIT DEFAULT 1,
    CreatedAt DATETIME DEFAULT GETDATE()
);
GO

-- Create Member table
CREATE TABLE Member (
    MemberID INT IDENTITY(1,1) PRIMARY KEY,
    UserID INT NOT NULL UNIQUE,
    FirstName NVARCHAR(50) NOT NULL,
    LastName NVARCHAR(50) NOT NULL,
    DateOfBirth DATE,
    Address NVARCHAR(200),
    EmergencyContact NVARCHAR(100),
    JoinDate DATE DEFAULT GETDATE(),
    CONSTRAINT FK_Member_Users FOREIGN KEY (UserID) REFERENCES Users(UserID)
);
GO

-- Create Trainer table
CREATE TABLE Trainer (
    TrainerID INT IDENTITY(1,1) PRIMARY KEY,
    UserID INT NOT NULL UNIQUE,
    FirstName NVARCHAR(50) NOT NULL,
    LastName NVARCHAR(50) NOT NULL,
    Specialization NVARCHAR(100),
    Certification NVARCHAR(200),
    HireDate DATE DEFAULT GETDATE(),
    HourlyRate DECIMAL(10,2),
    CONSTRAINT FK_Trainer_Users FOREIGN KEY (UserID) REFERENCES Users(UserID)
);
GO

-- Create MembershipTier table
CREATE TABLE MembershipTier (
    TierID INT IDENTITY(1,1) PRIMARY KEY,
    TierName NVARCHAR(50) NOT NULL UNIQUE,
    MonthlyFee DECIMAL(10,2) NOT NULL,
    DurationMonths INT NOT NULL,
    Benefits NVARCHAR(500),
    MaxSessionsPerMonth INT DEFAULT 0
);
GO

-- Create Membership table
CREATE TABLE Membership (
    MembershipID INT IDENTITY(1,1) PRIMARY KEY,
    MemberID INT NOT NULL,
    TierID INT NOT NULL,
    StartDate DATE NOT NULL,
    EndDate DATE NOT NULL,
    Status NVARCHAR(20) NOT NULL DEFAULT 'Active' CHECK (Status IN ('Active', 'Expired', 'Cancelled')),
    AutoRenew BIT DEFAULT 0,
    CONSTRAINT FK_Membership_Member FOREIGN KEY (MemberID) REFERENCES Member(MemberID),
    CONSTRAINT FK_Membership_Tier FOREIGN KEY (TierID) REFERENCES MembershipTier(TierID)
);
GO

-- Create Equipment table
CREATE TABLE Equipment (
    EquipmentID INT IDENTITY(1,1) PRIMARY KEY,
    Name NVARCHAR(100) NOT NULL,
    Type NVARCHAR(50) NOT NULL,
    Status NVARCHAR(20) NOT NULL DEFAULT 'Available' CHECK (Status IN ('Available', 'InUse', 'Maintenance', 'OutOfOrder')),
    Location NVARCHAR(50),
    PurchaseDate DATE,
    LastMaintenanceDate DATE,
    MaintenanceIntervalMonths INT DEFAULT 3,
    UsageCount INT DEFAULT 0
);
GO

-- Create Exercise table
CREATE TABLE Exercise (
    ExerciseID INT IDENTITY(1,1) PRIMARY KEY,
    Name NVARCHAR(100) NOT NULL,
    Description NVARCHAR(500),
    MuscleGroup NVARCHAR(100),
    EquipmentRequired NVARCHAR(100),
    DifficultyLevel NVARCHAR(20) NOT NULL CHECK (DifficultyLevel IN ('Beginner', 'Intermediate', 'Advanced')),
    Instructions NVARCHAR(1000)
);
GO

-- Create WorkoutPlan table
CREATE TABLE WorkoutPlan (
    PlanID INT IDENTITY(1,1) PRIMARY KEY,
    MemberID INT NOT NULL,
    TrainerID INT NOT NULL,
    PlanName NVARCHAR(100) NOT NULL,
    Description NVARCHAR(500),
    CreatedDate DATE DEFAULT GETDATE(),
    DurationWeeks INT,
    Difficulty NVARCHAR(20) CHECK (Difficulty IN ('Beginner', 'Intermediate', 'Advanced')),
    CONSTRAINT FK_WorkoutPlan_Member FOREIGN KEY (MemberID) REFERENCES Member(MemberID),
    CONSTRAINT FK_WorkoutPlan_Trainer FOREIGN KEY (TrainerID) REFERENCES Trainer(TrainerID)
);
GO

-- Create ExerciseInPlan table (junction table)
CREATE TABLE ExerciseInPlan (
    PlanExerciseID INT IDENTITY(1,1) PRIMARY KEY,
    PlanID INT NOT NULL,
    ExerciseID INT NOT NULL,
    Sets INT NOT NULL,
    Reps INT NOT NULL,
    Weight DECIMAL(10,2),
    RestTimeSeconds INT DEFAULT 60,
    DayOfWeek NVARCHAR(20),
    OrderIndex INT NOT NULL,
    CONSTRAINT FK_ExerciseInPlan_Plan FOREIGN KEY (PlanID) REFERENCES WorkoutPlan(PlanID),
    CONSTRAINT FK_ExerciseInPlan_Exercise FOREIGN KEY (ExerciseID) REFERENCES Exercise(ExerciseID)
);
GO

-- Create Booking table
CREATE TABLE Booking (
    BookingID INT IDENTITY(1,1) PRIMARY KEY,
    MemberID INT NOT NULL,
    TrainerID INT NULL,
    EquipmentID INT NULL,
    BookingType NVARCHAR(20) NOT NULL CHECK (BookingType IN ('TrainingSession', 'EquipmentReservation')),
    StartDateTime DATETIME NOT NULL,
    EndDateTime DATETIME NOT NULL,
    Status NVARCHAR(20) NOT NULL DEFAULT 'Scheduled' CHECK (Status IN ('Scheduled', 'Completed', 'Cancelled', 'NoShow')),
    Notes NVARCHAR(500),
    CONSTRAINT FK_Booking_Member FOREIGN KEY (MemberID) REFERENCES Member(MemberID),
    CONSTRAINT FK_Booking_Trainer FOREIGN KEY (TrainerID) REFERENCES Trainer(TrainerID),
    CONSTRAINT FK_Booking_Equipment FOREIGN KEY (EquipmentID) REFERENCES Equipment(EquipmentID)
);
GO

-- Create EquipmentUsage table
CREATE TABLE EquipmentUsage (
    UsageID INT IDENTITY(1,1) PRIMARY KEY,
    EquipmentID INT NOT NULL,
    MemberID INT NOT NULL,
    UsageDate DATETIME DEFAULT GETDATE(),
    DurationMinutes INT,
    CONSTRAINT FK_EquipmentUsage_Equipment FOREIGN KEY (EquipmentID) REFERENCES Equipment(EquipmentID),
    CONSTRAINT FK_EquipmentUsage_Member FOREIGN KEY (MemberID) REFERENCES Member(MemberID)
);
GO

-- Create MaintenanceAlert table
CREATE TABLE MaintenanceAlert (
    AlertID INT IDENTITY(1,1) PRIMARY KEY,
    EquipmentID INT NOT NULL,
    AlertType NVARCHAR(50) NOT NULL CHECK (AlertType IN ('Scheduled', 'UsageBased', 'Emergency')),
    Message NVARCHAR(500) NOT NULL,
    AlertDate DATETIME DEFAULT GETDATE(),
    Status NVARCHAR(20) NOT NULL DEFAULT 'Open' CHECK (Status IN ('Open', 'InProgress', 'Resolved')),
    Priority NVARCHAR(20) NOT NULL DEFAULT 'Medium' CHECK (Priority IN ('Low', 'Medium', 'High', 'Critical')),
    CONSTRAINT FK_MaintenanceAlert_Equipment FOREIGN KEY (EquipmentID) REFERENCES Equipment(EquipmentID)
);
GO

-- Create Payment table
CREATE TABLE Payment (
    PaymentID INT IDENTITY(1,1) PRIMARY KEY,
    MemberID INT NOT NULL,
    Amount DECIMAL(10,2) NOT NULL,
    PaymentDate DATETIME DEFAULT GETDATE(),
    PaymentMethod NVARCHAR(20) NOT NULL CHECK (PaymentMethod IN ('CreditCard', 'DebitCard', 'Cash', 'BankTransfer')),
    PaymentStatus NVARCHAR(20) NOT NULL DEFAULT 'Pending' CHECK (PaymentStatus IN ('Pending', 'Completed', 'Failed', 'Refunded')),
    TransactionID NVARCHAR(50) UNIQUE,
    Description NVARCHAR(200),
    CONSTRAINT FK_Payment_Member FOREIGN KEY (MemberID) REFERENCES Member(MemberID)
);
GO

-- Create Invoice table
CREATE TABLE Invoice (
    InvoiceID INT IDENTITY(1,1) PRIMARY KEY,
    MemberID INT NOT NULL,
    InvoiceDate DATE DEFAULT GETDATE(),
    DueDate DATE,
    TotalAmount DECIMAL(10,2) NOT NULL,
    Status NVARCHAR(20) NOT NULL DEFAULT 'Unpaid' CHECK (Status IN ('Unpaid', 'Paid', 'Overdue', 'Cancelled')),
    Description NVARCHAR(200),
    PaymentID INT NULL,
    CONSTRAINT FK_Invoice_Member FOREIGN KEY (MemberID) REFERENCES Member(MemberID),
    CONSTRAINT FK_Invoice_Payment FOREIGN KEY (PaymentID) REFERENCES Payment(PaymentID)
);
GO

-- Create ProgressRecord table
CREATE TABLE ProgressRecord (
    ProgressID INT IDENTITY(1,1) PRIMARY KEY,
    MemberID INT NOT NULL,
    RecordDate DATE DEFAULT GETDATE(),
    Weight DECIMAL(5,2),
    BodyFatPercentage DECIMAL(5,2),
    MuscleMass DECIMAL(5,2),
    Measurements NVARCHAR(200),
    Notes NVARCHAR(500),
    CONSTRAINT FK_ProgressRecord_Member FOREIGN KEY (MemberID) REFERENCES Member(MemberID)
);
GO

-- Insert sample data for Membership Tiers
INSERT INTO MembershipTier (TierName, MonthlyFee, DurationMonths, Benefits, MaxSessionsPerMonth) VALUES
('Basic', 29.99, 1, 'Access to gym equipment during regular hours', 0),
('Premium', 59.99, 1, 'All Basic benefits + 2 personal training sessions/month', 2),
('Elite', 99.99, 1, 'All Premium benefits + unlimited personal training + priority booking', 10);
GO

-- Insert sample users
INSERT INTO Users (Username, Email, PasswordHash, Role, IsActive) VALUES
('admin', 'admin@muscleforge.com', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8', 'Admin', 1),
('john_trainer', 'john@muscleforge.com', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8', 'Trainer', 1),
('mike_member', 'mike@muscleforge.com', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8', 'Member', 1);
GO

-- Insert sample member
INSERT INTO Member (UserID, FirstName, LastName, DateOfBirth, Address, EmergencyContact, JoinDate) VALUES
(3, 'Mike', 'Johnson', '1990-05-15', '123 Main St, City, State 12345', '555-0123', '2024-01-15');
GO

-- Insert sample trainer
INSERT INTO Trainer (UserID, FirstName, LastName, Specialization, Certification, HireDate, HourlyRate) VALUES
(2, 'John', 'Smith', 'Strength Training', 'NASM-CPT', '2023-06-01', 50.00);
GO

-- Insert sample equipment
INSERT INTO Equipment (Name, Type, Status, Location, PurchaseDate, LastMaintenanceDate, MaintenanceIntervalMonths, UsageCount) VALUES
('Treadmill 1', 'Cardio', 'Available', 'Cardio Area', '2023-01-01', '2023-12-01', 3, 150),
('Bench Press 1', 'Strength', 'Available', 'Weight Area', '2023-01-01', '2023-12-01', 3, 200),
('Dumbbell Set', 'Strength', 'Available', 'Weight Area', '2023-01-01', '2023-12-01', 3, 300),
('Elliptical 1', 'Cardio', 'Available', 'Cardio Area', '2023-01-01', '2023-12-01', 3, 120),
('Squat Rack 1', 'Strength', 'Available', 'Weight Area', '2023-01-01', '2023-12-01', 3, 180);
GO

-- Insert sample exercises
INSERT INTO Exercise (Name, Description, MuscleGroup, EquipmentRequired, DifficultyLevel, Instructions) VALUES
('Bench Press', 'Compound chest exercise', 'Chest', 'Bench Press', 'Intermediate', 'Lie on bench, lower bar to chest, press up'),
('Squat', 'Compound leg exercise', 'Legs', 'Squat Rack', 'Intermediate', 'Place bar on shoulders, squat to parallel, stand up'),
('Deadlift', 'Full body compound exercise', 'Back', 'Barbell', 'Advanced', 'Bend knees, grip bar, lift to standing position'),
('Treadmill Run', 'Cardio exercise', 'Cardio', 'Treadmill', 'Beginner', 'Run at comfortable pace for specified duration'),
('Dumbbell Curl', 'Isolation arm exercise', 'Arms', 'Dumbbells', 'Beginner', 'Curl dumbbells from sides to shoulders');
GO

-- Insert sample membership
INSERT INTO Membership (MemberID, TierID, StartDate, EndDate, Status, AutoRenew) VALUES
(1, 2, '2024-01-15', '2024-12-31', 'Active', 1);
GO

-- Insert sample workout plan
INSERT INTO WorkoutPlan (MemberID, TrainerID, PlanName, Description, CreatedDate, DurationWeeks, Difficulty) VALUES
(1, 1, 'Beginner Strength Program', 'Basic strength training for beginners', '2024-02-01', 8, 'Beginner');
GO

-- Insert sample exercises in plan
INSERT INTO ExerciseInPlan (PlanID, ExerciseID, Sets, Reps, Weight, RestTimeSeconds, DayOfWeek, OrderIndex) VALUES
(1, 1, 3, 10, 135.00, 90, 'Monday', 1),
(1, 2, 3, 8, 185.00, 120, 'Monday', 2),
(1, 5, 3, 12, 25.00, 60, 'Monday', 3);
GO

-- Insert sample bookings
INSERT INTO Booking (MemberID, TrainerID, EquipmentID, BookingType, StartDateTime, EndDateTime, Status, Notes) VALUES
(1, 1, NULL, 'TrainingSession', '2024-04-22 10:00:00', '2024-04-22 11:00:00', 'Scheduled', 'Initial consultation'),
(1, NULL, 1, 'EquipmentReservation', '2024-04-21 14:00:00', '2024-04-21 14:30:00', 'Completed', 'Cardio session');
GO

-- Insert sample payments
INSERT INTO Payment (MemberID, Amount, PaymentDate, PaymentMethod, PaymentStatus, TransactionID, Description) VALUES
(1, 59.99, '2024-01-15 09:00:00', 'CreditCard', 'Completed', 'TXN12345678', 'Premium membership fee');
GO

-- Insert sample invoices
INSERT INTO Invoice (MemberID, InvoiceDate, DueDate, TotalAmount, Status, Description, PaymentID) VALUES
(1, '2024-01-15', '2024-02-15', 59.99, 'Paid', 'Premium membership - January', 1);
GO

-- Insert sample progress records
INSERT INTO ProgressRecord (MemberID, RecordDate, Weight, BodyFatPercentage, MuscleMass, Measurements, Notes) VALUES
(1, '2024-01-15', 180.5, 18.5, 145.2, 'Chest: 40, Waist: 32, Arms: 14', 'Starting measurements'),
(1, '2024-02-15', 178.2, 17.8, 146.8, 'Chest: 41, Waist: 31, Arms: 14.5', 'Good progress this month');
GO

-- Insert sample maintenance alerts
INSERT INTO MaintenanceAlert (EquipmentID, AlertType, Message, AlertDate, Status, Priority) VALUES
(1, 'Scheduled', 'Routine maintenance check required', '2024-04-20 09:00:00', 'Open', 'Medium'),
(2, 'UsageBased', 'High usage detected - inspection recommended', '2024-04-19 14:30:00', 'Open', 'Low');
GO

-- Insert sample equipment usage
INSERT INTO EquipmentUsage (EquipmentID, MemberID, UsageDate, DurationMinutes) VALUES
(1, 1, '2024-04-21 14:00:00', 30),
(2, 1, '2024-04-22 10:00:00', 60);
GO

-- Create indexes for better performance
CREATE INDEX IX_Users_Username ON Users(Username);
CREATE INDEX IX_Users_Email ON Users(Email);
CREATE INDEX IX_Member_UserID ON Member(UserID);
CREATE INDEX IX_Trainer_UserID ON Trainer(UserID);
CREATE INDEX IX_Membership_MemberID ON Membership(MemberID);
CREATE INDEX IX_Membership_Status ON Membership(Status);
CREATE INDEX IX_Equipment_Status ON Equipment(Status);
CREATE INDEX IX_Booking_MemberID ON Booking(MemberID);
CREATE INDEX IX_Booking_TrainerID ON Booking(TrainerID);
CREATE INDEX IX_Booking_EquipmentID ON Booking(EquipmentID);
CREATE INDEX IX_Booking_Status ON Booking(Status);
CREATE INDEX IX_Booking_StartDateTime ON Booking(StartDateTime);
CREATE INDEX IX_Payment_MemberID ON Payment(MemberID);
CREATE INDEX IX_Payment_Status ON Payment(PaymentStatus);
CREATE INDEX IX_Invoice_MemberID ON Invoice(MemberID);
CREATE INDEX IX_Invoice_Status ON Invoice(Status);
CREATE INDEX IX_ProgressRecord_MemberID ON ProgressRecord(MemberID);
CREATE INDEX IX_ProgressRecord_RecordDate ON ProgressRecord(RecordDate);
CREATE INDEX IX_MaintenanceAlert_EquipmentID ON MaintenanceAlert(EquipmentID);
CREATE INDEX IX_MaintenanceAlert_Status ON MaintenanceAlert(Status);
CREATE INDEX IX_EquipmentUsage_EquipmentID ON EquipmentUsage(EquipmentID);
CREATE INDEX IX_EquipmentUsage_MemberID ON EquipmentUsage(MemberID);
CREATE INDEX IX_WorkoutPlan_MemberID ON WorkoutPlan(MemberID);
CREATE INDEX IX_WorkoutPlan_TrainerID ON WorkoutPlan(TrainerID);
GO

-- Create stored procedures for common operations
CREATE PROCEDURE sp_GetMemberBookings
    @MemberID INT
AS
BEGIN
    SELECT b.*, 
           CASE WHEN b.TrainerID IS NOT NULL THEN t.FirstName + ' ' + t.LastName ELSE NULL END AS TrainerName,
           CASE WHEN b.EquipmentID IS NOT NULL THEN e.Name ELSE NULL END AS EquipmentName
    FROM Booking b
    LEFT JOIN Trainer t ON b.TrainerID = t.TrainerID
    LEFT JOIN Equipment e ON b.EquipmentID = e.EquipmentID
    WHERE b.MemberID = @MemberID
    ORDER BY b.StartDateTime DESC;
END
GO

CREATE PROCEDURE sp_GetAvailableEquipment
    @CheckDateTime DATETIME
AS
BEGIN
    SELECT e.*
    FROM Equipment e
    WHERE e.Status = 'Available'
    AND e.EquipmentID NOT IN (
        SELECT DISTINCT EquipmentID
        FROM Booking
        WHERE EquipmentID IS NOT NULL
        AND Status = 'Scheduled'
        AND (
            (StartDateTime <= @CheckDateTime AND EndDateTime > @CheckDateTime)
        )
    )
    ORDER BY e.Name;
END
GO

CREATE PROCEDURE sp_GetTrainerAvailability
    @CheckDateTime DATETIME
AS
BEGIN
    SELECT t.*
    FROM Trainer t
    WHERE t.TrainerID NOT IN (
        SELECT DISTINCT TrainerID
        FROM Booking
        WHERE TrainerID IS NOT NULL
        AND Status = 'Scheduled'
        AND (
            (StartDateTime <= @CheckDateTime AND EndDateTime > @CheckDateTime)
        )
    )
    ORDER BY t.FirstName, t.LastName;
END
GO

PRINT 'MuscleForge database initialized successfully!';
PRINT 'Database contains 15 tables with sample data for testing.';
PRINT 'Sample login credentials:';
PRINT '  Admin: admin / password';
PRINT '  Trainer: john_trainer / password';
PRINT '  Member: mike_member / password';
GO
