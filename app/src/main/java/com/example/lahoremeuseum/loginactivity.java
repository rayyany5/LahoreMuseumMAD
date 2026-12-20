package com.example.lahoremeuseum;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class loginactivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;
    private CheckBox cbRemember;
    private Button btnLogin;
    private TextView tvGoRegister;

    private FirebaseAuth auth;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRemember = findViewById(R.id.cbRemember);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoRegister = findViewById(R.id.tvGoRegister);

        auth = FirebaseAuth.getInstance();
        prefs = getSharedPreferences("settings", MODE_PRIVATE);

        // Fill in the email saved last time (SharedPreferences, Lab 8)
        String savedEmail = prefs.getString("saved_email", "");
        etEmail.setText(savedEmail);
        cbRemember.setChecked(!savedEmail.isEmpty());

        btnLogin.setOnClickListener(v -> loginUser());

        tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(loginactivity.this, registeractivity.class)));
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        // Validation: show an error on the box and stop
        if (email.isEmpty()) {
            etEmail.setError("Email is required");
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

        btnLogin.setEnabled(false);   // stops double taps while we wait

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    saveEmailChoice(email);

                    Intent intent = new Intent(loginactivity.this, MainActivity.class);
                    intent.putExtra("email", email);      // Lab 5: send data with putExtra
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnLogin.setEnabled(true);
                    Toast.makeText(this, "Login failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    // Saves or removes the email depending on the checkbox
    private void saveEmailChoice(String email) {
        SharedPreferences.Editor editor = prefs.edit();

        if (cbRemember.isChecked()) {
            editor.putString("saved_email", email);
        } else {
            editor.remove("saved_email");
        }

        editor.apply();
    }
}