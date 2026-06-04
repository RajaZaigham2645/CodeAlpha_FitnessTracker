package com.example.codealpha_fitnesstrackerapp;

public class WorkoutModel {
    private int id;
    private String exerciseType;
    private int duration;
    private int calories;
    private int steps;
    private String date;
    private String notes;

    public WorkoutModel(int id, String exerciseType, int duration, int calories, int steps, String date, String notes) {
        this.id = id;
        this.exerciseType = exerciseType;
        this.duration = duration;
        this.calories = calories;
        this.steps = steps;
        this.date = date;
        this.notes = notes;
    }

    public int getId() { return id; }
    public String getExerciseType() { return exerciseType; }
    public int getDuration() { return duration; }
    public int getCalories() { return calories; }
    public int getSteps() { return steps; }
    public String getDate() { return date; }
    public String getNotes() { return notes; }
}
