package com.dev.sporton.activity;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.dev.sporton.R;

/**
 * SUPER SIMPLE Location Picker - NO GOOGLE MAPS NEEDED!
 * Just uses device GPS to get current location
 * Works instantly without any API setup
 */
public class CoordinatePickerActivity extends AppCompatActivity implements LocationListener {

    private static final String TAG = "CoordinatePicker";
    private static final int LOCATION_PERMISSION_REQUEST = 100;

    private LocationManager locationManager;
    private Location currentLocation;

    private TextView tvLatitude;
    private TextView tvLongitude;
    private TextView tvStatus;
    private Button btnUseCurrentLocation;
    private Button btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coordinate_picker);

        // Initialize views
        tvLatitude = findViewById(R.id.tv_latitude);
        tvLongitude = findViewById(R.id.tv_longitude);
        tvStatus = findViewById(R.id.tv_status);
        btnUseCurrentLocation = findViewById(R.id.btn_use_current_location);
        btnCancel = findViewById(R.id.btn_cancel);

        // Initialize location manager
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        // Setup buttons
        btnUseCurrentLocation.setEnabled(false);
        btnUseCurrentLocation.setOnClickListener(v -> confirmLocation());
        btnCancel.setOnClickListener(v -> finish());

        // Get location
        getCurrentLocation();
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[] { Manifest.permission.ACCESS_FINE_LOCATION },
                    LOCATION_PERMISSION_REQUEST);
            return;
        }

        tvStatus.setText("📍 Getting your location...");

        try {
            // Try GPS first
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        0,
                        0,
                        this);
                Location gpsLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (gpsLocation != null) {
                    onLocationChanged(gpsLocation);
                }
            }

            // Try Network as backup
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        0,
                        0,
                        this);
                Location networkLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                if (networkLocation != null && currentLocation == null) {
                    onLocationChanged(networkLocation);
                }
            }

            if (currentLocation == null) {
                tvStatus.setText("⏳ Waiting for GPS signal...\nMake sure location is enabled");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting location: " + e.getMessage());
            tvStatus.setText("❌ Error: " + e.getMessage());
            Toast.makeText(this, "Error getting location: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        currentLocation = location;

        // Update UI
        tvLatitude.setText(String.format("%.6f", location.getLatitude()));
        tvLongitude.setText(String.format("%.6f", location.getLongitude()));
        tvStatus.setText("✅ Location found!\nAccuracy: " + Math.round(location.getAccuracy()) + " meters");

        // Enable button
        btnUseCurrentLocation.setEnabled(true);

        Log.i(TAG, "Location updated: " + location.getLatitude() + ", " + location.getLongitude());
    }

    @Override
    public void onProviderEnabled(@NonNull String provider) {
        Log.i(TAG, "Provider enabled: " + provider);
        tvStatus.setText("📍 GPS enabled, getting location...");
    }

    @Override
    public void onProviderDisabled(@NonNull String provider) {
        Log.w(TAG, "Provider disabled: " + provider);
        tvStatus.setText("⚠️ GPS is disabled. Please enable location in settings.");
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {
        // Deprecated but required for LocationListener
    }

    private void confirmLocation() {
        if (currentLocation == null) {
            Toast.makeText(this, "Please wait for location...", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent resultIntent = new Intent();
        resultIntent.putExtra("latitude", currentLocation.getLatitude());
        resultIntent.putExtra("longitude", currentLocation.getLongitude());
        resultIntent.putExtra("address", "Current Location");

        Log.i(TAG, "Confirming location: " + currentLocation.getLatitude() + ", " + currentLocation.getLongitude());

        setResult(Activity.RESULT_OK, resultIntent);
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission required", Toast.LENGTH_LONG).show();
                tvStatus.setText("❌ Location permission denied");
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (locationManager != null) {
            locationManager.removeUpdates(this);
        }
    }
}
