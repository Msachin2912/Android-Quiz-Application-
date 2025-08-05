package com.example.quizapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private Button registerButton;
    private EditText usernameEditText, passwordEditText;
    private Button loginButton;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        usernameEditText = findViewById(R.id.username);
        passwordEditText = findViewById(R.id.password);
        loginButton = findViewById(R.id.login);
        dbHelper = new DatabaseHelper(this);
        registerButton = findViewById(R.id.register);

        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, RegistrationActivity.class));
            }
        });

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = usernameEditText.getText().toString();
                String password = passwordEditText.getText().toString();

                if (validateLogin(username, password)) {
                    Log.d("MainActivity", "Username: " + username);
                    Log.d("MainActivity", "Password: " + password);

                    Cursor cursor = dbHelper.getUser(username, password);
                    if (cursor != null) {
                        Log.d("MainActivity", "Cursor size: " + cursor.getCount());
                        if (cursor.moveToFirst()) {
                            @SuppressLint("Range") String role = cursor.getString(cursor.getColumnIndex("role"));
                            @SuppressLint("Range") int userId = cursor.getInt(cursor.getColumnIndex("id"));
                            Log.d("MainActivity", "Role: " + role);
                            Log.d("MainActivity", "User ID: " + userId);

                            if (role.equals("admin")) {
                                startActivity(new Intent(MainActivity.this, AdminDashboardActivity.class));
                            } else {
                                Intent intent = new Intent(MainActivity.this, UserDashboardActivity.class);
                                intent.putExtra("USER_ID", userId);
                                startActivity(intent);
                            }
                        } else {
                            Toast.makeText(MainActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show();
                        }
                        cursor.close(); // Always close the cursor
                    } else {
                        Toast.makeText(MainActivity.this, "Database error", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private boolean validateLogin(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
}