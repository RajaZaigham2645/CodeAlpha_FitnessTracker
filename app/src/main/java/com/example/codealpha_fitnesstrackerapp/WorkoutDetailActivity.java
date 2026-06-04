package com.example.codealpha_fitnesstrackerapp;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class WorkoutDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_workout_detail);

        View mainView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        TextView tvType = findViewById(R.id.tvDetailType);
        TextView tvDate = findViewById(R.id.tvDetailDate);
        TextView tvDuration = findViewById(R.id.tvDetailDuration);
        TextView tvCalories = findViewById(R.id.tvDetailCalories);
        TextView tvSteps = findViewById(R.id.tvDetailSteps);
        TextView tvNotes = findViewById(R.id.tvDetailNotes);

        String type = getIntent().getStringExtra("type");
        String date = getIntent().getStringExtra("date");
        int duration = getIntent().getIntExtra("duration", 0);
        int calories = getIntent().getIntExtra("calories", 0);
        int steps = getIntent().getIntExtra("steps", 0);
        String notes = getIntent().getStringExtra("notes");

        if (type != null) tvType.setText(type.toUpperCase());
        tvDate.setText(date);
        tvDuration.setText(duration + "m");
        tvCalories.setText(calories + "cal");
        tvSteps.setText(String.valueOf(steps));
        if (notes != null && !notes.isEmpty()) {
            tvNotes.setText(notes);
        } else {
            tvNotes.setText("No notes available.");
        }
    }
}
