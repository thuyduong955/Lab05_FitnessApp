package com.example.fitnessapp;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface StepDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(StepRecord record);

    @Query("SELECT SUM(steps) FROM step_records WHERE date = :date")
    int getStepsByDate(String date);
    
    @Query("UPDATE step_records SET steps = steps + :newSteps WHERE date = :date")
    void updateSteps(String date, int newSteps);

    @Query("SELECT * FROM step_records WHERE date = :date LIMIT 1")
    StepRecord getRecordByDate(String date);
}