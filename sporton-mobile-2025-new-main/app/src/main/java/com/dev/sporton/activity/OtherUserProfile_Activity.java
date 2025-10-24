package com.dev.sporton.activity;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RatingBar;
import android.widget.TabHost;
import android.widget.TabWidget;
import android.widget.TextView;
import android.widget.Toast;

import com.androidquery.AQuery;
import com.dev.sporton.R;
import com.dev.sporton.adapters.ReviewAdapter;
import com.dev.sporton.adapters.SportsOnPagerAdapter;
import com.dev.sporton.common.data.Constants;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.fragments.other_user_profile.OtherAbout_Fragment;
import com.dev.sporton.fragments.other_user_profile.OtherFriendList_Fragment;
import com.dev.sporton.fragments.other_user_profile.OtherUpcomingEvents_Fragment;
import com.dev.sporton.model.CatagoryModelClass;
import com.dev.sporton.model.EventListModel;
import com.dev.sporton.model.ProfileFriendsModel;
import com.dev.sporton.model.RatingModel;
import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.ApiResponseFetcher;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Vector;

public class OtherUserProfile_Activity extends AppCompatActivity implements ApiResponseFetcher, View.OnClickListener,
        TabHost.OnTabChangeListener, ViewPager.OnPageChangeListener {
    private static final String TAG = OtherUserProfile_Activity.class.getSimpleName();
    Context other_profile_ctx = OtherUserProfile_Activity.this;
    // Login Preferences
    SharedPreferences LoginPref;
    // Tabs Content
    private ViewPager pager;
    SportsOnPagerAdapter adapter;
    private TabHost mTabHost;
    ApiCaller request;
    private ImageView other_user_image;
    AQuery aquery;
    private TextView set_user_name;
    private String user_name = "";
    Bundle sis;
    private Button btn_add_friend, btn_remove_friend, btn_popupWidow_Sent_Comment;
    private LinearLayout ly_ratingBar;
    private RatingBar ratingBar;
    private View view_ratingBar;
    private RatingBar skill_rating, sportmanship_rating, reliablity_rating;
    private RecyclerView reviews_list;
    private PopupWindow popupWindow;
    private String action_type = "";
    private String rate_on_skill = "", rate_on_sportmanship = "", rate_on_reliability = "";
    private EditText comment_text;
    String uid;

    class TabFactory implements TabHost.TabContentFactory {
        private final Context mContext;

        public TabFactory(Context context) {
            mContext = context;
        }

        public View createTabContent(String tag) {
            View v = new View(mContext);
            v.setMinimumWidth(0);
            v.setMinimumHeight(0);
            return v;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_other_user_profile);
        sis = savedInstanceState;
        SetLayoutReferences();
    }

    private void SetLayoutReferences() {
        LoginPref = other_profile_ctx.getSharedPreferences("LoginPref", 0);
        uid = LoginPref.getString("USER_ID", "");
        aquery = new AQuery(other_profile_ctx);

        btn_add_friend = (Button) findViewById(R.id.btn_add_friend);
        btn_add_friend.setOnClickListener(this);

        findViewById(R.id.back).setOnClickListener(this);

        btn_remove_friend = (Button) findViewById(R.id.btn_remove_friend);
        btn_remove_friend.setOnClickListener(this);

        other_user_image = (ImageView) findViewById(R.id.other_user_image);
        set_user_name = (TextView) findViewById(R.id.set_user_name);
        set_user_name.setOnClickListener(this);
        other_user_image = (ImageView) findViewById(R.id.other_user_image);
        ratingBar = (RatingBar) findViewById(R.id.ratingBar);
        ratingBar.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    openRatingWindow();
                }
                return true;
            }
        });

        ly_ratingBar = (LinearLayout) findViewById(R.id.ratingbarbolder);
        view_ratingBar = findViewById(R.id.ratbingBarLine);
        // if (isTriggerByNotificationRating()) {
        // // We should open up the rating feature.
        // findViewById(R.id.button_rate).setVisibility(View.VISIBLE);
        // view_ratingBar.setVisibility(View.VISIBLE);
        // findViewById(R.id.button_rate).setOnClickListener(this);
        // ly_ratingBar.setBackgroundResource(R.drawable.rating_bg);
        // } else {
        // // We should close the rating feature since it not triggered by Notification
        // message.
        // findViewById(R.id.button_rate).setVisibility(View.INVISIBLE);
        // view_ratingBar.setVisibility(View.INVISIBLE);
        // ly_ratingBar.setBackgroundResource(R.drawable.rating_bg_empty);
        // }

        findViewById(R.id.button_rate).setVisibility(View.INVISIBLE);
        view_ratingBar.setVisibility(View.INVISIBLE);
        ly_ratingBar.setBackgroundResource(R.drawable.rating_bg_empty);

        // Get Data From Server
        GetUserPublicProfileData(uid);
    }

    private void intialiseViewPager() {
        List<Fragment> fragments = new Vector<>();
        fragments.add(Fragment.instantiate(this, OtherAbout_Fragment.class.getName()));
        fragments.add(Fragment.instantiate(this, OtherFriendList_Fragment.class.getName()));
        fragments.add(Fragment.instantiate(this, OtherUpcomingEvents_Fragment.class.getName()));
        this.adapter = new SportsOnPagerAdapter(super.getSupportFragmentManager(), fragments);
        this.pager = (ViewPager) findViewById(R.id.viewpager);
        this.pager.setAdapter(this.adapter);
        this.pager.addOnPageChangeListener(this);
    }

    private void initialiseTabHost() {
        mTabHost = (TabHost) findViewById(android.R.id.tabhost);
        mTabHost.setup();
        OtherUserProfile_Activity.AddTab(this, this.mTabHost, this.mTabHost.newTabSpec("Tab1").setIndicator("About"));
        OtherUserProfile_Activity.AddTab(this, this.mTabHost, this.mTabHost.newTabSpec("Tab2").setIndicator("Friends"));
        OtherUserProfile_Activity.AddTab(this, this.mTabHost,
                this.mTabHost.newTabSpec("Tab3").setIndicator("Upcoming"));

        mTabHost.setOnTabChangedListener(this);
        TabWidget widget = mTabHost.getTabWidget();
        for (int i = 0; i < widget.getChildCount(); i++) {
            View v = widget.getChildAt(i);
            TextView tv = (TextView) v.findViewById(android.R.id.title);
            tv.setTextSize(Constants.TABHOST_TITLE_SIZE);
            v.setBackgroundResource(R.drawable.tab_bg);
        }
    }

    private static void AddTab(OtherUserProfile_Activity activity, TabHost tabHost, TabHost.TabSpec tabSpec) {
        tabSpec.setContent(activity.new TabFactory(activity));
        tabHost.addTab(tabSpec);
    }

    public void onTabChanged(String tag) {
        int pos = this.mTabHost.getCurrentTab();
        this.pager.setCurrentItem(pos);
    }

    @Override
    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

    }

    @Override
    public void onPageSelected(int position) {
        this.mTabHost.setCurrentTab(position);
    }

    @Override
    public void onPageScrollStateChanged(int state) {

    }

    @Override
    protected void onResume() {
        super.onResume();
        LoginPref = other_profile_ctx.getSharedPreferences("LoginPref", 0);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_add_friend) {
            SendFriendRequest();
        } else if (id == R.id.btn_remove_friend) {
            RemoveFriend();
        } else if (id == R.id.back || id == R.id.set_user_name) {
            finish();
        } else if (id == R.id.cancel_popup) {
            popupWindow.dismiss();
        }
        // case R.id.button_rate:
        // openRatingWindow();
        // break;

        // case R.id.write_review:
        // sendUserRating();
        // break;
    }

    // Requesting Data From Server
    private void GetUserPublicProfileData(String user_id) {
        Map<String, String> params = new HashMap<>();
        // When the page is opened by rating notification, then we update the visitor_id
        // by intent's bundle here.
        // if (isTriggerByNotificationRating()) {
        // String visitor_id =
        // getIntent().getExtras().getString(common.data.Constants.BUNDLE_KEY_START_RATING_ID);
        // SportsOnDataHolder.getInstance().setVisitor_id(visitor_id);
        // }
        params.put("visitor_id", SportsOnDataHolder.getInstance().getVisitor_id());
        params.put("user_id", user_id);
        SportsOnDataHolder.getInstance().setRequest_id("profile_data");
        request = new ApiCaller(this, other_profile_ctx);
        request.PostDataToServer(SportsOnConstants.USER_PUBLIC_PROFILE_URL, params);
    }

    @Override
    public void onSuccess(JSONObject obj) {
        if (obj != null) {
            if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("profile_data")) {
                if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                    JSONObject jobj = obj.optJSONObject("user");
                    String user_profile_image = jobj.optString("user_image");
                    String user_profile_rating = jobj.optString("user_rating");
                    String already_friend = jobj.optString("request_active");
                    user_name = jobj.optString("user_name");
                    String user_about = jobj.optString("user_about");
                    String user_location = jobj.optString("user_location");
                    String user_age = jobj.optString("user_age");

                    JSONArray sssarr = jobj.optJSONArray("user_sports");
                    ArrayList<CatagoryModelClass> user_sports_list = new ArrayList<>();
                    user_sports_list.clear();
                    if (sssarr.length() > 0) {
                        for (int i = 0; i < sssarr.length(); i++) {
                            JSONObject ssobj = sssarr.optJSONObject(i);
                            String selected_sports = ssobj.optString("selected_sports");
                            String selected_icon = ssobj.optString("category_icon");
                            CatagoryModelClass sport = new CatagoryModelClass();
                            sport.setCatagory_name(selected_sports);
                            sport.setCatagory_icon(selected_icon);
                            user_sports_list.add(sport);
                        }
                    }
                    SportsOnDataHolder.getInstance().setSport_list(user_sports_list);

                    JSONArray farr = obj.optJSONArray("events");
                    ArrayList<EventListModel> eventsLists = new ArrayList<>();
                    eventsLists.clear();
                    if (farr.length() > 0) {
                        for (int k = 0; k < farr.length(); k++) {
                            JSONObject event_obj = farr.optJSONObject(k);
                            EventListModel model = new EventListModel();
                            model.setEvent_id(event_obj.optString("event_id"));
                            model.setEvent_title(event_obj.optString("event_title"));
                            model.setEvent_des(event_obj.optString("event_description"));
                            model.setEvent_start_date(event_obj.optString("start_date"));
                            model.setEvent_end_date(event_obj.optString("end_date"));
                            model.setEvent_image(event_obj.optString("event_image"));
                            model.setEvent_location(event_obj.optString("event_location"));
                            model.setEvent_catagory(event_obj.optString("category_name"));
                            model.setStart_time(event_obj.optString("start_time"));
                            model.setEnd_time(event_obj.optString("end_time"));
                            eventsLists.add(model);
                        }
                    }
                    SportsOnDataHolder.getInstance().setEventsList(eventsLists);

                    JSONArray friendarr = obj.optJSONArray("friends");
                    ArrayList<ProfileFriendsModel> OtherUserFriendsList = new ArrayList<>();
                    OtherUserFriendsList.clear();
                    if (friendarr.length() > 0) {
                        for (int n = 0; n < friendarr.length(); n++) {
                            JSONObject friends_obj = friendarr.optJSONObject(n);
                            ProfileFriendsModel model = new ProfileFriendsModel();
                            // Skip the login user self.
                            if (uid.equalsIgnoreCase(friends_obj.optString("user_id"))) {
                                continue;
                            }
                            model.setId(friends_obj.optString("user_id"));
                            model.setName(friends_obj.optString("user_name"));
                            model.setImage(friends_obj.optString("user_image"));
                            model.setRequest_active(friends_obj.optString("request_active"));
                            OtherUserFriendsList.add(model);
                        }
                    }
                    SportsOnDataHolder.getInstance().setOtherUserFriendsList(OtherUserFriendsList);

                    ratingBar.setRating(Float.parseFloat(user_profile_rating));

                    aquery.id(other_user_image).image(SportsOnConstants.BASE_IMAGE_URL + user_profile_image);
                    set_user_name.setText(user_name);

                    SportsOnDataHolder.getInstance().setAbout_me(user_about);

                    // Currently, I haven't found why the last character of user_location is \n,
                    // which can make the location not display correct on the UI.
                    // Therefore, i must do below step to replace any unexpected character.
                    user_location = user_location.replaceAll("(\\r|\\n|\\t)", "");

                    SportsOnDataHolder.getInstance().setMy_location(user_location);
                    SportsOnDataHolder.getInstance().setMy_age(user_age);

                    if (already_friend.equalsIgnoreCase("yes")) {
                        btn_remove_friend.setVisibility(View.GONE);
                        btn_add_friend.setVisibility(View.VISIBLE);
                    } else if (already_friend.equalsIgnoreCase("pending")) {
                        btn_add_friend.setClickable(false);
                        btn_add_friend.setText("Pending");
                    } else if (already_friend.equalsIgnoreCase("No")) {
                        btn_remove_friend.setVisibility(View.VISIBLE);
                        btn_add_friend.setVisibility(View.GONE);
                    }

                    // Creating Tabs
                    try {
                        this.initialiseTabHost();
                        if (sis != null) {
                            mTabHost.setCurrentTabByTag(sis.getString("tab"));
                        }
                        this.intialiseViewPager();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            } else if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("Send_friend_request")) {
                if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                    Toast.makeText(other_profile_ctx, "Request Sucessfully Send", Toast.LENGTH_SHORT).show();
                    btn_add_friend.setClickable(false);
                    btn_add_friend.setText("Pending");
                } else {
                    Toast.makeText(other_profile_ctx, obj.optString("message"), Toast.LENGTH_SHORT).show();
                }
            } else if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("remove_friend")) {
                if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                    Toast.makeText(other_profile_ctx, "Unfriend Sucessfully!", Toast.LENGTH_SHORT).show();
                    btn_add_friend.setVisibility(View.VISIBLE);
                    btn_remove_friend.setVisibility(View.GONE);
                } else {
                    Toast.makeText(other_profile_ctx, obj.optString("message"), Toast.LENGTH_SHORT).show();
                }
            } else if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("get_other_user_rating")) {
                if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                    JSONArray jarr = obj.optJSONArray("ratings");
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
                        if (rating_user_list.size() > 0) {
                            setupAverageRatingData(rating_user_list);
                            ReviewAdapter r_adapter = new ReviewAdapter(other_profile_ctx, rating_user_list);
                            r_adapter.notifyDataSetChanged();
                            LinearLayoutManager layoutManager = new LinearLayoutManager(other_profile_ctx);
                            layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
                            reviews_list.setLayoutManager(layoutManager);
                            reviews_list.setHasFixedSize(true);
                            reviews_list.setAdapter(r_adapter);
                        } else {
                            skill_rating.setRating(0);
                            sportmanship_rating.setRating(0);
                            reliablity_rating.setRating(0);
                            Toast.makeText(other_profile_ctx, "No rating data for this user.", Toast.LENGTH_SHORT)
                                    .show();
                        }
                    } else {
                        // No rating for this users.
                        skill_rating.setRating(0);
                        sportmanship_rating.setRating(0);
                        reliablity_rating.setRating(0);
                        Toast.makeText(other_profile_ctx, "No rating data for this user.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        } else {
            Toast.makeText(other_profile_ctx, getString(R.string.server_error), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onError(Object error) {
    }

    // Send Friend Request
    private void SendFriendRequest() {
        String uid = LoginPref.getString("USER_ID", "");
        Map<String, String> params = new HashMap<>();
        params.put("friend_id", SportsOnDataHolder.getInstance().getVisitor_id());
        params.put("user_id", uid);
        params.put("request_time", getCurrentDateAndTime());
        SportsOnDataHolder.getInstance().setRequest_id("Send_friend_request");
        request = new ApiCaller(this, other_profile_ctx);
        request.PostDataToServer(SportsOnConstants.SEND_FRIEND_REUEST_URL, params);
    }

    // For the OtherFriendList_Fragment using.
    public void SendFriendRequest(String id) {
        String uid = LoginPref.getString("USER_ID", "");
        Map<String, String> params = new HashMap<>();
        params.put("friend_id", id);
        params.put("user_id", uid);
        SportsOnDataHolder.getInstance().setRequest_id("Send_friend_request");
        request = new ApiCaller(this, other_profile_ctx);
        request.PostDataToServer(SportsOnConstants.SEND_FRIEND_REUEST_URL, params);
    }

    // Remove Friend
    private void RemoveFriend() {
        String uid = LoginPref.getString("USER_ID", "");
        Map<String, String> params = new HashMap<>();
        params.put("friend_id", SportsOnDataHolder.getInstance().getVisitor_id());
        params.put("user_id", uid);
        SportsOnDataHolder.getInstance().setRequest_id("remove_friend");
        request = new ApiCaller(this, other_profile_ctx);
        request.PostDataToServer(SportsOnConstants.REMOVE_FRIEND, params);
    }

    private void openRatingWindow() {
        LayoutInflater layoutInflater = (LayoutInflater) getBaseContext().getSystemService(LAYOUT_INFLATER_SERVICE);
        View popupView = layoutInflater.inflate(R.layout.rating_window, new LinearLayout(other_profile_ctx));
        popupWindow = new PopupWindow(popupView, ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);

        popupView.findViewById(R.id.cancel_popup).setOnClickListener(this);
        // btn_popupWidow_Sent_Comment =
        // (Button)popupView.findViewById(R.id.write_review);
        // btn_popupWidow_Sent_Comment.setOnClickListener(this);
        // comment_text = (EditText)popupView.findViewById(R.id.comment_text);
        popupWindow.setFocusable(true);

        skill_rating = (RatingBar) popupView.findViewById(R.id.skill_rating);
        skill_rating.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                rate_on_skill = String.valueOf(rating);
            }
        });

        sportmanship_rating = (RatingBar) popupView.findViewById(R.id.sportmanship_rating);
        sportmanship_rating.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                rate_on_sportmanship = String.valueOf(rating);
            }
        });

        reliablity_rating = (RatingBar) popupView.findViewById(R.id.reliablity_rating);
        reliablity_rating.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
            public void onRatingChanged(RatingBar ratingBar, float rating, boolean fromUser) {
                rate_on_reliability = String.valueOf(rating);
            }
        });

        skill_rating.setEnabled(false);
        sportmanship_rating.setEnabled(false);
        reliablity_rating.setEnabled(false);

        TextView set_name = (TextView) popupView.findViewById(R.id.set_user_name);
        set_name.setText(user_name);

        reviews_list = (RecyclerView) popupView.findViewById(R.id.reviews_list);

        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                getRatingData();
            }
        }, 400);

        popupWindow.showAtLocation(popupView, Gravity.CENTER, 0, 0);
    }

    private void getRatingData() {
        Map<String, String> params = new HashMap<>();
        params.put("user_id", SportsOnDataHolder.getInstance().getVisitor_id());
        SportsOnDataHolder.getInstance().setRequest_id("get_other_user_rating");
        request = new ApiCaller(this, other_profile_ctx);
        request.PostDataToServer(SportsOnConstants.GET_OTHER_USERS_RATING, params);
    }

    // private void setRatingData(String r1, String r2, String r3) {
    // skill_rating.setRating(Float.parseFloat(r1));
    // sportmanship_rating.setRating(Float.parseFloat(r2));
    // reliablity_rating.setRating(Float.parseFloat(r3));
    // }

    /**
     * Calculate the rating_list average number:
     * 
     * @param rating_list
     */
    private void setupAverageRatingData(ArrayList<RatingModel> rating_list) {

        float totalSkillRating = 0;
        float totalSportManShipRating = 0;
        float totalReliabilityRating = 0;
        for (RatingModel rating : rating_list) {
            totalSkillRating += Float.parseFloat(rating.getRatingSkill());
            totalSportManShipRating += Float.parseFloat(rating.getRatingSportsmanship());
            totalReliabilityRating += Float.parseFloat(rating.getRatingReliability());
        }

        int ratingSize = rating_list.size();
        skill_rating.setRating(totalSkillRating / ratingSize);
        sportmanship_rating.setRating(totalSportManShipRating / ratingSize);
        reliablity_rating.setRating(totalReliabilityRating / ratingSize);

    }

    // private void sendUserRating() {
    // String uid = LoginPref.getString("USER_ID", "");
    // Map<String, String> params = new HashMap<>();
    // params.put("for_user_id", SportsOnDataHolder.getInstance().getVisitor_id());
    // params.put("by_user_id", uid);
    // params.put("comment", comment_text.getText().toString());
    // params.put("skill_rate", rate_on_skill);
    // params.put("sportmanship_rate", rate_on_sportmanship);
    // params.put("reliability_rate", rate_on_reliability);
    // params.put("action_type", action_type);
    // SportsOnDataHolder.getInstance().setRequest_id("send_rating");
    // request = new ApiCaller(this, other_profile_ctx);
    // request.PostDataToServer(SportsOnConstants.SEND_RATING, params);
    // }

    @Override
    public void onBackPressed() {
        if (popupWindow != null && popupWindow.isShowing()) {
            popupWindow.dismiss();
        } else {
            super.onBackPressed();
        }
    }

    private String getCurrentDateAndTime() {
        Calendar myCalendar = Calendar.getInstance();
        String myFormat = "yyyy-MM-dd HH:mm:ss"; // In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.ENGLISH);
        String currentTime = sdf.format(myCalendar.getTime());
        return currentTime;
    }

    // private boolean isTriggerByNotificationRating() {
    //// If the intent have extras means this page is trigger by rating
    // notification, then allow rating.
    // if (getIntent().getExtras() != null) {
    // return true;
    // }
    // return false;
    // }
}
