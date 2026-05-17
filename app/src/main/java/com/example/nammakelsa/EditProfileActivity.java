package com.example.nammakelsa;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditProfileActivity extends BaseActivity {

    private static final int PICK_IMAGE = 1;
    private int lastClickedId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        final EditText etName = findViewById(R.id.et_name_edit);
        final EditText etSkill = findViewById(R.id.et_skill_edit);
        final EditText etRate = findViewById(R.id.et_rate_edit);
        final EditText etBio = findViewById(R.id.et_bio_edit);
        final TextView tvLocation = findViewById(R.id.tv_current_location);

        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String role = prefs.getString("user_role", "customer");
        boolean isWorker = "worker".equals(role);

        if (!isWorker) {
            etSkill.setVisibility(android.view.View.GONE);
            etRate.setVisibility(android.view.View.GONE);
            etBio.setVisibility(android.view.View.GONE);
            findViewById(R.id.tv_gallery_label).setVisibility(android.view.View.GONE);
            findViewById(R.id.layout_work_gallery).setVisibility(android.view.View.GONE);
            ((TextView)findViewById(R.id.tv_location_label)).setText(R.string.home_address);
        }

        etName.setText(prefs.getString("user_name", ""));
        etSkill.setText(prefs.getString("user_skill", ""));
        etRate.setText(prefs.getString("user_rate", ""));
        etBio.setText(prefs.getString("user_bio", ""));
        String savedLoc = prefs.getString("user_location", getString(R.string.select_area));
        tvLocation.setText(savedLoc);
        if (!savedLoc.equals(getString(R.string.select_area))) {
            tvLocation.setTextColor(getResources().getColor(R.color.black));
        }

        String photoUri = prefs.getString("profile_photo_uri", null);
        if (photoUri != null && !photoUri.isEmpty()) {
            ImageView iv = findViewById(R.id.profile_photo);
            if (iv != null) {
                try {
                    iv.setImageURI(Uri.parse(photoUri));
                    iv.setImageTintList(null);
                    iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                } catch (Exception e) {
                    iv.setImageResource(R.drawable.ic_profile);
                }
            }
        }

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        findViewById(R.id.save_button).setOnClickListener(v -> {
            String name = etName.getText().toString();
            String skill = etSkill.getText().toString();
            String rate = etRate.getText().toString();
            String bio = etBio.getText().toString();
            String location = tvLocation.getText().toString();
            
            if (name.isEmpty()) {
                etName.setError(getString(R.string.full_name_hint));
                return;
            }

            prefs.edit()
                .putString("user_name", name)
                .putString("user_skill", skill)
                .putString("user_rate", rate)
                .putString("user_bio", bio)
                .putString("user_location", location)
                .apply();

            Toast.makeText(this, getString(R.string.profile_saved), Toast.LENGTH_SHORT).show();
            finish();
        });

        findViewById(R.id.btn_select_location).setOnClickListener(v -> {
            String mockLoc = getString(R.string.hsr_layout_sector_2);
            tvLocation.setText(mockLoc);
            tvLocation.setTextColor(getResources().getColor(R.color.black));
            prefs.edit().putString("user_location", mockLoc).apply();
            Toast.makeText(this, getString(R.string.location_detected), Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btn_change_photo).setOnClickListener(v -> {
            lastClickedId = R.id.profile_photo;
            openGallery();
        });
        findViewById(R.id.upload_work_1).setOnClickListener(v -> {
            lastClickedId = R.id.upload_work_1;
            openGallery();
        });
        findViewById(R.id.upload_work_2).setOnClickListener(v -> {
            lastClickedId = R.id.upload_work_2;
            openGallery();
        });
        findViewById(R.id.upload_work_3).setOnClickListener(v -> {
            lastClickedId = R.id.upload_work_3;
            openGallery();
        });
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri selectedImage = data.getData();
            if (lastClickedId != -1) {
                if (lastClickedId == R.id.profile_photo) {
                    ImageView iv = findViewById(R.id.profile_photo);
                    iv.setImageURI(selectedImage);
                    iv.setImageTintList(null); 
                    iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    
                    // Save profile photo URI
                    getSharedPreferences("AppPrefs", MODE_PRIVATE).edit()
                        .putString("profile_photo_uri", selectedImage.toString())
                        .apply();
                } else {
                    androidx.cardview.widget.CardView card = findViewById(lastClickedId);
                    if (card != null && card.getChildAt(0) instanceof ImageView) {
                        ImageView iv = (ImageView) card.getChildAt(0);
                        iv.setImageURI(selectedImage);
                        iv.setImageTintList(null); 
                        iv.setPadding(0, 0, 0, 0); 
                        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    }
                }
            }
            Toast.makeText(this, getString(R.string.photo_updated), Toast.LENGTH_SHORT).show();
        }
    }
}
