package com.example.fitnessapp;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StepBoundService extends Service {
    private final IBinder binder = new LocalBinder();
    private AppDatabase db;

    public class LocalBinder extends Binder {
        StepBoundService getService() {
            return StepBoundService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        db = AppDatabase.getInstance(this);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    public interface StepCallback {
        void onDataReceived(int steps);
    }

    public void getStepData(StepCallback callback) {
        new Thread(() -> {
            String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            int steps = db.stepDao().getStepsByDate(date);
            callback.onDataReceived(steps);
        }).start();
    }
}