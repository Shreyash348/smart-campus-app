package com.example.smartcampus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class StudDashboardActivity extends AppCompatActivity {
    
    private TextView tvUserName, tvUserRole;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_studdashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvUserName = findViewById(R.id.tvUserName);
        tvUserRole = findViewById(R.id.tvUserRole);
        bottomNav = findViewById(R.id.bottomNavigationStud);

        // Student Quiz button
        View cardQuiz = findViewById(R.id.cardQuizStud);
        if (cardQuiz != null) {
            cardQuiz.setOnClickListener(v -> {
                Intent intent = new Intent(StudDashboardActivity.this, MainActivity.class);
                startActivity(intent);
            });
        }

        // Student Notes button
        View cardNotes = findViewById(R.id.cardNotesStud);
        if (cardNotes != null) {
            cardNotes.setOnClickListener(v -> {
                Intent intent = new Intent(StudDashboardActivity.this, NotesActivity.class);
                startActivity(intent);
            });
        }

        // Feedback button
        View cardFeedback = findViewById(R.id.cardFeedbackStud);
        if (cardFeedback != null) {
            cardFeedback.setOnClickListener(v -> {
                Intent intent = new Intent(StudDashboardActivity.this, FeedbackActivity.class);
                startActivity(intent);
            });
        }

        // Student Events button
        View cardEvents = findViewById(R.id.cardEventsStud);
        if (cardEvents != null) {
            cardEvents.setOnClickListener(v -> {
                Intent intent = new Intent(StudDashboardActivity.this, EventsActivity.class);
                startActivity(intent);
            });
        }

        setupBottomNav();
        loadUserData();
    }

    private void setupBottomNav() {
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_events) {
                startActivity(new Intent(this, EventsActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            } else if (id == R.id.nav_ai_tutor) {
                showToast("AI Tutor coming soon!");
                return true;
            }
            return true;
        });
    }

    private void loadUserData() {
        if (mAuth.getCurrentUser() == null) return;

        String uid = mAuth.getCurrentUser().getUid();
        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        String year = documentSnapshot.getString("year");
                        String division = documentSnapshot.getString("division");

                        tvUserName.setText("Hi, " + name + "!");
                        tvUserRole.setText("Year: " + year + " | Div: " + division);
                    }
                })
                .addOnFailureListener(e -> {
                    showToast("Failed to load user data");
                });
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        // Prevent app from closing on back press from dashboard
        moveTaskToBack(true);
    }
}
