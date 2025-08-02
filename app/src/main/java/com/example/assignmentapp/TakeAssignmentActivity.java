package com.example.assignmentapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class TakeAssignmentActivity extends AppCompatActivity {
    private LinearLayout questionsLayout;
    private FirebaseHelper firebaseHelper;
    private String assignmentId;
    private final List<String> correctAnswers = new ArrayList<>();
    private final List<RadioGroup> radioGroups = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_take_test);  // Ensure this matches XML file name

        // Initialize views AFTER setting content view
        questionsLayout = findViewById(R.id.questionsLayout);
        Button submitTestButton = findViewById(R.id.submitTest);
        firebaseHelper = new FirebaseHelper();

        assignmentId = getIntent().getStringExtra("assignmentId");

        if (assignmentId != null) {
            fetchQuestions();
        }

        submitTestButton.setOnClickListener(v -> submitTest());
    }

    private void fetchQuestions() {
        firebaseHelper.getDbAssignmentsRef().child(assignmentId).child("questions")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        questionsLayout.removeAllViews();
                        correctAnswers.clear();
                        radioGroups.clear();

                        for (DataSnapshot questionSnapshot : snapshot.getChildren()) {
                            String questionText = questionSnapshot.child("question").getValue(String.class);
                            List<String> options = new ArrayList<>();
                            for (DataSnapshot optionSnapshot : questionSnapshot.child("options").getChildren()) {
                                options.add(optionSnapshot.getValue(String.class));
                            }
                            String correctAnswer = questionSnapshot.child("correctAnswer").getValue(String.class);

                            if (questionText != null && options.size() == 3 && correctAnswer != null) {
                                addQuestionView(questionText, options, correctAnswer);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }

    private void addQuestionView(String question, List<String> options, String correctAnswer) {
        TextView questionView = new TextView(this);
        questionView.setText(question);
        questionsLayout.addView(questionView);

        RadioGroup radioGroup = new RadioGroup(this);
        radioGroups.add(radioGroup);

        for (String option : options) {
            RadioButton radioButton = new RadioButton(this);
            radioButton.setText(option);
            radioGroup.addView(radioButton);
        }

        questionsLayout.addView(radioGroup);
        correctAnswers.add(correctAnswer);
    }

    private void submitTest() {
        int score = 0;
        for (int i = 0; i < radioGroups.size(); i++) {
            RadioGroup radioGroup = radioGroups.get(i);
            int selectedId = radioGroup.getCheckedRadioButtonId();

            if (selectedId != -1) {
                RadioButton selectedRadioButton = findViewById(selectedId);
                String selectedAnswer = selectedRadioButton.getText().toString();

                if (selectedAnswer.equals(correctAnswers.get(i))) {
                    score++;
                }
            }
        }

        firebaseHelper.submitTest(assignmentId, score);
        Toast.makeText(this, "Test submitted! Score: " + score + "/" + correctAnswers.size(), Toast.LENGTH_LONG).show();

        // Navigate to ResultActivity
        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra("assignmentId", assignmentId);
        startActivity(intent);
        finish();
    }



}
