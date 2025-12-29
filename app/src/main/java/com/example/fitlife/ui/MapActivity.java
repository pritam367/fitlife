package com.example.fitlife.ui;

import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fitlife.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MapActivity extends AppCompatActivity {

    private WebView webView;
    private TextView tvCoordinates;
    private MaterialButton btnSaveLocation;
    private double selectedLat = 0.0;
    private double selectedLng = 0.0;
    private String selectedAddress = ""; // Store the address string

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        setupToolbar();
        initViews();
        setupWebView();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Tap to Pick Location");
        }
    }

    private void initViews() {
        webView = findViewById(R.id.webView);
        tvCoordinates = findViewById(R.id.tvCoordinates);
        btnSaveLocation = findViewById(R.id.btnSaveLocation);
        btnSaveLocation.setEnabled(false);

        btnSaveLocation.setOnClickListener(v -> {
            Intent result = new Intent();
            result.putExtra("latitude", selectedLat);
            result.putExtra("longitude", selectedLng);
            // Return the address string too!
            result.putExtra("address", selectedAddress);
            setResult(RESULT_OK, result);
            finish();
        });
    }

    private void setupWebView() {
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setAllowFileAccess(true);

        webView.addJavascriptInterface(new WebAppInterface(), "Android");
        webView.setWebViewClient(new WebViewClient());

        // Default to London
        double startLat = 51.505;
        double startLng = -0.09;

        String html = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet@1.7.1/dist/leaflet.css\" />\n" +
                "    <script src=\"https://unpkg.com/leaflet@1.7.1/dist/leaflet.js\"></script>\n" +
                "    <style>body, html, #map { height: 100%; margin: 0; }</style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div id=\"map\"></div>\n" +
                "    <script>\n" +
                "        var map = L.map('map').setView([" + startLat + ", " + startLng + "], 13);\n" +
                "        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {\n" +
                "            attribution: '© OpenStreetMap contributors'\n" +
                "        }).addTo(map);\n" +
                "        \n" +
                "        var marker;\n" +
                "        \n" +
                "        function onMapClick(e) {\n" +
                "            if (marker) {\n" +
                "                map.removeLayer(marker);\n" +
                "            }\n" +
                "            marker = L.marker(e.latlng).addTo(map);\n" +
                "            Android.updateLocation(e.latlng.lat, e.latlng.lng);\n" +
                "        }\n" +
                "        \n" +
                "        map.on('click', onMapClick);\n" +
                "    </script>\n" +
                "</body>\n" +
                "</html>";

        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
    }

    // Helper method to get address from coordinates
    private String getAddress(double lat, double lng) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                // Return the first line of the address (e.g., "123 Gym Street")
                // Or feature name if available (e.g., "Gold's Gym")
                if (address.getFeatureName() != null) {
                    return address.getFeatureName() + ", " + address.getThoroughfare();
                }
                return address.getAddressLine(0);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "Unknown Location";
    }

    public class WebAppInterface {
        @JavascriptInterface
        public void updateLocation(double lat, double lng) {
            // Get the address in a background thread to avoid UI lag
            new Thread(() -> {
                String address = getAddress(lat, lng);

                runOnUiThread(() -> {
                    selectedLat = lat;
                    selectedLng = lng;
                    selectedAddress = address; // Store it

                    tvCoordinates.setText(address); // Show address instead of coords
                    btnSaveLocation.setEnabled(true);
                });
            }).start();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}