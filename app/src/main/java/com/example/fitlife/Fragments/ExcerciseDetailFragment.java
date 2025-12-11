package com.example.fitlife.Fragments;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.text.Html;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.bumptech.glide.Glide;
import com.example.fitlife.Model.Exercise;
import com.example.fitlife.R;
import com.example.fitlife.Utils.ShakeDetector;
import com.github.clans.fab.FloatingActionButton;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.ArrayList;
import java.util.List;

public class ExcerciseDetailFragment extends Fragment {

    TextView detailTitle, textInstructions;
    ImageView detailImage;
    FloatingActionButton deleteButton, editButton;
    String key, imageUrl, id;
    CheckBox checkboxCompleted;
    DatabaseReference databaseReference;
    private ShakeDetector shakeDetector;
    private Vibrator vibrator;

    private GestureDetector gestureDetector;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recipe_detail, container, false);

        detailImage = view.findViewById(R.id.detailImage);
        detailTitle = view.findViewById(R.id.detailTitle);
        textInstructions = view.findViewById(R.id.textInstructions);
        deleteButton = view.findViewById(R.id.deleteButton);
        editButton = view.findViewById(R.id.editButton);
        checkboxCompleted = view.findViewById(R.id.checkboxCompleted);

        vibrator = (Vibrator) requireContext().getSystemService(Context.VIBRATOR_SERVICE);
        shakeDetector = new ShakeDetector(requireContext(), this::deleteExercise);

        gestureDetector = new GestureDetector(requireContext(), new GestureListener());

        // Load exercise data from arguments
        Bundle bundle = getArguments();
        if (bundle != null) {
            detailTitle.setText(bundle.getString("Title"));
            id = bundle.getString("id");
            key = bundle.getString("key");
            imageUrl = bundle.getString("Image");
            Glide.with(this).load(imageUrl).into(detailImage);
            textInstructions.setText(bundle.getString("Instructions"));
        }

        deleteButton.setOnClickListener(v -> deleteExercise());
        editButton.setOnClickListener(v -> navigateToEditExercise());

        checkboxCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) markExerciseAsCompleted();
            else unmarkExerciseAsCompleted();
        });

        view.setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));

        return view;
    }

    @Override
    public void onResume() { super.onResume(); shakeDetector.start(); }

    @Override
    public void onPause() { super.onPause(); shakeDetector.stop(); }

    private class GestureListener extends GestureDetector.SimpleOnGestureListener {
        private static final int SWIPE_THRESHOLD = 100;
        private static final int SWIPE_VELOCITY_THRESHOLD = 100;

        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            try {
                float diffX = e2.getX() - e1.getX();
                if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD && diffX < 0) {
                    deleteExercise();
                    return true;
                }
            } catch (Exception e) { e.printStackTrace(); }
            return false;
        }
    }

    private void navigateToEditExercise() {
        UpdateExerciseFragment fragment = new UpdateExerciseFragment();
        Bundle bundle = new Bundle();
        bundle.putString("Title", detailTitle.getText().toString());
        bundle.putString("Instructions", textInstructions.getText().toString());
        bundle.putString("Image", imageUrl);
        bundle.putString("key", key);
        bundle.putString("id", id);
        fragment.setArguments(bundle);

        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }

    private void navigateToMyExercises() {
        Fragment myExercises = new MyFitnessRoutineFragment();
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, myExercises)
                .addToBackStack(null)
                .commit();
    }

    private void deleteExercise() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Exercise")
                .setMessage("Are you sure you want to delete this exercise?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    if (vibrator != null && vibrator.hasVibrator())
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            vibrator.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE));
                        }

                    if (key != null && !key.isEmpty()) {
                        databaseReference = FirebaseDatabase.getInstance()
                                .getReference("exercises")
                                .child(key);

                        databaseReference.removeValue().addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(getContext(), "Exercise deleted successfully", Toast.LENGTH_SHORT).show();
                                navigateToMyExercises();
                            } else {
                                Toast.makeText(getContext(), "Failed to delete the exercise", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else Toast.makeText(getContext(), "Invalid exercise key", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .setCancelable(false)
                .show();
    }

    private void markExerciseAsCompleted() {
        if (key == null || key.isEmpty()) return;

        Exercise exercise = new Exercise();
        exercise.setKey(key);
        exercise.setName(detailTitle.getText().toString());
        exercise.setImageUrl(imageUrl);

        databaseReference = FirebaseDatabase.getInstance()
                .getReference("completed_exercises")
                .child(key);

        databaseReference.setValue(exercise).addOnSuccessListener(aVoid ->
                Toast.makeText(requireContext(), "Marked as completed", Toast.LENGTH_SHORT).show()
        ).addOnFailureListener(e ->
                Toast.makeText(requireContext(), "Error marking as completed", Toast.LENGTH_SHORT).show()
        );
    }

    private void unmarkExerciseAsCompleted() {
        if (key == null || key.isEmpty()) return;

        databaseReference = FirebaseDatabase.getInstance()
                .getReference("completed_exercises")
                .child(key);

        databaseReference.removeValue().addOnSuccessListener(aVoid ->
                Toast.makeText(requireContext(), "Unmarked as completed", Toast.LENGTH_SHORT).show()
        ).addOnFailureListener(e ->
                Toast.makeText(requireContext(), "Error unmarking as completed", Toast.LENGTH_SHORT).show()
        );
    }
}
