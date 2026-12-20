package com.example.lahoremeuseum;

import java.io.Serializable;

// The MODEL: one object = one artifact.
// "Serializable" lets us send it to another screen inside an Intent.
public class artifacts implements Serializable {

    private String id;           // the Firestore document name
    private String title;
    private String era;
    private String description;
    private String imageUrl;     // optional online image
    private String createdBy;    // id of the user who added it

    // Empty constructor: Firestore needs it to turn a document into an Artifact
    public artifacts() { }

    // Constructor: creates an artifact with all its data
    public artifacts(String id, String title, String era, String description,
                    String imageUrl, String createdBy) {
        this.id = id;
        this.title = title;
        this.era = era;
        this.description = description;
        this.imageUrl = imageUrl;
        this.createdBy = createdBy;
    }

    // Getters read a value, setters change a value
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getEra() {
        return era;
    }

    public void setEra(String era) {
        this.era = era;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}