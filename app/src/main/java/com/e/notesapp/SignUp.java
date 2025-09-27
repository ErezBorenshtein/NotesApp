package com.e.notesapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;


public class SignUp extends AppCompatActivity {

    EditText etName,etSignupEmail,etSignupPassword;
    Button btnSignup;
    TextView tvHaveAccount;

    FirebaseFirestore DB = FirebaseFirestore.getInstance();

    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);

        etName = findViewById(R.id.etName);
        etSignupEmail = findViewById(R.id.etSignupEmail);
        etSignupPassword = findViewById(R.id.etSignupPassword);
        btnSignup = findViewById(R.id.btnSignup);
        tvHaveAccount = findViewById(R.id.tvHaveAccount);

        btnSignup.setOnClickListener(v -> {
            signUp();
        });
    }

    public void signUp() {
        String name = etName.getText().toString();
        String email = etSignupEmail.getText().toString();
        String password = etSignupPassword.getText().toString();
        HashMap<Integer,String> user = new HashMap<Integer,String>((Integer)auth.getCurrentUser(),name);
        if(name == null || email == null || password == null){

        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    Intent intent = new Intent(SignUp.this, MainActivity.class);
                    intent.putExtra("name", name);
                    startActivity(intent);
                })
                .addOnFailureListener(e->{
                });
    }
}