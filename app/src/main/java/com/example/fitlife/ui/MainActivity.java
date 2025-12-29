package com.example.fitlife.ui;

import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.example.fitlife.R;
import com.example.fitlife.ui.fragments.HomeFragment;
import com.example.fitlife.ui.fragments.WorkoutFragment;
import com.example.fitlife.ui.fragments.ProfileFragment;
import com.example.fitlife.ui.fragments.ProgressFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Set app logo/icon in toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setLogo(R.drawable.ic_fitness);
            getSupportActionBar().setDisplayUseLogoEnabled(true);
            // Optional: set title or leave blank for just logo
            getSupportActionBar().setTitle("");
        }

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Set default fragment
        loadFragment(new HomeFragment());
        updateToolbarTitle(R.id.nav_home);

        // Set navigation listener
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            Fragment fragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (itemId == R.id.nav_workout) {
                fragment = new WorkoutFragment();
            } else if (itemId == R.id.nav_progress) {
                fragment = new ProgressFragment();
            } else if (itemId == R.id.nav_profile) {
                fragment = new ProfileFragment();
            }

            if (fragment != null) {
                loadFragment(fragment);
                updateToolbarTitle(itemId);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }

    private void updateToolbarTitle(int menuItemId) {
        String title = "FitLife";
        if (menuItemId == R.id.nav_home) {
            title = "Dashboard";
        } else if (menuItemId == R.id.nav_workout) {
            title = "My Workouts";
        } else if (menuItemId == R.id.nav_progress) {
            title = "Progress";
        } else if (menuItemId == R.id.nav_profile) {
            title = "Profile";
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        // If on home fragment, exit app, otherwise go to home
        if (bottomNavigationView.getSelectedItemId() == R.id.nav_home) {
            super.onBackPressed();
            finishAffinity();
        } else {
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        }
    }
}