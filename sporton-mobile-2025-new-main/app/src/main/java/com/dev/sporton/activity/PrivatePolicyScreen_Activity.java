package com.dev.sporton.activity;

import android.content.Context;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.text.Html;
import android.text.Spanned;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.dev.sporton.R;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.ApiResponseFetcher;

import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class PrivatePolicyScreen_Activity extends AppCompatActivity
        implements View.OnClickListener, ApiResponseFetcher {
    Context private_policy_ctx = PrivatePolicyScreen_Activity.this;
    ApiCaller request;
    private TextView set_private_policy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_private_policy_screen);
        SetLayoutReferences();
    }

    private void SetLayoutReferences() {
        set_private_policy = (TextView) findViewById(R.id.set_private_policy);

        findViewById(R.id.back).setOnClickListener(this);

        // 2015-10-22, Kevin update the terms's implemenation
        InputStream is = null;
        try {
            is = getAssets().open("Termsofuse.html");
            int size = is.available();

            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();

            String str = new String(buffer);
            Spanned result = Html.fromHtml(str);
            set_private_policy.setText(result);
        } catch (IOException e) {
            e.printStackTrace();
        }

        // GetPrivatePolicyFromSportsOnServer();
    }

    private void GetPrivatePolicyFromSportsOnServer() {
        Map<String, String> params = new HashMap<>();
        params.put("page_slug", "privacy_policy");
        request = new ApiCaller(this, private_policy_ctx);
        request.PostDataToServer(SportsOnConstants.PRIVATE_POLICY_URL, params);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.back) {
            finish();
            overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
        }
    }

    @Override
    public void onSuccess(JSONObject obj) {
        if (obj != null) {
            if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                JSONObject pobj = obj.optJSONObject("page");
                set_private_policy.setText(Html.fromHtml(pobj.optString("page_description")));
            } else {
                set_private_policy.setText(obj.optString("message"));
            }
        } else {
            Toast.makeText(private_policy_ctx, getString(R.string.server_error), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onError(Object error) {
    }

}