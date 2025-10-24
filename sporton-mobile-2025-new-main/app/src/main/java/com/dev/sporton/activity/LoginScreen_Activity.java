package com.dev.sporton.activity;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.PopupWindow;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.dev.sporton.R;
import com.dev.sporton.checkinternet.ConnectionDetector;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.ApiResponseFetcher;
import com.dev.sporton.utils.CommonCode;
// import com.google.android.gms.gcm.GoogleCloudMessaging; // Deprecated - commented out

import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class LoginScreen_Activity extends AppCompatActivity implements View.OnClickListener, ApiResponseFetcher {
    Context login_ctx = LoginScreen_Activity.this;
    private static final String TAG = LoginScreen_Activity.class.getSimpleName();
    private EditText ed_enter_email, ed_password;
    private CheckBox checkbox_remember_me;
    ApiCaller request;
    private PopupWindow pwindo;

    // Login Preferences
    SharedPreferences LoginPref;

    // Login Preferences
    SharedPreferences EmailPref;

    // Check Network
    ConnectionDetector cd;

    // GCM IMPLEMENTATION - Deprecated, commented out
    // private GoogleCloudMessaging gcm; // Deprecated
    private String deviceId;

    ProgressDialog dialog;

    // Forgot password
    private EditText email_id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_screen);
        SetLayoutReferences();
    }

    @Override
    protected void onPause() {
        super.onPause();

        if ((dialog != null) && dialog.isShowing()) {
            dialog.dismiss();
        }
        dialog = null;
    }

    private void SetLayoutReferences() {
        cd = new ConnectionDetector(getApplicationContext());
        // Getting Shared Preferences
        LoginPref = login_ctx.getSharedPreferences("LoginPref", 0);
        EmailPref = login_ctx.getSharedPreferences("EmailPref", 0);

        // Getting View References
        ed_enter_email = (EditText) findViewById(R.id.login_name);
        ed_password = (EditText) findViewById(R.id.ed_password);

        checkbox_remember_me = (CheckBox) findViewById(R.id.login_checkbox);

        // Setting Email
        String get_email = EmailPref.getString("USER_EMAIL", "");
        if (get_email.length() > 0) {
            System.out.println("00000000000000000000 >>>>>>>>>>>>>><<<<<<<<  SETTING EMAIL " + get_email);
            ed_enter_email.setText(get_email);
        }

        // 000<<<>>>
        System.out.println("00000000000000000000 >>>>>>>>>>>>>><<<<<<<< ISREMEMBER ME "
                + EmailPref.getBoolean("USER_REMEMBER_ME", false));
        System.out.println(
                "00000000000000000000 >>>>>>>>>>>>>><<<<<<<< Username " + LoginPref.getString("USER_NAME", "tttt"));
        System.out.println(
                "00000000000000000000 >>>>>>>>>>>>>><<<<<<<<  Email " + EmailPref.getString("USER_EMAIL", "tttt"));
        System.out.println("00000000000000000000 >>>>>>>>>>>>>><<<<<<<<  Password "
                + EmailPref.getString("USER_PASSWORD", "tttt"));
        if (EmailPref.getBoolean("USER_REMEMBER_ME", false)) {
            String pswrd = EmailPref.getString("USER_PASSWORD", "");
            ed_password.setText(pswrd);
        }

        checkbox_remember_me.setChecked(EmailPref.getBoolean("USER_REMEMBER_ME", false));

        // Setting click listener
        findViewById(R.id.login_btn).setOnClickListener(this);
        findViewById(R.id.forgot_password_btn).setOnClickListener(this);

        // Fetching device id (140 characters, Alpha-Numeric) for sending notification.
        // if (cd.isConnectingToInternet()) {
        // new GetDeviceID().execute();
        // }else{
        // AlertDialog.Builder builder1 = new AlertDialog.Builder(login_ctx);
        // builder1.setMessage("No Internet!");
        // builder1.setCancelable(true);
        // builder1.setPositiveButton("Ok",
        // new DialogInterface.OnClickListener(){
        // public void onClick(DialogInterface dialog, int id) {
        // dialog.cancel();
        // LoginScreen_Activity.this.finish();
        // }
        // });
        // AlertDialog alert11 = builder1.create();
        // alert11.show();
        // }
    }

    private void CheckAndPerformLogin() {
        if (ed_enter_email.getText().toString().length() == 0) {
            ShowMessage(getString(R.string.enter_email));
        } else if (ed_password.getText().toString().length() == 0) {
            ShowMessage(getString(R.string.enter_password));
        } else {
            if (cd.isConnectingToInternet()) {
                PerformLoginOperations();
            } else {
                Toast.makeText(login_ctx, "No Internet!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void PerformLoginOperations() {
        Map<String, String> params = new HashMap<>();
        params.put("user_email", ed_enter_email.getText().toString());
        params.put("user_password", ed_password.getText().toString());
        params.put("device_id", "123456");
        SportsOnDataHolder.getInstance().setRequest_id("login_request");
        request = new ApiCaller(this, login_ctx);
        request.PostDataToServer(SportsOnConstants.LOGIN_URL, params);

    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.login_btn) {
            CheckAndPerformLogin();
        } else if (id == R.id.forgot_password_btn) {
            ForgotPasswordWindow();
        } else if (id == R.id.cancel) {
            pwindo.dismiss();
        } else if (id == R.id.submit_forgot_password_btn) {
            if (email_id.getText().toString().length() > 0) {
                processforgotpasswordrequest(v);
            } else {
                ShowMessage(getString(R.string.enter_email));
            }
        }
    }

    @Override
    public void onSuccess(JSONObject obj) {
        System.out.println("0000000000000000000 >>>>>>>>>><<<<<<<<<<< LoginScreen result() : '" + obj + "'");
        if (obj != null) {
            if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("login_request")) {
                if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                    JSONObject register_obj = obj.optJSONObject("user");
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
                    // Save the user select of remember me check box, then next time app can use
                    // this field to decide whether auto login.
                    e.apply();

                    SharedPreferences.Editor e1 = EmailPref.edit();
                    e1.clear();
                    e1.apply();
                    if (checkbox_remember_me.isChecked()) {
                        e1.putString("USER_EMAIL", ed_enter_email.getText().toString());
                        e1.putString("USER_PASSWORD", ed_password.getText().toString());
                        e1.putBoolean("USER_REMEMBER_ME", checkbox_remember_me.isChecked());
                    }
                    System.out.println("0000000000000000 >>>>>>>>>>>>>>><<<<<<<<<<<<<< isCheckBoxChecked "
                            + checkbox_remember_me.isChecked());
                    e1.apply();

                    // Saving Email Here
                    // String get_email = EmailPref.getString("USER_EMAIL", "");
                    // if (get_email.length()>0){
                    // System.out.print("");
                    //
                    // }else {
                    //
                    // }

                    System.out.println("0000000000000000 >>>>>>>>>>>>>>><<<<<<<<<<<<<< EmailVar "
                            + EmailPref.getString("USER_EMAIL", "tttt"));
                    System.out.println("0000000000000000 >>>>>>>>>>>>>>><<<<<<<<<<<<<< RemMEVar "
                            + EmailPref.getBoolean("USER_REMEMBER_ME", false));
                    System.out.println("0000000000000000 >>>>>>>>>>>>>>><<<<<<<<<<<<<< PasswordVar "
                            + EmailPref.getString("USER_PASSWORD", "tttt"));

                    String id = LoginPref.getString("USER_ID", "");
                    if (id.length() > 0) {
                        finish();
                    } else {
                        ShowMessage(getString(R.string.login_error));
                    }
                } else if (obj.optString("responseCode").equalsIgnoreCase("0")) {
                    ShowMessage(obj.optString("message"));
                }
            } else if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("forgot_password_request")) {
                if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                    ShowMessage(getString(R.string.sent_password));
                    pwindo.dismiss();
                } else if (obj.optString("responseCode").equalsIgnoreCase("0")) {
                    ShowMessage(obj.optString("message"));
                }
            }
        } else {
            ShowMessage(getString(R.string.server_error));
        }
    }

    @Override
    public void onError(Object error) {
        Toast.makeText(login_ctx, "Unable to send you email, please try again later!", Toast.LENGTH_LONG).show();
    }

    // FETCHING DEVICE ID HERE
    private class GetDeviceID extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            if (!isFinishing()) {
                dialog = new ProgressDialog(login_ctx);
                dialog.setMessage("Loading...");
                dialog.show();
                dialog.setCancelable(true);
            }
        }

        @Override
        protected String doInBackground(String... params) {
            // GCM is deprecated - using simple device ID instead
            // if (gcm == null) {
            // gcm = GoogleCloudMessaging.getInstance(LoginScreen_Activity.this);
            // }

            try {
                // deviceId = gcm.register(SportsOnConstants.GOOGLE_PROJECT_ID);
                deviceId = "device_" + System.currentTimeMillis(); // Simple device ID
                Log.d(TAG, "SportON，Device id is: " + deviceId + ", and length is:" + deviceId.length());
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            if ((dialog != null) && dialog.isShowing()) {
                dialog.dismiss();
            }

            if (deviceId == null || deviceId.length() == 0) {
                new GetDeviceID().execute();
            }
        }
    }

    private void ShowMessage(String message) {
        Toast.makeText(LoginScreen_Activity.this, message, Toast.LENGTH_SHORT).show();
    }

    // Show Forgot Password Popup With Animation
    private void ForgotPasswordWindow() {
        LayoutInflater inflater = (LayoutInflater) LoginScreen_Activity.this
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View layout = inflater.inflate(R.layout.forgot_password_popup, (ViewGroup) findViewById(R.id.popup_element));
        layout.setAnimation(AnimationUtils.loadAnimation(this, R.anim.popup_animation));
        pwindo = new PopupWindow(layout, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT,
                true);
        pwindo.setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

        layout.findViewById(R.id.submit_forgot_password_btn).setOnClickListener(this);
        layout.findViewById(R.id.cancel).setOnClickListener(this);

        email_id = (EditText) layout.findViewById(R.id.email_id);
        pwindo.showAtLocation(layout, Gravity.CENTER, 0, 0);
    }

    private void processforgotpasswordrequest(View view) {
        if (android.util.Patterns.EMAIL_ADDRESS.matcher(email_id.getText().toString()).matches()) {
            CommonCode.hideKeyboard(login_ctx, view);
            Map<String, String> params = new HashMap<>();
            params.put("user_email", email_id.getText().toString());
            request = new ApiCaller(this, login_ctx);
            SportsOnDataHolder.getInstance().setRequest_id("forgot_password_request");
            request.PostDataToServer(SportsOnConstants.FORGOT_PASSWORD_URL, params);
        } else {
            Toast.makeText(login_ctx, "Please Enter a Valid Email!", Toast.LENGTH_SHORT).show();
        }
    }
}
