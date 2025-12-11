package com.example.fitlife.Repository;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ExerciseModel {

    @SerializedName("exerciseId")
    private String exerciseId;

    @SerializedName("name")
    private String name;

    @SerializedName("imageUrl")
    private String imageUrl;

    @SerializedName("equipments")
    private List<String> equipments;

    @SerializedName("bodyParts")
    private List<String> bodyParts;

    @SerializedName("exerciseType")
    private String exerciseType;

    @SerializedName("targetMuscles")
    private List<String> targetMuscles;

    @SerializedName("secondaryMuscles")
    private List<String> secondaryMuscles;

    @SerializedName("videoUrl")
    private String videoUrl;

    @SerializedName("overview")
    private String overview;

    @SerializedName("instructions")
    private List<String> instructions;

    @SerializedName("keywords")
    private List<String> keywords;

    @SerializedName("exerciseTips")
    private List<String> exerciseTips;

    @SerializedName("variations")
    private List<String> variations;

    @SerializedName("relatedExerciseIds")
    private List<String> relatedExerciseIds;

    // Firebase key for local operations (not from API)
    private String key;

    // No-arg constructor
    public ExerciseModel() {}

    // --- Getters and setters ---

    public String getExerciseId() { return exerciseId; }
    public void setExerciseId(String exerciseId) { this.exerciseId = exerciseId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public List<String> getEquipments() { return equipments; }
    public void setEquipments(List<String> equipments) { this.equipments = equipments; }

    public List<String> getBodyParts() { return bodyParts; }
    public void setBodyParts(List<String> bodyParts) { this.bodyParts = bodyParts; }

    public String getExerciseType() { return exerciseType; }
    public void setExerciseType(String exerciseType) { this.exerciseType = exerciseType; }

    public List<String> getTargetMuscles() { return targetMuscles; }
    public void setTargetMuscles(List<String> targetMuscles) { this.targetMuscles = targetMuscles; }

    public List<String> getSecondaryMuscles() { return secondaryMuscles; }
    public void setSecondaryMuscles(List<String> secondaryMuscles) { this.secondaryMuscles = secondaryMuscles; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

    public String getOverview() { return overview; }
    public void setOverview(String overview) { this.overview = overview; }

    public List<String> getInstructions() { return instructions; }
    public void setInstructions(List<String> instructions) { this.instructions = instructions; }

    public List<String> getKeywords() { return keywords; }
    public void setKeywords(List<String> keywords) { this.keywords = keywords; }

    public List<String> getExerciseTips() { return exerciseTips; }
    public void setExerciseTips(List<String> exerciseTips) { this.exerciseTips = exerciseTips; }

    public List<String> getVariations() { return variations; }
    public void setVariations(List<String> variations) { this.variations = variations; }

    public List<String> getRelatedExerciseIds() { return relatedExerciseIds; }
    public void setRelatedExerciseIds(List<String> relatedExerciseIds) { this.relatedExerciseIds = relatedExerciseIds; }

    // --- Add key getter/setter for Firebase ---
    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
}
