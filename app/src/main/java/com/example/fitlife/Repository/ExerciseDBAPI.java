package com.example.fitlife.Repository;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

import java.util.List;

public interface ExerciseDBAPI {

    // Base URL should be used in Retrofit builder, not here
    // String BASE_URL = "https://v2.exercisedb.dev/api/v1/";

    // Get all exercises
    @GET("exercises")
    Call<List<ExerciseModel>> getAllExercises();

    // Get exercises with pagination
    @GET("exercises")
    Call<List<ExerciseModel>> getExercises(
            @Query("offset") Integer offset,
            @Query("limit") Integer limit
    );

    // Get single exercise by ID
    @GET("exercises/{id}")
    Call<ExerciseModel> getExerciseById(@Path("id") String exerciseId);
}
