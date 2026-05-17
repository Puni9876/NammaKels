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
import com.google.android.material.chip.ChipGroup;
import java.util.ArrayList;
import java.util.List;

public class CustomerHomeActivity extends BaseActivity {

    private WorkerAdapter adapter;
    private List<Worker> allWorkers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_home);

        setupData();

        RecyclerView rvWorkers = findViewById(R.id.rv_workers);
        rvWorkers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new WorkerAdapter(allWorkers);
        rvWorkers.setAdapter(adapter);

        RecyclerView rvTopRated = findViewById(R.id.rv_top_rated);
        rvTopRated.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        // Pass only top rated (rating >= 4.7)
        List<Worker> topRated = new ArrayList<>();
        for (Worker w : allWorkers) {
            if (Float.parseFloat(w.getRating()) >= 4.7) topRated.add(w);
        }
        HorizontalWorkerAdapter horizontalAdapter = new HorizontalWorkerAdapter(topRated);
        rvTopRated.setAdapter(horizontalAdapter);

        RecyclerView rvRecent = findViewById(R.id.rv_recently_hired);
        rvRecent.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        // Just a subset for now
        CircularWorkerAdapter circularAdapter = new CircularWorkerAdapter(allWorkers.subList(0, Math.min(allWorkers.size(), 8)));
        rvRecent.setAdapter(circularAdapter);

        ChipGroup chipGroup = findViewById(R.id.skill_chip_group);
        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == android.view.View.NO_ID || checkedId == R.id.chip_all) {
                adapter.updateData(allWorkers);
            } else if (checkedId == R.id.chip_plumbing) {
                adapter.updateData(filterWorkers("Plumber"));
            } else if (checkedId == R.id.chip_electrical) {
                adapter.updateData(filterWorkers("Electrician"));
            } else if (checkedId == R.id.chip_painting) {
                adapter.updateData(filterWorkers("Painter"));
            } else if (checkedId == R.id.chip_carpenter) {
                adapter.updateData(filterWorkers("Carpenter"));
            } else if (checkedId == R.id.chip_gardener) {
                adapter.updateData(filterWorkers("Gardener"));
            } else if (checkedId == R.id.chip_driver) {
                adapter.updateData(filterWorkers("Driver"));
            } else if (checkedId == R.id.chip_cleaner) {
                adapter.updateData(filterWorkers("Cleaner"));
            } else if (checkedId == R.id.chip_mason) {
                adapter.updateData(filterWorkers("Mason"));
            } else if (checkedId == R.id.chip_welder) {
                adapter.updateData(filterWorkers("Welder"));
            } else if (checkedId == R.id.chip_ac) {
                adapter.updateData(filterWorkers("AC Technician"));
            } else if (checkedId == R.id.chip_construction) {
                adapter.updateData(filterWorkers("Construction worker"));
            }
        });

        EditText etSearch = findViewById(R.id.search_bar);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchWorkers(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btn_notifications).setOnClickListener(v -> 
            startActivity(new Intent(this, NotificationsActivity.class)));

        findViewById(R.id.btn_track_worker).setOnClickListener(v -> 
            startActivity(new Intent(this, TrackingActivity.class)));

        findViewById(R.id.btn_active_call).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(android.net.Uri.parse("tel:9876543210"));
            startActivity(intent);
        });

        setupBottomNavigation();
        updateDashboardUI();
    }

    private void updateDashboardUI() {
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String jobStatus = prefs.getString("job_status", "idle");
        
        android.view.View activeSection = findViewById(R.id.active_booking_section);
        if (activeSection != null) {
            activeSection.setVisibility("active".equals(jobStatus) ? android.view.View.VISIBLE : android.view.View.GONE);
        }

        String name = prefs.getString("user_name", "User");
        android.widget.TextView tvWelcome = findViewById(R.id.tv_welcome_name);
        if (tvWelcome != null) {
            tvWelcome.setText(getString(R.string.hello_name, name));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDashboardUI();
    }

    private void searchWorkers(String text) {
        List<Worker> filteredList = new ArrayList<>();
        for (Worker w : allWorkers) {
            if (w.getName().toLowerCase().contains(text.toLowerCase()) || 
                w.getSkill().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(w);
            }
        }
        adapter.updateData(filteredList);
    }

    private void setupData() {
        allWorkers.clear();
        
        // 1. Plumbers (8 workers)
        allWorkers.add(new Worker("Suresh Kumar", "Plumber", "4.8", "500", "HSR Layout", "9876543210", true));
        allWorkers.add(new Worker("Sunil Verma", "Plumber", "4.2", "450", "Whitefield", "9876543213", true));
        allWorkers.add(new Worker("Rahul Mane", "Plumber", "4.5", "550", "Koramangala", "9876543223", true));
        allWorkers.add(new Worker("Vignesh Rao", "Plumber", "4.7", "600", "Indiranagar", "9876543224", false));
        allWorkers.add(new Worker("Anand Teja", "Plumber", "4.3", "500", "BTM Layout", "9876543225", true));
        allWorkers.add(new Worker("Vinay Kulkarni", "Plumber", "4.6", "520", "Jayanagar", "9876543226", true));
        allWorkers.add(new Worker("Shivappa M", "Plumber", "4.4", "480", "Hebbal", "9876543276", true));
        allWorkers.add(new Worker("Nagaraj G", "Plumber", "4.1", "400", "Banashankari", "9876543277", true));

        // 2. Electricians (8 workers)
        allWorkers.add(new Worker("Ramesh Babu", "Electrician", "4.5", "600", "Indiranagar", "9876543211", true));
        allWorkers.add(new Worker("Deepak Rao", "Electrician", "4.9", "700", "BTM Layout", "9876543214", true));
        allWorkers.add(new Worker("Karthik Sharma", "Electrician", "4.7", "650", "HSR Layout", "9876543227", true));
        allWorkers.add(new Worker("Murali J", "Electrician", "4.4", "550", "Electronic City", "9876543228", true));
        allWorkers.add(new Worker("Santosh Patil", "Electrician", "4.8", "750", "Whitefield", "9876543229", false));
        allWorkers.add(new Worker("Kiran Bhaskar", "Electrician", "4.6", "600", "Koramangala", "9876543230", true));
        allWorkers.add(new Worker("Prashanth V", "Electrician", "4.3", "580", "Jayanagar", "9876543278", true));
        allWorkers.add(new Worker("Siddharth S", "Electrician", "4.7", "680", "Malleshwaram", "9876543279", true));

        // 3. Painters (8 workers)
        allWorkers.add(new Worker("Mahesh Singh", "Painter", "4.7", "800", "Koramangala", "9876543212", false));
        allWorkers.add(new Worker("Anil Das", "Painter", "4.5", "750", "Jayanagar", "9876543231", true));
        allWorkers.add(new Worker("Ravi G", "Painter", "4.3", "700", "BTM Layout", "9876543232", true));
        allWorkers.add(new Worker("Shankar Lal", "Painter", "4.8", "900", "Indiranagar", "9876543233", true));
        allWorkers.add(new Worker("Mohan V", "Painter", "4.4", "720", "HSR Layout", "9876543234", true));
        allWorkers.add(new Worker("Vicky Sam", "Painter", "4.6", "850", "Whitefield", "9876543235", true));
        allWorkers.add(new Worker("Naveen Babu", "Painter", "4.2", "650", "Yelahanka", "9876543280", true));
        allWorkers.add(new Worker("Harsha R", "Painter", "4.9", "1100", "Rajajinagar", "9876543281", true));

        // 4. Carpenters (8 workers)
        allWorkers.add(new Worker("Lokesh J", "Carpenter", "4.6", "750", "HSR Layout", "9876543215", true));
        allWorkers.add(new Worker("Manjunath K", "Carpenter", "4.5", "800", "BTM Layout", "9876543236", true));
        allWorkers.add(new Worker("Harish P", "Carpenter", "4.7", "850", "Koramangala", "9876543237", false));
        allWorkers.add(new Worker("Raghu S", "Carpenter", "4.4", "700", "Indiranagar", "9876543238", true));
        allWorkers.add(new Worker("Naveen R", "Carpenter", "4.8", "950", "Jayanagar", "9876543239", true));
        allWorkers.add(new Worker("Praveen G", "Carpenter", "4.3", "720", "Whitefield", "9876543240", true));
        allWorkers.add(new Worker("Lokesh Gowda", "Carpenter", "4.5", "780", "Hebbal", "9876543282", true));
        allWorkers.add(new Worker("Sandeep M", "Carpenter", "4.6", "820", "Bannerghatta", "9876543283", true));

        // 5. Gardeners (8 workers)
        allWorkers.add(new Worker("Ganesh M", "Gardener", "4.4", "400", "Koramangala", "9876543216", true));
        allWorkers.add(new Worker("Shivu B", "Gardener", "4.5", "450", "HSR Layout", "9876543241", true));
        allWorkers.add(new Worker("Kempaiah S", "Gardener", "4.2", "350", "BTM Layout", "9876543242", true));
        allWorkers.add(new Worker("Mallesh H", "Gardener", "4.6", "500", "Indiranagar", "9876543243", false));
        allWorkers.add(new Worker("Rangappa K", "Gardener", "4.7", "550", "Jayanagar", "9876543244", true));
        allWorkers.add(new Worker("Siddaiah J", "Gardener", "4.3", "420", "Whitefield", "9876543245", true));
        allWorkers.add(new Worker("Nanjappa G", "Gardener", "4.5", "440", "Yelahanka", "9876543284", true));
        allWorkers.add(new Worker("Puttaiah V", "Gardener", "4.4", "410", "Sahakara Nagar", "9876543285", true));

        // 6. Drivers (8 workers)
        allWorkers.add(new Worker("Prakash K", "Driver", "4.8", "900", "Indiranagar", "9876543217", false));
        allWorkers.add(new Worker("Srinivas M", "Driver", "4.7", "850", "BTM Layout", "9876543246", true));
        allWorkers.add(new Worker("Madhu S", "Driver", "4.5", "800", "Koramangala", "9876543247", true));
        allWorkers.add(new Worker("Chandra K", "Driver", "4.6", "820", "HSR Layout", "9876543248", true));
        allWorkers.add(new Worker("Ravi N", "Driver", "4.9", "1000", "Whitefield", "9876543249", true));
        allWorkers.add(new Worker("Appu P", "Driver", "4.4", "750", "Jayanagar", "9876543250", true));
        allWorkers.add(new Worker("Manjunath R", "Driver", "4.7", "880", "Electronic City", "9876543286", true));
        allWorkers.add(new Worker("Vijay C", "Driver", "4.6", "850", "Yeshwanthpur", "9876543287", true));

        // 7. Cleaners (8 workers)
        allWorkers.add(new Worker("Manju R", "Cleaner", "4.3", "350", "Whitefield", "9876543218", true));
        allWorkers.add(new Worker("Deepa S", "Cleaner", "4.5", "400", "HSR Layout", "9876543251", true));
        allWorkers.add(new Worker("Lakshmi K", "Cleaner", "4.2", "320", "Koramangala", "9876543252", true));
        allWorkers.add(new Worker("Radha V", "Cleaner", "4.6", "450", "Indiranagar", "9876543253", false));
        allWorkers.add(new Worker("Suma R", "Cleaner", "4.4", "380", "BTM Layout", "9876543254", true));
        allWorkers.add(new Worker("Geetha M", "Cleaner", "4.7", "500", "Jayanagar", "9876543255", true));
        allWorkers.add(new Worker("Bharathi P", "Cleaner", "4.1", "300", "Hebbal", "9876543288", true));
        allWorkers.add(new Worker("Shanta G", "Cleaner", "4.5", "420", "Banashankari", "9876543289", true));

        // 8. Masons (8 workers)
        allWorkers.add(new Worker("Somanna P", "Mason", "4.5", "850", "BTM Layout", "9876543219", true));
        allWorkers.add(new Worker("Basavaraj K", "Mason", "4.6", "900", "HSR Layout", "9876543256", true));
        allWorkers.add(new Worker("Ningappa S", "Mason", "4.4", "800", "Koramangala", "9876543257", false));
        allWorkers.add(new Worker("Dyavappa J", "Mason", "4.7", "950", "Indiranagar", "9876543258", true));
        allWorkers.add(new Worker("Hanumappa V", "Mason", "4.3", "750", "Whitefield", "9876543259", true));
        allWorkers.add(new Worker("Kenchappa G", "Mason", "4.8", "1000", "Jayanagar", "9876543260", true));
        allWorkers.add(new Worker("Mariyappa R", "Mason", "4.4", "820", "Yelahanka", "9876543290", true));
        allWorkers.add(new Worker("Rangaiah B", "Mason", "4.6", "880", "Sarjapur", "9876543291", true));

        // 9. Welders (8 workers)
        allWorkers.add(new Worker("Sharanu B", "Welder", "4.7", "950", "Electronic City", "9876543220", true));
        allWorkers.add(new Worker("Prabhu K", "Welder", "4.6", "900", "HSR Layout", "9876543261", true));
        allWorkers.add(new Worker("Omkar S", "Welder", "4.5", "850", "BTM Layout", "9876543262", true));
        allWorkers.add(new Worker("Arjun T", "Welder", "4.8", "1000", "Indiranagar", "9876543263", false));
        allWorkers.add(new Worker("Bharat R", "Welder", "4.4", "800", "Koramangala", "9876543264", true));
        allWorkers.add(new Worker("Vicky S", "Welder", "4.7", "950", "Whitefield", "9876543265", true));
        allWorkers.add(new Worker("Kiran K", "Welder", "4.3", "780", "Malleshwaram", "9876543292", true));
        allWorkers.add(new Worker("Sunil G", "Welder", "4.6", "920", "Hebbal", "9876543293", true));

        // 10. AC Technicians (8 workers)
        allWorkers.add(new Worker("Arun T", "AC Technician", "4.9", "1200", "HSR Layout", "9876543221", true));
        allWorkers.add(new Worker("Salman K", "AC Technician", "4.8", "1100", "BTM Layout", "9876543266", true));
        allWorkers.add(new Worker("Irfan S", "AC Technician", "4.7", "1000", "Indiranagar", "9876543267", true));
        allWorkers.add(new Worker("Sameer A", "AC Technician", "4.6", "950", "Koramangala", "9876543268", false));
        allWorkers.add(new Worker("Zaid H", "AC Technician", "4.9", "1300", "Whitefield", "9876543269", true));
        allWorkers.add(new Worker("Feroz M", "AC Technician", "4.5", "900", "Jayanagar", "9876543270", true));
        allWorkers.add(new Worker("Imran P", "AC Technician", "4.7", "1150", "Electronic City", "9876543294", true));
        allWorkers.add(new Worker("Shahid V", "AC Technician", "4.8", "1250", "Sahakara Nagar", "9876543295", true));

        // 11. Construction Workers (8 workers)
        allWorkers.add(new Worker("Basava H", "Construction worker", "4.4", "650", "Sarjapur", "9876543222", true));
        allWorkers.add(new Worker("Thimmaiah K", "Construction worker", "4.5", "700", "HSR Layout", "9876543271", true));
        allWorkers.add(new Worker("Marappa S", "Construction worker", "4.3", "600", "BTM Layout", "9876543272", true));
        allWorkers.add(new Worker("Yelappa G", "Construction worker", "4.6", "750", "Koramangala", "9876543273", false));
        allWorkers.add(new Worker("Kenchaiah V", "Construction worker", "4.7", "800", "Indiranagar", "9876543274", true));
        allWorkers.add(new Worker("Gundaiah B", "Construction worker", "4.2", "550", "Whitefield", "9876543275", true));
        allWorkers.add(new Worker("Mallaiah R", "Construction worker", "4.5", "720", "Hebbal", "9876543296", true));
        allWorkers.add(new Worker("Lakshmaiah G", "Construction worker", "4.4", "680", "Banashankari", "9876543297", true));
    }

    private List<Worker> filterWorkers(String skill) {
        List<Worker> filtered = new ArrayList<>();
        for (Worker w : allWorkers) {
            if (w.getSkill().equalsIgnoreCase(skill)) {
                filtered.add(w);
            }
        }
        return filtered;
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) return true;
            if (itemId == R.id.nav_bookings) {
                startActivity(new Intent(this, BookingsActivity.class).setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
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
