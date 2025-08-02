package com.example.assignmentapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ResultActivity extends AppCompatActivity {
    private TextView resultText;
    private FirebaseAuth mAuth;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        resultText = findViewById(R.id.resultText);
        mAuth = FirebaseAuth.getInstance();

        Intent intent = getIntent();
        String assignmentId = intent.getStringExtra("assignmentId");

        if (assignmentId != null) {
            fetchResult(assignmentId);
        } else {
            resultText.setText("Error: Assignment ID not found");
        }
    }

    @SuppressLint("SetTextI18n")
    private void fetchResult(String assignmentId) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            DatabaseReference resultsRef = FirebaseDatabase.getInstance().getReference("Results")
                    .child(user.getUid()).child(assignmentId);

            resultsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @SuppressLint("SetTextI18n")
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        int score = snapshot.getValue(Integer.class);
                        resultText.setText("Your Score: " + score);
                    } else {
                        resultText.setText("No score found for this assignment.");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    resultText.setText("Failed to fetch result.");
                }
            });
        } else {
            resultText.setText("User not logged in.");
        }
    }
}
