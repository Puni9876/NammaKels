package com.example.nammakelsa;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

public class ReviewActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review);

        findViewById(R.id.btn_submit_review).setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.feedback_thanks), Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, CustomerHomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
