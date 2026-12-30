package com.example.smartcampus;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private RadioGroup rgRole;
    private RadioButton rbStudent, rbTeacher;
    private Button btnLogin;
    private TextView tvError, tvRegister;
    private CheckBox cbRememberMe;
    
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "SmartCampusPrefs";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_REMEMBER = "remember";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        // Set status bar color
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.primaryColorDark));

        // Bind views
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rgRole = findViewById(R.id.rgRole);
        rbStudent = findViewById(R.id.rbStudent);
        rbTeacher = findViewById(R.id.rbTeacher);
        btnLogin = findViewById(R.id.btnLogin);
        tvError = findViewById(R.id.tvError);
        tvRegister = findViewById(R.id.tvRegister);
        cbRememberMe = findViewById(R.id.cbRememberMe);

        // Load remembered credentials
        if (sharedPreferences.getBoolean(KEY_REMEMBER, false)) {
            etEmail.setText(sharedPreferences.getString(KEY_EMAIL, ""));
            etPassword.setText(sharedPreferences.getString(KEY_PASSWORD, ""));
            cbRememberMe.setChecked(true);
        }

        // Handle role toggle styling
        rgRole.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbStudent) {
                rbStudent.setBackgroundResource(R.drawable.tab_selected);
                rbStudent.setTextColor(ContextCompat.getColor(this, R.color.backgroundColor));
                rbTeacher.setBackgroundResource(R.drawable.tab_unselected);
                rbTeacher.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
            } else {
                rbTeacher.setBackgroundResource(R.drawable.tab_selected);
                rbTeacher.setTextColor(ContextCompat.getColor(this, R.color.backgroundColor));
                rbStudent.setBackgroundResource(R.drawable.tab_unselected);
                rbStudent.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
            }
            tvError.setVisibility(View.GONE);
        });

        btnLogin.setOnClickListener(v -> attemptLogin());

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            tvError.setText(R.string.error_empty_fields);
            tvError.setVisibility(View.VISIBLE);
            return;
        }

        if (cbRememberMe.isChecked()) {
            sharedPreferences.edit()
                    .putString(KEY_EMAIL, email)
                    .putString(KEY_PASSWORD, password)
                    .putBoolean(KEY_REMEMBER, true)
                    .apply();
        } else {
            sharedPreferences.edit().clear().apply();
        }

        boolean isStudentSelected = rbStudent.isChecked();
        String selectedRole = isStudentSelected ? "student" : "teacher";

        btnLogin.setEnabled(false);
        tvError.setVisibility(View.GONE);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        String uid = mAuth.getCurrentUser().getUid();
                        checkUserRole(uid, selectedRole);
                    } else {
                        btnLogin.setEnabled(true);
                        tvError.setText(R.string.error_invalid_credentials);
                        tvError.setVisibility(View.VISIBLE);
                        etPassword.setText("");
                    }
                });
    }

    private void checkUserRole(String uid, String selectedRole) {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String roleInDb = documentSnapshot.getString("role");
                        if (selectedRole.equalsIgnoreCase(roleInDb)) {
                            navigateToDashboard(roleInDb);
                        } else {
                            mAuth.signOut();
                            btnLogin.setEnabled(true);
                            tvError.setText("Unauthorized: You are not registered as a " + selectedRole);
                            tvError.setVisibility(View.VISIBLE);
                        }
                    } else {
                        mAuth.signOut();
                        btnLogin.setEnabled(true);
                        tvError.setText("User data not found.");
                        tvError.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    mAuth.signOut();
                    btnLogin.setEnabled(true);
                    Toast.makeText(LoginActivity.this, "Error fetching user data", Toast.LENGTH_SHORT).show();
                });
    }

    private void navigateToDashboard(String role) {
        Intent intent;
        if (role.equalsIgnoreCase("student")) {
            intent = new Intent(LoginActivity.this, StudDashboardActivity.class);
        } else {
            intent = new Intent(LoginActivity.this, DashboardActivity.class);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
