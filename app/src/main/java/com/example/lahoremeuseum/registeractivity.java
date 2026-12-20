package com.example.lahoremeuseum;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class registeractivity extends AppCompatActivity {

    private EditText etName;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etConfirm;
    private Button btnRegister;
    private TextView tvGoLogin;

    private FirebaseAuth auth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        btnRegister = findViewById(R.id.btnRegister);
        tvGoLogin = findViewById(R.id.tvGoLogin);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        btnRegister.setOnClickListener(v -> registerUser());

        // Back to Login
        tvGoLogin.setOnClickListener(v -> finish());
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirm.getText().toString();

        // Validation
        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }
        if (!password.equals(confirm)) {
            etConfirm.setError("Passwords do not match");
            return;
        }

        btnRegister.setEnabled(false);

        // 1. Create the account in Firebase Authentication
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();
                    saveProfile(uid, name, email);
                })
                .addOnFailureListener(e -> {
                    btnRegister.setEnabled(true);
                    Toast.makeText(this, "Registration failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    // 2. Save the profile in Firestore: collection "users", document = user id
    private void saveProfile(String uid, String name, String email) {
        Map<String, Object> profile = new HashMap<>();
        profile.put("name", name);
        profile.put("email", email);
        profile.put("phone", "");

        firestore.collection("users").document(uid).set(profile)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Account created", Toast.LENGTH_SHORT).show();

                    // The new user is already logged in, so open the main screen
                    Intent intent = new Intent(registeractivity.this, MainActivity.class);
                    intent.putExtra("email", email);
                    startActivity(intent);
                    finishAffinity();   // closes Register and Login together
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Profile not saved: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                    btnRegister.setEnabled(true);
                });
    }
}