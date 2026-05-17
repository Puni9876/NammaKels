package com.example.nammakelsa;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

public class ActiveJobActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_active_job);

        findViewById(R.id.btn_back_active).setOnClickListener(v -> finish());

        findViewById(R.id.btn_call_customer).setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.starting_call, "Amit Sharma"), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:9876543210"));
            startActivity(intent);
        });

        findViewById(R.id.btn_mark_complete).setOnClickListener(v -> {
            String bookingId = getIntent().getStringExtra("booking_id");
            if (bookingId == null) bookingId = "3"; // Fallback

            SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
            prefs.edit().putString("last_completed_booking_id", bookingId).apply();
            Toast.makeText(this, "Job Marked as Completed!", Toast.LENGTH_LONG).show();
            
            // Simulation: Update UI to 100%
            com.google.android.material.progressindicator.LinearProgressIndicator progress = findViewById(R.id.job_progress);
            if (progress != null) progress.setProgress(100);
            android.widget.TextView tvProgress = findViewById(R.id.tv_progress_percent);
            if (tvProgress != null) tvProgress.setText("100% Complete");

            // Delay finish to show 100%
            findViewById(R.id.btn_mark_complete).postDelayed(this::finish, 1000);
        });
    }
}
