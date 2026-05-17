package com.example.nammakelsa;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.auth.api.phone.SmsRetriever;
import com.google.android.gms.auth.api.phone.SmsRetrieverClient;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OtpVerificationActivity extends BaseActivity {

    private TextView resendTimerText;
    private CountDownTimer countDownTimer;
    private SmsBroadcastReceiver smsBroadcastReceiver;
    private String verificationId;
    private String phoneNumber;
    private FirebaseAuth mAuth;
    private ProgressBar progressBar;
    private Button verifyButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verification);

        mAuth = FirebaseAuth.getInstance();
        resendTimerText = findViewById(R.id.resend_otp_text);
        progressBar = findViewById(R.id.otp_progress_bar);
        verifyButton = findViewById(R.id.verify_button);
        
        verificationId = getIntent().getStringExtra("VERIFICATION_ID");
        phoneNumber = getIntent().getStringExtra("PHONE_NUMBER");

        startResendTimer();
        startSmsUserConsent();

        TextView tvDescription = findViewById(R.id.otp_description);
        if (tvDescription != null && phoneNumber != null) {
            tvDescription.setText(getString(R.string.otp_description, "+91 " + phoneNumber));
        }

        EditText otp1 = findViewById(R.id.otp_1);
        EditText otp2 = findViewById(R.id.otp_2);
        EditText otp3 = findViewById(R.id.otp_3);
        EditText otp4 = findViewById(R.id.otp_4);
        EditText otp5 = findViewById(R.id.otp_5);
        EditText otp6 = findViewById(R.id.otp_6);

        setupOtpInput(otp1, otp2);
        setupOtpInput(otp2, otp3);
        setupOtpInput(otp3, otp4);
        setupOtpInput(otp4, otp5);
        setupOtpInput(otp5, otp6);
        setupOtpInput(otp6, null);

        verifyButton.setOnClickListener(v -> {
            String code = otp1.getText().toString() + 
                          otp2.getText().toString() + 
                          otp3.getText().toString() + 
                          otp4.getText().toString() +
                          otp5.getText().toString() +
                          otp6.getText().toString();

            if (code.length() < 6) {
                Toast.makeText(this, "Please enter 6-digit OTP", Toast.LENGTH_SHORT).show();
                return;
            }

            if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
            if (verifyButton != null) {
                verifyButton.setEnabled(false);
                verifyButton.setText("");
            }
            verifyOtp(code);
        });

        findViewById(R.id.back_button).setOnClickListener(v -> finish());
    }

    private void verifyOtp(String code) {
        if (verificationId == null) {
            Toast.makeText(this, "Verification ID is missing. Please try again from Login.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, code);
        signInWithPhoneAuthCredential(credential);
    }

    private void signInWithPhoneAuthCredential(PhoneAuthCredential credential) {
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    if (verifyButton != null) {
                        verifyButton.setEnabled(true);
                        verifyButton.setText(R.string.verify);
                    }
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Verification Successful!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(OtpVerificationActivity.this, RoleSelectionActivity.class);
                        startActivity(intent);
                        finishAffinity();
                    } else {
                        Toast.makeText(this, "Invalid OTP. Please try again.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void startSmsUserConsent() {
        SmsRetrieverClient client = SmsRetriever.getClient(this);
        Task<Void> task = client.startSmsRetriever();
        task.addOnSuccessListener(aVoid -> registerSmsReceiver());
    }

    private void registerSmsReceiver() {
        smsBroadcastReceiver = new SmsBroadcastReceiver();
        smsBroadcastReceiver.smsBroadcastReceiverListener = new SmsBroadcastReceiver.SmsBroadcastReceiverListener() {
            @Override
            public void onSuccess(String message) {
                String otp = parseOtp(message);
                if (otp != null && otp.length() == 6) {
                    fillOtpFields(otp);
                }
            }

            @Override
            public void onFailure() {}
        };

        IntentFilter intentFilter = new IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(smsBroadcastReceiver, intentFilter, Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(smsBroadcastReceiver, intentFilter);
        }
    }

    private String parseOtp(String message) {
        Pattern pattern = Pattern.compile("(\\d{6})");
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private void fillOtpFields(String otp) {
        ((EditText)findViewById(R.id.otp_1)).setText(String.valueOf(otp.charAt(0)));
        ((EditText)findViewById(R.id.otp_2)).setText(String.valueOf(otp.charAt(1)));
        ((EditText)findViewById(R.id.otp_3)).setText(String.valueOf(otp.charAt(2)));
        ((EditText)findViewById(R.id.otp_4)).setText(String.valueOf(otp.charAt(3)));
        ((EditText)findViewById(R.id.otp_5)).setText(String.valueOf(otp.charAt(4)));
        ((EditText)findViewById(R.id.otp_6)).setText(String.valueOf(otp.charAt(5)));

        findViewById(R.id.verify_button).performClick();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (smsBroadcastReceiver != null) {
            unregisterReceiver(smsBroadcastReceiver);
            smsBroadcastReceiver = null;
        }
    }

    private void startResendTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        countDownTimer = new CountDownTimer(25000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int seconds = (int) (millisUntilFinished / 1000);
                resendTimerText.setText(getString(R.string.resend_otp) + " (" + seconds + "s)");
            }

            @Override
            public void onFinish() {
                resendTimerText.setText(getString(R.string.verify));
                resendTimerText.setOnClickListener(v -> {
                    // In a real app, you'd trigger Firebase resend code here
                    Toast.makeText(OtpVerificationActivity.this, "Requesting new OTP...", Toast.LENGTH_SHORT).show();
                    startResendTimer();
                    resendTimerText.setOnClickListener(null);
                });
            }
        }.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    private void setupOtpInput(final EditText current, final EditText next) {
        current.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() == 1 && next != null) {
                    next.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
}
