package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText usernameInput, passwordInput;
    Button loginBtn, goToSignupBtn; // Button variables
    TextView forgotPassLink;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Database
        db = new DatabaseHelper(this);

        // Connect XML elements to Java variables
        usernameInput = findViewById(R.id.username);
        passwordInput = findViewById(R.id.password);
        loginBtn = findViewById(R.id.loginBtn);
        goToSignupBtn = findViewById(R.id.goToSignupBtn); // New Sign Up Button
        forgotPassLink = findViewById(R.id.forgotPass);

        // --- LOGIN BUTTON LOGIC ---
        loginBtn.setOnClickListener(v -> {
            String user = usernameInput.getText().toString().trim();
            String pass = passwordInput.getText().toString().trim();

            if(user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please enter username and password", Toast.LENGTH_SHORT).show();
            } else {
                String role = db.checkLogin(user, pass);

                if(role.equals("student")) {
                    // Go to Student Dashboard
                    Intent intent = new Intent(MainActivity.this, StudentActivity.class);
                    intent.putExtra("USERNAME", user);
                    startActivity(intent);
                } else if (role.equals("teacher")) {
                    // Go to Teacher Dashboard
                    startActivity(new Intent(MainActivity.this, TeacherActivity.class));
                } else {
                    Toast.makeText(MainActivity.this, "Invalid Credentials", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // --- SIGN UP BUTTON LOGIC (NEW) ---
        goToSignupBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SignupActivity.class);
            startActivity(intent);
        });

        // --- FORGOT PASSWORD LOGIC ---
        forgotPassLink.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ForgotPasswordActivity.class))
        );
    }
}
