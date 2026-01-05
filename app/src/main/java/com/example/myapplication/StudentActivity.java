package com.example.myapplication;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class StudentActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student);

        DatabaseHelper db = new DatabaseHelper(this);
        LinearLayout container = findViewById(R.id.statsContainer);
        TextView welcomeText = findViewById(R.id.studentHeader);

        String username = getIntent().getStringExtra("USERNAME");
        welcomeText.setText("Dashboard: " + username);

        // Fixed Total
        int totalLectures = DatabaseHelper.TOTAL_LECTURES_PER_SEMESTER;

        for (String subject : DatabaseHelper.SUBJECTS) {
            // Get only the attended count
            int attended = db.getAttendedClasses(username, subject);

            // Calculate percentage based on fixed 30
            float percent = ((float) attended / totalLectures) * 100;

            // --- UI CARD CREATION ---
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(30, 30, 30, 30);
            card.setBackgroundColor(Color.parseColor("#E3F2FD"));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 20);
            card.setLayoutParams(params);

            TextView subName = new TextView(this);
            subName.setText(subject);
            subName.setTextSize(20);
            subName.setTextColor(Color.BLACK);
            subName.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView subDetails = new TextView(this);
            // SHOW: Attended out of 30
            subDetails.setText("Attended: " + attended + " / " + totalLectures);
            subDetails.setTextSize(16);
            subDetails.setTextColor(Color.DKGRAY);

            TextView subPercent = new TextView(this);
            subPercent.setText(String.format("%.1f", percent) + "%");
            subPercent.setTextSize(24);
            subPercent.setGravity(Gravity.END);

            if(percent < 75) subPercent.setTextColor(Color.RED);
            else subPercent.setTextColor(Color.parseColor("#2E7D32"));

            card.addView(subName);
            card.addView(subDetails);
            card.addView(subPercent);

            container.addView(card);
        }
    }
}
