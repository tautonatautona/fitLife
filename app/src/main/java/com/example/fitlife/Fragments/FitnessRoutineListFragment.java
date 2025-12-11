package com.example.fitlife.Fragments;

import android.annotation.SuppressLint;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitlife.R;
import com.example.fitlife.Repository.ExerciseModel;
import com.example.fitlife.adapter.FitnessAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FitnessRoutineListFragment extends Fragment {

    private DatabaseReference databaseReference;
    private ValueEventListener eventListener;
    private List<ExerciseModel> dataList;
    private FitnessAdapter adapter;
    private ProgressBar progressBar;
    private TextView noResultsTextView;
    private final Handler searchHandler = new Handler();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_grocery_list, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        SearchView searchView = view.findViewById(R.id.search);
        progressBar = view.findViewById(R.id.progressBar);
        noResultsTextView = view.findViewById(R.id.noResultsTextView);

        searchView.clearFocus();

        int numberOfColumns = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE ? 2 : 1;
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), numberOfColumns));

        dataList = new ArrayList<>();
        adapter = new FitnessAdapter(getContext(), dataList);
        recyclerView.setAdapter(adapter);

        databaseReference = FirebaseDatabase.getInstance().getReference("mealmate_recipes_groceryList");

        progressBar.setVisibility(View.VISIBLE);

        // Firebase event listener
        eventListener = databaseReference.addValueEventListener(new ValueEventListener() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                dataList.clear();
                for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                    ExerciseModel exercise = itemSnapshot.getValue(ExerciseModel.class);
                    if (exercise != null) {
                        exercise.setExerciseId(itemSnapshot.getKey());  // Save Firebase key as exerciseId
                        dataList.add(exercise);
                    }
                }
                adapter.updateDataList(dataList);
                progressBar.setVisibility(View.GONE);
                noResultsTextView.setVisibility(dataList.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Error fetching data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                retryDataFetch();
            }
        });

        // Search filter
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                searchHandler.removeCallbacksAndMessages(null);
                searchHandler.postDelayed(() -> searchList(newText), 300);
                return true;
            }
        });

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (eventListener != null) {
            databaseReference.removeEventListener(eventListener);
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private void searchList(String text) {
        if (text == null || text.isEmpty()) {
            adapter.updateDataList(dataList);
            noResultsTextView.setVisibility(dataList.isEmpty() ? View.VISIBLE : View.GONE);
            return;
        }

        ArrayList<ExerciseModel> searchList = new ArrayList<>();
        for (ExerciseModel exercise : dataList) {
            String title = exercise.getName() != null ? exercise.getName() : "";
            String bodyParts = exercise.getBodyParts() != null ? exercise.getBodyParts().toString() : "";

            if (title.toLowerCase().contains(text.toLowerCase()) ||
                    bodyParts.toLowerCase().contains(text.toLowerCase())) {
                searchList.add(exercise);
            }
        }
        adapter.updateDataList(searchList);
        noResultsTextView.setVisibility(searchList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void retryDataFetch() {
        Toast.makeText(getContext(), "Retrying...", Toast.LENGTH_SHORT).show();
        new Handler().postDelayed(() -> {
            progressBar.setVisibility(View.VISIBLE);
            databaseReference.addValueEventListener(eventListener);
        }, 3000);
    }
}
