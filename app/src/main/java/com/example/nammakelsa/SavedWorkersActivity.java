package com.example.nammakelsa;

import android.os.Bundle;
import android.view.View;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class SavedWorkersActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_workers);

        findViewById(R.id.btn_back_saved).setOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rv_saved_workers);
        rv.setLayoutManager(new LinearLayoutManager(this));

        List<Worker> savedList = new ArrayList<>();
        savedList.add(new Worker("Suresh Kumar", "Plumber", "4.8", "500", "HSR Layout", "9876543210", true));
        savedList.add(new Worker("Deepak Rao", "Electrician", "4.9", "700", "BTM Layout", "9876543214", true));
        savedList.add(new Worker("Arun T", "AC Technician", "4.9", "1200", "HSR Layout", "9876543221", true));

        WorkerAdapter adapter = new WorkerAdapter(savedList);
        rv.setAdapter(adapter);

        if (savedList.isEmpty()) {
            findViewById(R.id.layout_empty_saved).setVisibility(View.VISIBLE);
        }
    }
}
