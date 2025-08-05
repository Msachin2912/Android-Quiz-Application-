package com.example.quizapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class QuizActivity extends AppCompatActivity {
    private TextView questionTextView;
    private RadioGroup optionsRadioGroup;
    private Button nextButton;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private int userId;
    private Cursor quizCursor;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        questionTextView = findViewById(R.id.question);
        optionsRadioGroup = findViewById(R.id.options);
        nextButton = findViewById(R.id.next);
        userId = getIntent().getIntExtra("USER_ID", -1);
        dbHelper = new DatabaseHelper(this);

        quizCursor = dbHelper.getAllQuizzes();
        loadQuestion();

        nextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int selectedId = optionsRadioGroup.getCheckedRadioButtonId();
                if (selectedId != -1) {
                    RadioButton selectedRadioButton = findViewById(selectedId);
                    int selectedIndex = optionsRadioGroup.indexOfChild(selectedRadioButton);
                    @SuppressLint("Range") int correctAnswer = quizCursor.getInt(quizCursor.getColumnIndex("correct_answer"));
                    if (selectedIndex == correctAnswer) {
                        score++;
                    }
                    currentQuestionIndex++;
                    if (currentQuestionIndex < quizCursor.getCount()) {
                        loadQuestion();
                    } else {
                        // Save score and go back to user dashboard
                        dbHelper.addScore(userId, score);
                        Intent intent = new Intent(QuizActivity.this, UserDashboardActivity.class);
                        intent.putExtra("USER_ID", userId);
                        startActivity(intent);
                        finish();
                    }
                }
            }
        });
    }

    @SuppressLint("Range")
    private void loadQuestion() {
        if (quizCursor.moveToPosition(currentQuestionIndex)) {
            questionTextView.setText(quizCursor.getString(quizCursor.getColumnIndex("question")));
            optionsRadioGroup.removeAllViews();
            @SuppressLint("Range") String[] options = {
                    quizCursor.getString(quizCursor.getColumnIndex("option1")),
                    quizCursor.getString(quizCursor.getColumnIndex("option2")),
                    quizCursor.getString(quizCursor.getColumnIndex("option3")),
                    quizCursor.getString(quizCursor.getColumnIndex("option4"))
            };
            for (String option : options) {
                RadioButton radioButton = new RadioButton(this);
                radioButton.setText(option);
                optionsRadioGroup.addView(radioButton);
            }
        }
    }
}