package com.example.lahoremeuseum;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class settingsactivity extends AppCompatActivity {

    // Views from the XML
    private ImageButton btnBack;
    private TextView tvEmail;
    private SwitchCompat swWelcome;
    private Button btnLogout;

    // SharedPreferences = a small file on the phone for saving settings
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // STEP 1: inflate the XML
        setContentView(R.layout.activity_settings);

        // STEP 2: find the views
        btnBack = findViewById(R.id.btnBack);
        tvEmail = findViewById(R.id.tvEmail);

        btnLogout = findViewById(R.id.btnLogout);

        prefs = getSharedPreferences("settings", MODE_PRIVATE);

        // Show who is logged in
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            tvEmail.setText(user.getEmail());
        }



        // Back arrow: close this screen
        btnBack.setOnClickListener(v -> finish());

        // Logout button: ask first
        btnLogout.setOnClickListener(v -> confirmLogout());
    }

    // Asks "Are you sure?" before logging out
    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout", (dialog, which) -> logout())
                .setNegativeButton("Cancel", null)   // null = just close the dialog
                .show();
    }

    // Signs the user out and goes back to the Login screen
    private void logout() {
        // 1. Tell Firebase to forget the user
        FirebaseAuth.getInstance().signOut();

        Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();

        // 2. Open Login and clear every other screen,
        //    so pressing Back can't return to the app
        Intent intent = new Intent(this, loginactivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}