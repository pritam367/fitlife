package com.example.fitlife.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "workouts")
public class Workout {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "sets")
    private int sets;

    @ColumnInfo(name = "reps")
    private int reps;

    @ColumnInfo(name = "equipment")
    private String equipment;

    @ColumnInfo(name = "instructions")
    private String instructions;

    @ColumnInfo(name = "image_uri")
    private String imageUri;

    @ColumnInfo(name = "user_id")
    private int userId;

    @ColumnInfo(name = "latitude")
    private double latitude;

    @ColumnInfo(name = "longitude")
    private double longitude;

    // This field stores the address string
    @ColumnInfo(name = "location_name")
    private String locationName;

    @ColumnInfo(name = "is_completed")
    private boolean isCompleted;

    public Workout(@NonNull String title, int sets, int reps, String equipment, String instructions,
                   String imageUri, int userId, double latitude, double longitude, String locationName) {
        this.title = title;
        this.sets = sets;
        this.reps = reps;
        this.equipment = equipment;
        this.instructions = instructions;
        this.imageUri = imageUri;
        this.userId = userId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.locationName = locationName;
        this.isCompleted = false;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @NonNull
    public String getTitle() { return title; }
    public void setTitle(@NonNull String title) { this.title = title; }

    public int getSets() { return sets; }
    public void setSets(int sets) { this.sets = sets; }

    public int getReps() { return reps; }
    public void setReps(int reps) { this.reps = reps; }

    public String getEquipment() { return equipment; }
    public void setEquipment(String equipment) { this.equipment = equipment; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { this.isCompleted = completed; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }
}