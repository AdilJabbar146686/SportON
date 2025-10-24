package com.dev.sporton.activity;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.dev.sporton.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

/**
 * SIMPLIFIED Map-based location picker - NO PLACES API NEEDED
 * Features:
 * - Select location by tapping on map ONLY
 * - 2km radius restriction from user's current location
 * - Visual green circle showing allowed area
 * - No search functionality (avoids billing issues)
 */
public class SimpleMapLocationPickerActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "SimpleMapPicker";
    private static final int LOCATION_PERMISSION_REQUEST = 100;
    private static final double MAX_DISTANCE_KM = 2.0; // 2km radius

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private LatLng userCurrentLocation;
    private Marker selectedLocationMarker;
    private Circle radiusCircle;

    private LatLng selectedLatLng;
    private String selectedAddress = "Selected Location";

    private Button btnConfirm;
    private Button btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_map_picker);

        // Initialize location client
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Setup buttons
        btnConfirm = findViewById(R.id.btn_confirm_location);
        btnCancel = findViewById(R.id.btn_cancel_location);

        btnConfirm.setEnabled(false);
        btnConfirm.setOnClickListener(v -> confirmLocation());
        btnCancel.setOnClickListener(v -> finish());

        // Setup map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // Get user's current location
        getUserCurrentLocation();
    }

    private void getUserCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[] { Manifest.permission.ACCESS_FINE_LOCATION },
                    LOCATION_PERMISSION_REQUEST);
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        userCurrentLocation = new LatLng(location.getLatitude(), location.getLongitude());
                        Log.i(TAG, "User location: " + userCurrentLocation.toString());
                        setupMapWithUserLocation();
                    } else {
                        Toast.makeText(this, "Unable to get current location", Toast.LENGTH_SHORT).show();
                        // Default location (example: New York)
                        userCurrentLocation = new LatLng(40.7128, -74.0060);
                        setupMapWithUserLocation();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to get location: " + e.getMessage());
                    Toast.makeText(this, "Location error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    // Default location
                    userCurrentLocation = new LatLng(40.7128, -74.0060);
                    setupMapWithUserLocation();
                });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(true);

        // Enable location if permission granted
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        }

        // Setup map with user location if available
        if (userCurrentLocation != null) {
            setupMapWithUserLocation();
        }

        // Map click listener
        mMap.setOnMapClickListener(latLng -> {
            Log.i(TAG, "Map clicked at: " + latLng.toString());
            validateAndSelectLocation(latLng, "Selected Location");
        });

        Toast.makeText(this, "Tap on map to select location", Toast.LENGTH_LONG).show();
    }

    private void setupMapWithUserLocation() {
        if (mMap == null || userCurrentLocation == null)
            return;

        // Move camera to user location
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userCurrentLocation, 14));

        // Draw 2km radius circle
        if (radiusCircle != null) {
            radiusCircle.remove();
        }

        radiusCircle = mMap.addCircle(new CircleOptions()
                .center(userCurrentLocation)
                .radius(MAX_DISTANCE_KM * 1000) // Convert km to meters
                .strokeColor(0xFF3F912F) // Green border
                .strokeWidth(3)
                .fillColor(0x303F912F)); // Semi-transparent green fill

        Log.i(TAG, "Map setup complete with user location: " + userCurrentLocation.toString());
    }

    private void validateAndSelectLocation(LatLng latLng, String address) {
        if (userCurrentLocation == null) {
            Toast.makeText(this, "Getting your location...", Toast.LENGTH_SHORT).show();
            return;
        }

        // Calculate distance
        double distance = calculateDistance(userCurrentLocation, latLng);
        Log.i(TAG, "Selected location distance: " + distance + " km");

        if (distance > MAX_DISTANCE_KM) {
            Toast.makeText(this,
                    String.format("Location too far! Please select within %.1f km (%.2f km away)",
                            MAX_DISTANCE_KM, distance),
                    Toast.LENGTH_LONG).show();
            return;
        }

        // Valid location - place marker
        if (selectedLocationMarker != null) {
            selectedLocationMarker.remove();
        }

        selectedLocationMarker = mMap.addMarker(new MarkerOptions()
                .position(latLng)
                .title("Selected Location")
                .snippet(String.format("%.2f km away", distance)));

        selectedLatLng = latLng;
        selectedAddress = address;

        btnConfirm.setEnabled(true);
        Toast.makeText(this,
                String.format("✓ Location selected (%.2f km away)", distance),
                Toast.LENGTH_SHORT).show();

        Log.i(TAG, "Location selected: " + latLng.toString() + " at distance: " + distance + " km");
    }

    private void confirmLocation() {
        if (selectedLatLng == null) {
            Toast.makeText(this, "Please select a location first", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent resultIntent = new Intent();
        resultIntent.putExtra("latitude", selectedLatLng.latitude);
        resultIntent.putExtra("longitude", selectedLatLng.longitude);
        resultIntent.putExtra("address", selectedAddress);

        Log.i(TAG, "Confirming location: " + selectedLatLng.toString());

        setResult(Activity.RESULT_OK, resultIntent);
        finish();
    }

    /**
     * Calculate distance between two points using Haversine formula
     * 
     * @return distance in kilometers
     */
    private double calculateDistance(LatLng point1, LatLng point2) {
        final int EARTH_RADIUS_KM = 6371;

        double lat1Rad = Math.toRadians(point1.latitude);
        double lat2Rad = Math.toRadians(point2.latitude);
        double deltaLat = Math.toRadians(point2.latitude - point1.latitude);
        double deltaLng = Math.toRadians(point2.longitude - point1.longitude);

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                        Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getUserCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission required", Toast.LENGTH_LONG).show();
                // Use default location
                userCurrentLocation = new LatLng(40.7128, -74.0060);
                setupMapWithUserLocation();
            }
        }
    }
}
