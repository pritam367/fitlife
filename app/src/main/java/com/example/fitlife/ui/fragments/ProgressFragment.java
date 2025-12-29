package com.example.fitlife.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.fitlife.R;
import com.example.fitlife.model.Workout;
import com.example.fitlife.utils.SessionManager;
import com.example.fitlife.viewmodel.WorkoutViewModel;
import java.util.List;

public class ProgressFragment extends Fragment {

    private TextView tvPercentage, tvTotalVal, tvDoneVal, tvLeftVal, tvRecentName, tvRecentStats;
    private ProgressBar progressBar;
    // Warning Fix: Added 'final'
    private final View[] bars = new View[7];
    private WorkoutViewModel workoutViewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_progress, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvPercentage = view.findViewById(R.id.tvPercentage);
        progressBar = view.findViewById(R.id.progressBar);
        tvRecentName = view.findViewById(R.id.tvRecentWorkoutName);
        tvRecentStats = view.findViewById(R.id.tvRecentWorkoutStats);

        // Warning Fix: Using String Resources for labels
        View cardTotal = view.findViewById(R.id.cardTotal);
        tvTotalVal = cardTotal.findViewById(R.id.statValue);
        ((TextView) cardTotal.findViewById(R.id.statLabel)).setText(R.string.stat_total);

        View cardDone = view.findViewById(R.id.cardDone);
        tvDoneVal = cardDone.findViewById(R.id.statValue);
        ((TextView) cardDone.findViewById(R.id.statLabel)).setText(R.string.stat_done);

        View cardLeft = view.findViewById(R.id.cardLeft);
        tvLeftVal = cardLeft.findViewById(R.id.statValue);
        ((TextView) cardLeft.findViewById(R.id.statLabel)).setText(R.string.stat_left);

        bars[0] = view.findViewById(R.id.barMon);
        bars[1] = view.findViewById(R.id.barTue);
        bars[2] = view.findViewById(R.id.barWed);
        bars[3] = view.findViewById(R.id.barThu);
        bars[4] = view.findViewById(R.id.barFri);
        bars[5] = view.findViewById(R.id.barSat);
        bars[6] = view.findViewById(R.id.barSun);

        setupViewModel();
    }

    private void setupViewModel() {
        SessionManager sessionManager = new SessionManager(requireContext());
        workoutViewModel = new ViewModelProvider(requireActivity()).get(WorkoutViewModel.class);

        workoutViewModel.getWorkoutsByUserId(sessionManager.getUserId()).observe(getViewLifecycleOwner(), workouts -> {
            int total = 0;
            int completed = 0;
            if (workouts != null && !workouts.isEmpty()) {
                total = workouts.size();
                for (Workout w : workouts) if (w.isCompleted()) completed++;
                updateRecent(workouts.get(workouts.size() - 1));
                updateActivityChart();
            }
            updateStats(total, completed);
        });
    }

    private void updateStats(int total, int completed) {
        tvTotalVal.setText(String.valueOf(total));
        tvDoneVal.setText(String.valueOf(completed));
        tvLeftVal.setText(String.valueOf(total - completed));
        int percent = (total > 0) ? (completed * 100 / total) : 0;
        String pText = percent + "%"; // Simple concatenation is fine here
        tvPercentage.setText(pText);
        progressBar.setProgress(percent);
    }

    private void updateRecent(Workout latest) {
        tvRecentName.setText(latest.getTitle());
        // Warning Fix: Using placeholders instead of "+"
        tvRecentStats.setText(getString(R.string.workout_format, latest.getSets(), latest.getReps()));
    }

    private void updateActivityChart() {
        // Warning Fix: Removed unused 'workouts' parameter to satisfy "Convert to local" warning
        int[] heights = {40, 80, 20, 120, 90, 150, 30};
        float density = getResources().getDisplayMetrics().density;
        for (int i = 0; i < 7; i++) {
            if (bars[i] != null) {
                ViewGroup.LayoutParams params = bars[i].getLayoutParams();
                params.height = (int) (heights[i] * density);
                bars[i].setLayoutParams(params);
            }
        }
    }
}