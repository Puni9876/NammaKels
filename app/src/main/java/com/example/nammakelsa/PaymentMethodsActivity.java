package com.example.nammakelsa;

import android.os.Bundle;

public class PaymentMethodsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_methods);

        findViewById(R.id.btn_back_payments).setOnClickListener(v -> finish());
    }
}
