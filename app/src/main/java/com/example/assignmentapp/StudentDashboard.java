package com.example.assignmentapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class StudentDashboard extends AppCompatActivity {
    Button viewAssignmentButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        viewAssignmentButton = findViewById(R.id.viewAssignmentButton);

        viewAssignmentButton.setOnClickListener(v ->
                startActivity(new Intent(StudentDashboard.this, ViewAssignmentActivity.class))
        );
    }
}

