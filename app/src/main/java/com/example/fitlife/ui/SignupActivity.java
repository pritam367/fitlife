package com.example.fitlife.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.fitlife.R;
import com.example.fitlife.data.AppDatabase;
import com.example.fitlife.data.UserDao;
import com.example.fitlife.model.User;
import com.example.fitlife.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

public class SignupActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etPassword, etEmail;
    private AppDatabase database;
    private UserDao userDao;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Initialize database and session
        database = AppDatabase.getDatabase(this);
        userDao = database.userDao();
        sessionManager = new SessionManager(this);

        // Initialize views
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etEmail = findViewById(R.id.etEmail);
        Button btnSignup = findViewById(R.id.btnSignup);
        TextView tvLoginLink = findViewById(R.id.tvLoginLink);

        // Signup button click
        btnSignup.setOnClickListener(v -> registerUser());

        // Login link click
        tvLoginLink.setOnClickListener(v -> {
            Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void registerUser() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        // Validate inputs
        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            // Check if username exists
            User existingUser = userDao.findByUsername(username);
            if (existingUser != null) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Username already exists", Toast.LENGTH_SHORT).show());
                return;
            }

            // Check if email exists
            User existingEmail = userDao.findByEmail(email);
            if (existingEmail != null) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Email already registered", Toast.LENGTH_SHORT).show());
                return;
            }

            // Create new user
            User newUser = new User(username, email, password);
            long userId = userDao.insert(newUser);

            runOnUiThread(() -> {
                if (userId > 0) {
                    // Save session with the new user
                    sessionManager.createLoginSession((int) userId, username, email);

                    Toast.makeText(this, "Account created successfully", Toast.LENGTH_SHORT).show();

                    // Navigate to MainActivity
                    Intent intent = new Intent(SignupActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}