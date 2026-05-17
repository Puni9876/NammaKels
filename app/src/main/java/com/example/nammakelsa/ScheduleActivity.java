package com.example.nammakelsa;

import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ScheduleActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule);

        findViewById(R.id.btn_back_schedule).setOnClickListener(v -> finish());

        CalendarView calendarView = findViewById(R.id.calendar_view);
        TextView tvSelectedDate = findViewById(R.id.tv_selected_date);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            Calendar calendar = Calendar.getInstance();
            calendar.set(year, month, dayOfMonth);
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            String dateString = sdf.format(calendar.getTime());
            tvSelectedDate.setText(getString(R.string.schedule_for, dateString));
        });
    }
}
