package com.example.lahoremeuseum;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private ImageButton btnSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // STEP 1: inflate the XML
        setContentView(R.layout.activity_main);

        // STEP 2: find the views
        bottomNav = findViewById(R.id.bottomNav);
        btnSettings = findViewById(R.id.btnSettings);

        // Settings icon (top right): open the Settings screen
        btnSettings.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, settingsactivity.class)));

        // Read the email sent by Login/Splash with putExtra.

        String email = getIntent().getStringExtra("email");



        // Runs whenever the user taps a tab
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();   // which tab was tapped?

            if (id == R.id.nav_home) {
                showList("HOME");        // all artifacts
            } else if (id == R.id.nav_search) {
                showList("SEARCH");      // artifacts with a search box
            } else {
                showList("BOOKMARKS");   // only saved artifacts
            }

            return true;   // true = highlight the tapped tab
        });

        // Start on the Home tab
        bottomNav.setSelectedItemId(R.id.nav_home);
    }

    // Puts a list fragment inside the container box. "mode" says which tab it is
    private void showList(String mode) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, artifactlistfragment.newInstance(mode))
                .commit();
    }
}