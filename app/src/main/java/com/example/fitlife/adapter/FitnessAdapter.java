package com.example.fitlife.adapter;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.fitlife.Fragments.ExcerciseDetailFragment;
import com.example.fitlife.R;
import com.example.fitlife.Repository.ExerciseModel;

import java.util.ArrayList;
import java.util.List;

public class FitnessAdapter extends RecyclerView.Adapter<FitnessAdapter.ExerciseViewHolder> {

    private final List<ExerciseModel> exerciseModels;
    private final Context context;

    public FitnessAdapter(Context context, List<ExerciseModel> exerciseModels) {
        this.context = context;
        this.exerciseModels = exerciseModels != null ? exerciseModels : new ArrayList<>();
    }

    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recipe, parent, false);
        return new ExerciseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {
        ExerciseModel exercise = exerciseModels.get(position);

        if (exercise != null) {
            // Set title
            holder.titleTextView.setText(exercise.getName() != null ? exercise.getName() : "No Title");

            // Load image
            Glide.with(context)
                    .load(exercise.getImageUrl())
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.error_image)
                    .into(holder.imageView);

            // Handle item click
            holder.itemView.setOnClickListener(v -> navigateToExerciseDetails(exercise));
        } else {
            Toast.makeText(context, "Invalid exercise data", Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToExerciseDetails(ExerciseModel exercise) {
        ExcerciseDetailFragment fragment = new ExcerciseDetailFragment();
        Bundle bundle = new Bundle();

        bundle.putString("Title", exercise.getName() != null ? exercise.getName() : "");
        bundle.putString("Image", exercise.getImageUrl() != null ? exercise.getImageUrl() : "");
        bundle.putString("Description", exercise.getOverview() != null ? exercise.getOverview() : "");
        bundle.putString("BodyParts", exercise.getBodyParts() != null ? exercise.getBodyParts().toString() : "");
        bundle.putString("Equipment", exercise.getEquipments() != null ? exercise.getEquipments().toString() : "");
        bundle.putString("Keywords", exercise.getKeywords() != null ? exercise.getKeywords().toString() : "");

        fragment.setArguments(bundle);

        ((FragmentActivity) context).getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }

    @Override
    public int getItemCount() {
        return exerciseModels.size();
    }

    // Method for updating data list (search/filter)
    public void updateDataList(List<ExerciseModel> filteredList) {
        exerciseModels.clear();
        exerciseModels.addAll(filteredList != null ? filteredList : new ArrayList<>());
        notifyDataSetChanged();
    }

    static class ExerciseViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView;
        ImageView imageView;

        public ExerciseViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.recTitle);
            imageView = itemView.findViewById(R.id.recImage);
        }
    }
}
