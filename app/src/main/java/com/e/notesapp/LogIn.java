package com.e.notesapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;;


public class LogIn extends AppCompatActivity {

    EditText etEmail,etPassword;
    Button btnLogIn;
    TextView tvNoAccount;

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private FirebaseFirestore DB = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_log_in);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogIn = findViewById(R.id.btnLogin);
        tvNoAccount = findViewById(R.id.tvNoAccount);

        /*auth.createUserWithEmailAndPassword("e@gmail.com","qwertyu")
                .addOnSuccessListener(authResult -> {

                })
                .addOnFailureListener(e->{


                });
        FirebaseUser user = auth.getCurrentUser();
        auth.signOut();
        */

        if(auth.getCurrentUser() != null){
            Intent intent = new Intent(LogIn.this, MainActivity.class);
            startActivity(intent);
        }

        btnLogIn.setOnClickListener(v -> {
            logIn();
        });

        tvNoAccount.setOnClickListener(view -> {
            Intent intent = new Intent(LogIn.this, SignUp.class);
            startActivity(intent);
        });



    }
    public void logIn() {
        String email = etEmail.getText().toString();
        String password = etPassword.getText().toString();

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    Intent intent = new Intent(LogIn.this, MainActivity.class);
                    startActivity(intent);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(LogIn.this, "Log in failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }


}