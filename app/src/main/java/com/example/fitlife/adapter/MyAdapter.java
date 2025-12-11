package com.example.fitlife.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.fitlife.Fragments.ExcerciseDetailFragment;
import com.example.fitlife.Model.Exercise;
import com.example.fitlife.R;

import java.util.ArrayList;
import java.util.List;

public class MyAdapter extends RecyclerView.Adapter<MyAdapter.MyViewHolder> {

    private final Context context;
    private List<Exercise> dataList;

    public MyAdapter(Context context, List<Exercise> dataList) {
        this.context = context;
        this.dataList = dataList != null ? dataList : new ArrayList<>();
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recycler_item, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Exercise dataItem = dataList.get(position);

        // Load image
        String imageUrl = dataItem.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.error_image)
                    .into(holder.recImage);
        } else {
            holder.recImage.setImageResource(R.drawable.placeholder_image);
        }

        // Set title and overview
        holder.recTitle.setText(dataItem.getName() != null ? dataItem.getName() : "No Title");
        holder.recDesc.setText(dataItem.getOverview() != null ? dataItem.getOverview() : "No Description");

        holder.recCard.setOnClickListener(v -> {
            ExcerciseDetailFragment detailFragment = new ExcerciseDetailFragment();
            Bundle bundle = new Bundle();

            bundle.putString("Id", dataItem.getExerciseId());
            bundle.putString("Image", imageUrl != null ? imageUrl : "");
            bundle.putString("Title", dataItem.getName() != null ? dataItem.getName() : "");
            bundle.putString("Description", dataItem.getOverview() != null ? dataItem.getOverview() : "");
            bundle.putString("Instructions", dataItem.getInstructions() != null
                    ? dataItem.getInstructions().toString()
                    : "No Instructions");
            bundle.putString("Ingredient", dataItem.getEquipments() != null
                    ? dataItem.getEquipments().toString()
                    : "No Equipments");

            detailFragment.setArguments(bundle);

            ((FragmentActivity) context).getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, detailFragment)
                    .addToBackStack(null)
                    .commit();
        });
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void searchDataList(List<Exercise> searchList) {
        dataList = searchList != null ? searchList : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class MyViewHolder extends RecyclerView.ViewHolder {
        ImageView recImage;
        TextView recTitle, recDesc;
        CardView recCard;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            recImage = itemView.findViewById(R.id.recImage);
            recTitle = itemView.findViewById(R.id.recTitle);
            recDesc = itemView.findViewById(R.id.recDesc);
            recCard = itemView.findViewById(R.id.recCard);
        }
    }
}
