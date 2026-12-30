package com.example.smartcampus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword;
    private RadioGroup rgRole;
    private RadioButton rbStudent, rbTeacher;
    private Spinner spinnerYear, spinnerDivision;
    private Button btnRegister;
    private TextView tvError, tvLoginLink;
    private View layoutYearDiv;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Set status bar color
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.primaryColorDark));

        // Bind views
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rgRole = findViewById(R.id.rgRole);
        rbStudent = findViewById(R.id.rbStudent);
        rbTeacher = findViewById(R.id.rbTeacher);
        spinnerYear = findViewById(R.id.spinnerYear);
        spinnerDivision = findViewById(R.id.spinnerDivision);
        btnRegister = findViewById(R.id.btnLogin); // ID in XML is btnLogin
        tvError = findViewById(R.id.tvError);
        tvLoginLink = findViewById(R.id.tvForgotPassword); // ID in XML is tvForgotPassword
        layoutYearDiv = findViewById(R.id.layoutYearDiv);

        // Update link text
        tvLoginLink.setText(R.string.already_have_account);

        // Setup Spinners
        String[] years = {"FY", "SY", "TY"};
        String[] divisions = {"A", "B", "C"};

        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, years);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerYear.setAdapter(yearAdapter);

        ArrayAdapter<String> divAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, divisions);
        divAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDivision.setAdapter(divAdapter);

        // Handle role toggle styling and visibility
        rgRole.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbStudent) {
                rbStudent.setBackgroundResource(R.drawable.tab_selected);
                rbStudent.setTextColor(ContextCompat.getColor(this, R.color.backgroundColor));
                rbTeacher.setBackgroundResource(R.drawable.tab_unselected);
                rbTeacher.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
                layoutYearDiv.setVisibility(View.VISIBLE);
            } else {
                rbTeacher.setBackgroundResource(R.drawable.tab_selected);
                rbTeacher.setTextColor(ContextCompat.getColor(this, R.color.backgroundColor));
                rbStudent.setBackgroundResource(R.drawable.tab_unselected);
                rbStudent.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
                layoutYearDiv.setVisibility(View.GONE); // Hide for teachers
            }
            tvError.setVisibility(View.GONE);
        });

        btnRegister.setOnClickListener(v -> attemptRegister());
        
        tvLoginLink.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void attemptRegister() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            tvError.setText(R.string.error_empty_fields);
            tvError.setVisibility(View.VISIBLE);
            return;
        }

        if (password.length() < 6) {
            tvError.setText("Password must be at least 6 characters.");
            tvError.setVisibility(View.VISIBLE);
            return;
        }

        boolean isStudentSelected = rbStudent.isChecked();
        String selectedRole = isStudentSelected ? "student" : "teacher";
        String year = isStudentSelected ? spinnerYear.getSelectedItem().toString() : "";
        String division = isStudentSelected ? spinnerDivision.getSelectedItem().toString() : "";

        btnRegister.setEnabled(false);
        tvError.setVisibility(View.GONE);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        String uid = mAuth.getCurrentUser().getUid();
                        saveUserToFirestore(uid, name, email, selectedRole, year, division);
                    } else {
                        btnRegister.setEnabled(true);
                        tvError.setText(task.getException().getMessage());
                        tvError.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void saveUserToFirestore(String uid, String name, String email, String role, String year, String division) {
        Map<String, Object> user = new HashMap<>();
        user.put("name", name);
        user.put("email", email);
        user.put("role", role);
        if (role.equals("student")) {
            user.put("year", year);
            user.put("division", division);
        }

        db.collection("users").document(uid).set(user)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(RegisterActivity.this, "Registration Successful", Toast.LENGTH_SHORT).show();
                    navigateToDashboard(role);
                })
                .addOnFailureListener(e -> {
                    btnRegister.setEnabled(true);
                    Toast.makeText(RegisterActivity.this, "Error saving user data", Toast.LENGTH_SHORT).show();
                });
    }

    private void navigateToDashboard(String role) {
        Intent intent;
        if (role.equalsIgnoreCase("student")) {
            intent = new Intent(RegisterActivity.this, StudDashboardActivity.class);
        } else {
            intent = new Intent(RegisterActivity.this, DashboardActivity.class);
        }
        intent.putExtra("ROLE", role);
        startActivity(intent);
        finish();
    }
}
