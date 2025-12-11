package com.example.fitlife.Model;

import com.example.fitlife.Repository.ExerciseModel;
import java.util.List;

public class Exercise extends ExerciseModel {

    private String id;
    private String key;
    private String title;
    private String imageURL;
    private List<String> ingredients;

    // Default constructor for Firebase
    public Exercise() {
        // Required for calls to DataSnapshot.getValue(Exercise.class)
    }

    // Parameterized constructor
    public Exercise(String id, String key, String title, String imageURL, List<String> ingredients) {
        this.id = id;
        this.key = key;
        this.title = title;
        this.imageURL = imageURL;
        this.ingredients = ingredients;
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getImageURL() { return imageURL; }
    public void setImageURL(String imageURL) { this.imageURL = imageURL; }

    public List<String> getIngredients() { return ingredients; }
    public void setIngredients(List<String> ingredients) { this.ingredients = ingredients; }

    @Override
    public String toString() {
        return "Exercise{" +
                "id='" + id + '\'' +
                ", key='" + key + '\'' +
                ", title='" + title + '\'' +
                ", imageURL='" + imageURL + '\'' +
                ", ingredients=" + ingredients +
                '}';
    }
}
