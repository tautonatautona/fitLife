package com.example.fitlife.Fragments;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitlife.R;
import com.example.fitlife.Repository.ExerciseDBAPI;
import com.example.fitlife.Repository.ExerciseModel;
import com.example.fitlife.adapter.FitnessAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class HomePageFragment extends Fragment {

    private FloatingActionButton fab;
    private RecyclerView horizontalRecyclerView;
    private RecyclerView verticalRecyclerView;
    private FitnessAdapter horizontalAdapter;
    private FitnessAdapter verticalAdapter;
    private final List<ExerciseModel> exerciseModels = new ArrayList<>();
    private final Handler handler = new Handler();
    private Runnable autoScroll;

    private static final String BASE_URL = "https://v2.exercisedb.dev/";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home_page, container, false);

        // Initialize RecyclerViews
        horizontalRecyclerView = view.findViewById(R.id.featuredRecyclerView);
        horizontalRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));

        verticalRecyclerView = view.findViewById(R.id.recyclerView);
        verticalRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));

        // Initialize adapters
        horizontalAdapter = new FitnessAdapter(requireContext(), exerciseModels);
        verticalAdapter = new FitnessAdapter(requireContext(), exerciseModels);

        horizontalRecyclerView.setAdapter(horizontalAdapter);
        verticalRecyclerView.setAdapter(verticalAdapter);

        fab = view.findViewById(R.id.fab);
        ProgressBar progressBar = view.findViewById(R.id.progressBar);
        progressBar.setVisibility(View.VISIBLE);

        // Fetch exercises from ExerciseDB API
        fetchExercises(progressBar);

        // Auto-scroll horizontal RecyclerView
        setupAutoScroll();

        // FAB click to add new exercise/recipe fragment
        fab.setOnClickListener(view1 -> {
            Fragment addRecipeFragment = new AddFitnessFragment();
            FragmentManager fragmentManager = getParentFragmentManager();
            fragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, addRecipeFragment)
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }

    private void fetchExercises(ProgressBar progressBar) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ExerciseDBAPI api = retrofit.create(ExerciseDBAPI.class);
        Call<List<ExerciseModel>> call = api.getAllExercises(); // Replace with correct API call

        call.enqueue(new Callback<List<ExerciseModel>>() {
            @Override
            public void onResponse(@NonNull Call<List<ExerciseModel>> call, @NonNull Response<List<ExerciseModel>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    exerciseModels.clear();
                    exerciseModels.addAll(response.body());
                    horizontalAdapter.notifyDataSetChanged();
                    verticalAdapter.notifyDataSetChanged();
                } else {
                    Log.e("HomePageFragment", "Failed to fetch exercises: " + response.code());
                    Toast.makeText(requireContext(), "Failed to load exercises.", Toast.LENGTH_SHORT).show();
                }
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onFailure(@NonNull Call<List<ExerciseModel>> call, @NonNull Throwable t) {
                Log.e("HomePageFragment", "Network error: " + t.getMessage());
                Toast.makeText(requireContext(), "Network error. Please check your connection.", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void setupAutoScroll() {
        autoScroll = () -> {
            LinearLayoutManager layoutManager = (LinearLayoutManager) horizontalRecyclerView.getLayoutManager();
            if (layoutManager != null) {
                int nextItem = layoutManager.findFirstVisibleItemPosition() + 1;
                if (nextItem >= horizontalAdapter.getItemCount()) {
                    nextItem = 0;
                }
                horizontalRecyclerView.smoothScrollToPosition(nextItem);
                handler.postDelayed(autoScroll, 3000);
            }
        };
        handler.postDelayed(autoScroll, 3000);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(autoScroll);
    }
}
