package com.example.nammakelsa;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

public class LoginActivity extends BaseActivity {

    private FirebaseAuth mAuth;
    private ProgressBar progressBar;
    private Button sendOtpButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        progressBar = findViewById(R.id.login_progress_bar);
        sendOtpButton = findViewById(R.id.send_otp_button);

        sendOtpButton.setOnClickListener(v -> {
            hideKeyboard();
            String phoneNumber = ((android.widget.EditText)findViewById(R.id.phone_number_edit_text)).getText().toString();
            if (phoneNumber.length() == 10) {
                sendOtp("+91" + phoneNumber);
            } else {
                Toast.makeText(this, getString(R.string.phone_number_hint), Toast.LENGTH_SHORT).show();
                ((android.widget.EditText)findViewById(R.id.phone_number_edit_text)).setError(getString(R.string.phone_number_hint));
            }
        });

        findViewById(R.id.create_account_text).setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void sendOtp(String phoneNumber) {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        if (sendOtpButton != null) {
            sendOtpButton.setEnabled(false);
            sendOtpButton.setText("");
        }

        PhoneAuthOptions options =
                PhoneAuthOptions.newBuilder(mAuth)
                        .setPhoneNumber(phoneNumber)       // Phone number to verify
                        .setTimeout(60L, TimeUnit.SECONDS) // Timeout and unit
                        .setActivity(this)                 // Activity (for callback binding)
                        .setCallbacks(mCallbacks)          // OnVerificationStateChangedCallbacks
                        .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
        
        Toast.makeText(this, "Sending OTP...", Toast.LENGTH_SHORT).show();
    }

    private PhoneAuthProvider.OnVerificationStateChangedCallbacks mCallbacks = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

        @Override
        public void onVerificationCompleted(PhoneAuthCredential credential) {
            if (progressBar != null) progressBar.setVisibility(View.GONE);
            if (sendOtpButton != null) {
                sendOtpButton.setEnabled(true);
                sendOtpButton.setText(R.string.send_otp);
            }
            // This callback will be invoked in two situations:
            // 1 - Instant verification. In some cases the phone number can be instantly
            //     verified without needing to send or enter a verification code.
            // 2 - Auto-retrieval. On some devices Google Play services can automatically
            //     detect the incoming verification SMS and perform verification without
            //     user action.
            String code = credential.getSmsCode();
            if (code != null) {
                // Auto-fill or proceed automatically
            }
            signInWithPhoneAuthCredential(credential);
        }

        @Override
        public void onVerificationFailed(FirebaseException e) {
            if (progressBar != null) progressBar.setVisibility(View.GONE);
            if (sendOtpButton != null) {
                sendOtpButton.setEnabled(true);
                sendOtpButton.setText(R.string.send_otp);
            }
            Toast.makeText(LoginActivity.this, "Verification Failed: " + e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
        }

        @Override
        public void onCodeSent(String verificationId, PhoneAuthProvider.ForceResendingToken token) {
            if (progressBar != null) progressBar.setVisibility(View.GONE);
            if (sendOtpButton != null) {
                sendOtpButton.setEnabled(true);
                sendOtpButton.setText(R.string.send_otp);
            }
            // The SMS verification code has been sent to the provided phone number, we
            // now need to ask the user to enter the code and then construct a credential
            // by combining the code with a verification ID.
            Intent intent = new Intent(LoginActivity.this, OtpVerificationActivity.class);
            intent.putExtra("VERIFICATION_ID", verificationId);
            intent.putExtra("PHONE_NUMBER", ((android.widget.EditText)findViewById(R.id.phone_number_edit_text)).getText().toString());
            startActivity(intent);
        }
    };

    private void signInWithPhoneAuthCredential(PhoneAuthCredential credential) {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        // Sign in success
                        getSharedPreferences("AppPrefs", MODE_PRIVATE).edit()
                                .putString("user_phone", ((android.widget.EditText)findViewById(R.id.phone_number_edit_text)).getText().toString())
                                .apply();
                        startActivity(new Intent(LoginActivity.this, RoleSelectionActivity.class));
                        finish();
                    } else {
                        // Sign in failed
                        if (sendOtpButton != null) {
                            sendOtpButton.setEnabled(true);
                            sendOtpButton.setText(R.string.send_otp);
                        }
                        Toast.makeText(LoginActivity.this, "Sign in failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
