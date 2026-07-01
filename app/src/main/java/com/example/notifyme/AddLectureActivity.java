package com.example.notifyme;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class AddLectureActivity extends AppCompatActivity {

    private static final String TAG = "AddLectureActivity";

    EditText subjectInput, facultyInput, locationInput, timeEditText;
    Button saveBtn;
    DatabaseHelper db;
    String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_lecture);

        subjectInput = findViewById(R.id.subjectInput);
        facultyInput = findViewById(R.id.facultyInput);
        locationInput = findViewById(R.id.locationInput);
        timeEditText = findViewById(R.id.timeEditText);
        saveBtn = findViewById(R.id.saveBtn);
        db = new DatabaseHelper(this);
        email = getIntent().getStringExtra("email");

        // Request notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        // Time picker dialog
        timeEditText.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            new TimePickerDialog(
                    AddLectureActivity.this,
                    (view, hourOfDay, minute1) -> {
                        String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute1);
                        timeEditText.setText(time);
                    },
                    hour, minute, true
            ).show();
        });

        // Save button click
        saveBtn.setOnClickListener(v -> {
            String subject = subjectInput.getText().toString().trim();
            String faculty = facultyInput.getText().toString().trim();
            String location = locationInput.getText().toString().trim();
            String time = timeEditText.getText().toString().trim();

            if (subject.isEmpty() || faculty.isEmpty() || location.isEmpty() || time.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String datetime = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(new Date()) + " " + time;

            db.addLecture(email, subject, datetime, faculty, location);

            scheduleNotification(subject, faculty, location, datetime);

            Toast.makeText(this, "Lecture added & notification scheduled", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void scheduleNotification(String subject, String faculty, String location, String datetime) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            Date lectureDate = sdf.parse(datetime);
            if (lectureDate == null) return;

            Calendar lectureCal = Calendar.getInstance();
            lectureCal.setTime(lectureDate);

            // Subtract 5 minutes for pre-lecture notification
            lectureCal.add(Calendar.MINUTE, -5);

            if (lectureCal.before(Calendar.getInstance())) {
                Toast.makeText(this, "Lecture time already passed", Toast.LENGTH_SHORT).show();
                return;
            }

            // Exact alarm permission check for Android 12+
            AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (!am.canScheduleExactAlarms()) {
                    Toast.makeText(this, "Please grant exact alarm permission", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                    return;
                }
            }

            Intent intent = new Intent(this, NotificationReceiver.class);
            intent.putExtra("subject", subject);
            intent.putExtra("faculty", faculty);
            intent.putExtra("location", location);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this,
                    (int) System.currentTimeMillis(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            if (am != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            lectureCal.getTimeInMillis(),
                            pendingIntent
                    );
                } else {
                    am.setExact(
                            AlarmManager.RTC_WAKEUP,
                            lectureCal.getTimeInMillis(),
                            pendingIntent
                    );
                }
                Log.d(TAG, "Notification scheduled for: " + lectureCal.getTime());
            }

        } catch (ParseException e) {
            Log.e(TAG, "Date parse error: " + e.getMessage(), e);
        } catch (SecurityException e) {
            Log.e(TAG, "Exact alarm not permitted: " + e.getMessage(), e);
            Toast.makeText(this, "Exact alarm not permitted", Toast.LENGTH_SHORT).show();
        }
    }
}