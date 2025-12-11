package com.example.fitlife.Fragments;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.example.fitlife.Model.Exercise;
import com.example.fitlife.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class UpdateExerciseFragment extends Fragment {

    private static final String TAG = "UpdateExerciseFragment";

    private ImageView updateImage;
    private Button updateButton;
    private EditText updateTitle, updateInstructions;
    private String key, oldImageURL;
    private Uri uri;
    private DatabaseReference databaseReference;
    private AlertDialog dialog;

    private ActivityResultLauncher<Intent> activityResultLauncher;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_update_recipe, container, false);

        updateButton = view.findViewById(R.id.updateButton);
        updateImage = view.findViewById(R.id.updateImage);
        updateTitle = view.findViewById(R.id.updateTitle);
        updateInstructions = view.findViewById(R.id.updateInstructions);

        // Load Exercise object from bundle
        Bundle bundle = getArguments();
        if (bundle != null) {
            oldImageURL = bundle.getString("Image");
            key = bundle.getString("key");
            updateTitle.setText(bundle.getString("Title"));
            updateInstructions.setText(bundle.getString("Instructions"));

            if (oldImageURL != null) {
                Glide.with(getContext()).load(oldImageURL).into(updateImage);
            }
        }

        // Initialize ActivityResultLauncher for image selection
        activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null && data.getData() != null) {
                            uri = data.getData();
                            updateImage.setImageURI(uri);
                        }
                    } else if (oldImageURL != null) {
                        Glide.with(getContext()).load(oldImageURL).into(updateImage);
                    }
                }
        );

        databaseReference = FirebaseDatabase.getInstance()
                .getReference("exercises") // Firebase node for exercises
                .child(key);

        updateImage.setOnClickListener(v -> {
            Intent photoPicker = new Intent(Intent.ACTION_PICK);
            photoPicker.setType("image/*");
            activityResultLauncher.launch(photoPicker);
        });

        updateButton.setOnClickListener(v -> saveData());

        return view;
    }

    private void saveData() {
        if (uri == null && oldImageURL != null) {
            uri = Uri.parse(oldImageURL);
        }
        if (uri != null) {
            uploadImage(uri);
        } else {
            Toast.makeText(getContext(), "Invalid image URI", Toast.LENGTH_SHORT).show();
        }
    }

    private void uploadImage(Uri imageUri) {
        dialog = new AlertDialog.Builder(requireContext())
                .setCancelable(false)
                .setView(R.layout.progress_layout)
                .create();
        dialog.show();

        File tempFile = new File(requireContext().getCacheDir(), "temp_image.jpg");

        Glide.with(getContext())
                .asBitmap()
                .load(imageUri)
                .into(new CustomTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        try (FileOutputStream out = new FileOutputStream(tempFile)) {
                            resource.compress(Bitmap.CompressFormat.JPEG, 100, out);
                            Uri localUri = Uri.fromFile(tempFile);

                            StorageReference storageReference = FirebaseStorage.getInstance()
                                    .getReference("exercises")
                                    .child(Objects.requireNonNull(localUri.getLastPathSegment()));

                            storageReference.putFile(localUri)
                                    .addOnSuccessListener(taskSnapshot -> taskSnapshot.getStorage()
                                            .getDownloadUrl()
                                            .addOnSuccessListener(newImageUri -> {
                                                updateExerciseData(newImageUri.toString());
                                                dialog.dismiss();
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(getContext(), "Failed to retrieve image URL", Toast.LENGTH_SHORT).show();
                                                dialog.dismiss();
                                            }))
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(getContext(), "Image upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                        dialog.dismiss();
                                    });

                        } catch (IOException e) {
                            Toast.makeText(getContext(), "Error saving image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        }
                    }

                    @Override
                    public void onLoadCleared(@Nullable Drawable placeholder) { }
                });
    }

    private void updateExerciseData(String newImageUrl) {
        String title = updateTitle.getText().toString().trim();
        String instructionsText = updateInstructions.getText().toString().trim();
        List<String> instructionsList = Collections.singletonList(instructionsText);

        Exercise exercise = new Exercise();
        exercise.setName(title);
        exercise.setImageUrl(newImageUrl);
        exercise.setInstructions(instructionsList);
        exercise.setKey(key);

        databaseReference.setValue(exercise)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        deleteOldImageIfExists();
                    } else {
                        Toast.makeText(getContext(), "Failed to update exercise", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void deleteOldImageIfExists() {
        if (oldImageURL != null && !oldImageURL.isEmpty()) {
            try {
                StorageReference oldRef = FirebaseStorage.getInstance().getReferenceFromUrl(oldImageURL);
                oldRef.delete()
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(getContext(), "Exercise updated successfully", Toast.LENGTH_SHORT).show();
                            if (getActivity() != null) getActivity().onBackPressed();
                        })
                        .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to delete old image: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            } catch (IllegalArgumentException e) {
                Log.e(TAG, "Invalid Firebase Storage URL: " + oldImageURL, e);
            }
        } else if (getActivity() != null) {
            getActivity().onBackPressed();
        }
    }
}
