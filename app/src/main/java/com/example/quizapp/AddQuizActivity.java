package com.example.quizapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddQuizActivity extends AppCompatActivity {
    private EditText questionEditText, option1EditText, option2EditText, option3EditText, option4EditText;
    private RadioGroup correctAnswerRadioGroup;
    private Button addQuizButton;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_quiz);

        questionEditText = findViewById(R.id.question);
        option1EditText = findViewById(R.id.option1);
        option2EditText = findViewById(R.id.option2);
        option3EditText = findViewById(R.id.option3);
        option4EditText = findViewById(R.id.option4);
        correctAnswerRadioGroup = findViewById(R.id.correctAnswer);
        addQuizButton = findViewById(R.id.addQuiz);
        dbHelper = new DatabaseHelper(this);

        addQuizButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String question = questionEditText.getText().toString();
                String option1 = option1EditText.getText().toString();
                String option2 = option2EditText.getText().toString();
                String option3 = option3EditText.getText().toString();
                String option4 = option4EditText.getText().toString();
                int correctAnswerId = correctAnswerRadioGroup.getCheckedRadioButtonId();
                RadioButton correctAnswerButton = findViewById(correctAnswerId);
                int correctAnswer = correctAnswerRadioGroup.indexOfChild(correctAnswerButton);

                if (validateQuiz(question, option1, option2, option3, option4, correctAnswer)) {
                    long quizId = dbHelper.addQuiz(question, option1, option2, option3, option4, correctAnswer);
                    if (quizId != -1) {
                        Toast.makeText(AddQuizActivity.this, "Quiz added successfully", Toast.LENGTH_SHORT).show();
                        clearForm();
                    } else {
                        Toast.makeText(AddQuizActivity.this, "Failed to add quiz", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private boolean validateQuiz(String question, String option1, String option2, String option3, String option4, int correctAnswer) {
        if (question.isEmpty() || option1.isEmpty() || option2.isEmpty() || option3.isEmpty() || option4.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (correctAnswer < 0 || correctAnswer > 3) {
            Toast.makeText(this, "Please select a correct answer", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void clearForm() {
        questionEditText.setText("");
        option1EditText.setText("");
        option2EditText.setText("");
        option3EditText.setText("");
        option4EditText.setText("");
        correctAnswerRadioGroup.clearCheck();
    }
}