package com.example.codealpha_fitnesstrackerapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "fitness_tracker.db";
    private static final int DATABASE_VERSION = 1;

    // Table name
    private static final String TABLE_WORKOUTS = "workouts";

    // Columns
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_EXERCISE_TYPE = "exercise_type";
    private static final String COLUMN_DURATION = "duration";
    private static final String COLUMN_CALORIES = "calories";
    private static final String COLUMN_STEPS = "steps";
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_NOTES = "notes";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_WORKOUTS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_EXERCISE_TYPE + " TEXT, " +
                COLUMN_DURATION + " INTEGER, " +
                COLUMN_CALORIES + " INTEGER, " +
                COLUMN_STEPS + " INTEGER, " +
                COLUMN_DATE + " TEXT, " +
                COLUMN_NOTES + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WORKOUTS);
        onCreate(db);
    }

    // Add new workout
    public boolean addWorkout(String exerciseType, int duration, int calories, int steps, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        values.put(COLUMN_EXERCISE_TYPE, exerciseType);
        values.put(COLUMN_DURATION, duration);
        values.put(COLUMN_CALORIES, calories);
        values.put(COLUMN_STEPS, steps);
        values.put(COLUMN_DATE, currentDate);
        values.put(COLUMN_NOTES, notes);
        
        long result = db.insert(TABLE_WORKOUTS, null, values);
        db.close();
        return result != -1;
    }

    // Delete a workout
    public boolean deleteWorkout(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_WORKOUTS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    // Reset all activities
    public void resetAllData() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_WORKOUTS);
        db.close();
    }

    // Get today's total calories
    public int getTodayTotalCalories() {
        SQLiteDatabase db = this.getReadableDatabase();
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        String query = "SELECT SUM(" + COLUMN_CALORIES + ") FROM " + TABLE_WORKOUTS + 
                       " WHERE " + COLUMN_DATE + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{currentDate});
        
        int totalCalories = 0;
        if (cursor.moveToFirst()) {
            totalCalories = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return totalCalories;
    }

    // Get today's total steps
    public int getTodayTotalSteps() {
        SQLiteDatabase db = this.getReadableDatabase();
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        String query = "SELECT SUM(" + COLUMN_STEPS + ") FROM " + TABLE_WORKOUTS + 
                       " WHERE " + COLUMN_DATE + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{currentDate});
        
        int totalSteps = 0;
        if (cursor.moveToFirst()) {
            totalSteps = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return totalSteps;
    }

    // Get today's total duration
    public int getTodayTotalDuration() {
        SQLiteDatabase db = this.getReadableDatabase();
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        String query = "SELECT SUM(" + COLUMN_DURATION + ") FROM " + TABLE_WORKOUTS + 
                       " WHERE " + COLUMN_DATE + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{currentDate});
        
        int totalDuration = 0;
        if (cursor.moveToFirst()) {
            totalDuration = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return totalDuration;
    }

    // Get workouts for current week
    public ArrayList<WorkoutModel> getWeeklyWorkouts() {
        ArrayList<WorkoutModel> workouts = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_WORKOUTS + 
                       " ORDER BY " + COLUMN_DATE + " DESC LIMIT 7";
        Cursor cursor = db.rawQuery(query, null);
        
        if (cursor.moveToFirst()) {
            do {
                WorkoutModel workout = new WorkoutModel(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getInt(2),
                        cursor.getInt(3),
                        cursor.getInt(4),
                        cursor.getString(5),
                        cursor.getString(6)
                );
                workouts.add(workout);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return workouts;
    }

    // Get all workouts
    public ArrayList<WorkoutModel> getAllWorkouts() {
        ArrayList<WorkoutModel> workouts = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_WORKOUTS + " ORDER BY " + COLUMN_DATE + " DESC";
        Cursor cursor = db.rawQuery(query, null);
        
        if (cursor.moveToFirst()) {
            do {
                WorkoutModel workout = new WorkoutModel(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getInt(2),
                        cursor.getInt(3),
                        cursor.getInt(4),
                        cursor.getString(5),
                        cursor.getString(6)
                );
                workouts.add(workout);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return workouts;
    }
}
