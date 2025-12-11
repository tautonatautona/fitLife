package com.example.fitlife.Fragments;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.fitlife.Model.Exercise;
import com.example.fitlife.R;
import com.example.fitlife.Utils.ShakeDetector;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class FitnessRoutineDetailFragment extends Fragment {

    private TextView detailTitle, textViewIngredients, textStepsToCook;
    private ImageView detailImage, sendSms, addToMyRecipes, addToGroceryList;
    private CheckBox checkboxPurchased;
    private String key, imageUrl;
    private DatabaseReference databaseReference;
    private ShakeDetector shakeDetector;
    private Vibrator vibrator;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_spoonacula_recipe_detail, container, false);

        // Initialize views
        detailImage = view.findViewById(R.id.detailImage);
        detailTitle = view.findViewById(R.id.detailTitle);
        textViewIngredients = view.findViewById(R.id.textViewIngredients);
        textStepsToCook = view.findViewById(R.id.textStepsToCook);
        sendSms = view.findViewById(R.id.sendSms);
        addToMyRecipes = view.findViewById(R.id.addToMyRecipes);
      //  addToGroceryList = view.findViewById(R.id.addToGroceryList);
        checkboxPurchased = view.findViewById(R.id.checkboxPurchased);

        // Initialize services
        vibrator = (Vibrator) requireContext().getSystemService(Context.VIBRATOR_SERVICE);
        shakeDetector = new ShakeDetector(requireContext(), this::deleteRecipe);

        // Retrieve arguments from bundle
        Bundle bundle = getArguments();
        if (bundle != null) {
            detailTitle.setText(bundle.getString("Title"));
            key = bundle.getString("key");
            imageUrl = bundle.getString("Image");
            Glide.with(this).load(imageUrl).into(detailImage);
            textViewIngredients.setText(bundle.getString("Ingredient"));

            // Instructions
            List<String> recipeSteps = Collections.singletonList(bundle.getString("Instructions"));
            textStepsToCook.setText(Html.fromHtml(generateNumberedList(recipeSteps), Html.FROM_HTML_MODE_LEGACY));
        }

        // Setup listeners
        sendSms.setOnClickListener(v -> sendRecipeViaSms());
        addToMyRecipes.setOnClickListener(v -> addToMyRecipes());
        addToGroceryList.setOnClickListener(v -> addToGroceryList());

        checkboxPurchased.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) markRecipeAsPurchased();
            else unmarkRecipeAsPurchased();
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        shakeDetector.start();
    }

    @Override
    public void onPause() {
        super.onPause();
        shakeDetector.stop();
    }

    private String generateNumberedList(List<String> items) {
        StringBuilder numberedList = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            numberedList.append("<b>").append(i + 1).append(".</b> ").append(items.get(i)).append("<br>");
        }
        return numberedList.toString();
    }

    private void sendRecipeViaSms() {
        String message = "Check out this recipe: " + detailTitle.getText().toString() +
                "\nIngredients: " + textViewIngredients.getText().toString();

        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.putExtra("sms_body", message);
            intent.setType("vnd.android-dir/mms-sms");
            if (intent.resolveActivity(requireContext().getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(requireContext(), "No SMS app found", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Failed to send SMS: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void addToGroceryList() {
        databaseReference = FirebaseDatabase.getInstance().getReference("mealmate_recipes_groceryList");
        String newKey = databaseReference.push().getKey();

        if (newKey == null) {
            Toast.makeText(requireContext(), "Failed to generate a unique key.", Toast.LENGTH_SHORT).show();
            return;
        }

        Exercise exercise = new Exercise();
        exercise.setId(newKey);
        exercise.setKey(newKey);
        exercise.setTitle(detailTitle.getText().toString());
        exercise.setImageURL(imageUrl);
        List<String> ingredientsList = Arrays.asList(textViewIngredients.getText().toString().split(",\\s*"));
        exercise.setIngredients(ingredientsList);

        databaseReference.child(newKey).setValue(exercise)
                .addOnSuccessListener(aVoid -> Toast.makeText(requireContext(), "Added to Grocery List!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(requireContext(), "Failed to add to Grocery List.", Toast.LENGTH_SHORT).show());
    }

    private void addToMyRecipes() {
        databaseReference = FirebaseDatabase.getInstance().getReference("mealmate_recipes");
        String newKey = databaseReference.push().getKey();

        if (newKey == null) {
            Toast.makeText(requireContext(), "Failed to generate a unique key.", Toast.LENGTH_SHORT).show();
            return;
        }

        Exercise exercise = new Exercise();
        exercise.setId(newKey);
        exercise.setKey(newKey);
        exercise.setTitle(detailTitle.getText().toString());
        exercise.setImageURL(imageUrl);

        databaseReference.child(newKey).setValue(exercise)
                .addOnSuccessListener(aVoid -> Toast.makeText(requireContext(), "Added to My Recipes!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(requireContext(), "Failed to add to My Recipes.", Toast.LENGTH_SHORT).show());
    }

    private void markRecipeAsPurchased() {
        if (key == null || key.isEmpty()) {
            Toast.makeText(requireContext(), "Invalid recipe key", Toast.LENGTH_SHORT).show();
            return;
        }

        Exercise exercise = new Exercise();
        exercise.setId(key);
        exercise.setTitle(detailTitle.getText().toString());
        exercise.setImageURL(imageUrl);

        databaseReference = FirebaseDatabase.getInstance().getReference("mealmate_recipe_purchased").child(key);
        databaseReference.setValue(exercise)
                .addOnSuccessListener(aVoid -> Toast.makeText(requireContext(), "Marked as purchased", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(requireContext(), "Failed to mark as purchased", Toast.LENGTH_SHORT).show());
    }

    private void unmarkRecipeAsPurchased() {
        if (key == null || key.isEmpty()) {
            Toast.makeText(requireContext(), "Invalid recipe key", Toast.LENGTH_SHORT).show();
            return;
        }

        databaseReference = FirebaseDatabase.getInstance().getReference("mealmate_recipe_purchased").child(key);
        databaseReference.removeValue()
                .addOnSuccessListener(aVoid -> Toast.makeText(requireContext(), "Unmarked as purchased", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(requireContext(), "Failed to unmark as purchased", Toast.LENGTH_SHORT).show());
    }

    private void deleteRecipe() {
        // Vibrate on shake
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE));
            }
        }

        if (key != null && !key.isEmpty()) {
            databaseReference = FirebaseDatabase.getInstance().getReference("mealmate_recipes").child(key);
            databaseReference.removeValue()
                    .addOnSuccessListener(aVoid -> Toast.makeText(requireContext(), "Recipe deleted!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(requireContext(), "Failed to delete recipe: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        } else {
            Toast.makeText(requireContext(), "Invalid recipe key", Toast.LENGTH_SHORT).show();
        }
    }
}
