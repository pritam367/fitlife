package com.example.fitlife.ui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.fitlife.R;
import com.example.fitlife.model.User;
import com.example.fitlife.utils.ImageUtils;
import com.example.fitlife.utils.SessionManager;
import com.example.fitlife.viewmodel.UserViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.IOException;

public class EditProfileActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 101;
    private static final int REQUEST_GALLERY_PICK = 102;

    private ImageView ivProfile;
    private TextInputEditText etUsername, etNewPassword;
    private Button btnSave;
    private UserViewModel userViewModel;
    private SessionManager sessionManager;
    private User currentUser;

    private String currentPhotoPath;
    private Uri photoUriForCamera;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        initViews();

        sessionManager = new SessionManager(this);
        int userId = sessionManager.getUserId();

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        userViewModel.getUser(userId).observe(this, user -> {
            if (user != null) {
                currentUser = user;
                populateData();
            }
        });

        setupListeners();
    }

    private void initViews() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        ivProfile = findViewById(R.id.ivProfile);
        etUsername = findViewById(R.id.etUsername);
        etNewPassword = findViewById(R.id.etNewPassword);
        btnSave = findViewById(R.id.btnSave);
    }

    private void populateData() {
        etUsername.setText(currentUser.getUsername());

        if (currentUser.getProfileImage() != null) {
            currentPhotoPath = currentUser.getProfileImage();
            Glide.with(this)
                    .load(currentPhotoPath)
                    .placeholder(R.drawable.ic_profile)
                    .into(ivProfile);
        }
    }

    private void setupListeners() {
        ivProfile.setOnClickListener(v -> showImagePickerDialog());

        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void showImagePickerDialog() {
        final CharSequence[] options = {"Take Photo", "Choose from Gallery", "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Change Profile Picture");
        builder.setItems(options, (dialog, item) -> {
            if (options[item].equals("Take Photo")) {
                if (ImageUtils.checkCameraPermission(this)) openCamera();
            } else if (options[item].equals("Choose from Gallery")) {
                if (ImageUtils.checkStoragePermission(this)) openGallery();
            } else {
                dialog.dismiss();
            }
        });
        builder.show();
    }

    private void openCamera() {
        try {
            File photoFile = ImageUtils.createImageFile(this);
            currentPhotoPath = photoFile.getAbsolutePath();
            photoUriForCamera = ImageUtils.getCameraUri(this, photoFile);
            Intent intent = ImageUtils.getCameraIntent(this, photoUriForCamera);
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(intent, REQUEST_IMAGE_CAPTURE);
            }
        } catch (IOException e) {
            Toast.makeText(this, "Error creating file", Toast.LENGTH_SHORT).show();
        }
    }

    private void openGallery() {
        Intent intent = ImageUtils.getGalleryIntent();
        startActivityForResult(intent, REQUEST_GALLERY_PICK);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_IMAGE_CAPTURE) {
                // For simplified display, we just reload via Glide
                Glide.with(this).load(currentPhotoPath).into(ivProfile);
            } else if (requestCode == REQUEST_GALLERY_PICK && data != null) {
                Uri selectedImageUri = data.getData();
                if (selectedImageUri != null) {
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImageUri);
                        String filename = "PROFILE_" + System.currentTimeMillis() + ".jpg";
                        String newPath = ImageUtils.saveBitmapToFile(this, bitmap, filename);
                        if (newPath != null) {
                            currentPhotoPath = newPath;
                            Glide.with(this).load(currentPhotoPath).into(ivProfile);
                        }
                    } catch (IOException e) {
                        Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }

    private void saveProfile() {
        String newUsername = etUsername.getText().toString().trim();
        String newPassword = etNewPassword.getText().toString().trim();

        if (newUsername.isEmpty()) {
            Toast.makeText(this, "Username cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        currentUser.setUsername(newUsername);

        if (!newPassword.isEmpty()) {
            currentUser.setPassword(newPassword);
        }

        if (currentPhotoPath != null) {
            currentUser.setProfileImage(currentPhotoPath);
        }

        userViewModel.updateUser(currentUser);

        // Update Session Manager if username changed
        sessionManager.createLoginSession(currentUser.getId(), newUsername);

        Toast.makeText(this, "Profile Updated!", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            if (requestCode == 200) openCamera();
            else if (requestCode == 201) openGallery();
        }
    }
}