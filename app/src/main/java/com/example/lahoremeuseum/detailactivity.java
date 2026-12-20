package com.example.lahoremeuseum;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

public class detailactivity extends AppCompatActivity {

    // Views from the XML
    private ImageView ivArtifact;
    private TextView tvTitle;
    private TextView tvEra;
    private TextView tvDescription;
    private Button btnBookmark;
    private Button btnMap;

    private artifacts artifact;               // the artifact we are showing
    private bookmarkstore bookmarkStore;
    private FirebaseFirestore firestore;
    private ListenerRegistration listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // STEP 1: inflate the XML
        setContentView(R.layout.activity_detail);

        // STEP 2: find the views
        ivArtifact = findViewById(R.id.ivArtifact);
        tvTitle = findViewById(R.id.tvTitle);
        tvEra = findViewById(R.id.tvEra);
        tvDescription = findViewById(R.id.tvDescription);
        btnBookmark = findViewById(R.id.btnBookmark);
        btnMap = findViewById(R.id.btnMap);

        bookmarkStore = new bookmarkstore(this);
        firestore = FirebaseFirestore.getInstance();

        // Receive the artifact that the list screen sent with putExtra
        artifact = (artifacts) getIntent().getSerializableExtra("artifact");

        // Safety: if nothing arrived, close the screen
        if (artifact == null) {
            finish();
            return;
        }

        showArtifact();

        // Button clicks
        btnBookmark.setOnClickListener(v -> toggleBookmark());
        btnMap.setOnClickListener(v -> openMap());
    }

    // Listen to THIS artifact's document: if you change it in the console this
    // screen updates itself, and if you delete it there this screen closes
    @Override
    protected void onStart() {
        super.onStart();

        if (artifact == null) {
            return;
        }

        listener = firestore.collection("artifacts").document(artifact.getId())
                .addSnapshotListener((doc, error) -> {

                    if (error != null || doc == null) {
                        return;
                    }

                    // The document was deleted: close this screen
                    if (!doc.exists()) {
                        finish();
                        return;
                    }

                    // The document changed: show the new data
                    artifacts updated = doc.toObject(artifacts.class);
                    if (updated != null) {
                        updated.setId(doc.getId());
                        artifact = updated;
                        showArtifact();
                    }
                });
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (listener != null) {
            listener.remove();   // stop listening when the screen is hidden
        }
    }

    // Puts the artifact's data on the screen
    private void showArtifact() {
        tvTitle.setText(artifact.getTitle());
        tvEra.setText(artifact.getEra());
        tvDescription.setText(artifact.getDescription());

        String url = artifact.getImageUrl();

        if (url == null || url.isEmpty()) {
            // No online image: show the local logo
            ivArtifact.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            ivArtifact.setImageResource(R.drawable.baseline_museum_24);
        } else {
            // Load the online image with Glide.
            // placeholder = shown while loading, error = shown if it fails
            ivArtifact.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Glide.with(this)
                    .load(url)
                    .placeholder(R.drawable.baseline_museum_24)
                    .error(R.drawable.baseline_museum_24)
                    .into(ivArtifact);
        }

        updateBookmarkButton();
    }

    // Saves or removes the bookmark
    private void toggleBookmark() {
        bookmarkStore.toggle(artifact.getId());
        updateBookmarkButton();

        if (bookmarkStore.isBookmarked(artifact.getId())) {
            Toast.makeText(this, "Bookmarked", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Removed from bookmarks", Toast.LENGTH_SHORT).show();
        }
    }

    // The button text changes with the bookmark state
    private void updateBookmarkButton() {
        if (bookmarkStore.isBookmarked(artifact.getId())) {
            btnBookmark.setText("Remove bookmark");
        } else {
            btnBookmark.setText("Bookmark");
        }
    }

    // Opens the museum's location in a maps app (needs no API key)
    private void openMap() {
        Uri uri = Uri.parse("geo:0,0?q=" + Uri.encode("Lahore Museum, Lahore"));

        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            // The phone has no maps app
            Toast.makeText(this, "No maps app found", Toast.LENGTH_SHORT).show();
        }
    }
}