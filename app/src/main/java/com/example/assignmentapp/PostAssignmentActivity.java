package com.example.assignmentapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PostAssignmentActivity extends AppCompatActivity {
    private EditText titleInput, deadlineInput;
    private LinearLayout questionsLayout;
    private FirebaseHelper firebaseHelper;
    private int questionCount = 0;  // Track number of questions added

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_assignment);

        firebaseHelper = new FirebaseHelper();

        titleInput = findViewById(R.id.assignmentTitle);
        deadlineInput = findViewById(R.id.deadline);
        Button postButton = findViewById(R.id.postAssignment);
        Button addQuestionButton = findViewById(R.id.addOptionButton);
        questionsLayout = findViewById(R.id.optionsLayout);

        postButton.setOnClickListener(v -> postAssignment());
        addQuestionButton.setOnClickListener(v -> addNewQuestionBlock());
    }

    private void addNewQuestionBlock() {
        if (questionCount >= 10) {
            Toast.makeText(this, "Maximum 10 questions allowed per assignment", Toast.LENGTH_SHORT).show();
            return;
        }

        // Question Input
        EditText questionInput = new EditText(this);
        questionInput.setHint("Enter Question " + (questionCount + 1));
        questionsLayout.addView(questionInput);

        // Option 1
        EditText option1 = new EditText(this);
        option1.setHint("Option 1");
        questionsLayout.addView(option1);

        // Option 2
        EditText option2 = new EditText(this);
        option2.setHint("Option 2");
        questionsLayout.addView(option2);

        // Option 3
        EditText option3 = new EditText(this);
        option3.setHint("Option 3");
        questionsLayout.addView(option3);

        // Correct Answer Input
        EditText correctAnswer = new EditText(this);
        correctAnswer.setHint("Correct Answer");
        questionsLayout.addView(correctAnswer);

        questionCount++;
    }

    private void postAssignment() {
        String title = titleInput.getText().toString().trim();
        String deadline = deadlineInput.getText().toString().trim();

        if (title.isEmpty() || deadline.isEmpty()) {
            Toast.makeText(this, "Please enter assignment title and deadline", Toast.LENGTH_SHORT).show();
            return;
        }

        List<HashMap<String, Object>> questionsList = new ArrayList<>();

        for (int i = 0; i < questionsLayout.getChildCount(); i += 5) {
            EditText questionView = (EditText) questionsLayout.getChildAt(i);
            EditText option1View = (EditText) questionsLayout.getChildAt(i + 1);
            EditText option2View = (EditText) questionsLayout.getChildAt(i + 2);
            EditText option3View = (EditText) questionsLayout.getChildAt(i + 3);
            EditText correctAnswerView = (EditText) questionsLayout.getChildAt(i + 4);

            String question = questionView.getText().toString().trim();
            String option1 = option1View.getText().toString().trim();
            String option2 = option2View.getText().toString().trim();
            String option3 = option3View.getText().toString().trim();
            String correctAnswer = correctAnswerView.getText().toString().trim();

            if (question.isEmpty() || option1.isEmpty() || option2.isEmpty() || option3.isEmpty() || correctAnswer.isEmpty()) {
                Toast.makeText(this, "Please fill all fields for each question", Toast.LENGTH_SHORT).show();
                return;
            }

            HashMap<String, Object> questionMap = new HashMap<>();
            questionMap.put("question", question);
            questionMap.put("options", List.of(option1, option2, option3));
            questionMap.put("correctAnswer", correctAnswer);

            questionsList.add(questionMap);
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String staffId = user.getUid();
            ExecutorService executorService = Executors.newSingleThreadExecutor();
            executorService.execute(() -> {
                firebaseHelper.postAssignment(title, deadline, questionsList, staffId);
                runOnUiThread(() -> Toast.makeText(PostAssignmentActivity.this, "Assignment Posted Successfully", Toast.LENGTH_SHORT).show());
            });
            Toast.makeText(this, "Posting Assignment...", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
        }
    }
}
