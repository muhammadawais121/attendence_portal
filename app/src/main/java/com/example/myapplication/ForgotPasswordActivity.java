package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        DatabaseHelper db = new DatabaseHelper(this);
        EditText user = findViewById(R.id.resetUser);
        EditText pass = findViewById(R.id.resetPass);
        Button btn = findViewById(R.id.resetBtn);

        btn.setOnClickListener(v -> {
            if(db.updatePassword(user.getText().toString(), pass.getText().toString())){
                Toast.makeText(this, "Password Reset!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
