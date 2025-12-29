package com.example.fitlife.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Looper;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class LocationHelper {

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private Context context;
    private OnLocationReceivedListener listener;

    public interface OnLocationReceivedListener {
        void onLocationReceived(double latitude, double longitude, String address);
        void onLocationError(String error);
    }

    public LocationHelper(Context context) {
        this.context = context;
        this.fusedLocationClient = LocationServices.getFusedLocationProviderClient(context);
    }

    public boolean checkLocationPermission() {
        return ActivityCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(context,
                        Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    public void requestLocationPermission(Activity activity, int requestCode) {
        ActivityCompat.requestPermissions(activity,
                new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                },
                requestCode);
    }

    public void getCurrentLocation(OnLocationReceivedListener listener) {
        this.listener = listener;

        if (!checkLocationPermission()) {
            listener.onLocationError("Location permission not granted");
            return;
        }

        try {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            double latitude = location.getLatitude();
                            double longitude = location.getLongitude();
                            getAddressFromLocation(latitude, longitude);
                        } else {
                            // Try to get fresh location
                            requestLocationUpdates();
                        }
                    })
                    .addOnFailureListener(e -> {
                        listener.onLocationError("Failed to get location: " + e.getMessage());
                    });
        } catch (SecurityException e) {
            listener.onLocationError("Location permission error: " + e.getMessage());
        }
    }

    private void requestLocationUpdates() {
        LocationRequest locationRequest = LocationRequest.create()
                .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                .setInterval(10000)
                .setFastestInterval(5000);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null) {
                    return;
                }
                for (Location location : locationResult.getLocations()) {
                    if (location != null) {
                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();
                        getAddressFromLocation(latitude, longitude);

                        // Stop updates after getting location
                        fusedLocationClient.removeLocationUpdates(locationCallback);
                        break;
                    }
                }
            }
        };

        try {
            fusedLocationClient.requestLocationUpdates(locationRequest,
                    locationCallback, Looper.getMainLooper());
        } catch (SecurityException e) {
            listener.onLocationError("Permission error: " + e.getMessage());
        }
    }

    private void getAddressFromLocation(double latitude, double longitude) {
        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                StringBuilder addressBuilder = new StringBuilder();

                // Build address string
                for (int i = 0; i <= address.getMaxAddressLineIndex(); i++) {
                    addressBuilder.append(address.getAddressLine(i));
                    if (i < address.getMaxAddressLineIndex()) {
                        addressBuilder.append(", ");
                    }
                }

                String addressString = addressBuilder.toString();
                listener.onLocationReceived(latitude, longitude, addressString);
            } else {
                listener.onLocationReceived(latitude, longitude, "Location: " + latitude + ", " + longitude);
            }
        } catch (IOException e) {
            listener.onLocationReceived(latitude, longitude, "Location: " + latitude + ", " + longitude);
        }
    }

    public static String generateStaticMapUrl(double latitude, double longitude, String title) {
        // Using OpenStreetMap Static Maps (no API key required)
        String marker = "pin-m(" + longitude + "," + latitude + ")";

        return "https://staticmap.openstreetmap.de/staticmap.php?" +
                "center=" + latitude + "," + longitude +
                "&zoom=15" +
                "&size=600x300" +
                "&maptype=mapnik" +
                "&markers=" + marker +
                "&scale=2";
    }

    public static String getLocationShareText(double latitude, double longitude, String address, String workoutTitle) {
        StringBuilder shareText = new StringBuilder();
        shareText.append("🏋️ FitLife Workout Location\n\n");
        shareText.append("Workout: ").append(workoutTitle).append("\n\n");

        if (address != null && !address.isEmpty()) {
            shareText.append("📍 ").append(address).append("\n");
        }

        shareText.append("📌 Coordinates: ").append(latitude).append(", ").append(longitude).append("\n");
        shareText.append("🗺️ Google Maps: ").append("https://maps.google.com/?q=").append(latitude).append(",").append(longitude);

        return shareText.toString();
    }
}