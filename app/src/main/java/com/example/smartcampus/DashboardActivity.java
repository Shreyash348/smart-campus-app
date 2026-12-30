package com.example.smartcampus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvTeacherName;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvTeacherName = findViewById(R.id.tvTeacherName);
        bottomNav = findViewById(R.id.bottomNavigation);

        // Teacher Quiz button
        CardView cardQuiz = findViewById(R.id.cardQuiz);
        if (cardQuiz != null) {
            cardQuiz.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, MainActivity2.class);
                startActivity(intent);
            });
        }

        // Teacher Notes button
        CardView cardNotes = findViewById(R.id.cardNotes);
        if (cardNotes != null) {
            cardNotes.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, NotesActivity1.class);
                startActivity(intent);
            });
        }

        // Other buttons
        CardView cardAttendance = findViewById(R.id.cardAttendance);
        CardView cardEvent = findViewById(R.id.cardEvent);
        CardView cardFeedback = findViewById(R.id.cardFeedback);

        if (cardAttendance != null) {
            cardAttendance.setOnClickListener(v -> showToast("Wait until attendance code is generated"));
        }
        
        if (cardEvent != null) {
            cardEvent.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, AdminActivity.class);
                startActivity(intent);
            });
        }

        if (cardFeedback != null) {
            cardFeedback.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, FeedbackListActivity.class);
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
                startActivity(new Intent(this, AdminActivity.class));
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
        if (mAuth.getCurrentUser() != null) {
            String uid = mAuth.getCurrentUser().getUid();
            db.collection("users").document(uid).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String name = documentSnapshot.getString("name");
                            tvTeacherName.setText("Welcome, " + name + "!");
                        }
                    })
                    .addOnFailureListener(e -> {
                        showToast("Failed to load user data");
                    });
        }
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
