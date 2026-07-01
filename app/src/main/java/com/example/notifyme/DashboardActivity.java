package com.example.notifyme;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class DashboardActivity extends AppCompatActivity {
    Button addLectureBtn;
    ListView lectureListView;
    String userEmail;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        addLectureBtn = findViewById(R.id.addLectureBtn);
        lectureListView = findViewById(R.id.lectureListView);
        db = new DatabaseHelper(this);

        userEmail = getIntent().getStringExtra("email");

        addLectureBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddLectureActivity.class);
            intent.putExtra("email", userEmail);
            startActivity(intent);
        });

        showUpcomingLectures();
    }

    private void showUpcomingLectures() {
        List<String> lectureList = db.getLectures(userEmail);

        if (lectureList.isEmpty()) {
            lectureList.add("No upcoming lectures");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                lectureList
        );
        lectureListView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        showUpcomingLectures();
    }
}