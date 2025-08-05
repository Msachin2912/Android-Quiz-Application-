package com.example.quizapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;

import static com.example.quizapp.DatabaseHelper.KEY_DATE;
import static com.example.quizapp.DatabaseHelper.KEY_ID;
import static com.example.quizapp.DatabaseHelper.KEY_SCORE;
import static com.example.quizapp.DatabaseHelper.KEY_USERNAME;
import static com.example.quizapp.DatabaseHelper.KEY_USER_ID;
import static com.example.quizapp.DatabaseHelper.TABLE_SCORES;
import static com.example.quizapp.DatabaseHelper.TABLE_USERS;

public class UserDashboardActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        dbHelper = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("USER_ID", -1);

        // Initialize the "Take Quiz" button
        Button takeQuizButton = findViewById(R.id.takeQuiz);
        takeQuizButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to the QuizActivity
                Intent intent = new Intent(UserDashboardActivity.this, QuizActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
            }
        });

        ListView listView = findViewById(R.id.listView);

        // Include the _id column in the query
        String query = "SELECT " + TABLE_SCORES + "." + KEY_ID + " AS _id, " +
                TABLE_USERS + "." + KEY_USERNAME + ", " +
                TABLE_SCORES + "." + KEY_SCORE + ", " +
                TABLE_SCORES + "." + KEY_DATE +
                " FROM " + TABLE_SCORES +
                " LEFT JOIN " + TABLE_USERS +
                " ON " + TABLE_SCORES + "." + KEY_USER_ID + " = " + TABLE_USERS + "." + KEY_ID +
                " WHERE " + TABLE_SCORES + "." + KEY_USER_ID + " = " + userId;

        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(query, null);

        // Log the query and column names
        Log.d("UserDashboardActivity", "Query: " + query);
        if (cursor != null) {
            Log.d("UserDashboardActivity", "Columns: " + Arrays.toString(cursor.getColumnNames()));
            while (cursor.moveToNext()) {
                @SuppressLint("Range") String username = cursor.getString(cursor.getColumnIndex(KEY_USERNAME));
                @SuppressLint("Range") int score = cursor.getInt(cursor.getColumnIndex(KEY_SCORE));
                @SuppressLint("Range") String date = cursor.getString(cursor.getColumnIndex(KEY_DATE));
                Log.d("UserDashboardActivity", "Username: " + username + ", Score: " + score + ", Date: " + date);
            }
        }

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No scores found", Toast.LENGTH_SHORT).show();
        }

        // Define the columns to display
        String[] from = new String[]{KEY_USERNAME, KEY_SCORE, KEY_DATE};
        int[] to = new int[]{R.id.username, R.id.score, R.id.date};

        // Create the adapter
        SimpleCursorAdapter adapter = new SimpleCursorAdapter(
                this,
                R.layout.list_item,
                cursor,
                from,
                to,
                0
        ) {
            @Override
            public void setViewText(TextView v, String text) {
                // Format the score as "Score: X"
                if (v.getId() == R.id.score) {
                    text = "Score: " + text;
                }
                super.setViewText(v, text);
            }
        };

        // Set the adapter
        listView.setAdapter(adapter);
    }
}