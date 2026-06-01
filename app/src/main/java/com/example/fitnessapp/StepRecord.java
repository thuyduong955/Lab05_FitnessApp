package com.example.fitnessapp;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "step_records")
public class StepRecord {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String date;
    public int steps;

    public StepRecord(String date, int steps) {
        this.date = date;
        this.steps = steps;
    }
}