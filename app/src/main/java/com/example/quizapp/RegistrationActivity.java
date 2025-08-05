package com.example.quizapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegistrationActivity extends AppCompatActivity {
    private EditText usernameEditText, passwordEditText;
    private RadioGroup roleRadioGroup;
    private Button registerButton;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        usernameEditText = findViewById(R.id.username);
        passwordEditText = findViewById(R.id.password);
        roleRadioGroup = findViewById(R.id.role);
        registerButton = findViewById(R.id.register);
        dbHelper = new DatabaseHelper(this);

        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = usernameEditText.getText().toString();
                String password = passwordEditText.getText().toString();
                int selectedRoleId = roleRadioGroup.getCheckedRadioButtonId();
                RadioButton selectedRoleButton = findViewById(selectedRoleId);
                String role = selectedRoleButton.getText().toString().toLowerCase();

                if (validateRegistration(username, password, role)) {
                    if (dbHelper.isUsernameTaken(username)) {
                        Toast.makeText(RegistrationActivity.this, "Username already taken", Toast.LENGTH_SHORT).show();
                    } else {
                        long userId = dbHelper.addUser(username, password, role);
                        if (userId != -1) {
                            Toast.makeText(RegistrationActivity.this, "Registration successful", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(RegistrationActivity.this, MainActivity.class));
                            finish();
                        } else {
                            Toast.makeText(RegistrationActivity.this, "Registration failed", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
        });
    }

    private boolean validateRegistration(String username, String password, String role) {
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (!role.equals("admin") && !role.equals("user")) {
            Toast.makeText(this, "Invalid role selected", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
}