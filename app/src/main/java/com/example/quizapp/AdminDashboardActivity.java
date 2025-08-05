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

public class AdminDashboardActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private Cursor cursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        dbHelper = new DatabaseHelper(this);
        ListView listView = findViewById(R.id.listView);

        // Initialize the "Add Quiz" button
        Button addQuizButton = findViewById(R.id.addQuiz);
        addQuizButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to the AddQuizActivity
                startActivity(new Intent(AdminDashboardActivity.this, AddQuizActivity.class));
            }
        });

        // Include the _id column in the query
        String query = "SELECT " + TABLE_USERS + "." + KEY_ID + " AS _id, " +
                TABLE_USERS + "." + KEY_USERNAME + ", " +
                TABLE_SCORES + "." + KEY_SCORE + ", " +
                TABLE_SCORES + "." + KEY_DATE +
                " FROM " + TABLE_USERS +
                " LEFT JOIN " + TABLE_SCORES +
                " ON " + TABLE_USERS + "." + KEY_ID + " = " + TABLE_SCORES + "." + KEY_USER_ID;

        cursor = dbHelper.getReadableDatabase().rawQuery(query, null);

        // Log the query and column names
        Log.d("AdminDashboardActivity", "Query: " + query);
        if (cursor != null) {
            Log.d("AdminDashboardActivity", "Columns: " + Arrays.toString(cursor.getColumnNames()));
            while (cursor.moveToNext()) {
                @SuppressLint("Range") String username = cursor.getString(cursor.getColumnIndex(KEY_USERNAME));
                @SuppressLint("Range") int score = cursor.getInt(cursor.getColumnIndex(KEY_SCORE));
                @SuppressLint("Range") String date = cursor.getString(cursor.getColumnIndex(KEY_DATE));
                Log.d("AdminDashboardActivity", "Username: " + username + ", Score: " + score + ", Date: " + date);
            }
        }

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No data found", Toast.LENGTH_SHORT).show();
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
        );

        // Set the adapter
        listView.setAdapter(adapter);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cursor != null) {
            cursor.close();
        }
    }
}