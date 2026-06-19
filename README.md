MuscleForge – Smart Gym Management System

1. Introduction

MuscleForge is a comprehensive gym management system developed using Java, JavaFX, and Microsoft SQL Server. The system is designed to automate and manage various gym operations, including membership registration, session booking, equipment reservation, workout planning, progress tracking, and payment processing.

The application follows a structured three-tier architecture, ensuring a clear separation between the user interface, business logic, and database layers. This design enhances maintainability, scalability, and performance. The system has been developed as a team project consisting of three contributors, each responsible for implementing specific use cases.

2. Implemented Use Cases

The system consists of nine core use cases distributed among three team members.

2.1 Student A
Register New Membership: Handles membership registration along with payment processing and tier selection.
Reserve Equipment: Allows users to reserve gym equipment with real-time availability and time-slot booking.
Process Fee Payment: Simulates payment processing through an integrated payment module.
2.2 Student B
Book Training Session: Enables booking sessions based on trainer availability while preventing scheduling conflicts.
Generate Maintenance Alert: Produces alerts based on equipment usage and maintenance requirements.
Access Membership Analytics: Provides analytical reports and visual insights regarding memberships.
2.3 Student C
Generate Workout Plan: Allows trainers to create customized workout plans for members.
View Member Progress: Displays member progress using visual charts and tracking tools.
Cancel Membership: Handles membership cancellation along with final billing and reason recording.
3. System Architecture
3.1 Architecture Style

The system is based on a three-tier layered architecture:

User Interface Layer: Implemented using JavaFX with FXML for layout design.
Business Logic Layer: Contains core application logic written in Java following object-oriented principles.
Database Layer: Uses Microsoft SQL Server with JDBC for data management.

This layered approach ensures modularity and simplifies system maintenance.

4. Design Patterns
4.1 GRASP Principles

The system applies several GRASP design principles:

Controller: Handles user interactions and coordinates between layers.
Information Expert: Responsibilities are assigned to classes with relevant data.
Creator: Object creation is assigned to classes closely related to them.
Low Coupling: Dependencies between components are minimized.
High Cohesion: Each class has a focused and well-defined purpose.
Protected Variation: Interfaces and abstractions are used to handle future changes.
4.2 GoF Design Patterns

The following Gang of Four patterns are implemented:

Factory Pattern: DAOFactory is used for creating data access objects.
Singleton Pattern: DatabaseConnection ensures a single shared connection instance.
Strategy Pattern: PaymentService supports multiple payment methods through interchangeable strategies.
5. Non-Functional Requirements

The system satisfies key non-functional requirements:

Performance: Equipment availability updates occur within two seconds.
Security: User passwords are stored using SHA-256 hashing.
Concurrency: Database-level locking prevents double booking of equipment and sessions.
6. Project Structure

The project is organized into a structured directory layout:

MuscleForge

src
MainApp.java
ui
controllers
fxml
resources
business
models
services
validators
data
dao
db
mssql
lib
sql
init_db.sql
README

This structure ensures clear separation of concerns across different layers.

7. System Requirements
7.1 Software Requirements
Java Development Kit version 17 or higher
JavaFX version 19 or 20
Microsoft SQL Server 2019 or later
Integrated Development Environment such as IntelliJ IDEA, Eclipse, or Visual Studio Code
7.2 Hardware Requirements
Minimum 4 GB RAM, recommended 8 GB
At least 500 MB of free storage
Multi-core processor
8. Database Configuration

The system uses Microsoft SQL Server for data storage. The database is initialized using a predefined script that creates all required tables and inserts sample data.

Default connection settings include the database URL, username, and password, which can be configured in the DatabaseConnection class.

Sample data includes predefined users, membership tiers, equipment, workout plans, and payment records to facilitate testing.

9. System Features by User Role
9.1 Administrator
Manage members and trainers
Monitor equipment and maintenance
Generate reports and analytics
View payment history
9.2 Trainer
Create and manage workout plans
Track client progress
Manage training schedules
Generate client reports
9.3 Member
Book training sessions
Reserve equipment
View progress and workout plans
Access payment history
Manage personal profile
10. Key Technical Features
10.1 Security
Implementation of password hashing using SHA-256
Role-based access control
Input validation and protection against SQL injection
10.2 Performance Optimization
Efficient database queries with indexing
Lazy loading of large datasets
Real-time availability checks
10.3 Concurrency Control
Database locks to prevent conflicts
Transaction management for data consistency
11. Troubleshooting

Common issues and solutions include:

Database connection errors can be resolved by verifying server status and credentials.
JavaFX issues require correct module configuration.
JDBC errors can be fixed by ensuring proper driver setup.
UI loading issues may occur due to incorrect file paths or missing annotations.
12. Development Guidelines
Follow standard Java naming conventions
Write clear and maintainable code
Use parameterized queries for database operations
Separate user interface logic from business logic
Provide proper error handling and user feedback
13. Future Enhancements

Possible improvements include:

Email notifications for bookings and payments
Advanced reporting with graphical visualization
Mobile application integration
Integration with fitness tracking devices
Automated backup and recovery systems
14. Conclusion

MuscleForge provides a complete and scalable solution for gym management by integrating modern software design principles with a robust database system. The use of layered architecture, design patterns, and optimized database interactions ensures efficiency, security, and maintainability. The system is well-suited for real-world deployment and can be further extended with additional features in the future.

RUN INSTRUCTIONS:
./run.bat