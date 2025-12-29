package com.example.fitlife.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.fitlife.model.Workout;
import com.example.fitlife.repository.WorkoutRepository;
import java.util.List;

public class WorkoutViewModel extends AndroidViewModel {

    private WorkoutRepository repository;
    private LiveData<List<Workout>> allWorkouts;

    public WorkoutViewModel(@NonNull Application application) {
        super(application);
        repository = new WorkoutRepository(application);
        allWorkouts = repository.getAllWorkouts();
    }

    // --- THIS IS THE FIX FOR THE RED ERROR ---
    public LiveData<List<Workout>> getWorkoutsByUserId(int userId) {
        return repository.getWorkoutsByUserId(userId);
    }
    // ----------------------------------------

    public LiveData<Workout> getWorkoutById(int id) {
        return repository.getWorkoutById(id);
    }

    public void insert(Workout workout) {
        repository.insert(workout);
    }

    public void update(Workout workout) {
        repository.update(workout);
    }

    public void delete(Workout workout) {
        repository.delete(workout);
    }

    public LiveData<List<Workout>> getUserWorkouts() {
        return allWorkouts;
    }
}