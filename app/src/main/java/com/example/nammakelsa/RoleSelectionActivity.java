package com.example.nammakelsa;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

public class RoleSelectionActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);

        findViewById(R.id.worker_card).setOnClickListener(v -> {
            prefs.edit().putString("user_role", "worker").apply();
            Intent intent = new Intent(this, WorkerDashboardActivity.class);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.customer_card).setOnClickListener(v -> {
            prefs.edit().putString("user_role", "customer").apply();
            Intent intent = new Intent(this, CustomerHomeActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
