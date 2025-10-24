package com.dev.sporton.activity;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.dev.sporton.R;
import com.dev.sporton.checkinternet.ConnectionDetector;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.ApiResponseFetcher;
import com.dev.sporton.utils.CommonCode;

import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class ChangePasswordScreen_Activity extends AppCompatActivity
        implements ApiResponseFetcher, View.OnClickListener {
    Context pass_ctx = ChangePasswordScreen_Activity.this;
    private EditText old_password, new_password, confirm_new_password;
    ApiCaller request;
    // Login Preferences
    SharedPreferences LoginPref;
    // Check Network
    ConnectionDetector cd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password_screen);
        SetLayoutReferences();
        System.out.println("00000000000000000 >>>>>>>>>>>><<<<<<<<<<< ChangePasswordScreen");
    }

    private void SetLayoutReferences() {
        cd = new ConnectionDetector(getApplicationContext());
        LoginPref = pass_ctx.getSharedPreferences("LoginPref", 0);
        findViewById(R.id.btn_back).setOnClickListener(this);
        findViewById(R.id.change).setOnClickListener(this);

        old_password = (EditText) findViewById(R.id.old_password);
        new_password = (EditText) findViewById(R.id.new_password);
        confirm_new_password = (EditText) findViewById(R.id.confirm_new_password);
    }

    @Override
    public void onSuccess(JSONObject obj) {
        if (obj != null) {
            if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                ShowMessage("Password Successfully Changed!");
                finish();
                overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
            } else if (obj.optString("responseCode").equalsIgnoreCase("0")) {
                ShowMessage(obj.optString("message"));
            }

        } else {
            ShowMessage(getString(R.string.server_error));
        }

    }

    @Override
    public void onError(Object error) {
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_back) {
            finish();
            overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
        } else if (id == R.id.change) {
            if (old_password.getText().toString().length() == 0) {
                ShowMessage("Enter old password");
            } else if (old_password.getText().toString().length() < 8) {
                ShowMessage("Password length mismatch");
            } else if (new_password.getText().toString().length() == 0) {
                ShowMessage("Enter new password");
            } else if (new_password.getText().toString().length() < 8) {
                ShowMessage("Password length mismatch");
            } else if (confirm_new_password.getText().toString().length() == 0) {
                ShowMessage("Confirm password");
            } else if (confirm_new_password.getText().toString().length() < 8) {
                ShowMessage("Confirm password length mismatch");
            } else if (!new_password.getText().toString().equalsIgnoreCase(confirm_new_password.getText().toString())) {
                ShowMessage("New password doesn't match with Confirm password");
            } else {
                if (cd.isConnectingToInternet()) {
                    ChangePassword(v);
                } else {
                    Toast.makeText(pass_ctx, "No Internet!", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void ShowMessage(String message) {
        Toast.makeText(ChangePasswordScreen_Activity.this, message, Toast.LENGTH_SHORT).show();
    }

    private void ChangePassword(View view) {
        CommonCode.hideKeyboard(pass_ctx, view);
        String user_id = LoginPref.getString("USER_ID", "");
        Map<String, String> params = new HashMap<>();
        params.put("user_id", user_id);
        params.put("user_old_password", old_password.getText().toString());
        params.put("user_new_password", new_password.getText().toString());
        request = new ApiCaller(this, pass_ctx);
        request.PostDataToServer(SportsOnConstants.CHANGE_PASSWORD_URL, params);
    }

    private void hideKeyboard() {

    }
}