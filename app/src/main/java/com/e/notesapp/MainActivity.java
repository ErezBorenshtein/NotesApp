package com.e.notesapp;

import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private FirebaseFirestore DB = FirebaseFirestore.getInstance();

    private FloatingActionButton add;
    private FloatingActionButton logOut;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        add = findViewById(R.id.fabAddNote);
        logOut = findViewById(R.id.logOut);

        add.setOnClickListener(v -> {
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
            builder.setTitle("New Note");

            final android.widget.EditText input = new android.widget.EditText(this);
            input.setHint("Enter note");
            builder.setView(input);

            builder.setPositiveButton("Save", (dialog, which) -> {
                String note = input.getText().toString().trim();
                if (!note.isEmpty()) {
                    java.util.HashMap<String, Object> noteMap = new java.util.HashMap<>();
                    noteMap.put("content", note);
                    DB.collection("notes").add(noteMap);
                }
            });
            builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        });

    }
}