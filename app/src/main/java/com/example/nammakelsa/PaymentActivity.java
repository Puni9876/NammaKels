package com.example.nammakelsa;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

public class PaymentActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        String name = getIntent().getStringExtra("worker_name");
        String skill = getIntent().getStringExtra("worker_skill");
        String price = getIntent().getStringExtra("worker_price");
        String location = getIntent().getStringExtra("worker_location");

        findViewById(R.id.btn_pay).setOnClickListener(v -> {
            saveBooking(name, skill, price, location);
            Toast.makeText(this, getString(R.string.payment_success), Toast.LENGTH_SHORT).show();
            
            // Set job status to active for the dashboard
            SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
            prefs.edit().putString("job_status", "active").apply();
            
            Intent intent = new Intent(this, TrackingActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void saveBooking(String name, String skill, String price, String location) {
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        Set<String> bookings = prefs.getStringSet("custom_bookings", new HashSet<>());
        // Copy to a new set because the returned set is immutable/linked
        Set<String> newBookings = new HashSet<>(bookings);
        
        // Format: id|name|skill|price|status|address|time|date
        String bookingId = String.valueOf(System.currentTimeMillis());
        String bookingData = bookingId + "|" + name + "|" + skill + "|" + price + "|CONFIRMED|" + location + "|Just Now|Today";
        
        newBookings.add(bookingData);
        prefs.edit().putStringSet("custom_bookings", newBookings).apply();
    }
}
