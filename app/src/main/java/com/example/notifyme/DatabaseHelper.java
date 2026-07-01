package com.example.notifyme;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "notifyme.db";
    private static final int DATABASE_VERSION = 1;

    // User table
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_PASSWORD = "password";

    // Lectures table
    private static final String TABLE_LECTURES = "lectures";
    private static final String COL_ID = "id";
    private static final String COL_SUBJECT = "subject";
    private static final String COL_TIME = "time"; // Stored as hh:mm a
    private static final String COL_FACULTY = "faculty";
    private static final String COL_LOCATION = "location";
    private static final String COL_LECTURE_EMAIL = "email"; // user email foreign key

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + "("
                + COL_USER_EMAIL + " TEXT PRIMARY KEY, "
                + COL_USER_PASSWORD + " TEXT)";
        db.execSQL(createUsersTable);

        String createLecturesTable = "CREATE TABLE " + TABLE_LECTURES + "("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SUBJECT + " TEXT, "
                + COL_TIME + " TEXT, "
                + COL_FACULTY + " TEXT, "
                + COL_LOCATION + " TEXT, "
                + COL_LECTURE_EMAIL + " TEXT)";
        db.execSQL(createLecturesTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LECTURES);
        onCreate(db);
    }

    // Add user
    public boolean registerUser(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_EMAIL, email);
        values.put(COL_USER_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    // Check login
    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COL_USER_EMAIL},
                COL_USER_EMAIL + "=? AND " + COL_USER_PASSWORD + "=?",
                new String[]{email, password}, null, null, null);
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    // Add lecture
    public boolean addLecture(String email, String subject, String datetime, String faculty, String location) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_LECTURE_EMAIL, email);
        values.put(COL_SUBJECT, subject);
        values.put(COL_TIME, datetime); // store full date+time
        values.put(COL_FACULTY, faculty);
        values.put(COL_LOCATION, location);
        long result = db.insert(TABLE_LECTURES, null, values);
        return result != -1;
    }

    // Get upcoming lectures only
    public List<String> getLectures(String email) {
        List<String> lectureList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_LECTURES,
                null,
                COL_LECTURE_EMAIL + "=?",
                new String[]{email}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String subject = cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT));
                String time = cursor.getString(cursor.getColumnIndexOrThrow(COL_TIME));
                String faculty = cursor.getString(cursor.getColumnIndexOrThrow(COL_FACULTY));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION));

                if (isUpcoming(time)) {
                    lectureList.add(subject + " at " + time + "\nFaculty: " + faculty + ", Location: " + location);
                }
            } while (cursor.moveToNext());
            cursor.close();
        }

        return lectureList;
    }

    // Helper: Check if lecture time is in the future today
    private boolean isUpcoming(String datetime) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            Date lectureDate = sdf.parse(datetime);
            return lectureDate != null && lectureDate.after(new Date());
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}