package com.example.fitnessapp;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import androidx.core.app.NotificationCompat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StepForegroundService extends Service {
    private static final String CHANNEL_ID = "StepTrackerChannel";
    private AppDatabase db;
    private final Handler handler = new Handler();
    private final String[] quotes = {
        "Keep going!", "You're doing great!", "Every step counts.", "Stay active!"
    };

    @Override
    public void onCreate() {
        super.onCreate();
        db = AppDatabase.getInstance(this);
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(1, getNotification(0));
        updateNotificationTask.run();
        return START_STICKY;
    }

    private final Runnable updateNotificationTask = new Runnable() {
        @Override
        public void run() {
            new Thread(() -> {
                String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                int steps = db.stepDao().getStepsByDate(date);
                NotificationManager manager = getSystemService(NotificationManager.class);
                manager.notify(1, getNotification(steps));
            }).start();
            handler.postDelayed(this, 3000);
        }
    };

    private Notification getNotification(int steps) {
        String quote = quotes[(int) (Math.random() * quotes.length)];
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Step Tracker")
                .setContentText("Steps: " + steps + " - " + quote)
                .setSmallIcon(android.R.drawable.ic_menu_directions)
                .setOnlyAlertOnce(true)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID, "Step Tracker Service", NotificationManager.IMPORTANCE_LOW);
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(serviceChannel);
        }
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(updateNotificationTask);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}