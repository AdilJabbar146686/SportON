package com.dev.sporton.activity;

import android.app.Dialog;
import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.Toast;

import com.dev.sporton.R;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MapLocationPickerDialog extends Dialog implements OnMapReadyCallback {
    private Context context;
    private MapView mapView;
    private GoogleMap googleMap;
    private LatLng selectedLocation;
    private String selectedAddress = "";
    private OnLocationSelectedListener listener;

    public interface OnLocationSelectedListener {
        void onLocationSelected(String address, double latitude, double longitude);
    }

    public MapLocationPickerDialog(Context context, OnLocationSelectedListener listener) {
        super(context);
        this.context = context;
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_map_location_picker);

        mapView = findViewById(R.id.mapView);
        Button btnConfirm = findViewById(R.id.btn_confirm_location);
        Button btnCancel = findViewById(R.id.btn_cancel_location);

        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        // Get user's current location as default
        double userLat = SportsOnDataHolder.getInstance().getLatitude();
        double userLng = SportsOnDataHolder.getInstance().getLongitude();

        if (userLat == 0 && userLng == 0) {
            // Default to a central location if user location not available
            userLat = 40.7128; // New York
            userLng = -74.0060;
        }

        selectedLocation = new LatLng(userLat, userLng);

        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedLocation != null && listener != null) {
                    listener.onLocationSelected(selectedAddress, selectedLocation.latitude, selectedLocation.longitude);
                    dismiss();
                } else {
                    Toast.makeText(context, "Please select a location on the map", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;

        // Move camera to selected location
        if (selectedLocation != null) {
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(selectedLocation, 15));
        }

        // Set map click listener
        googleMap.setOnMapClickListener(new GoogleMap.OnMapClickListener() {
            @Override
            public void onMapClick(LatLng latLng) {
                selectedLocation = latLng;
                googleMap.clear();
                googleMap.addMarker(new MarkerOptions().position(latLng).title("Selected Location"));

                // Get address from coordinates
                getAddressFromLatLng(latLng);
            }
        });
    }

    private void getAddressFromLatLng(LatLng latLng) {
        try {
            Geocoder geocoder = new Geocoder(context, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);

            if (addresses != null && addresses.size() > 0) {
                Address address = addresses.get(0);
                selectedAddress = address.getAddressLine(0);
            } else {
                selectedAddress = latLng.latitude + ", " + latLng.longitude;
            }
        } catch (IOException e) {
            e.printStackTrace();
            selectedAddress = latLng.latitude + ", " + latLng.longitude;
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mapView != null) {
            mapView.onStart();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (mapView != null) {
            mapView.onStop();
        }
    }

    @Override
    public void onBackPressed() {
        if (mapView != null) {
            mapView.onDestroy();
        }
        super.onBackPressed();
    }
}
