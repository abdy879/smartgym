import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main application class for MuscleForge Gym Management System.
 * Entry point for the JavaFX application.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class MainApp extends Application {
    
    private static final String APP_TITLE = "MuscleForge - Smart Gym Management System";
    private static final double APP_WIDTH = 1200;
    private static final double APP_HEIGHT = 800;
    
    /**
     * Main method - application entry point
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
    
    /**
     * Starts the JavaFX application
     * 
     * @param primaryStage the primary stage
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            // Load the login screen
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/fxml/LoginView.fxml"));
            Parent root = loader.load();
            
            // Set up the scene
            Scene scene = new Scene(root, APP_WIDTH, APP_HEIGHT);
            scene.getStylesheets().add(getClass().getResource("/ui/resources/styles.css").toExternalForm());
            
            // Configure and show the primary stage
            primaryStage.setTitle(APP_TITLE);
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            primaryStage.show();
            
        } catch (Exception e) {
            System.err.println("Error starting application: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
