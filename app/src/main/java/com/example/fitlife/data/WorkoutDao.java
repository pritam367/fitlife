package com.example.fitlife.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.fitlife.model.Workout;
import java.util.List;

@Dao
public interface WorkoutDao {
    @Insert
    void insert(Workout workout);

    @Update
    void update(Workout workout);

    @Delete
    void delete(Workout workout);

    @Query("DELETE FROM workouts WHERE id = :workoutId")
    void deleteById(int workoutId);

    @Query("SELECT * FROM workouts WHERE user_id = :userId ORDER BY title ASC")
    LiveData<List<Workout>> getWorkoutsByUserId(int userId);

    @Query("SELECT * FROM workouts WHERE id = :workoutId")
    LiveData<Workout> getWorkoutById(int workoutId);

    @Query("UPDATE workouts SET is_completed = :isCompleted WHERE id = :workoutId")
    void updateCompletedStatus(int workoutId, boolean isCompleted);
}