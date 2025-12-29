package com.example.fitlife.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitlife.R;
import com.example.fitlife.adapter.WorkoutAdapter;
import com.example.fitlife.model.Workout;
import com.example.fitlife.ui.CreateWorkoutActivity;
import com.example.fitlife.utils.SessionManager;
import com.example.fitlife.viewmodel.WorkoutViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private WorkoutViewModel workoutViewModel;
    private WorkoutAdapter workoutAdapter;
    private TextView tvWelcome;
    private TextView tvNoRecent;
    private RecyclerView recyclerView;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        initViews(view);
        setupRecyclerView();
        setupViewModel(); // This will work now
        setupButtons(view);

        return view;
    }

    private void initViews(View view) {
        tvWelcome = view.findViewById(R.id.tvWelcome);
        recyclerView = view.findViewById(R.id.recyclerViewRecent);
        tvNoRecent = view.findViewById(R.id.tvNoRecent);

        sessionManager = new SessionManager(requireContext());
        String username = sessionManager.getUsername();
        if (username != null && !username.isEmpty()) {
            tvWelcome.setText("Welcome back, " + username + "!");
        } else {
            tvWelcome.setText("Welcome to FitLife!");
        }
    }

    private void setupButtons(View view) {
        Button btnStartWorkout = view.findViewById(R.id.btnStartWorkout);
        Button btnViewWorkouts = view.findViewById(R.id.btnViewWorkouts);

        // 1. Start Workout -> Go to Create Page
        btnStartWorkout.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), CreateWorkoutActivity.class));
        });

        // 2. View Workouts -> Switch Bottom Navigation to "Workouts" tab
        btnViewWorkouts.setOnClickListener(v -> {
            if (getActivity() != null) {
                BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                if (bottomNav != null) {
                    bottomNav.setSelectedItemId(R.id.nav_workout);
                }
            }
        });
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        // Initialize empty adapter
        workoutAdapter = new WorkoutAdapter(new ArrayList<>());

        // We set empty listeners here because the home screen is just a summary
        workoutAdapter.setOnItemClickListener(new WorkoutAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                // Optional: Navigate to detail view
            }
            @Override
            public void onCheckboxChanged(int position, boolean isChecked) {
                // Do nothing in recent view
            }
        });
        recyclerView.setAdapter(workoutAdapter);
    }

    private void setupViewModel() {
        // Initialize ViewModel
        workoutViewModel = new ViewModelProvider(this).get(WorkoutViewModel.class);

        // Get user ID
        int userId = sessionManager.getUserId();

        // Observe data
        workoutViewModel.getWorkoutsByUserId(userId).observe(getViewLifecycleOwner(), workouts -> {
            if (workouts != null && !workouts.isEmpty()) {
                // Filter for completed workouts only
                List<Workout> completedWorkouts = new ArrayList<>();
                for (Workout w : workouts) {
                    if (w.isCompleted()) {
                        completedWorkouts.add(w);
                    }
                }

                if (!completedWorkouts.isEmpty()) {
                    // Show latest 3 completed items
                    int size = Math.min(completedWorkouts.size(), 3);
                    workoutAdapter.setWorkouts(completedWorkouts.subList(0, size));

                    recyclerView.setVisibility(View.VISIBLE);
                    tvNoRecent.setVisibility(View.GONE);
                } else {
                    showEmptyState();
                }
            } else {
                showEmptyState();
            }
        });
    }

    private void showEmptyState() {
        recyclerView.setVisibility(View.GONE);
        tvNoRecent.setVisibility(View.VISIBLE);
    }
}