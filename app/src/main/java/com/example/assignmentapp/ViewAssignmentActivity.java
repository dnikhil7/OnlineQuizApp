package com.example.assignmentapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ViewAssignmentActivity extends AppCompatActivity {
    ListView assignmentListView;
    FirebaseHelper firebaseHelper;
    List<String> assignmentTitles = new ArrayList<>();
    List<String> assignmentIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_assignment);

        assignmentListView = findViewById(R.id.assignmentListView);
        firebaseHelper = new FirebaseHelper();

        fetchAssignments();

        assignmentListView.setOnItemClickListener((parent, view, position, id) -> {
            String assignmentId = assignmentIds.get(position);
            String title = assignmentTitles.get(position);
            Intent intent = new Intent(ViewAssignmentActivity.this, TakeAssignmentActivity.class);
            intent.putExtra("assignmentId", assignmentId);
            intent.putExtra("assignmentTitle", title);
            startActivity(intent);
        });
    }

    private void fetchAssignments() {
        firebaseHelper.fetchAssignments(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                assignmentTitles.clear();
                assignmentIds.clear();

                for (DataSnapshot assignmentSnapshot : snapshot.getChildren()) {
                    String title = assignmentSnapshot.child("title").getValue(String.class);
                    String assignmentId = assignmentSnapshot.getKey();

                    if (title != null && assignmentId != null) {
                        assignmentTitles.add(title);
                        assignmentIds.add(assignmentId);
                    }
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(ViewAssignmentActivity.this, android.R.layout.simple_list_item_1, assignmentTitles);
                assignmentListView.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });
    }
}
