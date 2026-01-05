package com.example.myapplication;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog; // Import this for the popup
import androidx.appcompat.app.AppCompatActivity;

public class TeacherActivity extends AppCompatActivity {

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher);

        db = new DatabaseHelper(this);
        EditText studentName = findViewById(R.id.studentInput);
        Spinner subjectSpinner = findViewById(R.id.subjectSpinner);
        Button presentBtn = findViewById(R.id.presentBtn);
        Button checkBtn = findViewById(R.id.absentBtn);

        // NEW: The restricted button
        Button resetAllBtn = findViewById(R.id.resetAllBtn);

        checkBtn.setText("CHECK CURRENT STATUS");
        presentBtn.setText("MARK PRESENT (+1)");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, DatabaseHelper.SUBJECTS);
        subjectSpinner.setAdapter(adapter);

        presentBtn.setOnClickListener(v -> update(db, studentName, subjectSpinner, true));
        checkBtn.setOnClickListener(v -> checkStatus(db, studentName, subjectSpinner));

        // --- NEW TEACHER-ONLY RESET LOGIC ---
        resetAllBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Start New Semester?")
                    .setMessage("WARNING: This will set attendance to 0 for ALL students.\n\nUsernames and Passwords will remain saved.")
                    .setPositiveButton("YES, RESET", (dialog, which) -> {
                        db.resetSemester(); // Calls the new safe method
                        Toast.makeText(this, "Semester Reset! All students are at 0/30.", Toast.LENGTH_LONG).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void checkStatus(DatabaseHelper db, EditText nameInput, Spinner spinner) {
        String name = nameInput.getText().toString().trim();
        String subject = spinner.getSelectedItem().toString();

        if(name.isEmpty()) {
            Toast.makeText(this, "Enter student ID", Toast.LENGTH_SHORT).show();
            return;
        }

        int attended = db.getAttendedClasses(name, subject);
        int total = DatabaseHelper.TOTAL_LECTURES_PER_SEMESTER;

        Toast.makeText(this, name + " in " + subject + ": " + attended + "/" + total, Toast.LENGTH_LONG).show();
    }

    private void update(DatabaseHelper db, EditText nameInput, Spinner spinner, boolean isPresent) {
        String name = nameInput.getText().toString().trim();
        String subject = spinner.getSelectedItem().toString();

        if(name.isEmpty()) {
            Toast.makeText(this, "Enter student ID", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = db.markSubjectAttendance(name, subject, isPresent);
        if(success) {
            int attended = db.getAttendedClasses(name, subject);
            Toast.makeText(this, "Updated! Now: " + attended + "/30", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Student not found!", Toast.LENGTH_SHORT).show();
        }
    }
}
