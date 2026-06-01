package com.example.fitnessapp;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.fitnessapp.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;

/* Comment out Gemini AI imports
import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.java.GenerativeModelFutures;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
*/

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private StepBoundService boundService;
    private boolean isBound = false;
    private final Handler updateHandler = new Handler();
    private static final int PERMISSION_REQUEST_CODE = 100;

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            StepBoundService.LocalBinder binder = (StepBoundService.LocalBinder) service;
            boundService = binder.getService();
            isBound = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound = false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        checkPermissions();

        binding.btnStartService.setOnClickListener(v -> {
            Intent bgIntent = new Intent(this, StepBackgroundService.class);
            startService(bgIntent);
            
            Intent fgIntent = new Intent(this, StepForegroundService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(fgIntent);
            } else {
                startService(fgIntent);
            }
            Toast.makeText(this, "Tracking Started", Toast.LENGTH_SHORT).show();
        });

        binding.btnConnectDevice.setOnClickListener(v -> {
            Intent intent = new Intent(this, StepBoundService.class);
            bindService(intent, connection, Context.BIND_AUTO_CREATE);
            Toast.makeText(this, "Connected to Tracker", Toast.LENGTH_SHORT).show();
        });

        // Hide AI advice UI parts for now
        binding.btnAiAdvice.setVisibility(View.GONE);
        binding.tvGeminiSuggestion.setVisibility(View.GONE);
        // binding.btnAiAdvice.setOnClickListener(v -> getAiAdvice());

        startUiUpdates();
    }

    private void checkPermissions() {
        List<String> permissionsNeeded = new ArrayList<>();
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.ACTIVITY_RECOGNITION);
            }
        }

        if (!permissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this, permissionsNeeded.toArray(new String[0]), PERMISSION_REQUEST_CODE);
        }
    }

    private void startUiUpdates() {
        updateHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isBound && boundService != null) {
                    boundService.getStepData(steps -> runOnUiThread(() -> {
                        binding.tvStepCount.setText(String.valueOf(steps));
                        binding.progressBarSteps.setProgress(steps);
                        new CalculateFitnessTask().execute(steps);
                        updateBadges(steps);
                    }));
                }
                updateHandler.postDelayed(this, 2000);
            }
        }, 2000);
    }

    private void updateBadges(int steps) {
        if (steps >= 10000) {
            binding.tvBadges.setText("Master Walker, Marathoner");
        } else if (steps >= 5000) {
            binding.tvBadges.setText("Active Explorer");
        } else if (steps >= 1000) {
            binding.tvBadges.setText("Beginner");
        }
    }

    private class CalculateFitnessTask extends AsyncTask<Integer, Void, double[]> {
        @Override
        protected double[] doInBackground(Integer... params) {
            int steps = params[0];
            double calories = steps * 0.04;
            double points = steps / 100.0;
            return new double[]{calories, points};
        }

        @Override
        protected void onPostExecute(double[] result) {
            binding.tvCalories.setText(String.format("%.1f", result[0]));
            binding.tvPoints.setText(String.valueOf((int) result[1]));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isBound) {
            unbindService(connection);
            isBound = false;
        }
        updateHandler.removeCallbacksAndMessages(null);
    }
}
