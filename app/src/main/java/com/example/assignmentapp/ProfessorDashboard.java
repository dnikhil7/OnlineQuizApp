package com.example.assignmentapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class ProfessorDashboard extends AppCompatActivity {
    Button postAssignmentButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_professor_dashboard);

        postAssignmentButton = findViewById(R.id.postAssignmentButton);

        postAssignmentButton.setOnClickListener(v ->
                startActivity(new Intent(ProfessorDashboard.this, PostAssignmentActivity.class))
        );
    }
}
