package com.example.fitlife.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.fitlife.R;
import com.example.fitlife.model.Workout;
import java.util.List;
import java.util.Locale;

public class WorkoutAdapter extends RecyclerView.Adapter<WorkoutAdapter.ViewHolder> {

    private List<Workout> workoutList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(View view, int position);
        void onCheckboxChanged(int position, boolean isChecked);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public WorkoutAdapter(List<Workout> workoutList) {
        this.workoutList = workoutList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_workout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Workout workout = workoutList.get(position);

        holder.tvTitle.setText(workout.getTitle());
        holder.tvSetsReps.setText(String.format(Locale.getDefault(), "%d sets × %d reps", workout.getSets(), workout.getReps()));
        holder.tvEquipment.setText(workout.getEquipment());

        // Checkbox Logic
        holder.cbCompleted.setOnCheckedChangeListener(null);
        holder.cbCompleted.setChecked(workout.isCompleted());
        holder.cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null && holder.getAdapterPosition() != RecyclerView.NO_POSITION) {
                listener.onCheckboxChanged(holder.getAdapterPosition(), isChecked);
            }
        });

        // Image Logic - Fixes Orange Tinting
        if (workout.getImageUri() != null && !workout.getImageUri().isEmpty()) {
            holder.ivWorkoutImage.setImageTintList(null); // Clear orange tint for real photos
            Glide.with(holder.itemView.getContext())
                    .load(workout.getImageUri())
                    .placeholder(R.drawable.ic_fitness)
                    .centerCrop()
                    .into(holder.ivWorkoutImage);
        } else {
            holder.ivWorkoutImage.setImageResource(R.drawable.ic_fitness);
            // Apply orange tint ONLY to the placeholder icon
            holder.ivWorkoutImage.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.orange_primary)));
        }

        // Location Logic - Fixes "Ghost Logo" and Crashes
        if (workout.getLocationName() != null && !workout.getLocationName().isEmpty() && !workout.getLocationName().equals("Unknown Location")) {
            holder.layoutLocation.setVisibility(View.VISIBLE);
            holder.tvLocationCoords.setText(workout.getLocationName());
        } else if (workout.getLatitude() != 0.0) {
            holder.layoutLocation.setVisibility(View.VISIBLE);
            holder.tvLocationCoords.setText(String.format(Locale.getDefault(), "%.4f, %.4f", workout.getLatitude(), workout.getLongitude()));
        } else {
            holder.layoutLocation.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null && holder.getAdapterPosition() != RecyclerView.NO_POSITION) {
                listener.onItemClick(v, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return workoutList != null ? workoutList.size() : 0;
    }

    public void setWorkouts(List<Workout> workouts) {
        this.workoutList = workouts;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbCompleted;
        ImageView ivWorkoutImage;
        TextView tvTitle, tvSetsReps, tvEquipment, tvLocationCoords;
        View layoutLocation;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cbCompleted = itemView.findViewById(R.id.cbCompleted);
            ivWorkoutImage = itemView.findViewById(R.id.ivWorkoutImage);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSetsReps = itemView.findViewById(R.id.tvSetsReps);
            tvEquipment = itemView.findViewById(R.id.tvEquipment);
            tvLocationCoords = itemView.findViewById(R.id.tvLocationCoords);
            layoutLocation = itemView.findViewById(R.id.layoutLocation);
        }
    }
}