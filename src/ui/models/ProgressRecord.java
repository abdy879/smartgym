package ui.models;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Record class for displaying progress records in TableView.
 * 
 * @author MuscleForge Team
 * @version 1.0
 */
public class ProgressRecord {
    private final StringProperty recordId;
    private final StringProperty date;
    private final StringProperty weight;
    private final StringProperty bodyFat;
    private final StringProperty muscle;
    private final StringProperty notes;
    private final int progressRecordId;
    
    public ProgressRecord(int progressRecordId, String date, String weight, 
                        String bodyFat, String muscle, String notes) {
        this.progressRecordId = progressRecordId;
        this.recordId = new SimpleStringProperty(String.valueOf(progressRecordId));
        this.date = new SimpleStringProperty(date);
        this.weight = new SimpleStringProperty(weight);
        this.bodyFat = new SimpleStringProperty(bodyFat);
        this.muscle = new SimpleStringProperty(muscle);
        this.notes = new SimpleStringProperty(notes);
    }
    
    public int getRecordId() {
        return progressRecordId;
    }
    
    public StringProperty recordIdProperty() {
        return recordId;
    }
    
    public StringProperty dateProperty() {
        return date;
    }
    
    public String getDate() {
        return date.get();
    }
    
    public StringProperty weightProperty() {
        return weight;
    }
    
    public String getWeight() {
        return weight.get();
    }
    
    public StringProperty bodyFatProperty() {
        return bodyFat;
    }
    
    public String getBodyFat() {
        return bodyFat.get();
    }
    
    public StringProperty muscleProperty() {
        return muscle;
    }
    
    public String getMuscle() {
        return muscle.get();
    }
    
    public StringProperty notesProperty() {
        return notes;
    }
    
    public String getNotes() {
        return notes.get();
    }
}
