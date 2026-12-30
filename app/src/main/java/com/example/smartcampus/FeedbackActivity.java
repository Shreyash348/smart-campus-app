package com.example.smartcampus;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class FeedbackActivity extends AppCompatActivity {

    EditText titleInput, descriptionInput;
    Spinner categorySpinner, subjectSpinner;
    Button submitFeedback;
    FirebaseFirestore db;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        titleInput = findViewById(R.id.titleInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        categorySpinner = findViewById(R.id.categorySpinner);
        subjectSpinner = findViewById(R.id.subjectSpinner);
        submitFeedback = findViewById(R.id.submitFeedback);


        // CATEGORY LIST

        String[] categories = {
                "General Feedback",
                "Suggestion",
                "Homework Issue",
                "Attendance Issue"
        };

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                categories
        );

        categorySpinner.setAdapter(categoryAdapter);


        // SUBJECT LIST

        String[] subjects = {
                "MAD",
                "SFT",
                "ETI",
                "CSS",
                "DFH",
                "MAN"
        };

        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                subjects
        );

        subjectSpinner.setAdapter(subjectAdapter);


        // SUBMIT BUTTON

        submitFeedback.setOnClickListener(v -> {

            String title = titleInput.getText().toString().trim();
            String description = descriptionInput.getText().toString().trim();
            String category = categorySpinner.getSelectedItem().toString();
            String subject = subjectSpinner.getSelectedItem().toString();

            if(title.isEmpty() || description.isEmpty())
            {
                Toast.makeText(this,"Please fill all fields",Toast.LENGTH_SHORT).show();
            }
            else
            {
                saveFeedbackToFirebase(title, description, category, subject);
            }

        });
    }

    private void saveFeedbackToFirebase(String title, String description, String category, String subject) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        String userEmail = (currentUser != null) ? currentUser.getEmail() : "Anonymous";
        long timestamp = System.currentTimeMillis();

        Feedback feedback = new Feedback(title, description, category, subject, userEmail, timestamp);

        db.collection("feedbacks")
                .add(feedback)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Feedback Submitted Successfully", Toast.LENGTH_SHORT).show();
                    titleInput.setText("");
                    descriptionInput.setText("");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error submitting feedback: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
