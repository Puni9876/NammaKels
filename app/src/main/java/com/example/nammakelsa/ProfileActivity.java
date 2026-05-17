package com.example.nammakelsa;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ProfileActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        setupOptions();
        updateProfileUI();

        findViewById(R.id.logout_button).setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        findViewById(R.id.back_button).setOnClickListener(v -> finish());
        
        setupBottomNavigation();
    }

    private void setupOptions() {
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String role = prefs.getString("user_role", "customer");
        boolean isWorker = "worker".equals(role);

        // Common Option
        setupOptionItem(R.id.option_edit_profile, getString(R.string.edit_profile), R.drawable.ic_profile, v -> {
            startActivity(new Intent(this, EditProfileActivity.class));
        });

        if (isWorker) {
            setupOptionItem(R.id.option_manage_docs, getString(R.string.manage_documents), R.drawable.ic_document, v -> {
                startActivity(new Intent(this, ManageDocumentsActivity.class));
            });

            setupOptionItem(R.id.option_availability, getString(R.string.availability_schedule), R.drawable.ic_calendar, v -> {
                startActivity(new Intent(this, ScheduleActivity.class));
            });
        } else {
            // Customer Specific Options (Using same IDs for now or I'll update layout)
            setupOptionItem(R.id.option_manage_docs, getString(R.string.saved_workers), R.drawable.ic_star, v -> {
                 startActivity(new Intent(this, SavedWorkersActivity.class));
            });

            setupOptionItem(R.id.option_availability, getString(R.string.payment_methods), R.drawable.ic_wallet, v -> {
                 startActivity(new Intent(this, PaymentMethodsActivity.class));
            });
        }

        setupOptionItem(R.id.option_language, getString(R.string.language), R.drawable.ic_language, v -> {
            startActivity(new Intent(this, LanguageActivity.class));
        });

        setupOptionItem(R.id.option_terms, getString(R.string.terms_conditions), R.drawable.ic_help, v -> {
            Intent intent = new Intent(this, PolicyActivity.class);
            intent.putExtra("policy_type", "terms");
            startActivity(intent);
        });

        setupOptionItem(R.id.option_privacy, getString(R.string.privacy_policy), R.drawable.ic_privacy, v -> {
            Intent intent = new Intent(this, PolicyActivity.class);
            intent.putExtra("policy_type", "privacy");
            startActivity(intent);
        });
    }

    private void setupOptionItem(int includeId, String title, int iconRes, View.OnClickListener listener) {
        View layout = findViewById(includeId);
        if (layout != null) {
            TextView tvTitle = layout.findViewById(R.id.tv_option_title);
            ImageView ivIcon = layout.findViewById(R.id.iv_option_icon);
            if (tvTitle != null) tvTitle.setText(title);
            if (ivIcon != null) {
                ivIcon.setImageResource(iconRes);
                ivIcon.setColorFilter(getResources().getColor(R.color.brand_green));
            }
            layout.setOnClickListener(listener);
        }
    }

    private void updateProfileUI() {
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String role = prefs.getString("user_role", "customer");
        boolean isWorker = "worker".equals(role);

        String name = prefs.getString("user_name", "User");
        String phone = prefs.getString("user_phone", "9876543210");
        String skill = prefs.getString("user_skill", "Expert Electrician");
        String photoUri = prefs.getString("profile_photo_uri", null);
        
        TextView tvName = findViewById(R.id.profile_name);
        TextView tvPhone = findViewById(R.id.profile_phone);
        TextView tvSkill = findViewById(R.id.tv_profile_skill);
        ImageView ivProfile = findViewById(R.id.profile_image);
        View statsLayout = findViewById(R.id.stats_layout);
        
        if (tvName != null) tvName.setText(name);
        if (tvPhone != null) {
            tvPhone.setText("+91 " + phone);
        }
        
        if (tvSkill != null) {
            if (isWorker && !skill.isEmpty()) {
                tvSkill.setVisibility(View.VISIBLE);
                tvSkill.setText(skill);
            } else {
                tvSkill.setVisibility(View.GONE);
            }
        }

        if (statsLayout != null) {
            statsLayout.setVisibility(isWorker ? View.VISIBLE : View.GONE);
        }
        
        if (ivProfile != null && photoUri != null && !photoUri.isEmpty()) {
            try {
                ivProfile.setImageURI(Uri.parse(photoUri));
                ivProfile.setImageTintList(null);
                ivProfile.setScaleType(ImageView.ScaleType.CENTER_CROP);
            } catch (Exception e) {
                ivProfile.setImageResource(R.drawable.ic_profile);
            }
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_profile);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_profile) return true;
            if (itemId == R.id.nav_home) {
                SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                String role = prefs.getString("user_role", "customer");
                Intent intent = "worker".equals(role) ? new Intent(this, WorkerDashboardActivity.class) : new Intent(this, CustomerHomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                return true;
            }
            if (itemId == R.id.nav_bookings) {
                startActivity(new Intent(this, BookingsActivity.class).setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                return true;
            }
            if (itemId == R.id.nav_messages) {
                startActivity(new Intent(this, MessagesActivity.class).setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateProfileUI();
    }
}
