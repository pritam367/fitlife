package com.example.fitlife.ui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.fitlife.R;
import com.example.fitlife.model.Workout;
import com.example.fitlife.utils.ImageUtils;
import com.example.fitlife.utils.SessionManager;
import com.example.fitlife.viewmodel.WorkoutViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class CreateWorkoutActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 101;
    private static final int REQUEST_GALLERY_PICK = 102;
    private static final int REQUEST_LOCATION_PICK = 103;

    private TextInputEditText etTitle, etSets, etReps, etInstructions, etCustomEquipment;
    private TextInputLayout tilCustomEquipment;
    private Spinner spinnerEquipment;
    private ImageView ivWorkout;
    private TextView tvLocation;
    private Button btnAddImage, btnSetLocation, btnSave;

    private WorkoutViewModel workoutViewModel;
    private Workout currentWorkout;

    // State variables
    private int workoutId = -1;
    private String currentPhotoPath;
    private double latitude = 0.0;
    private double longitude = 0.0;
    private String locationAddress = ""; // Variable for address name
    private Uri photoUriForCamera;

    // Define Equipment Options
    private final String[] equipmentOptions = {
            "Select Equipment...",
            "None (Bodyweight)",
            "Dumbbells",
            "Barbell",
            "Kettlebell",
            "Machine",
            "Resistance Bands",
            "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_workout);

        workoutViewModel = new ViewModelProvider(this).get(WorkoutViewModel.class);

        // Restore state if rotated
        if (savedInstanceState != null) {
            currentPhotoPath = savedInstanceState.getString("photo_path");
            latitude = savedInstanceState.getDouble("latitude");
            longitude = savedInstanceState.getDouble("longitude");
            locationAddress = savedInstanceState.getString("location_address");
            String uriString = savedInstanceState.getString("camera_uri");
            if (uriString != null) photoUriForCamera = Uri.parse(uriString);
        }

        initViews();
        setupToolbar();
        setupSpinner();

        workoutId = getIntent().getIntExtra("workout_id", -1);
        if (workoutId != -1) {
            loadWorkoutDetails();
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Edit Workout");
            btnSave.setText("Update Workout");
        } else {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Create Workout");
            btnSave.setText("Save Workout");
        }

        setupListeners();
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etSets = findViewById(R.id.etSets);
        etReps = findViewById(R.id.etReps);
        etInstructions = findViewById(R.id.etInstructions);

        spinnerEquipment = findViewById(R.id.spinnerEquipment);
        tilCustomEquipment = findViewById(R.id.tilCustomEquipment);
        etCustomEquipment = findViewById(R.id.etCustomEquipment);

        ivWorkout = findViewById(R.id.ivWorkout);
        tvLocation = findViewById(R.id.tvLocation);

        btnAddImage = findViewById(R.id.btnAddImage);
        btnSetLocation = findViewById(R.id.btnSetLocation);
        btnSave = findViewById(R.id.btnSave);
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, equipmentOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEquipment.setAdapter(adapter);

        spinnerEquipment.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = equipmentOptions[position];
                if (selected.equals("Other")) {
                    tilCustomEquipment.setVisibility(View.VISIBLE);
                } else {
                    tilCustomEquipment.setVisibility(View.GONE);
                    etCustomEquipment.setText("");
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupListeners() {
        btnAddImage.setOnClickListener(v -> showImagePickerDialog());

        btnSetLocation.setOnClickListener(v -> {
            Intent intent = new Intent(this, MapActivity.class);
            startActivityForResult(intent, REQUEST_LOCATION_PICK);
        });

        btnSave.setOnClickListener(v -> saveWorkout());
    }

    private void showImagePickerDialog() {
        final CharSequence[] options = {"Take Photo", "Choose from Gallery", "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Photo");
        builder.setItems(options, (dialog, item) -> {
            if (options[item].equals("Take Photo")) {
                if (ImageUtils.checkCameraPermission(this)) {
                    openCamera();
                }
            } else if (options[item].equals("Choose from Gallery")) {
                if (ImageUtils.checkStoragePermission(this)) {
                    openGallery();
                }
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
            } else {
                Toast.makeText(this, "Camera not found", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            Toast.makeText(this, "Error creating image file", Toast.LENGTH_SHORT).show();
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
                int targetW = (ivWorkout.getWidth() == 0) ? 500 : ivWorkout.getWidth();
                int targetH = (ivWorkout.getHeight() == 0) ? 500 : ivWorkout.getHeight();
                Bitmap bitmap = ImageUtils.loadBitmapFromFile(currentPhotoPath, targetW, targetH);
                if (bitmap != null) {
                    ivWorkout.setImageBitmap(bitmap);
                    ivWorkout.setVisibility(View.VISIBLE);
                }
            } else if (requestCode == REQUEST_GALLERY_PICK && data != null) {
                Uri selectedImageUri = data.getData();
                if (selectedImageUri != null) {
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImageUri);
                        String filename = "IMG_" + System.currentTimeMillis() + ".jpg";
                        String newPath = ImageUtils.saveBitmapToFile(this, bitmap, filename);
                        if (newPath != null) {
                            currentPhotoPath = newPath;
                            ivWorkout.setImageBitmap(bitmap);
                            ivWorkout.setVisibility(View.VISIBLE);
                        }
                    } catch (IOException e) {
                        Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                    }
                }
            } else if (requestCode == REQUEST_LOCATION_PICK && data != null) {
                latitude = data.getDoubleExtra("latitude", 0.0);
                longitude = data.getDoubleExtra("longitude", 0.0);
                // Capture address from MapActivity intent result
                locationAddress = data.getStringExtra("address");
                updateLocationUI();
            }
        }
    }

    private void updateLocationUI() {
        if (latitude != 0.0 && longitude != 0.0) {
            // Show address if available, otherwise coordinates
            String display = (locationAddress != null && !locationAddress.isEmpty() && !locationAddress.equals("Unknown Location"))
                    ? "📍 " + locationAddress
                    : String.format(Locale.getDefault(), "📍 %.5f, %.5f", latitude, longitude);

            tvLocation.setText(display);
            tvLocation.setTextColor(getResources().getColor(R.color.orange_primary));
            tvLocation.setOnClickListener(v -> {
                String uri = String.format(Locale.ENGLISH, "geo:%f,%f", latitude, longitude);
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                startActivity(intent);
            });
        }
    }

    private void loadWorkoutDetails() {
        workoutViewModel.getWorkoutById(workoutId).observe(this, workout -> {
            if (workout != null) {
                currentWorkout = workout;
                etTitle.setText(workout.getTitle());
                etSets.setText(String.valueOf(workout.getSets()));
                etReps.setText(String.valueOf(workout.getReps()));
                etInstructions.setText(workout.getInstructions());

                String savedEquipment = workout.getEquipment();
                List<String> optionsList = Arrays.asList(equipmentOptions);
                if (optionsList.contains(savedEquipment)) {
                    int index = optionsList.indexOf(savedEquipment);
                    spinnerEquipment.setSelection(index);
                } else {
                    int otherIndex = optionsList.indexOf("Other");
                    spinnerEquipment.setSelection(otherIndex);
                    tilCustomEquipment.setVisibility(View.VISIBLE);
                    etCustomEquipment.setText(savedEquipment);
                }

                currentPhotoPath = workout.getImageUri();
                if (currentPhotoPath != null && !currentPhotoPath.isEmpty()) {
                    Glide.with(this).load(currentPhotoPath).placeholder(R.drawable.ic_fitness).into(ivWorkout);
                    ivWorkout.setVisibility(View.VISIBLE);
                }

                latitude = workout.getLatitude();
                longitude = workout.getLongitude();
                // Load saved address
                locationAddress = workout.getLocationName();
                updateLocationUI();
            }
        });
    }

    private void saveWorkout() {
        String title = etTitle.getText().toString().trim();
        String setsStr = etSets.getText().toString().trim();
        String repsStr = etReps.getText().toString().trim();
        String instructions = etInstructions.getText().toString().trim();

        String equipment = spinnerEquipment.getSelectedItem().toString();
        if (equipment.equals("Select Equipment...")) {
            Toast.makeText(this, "Please select equipment", Toast.LENGTH_SHORT).show();
            return;
        }
        if (equipment.equals("Other")) {
            equipment = etCustomEquipment.getText().toString().trim();
            if (equipment.isEmpty()) {
                Toast.makeText(this, "Please specify the equipment", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (title.isEmpty() || setsStr.isEmpty() || repsStr.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int sets = Integer.parseInt(setsStr);
            int reps = Integer.parseInt(repsStr);
            SessionManager sessionManager = new SessionManager(this);
            int userId = sessionManager.getUserId();

            if (workoutId == -1) {
                // Pass locationAddress to Constructor
                Workout workout = new Workout(title, sets, reps, equipment, instructions, currentPhotoPath, userId, latitude, longitude, locationAddress);
                workoutViewModel.insert(workout);
                Toast.makeText(this, "Workout saved!", Toast.LENGTH_SHORT).show();
            } else {
                currentWorkout.setTitle(title);
                currentWorkout.setSets(sets);
                currentWorkout.setReps(reps);
                currentWorkout.setEquipment(equipment);
                currentWorkout.setInstructions(instructions);
                currentWorkout.setImageUri(currentPhotoPath);
                currentWorkout.setLatitude(latitude);
                currentWorkout.setLongitude(longitude);
                // Set address explicitly
                currentWorkout.setLocationName(locationAddress);

                workoutViewModel.update(currentWorkout);
                Toast.makeText(this, "Workout updated!", Toast.LENGTH_SHORT).show();
            }
            finish();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            if (requestCode == 200) openCamera();
            else if (requestCode == 201) openGallery();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("photo_path", currentPhotoPath);
        outState.putDouble("latitude", latitude);
        outState.putDouble("longitude", longitude);
        outState.putString("location_address", locationAddress);
        if (photoUriForCamera != null) outState.putString("camera_uri", photoUriForCamera.toString());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_share, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_share) {
            shareWorkout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void shareWorkout() {
        if (currentWorkout == null) {
            Toast.makeText(this, "Save workout first", Toast.LENGTH_SHORT).show();
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Workout: ").append(currentWorkout.getTitle());
        if(currentWorkout.getLatitude() != 0) {
            sb.append("\nLocation: http://maps.google.com/?q=").append(currentWorkout.getLatitude()).append(",").append(currentWorkout.getLongitude());
        }
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("smsto:"));
        intent.putExtra("sms_body", sb.toString());
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}