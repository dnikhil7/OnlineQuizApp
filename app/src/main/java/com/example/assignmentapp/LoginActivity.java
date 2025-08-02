package com.example.assignmentapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

public class LoginActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private FirebaseHelper firebaseHelper;
    private EditText emailInput, passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        firebaseHelper = new FirebaseHelper();
        emailInput = findViewById(R.id.email);
        passwordInput = findViewById(R.id.password);
        Button loginButton = findViewById(R.id.loginButton);

        loginButton.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        // Check if email and password fields are empty
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Attempt to sign in the user
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Login successful
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            fetchUserRole(user); // Fetch user role after successful login
                        }
                    } else {
                        // Login failed, show error message
                        String errorMessage = task.getException() != null ? task.getException().getMessage() : "Authentication failed!";
                        Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_SHORT).show();

                        // Optionally, prompt user to register
                        promptUserToRegister(email, password);
                    }
                });
    }

    private void promptUserToRegister(String email, String password) {
        // Here you can show a dialog or a Toast to ask the user if they want to register
        Toast.makeText(this, "Would you like to register instead?", Toast.LENGTH_SHORT).show();

        // If they choose to register, call createUser method
        createUser(email, password);
    }

    private void createUser(String email, String password) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Registration successful
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            // Assign role based on email domain
                            String role = email.endsWith("@student.com") ? "Student" : "Staff";
                            assignUserRole(user, role);
                        }
                    } else {
                        // Registration failed, show error message
                        String errorMessage = task.getException() != null ? task.getException().getMessage() : "Registration failed!";
                        Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void assignUserRole(FirebaseUser user, String role) {
        firebaseHelper.assignRole(user.getUid(), role, new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                navigateToDashboard(role);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LoginActivity.this, "Failed to assign role", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchUserRole(FirebaseUser user) {
        firebaseHelper.getUserRole(user.getUid(), new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String role = snapshot.getValue(String.class);
                if (role == null) {
                    Toast.makeText(LoginActivity.this, "User role not found!", Toast.LENGTH_SHORT).show();
                    return;
                }
                navigateToDashboard(role);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LoginActivity.this, "Failed to fetch role", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void navigateToDashboard(String role) {
        Intent intent;
        if ("Professor".equals(role) || "Staff".equals(role)) {
            intent = new Intent(LoginActivity.this, ProfessorDashboard.class);
        } else {
            intent = new Intent(LoginActivity.this, StudentDashboard.class);
        }
        startActivity(intent);
        finish();
    }
}