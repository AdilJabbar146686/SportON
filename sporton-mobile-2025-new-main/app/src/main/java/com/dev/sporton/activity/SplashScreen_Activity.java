package com.dev.sporton.activity;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.location.LocationManager;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.dev.sporton.R;
import com.dev.sporton.adapters.SplashPagerAdapter;
import com.dev.sporton.common.data.FastLoadingConfig;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.custom.views.AutoScrollViewPager;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResult;
import com.google.android.gms.location.LocationSettingsStatusCodes;
//import com.twitter.sdk.android.Twitter;
//import com.twitter.sdk.android.core.TwitterAuthConfig;
import com.google.android.gms.location.LocationListener;

import android.location.Location;
import android.util.Base64;
import android.util.Log;
import android.widget.Toast;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

import pub.devrel.easypermissions.EasyPermissions;
import pub.devrel.easypermissions.PermissionRequest;

public class SplashScreen_Activity extends AppCompatActivity implements GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener, LocationListener, ResultCallback<LocationSettingsResult>,
        EasyPermissions.PermissionCallbacks {

    protected LocationManager locationManager;
    // LogCat tag
    private static final String TAG = SplashScreen_Activity.class.getSimpleName();

    private final static int PLAY_SERVICES_RESOLUTION_REQUEST = 1000;
    private static final int REQUEST_LOCATION_PERMISSION = 1;
    private Location mLastLocation;
    Thread thread;

    // Google client to interact with Google API
    private GoogleApiClient mGoogleApiClient;

    private LocationRequest mLocationRequest;

    /**
     * Stores the types of location services the client is interested in using. Used
     * for checking
     * settings to determine if the device has optimal location settings.
     */
    protected LocationSettingsRequest mLocationSettingsRequest;

    // Note: Your consumer key and secret should be obfuscated in your source code
    // before shipping.
    private static final String TWITTER_KEY = "NxRK8xgnyWz7A1MQyqh0v3QYq";
    private static final String TWITTER_SECRET = "SVSO7hhbiO4PXcuqvWuR1gNO9BcytYDZNnMYFO9nkH6K6pyjVZ";

    Context splash_ctx = SplashScreen_Activity.this;
    private String[] list = { "Search new sport partners", "Schedule new game events", "Share with your friends" };
    /**
     * Constant used in the location settings dialog.
     */
    protected static final int REQUEST_CHECK_SETTINGS = 0x1;
    /**
     * The desired interval for location updates. Inexact. Updates may be more or
     * less frequent.
     */
    public static final long UPDATE_INTERVAL_IN_MILLISECONDS = 30000; // Increased to 30 seconds

    /**
     * The fastest rate for active location updates. Exact. Updates will never be
     * more frequent
     * than this value.
     */
    public static final long FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS = 60000; // Increased to 60 seconds

    /**
     * Tracks the status of the location updates request. Value changes when the
     * user presses the
     * Start Updates and Stop Updates buttons.
     */
    protected Boolean mRequestingLocationUpdates;
    public static int RC_CAMERA_AND_LOCATION = 100;

    // Timeout mechanism to prevent infinite loops
    private static final int SPLASH_TIMEOUT_MS = 10000; // 10 seconds - give user time to grant permissions
    private boolean hasNavigated = false; // Prevent multiple navigation calls
    private android.os.Handler timeoutHandler = new android.os.Handler();
    private boolean isDestroyed = false; // Prevent operations after activity destruction

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mRequestingLocationUpdates = false;

        // TwitterAuthConfig authConfig = new TwitterAuthConfig(TWITTER_KEY,
        // TWITTER_SECRET);
        // Fabric.with(this, new Twitter(authConfig));
        setContentView(R.layout.activity_splash_screen);

        AutoScrollViewPager viewPager = (AutoScrollViewPager) findViewById(R.id.view_pager);
        SplashPagerAdapter adapter = new SplashPagerAdapter(splash_ctx, list);
        adapter.notifyDataSetChanged();
        viewPager.setAdapter(adapter);
        viewPager.startAutoScroll();

        String[] perms = { android.Manifest.permission.CAMERA, android.Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.WRITE_EXTERNAL_STORAGE };
        EasyPermissions.requestPermissions(
                new PermissionRequest.Builder(this, RC_CAMERA_AND_LOCATION, perms)
                        .build());

        printHashKey(this);

        // Start timeout timer - only as fallback if permissions fail
        startTimeoutTimer();

        // DISABLED: Don't auto-navigate instantly - wait for user to grant permissions
        // startInstantNavigation();
    }

    public void printHashKey(Context pContext) {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), PackageManager.GET_SIGNATURES);
            for (Signature signature : info.signatures) {
                MessageDigest md = MessageDigest.getInstance("SHA");
                md.update(signature.toByteArray());
                String hashKey = new String(Base64.encode(md.digest(), 0));
                Log.i(TAG, "printHashKey() Hash Key: " + hashKey);
            }
        } catch (Exception e) {
            Log.e(TAG, "printHashKey()", e);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this);
    }

    @Override
    public void onPermissionsGranted(int requestCode, List<String> list) {
        if (checkPlayServices()) {
            // Building the GoogleApi client
            buildGoogleApiClient();
            createLocationRequest();
            buildLocationSettingsRequest();
            checkLocationSettings();
            displayLocation();
        } else {
            Toast.makeText(SplashScreen_Activity.this, "SportON required Google Play, please install Google Play.",
                    Toast.LENGTH_SHORT).show();
            // Navigate to next screen even if Google Play Services unavailable
            Log.i(TAG, "Google Play Services unavailable, navigating to next screen after delay");
            timeoutHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    navigateToEventListingScreen();
                }
            }, 5000); // Increased to 5 seconds
        }
    }

    @Override
    public void onPermissionsDenied(int requestCode, List<String> list) {
        // Navigate to next screen even if permissions are denied
        Log.i(TAG, "Permissions denied, navigating to next screen after delay");
        timeoutHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                navigateToEventListingScreen();
            }
        }, 5000); // Increased to 5 seconds // Wait 2 seconds then navigate
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mGoogleApiClient != null) {
            mGoogleApiClient.connect();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (mGoogleApiClient != null) {
            if (mGoogleApiClient.isConnected()) {
                mGoogleApiClient.disconnect();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mGoogleApiClient != null && mGoogleApiClient.isConnected()) {
            stopLocationUpdates();
        }
    }

    protected synchronized void buildGoogleApiClient() {
        mGoogleApiClient = new GoogleApiClient.Builder(this)
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .addApi(LocationServices.API).build();
    }

    /**
     * Creating location request object
     */
    protected void createLocationRequest() {
        mLocationRequest = new LocationRequest();
        mLocationRequest.setInterval(UPDATE_INTERVAL_IN_MILLISECONDS);
        mLocationRequest.setFastestInterval(FASTEST_UPDATE_INTERVAL_IN_MILLISECONDS);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY); // Reduced from HIGH_ACCURACY
        mLocationRequest.setSmallestDisplacement(100); // Increased from 10 to reduce frequency
    }

    /**
     * Uses a
     * {@link com.google.android.gms.location.LocationSettingsRequest.Builder} to
     * build
     * a {@link com.google.android.gms.location.LocationSettingsRequest} that is
     * used for checking
     * if a device has the needed location settings.
     */
    protected void buildLocationSettingsRequest() {
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder();
        builder.addLocationRequest(mLocationRequest);
        mLocationSettingsRequest = builder.build();
    }

    /**
     * Check if the device's location settings are adequate for the app's needs
     * using the
     * {@link com.google.android.gms.location.SettingsApi#checkLocationSettings(GoogleApiClient,
     * LocationSettingsRequest)} method, with the results provided through a
     * {@code PendingResult}.
     */
    protected void checkLocationSettings() {
        PendingResult<LocationSettingsResult> result = LocationServices.SettingsApi.checkLocationSettings(
                mGoogleApiClient,
                mLocationSettingsRequest);
        result.setResultCallback(this);
    }

    /**
     * Method to verify google play services on the device
     */
    private boolean checkPlayServices() {
        Log.i(TAG, "checkPlayServices be called");
        int resultCode = GooglePlayServicesUtil
                .isGooglePlayServicesAvailable(this);
        if (resultCode != ConnectionResult.SUCCESS) {
            if (GooglePlayServicesUtil.isUserRecoverableError(resultCode)) {
                GooglePlayServicesUtil.getErrorDialog(resultCode, this,
                        PLAY_SERVICES_RESOLUTION_REQUEST).show();
            } else {
                finish();
            }
            return false;
        }
        return true;
    }

    /**
     * Starting the location updates
     */
    ;

    protected void startLocationUpdates() {
        Log.i(TAG, "startLocationUpdates called");
        try {
            if (ActivityCompat.checkSelfPermission(this,
                    Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(this,
                            Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

                // Request the missing permissions
                ActivityCompat.requestPermissions(this,
                        new String[] { Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION },
                        REQUEST_LOCATION_PERMISSION);
                return;
            }
            LocationServices.FusedLocationApi.requestLocationUpdates(
                    mGoogleApiClient, mLocationRequest, this).setResultCallback(new ResultCallback<Status>() {
                        @Override
                        public void onResult(Status status) {
                            if (status.isSuccess()) {
                                mRequestingLocationUpdates = true;
                            } else {
                                Log.e(TAG, "Failed to start location updates: " + status.getStatusMessage());
                            }
                        }
                    });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Stopping location updates
     */
    protected void stopLocationUpdates() {
        LocationServices.FusedLocationApi.removeLocationUpdates(
                mGoogleApiClient, this);
    }

    /**
     * Google api callback methods
     */
    @Override
    public void onConnectionFailed(ConnectionResult result) {
        Log.i(TAG, "Connection failed: ConnectionResult.getErrorCode() = "
                + result.getErrorCode());
    }

    @Override
    public void onConnected(Bundle arg0) {
        Log.i(TAG, "onConnected be called");
        displayLocation();
    }

    @Override
    public void onConnectionSuspended(int arg0) {
        Log.i(TAG, "Google API connection suspended");
        // Try to reconnect once, then navigate if still fails
        timeoutHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!hasNavigated) {
                    Log.i(TAG, "Connection still suspended, navigating to next screen");
                    navigateToEventListingScreen();
                }
            }
        }, 3000);
        mGoogleApiClient.connect();
    }

    @Override
    public void onLocationChanged(Location location) {
        Log.i(TAG, "onLocationChanged be called");
        mLastLocation = location;
        displayLocation();
    }

    private void displayLocation() {
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this,
                        Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            // Request the missing permissions
            ActivityCompat.requestPermissions(this,
                    new String[] { Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION },
                    REQUEST_LOCATION_PERMISSION);
            return;
        }

        mLastLocation = LocationServices.FusedLocationApi.getLastLocation(mGoogleApiClient);

        if (mLastLocation != null) {
            String latitude = String.valueOf(mLastLocation.getLatitude());
            String longitude = String.valueOf(mLastLocation.getLongitude());
            SportsOnDataHolder.getInstance().setUser_latitude(latitude);
            SportsOnDataHolder.getInstance().setUser_longitude(longitude);
            stopLocationUpdates();
            navigateToEventListingScreen();
        } else {
            // Location not available - navigate anyway after delay
            Log.i(TAG, "Location not available, navigating to next screen after delay");
            if (mRequestingLocationUpdates) {
                Toast.makeText(SplashScreen_Activity.this,
                        "Couldn't get the location. Make sure location is enabled on the device", Toast.LENGTH_SHORT)
                        .show();
            }
            // Navigate after delay even without location
            timeoutHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    navigateToEventListingScreen();
                }
            }, 5000); // Increased to 5 seconds
        }
    }

    /**
     * After user approve the location service. Then this funciton be called back to
     * handle the approve events.
     *
     * @param requestCode
     * @param resultCode
     * @param data
     */
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            // Check for the integer request code originally supplied to
            // startResolutionForResult().
            case REQUEST_CHECK_SETTINGS:
                switch (resultCode) {
                    case Activity.RESULT_OK:
                        Log.i(TAG, "User agreed to make required location settings changes.");
                        startLocationUpdates();
                        break;
                    case Activity.RESULT_CANCELED:
                        Log.i(TAG, "User chose not to make required location settings changes.");
                        break;
                }
                break;
        }
    }

    /**
     * This function is callback function of checkLocationSettings.
     * The result's callback handler.
     *
     * @param locationSettingsResult
     */
    @Override
    public void onResult(LocationSettingsResult locationSettingsResult) {
        final Status status = locationSettingsResult.getStatus();
        switch (status.getStatusCode()) {
            case LocationSettingsStatusCodes.SUCCESS:
                Log.i(TAG, "All location settings are satisfied.");
                startLocationUpdates();
                break;
            case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                Log.i(TAG, "Location settings are not satisfied. Show the user a dialog to" +
                        "upgrade location settings ");

                try {
                    // Show the dialog by calling startResolutionForResult(), and check the result
                    // in onActivityResult().
                    status.startResolutionForResult(SplashScreen_Activity.this, REQUEST_CHECK_SETTINGS);
                } catch (IntentSender.SendIntentException e) {
                    Log.i(TAG, "PendingIntent unable to execute request.");
                }
                break;
            case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                Log.i(TAG, "Location settings are inadequate, and cannot be fixed here. Dialog " +
                        "not created.");
                break;
        }
    }

    private void navigateToEventListingScreen() {
        if (hasNavigated || isDestroyed) {
            return; // Prevent multiple navigation calls
        }
        hasNavigated = true;

        // Use runOnUiThread to ensure UI operations happen on main thread
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (!isDestroyed) {
                    Intent intent = new Intent(splash_ctx, EventListingScreen_Activity.class);
                    startActivity(intent);
                    overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
                    finish();
                }
            }
        });
    }

    /**
     * Start timeout timer to force navigation after maximum wait time
     */
    private void startTimeoutTimer() {
        timeoutHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!hasNavigated && !isDestroyed) {
                    Log.i(TAG, "Splash screen timeout reached, forcing navigation");
                    navigateToEventListingScreen();
                }
            }
        }, SPLASH_TIMEOUT_MS);
    }

    /**
     * Start instant navigation for ultra-fast loading
     */
    private void startInstantNavigation() {
        // Navigate immediately after a very short delay to show splash screen
        timeoutHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!hasNavigated && !isDestroyed) {
                    Log.i(TAG, "Instant navigation for fast loading");
                    navigateToEventListingScreen();
                }
            }
        }, 1200); // Navigate after 1.2 seconds for better stability
    }

    @Override
    protected void onDestroy() {
        isDestroyed = true;
        // Clean up handlers and threads
        if (timeoutHandler != null) {
            timeoutHandler.removeCallbacksAndMessages(null);
        }
        if (thread != null && thread.isAlive()) {
            thread.interrupt();
        }
        // Stop location updates
        if (mGoogleApiClient != null && mGoogleApiClient.isConnected()) {
            stopLocationUpdates();
            mGoogleApiClient.disconnect();
        }
        super.onDestroy();
    }
}
