package com.dev.sporton.activity;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import com.dev.sporton.R;
import com.dev.sporton.adapters.ReviewAdapter;
import com.dev.sporton.common.data.Constants;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.model.RatingModel;
import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.ApiResponseFetcher;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class RatingOtherUserActivity extends AppCompatActivity implements ApiResponseFetcher, View.OnClickListener {
    private static final String TAG = RatingOtherUserActivity.class.getSimpleName();
    Context rating_ctx = RatingOtherUserActivity.this;
    // Login Preferences
    SharedPreferences LoginPref;
    ApiCaller request;

    private Button btn_popupWidow_Sent_Comment;
    private LinearLayout lv_reviews;
    private View view_ratingBar;
    private RatingBar ratingBar;
    private RatingBar skill_rating, sportmanship_rating, reliablity_rating;
    private RecyclerView reviews_list;
    private String action_type = "";
    private String rate_on_skill = "", rate_on_sportmanship = "", rate_on_reliability = "";
    private EditText comment_text;
    private String newComment = "";
    private String visitor_id;
    private String visitor_name = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rating_other_user);
        LoginPref = rating_ctx.getSharedPreferences("LoginPref", 0);
        SetLayoutReferences();
    }

    @Override
    public void onSuccess(JSONObject obj) {
        if (obj != null) {
            if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("already_rated")) {
                try {
                    if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                        action_type = "1";
                        JSONObject jobj = obj.optJSONObject("rating");
                        String r1 = jobj.optString("skill_rate");
                        String r2 = jobj.optString("sportmanship_rate");
                        String r3 = jobj.optString("reliability_rate");
                        setRatingData(r1, r2, r3);

                        JSONArray jarr = obj.optJSONArray("allratings");
                        if (jarr != null && jarr.length() > 0) {
                            ArrayList<RatingModel> rating_user_list = new ArrayList<>();
                            for (int i = 0; i < jarr.length(); i++) {
                                RatingModel model = new RatingModel();
                                JSONObject jo = jarr.optJSONObject(i);
                                model.setRatingSkill(jo.optString("skill_rate"));
                                model.setRatingSportsmanship(jo.optString("sportmanship_rate"));
                                model.setRatingReliability(jo.optString("reliability_rate"));
                                model.setRating_comment(jo.optString("rating_comment"));
                                model.setRating_id(jo.optString("rating_id"));
                                model.setUser_id(jo.optString("user_id"));
                                model.setUser_image(jo.optString("user_image"));
                                model.setUser_name(jo.optString("user_name"));
                                model.setRating_add_time(jo.optString("rating_added"));
                                rating_user_list.add(model);
                            }

                            ReviewAdapter r_adapter = new ReviewAdapter(rating_ctx, rating_user_list);
                            r_adapter.notifyDataSetChanged();
                            LinearLayoutManager layoutManager = new LinearLayoutManager(rating_ctx);
                            layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
                            reviews_list.setLayoutManager(layoutManager);
                            reviews_list.setHasFixedSize(true);
                            reviews_list.setAdapter(r_adapter);

                            // Disable all rating things.
                            Toast.makeText(rating_ctx, getResources().getString(R.string.already_rated),
                                    Toast.LENGTH_SHORT).show();
                            skill_rating.setEnabled(false);
                            sportmanship_rating.setEnabled(false);
                            reliablity_rating.setEnabled(false);
                            lv_reviews.setVisibility(View.GONE);
                        } else {
                            action_type = "0";
                            reviews_list.setVisibility(View.GONE);
                            // Allow for rating.
                            skill_rating.setEnabled(true);
                            sportmanship_rating.setEnabled(true);
                            reliablity_rating.setEnabled(true);
                            lv_reviews.setVisibility(View.VISIBLE);
                        }

                    } else {
                        Toast.makeText(rating_ctx, obj.optString("rating"), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("send_rating")) {
                if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                    getRatingData();
                }
            }
        } else {
            Toast.makeText(rating_ctx, getString(R.string.server_error), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onError(Object error) {
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.back || id == R.id.toolbarTitle) {
            finish();
        } else if (id == R.id.write_review) {
            // Hidden the soft key automatic.
            View currentView = this.getCurrentFocus();
            if (currentView != null) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(currentView.getWindowToken(), 0);
            }

            newComment = comment_text.getText().toString();
            comment_text.setText("");
            if (newComment.equalsIgnoreCase("") || rate_on_skill.equalsIgnoreCase("")
                    || rate_on_reliability.equalsIgnoreCase("") || rate_on_sportmanship.equalsIgnoreCase("")) {
                Toast.makeText(rating_ctx, "Please Input all rating fields!", Toast.LENGTH_SHORT).show();
            } else {
                sendUserRating();
            }
        }
    }

    private void SetLayoutReferences() {

        findViewById(R.id.back).setOnClickListener(this);
        findViewById(R.id.toolbarTitle).setOnClickListener(this);

        ratingBar = (RatingBar) findViewById(R.id.ratingBar);
        lv_reviews = (LinearLayout) findViewById(R.id.reviews);
        view_ratingBar = findViewById(R.id.ratbingBarLine);

        skill_rating = (RatingBar) findViewById(R.id.skill_rating);
        skill_rating.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                rate_on_skill = String.valueOf(rating);
            }
        });

        sportmanship_rating = (RatingBar) findViewById(R.id.sportmanship_rating);
        sportmanship_rating.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                rate_on_sportmanship = String.valueOf(rating);
            }
        });

        reliablity_rating = (RatingBar) findViewById(R.id.reliablity_rating);
        reliablity_rating.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                rate_on_reliability = String.valueOf(rating);
            }
        });

        TextView set_name = (TextView) findViewById(R.id.set_user_name);

        if (getIntent().getExtras() != null) {
            Bundle bundle = getIntent().getExtras();
            visitor_name = bundle.getString(Constants.BUNDLE_KEY_RATING_USER_NAME);
            visitor_id = bundle.getString(Constants.BUNDLE_KEY_START_RATING_ID);
            Log.d(TAG, "SportON the visitor_name is:" + visitor_name + ". The visitor id is:" + visitor_id);
            set_name.setText(visitor_name);
        }

        reviews_list = (RecyclerView) findViewById(R.id.reviews_list);

        btn_popupWidow_Sent_Comment = (Button) findViewById(R.id.write_review);
        btn_popupWidow_Sent_Comment.setOnClickListener(this);
        comment_text = (EditText) findViewById(R.id.comment_text);
        // Get Data From Server
        getRatingData();
    }

    private void getRatingData() {
        String uid = LoginPref.getString("USER_ID", "");
        Map<String, String> params = new HashMap<>();
        params.put("for_user_id", visitor_id);
        params.put("by_user_id", uid);
        SportsOnDataHolder.getInstance().setRequest_id("already_rated");
        request = new ApiCaller(this, rating_ctx);
        request.PostDataToServer(SportsOnConstants.ALREADY_RATED, params);
    }

    private void setRatingData(String r1, String r2, String r3) {
        skill_rating.setRating(Float.parseFloat(r1));
        sportmanship_rating.setRating(Float.parseFloat(r2));
        reliablity_rating.setRating(Float.parseFloat(r3));
    }

    private void sendUserRating() {
        String uid = LoginPref.getString("USER_ID", "");
        Map<String, String> params = new HashMap<>();
        params.put("for_user_id", visitor_id);
        params.put("by_user_id", uid);
        params.put("comment", newComment);
        params.put("skill_rate", rate_on_skill);
        params.put("sportmanship_rate", rate_on_sportmanship);
        params.put("reliability_rate", rate_on_reliability);
        params.put("action_type", action_type);
        SportsOnDataHolder.getInstance().setRequest_id("send_rating");
        request = new ApiCaller(this, rating_ctx);
        request.PostDataToServer(SportsOnConstants.SEND_RATING, params);
    }
}
