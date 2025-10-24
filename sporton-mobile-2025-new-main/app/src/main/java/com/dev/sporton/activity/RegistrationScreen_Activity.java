package com.dev.sporton.activity;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.text.SpannableStringBuilder;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import com.dev.sporton.R;
import com.dev.sporton.checkinternet.ConnectionDetector;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.ApiResponseFetcher;
// import com.google.android.gms.gcm.GoogleCloudMessaging; // Deprecated - commented out

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class RegistrationScreen_Activity extends AppCompatActivity implements View.OnClickListener, ApiResponseFetcher {
    Context register_ctx = RegistrationScreen_Activity.this;
    private EditText ed_enter_email, ed_password, ed_confirm_password, unique_user_name;
    ApiCaller request;

    // Login Preferences
    SharedPreferences LoginPref;

    // Check Network
    ConnectionDetector cd;
    private CheckBox check_tnc;

    // GCM IMPLEMENTATION - Deprecated, commented out
    // private GoogleCloudMessaging gcm; // Deprecated
    private String deviceId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration_screen);
        SetLayoutReferences();
    }

    private void SetLayoutReferences() {
        cd = new ConnectionDetector(getApplicationContext());
        // Getting Shared Preferences
        LoginPref = register_ctx.getSharedPreferences("LoginPref", 0);

        // Getting View References
        ed_enter_email = (EditText) findViewById(R.id.ed_enter_email);
        ed_password = (EditText) findViewById(R.id.ed_password);
        ed_confirm_password = (EditText) findViewById(R.id.ed_confirm_password);
        unique_user_name = (EditText) findViewById(R.id.unique_user_name);

        check_tnc = (CheckBox) findViewById(R.id.check_tnc);
        TextView tnc_text = (TextView) findViewById(R.id.tnc_text);
        customTextView(tnc_text);

        // Setting click listener on register button
        findViewById(R.id.register_me).setOnClickListener(this);

        // Fetching device id (140 characters, Alpha-Numeric) for sending notification.
        if (cd.isConnectingToInternet()) {
            // TODO: replace
            // new GetDeviceID().execute();
        } else {
            androidx.appcompat.app.AlertDialog.Builder builder1 = new AlertDialog.Builder(register_ctx);
            builder1.setMessage("No Internet!");
            builder1.setCancelable(true);
            builder1.setPositiveButton("Ok",
                    new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.cancel();
                            RegistrationScreen_Activity.this.finish();
                        }
                    });
            AlertDialog alert11 = builder1.create();
            alert11.show();
        }

    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.register_me) {
            CheckAndPerformRegistration();
        }
    }

    private void CheckAndPerformRegistration() {
        if (unique_user_name.getText().toString().length() == 0) {
            ShowMessage(getString(R.string.enter_unique_name));
        } else if (!isAlphaNumeric(unique_user_name.getText().toString())) {
            ShowMessage(getString(R.string.error_enter_unique_name_not_correct));
        } else if (ed_enter_email.getText().toString().length() == 0) {
            ShowMessage(getString(R.string.enter_email));
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(ed_enter_email.getText().toString()).matches()) {
            ShowMessage(getString(R.string.invalid_email_error));
        } else if (ed_password.getText().toString().length() == 0) {
            ShowMessage(getString(R.string.enter_password));
        } else if (ed_password.getText().toString().length() < 8) {
            ShowMessage(getString(R.string.enter_password_length));
        } else if (ed_confirm_password.getText().toString().length() == 0) {
            ShowMessage(getString(R.string.enter_password));
        } else if (ed_confirm_password.getText().toString().length() < 8) {
            ShowMessage(getString(R.string.enter_password_length));
        } else if (!ed_password.getText().toString().equals(ed_confirm_password.getText().toString())) {
            ShowMessage(getString(R.string.password_mismatch));
        } else if (!check_tnc.isChecked()) {
            ShowMessage("Please Agree Terms & Conditions!");
        } else {
            if (cd.isConnectingToInternet()) {
                PerformRegistrationOperations();
            } else {
                Toast.makeText(register_ctx, "No Internet!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private ProgressDialog progressDialog; // Make it a class variable

    private void PerformRegistrationOperations() {
        // Show loading indicator
        progressDialog = new ProgressDialog(register_ctx);
        progressDialog.setMessage("Creating account...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        Map<String, String> params = new HashMap<>();
        params.put("user_email", ed_enter_email.getText().toString().trim());
        params.put("user_password", ed_password.getText().toString());
        params.put("user_login_name", unique_user_name.getText().toString().trim());
        params.put("user_name", unique_user_name.getText().toString().trim()); // Add missing user_name field
        params.put("device_id", "android-device-" + System.currentTimeMillis()); // Add device_id

        Log.d("Registration", "Sending registration request with params: " + params.toString());

        SportsOnDataHolder.getInstance().setRequest_id("register_request");
        request = new ApiCaller(this, register_ctx);
        request.PostDataToServer(SportsOnConstants.REGISTRATION_URL, params);

        // Hide loading dialog after 10 seconds as fallback
        new android.os.Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (progressDialog != null && progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            }
        }, 10000);
    }

    @Override
    public void onSuccess(JSONObject obj) {
        // Dismiss progress dialog
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }

        Log.d("Registration", "Received response: " + obj.toString());

        if (obj != null) {
            String responseCode = obj.optString("responseCode");
            Log.d("Registration", "Response code: " + responseCode);

            if (responseCode.equalsIgnoreCase("1")) {
                JSONObject register_obj = obj.optJSONObject("user");
                if (register_obj != null) {
                    // Save user data to SharedPreferences for automatic login
                    SharedPreferences.Editor e = LoginPref.edit();
                    e.putString("USER_ID", register_obj.optString("user_id"));
                    e.putString("USER_NAME", register_obj.optString("user_name"));
                    e.putString("USER_EMAIL", register_obj.optString("user_email"));
                    e.putString("USER_IMAGE", register_obj.optString("user_image"));
                    e.putString("USER_DOB", register_obj.optString("user_dob"));
                    e.putString("USER_LOCATION", register_obj.optString("user_location"));
                    e.putString("USER_ABOUT", register_obj.optString("user_about"));
                    e.putString("USER_SPORTS", register_obj.optString("user_sports"));
                    e.putString("USER_SEX", register_obj.optString("user_sex"));
                    e.putString("USER_ACTIVE_STATUS", register_obj.optString("user_active_status"));
                    e.putBoolean("USER_REMEMBER_ME", true); // Auto-login after registration
                    e.apply();

                    String id = LoginPref.getString("USER_ID", "");
                    Log.d("Registration", "Saved user ID: " + id);

                    if (id.length() > 0) {
                        ShowMessage("Registration successful! Please complete your profile.");
                        // Navigate to Complete Profile wizard (multi-screen setup)
                        Intent intent = new Intent(register_ctx, CompleteProfile_Activity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        ShowMessage("Registration completed but login failed. Please try logging in manually.");
                    }
                } else {
                    Log.e("Registration", "User object is null in response");
                    ShowMessage("Registration successful but user data is missing. Please try logging in manually.");
                }
            } else {
                String errorMessage = obj.optString("message", "Registration failed. Please try again.");
                Log.e("Registration", "Registration failed: " + errorMessage);
                ShowMessage(errorMessage);
            }
        } else {
            Log.e("Registration", "Response object is null");
            ShowMessage("Server error. Please check your internet connection and try again.");
        }
    }

    @Override
    public void onError(Object error) {
        // Dismiss progress dialog
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }

        Log.e("RegistrationError", "Network error: " + error.toString());
        ShowMessage("Registration failed. Please check your internet connection and try again.");
    }

    private void ShowMessage(String message) {
        Toast.makeText(RegistrationScreen_Activity.this, message, Toast.LENGTH_SHORT).show();
    }

    // Linked TextView
    private void customTextView(TextView view) {
        SpannableStringBuilder spanTxt = new SpannableStringBuilder(
                "I agree to the ");
        spanTxt.append("Terms of services");
        spanTxt.setSpan(new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                Intent i2 = new Intent(register_ctx, TermsAndConditionScreen_Activity.class);
                startActivity(i2);
            }
        }, spanTxt.length() - "Terms of services".length(), spanTxt.length(), 0);
        view.setMovementMethod(LinkMovementMethod.getInstance());
        view.setText(spanTxt, TextView.BufferType.SPANNABLE);
    }

    // FETCHING DEVICE ID HERE
    private class GetDeviceID extends AsyncTask<String, String, String> {
        ProgressDialog dialog;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            dialog = new ProgressDialog(register_ctx);
            dialog.setMessage("Loading...");
            dialog.show();
            dialog.setCancelable(true);
        }

        @Override
        protected String doInBackground(String... params) {
            // GCM is deprecated - using simple device ID instead
            // if (gcm == null) {
            // gcm = GoogleCloudMessaging.getInstance(RegistrationScreen_Activity.this);
            // }

            try {
                // TODO: Replace
                // deviceId= gcm.register(SportsOnConstants.GOOGLE_PROJECT_ID);
                deviceId = "device_" + System.currentTimeMillis(); // Simple device ID
                // System.out.println("my id is\n" + deviceId+ "length is\n"+deviceId.length());

            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            if (dialog.isShowing()) {
                dialog.dismiss();
            }

            if (deviceId == null || deviceId.length() == 0) {
                // TODO: replace
                // new GetDeviceID().execute();
            }
        }
    }

    public boolean isAlphaNumeric(String s) {
        String pattern = "^[a-zA-Z0-9]*$";
        if (s.contains(" ")) {
            return false;
        }
        if (s.matches(pattern)) {
            return true;
        }
        return false;
    }
}
