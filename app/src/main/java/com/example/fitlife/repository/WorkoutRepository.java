package com.example.fitlife.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.fitlife.data.AppDatabase;
import com.example.fitlife.data.WorkoutDao;
import com.example.fitlife.model.Workout;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WorkoutRepository {
    private WorkoutDao workoutDao;
    private LiveData<List<Workout>> allWorkouts; // Optional, for backward compatibility
    private ExecutorService executorService;

    public WorkoutRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        workoutDao = database.workoutDao();
        // Default to user -1 or just handle specific user queries
        allWorkouts = workoutDao.getWorkoutsByUserId(-1);
        executorService = Executors.newSingleThreadExecutor();
    }

    // --- THIS IS THE MISSING METHOD ---
    public LiveData<List<Workout>> getWorkoutsByUserId(int userId) {
        return workoutDao.getWorkoutsByUserId(userId);
    }
    // ----------------------------------

    public LiveData<Workout> getWorkoutById(int workoutId) {
        return workoutDao.getWorkoutById(workoutId);
    }

    public void insert(Workout workout) {
        executorService.execute(() -> workoutDao.insert(workout));
    }

    public void update(Workout workout) {
        executorService.execute(() -> workoutDao.update(workout));
    }

    public void delete(Workout workout) {
        executorService.execute(() -> workoutDao.delete(workout));
    }

    // For backward compatibility if you used this before
    public LiveData<List<Workout>> getAllWorkouts() {
        return allWorkouts;
    }
}