package com.dev.sporton.activity;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.dev.sporton.R;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.net.PlacesClient;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;

import java.util.Arrays;

/**
 * Map-based location picker with Google Places Autocomplete
 * Features:
 * - Search for locations using Google Places
 * - Select location by tapping on map
 * - 2km radius restriction from user's current location
 * - Visual circle showing allowed area
 */
public class MapLocationPickerActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "MapLocationPicker";
    private static final int LOCATION_PERMISSION_REQUEST = 100;
    private static final double MAX_DISTANCE_KM = 2.0; // 2km radius restriction

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private LatLng userCurrentLocation;
    private Marker selectedLocationMarker;
    private Circle radiusCircle;

    private LatLng selectedLatLng;
    private String selectedAddress;

    private Button btnConfirm;
    private Button btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_location_picker);

        // Initialize Places API
        if (!Places.isInitialized()) {
            // You'll need to add your API key here or in AndroidManifest.xml
            Places.initialize(getApplicationContext(), getString(R.string.google_maps_key));
        }
        PlacesClient placesClient = Places.createClient(this);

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

        // Setup Places Autocomplete
        setupPlacesAutocomplete();

        // Get user's current location
        getUserCurrentLocation();
    }

    private void setupPlacesAutocomplete() {
        // SIMPLIFIED: Just tap on map to select location
        // Google Places Autocomplete requires API key setup - skip for now

        // Hide the autocomplete fragment if it exists
        AutocompleteSupportFragment autocompleteFragment = (AutocompleteSupportFragment) getSupportFragmentManager()
                .findFragmentById(R.id.autocomplete_fragment);

        if (autocompleteFragment != null) {
            try {
                getSupportFragmentManager().beginTransaction()
                        .hide(autocompleteFragment)
                        .commit();
            } catch (Exception e) {
                Log.e(TAG, "Error hiding autocomplete: " + e.getMessage());
            }
        }

        // Show instruction to user
        Toast.makeText(this, "Tap anywhere on the map to select location", Toast.LENGTH_LONG).show();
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
                        Log.d(TAG, "User location: " + userCurrentLocation);

                        if (mMap != null) {
                            drawRadiusCircle();
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userCurrentLocation, 14));
                        }
                    } else {
                        Toast.makeText(this, "Unable to get current location. Using default.",
                                Toast.LENGTH_LONG).show();
                        // Default location (you can set a default city center)
                        userCurrentLocation = new LatLng(0, 0);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error getting location: " + e.getMessage());
                    Toast.makeText(this, "Error getting your location", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Enable zoom controls
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(true);

        // Enable user location if permission granted
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        }

        // Draw radius circle if user location available
        if (userCurrentLocation != null) {
            drawRadiusCircle();
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userCurrentLocation, 14));
        }

        // Set map click listener
        mMap.setOnMapClickListener(latLng -> {
            Log.d(TAG, "Map clicked: " + latLng);
            validateAndSelectLocation(latLng, "Selected Location");
        });
    }

    private void drawRadiusCircle() {
        if (mMap == null || userCurrentLocation == null)
            return;

        // Remove old circle
        if (radiusCircle != null) {
            radiusCircle.remove();
        }

        // Draw 2km radius circle
        radiusCircle = mMap.addCircle(new CircleOptions()
                .center(userCurrentLocation)
                .radius(MAX_DISTANCE_KM * 1000) // Convert to meters
                .strokeColor(0xFF00FF00) // Green border
                .fillColor(0x2200FF00) // Semi-transparent green fill
                .strokeWidth(2));
    }

    private void validateAndSelectLocation(LatLng latLng, String address) {
        if (userCurrentLocation == null) {
            Toast.makeText(this, "Waiting for your current location...", Toast.LENGTH_SHORT).show();
            return;
        }

        // Calculate distance
        double distance = calculateDistance(userCurrentLocation, latLng);

        Log.d(TAG, "Distance from user: " + distance + " km");

        if (distance > MAX_DISTANCE_KM) {
            Toast.makeText(this,
                    String.format("Location is %.1f km away. Please select within 2 km of your location.", distance),
                    Toast.LENGTH_LONG).show();
            return;
        }

        // Valid location - mark it
        selectedLatLng = latLng;
        selectedAddress = address;

        // Remove old marker
        if (selectedLocationMarker != null) {
            selectedLocationMarker.remove();
        }

        // Add new marker
        selectedLocationMarker = mMap.addMarker(new MarkerOptions()
                .position(latLng)
                .title(address)
                .snippet(String.format("%.1f km away", distance)));

        if (selectedLocationMarker != null) {
            selectedLocationMarker.showInfoWindow();
        }

        // Move camera
        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));

        // Enable confirm button
        btnConfirm.setEnabled(true);
        btnConfirm.setBackgroundColor(0xFF3F912F); // Green

        Toast.makeText(this, "Location selected! Tap CONFIRM to proceed.", Toast.LENGTH_SHORT).show();
    }

    private double calculateDistance(LatLng start, LatLng end) {
        float[] results = new float[1];
        Location.distanceBetween(
                start.latitude, start.longitude,
                end.latitude, end.longitude,
                results);
        return results[0] / 1000.0; // Convert to kilometers
    }

    private void confirmLocation() {
        if (selectedLatLng == null) {
            Toast.makeText(this, "Please select a location first", Toast.LENGTH_SHORT).show();
            return;
        }

        // Return result
        Intent resultIntent = new Intent();
        resultIntent.putExtra("latitude", selectedLatLng.latitude);
        resultIntent.putExtra("longitude", selectedLatLng.longitude);
        resultIntent.putExtra("address", selectedAddress);
        resultIntent.putExtra("user_latitude", userCurrentLocation.latitude);
        resultIntent.putExtra("user_longitude", userCurrentLocation.longitude);

        setResult(Activity.RESULT_OK, resultIntent);
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getUserCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission is required for this feature",
                        Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }
}
