package com.example.fitlife.ui;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.fitlife.viewmodel.WorkoutViewModel;
import com.example.fitlife.model.Workout;
import com.example.fitlife.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.example.fitlife.R;

public class AllWorkoutsMapActivity extends AppCompatActivity {

    private WebView webView;
    private WorkoutViewModel workoutViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_workouts_map);

        setupToolbar();

        webView = findViewById(R.id.webView);

        // 1. Setup WebView Settings (Same as MapActivity)
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);

        webView.setWebViewClient(new WebViewClient());

        workoutViewModel = new ViewModelProvider(this).get(WorkoutViewModel.class);
        SessionManager sessionManager = new SessionManager(this);

        // 2. Load Workouts
        workoutViewModel.getWorkoutsByUserId(sessionManager.getUserId()).observe(this, workouts -> {
            StringBuilder markersJs = new StringBuilder();
            markersJs.append("[");

            boolean hasLocations = false;
            boolean first = true;

            if (workouts != null) {
                for (Workout w : workouts) {
                    // Only add if coordinates are valid (not 0,0)
                    if (w.getLatitude() != 0 && w.getLongitude() != 0) {
                        if (!first) markersJs.append(",");

                        // Use Location Name if available, otherwise Workout Title
                        String label = (w.getLocationName() != null && !w.getLocationName().isEmpty())
                                ? w.getLocationName()
                                : w.getTitle();

                        // Sanitize string to prevent JS errors
                        String safeLabel = label.replace("'", "").replace("\"", "");

                        markersJs.append(String.format("{lat: %f, lng: %f, title: '%s'}",
                                w.getLatitude(), w.getLongitude(), safeLabel));

                        hasLocations = true;
                        first = false;
                    }
                }
            }
            markersJs.append("]");

            loadMap(markersJs.toString(), hasLocations);
        });
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Workout Map");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadMap(String markersJson, boolean hasLocations) {
        // 3. HTML with Auto-Zoom Logic
        String html = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet@1.7.1/dist/leaflet.css\" />\n" +
                "    <script src=\"https://unpkg.com/leaflet@1.7.1/dist/leaflet.js\"></script>\n" +
                "    <style>\n" +
                "        body, html { height: 100%; width: 100%; margin: 0; padding: 0; }\n" +
                "        #map { height: 100%; width: 100%; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div id=\"map\"></div>\n" +
                "    <script>\n" +
                "        // Initialize map\n" +
                "        var map = L.map('map');\n" +
                "        \n" +
                "        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {\n" +
                "            attribution: '&copy; OpenStreetMap contributors'\n" +
                "        }).addTo(map);\n" +
                "        \n" +
                "        var markersData = " + markersJson + ";\n" +
                "        var markerGroup = L.featureGroup();\n" + // Group to handle zoom
                "        \n" +
                "        // Add markers\n" +
                "        markersData.forEach(function(m) {\n" +
                "            var marker = L.marker([m.lat, m.lng]).addTo(map)\n" +
                "                .bindPopup(m.title);\n" +
                "            marker.addTo(markerGroup);\n" +
                "        });\n" +
                "        \n" +
                "        // Handle Zoom\n" +
                "        if (markersData.length > 0) {\n" +
                "            markerGroup.addTo(map);\n" +
                "            map.fitBounds(markerGroup.getBounds(), {padding: [50, 50]});\n" +
                "        } else {\n" +
                "            // Default view (London) if no markers\n" +
                "            map.setView([51.505, -0.09], 13);\n" +
                "        }\n" +
                "    </script>\n" +
                "</body>\n" +
                "</html>";

        // 4. Use loadDataWithBaseURL to prevent blank screens
        webView.loadDataWithBaseURL("https://openstreetmap.org", html, "text/html", "UTF-8", null);
    }
}