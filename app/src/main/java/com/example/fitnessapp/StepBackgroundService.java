package com.example.fitnessapp;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class StepBackgroundService extends Service {
    private boolean isRunning = false;
    private AppDatabase db;
    private final Random random = new Random();

    @Override
    public void onCreate() {
        super.onCreate();
        db = AppDatabase.getInstance(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!isRunning) {
            isRunning = true;
            new Thread(() -> {
                while (isRunning) {
                    try {
                        Thread.sleep(5000); // Simulate every 5 seconds
                        int simulatedSteps = random.nextInt(20) + 1;
                        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                        
                        StepRecord record = db.stepDao().getRecordByDate(currentDate);
                        if (record == null) {
                            db.stepDao().insert(new StepRecord(currentDate, simulatedSteps));
                        } else {
                            db.stepDao().updateSteps(currentDate, simulatedSteps);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }).start();
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        isRunning = false;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}