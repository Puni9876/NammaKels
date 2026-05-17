package com.example.nammakelsa;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;

public class MessagesActivity extends BaseActivity {

    private List<Conversation> allConversations = new ArrayList<>();
    private ConversationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String role = prefs.getString("user_role", "customer");
        boolean isWorker = "worker".equals(role);

        RecyclerView rv = findViewById(R.id.rv_messages);
        rv.setLayoutManager(new LinearLayoutManager(this));

        allConversations.clear();
        if (isWorker) {
            allConversations.add(new Conversation("1", "Amit Sharma", getString(R.string.chat_msg_1), "11:30 AM", true));
            allConversations.add(new Conversation("2", "Priya Reddy", "The painting looks great, thank you!", "Yesterday", false));
            allConversations.add(new Conversation("3", "Sunil Verma", "I'll be home by 5 PM today.", "3:45 PM", true));
        } else {
            allConversations.add(new Conversation("1", "Suresh Kumar (Plumber)", "I have reached the location.", "10:15 AM", true));
            allConversations.add(new Conversation("2", "Ramesh Babu (Electrician)", "Ok sir, I will come tomorrow.", "Yesterday", false));
            allConversations.add(new Conversation("3", "Deepak Rao (Electrician)", "The service charge will be Rs 500.", "2 days ago", false));
        }

        adapter = new ConversationAdapter(allConversations);
        rv.setAdapter(adapter);

        EditText etSearch = findViewById(R.id.et_search_messages);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        setupBottomNavigation();
    }

    private void filter(String text) {
        List<Conversation> filteredList = new ArrayList<>();
        for (Conversation item : allConversations) {
            if (item.getName().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        adapter.updateData(filteredList);
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_messages);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_messages) return true;
            if (itemId == R.id.nav_home) {
                SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                String role = prefs.getString("user_role", "customer");
                Intent intent = "worker".equals(role) ? new Intent(this, WorkerDashboardActivity.class) : new Intent(this, CustomerHomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                return true;
            }
            if (itemId == R.id.nav_bookings) {
                startActivity(new Intent(this, BookingsActivity.class).setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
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
