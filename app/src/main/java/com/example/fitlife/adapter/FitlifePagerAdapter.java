package com.example.fitlife.adapter;

import android.content.Context;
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
import com.example.fitlife.Model.Exercise;
import com.example.fitlife.R;
import com.example.fitlife.Repository.ExerciseModel;

import java.util.List;

public class FitlifePagerAdapter extends RecyclerView.Adapter<FitlifePagerAdapter.ViewHolder> {

    private final Context context;
    private List<ExerciseModel> exerciseModels;

    public FitlifePagerAdapter(Context context, List<ExerciseModel> exerciseModels) {
        this.context = context;
        this.exerciseModels = exerciseModels;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recipe, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ExerciseModel exercise = exerciseModels.get(position);

        if (exercise != null && exercise.getName() != null && !exercise.getName().isEmpty()) {
            holder.textView.setText(exercise.getName());

            Glide.with(holder.itemView.getContext())
                    .load(exercise.getImageUrl())
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.error_image)
                    .override(400, 400)
                    .into(holder.imageView);

            holder.itemView.setOnClickListener(v -> {
                // Navigate to Exercise detail fragment (create your fragment similar to SpoonacularRecipeDetailFragment)
                Toast.makeText(context, "Clicked: " + exercise.getName(), Toast.LENGTH_SHORT).show();
            });
        } else {
            Toast.makeText(context, "Invalid exercise data", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public int getItemCount() {
        return exerciseModels != null ? exerciseModels.size() : 0;
    }

    // Method to update the data list with search results
    public void updateDataList(List<ExerciseModel> newList) {
        this.exerciseModels = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView textView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.recImage);
            textView = itemView.findViewById(R.id.recTitle);
        }
    }
}
