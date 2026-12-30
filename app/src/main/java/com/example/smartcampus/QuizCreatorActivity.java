package com.example.smartcampus;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class QuizCreatorActivity extends AppCompatActivity {

    private EditText etSubjectName, etQuestion, etOpt1, etOpt2, etOpt3, etOpt4, etCorrectAns;
    private Button btnAddQuestion, btnSaveQuiz;
    private TextView tvAddedCount;

    private List<Question1> questionsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_creator);

        etSubjectName = findViewById(R.id.et_subject_name);
        etQuestion = findViewById(R.id.et_question);
        etOpt1 = findViewById(R.id.et_opt1);
        etOpt2 = findViewById(R.id.et_opt2);
        etOpt3 = findViewById(R.id.et_opt3);
        etOpt4 = findViewById(R.id.et_opt4);
        etCorrectAns = findViewById(R.id.et_correct_ans);
        btnAddQuestion = findViewById(R.id.btn_add_question);
        btnSaveQuiz = findViewById(R.id.btn_save_quiz);
        tvAddedCount = findViewById(R.id.tv_added_questions_count);

        btnAddQuestion.setOnClickListener(v -> addQuestionToList());

        btnSaveQuiz.setOnClickListener(v -> saveFullQuiz());
    }

    private void addQuestionToList() {
        String questionText = etQuestion.getText().toString().trim();
        String o1 = etOpt1.getText().toString().trim();
        String o2 = etOpt2.getText().toString().trim();
        String o3 = etOpt3.getText().toString().trim();
        String o4 = etOpt4.getText().toString().trim();
        String ansStr = etCorrectAns.getText().toString().trim();

        if (questionText.isEmpty() || o1.isEmpty() || o2.isEmpty() || o3.isEmpty() || o4.isEmpty() || ansStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields for the question", Toast.LENGTH_SHORT).show();
            return;
        }

        int correctIndex;
        try {
            correctIndex = Integer.parseInt(ansStr) - 1; // 1-4 to 0-3
            if (correctIndex < 0 || correctIndex > 3) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Correct option must be between 1 and 4", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] options = {o1, o2, o3, o4};
        Question1 question = new Question1(questionText, options, correctIndex);
        questionsList.add(question);

        tvAddedCount.setText("Questions added: " + questionsList.size());

        // Clear question fields
        etQuestion.setText("");
        etOpt1.setText("");
        etOpt2.setText("");
        etOpt3.setText("");
        etOpt4.setText("");
        etCorrectAns.setText("");
        etQuestion.requestFocus();

        Toast.makeText(this, "Question added!", Toast.LENGTH_SHORT).show();
    }

    private void saveFullQuiz() {
        String subject = etSubjectName.getText().toString().trim();

        if (subject.isEmpty()) {
            Toast.makeText(this, "Please enter a subject name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (questionsList.isEmpty()) {
            Toast.makeText(this, "Please add at least one question", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSaveQuiz.setEnabled(false);
        Toast.makeText(this, "Saving quiz to Firebase...", Toast.LENGTH_SHORT).show();

        // Save using DynamicQuizManager to Firebase
        DynamicQuizManager.saveQuizToFirebase(subject, questionsList, success -> {
            if (success) {
                Toast.makeText(QuizCreatorActivity.this, "Quiz for " + subject + " saved successfully!", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(QuizCreatorActivity.this, "Failed to save quiz. Try again.", Toast.LENGTH_SHORT).show();
                btnSaveQuiz.setEnabled(true);
            }
        });
    }
}
