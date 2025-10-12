package com.e.notesapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private final FirebaseFirestore DB = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private FloatingActionButton add;
    private FloatingActionButton logOut;
    private TextView nameText;
    private RecyclerView recyclerView;

    private NoteAdapter adapter;
    private final List<Note> notesList = new ArrayList<>();
    private final List<String> noteIds = new ArrayList<>();

    private ListenerRegistration notesListenerReg;
    private CollectionReference userNotesRef;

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
        nameText = findViewById(R.id.nameText);
        recyclerView = findViewById(R.id.notesRecyclerView);

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            startActivity(new Intent(this, LogIn.class));
            finish();
            return;
        }

        // ---- Load user name from Firestore: Notes/{uid} -> "name" ----
        DB.collection("Notes").document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String displayName = doc.getString("name");
                        if (displayName == null || displayName.trim().isEmpty()) {
                            displayName = user.getEmail() != null ? user.getEmail() : user.getUid();
                        }
                        nameText.setText(displayName);
                    } else {
                        nameText.setText(user.getEmail() != null ? user.getEmail() : user.getUid());
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to fetch user doc", e);
                    nameText.setText(user.getEmail() != null ? user.getEmail() : user.getUid());
                });

        // ---- Notes live list: Notes/{uid}/items ----
        userNotesRef = DB.collection("Notes")
                .document(user.getUid())
                .collection("items");

        adapter = new NoteAdapter(notesList, position -> {
            if (position >= 0 && position < noteIds.size()) {
                String docId = noteIds.get(position);
                userNotesRef.document(docId)
                        .delete()
                        .addOnFailureListener(err ->
                                Toast.makeText(MainActivity.this, "Delete failed: " + err.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        attachNotesListener();

        logOut.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(MainActivity.this, LogIn.class));
            finish();
        });

        add.setOnClickListener(v -> showAddNoteDialog());
    }

    private void attachNotesListener() {
        if (notesListenerReg != null) {
            notesListenerReg.remove();
            notesListenerReg = null;
        }

        notesListenerReg = userNotesRef
                .orderBy("time", Query.Direction.DESCENDING)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable FirebaseFirestoreException e) {
                        if (e != null) {
                            Log.e(TAG, "Listen failed", e);
                            Toast.makeText(MainActivity.this, "Failed to load notes", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (snapshots == null) return;

                        notesList.clear();
                        noteIds.clear();
                        for (QueryDocumentSnapshot doc : snapshots) {
                            Note n = doc.toObject(Note.class);
                            notesList.add(n);
                            noteIds.add(doc.getId());
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    private void showAddNoteDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("New Note");

        // Simple vertical form: title + content
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(pad, pad, pad, pad);

        EditText titleEt = new EditText(this);
        titleEt.setHint("Title");
        titleEt.setInputType(InputType.TYPE_CLASS_TEXT);

        EditText contentEt = new EditText(this);
        contentEt.setHint("Content");
        contentEt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        contentEt.setMinLines(3);

        container.addView(titleEt);
        container.addView(contentEt);
        builder.setView(container);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String title = titleEt.getText().toString().trim();
            String content = contentEt.getText().toString().trim();

            if (title.isEmpty() && content.isEmpty()) {
                Toast.makeText(this, "Note is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // Your Note() sets a Timestamp in its constructor
            Note note = new Note(title, content);
            userNotesRef.add(note)
                    .addOnSuccessListener(ref -> Toast.makeText(MainActivity.this, "Saved", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(err -> Toast.makeText(MainActivity.this, "Save failed: " + err.getMessage(), Toast.LENGTH_SHORT).show());
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (notesListenerReg != null) {
            notesListenerReg.remove();
            notesListenerReg = null;
        }
    }
}
