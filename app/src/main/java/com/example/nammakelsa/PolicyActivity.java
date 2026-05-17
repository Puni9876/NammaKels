package com.example.nammakelsa;

import android.os.Bundle;
import android.widget.TextView;

public class PolicyActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_policy);

        String type = getIntent().getStringExtra("policy_type");
        TextView tvTitle = findViewById(R.id.tv_policy_title);
        TextView tvContent = findViewById(R.id.tv_policy_content);

        findViewById(R.id.btn_back_policy).setOnClickListener(v -> finish());

        if ("terms".equals(type)) {
            tvTitle.setText(R.string.terms_conditions);
            tvContent.setText(R.string.terms_content);
        } else {
            tvTitle.setText(R.string.privacy_policy);
            tvContent.setText(R.string.privacy_content);
        }
    }
}
