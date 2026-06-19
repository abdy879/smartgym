-- MuscleForge Database Initialization Script
-- Create database
IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'MuscleForgeDB')
BEGIN
    CREATE DATABASE MuscleForgeDB;
END
GO

USE MuscleForgeDB;
GO

-- Drop existing tables if they exist (for clean reinitialization)
IF OBJECT_ID('dbo.Invoice', 'U') IS NOT NULL DROP TABLE dbo.Invoice;
IF OBJECT_ID('dbo.Payment', 'U') IS NOT NULL DROP TABLE dbo.Payment;
IF OBJECT_ID('dbo.ProgressRecord', 'U') IS NOT NULL DROP TABLE dbo.ProgressRecord;
IF OBJECT_ID('dbo.MaintenanceAlert', 'U') IS NOT NULL DROP TABLE dbo.MaintenanceAlert;
IF OBJECT_ID('dbo.EquipmentUsage', 'U') IS NOT NULL DROP TABLE dbo.EquipmentUsage;
IF OBJECT_ID('dbo.Booking', 'U') IS NOT NULL DROP TABLE dbo.Booking;
IF OBJECT_ID('dbo.ExerciseInPlan', 'U') IS NOT NULL DROP TABLE dbo.ExerciseInPlan;
IF OBJECT_ID('dbo.WorkoutPlan', 'U') IS NOT NULL DROP TABLE dbo.WorkoutPlan;
IF OBJECT_ID('dbo.Exercise', 'U') IS NOT NULL DROP TABLE dbo.Exercise;
IF OBJECT_ID('dbo.Equipment', 'U') IS NOT NULL DROP TABLE dbo.Equipment;
IF OBJECT_ID('dbo.Membership', 'U') IS NOT NULL DROP TABLE dbo.Membership;
IF OBJECT_ID('dbo.MembershipTier', 'U') IS NOT NULL DROP TABLE dbo.MembershipTier;
IF OBJECT_ID('dbo.Trainer', 'U') IS NOT NULL DROP TABLE dbo.Trainer;
IF OBJECT_ID('dbo.Member', 'U') IS NOT NULL DROP TABLE dbo.Member;
IF OBJECT_ID('dbo.Users', 'U') IS NOT NULL DROP TABLE dbo.Users;
GO

-- Create Users table (base table for all user types)
CREATE TABLE Users (
    UserID INT IDENTITY(1,1) PRIMARY KEY,
    Username NVARCHAR(50) UNIQUE NOT NULL,
    PasswordHash NVARCHAR(256) NOT NULL,
    Email NVARCHAR(100) UNIQUE NOT NULL,
    PhoneNumber NVARCHAR(20),
    Role NVARCHAR(20) NOT NULL CHECK (Role IN ('Admin', 'Trainer', 'Member')),
    CreatedAt DATETIME DEFAULT GETDATE(),
    IsActive BIT DEFAULT 1
);
GO

-- Create Member table
CREATE TABLE Member (
    MemberID INT IDENTITY(1,1) PRIMARY KEY,
    UserID INT UNIQUE NOT NULL,
    FirstName NVARCHAR(50) NOT NULL,
    LastName NVARCHAR(50) NOT NULL,
    DateOfBirth DATE NOT NULL,
    Address NVARCHAR(200),
    EmergencyContact NVARCHAR(100),
    JoinDate DATE DEFAULT GETDATE(),
    FOREIGN KEY (UserID) REFERENCES Users(UserID) ON DELETE CASCADE
);
GO

-- Create Trainer table
CREATE TABLE Trainer (
    TrainerID INT IDENTITY(1,1) PRIMARY KEY,
    UserID INT UNIQUE NOT NULL,
    FirstName NVARCHAR(50) NOT NULL,
    LastName NVARCHAR(50) NOT NULL,
    Specialization NVARCHAR(100),
    Certification NVARCHAR(100),
    HireDate DATE DEFAULT GETDATE(),
    HourlyRate DECIMAL(10,2),
    FOREIGN KEY (UserID) REFERENCES Users(UserID) ON DELETE CASCADE
);
GO

-- Create MembershipTier table
CREATE TABLE MembershipTier (
    TierID INT IDENTITY(1,1) PRIMARY KEY,
    TierName NVARCHAR(50) UNIQUE NOT NULL,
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
    Status NVARCHAR(20) NOT NULL CHECK (Status IN ('Active', 'Expired', 'Cancelled', 'Suspended')),
    AutoRenew BIT DEFAULT 0,
    FOREIGN KEY (MemberID) REFERENCES Member(MemberID) ON DELETE NO ACTION,
    FOREIGN KEY (TierID) REFERENCES MembershipTier(TierID)
);
GO

-- Create Equipment table
CREATE TABLE Equipment (
    EquipmentID INT IDENTITY(1,1) PRIMARY KEY,
    Name NVARCHAR(100) NOT NULL,
    Type NVARCHAR(50) NOT NULL,
    Status NVARCHAR(20) NOT NULL CHECK (Status IN ('Available', 'InUse', 'Maintenance', 'OutOfOrder')),
    Location NVARCHAR(100),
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
    DifficultyLevel NVARCHAR(20) CHECK (DifficultyLevel IN ('Beginner', 'Intermediate', 'Advanced')),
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
    FOREIGN KEY (MemberID) REFERENCES Member(MemberID) ON DELETE NO ACTION,
    FOREIGN KEY (TrainerID) REFERENCES Trainer(TrainerID) ON DELETE NO ACTION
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
    FOREIGN KEY (PlanID) REFERENCES WorkoutPlan(PlanID) ON DELETE CASCADE,
    FOREIGN KEY (ExerciseID) REFERENCES Exercise(ExerciseID) ON DELETE CASCADE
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
    Status NVARCHAR(20) NOT NULL CHECK (Status IN ('Scheduled', 'Completed', 'Cancelled', 'NoShow')),
    Notes NVARCHAR(500),
    FOREIGN KEY (MemberID) REFERENCES Member(MemberID) ON DELETE NO ACTION,
    FOREIGN KEY (TrainerID) REFERENCES Trainer(TrainerID) ON DELETE SET NULL,
    FOREIGN KEY (EquipmentID) REFERENCES Equipment(EquipmentID) ON DELETE SET NULL
);
GO

-- Create EquipmentUsage table
CREATE TABLE EquipmentUsage (
    UsageID INT IDENTITY(1,1) PRIMARY KEY,
    EquipmentID INT NOT NULL,
    MemberID INT NOT NULL,
    UsageDate DATETIME DEFAULT GETDATE(),
    DurationMinutes INT,
    FOREIGN KEY (EquipmentID) REFERENCES Equipment(EquipmentID) ON DELETE NO ACTION,
    FOREIGN KEY (MemberID) REFERENCES Member(MemberID) ON DELETE NO ACTION
);
GO

-- Create MaintenanceAlert table
CREATE TABLE MaintenanceAlert (
    AlertID INT IDENTITY(1,1) PRIMARY KEY,
    EquipmentID INT NOT NULL,
    AlertType NVARCHAR(50) NOT NULL CHECK (AlertType IN ('Scheduled', 'UsageBased', 'Emergency')),
    Message NVARCHAR(500) NOT NULL,
    AlertDate DATETIME DEFAULT GETDATE(),
    Status NVARCHAR(20) NOT NULL CHECK (Status IN ('Open', 'InProgress', 'Resolved')),
    Priority NVARCHAR(20) CHECK (Priority IN ('Low', 'Medium', 'High', 'Critical')),
    FOREIGN KEY (EquipmentID) REFERENCES Equipment(EquipmentID) ON DELETE CASCADE
);
GO

-- Create ProgressRecord table
CREATE TABLE ProgressRecord (
    RecordID INT IDENTITY(1,1) PRIMARY KEY,
    MemberID INT NOT NULL,
    RecordDate DATE DEFAULT GETDATE(),
    Weight DECIMAL(10,2),
    BodyFatPercentage DECIMAL(5,2),
    MuscleMass DECIMAL(10,2),
    Measurements NVARCHAR(200),
    Notes NVARCHAR(500),
    FOREIGN KEY (MemberID) REFERENCES Member(MemberID) ON DELETE CASCADE
);
GO

-- Create Payment table
CREATE TABLE Payment (
    PaymentID INT IDENTITY(1,1) PRIMARY KEY,
    MemberID INT NOT NULL,
    Amount DECIMAL(10,2) NOT NULL,
    PaymentDate DATETIME DEFAULT GETDATE(),
    PaymentMethod NVARCHAR(50) NOT NULL CHECK (PaymentMethod IN ('Cash', 'CreditCard', 'DebitCard', 'BankTransfer')),
    PaymentStatus NVARCHAR(20) NOT NULL CHECK (PaymentStatus IN ('Pending', 'Completed', 'Failed', 'Refunded')),
    TransactionID NVARCHAR(100),
    Description NVARCHAR(200),
    FOREIGN KEY (MemberID) REFERENCES Member(MemberID) ON DELETE CASCADE
);
GO

-- Create Invoice table
CREATE TABLE Invoice (
    InvoiceID INT IDENTITY(1,1) PRIMARY KEY,
    MemberID INT NOT NULL,
    InvoiceDate DATE DEFAULT GETDATE(),
    DueDate DATE NOT NULL,
    TotalAmount DECIMAL(10,2) NOT NULL,
    Status NVARCHAR(20) NOT NULL CHECK (Status IN ('Paid', 'Unpaid', 'Overdue', 'Cancelled')),
    Description NVARCHAR(500),
    PaymentID INT NULL,
    FOREIGN KEY (MemberID) REFERENCES Member(MemberID) ON DELETE NO ACTION,
    FOREIGN KEY (PaymentID) REFERENCES Payment(PaymentID) ON DELETE SET NULL
);
GO

-- Insert sample data for MembershipTiers
INSERT INTO MembershipTier (TierName, MonthlyFee, DurationMonths, Benefits, MaxSessionsPerMonth) VALUES
('Basic', 29.99, 1, 'Access to gym equipment during regular hours', 0),
('Premium', 59.99, 1, 'All Basic benefits + 2 personal training sessions/month', 2),
('Elite', 99.99, 1, 'All Premium benefits + unlimited training sessions + priority booking', 999);
GO

-- Insert sample users
INSERT INTO Users (Username, PasswordHash, Email, PhoneNumber, Role) VALUES
('admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'admin@muscleforge.com', '555-0101', 'Admin'),
('john_trainer', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd5a7e3e6b8b9e0e1e5', 'john@muscleforge.com', '555-0102', 'Trainer'),
('sarah_trainer', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd5a7e3e6b8b9e0e1e5', 'sarah@muscleforge.com', '555-0103', 'Trainer'),
('mike_member', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd5a7e3e6b8b9e0e1e5', 'mike@email.com', '555-0104', 'Member'),
('jane_member', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd5a7e3e6b8b9e0e1e5', 'jane@email.com', '555-0105', 'Member'),
('alex_member', '5e884898da28047151d0e56f8dc6292773603d0d6aabbdd5a7e3e6b8b9e0e1e5', 'alex@email.com', '555-0106', 'Member');
GO

-- Insert sample members
INSERT INTO Member (UserID, FirstName, LastName, DateOfBirth, Address, EmergencyContact) VALUES
(4, 'Mike', 'Johnson', '1990-05-15', '123 Main St, City, State 12345', '555-0199'),
(5, 'Jane', 'Smith', '1992-08-22', '456 Oak Ave, City, State 12346', '555-0198'),
(6, 'Alex', 'Brown', '1988-03-10', '789 Pine Rd, City, State 12347', '555-0197');
GO

-- Insert sample trainers
INSERT INTO Trainer (UserID, FirstName, LastName, Specialization, Certification, HireDate, HourlyRate) VALUES
(2, 'John', 'Doe', 'Strength Training', 'NASM-CPT', '2023-01-15', 50.00),
(3, 'Sarah', 'Wilson', 'Cardio & Fitness', 'ACE-CPT', '2023-02-01', 45.00);
GO

-- Insert sample memberships
INSERT INTO Membership (MemberID, TierID, StartDate, EndDate, Status, AutoRenew) VALUES
(1, 2, '2024-01-01', '2024-12-31', 'Active', 1),
(2, 1, '2024-03-15', '2024-04-15', 'Active', 0),
(3, 3, '2024-01-01', '2024-12-31', 'Active', 1);
GO

-- Insert sample equipment
INSERT INTO Equipment (Name, Type, Status, Location, PurchaseDate, LastMaintenanceDate, MaintenanceIntervalMonths, UsageCount) VALUES
('Treadmill 1', 'Cardio', 'Available', 'Cardio Area', '2023-01-01', '2024-01-01', 3, 150),
('Bench Press', 'Strength', 'Available', 'Weight Room', '2023-01-01', '2024-01-15', 3, 200),
('Squat Rack', 'Strength', 'Available', 'Weight Room', '2023-01-01', '2024-01-15', 3, 180),
('Dumbbell Set', 'Strength', 'Available', 'Weight Room', '2023-01-01', '2024-01-01', 3, 300),
('Elliptical 1', 'Cardio', 'Maintenance', 'Cardio Area', '2023-01-01', '2024-01-01', 3, 120);
GO

-- Insert sample exercises
INSERT INTO Exercise (Name, Description, MuscleGroup, EquipmentRequired, DifficultyLevel, Instructions) VALUES
('Bench Press', 'Classic chest exercise using barbell', 'Chest', 'Bench Press', 'Intermediate', 'Lie on bench, grip bar slightly wider than shoulder-width, lower to chest, press up'),
('Squat', 'Fundamental lower body exercise', 'Legs', 'Squat Rack', 'Beginner', 'Stand with feet shoulder-width apart, lower hips until thighs parallel to floor, return to standing'),
('Deadlift', 'Full body compound movement', 'Full Body', 'Barbell', 'Advanced', 'Bend at hips and knees, grip bar, lift by extending hips and knees'),
('Treadmill Run', 'Cardiovascular exercise', 'Cardio', 'Treadmill', 'Beginner', 'Walk or run on treadmill at comfortable pace'),
('Bicep Curl', 'Arm isolation exercise', 'Arms', 'Dumbbells', 'Beginner', 'Hold dumbbells with palms facing forward, curl up, lower slowly');
GO

-- Insert sample workout plans
INSERT INTO WorkoutPlan (MemberID, TrainerID, PlanName, Description, CreatedDate, DurationWeeks, Difficulty) VALUES
(1, 1, 'Strength Foundation', 'Basic strength training program for beginners', '2024-02-01', 8, 'Beginner'),
(2, 2, 'Fat Burner', 'Cardio-focused weight loss program', '2024-02-15', 12, 'Intermediate'),
(3, 1, 'Muscle Builder', 'Advanced hypertrophy program', '2024-03-01', 16, 'Advanced');
GO

-- Insert exercises into workout plans
INSERT INTO ExerciseInPlan (PlanID, ExerciseID, Sets, Reps, Weight, RestTimeSeconds, DayOfWeek, OrderIndex) VALUES
(1, 1, 3, 10, 135.00, 90, 'Monday', 1),
(1, 2, 3, 12, 95.00, 90, 'Monday', 2),
(1, 5, 3, 15, 20.00, 60, 'Monday', 3),
(2, 4, 1, 30, NULL, 0, 'Daily', 1),
(3, 1, 4, 8, 185.00, 120, 'Monday', 1),
(3, 2, 4, 6, 225.00, 120, 'Monday', 2),
(3, 3, 3, 5, 275.00, 180, 'Friday', 1);
GO

-- Insert sample bookings
INSERT INTO Booking (MemberID, TrainerID, EquipmentID, BookingType, StartDateTime, EndDateTime, Status, Notes) VALUES
(1, 1, NULL, 'TrainingSession', '2024-04-22 10:00:00', '2024-04-22 11:00:00', 'Scheduled', 'First training session'),
(2, NULL, 1, 'EquipmentReservation', '2024-04-22 14:00:00', '2024-04-22 14:30:00', 'Scheduled', 'Cardio workout'),
(3, 1, 2, 'TrainingSession', '2024-04-23 09:00:00', '2024-04-23 10:00:00', 'Scheduled', 'Strength training');
GO

-- Insert sample equipment usage
INSERT INTO EquipmentUsage (EquipmentID, MemberID, UsageDate, DurationMinutes) VALUES
(1, 1, '2024-04-20 10:00:00', 30),
(2, 1, '2024-04-20 10:30:00', 45),
(3, 2, '2024-04-21 15:00:00', 60);
GO

-- Insert sample maintenance alerts
INSERT INTO MaintenanceAlert (EquipmentID, AlertType, Message, AlertDate, Status, Priority) VALUES
(5, 'Scheduled', 'Monthly maintenance check required', '2024-04-21 09:00:00', 'Open', 'Medium'),
(2, 'UsageBased', 'High usage detected - inspection recommended', '2024-04-21 10:00:00', 'Open', 'Low');
GO

-- Insert sample progress records
INSERT INTO ProgressRecord (MemberID, RecordDate, Weight, BodyFatPercentage, MuscleMass, Measurements, Notes) VALUES
(1, '2024-04-01', 180.5, 18.5, 145.2, 'Chest: 40in, Waist: 34in', 'Good progress this month'),
(1, '2024-04-15', 179.8, 18.2, 146.1, 'Chest: 40.5in, Waist: 33.5in', 'Strength increasing'),
(2, '2024-04-01', 145.2, 25.3, 98.5, 'Chest: 36in, Waist: 28in', 'Starting weight loss journey'),
(2, '2024-04-15', 143.8, 24.8, 99.2, 'Chest: 36in, Waist: 27.5in', 'Good fat loss progress');
GO

-- Insert sample payments
INSERT INTO Payment (MemberID, Amount, PaymentDate, PaymentMethod, PaymentStatus, TransactionID, Description) VALUES
(1, 59.99, '2024-04-01 09:00:00', 'CreditCard', 'Completed', 'TXN001', 'Monthly membership fee'),
(2, 29.99, '2024-04-01 10:00:00', 'BankTransfer', 'Completed', 'TXN002', 'Monthly membership fee'),
(3, 99.99, '2024-04-01 11:00:00', 'CreditCard', 'Completed', 'TXN003', 'Monthly membership fee'),
(1, 50.00, '2024-04-20 14:00:00', 'CreditCard', 'Completed', 'TXN004', 'Personal training session');
GO

-- Insert sample invoices
INSERT INTO Invoice (MemberID, InvoiceDate, DueDate, TotalAmount, Status, Description, PaymentID) VALUES
(1, '2024-04-01', '2024-04-15', 59.99, 'Paid', 'April 2024 Premium Membership', 1),
(2, '2024-04-01', '2024-04-15', 29.99, 'Paid', 'April 2024 Basic Membership', 2),
(3, '2024-04-01', '2024-04-15', 99.99, 'Paid', 'April 2024 Elite Membership', 3),
(1, '2024-04-20', '2024-04-27', 50.00, 'Paid', 'Personal Training Session - John Doe', 4);
GO

-- Create indexes for better performance
CREATE INDEX IX_Booking_MemberID ON Booking(MemberID);
CREATE INDEX IX_Booking_TrainerID ON Booking(TrainerID);
CREATE INDEX IX_Booking_EquipmentID ON Booking(EquipmentID);
CREATE INDEX IX_Booking_StartDateTime ON Booking(StartDateTime);
CREATE INDEX IX_EquipmentUsage_EquipmentID ON EquipmentUsage(EquipmentID);
CREATE INDEX IX_EquipmentUsage_MemberID ON EquipmentUsage(MemberID);
CREATE INDEX IX_Membership_MemberID ON Membership(MemberID);
CREATE INDEX IX_Payment_MemberID ON Payment(MemberID);
CREATE INDEX IX_ProgressRecord_MemberID ON ProgressRecord(MemberID);
CREATE INDEX IX_WorkoutPlan_MemberID ON WorkoutPlan(MemberID);
CREATE INDEX IX_WorkoutPlan_TrainerID ON WorkoutPlan(TrainerID);
GO

PRINT 'MuscleForge database initialized successfully!';
