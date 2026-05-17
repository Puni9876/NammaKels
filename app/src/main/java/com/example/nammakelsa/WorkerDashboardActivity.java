package com.example.nammakelsa;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.materialswitch.MaterialSwitch;

import androidx.core.content.ContextCompat;

public class WorkerDashboardActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_worker_dashboard);

        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        
        updateJobUI();

        // 1. Profile + Online/Offline Status
        MaterialSwitch switchAvailability = findViewById(R.id.switch_availability);
        TextView tvStatus = findViewById(R.id.tv_online_status);
        boolean isOnline = prefs.getBoolean("is_online", true);
        switchAvailability.setChecked(isOnline);
        tvStatus.setText(isOnline ? getString(R.string.online) : getString(R.string.offline));
        tvStatus.setTextColor(isOnline ? ContextCompat.getColor(this, R.color.brand_green) : ContextCompat.getColor(this, R.color.text_grey));

        switchAvailability.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("is_online", isChecked).apply();
            String status = isChecked ? getString(R.string.online) : getString(R.string.offline);
            tvStatus.setText(status);
            tvStatus.setTextColor(isChecked ? ContextCompat.getColor(this, R.color.brand_green) : ContextCompat.getColor(this, R.color.text_grey));
            Toast.makeText(this, getString(R.string.status_update, status), Toast.LENGTH_SHORT).show();
        });

        // 2. Notification Badge logic
        findViewById(R.id.btn_notifications).setOnClickListener(v -> {
            findViewById(R.id.notification_badge).setVisibility(View.GONE);
            startActivity(new Intent(this, NotificationsActivity.class));
        });

        // 3. Live Job Requests (Accept/Reject)
        findViewById(R.id.btn_accept_v2).setOnClickListener(v -> {
            prefs.edit().putString("job_status", "active").apply();
            Toast.makeText(this, getString(R.string.request_accepted_starting), Toast.LENGTH_SHORT).show();
            updateJobUI();
        });
        
        findViewById(R.id.btn_reject_v2).setOnClickListener(v -> {
            findViewById(R.id.requests_section).setVisibility(View.GONE);
            Toast.makeText(this, getString(R.string.request_declined), Toast.LENGTH_SHORT).show();
        });

        // 4. Quick Action Buttons (Active Task Section)
        findViewById(R.id.btn_quick_call).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:9876543210"));
            startActivity(intent);
        });

        findViewById(R.id.btn_quick_navigate).setOnClickListener(v -> {
            Uri gmmIntentUri = Uri.parse("google.navigation:q=HSR+Layout,Sector+2,Bangalore");
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            try {
                startActivity(mapIntent);
            } catch (Exception e) {
                Toast.makeText(this, getString(R.string.opening_navigation), Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btn_quick_complete).setOnClickListener(v -> {
            prefs.edit().putString("job_status", "idle").apply();
            int currentEarnings = prefs.getInt("today_earnings_val", 2450);
            prefs.edit().putInt("today_earnings_val", currentEarnings + 400).apply();
            
            Toast.makeText(this, getString(R.string.job_completed_success), Toast.LENGTH_LONG).show();
            updateJobUI();
        });

        // 5. Chat Shortcut
        findViewById(R.id.chat_shortcut_card).setOnClickListener(v -> {
            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra("customer_name", getString(R.string.placeholder_customer_name));
            startActivity(intent);
        });

        // 6. Header Profile Click
        findViewById(R.id.btn_go_to_profile).setOnClickListener(v -> 
            startActivity(new Intent(this, ProfileActivity.class)));

        // 8. New Feature Handlers
        findViewById(R.id.btn_sos).setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.sos_sent), Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:112"));
            startActivity(intent);
        });

        findViewById(R.id.btn_withdraw).setOnClickListener(v -> 
            Toast.makeText(this, getString(R.string.cashout_initiated), Toast.LENGTH_SHORT).show());

        findViewById(R.id.earnings_card).setOnClickListener(v -> 
            startActivity(new Intent(this, EarningsActivity.class)));

        // 9. AI & Recommendations
        findViewById(R.id.ai_recommendation_card).setOnClickListener(v -> {
            Toast.makeText(this, "AI: Searching for high-demand zones...", Toast.LENGTH_SHORT).show();
            // Could open a heatmap or special search
        });

        findViewById(R.id.btn_view_all_requests).setOnClickListener(v -> 
            startActivity(new Intent(this, BookingsActivity.class)));

        // 10. Voice Alert Simulation (Long press SOS)
        findViewById(R.id.btn_sos).setOnLongClickListener(v -> {
            Toast.makeText(this, "Voice Mode: 'Accept Job' is active", Toast.LENGTH_SHORT).show();
            return true;
        });

        // 7. Navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) return true;
            if (itemId == R.id.nav_bookings) {
                startActivity(new Intent(this, BookingsActivity.class).setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                return true;
            }
            if (itemId == R.id.nav_messages) {
                startActivity(new Intent(this, MessagesActivity.class).setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                return true;
            }
            if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class).setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                return true;
            }
            return false;
        });
    }

    private void updateJobUI() {
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        
        String name = prefs.getString("user_name", getString(R.string.default_user_name));
        TextView tvHello = findViewById(R.id.tv_hello_name);
        if (tvHello != null) tvHello.setText(name);

        // Update Earnings
        int earningsVal = prefs.getInt("today_earnings_val", 2450);
        TextView tvEarnings = findViewById(R.id.tv_earnings_amount);
        if (tvEarnings != null) {
            tvEarnings.setText(getString(R.string.earnings_format, earningsVal));
        }

        // Update Daily Goal Progress
        int goalTotal = 2000;
        int progressPercent = (int) ((earningsVal * 100.0f) / goalTotal);
        if (progressPercent > 100) progressPercent = 100;

        ProgressBar goalProgress = findViewById(R.id.goal_progress_bar);
        if (goalProgress != null) goalProgress.setProgress(progressPercent);

        TextView tvGoalPercent = findViewById(R.id.tv_goal_percent);
        if (tvGoalPercent != null) tvGoalPercent.setText(progressPercent + "%");

        TextView tvGoalDesc = findViewById(R.id.tv_goal_description);
        if (tvGoalDesc != null) {
            tvGoalDesc.setText(getString(R.string.goal_status_format, earningsVal, goalTotal));
        }

        String jobStatus = prefs.getString("job_status", "requested");
        View activeJobSection = findViewById(R.id.active_job_section);
        View requestsSection = findViewById(R.id.requests_section);

        if ("active".equals(jobStatus)) {
            activeJobSection.setVisibility(View.VISIBLE);
            requestsSection.setVisibility(View.GONE);
            
            // Set specific location for active job
            TextView tvActiveLoc = findViewById(R.id.tv_active_job_location);
            if (tvActiveLoc != null) tvActiveLoc.setText(R.string.indiranagar_stage_2);
        } else {
            activeJobSection.setVisibility(View.GONE);
            requestsSection.setVisibility(View.VISIBLE);
            
            // Set specific location for pending request
            TextView tvRequestLoc = findViewById(R.id.tv_request_location);
            if (tvRequestLoc != null) tvRequestLoc.setText("Fan Repair • " + getString(R.string.koramangala_4th_block));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateJobUI();
    }
}
