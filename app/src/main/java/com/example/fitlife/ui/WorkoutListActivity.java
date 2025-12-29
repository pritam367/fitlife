package com.example.fitlife.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitlife.R;
import com.example.fitlife.adapter.WorkoutAdapter;
import com.example.fitlife.model.Workout;
import com.example.fitlife.utils.SessionManager;
import com.example.fitlife.viewmodel.WorkoutViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class WorkoutListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private WorkoutAdapter adapter;
    private TextView tvEmpty;
    private WorkoutViewModel workoutViewModel;
    private List<Workout> workoutList = new ArrayList<>();
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout_list);

        // Setup toolbar
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("My Workouts");
        }

        recyclerView = findViewById(R.id.recyclerViewWorkouts);
        tvEmpty = findViewById(R.id.tvEmpty);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        // 1. Initialize SessionManager
        sessionManager = new SessionManager(this);
        int userId = sessionManager.getUserId();

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new WorkoutAdapter(workoutList);
        recyclerView.setAdapter(adapter);

        workoutViewModel = new ViewModelProvider(this).get(WorkoutViewModel.class);

        // 2. CRITICAL FIX: Use 'getWorkoutsByUserId' instead of 'getUserWorkouts'
        workoutViewModel.getWorkoutsByUserId(userId).observe(this, workouts -> {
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

        setupAdapterListener();

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(WorkoutListActivity.this, CreateWorkoutActivity.class);
            startActivity(intent);
        });
    }

    private void setupAdapterListener() {
        adapter.setOnItemClickListener(new WorkoutAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(View view, int position) {
                showWorkoutOptions(view, position);
            }

            @Override
            public void onCheckboxChanged(int position, boolean isChecked) {
                Workout workout = workoutList.get(position);
                workout.setCompleted(isChecked);
                workoutViewModel.update(workout);
            }
        });
    }

    private void showWorkoutOptions(View view, int position) {
        Workout workout = workoutList.get(position);
        PopupMenu popup = new PopupMenu(this, view);
        popup.getMenuInflater().inflate(R.menu.menu_workout_options, popup.getMenu());

        if (workout.isCompleted()) {
            popup.getMenu().findItem(R.id.action_mark_completed).setTitle("Mark as Incomplete");
        }

        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_edit) {
                Intent intent = new Intent(WorkoutListActivity.this, CreateWorkoutActivity.class);
                intent.putExtra("workout_id", workout.getId());
                startActivity(intent);
                return true;
            } else if (itemId == R.id.action_delete) {
                showDeleteDialog(workout);
                return true;
            } else if (itemId == R.id.action_mark_completed) {
                workout.setCompleted(!workout.isCompleted());
                workoutViewModel.update(workout);
                return true;
            } else if (itemId == R.id.action_send_sms) {
                sendViaSMS(workout);
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void showDeleteDialog(Workout workout) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Workout")
                .setMessage("Are you sure?")
                .setPositiveButton("Delete", (dialog, which) -> workoutViewModel.delete(workout))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void sendViaSMS(Workout workout) {
        String workoutDetails = "FitLife Workout: " + workout.getTitle();
        if (workout.getLatitude() != 0.0) {
            workoutDetails += "\nLocation: http://maps.google.com/?q=" + workout.getLatitude() + "," + workout.getLongitude();
        }
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("smsto:"));
        intent.putExtra("sms_body", workoutDetails);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No SMS app found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}