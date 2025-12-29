package com.example.fitlife.ui.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.fitlife.R;
import com.example.fitlife.adapter.WorkoutAdapter;
import com.example.fitlife.model.Workout;
import com.example.fitlife.ui.AllWorkoutsMapActivity;
import com.example.fitlife.ui.CreateWorkoutActivity;
import com.example.fitlife.utils.SessionManager; // Import this
import com.example.fitlife.viewmodel.WorkoutViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class WorkoutFragment extends Fragment {

    private RecyclerView recyclerView;
    private WorkoutAdapter adapter;
    private TextView tvEmpty;
    private WorkoutViewModel workoutViewModel;
    private List<Workout> workoutList = new ArrayList<>();
    private SessionManager sessionManager; // Add Session Manager

    public WorkoutFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_workout, container, false);

        initializeViews(view);
        setupViewModel();
        setupRecyclerView();

        return view;
    }

    private void initializeViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerViewWorkouts);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        FloatingActionButton fabAdd = view.findViewById(R.id.fabAdd);
        FloatingActionButton fabMap = view.findViewById(R.id.fabMap);

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CreateWorkoutActivity.class);
            startActivity(intent);
        });

        fabMap.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AllWorkoutsMapActivity.class);
            startActivity(intent);
        });
    }

    private void setupViewModel() {
        // 1. Initialize SessionManager
        sessionManager = new SessionManager(requireContext());
        int userId = sessionManager.getUserId();

        workoutViewModel = new ViewModelProvider(requireActivity()).get(WorkoutViewModel.class);

        // 2. FIX: Use getWorkoutsByUserId(userId) instead of getUserWorkouts()
        workoutViewModel.getWorkoutsByUserId(userId).observe(getViewLifecycleOwner(), workouts -> {
            if (workouts != null) {
                workoutList.clear();
                workoutList.addAll(workouts);
                adapter.notifyDataSetChanged();

                if (workoutList.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new WorkoutAdapter(workoutList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(new WorkoutAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                showWorkoutOptionsDialog(position);
            }

            @Override
            public void onCheckboxChanged(int position, boolean isChecked) {
                Workout workout = workoutList.get(position);
                workout.setCompleted(isChecked);
                workoutViewModel.update(workout);
            }
        });
    }

    private void showWorkoutOptionsDialog(int position) {
        Workout workout = workoutList.get(position);

        String[] options = {"Edit", "Delete",
                workout.isCompleted() ? "Mark as Incomplete" : "Mark as Completed",
                "Share via SMS"};

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(workout.getTitle())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // Edit
                            editWorkout(workout);
                            break;
                        case 1: // Delete
                            deleteWorkout(workout);
                            break;
                        case 2: // Toggle Complete
                            toggleCompleted(workout);
                            break;
                        case 3: // Send SMS
                            sendViaSMS(workout);
                            break;
                    }
                })
                .show();
    }

    private void editWorkout(Workout workout) {
        Intent intent = new Intent(getActivity(), CreateWorkoutActivity.class);
        intent.putExtra("workout_id", workout.getId());
        startActivity(intent);
    }

    private void deleteWorkout(Workout workout) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Workout")
                .setMessage("Are you sure you want to delete this workout?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    workoutViewModel.delete(workout);
                    Toast.makeText(requireContext(), "Workout deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void toggleCompleted(Workout workout) {
        workout.setCompleted(!workout.isCompleted());
        workoutViewModel.update(workout);
        String message = workout.isCompleted() ? "Marked as completed" : "Marked as incomplete";
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }

    private void sendViaSMS(Workout workout) {
        String workoutDetails = "FitLife Workout: " + workout.getTitle() + "\n" +
                "Sets: " + workout.getSets() + " | Reps: " + workout.getReps();

        if (workout.getLatitude() != 0.0) {
            workoutDetails += "\nLocation: http://maps.google.com/?q=" +
                    workout.getLatitude() + "," + workout.getLongitude();
        }

        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("smsto:"));
        intent.putExtra("sms_body", workoutDetails);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "No SMS app found", Toast.LENGTH_SHORT).show();
        }
    }
}