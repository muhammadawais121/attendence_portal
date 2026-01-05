package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "AttendancePortal.db";
    public static final String[] SUBJECTS = {"Web Development", "Mobile App", "DSA", "Urdu", "English"};

    // Define fixed total lectures per semester
    public static final int TOTAL_LECTURES_PER_SEMESTER = 30;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, 2);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        db.execSQL("CREATE TABLE users(username TEXT PRIMARY KEY, password TEXT, role TEXT)");

        // Create Attendance Table
        db.execSQL("CREATE TABLE attendance(id INTEGER PRIMARY KEY AUTOINCREMENT, student_username TEXT, subject TEXT, total_classes INTEGER, classes_attended INTEGER)");

        // Create default Teacher Account
        db.execSQL("INSERT INTO users VALUES('teacher1', 'admin', 'teacher')");

        // Create 15 Default Students Account
        for(int i = 1; i <= 15; i++) {
            String studentName = "student" + i;
            db.execSQL("INSERT INTO users VALUES('" + studentName + "', '1234', 'student')");

            for(String sub : SUBJECTS) {
                // Initialize: Total is 30, Attended is 0
                db.execSQL("INSERT INTO attendance(student_username, subject, total_classes, classes_attended) VALUES('" + studentName + "', '" + sub + "', " + TOTAL_LECTURES_PER_SEMESTER + ", 0)");
            }
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS attendance");
        onCreate(db);
    }

    // --- LOGIN & PASSWORD METHODS ---

    public String checkLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT role FROM users WHERE username=? AND password=?", new String[]{username, password});
        if (cursor.getCount() > 0) {
            cursor.moveToFirst();
            String role = cursor.getString(0);
            cursor.close();
            return role;
        }
        return "";
    }

    public boolean updatePassword(String username, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("password", newPassword);
        long result = db.update("users", contentValues, "username=?", new String[]{username});
        return result != -1;
    }

    // --- NEW: REGISTER USER METHOD ---
    public boolean registerUser(String username, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("username", username);
        contentValues.put("password", password);
        contentValues.put("role", role);

        long result = db.insert("users", null, contentValues);

        // If the new user is a STUDENT, we must automatically create their attendance rows
        if(result != -1 && role.equals("student")) {
            for(String sub : SUBJECTS) {
                ContentValues attValues = new ContentValues();
                attValues.put("student_username", username);
                attValues.put("subject", sub);
                attValues.put("total_classes", TOTAL_LECTURES_PER_SEMESTER);
                attValues.put("classes_attended", 0);
                db.insert("attendance", null, attValues);
            }
        }

        return result != -1; // Returns true if insert was successful
    }

    // --- ATTENDANCE METHODS ---

    public int getAttendedClasses(String studentName, String subject) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT classes_attended FROM attendance WHERE student_username=? AND subject=?", new String[]{studentName, subject});
        if(cursor.moveToFirst()){
            int attended = cursor.getInt(0);
            cursor.close();
            return attended;
        }
        return 0;
    }

    public boolean markSubjectAttendance(String studentName, String subject, boolean isPresent) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Check if student exists
        Cursor c = db.rawQuery("SELECT * FROM users WHERE username=?", new String[]{studentName});
        if(c.getCount() == 0) {
            c.close();
            return false;
        }
        c.close();

        // Get current attended count
        int currentAttended = getAttendedClasses(studentName, subject);
        int newAttended = currentAttended;

        if(isPresent) {
            // Only increase if below 30
            if(newAttended < TOTAL_LECTURES_PER_SEMESTER) {
                newAttended++;
            }
        }

        ContentValues cv = new ContentValues();
        cv.put("classes_attended", newAttended);

        int result = db.update("attendance", cv, "student_username=? AND subject=?", new String[]{studentName, subject});
        return result > 0;
    }

    // --- RESET SEMESTER FUNCTION (For Teacher) ---
    public void resetSemester() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE attendance SET classes_attended = 0");
    }
}
