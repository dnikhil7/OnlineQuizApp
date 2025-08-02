package com.example.assignmentapp;

import android.util.Log;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.HashMap;
import java.util.List;

public class FirebaseHelper {
    private final DatabaseReference dbAssignmentsRef;
    private final DatabaseReference dbUsersRef;
    private final FirebaseAuth mAuth;

    public FirebaseHelper() {
        dbAssignmentsRef = FirebaseDatabase.getInstance().getReference("Assignments");
        dbUsersRef = FirebaseDatabase.getInstance().getReference("Users");
        mAuth = FirebaseAuth.getInstance();
    }

    // Getter method for dbAssignmentsRef
    public DatabaseReference getDbAssignmentsRef() {
        return dbAssignmentsRef;
    }

    // Post an assignment with multiple questions
    public void postAssignment(String title, String deadline, List<HashMap<String, Object>> questions, String staffId) {
        String assignmentId = dbAssignmentsRef.push().getKey();
        if (assignmentId == null) return;

        HashMap<String, Object> assignment = new HashMap<>();
        assignment.put("title", title);
        assignment.put("deadline", deadline);
        assignment.put("questions", questions);
        assignment.put("staffId", staffId);

        dbAssignmentsRef.child(assignmentId).setValue(assignment)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("FirebaseHelper", "Assignment posted successfully!");
                    } else {
                        Log.e("FirebaseHelper", "Failed to post assignment", task.getException());
                    }
                });
    }

    // Fetch all assignments
    public void fetchAssignments(ValueEventListener listener) {
        dbAssignmentsRef.addValueEventListener(listener);
    }

    // Retrieve user role from Firebase
    public void getUserRole(String email, ValueEventListener listener) {
        if (email == null || email.isEmpty()) {
            Log.e("FirebaseHelper", "Invalid email: " + email);
            return;
        }
        String formattedEmail = email.replace(".", ","); // Firebase key constraint
        dbUsersRef.child(formattedEmail).child("role").addListenerForSingleValueEvent(listener);
    }

    // Assign a role to a user
    public void assignRole(String email, String role, ValueEventListener listener) {
        String formattedEmail = email.replace(".", ",");

        dbUsersRef.child(formattedEmail).child("role").setValue(role).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Log.d("FirebaseHelper", "Role assigned successfully");

                // Fetch the assigned role and pass the real snapshot instead of null
                dbUsersRef.child(formattedEmail).child("role").addListenerForSingleValueEvent(listener);
            } else {
                Log.d("FirebaseHelper", "Failed to assign role", task.getException());
            }
        });
    }

    // Submit a test result for an assignment
    // Submit a test result for an assignment
    public void submitTest(String assignmentId, int score) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            DatabaseReference resultRef = FirebaseDatabase.getInstance().getReference("Results")
                    .child(user.getUid()).child(assignmentId);
            resultRef.setValue(score).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Log.d("FirebaseHelper", "Test Result Submitted Successfully");
                } else {
                    Log.d("FirebaseHelper", "Failed to Submit Test Result", task.getException());
                }
            });
        }
    }

}
