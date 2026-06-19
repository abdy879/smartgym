package scratch;

import data.db.DatabaseConnection;
import java.sql.Connection;
import java.sql.Statement;

public class CreateTables {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {
            
            System.out.println("Creating ExerciseInPlan table...");
            stmt.execute("IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'ExerciseInPlan') " +
                "CREATE TABLE ExerciseInPlan (" +
                "PlanExerciseID INT PRIMARY KEY IDENTITY(1,1), " +
                "PlanID INT NOT NULL, " +
                "ExerciseID INT NOT NULL, " +
                "Sets INT NOT NULL, " +
                "Reps INT NOT NULL, " +
                "Weight DECIMAL(10,2), " +
                "RestTimeSeconds INT DEFAULT 60, " +
                "DayOfWeek VARCHAR(20), " +
                "OrderIndex INT DEFAULT 1, " +
                "FOREIGN KEY (PlanID) REFERENCES WorkoutPlan(PlanID) ON DELETE CASCADE, " +
                "FOREIGN KEY (ExerciseID) REFERENCES Exercise(ExerciseID) ON DELETE CASCADE" +
                ")");
            
            System.out.println("Creating Notification table...");
            stmt.execute("IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'Notification') " +
                "CREATE TABLE Notification (" +
                "NotificationID INT PRIMARY KEY IDENTITY(1,1), " +
                "UserID INT NOT NULL, " +
                "Message NVARCHAR(MAX) NOT NULL, " +
                "IsRead BIT DEFAULT 0, " +
                "CreatedAt DATETIME DEFAULT GETDATE(), " +
                "FOREIGN KEY (UserID) REFERENCES Users(UserID) ON DELETE CASCADE" +
                ")");
            
            System.out.println("Tables created successfully!");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
