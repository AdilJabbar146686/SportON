package com.dev.sporton.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.dev.sporton.R;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.ApiResponseFetcher;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * SIMPLIFIED Event Details Activity
 * - No tabs, no complex layouts
 * - Just shows basic event info
 * - Lightweight and crash-proof
 */
public class SimpleEventDetailsActivity extends AppCompatActivity implements ApiResponseFetcher {

    private static final String TAG = "SimpleEventDetails";

    // UI Elements
    private TextView tvEventTitle;
    private TextView tvEventCategory;
    private TextView tvEventLocation;
    private TextView tvEventDate;
    private TextView tvEventCreator;
    private ImageView ivEventBanner;
    private Button btnBack;
    private Button btnJoin;

    // Data
    private String eventId;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_simple_event_details);

            // Get event ID from intent
            eventId = SportsOnDataHolder.getInstance().getEvent_id();

            if (eventId == null || eventId.isEmpty()) {
                Toast.makeText(this, "No event selected", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // Get user ID
            SharedPreferences prefs = getSharedPreferences("LoginPref", 0);
            userId = prefs.getString("USER_ID", "0");

            // Initialize views
            initViews();

            // Load event data
            loadEventDetails();

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Error opening event details", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            tvEventTitle = findViewById(R.id.tv_event_title);
            tvEventCategory = findViewById(R.id.tv_event_category);
            tvEventLocation = findViewById(R.id.tv_event_location);
            tvEventDate = findViewById(R.id.tv_event_date);
            tvEventCreator = findViewById(R.id.tv_event_creator);
            ivEventBanner = findViewById(R.id.iv_event_banner);
            btnBack = findViewById(R.id.btn_back);
            btnJoin = findViewById(R.id.btn_join);

            if (btnBack != null) {
                btnBack.setOnClickListener(v -> finish());
            }

            if (btnJoin != null) {
                btnJoin.setOnClickListener(v -> {
                    Toast.makeText(this, "Join feature coming soon", Toast.LENGTH_SHORT).show();
                });
            }
        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage(), e);
        }
    }

    private void loadEventDetails() {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("event_id", eventId);
            params.put("user_id", userId);

            SportsOnDataHolder.getInstance().setRequest_id("simple_event_details");

            ApiCaller request = new ApiCaller(this, this);
            request.PostDataToServer(SportsOnConstants.EVENTS_DETAILS_URL, params);

            Log.d(TAG, "Loading event details for ID: " + eventId);

        } catch (Exception e) {
            Log.e(TAG, "Error loading event details: " + e.getMessage(), e);
            Toast.makeText(this, "Error loading event", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onSuccess(JSONObject obj) {
        try {
            if (obj == null) {
                Toast.makeText(this, "No data received", Toast.LENGTH_SHORT).show();
                return;
            }

            Log.d(TAG, "Response received: " + obj.toString());

            if (obj.optString("responseCode").equals("1")) {
                JSONObject event = obj.optJSONObject("event");

                if (event != null) {
                    displayEventData(event);
                } else {
                    Toast.makeText(this, "Event data not found", Toast.LENGTH_SHORT).show();
                }
            } else {
                String message = obj.optString("message", "Failed to load event");
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error parsing response: " + e.getMessage(), e);
            Toast.makeText(this, "Error displaying event", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayEventData(JSONObject event) {
        try {
            // Title
            String title = event.optString("event_title", "Untitled Event");
            if (tvEventTitle != null) {
                tvEventTitle.setText(title);
            }

            // Category
            String category = event.optString("category_name", "");
            if (tvEventCategory != null && !category.isEmpty()) {
                tvEventCategory.setText(category);
                tvEventCategory.setVisibility(View.VISIBLE);
            }

            // Location
            String location = event.optString("event_location", "");
            if (tvEventLocation != null && !location.isEmpty()) {
                tvEventLocation.setText("📍 " + location);
                tvEventLocation.setVisibility(View.VISIBLE);
            }

            // Date
            String startDate = event.optString("event_start_date", "");
            if (tvEventDate != null && !startDate.isEmpty()) {
                tvEventDate.setText("📅 " + startDate);
                tvEventDate.setVisibility(View.VISIBLE);
            }

            // Creator
            String creator = event.optString("user_name", "");
            if (tvEventCreator != null && !creator.isEmpty()) {
                tvEventCreator.setText("By: " + creator);
                tvEventCreator.setVisibility(View.VISIBLE);
            }

            // Image
            String imageUrl = event.optString("event_image", "");
            if (ivEventBanner != null && !imageUrl.isEmpty()) {
                try {
                    Glide.with(this)
                            .load(SportsOnConstants.BASE_IMAGE_URL + imageUrl)
                            .placeholder(R.mipmap.bg_signin_main)
                            .error(R.mipmap.bg_signin_main)
                            .into(ivEventBanner);
                } catch (Exception e) {
                    Log.e(TAG, "Error loading image: " + e.getMessage());
                }
            }

            Log.d(TAG, "Event data displayed successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error displaying event data: " + e.getMessage(), e);
        }
    }

    @Override
    public void onError(Object error) {
        Log.e(TAG, "Network error: " + (error != null ? error.toString() : "NULL"));
        Toast.makeText(this, "Network error. Please try again.", Toast.LENGTH_SHORT).show();
    }
}
