package com.example.lahoremeuseum;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// One fragment is used by all 3 tabs. The "mode" decides what it shows:
// HOME = everything, SEARCH = filtered by text, BOOKMARKS = saved only
public class artifactlistfragment extends Fragment {

    // Views from the XML
    private EditText etSearch;
    private TextView tvEmpty;
    private RecyclerView rvArtifacts;

    private artifactadapter adapter;
    private bookmarkstore bookmarkStore;
    private FirebaseFirestore firestore;
    private ListenerRegistration listener;   // the live connection to Firestore

    // Every artifact downloaded from Firestore
    private final List<artifacts> allArtifacts = new ArrayList<>();
    private String mode;

    // Creates the fragment and attaches the mode to it
    public static artifactlistfragment newInstance(String mode) {
        artifactlistfragment fragment = new artifactlistfragment();

        Bundle args = new Bundle();
        args.putString("mode", mode);
        fragment.setArguments(args);

        return fragment;
    }

    // STEP 1: inflate the XML
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_artifacts, container, false);
    }

    // STEP 2: find the views and set everything up
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mode = getArguments().getString("mode");
        bookmarkStore = new bookmarkstore(requireContext());
        firestore = FirebaseFirestore.getInstance();

        etSearch = view.findViewById(R.id.etSearch);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        rvArtifacts = view.findViewById(R.id.rvArtifacts);

        // Set up the list. Tapping a card runs openDetail()
        adapter = new artifactadapter(new ArrayList<>(), artifact -> openDetail(artifact));
        rvArtifacts.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvArtifacts.setAdapter(adapter);

        // The search box only appears on the Search tab
        if (mode.equals("SEARCH")) {
            etSearch.setVisibility(View.VISIBLE);
        } else {
            etSearch.setVisibility(View.GONE);
        }

        // Re-filter the list every time the user types
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                refreshList();
            }

            // These two are required but we don't need them
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) { }

            @Override
            public void afterTextChanged(Editable text) { }
        });
    }

    // Start listening to Firestore when the screen becomes visible
    @Override
    public void onStart() {
        super.onStart();

        // READ: get the "artifacts" collection sorted by title.
        // addSnapshotListener = LIVE updates: when you add or change a document
        // in the Firebase console, the list updates by itself
        listener = firestore.collection("artifacts")
                .orderBy("title")
                .addSnapshotListener((snapshots, error) -> {

                    if (error != null) {
                        Toast.makeText(requireContext(), "Could not load: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    // Rebuild our list from the documents
                    allArtifacts.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {

                        // Turn the document into an Artifact object
                        artifacts artifact = doc.toObject(artifacts.class);

                        if (artifact != null) {
                            artifact.setId(doc.getId());   // the document name becomes the id
                            allArtifacts.add(artifact);
                        }
                    }

                    refreshList();
                });
    }

    // Stop listening when the screen is hidden (saves data and battery)
    @Override
    public void onStop() {
        super.onStop();

        if (listener != null) {
            listener.remove();
        }
    }

    // Also refresh when coming back, because a bookmark may have changed
    @Override
    public void onResume() {
        super.onResume();
        refreshList();
    }

    // Decides which artifacts to show, depending on the mode
    private void refreshList() {
        String query = etSearch.getText().toString().toLowerCase().trim();
        Set<String> savedIds = bookmarkStore.getAll();
        List<artifacts> result = new ArrayList<>();

        for (artifacts artifact : allArtifacts) {

            // Saved tab: skip artifacts that are not bookmarked
            if (mode.equals("BOOKMARKS") && !savedIds.contains(artifact.getId())) {
                continue;   // continue = jump to the next artifact
            }

            // Search tab: skip artifacts that do not match the typed text
            if (mode.equals("SEARCH") && !matches(artifact, query)) {
                continue;
            }

            result.add(artifact);   // it passed every check, so keep it
        }

        // Give the filtered list to the adapter, which redraws the screen
        adapter.setItems(result);

        // Show a message when there is nothing to display
        if (result.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);

            if (mode.equals("BOOKMARKS")) {
                tvEmpty.setText("No saved artifacts yet");
            } else if (mode.equals("SEARCH")) {
                tvEmpty.setText("No results found");
            } else {
                tvEmpty.setText("No artifacts available yet");
            }
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    // True if the typed text appears in the title or the era
    private boolean matches(artifacts artifact, String query) {
        String title = artifact.getTitle() == null ? "" : artifact.getTitle().toLowerCase();
        String era = artifact.getEra() == null ? "" : artifact.getEra().toLowerCase();

        return title.contains(query) || era.contains(query);
    }

    // Opens the Detail screen and sends the tapped artifact with it
    private void openDetail(artifacts artifact) {
        Intent intent = new Intent(requireContext(), detailactivity.class);
        intent.putExtra("artifact", artifact);
        startActivity(intent);
    }
}