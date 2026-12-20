package com.example.lahoremeuseum;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

// Saves the ids of bookmarked artifacts in SharedPreferences (a small file on the phone)
public class bookmarkstore {

    private static final String KEY = "bookmarks";

    private final SharedPreferences prefs;

    public bookmarkstore(Context context) {
        prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    // Returns all saved ids
    public Set<String> getAll() {
        // We make a copy, because Android says never to edit the original set
        return new HashSet<>(prefs.getStringSet(KEY, new HashSet<>()));
    }

    // Is this artifact bookmarked?
    public boolean isBookmarked(String id) {
        return getAll().contains(id);
    }

    // Adds the id if it is not saved, removes it if it is
    public void toggle(String id) {
        Set<String> ids = getAll();

        if (ids.contains(id)) {
            ids.remove(id);
        } else {
            ids.add(id);
        }

        prefs.edit().putStringSet(KEY, ids).apply();
    }
}