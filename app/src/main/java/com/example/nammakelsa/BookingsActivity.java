package com.example.nammakelsa;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;

public class BookingsActivity extends BaseActivity implements BookingAdapter.OnBookingActionListener {

    private BookingAdapter adapter;
    private List<Booking> allBookings = new ArrayList<>();
    private String currentFilter = "upcoming";
    private View emptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookings);

        emptyState = findViewById(R.id.layout_empty_state);
        setupData();

        RecyclerView rvBookings = findViewById(R.id.rv_bookings);
        rvBookings.setLayoutManager(new LinearLayoutManager(this));
        
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        boolean isWorker = "worker".equals(prefs.getString("user_role", "customer"));
        
        adapter = new BookingAdapter(filterBookings(currentFilter), this);
        adapter.setRole(isWorker);
        rvBookings.setAdapter(adapter);

        TabLayout tabLayout = findViewById(R.id.tab_layout);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: currentFilter = "upcoming"; break;
                    case 1: currentFilter = "completed"; break;
                    case 2: currentFilter = "cancelled"; break;
                }
                refreshList();
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        EditText etSearch = findViewById(R.id.et_search_bookings);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchBookings(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btn_filter_bookings).setOnClickListener(v -> 
            Toast.makeText(this, "Advanced filter options", Toast.LENGTH_SHORT).show());

        setupBottomNavigation();
        updateEmptyState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        
        // Refresh data every time screen is shown
        setupData();
        
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String completedId = prefs.getString("last_completed_booking_id", null);
        if (completedId != null) {
            for (int i = 0; i < allBookings.size(); i++) {
                Booking b = allBookings.get(i);
                if (b.getId().equals(completedId)) {
                    allBookings.set(i, new Booking(b.getId(), b.getCustomerName(), b.getServiceType(), b.getPrice(), "COMPLETED", b.getAddress(), b.getTime(), b.getDate()));
                    break;
                }
            }
            prefs.edit().remove("last_completed_booking_id").apply();
        }
        refreshList();
    }

    private void setupData() {
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String role = prefs.getString("user_role", "customer");
        boolean isWorker = "worker".equals(role);

        allBookings.clear();
        
        // Load custom bookings from SharedPreferences first
        java.util.Set<String> customBookingsSet = prefs.getStringSet("custom_bookings", new java.util.HashSet<>());
        for (String bookingStr : customBookingsSet) {
            String[] parts = bookingStr.split("\\|");
            if (parts.length >= 8) {
                // Format: id|name|skill|price|status|address|time|date
                allBookings.add(new Booking(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7]));
            }
        }

        if (isWorker) {
            // Add some default worker tasks if list is small
            if (allBookings.size() < 2) {
                allBookings.add(new Booking("w1", "Amit Sharma", "Fan Repair", "400", "PENDING", getString(R.string.hsr_layout_sector_2), "Today, 10:30 AM", "2025-04-30"));
                allBookings.add(new Booking("w2", "Priya Reddy", "Kitchen Painting", "1200", "PENDING", getString(R.string.indiranagar_stage_2), "Tom, 09:00 AM", "2025-05-01"));
            }
        } else {
            // Add some default customer history if list is small
            if (allBookings.size() < 2) {
                allBookings.add(new Booking("c1", "Suresh Kumar (Plumber)", "Tap Fix", "500", "COMPLETED", "HSR Layout", "Last Week", "2025-04-20"));
                allBookings.add(new Booking("c2", "Deepak Rao (AC Tech)", "AC Cleaning", "800", "COMPLETED", "BTM Layout", "Last Sunday", "2025-04-27"));
            }
        }
    }

    private void refreshList() {
        adapter.updateData(filterBookings(currentFilter));
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (adapter.getItemCount() == 0) {
            emptyState.setVisibility(View.VISIBLE);
        } else {
            emptyState.setVisibility(View.GONE);
        }
    }

    private List<Booking> filterBookings(String type) {
        List<Booking> filtered = new ArrayList<>();
        for (Booking b : allBookings) {
            if ("upcoming".equals(type) && (b.getStatus().equalsIgnoreCase("PENDING") || b.getStatus().equalsIgnoreCase("CONFIRMED"))) {
                filtered.add(b);
            } else if ("completed".equals(type) && b.getStatus().equalsIgnoreCase("COMPLETED")) {
                filtered.add(b);
            } else if ("cancelled".equals(type) && b.getStatus().equalsIgnoreCase("CANCELLED")) {
                filtered.add(b);
            }
        }
        return filtered;
    }

    private void searchBookings(String query) {
        List<Booking> filtered = new ArrayList<>();
        List<Booking> currentTypeBookings = filterBookings(currentFilter);
        for (Booking b : currentTypeBookings) {
            if (b.getCustomerName().toLowerCase().contains(query.toLowerCase()) || 
                b.getServiceType().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(b);
            }
        }
        adapter.updateData(filtered);
        updateEmptyState();
    }

    @Override
    public void onAccept(Booking booking) {
        // Find booking in master list and update status
        for (Booking b : allBookings) {
            if (b.getId().equals(booking.getId())) {
                // In a real app we'd update DB. For demo we update list.
                // Re-creating object since fields are likely private or final
                allBookings.set(allBookings.indexOf(b), new Booking(b.getId(), b.getCustomerName(), b.getServiceType(), b.getPrice(), "CONFIRMED", b.getAddress(), b.getTime(), b.getDate()));
                break;
            }
        }
        Toast.makeText(this, getString(R.string.booking_accepted), Toast.LENGTH_SHORT).show();
        refreshList();
    }

    @Override
    public void onDecline(Booking booking) {
        for (Booking b : allBookings) {
            if (b.getId().equals(booking.getId())) {
                allBookings.set(allBookings.indexOf(b), new Booking(b.getId(), b.getCustomerName(), b.getServiceType(), b.getPrice(), "CANCELLED", b.getAddress(), b.getTime(), b.getDate()));
                break;
            }
        }
        Toast.makeText(this, getString(R.string.booking_declined), Toast.LENGTH_SHORT).show();
        refreshList();
    }

    @Override
    public void onChat(Booking booking) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("customer_name", booking.getCustomerName());
        startActivity(intent);
    }

    @Override
    public void onTrack(Booking booking) {
        // Navigate to active job
        Intent intent = new Intent(this, ActiveJobActivity.class);
        intent.putExtra("booking_id", booking.getId());
        startActivity(intent);
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_bookings);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_bookings) return true;
            if (itemId == R.id.nav_home) {
                SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                String role = prefs.getString("user_role", "customer");
                Intent intent = "worker".equals(role) ? new Intent(this, WorkerDashboardActivity.class) : new Intent(this, CustomerHomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                return true;
            }
            if (itemId == R.id.nav_messages) {
                startActivity(new Intent(this, MessagesActivity.class).setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                return true;
            }
            if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class).setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
                return true;
            }
            return false;
        });
    }
}
