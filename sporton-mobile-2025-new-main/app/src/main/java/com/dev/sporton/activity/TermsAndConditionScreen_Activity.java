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

public class TermsAndConditionScreen_Activity extends AppCompatActivity
        implements View.OnClickListener, ApiResponseFetcher {
    Context tnc_ctx = TermsAndConditionScreen_Activity.this;
    ApiCaller request;
    private TextView set_tnc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_terms_and_condition_screen);
        SetLayoutReferences();
    }

    private void SetLayoutReferences() {
        set_tnc = (TextView) findViewById(R.id.set_tnc);
        findViewById(R.id.back).setOnClickListener(this);
        findViewById(R.id.back_title).setOnClickListener(this);

        // 2015-10-22, Kevin: update the terms's implemenation
        InputStream is = null;
        try {
            is = getAssets().open("Termsofuse.html");
            int size = is.available();

            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();

            String str = new String(buffer);
            Spanned result = Html.fromHtml(str);
            set_tnc.setText(result);
        } catch (IOException e) {
            e.printStackTrace();
        }

        // TODO: Retreieve the terms and conditions's content from AWS, then uncommit
        // below line.
        // GetTermsAndConditionsFromSportsOnServer();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.back_title || id == R.id.back) {
            finish();
            overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
        }
    }

    private void GetTermsAndConditionsFromSportsOnServer() {
        Map<String, String> params = new HashMap<>();
        params.put("page_slug", "terms_condition");
        request = new ApiCaller(this, tnc_ctx);
        request.PostDataToServer(SportsOnConstants.TERMS_AND_CONDITIONS_URL, params);
    }

    @Override
    public void onSuccess(JSONObject obj) {
        if (obj != null) {
            if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                JSONObject tcobj = obj.optJSONObject("page");
                set_tnc.setText(Html.fromHtml(tcobj.optString("page_description")));
            } else {
                set_tnc.setText(obj.optString("message"));
            }
        } else {
            Toast.makeText(tnc_ctx, getString(R.string.server_error), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onError(Object error) {
    }
}
