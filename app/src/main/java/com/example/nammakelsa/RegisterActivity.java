package com.example.nammakelsa;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

public class RegisterActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        Button registerButton = findViewById(R.id.btn_register);
        registerButton.setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.registration_success), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(RegisterActivity.this, OtpVerificationActivity.class);
            startActivity(intent);
        });
    }
}
