package com.example.nammakelsa;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

public class WorkerDetailActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_worker_detail);

        String name = getIntent().getStringExtra("worker_name");
        String skill = getIntent().getStringExtra("worker_skill");
        String price = getIntent().getStringExtra("worker_price");
        String location = getIntent().getStringExtra("worker_location");
        String phone = getIntent().getStringExtra("worker_phone");
        boolean isAvailable = getIntent().getBooleanExtra("worker_availability", true);
        
        if (name != null) {
            ((TextView)findViewById(R.id.tv_detail_name)).setText(name);
        }
        if (skill != null) {
            ((TextView)findViewById(R.id.tv_detail_skill)).setText(skill);
        }
        if (price != null) {
            ((TextView)findViewById(R.id.tv_detail_price)).setText(getString(R.string.rate_hint) + ": Rs " + price);
        }
        if (location != null) {
            ((TextView)findViewById(R.id.tv_detail_location)).setText(location);
        }
        
        TextView tvAvail = findViewById(R.id.tv_detail_availability);
        if (tvAvail != null) {
            if (isAvailable) {
                tvAvail.setText(R.string.status_available_now);
                tvAvail.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.brand_green));
                tvAvail.setBackgroundResource(R.drawable.brand_green_light);
            } else {
                tvAvail.setText(R.string.status_currently_busy);
                tvAvail.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.status_red));
                tvAvail.setBackground(null);
            }
        }

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        findViewById(R.id.btn_call_worker).setOnClickListener(v -> {
            if (phone != null) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(android.net.Uri.parse("tel:" + phone));
                startActivity(intent);
            }
        });

        findViewById(R.id.btn_book_now).setOnClickListener(v -> {
            Intent intent = new Intent(this, PaymentActivity.class);
            intent.putExtra("worker_name", name);
            intent.putExtra("worker_skill", skill);
            intent.putExtra("worker_price", price);
            intent.putExtra("worker_location", location);
            startActivity(intent);
        });
    }
}
