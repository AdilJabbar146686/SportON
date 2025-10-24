package com.dev.sporton.activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.Toast;

import com.dev.sporton.R;
import com.dev.sporton.checkinternet.ConnectionDetector;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.ApiResponseFetcher;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class SettingScreen_Activity extends AppCompatActivity implements View.OnClickListener, ApiResponseFetcher {
    Context setting_ctx = SettingScreen_Activity.this;
    ApiCaller request;

    // Login Preferences
    SharedPreferences LoginPref;

    // Notification Preferences
    SharedPreferences NotificationPref;

    // Check Network
    ConnectionDetector cd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting_screen);
        SetLayoutReferences();
    }

    private void SetLayoutReferences() {
        cd = new ConnectionDetector(getApplicationContext());
        LoginPref = setting_ctx.getSharedPreferences("LoginPref", 0);
        NotificationPref = setting_ctx.getSharedPreferences("NotificationPref", 0);
        findViewById(R.id.settings_bck_btn).setOnClickListener(this);
        findViewById(R.id.toolbarTitle).setOnClickListener(this);
        findViewById(R.id.btn_change_password).setOnClickListener(this);

        SwitchCompat notification = (SwitchCompat) findViewById(R.id.notification);
        try {
            String status = NotificationPref.getString("NOTIFICATION_STATUS", "");
            if (status != null && status.equalsIgnoreCase("")) {
                notification.setChecked(true);
            } else if (status != null && status.equalsIgnoreCase("Active")) {
                notification.setChecked(true);
            } else if (status != null && status.equalsIgnoreCase("Deactive")) {
                notification.setChecked(false);
            }
        } catch (NullPointerException npe) {
            npe.printStackTrace();
        }

        notification.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (buttonView.isChecked()) {
                    if (cd.isConnectingToInternet()) {
                        String user_id = LoginPref.getString("USER_ID", "");
                        ReceiveNotofication(user_id, "1");
                    } else {
                        Toast.makeText(setting_ctx, "No Internet!", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    if (cd.isConnectingToInternet()) {
                        String user_id = LoginPref.getString("USER_ID", "");
                        ReceiveNotofication(user_id, "0");
                    } else {
                        Toast.makeText(setting_ctx, "No Internet!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.settings_bck_btn || id == R.id.toolbarTitle) {
            finish();
            overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
        } else if (id == R.id.btn_change_password) {
            Intent cp = new Intent(setting_ctx, ChangePasswordScreen_Activity.class);
            startActivity(cp);
            overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        LoginPref = setting_ctx.getSharedPreferences("LoginPref", 0);
    }

    private void ReceiveNotofication(String uid, String status) {
        Map<String, String> params = new HashMap<>();
        params.put("user_id", uid);
        params.put("user_notification", status);
        request = new ApiCaller(this, setting_ctx);
        request.PostDataToServer(SportsOnConstants.NOTIFICATION_STATUS_URL, params);
    }

    @Override
    public void onSuccess(JSONObject obj) {
        if (obj != null) {
            if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                SharedPreferences.Editor e = NotificationPref.edit();
                e.putString("NOTIFICATION_STATUS", obj.optString("status"));
                e.apply();
            }
        } else {
            Toast.makeText(setting_ctx, "Server Error!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onError(Object error) {
    }
}
