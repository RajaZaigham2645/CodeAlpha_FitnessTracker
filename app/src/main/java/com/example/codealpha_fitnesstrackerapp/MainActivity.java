package com.example.codealpha_fitnesstrackerapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    // Dashboard components
    private TextView tvDate, tvStepsValue, tvCaloriesValue, tvDurationValue;
    private ProgressBar stepsProgress, caloriesProgress, durationProgress;
    private CardView addWorkoutCard, viewProgressCard, resetDataCard;
    private FloatingActionButton fabAddWorkout;
    private LinearLayout recentWorkoutsLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        dbHelper = new DatabaseHelper(this);

        initializeViews();
        setupClickListeners();
        updateDashboard();
        displayRecentWorkouts();
    }

    private void initializeViews() {
        tvDate = findViewById(R.id.tvDate);
        tvStepsValue = findViewById(R.id.tvStepsValue);
        tvCaloriesValue = findViewById(R.id.tvCaloriesValue);
        tvDurationValue = findViewById(R.id.tvDurationValue);
        stepsProgress = findViewById(R.id.stepsProgress);
        caloriesProgress = findViewById(R.id.caloriesProgress);
        durationProgress = findViewById(R.id.durationProgress);
        addWorkoutCard = findViewById(R.id.addWorkoutCard);
        viewProgressCard = findViewById(R.id.viewProgressCard);
        resetDataCard = findViewById(R.id.resetDataCard);
        fabAddWorkout = findViewById(R.id.fab_add_workout);
        recentWorkoutsLayout = findViewById(R.id.recentWorkoutsLayout);

        // Set current date
        String currentDate = new SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()).format(new Date());
        if (tvDate != null) tvDate.setText(currentDate);
    }

    private void setupClickListeners() {
        if (addWorkoutCard != null) {
            addWorkoutCard.setOnClickListener(v -> showAddWorkoutDialog());
        }
        if (viewProgressCard != null) {
            viewProgressCard.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ProgressActivity.class);
                startActivity(intent);
            });
        }
        if (resetDataCard != null) {
            resetDataCard.setOnClickListener(v -> showResetConfirmationDialog());
        }
        if (fabAddWorkout != null) {
            fabAddWorkout.setOnClickListener(v -> showAddWorkoutDialog());
        }
    }

    private void updateDashboard() {
        int todaySteps = dbHelper.getTodayTotalSteps();
        int todayCalories = dbHelper.getTodayTotalCalories();
        int todayDuration = dbHelper.getTodayTotalDuration();

        // Set values using string resources
        if (tvStepsValue != null) tvStepsValue.setText(getString(R.string.steps_format, todaySteps));
        if (tvCaloriesValue != null) tvCaloriesValue.setText(getString(R.string.calories_format, todayCalories));
        if (tvDurationValue != null) tvDurationValue.setText(getString(R.string.duration_format, todayDuration));

        // Update progress bars (Daily goals: 10k steps, 2000 cal, 60 min)
        if (stepsProgress != null) stepsProgress.setProgress(Math.min(todaySteps, 10000));
        if (caloriesProgress != null) caloriesProgress.setProgress(Math.min(todayCalories, 2000));
        if (durationProgress != null) durationProgress.setProgress(Math.min(todayDuration, 60));
    }

    private void showAddWorkoutDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_workout, null);

        com.google.android.material.textfield.TextInputEditText etExerciseType = dialogView.findViewById(R.id.etExerciseType);
        com.google.android.material.textfield.TextInputEditText etDuration = dialogView.findViewById(R.id.etDuration);
        com.google.android.material.textfield.TextInputEditText etCalories = dialogView.findViewById(R.id.etCalories);
        com.google.android.material.textfield.TextInputEditText etSteps = dialogView.findViewById(R.id.etSteps);
        com.google.android.material.textfield.TextInputEditText etNotes = dialogView.findViewById(R.id.etNotes);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        // Using MaterialAlertDialogBuilder to ensure professional theme and fix style symbol errors
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                if (etExerciseType == null || etDuration == null || etCalories == null) return;
                if (etExerciseType.getText() == null || etDuration.getText() == null || etCalories.getText() == null) return;

                String exerciseType = etExerciseType.getText().toString().trim();
                String durationStr = etDuration.getText().toString().trim();
                String caloriesStr = etCalories.getText().toString().trim();
                String stepsStr = etSteps != null && etSteps.getText() != null ? etSteps.getText().toString().trim() : "";
                String notes = etNotes != null && etNotes.getText() != null ? etNotes.getText().toString().trim() : "";

                if (exerciseType.isEmpty() || durationStr.isEmpty() || caloriesStr.isEmpty()) {
                    Toast.makeText(MainActivity.this, getString(R.string.fill_required_fields), Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    int duration = Integer.parseInt(durationStr);
                    int calories = Integer.parseInt(caloriesStr);
                    int steps = stepsStr.isEmpty() ? 0 : Integer.parseInt(stepsStr);

                    boolean success = dbHelper.addWorkout(exerciseType, duration, calories, steps, notes);
                    if (success) {
                        Toast.makeText(MainActivity.this, getString(R.string.workout_added_success), Toast.LENGTH_SHORT).show();
                        updateDashboard();
                        displayRecentWorkouts();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(MainActivity.this, getString(R.string.workout_added_failed), Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(MainActivity.this, getString(R.string.invalid_number_format), Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }
        dialog.show();
    }

    private void showResetConfirmationDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("SYSTEM RESET")
                .setMessage("Delete all workout activities? This cannot be undone.")
                .setPositiveButton("RESET", (dialog, which) -> {
                    dbHelper.resetAllData();
                    updateDashboard();
                    displayRecentWorkouts();
                    Toast.makeText(this, "All activities cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void showDeleteConfirmationDialog(WorkoutModel workout) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("DELETE ACTIVITY")
                .setMessage("Remove this " + workout.getExerciseType() + " log?")
                .setPositiveButton("DELETE", (dialog, which) -> {
                    if (dbHelper.deleteWorkout(workout.getId())) {
                        updateDashboard();
                        displayRecentWorkouts();
                        Toast.makeText(this, "Log deleted", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void displayRecentWorkouts() {
        if (recentWorkoutsLayout == null) return;
        recentWorkoutsLayout.removeAllViews();
        ArrayList<WorkoutModel> workouts = dbHelper.getAllWorkouts();

        int count = 0;
        for (WorkoutModel workout : workouts) {
            if (count >= 3) break;

            View workoutView = getLayoutInflater().inflate(R.layout.list_item_workout, recentWorkoutsLayout, false);
            TextView tvExerciseType = workoutView.findViewById(R.id.tvExerciseType);
            TextView tvDetails = workoutView.findViewById(R.id.tvDetails);
            TextView tvWorkoutDate = workoutView.findViewById(R.id.tvWorkoutDate);

            if (tvExerciseType != null) tvExerciseType.setText(workout.getExerciseType());
            if (tvDetails != null) tvDetails.setText(getString(R.string.workout_details_format, workout.getDuration(), workout.getCalories(), workout.getSteps()));
            if (tvWorkoutDate != null) tvWorkoutDate.setText(workout.getDate());

            // Click to open details page
            workoutView.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, WorkoutDetailActivity.class);
                intent.putExtra("type", workout.getExerciseType());
                intent.putExtra("date", workout.getDate());
                intent.putExtra("duration", workout.getDuration());
                intent.putExtra("calories", workout.getCalories());
                intent.putExtra("steps", workout.getSteps());
                intent.putExtra("notes", workout.getNotes());
                startActivity(intent);
            });

            // Long click to delete individual activity
            workoutView.setOnLongClickListener(v -> {
                showDeleteConfirmationDialog(workout);
                return true;
            });

            recentWorkoutsLayout.addView(workoutView);
            count++;
        }

        if (workouts.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText(getString(R.string.no_workouts_logged));
            emptyText.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            emptyText.setTextColor(0xFF00FF41); // Professional Glow Green
            emptyText.setPadding(20, 50, 20, 50);
            recentWorkoutsLayout.addView(emptyText);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDashboard();
        displayRecentWorkouts();
    }
}
