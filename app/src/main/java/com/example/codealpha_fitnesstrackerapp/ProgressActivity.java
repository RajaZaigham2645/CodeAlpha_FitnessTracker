package com.example.codealpha_fitnesstrackerapp;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import java.util.ArrayList;
import java.util.HashMap;

public class ProgressActivity extends AppCompatActivity {

    private BarChart weeklyChart;
    private TextView tvWeeklyTotal, tvWeeklyAvg;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_progress);
        
        View mainView = findViewById(R.id.progress_layout);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        dbHelper = new DatabaseHelper(this);
        
        weeklyChart = findViewById(R.id.weeklyChart);
        tvWeeklyTotal = findViewById(R.id.tvWeeklyTotal);
        tvWeeklyAvg = findViewById(R.id.tvWeeklyAvg);
        
        setupWeeklyChart();
        updateWeeklyStats();
    }

    private void setupWeeklyChart() {
        ArrayList<WorkoutModel> workouts = dbHelper.getWeeklyWorkouts();
        
        HashMap<String, Integer> dailyCalories = new HashMap<>();
        for (WorkoutModel workout : workouts) {
            String date = workout.getDate();
            dailyCalories.put(date, dailyCalories.getOrDefault(date, 0) + workout.getCalories());
        }
        
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        
        int index = 0;
        for (String date : dailyCalories.keySet()) {
            entries.add(new BarEntry(index, dailyCalories.get(date)));
            labels.add(date.length() > 5 ? date.substring(5) : date);
            index++;
        }
        
        if (entries.isEmpty()) {
            weeklyChart.setNoDataText("No data available. Add some workouts!");
            weeklyChart.setNoDataTextColor(Color.WHITE);
            return;
        }
        
        BarDataSet dataSet = new BarDataSet(entries, "Calories Burned");
        dataSet.setColor(Color.parseColor("#00FF41")); // Glowy Green
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(10f);
        
        BarData barData = new BarData(dataSet);
        weeklyChart.setData(barData);
        
        // Customize chart for Dark Theme
        weeklyChart.getDescription().setEnabled(false);
        weeklyChart.getLegend().setTextColor(Color.WHITE);
        
        XAxis xAxis = weeklyChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(Color.WHITE);
        xAxis.setDrawGridLines(false);
        
        weeklyChart.getAxisLeft().setTextColor(Color.WHITE);
        weeklyChart.getAxisLeft().setAxisMinimum(0f);
        weeklyChart.getAxisLeft().setDrawGridLines(true);
        weeklyChart.getAxisLeft().setGridColor(Color.parseColor("#33FFFFFF"));
        
        weeklyChart.getAxisRight().setEnabled(false);
        
        weeklyChart.animateY(1000);
        weeklyChart.invalidate();
    }

    private void updateWeeklyStats() {
        ArrayList<WorkoutModel> workouts = dbHelper.getWeeklyWorkouts();
        int totalCalories = 0;
        for (WorkoutModel workout : workouts) {
            totalCalories += workout.getCalories();
        }
        
        int avgCalories = workouts.isEmpty() ? 0 : totalCalories / workouts.size();
        
        tvWeeklyTotal.setText(getString(R.string.total_calories_format, totalCalories));
        tvWeeklyAvg.setText(getString(R.string.avg_calories_format, avgCalories));
    }
}
