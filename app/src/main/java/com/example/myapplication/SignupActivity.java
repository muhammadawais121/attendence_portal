package com.example.myapplication;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SignupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        DatabaseHelper db = new DatabaseHelper(this);
        EditText user = findViewById(R.id.signupUser);
        EditText pass = findViewById(R.id.signupPass);
        Spinner roleSpinner = findViewById(R.id.roleSpinner);
        Button signupBtn = findViewById(R.id.signupBtn);

        // Setup Role Dropdown (Student or Teacher)
        String[] roles = {"student", "teacher"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roles);
        roleSpinner.setAdapter(adapter);

        signupBtn.setOnClickListener(v -> {
            String username = user.getText().toString().trim();
            String password = pass.getText().toString().trim();
            String role = roleSpinner.getSelectedItem().toString();

            if(username.equals("") || password.equals("")) {
                Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
            } else {
                // Check if user already exists (using checkLogin logic or create a new check method)
                // For simplicity, we try to insert. If unique constraint fails, it returns false.
                boolean isInserted = db.registerUser(username, password, role);

                if(isInserted) {
                    Toast.makeText(this, "Registered Successfully!", Toast.LENGTH_SHORT).show();
                    finish(); // Go back to Login Page
                } else {
                    Toast.makeText(this, "User already exists!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
