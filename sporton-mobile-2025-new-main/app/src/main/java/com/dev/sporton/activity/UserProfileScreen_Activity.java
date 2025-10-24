package com.dev.sporton.activity;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.renderscript.Allocation;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RatingBar;
import android.widget.TabHost;
import android.widget.TabWidget;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.androidquery.AQuery;
import com.androidquery.callback.AjaxStatus;
import com.androidquery.callback.BitmapAjaxCallback;
import com.dev.sporton.R;
import com.dev.sporton.adapters.ReviewAdapter;
import com.dev.sporton.adapters.SportsOnPagerAdapter;
import com.dev.sporton.common.data.Constants;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.fragments.my_profile.AboutMe;
import com.dev.sporton.fragments.my_profile.MyFriends;
import com.dev.sporton.fragments.my_profile.Upcoming;
import com.dev.sporton.model.CatagoryModelClass;
import com.dev.sporton.model.EventListModel;
import com.dev.sporton.model.ProfileFriendsModel;
import com.dev.sporton.model.RatingModel;
import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.ApiResponseFetcher;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

public class UserProfileScreen_Activity extends AppCompatActivity implements ApiResponseFetcher, View.OnClickListener,
        TabHost.OnTabChangeListener, ViewPager.OnPageChangeListener {
    private final static String TAG = UserProfileScreen_Activity.class.getSimpleName();
    Context user_profile_ctx = UserProfileScreen_Activity.this;
    private ViewPager pager;
    SportsOnPagerAdapter adapter;
    private TabHost mTabHost;

    String uid;
    // Login Preferences
    SharedPreferences LoginPref;
    ApiCaller request;

    private ImageView user_banner_image;
    private String image, name;
    AQuery aquery;
    private TextView set_name;
    Bundle sis;
    private LinearLayout layout_name;

    private String user_profile_rating = "", user_about = "", user_location = "", user_age = "";

    private RatingBar skill_rating, sportmanship_rating, reliablity_rating;
    private RecyclerView reviews_list;
    private PopupWindow popupWindow;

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
        setContentView(R.layout.activity_user_profile_screen_);
        sis = savedInstanceState;
        SetLayoutReferences();

        System.out.println("00000000000000000000000 >>>>>>><<<<< UserProfileScreenActivity");

    }

    private void SetLayoutReferences() {

        aquery = new AQuery(user_profile_ctx);
        request = new ApiCaller(this, user_profile_ctx);
        // findViewById(R.id.edit_profile).setOnClickListener(this);
        findViewById(R.id.edit_fab).setOnClickListener(this);
        findViewById(R.id.back).setOnClickListener(this);
        findViewById(R.id.toolbarTitle).setOnClickListener(this);

        user_banner_image = (ImageView) findViewById(R.id.user_banner_image);
        set_name = (TextView) findViewById(R.id.set_name);

        layout_name = (LinearLayout) findViewById(R.id.linearlayout_name);
    }

    private void applyBlur() {
        user_banner_image.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                user_banner_image.getViewTreeObserver().removeOnPreDrawListener(this);
                user_banner_image.buildDrawingCache();

                Bitmap bmp = user_banner_image.getDrawingCache();
                blur(bmp, layout_name);
                return true;
            }
        });
    }

    @TargetApi(Build.VERSION_CODES.JELLY_BEAN_MR1)
    private void blur(Bitmap bkg, View view) {

        float radius = 20;
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);
        Bitmap overlay = Bitmap.createBitmap((int) (metrics.widthPixels),
                (int) (view.getMeasuredHeight()), Bitmap.Config.ARGB_8888);

        // Bitmap overlay = Bitmap.createBitmap((int) (view.getMeasuredWidth()),
        // (int) (view.getMeasuredHeight()), Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(overlay);

        canvas.translate(-view.getLeft(), -view.getTop());
        canvas.drawBitmap(bkg, 0, 0, null);

        RenderScript rs = RenderScript.create(getApplication());

        Allocation overlayAlloc = Allocation.createFromBitmap(
                rs, overlay);

        ScriptIntrinsicBlur blur = ScriptIntrinsicBlur.create(
                rs, overlayAlloc.getElement());

        blur.setInput(overlayAlloc);

        blur.setRadius(radius);

        blur.forEach(overlayAlloc);

        overlayAlloc.copyTo(overlay);

        view.setBackground(new BitmapDrawable(
                getResources(), overlay));

        rs.destroy();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LoginPref = user_profile_ctx.getSharedPreferences("LoginPref", 0);
        uid = LoginPref.getString("USER_ID", "");

        // Load profile data from SharedPreferences as fallback
        if (uid != null && !uid.isEmpty()) {
            name = LoginPref.getString("USER_NAME", "");
            image = LoginPref.getString("USER_IMAGE", "");
            user_about = LoginPref.getString("USER_ABOUT", "");
            user_location = LoginPref.getString("USER_LOCATION", "");
            user_age = LoginPref.getString("USER_AGE", "");

            // Store in SportsOnDataHolder for fragments
            SportsOnDataHolder.getInstance().setAbout_me(user_about);
            SportsOnDataHolder.getInstance().setMy_location(user_location);
            SportsOnDataHolder.getInstance().setMy_age(user_age);

            // Display the data immediately
            SetDataToProfileView();
        }

        GetUserProfileData(uid);
    }

    @Override
    protected void onResume() {
        super.onResume();

    }

    private void intialiseViewPager() {
        List<Fragment> fragments = new Vector<>();
        fragments.add(Fragment.instantiate(this, AboutMe.class.getName()));
        fragments.add(Fragment.instantiate(this, MyFriends.class.getName()));
        // Kevin temp hidden the photo feature since Atiq think this feature is not good
        // enough, it will be open in the coming
        // version. At 2015-12-19.
        // fragments.add(Fragment.instantiate(this, MyPhotos.class.getName()));
        fragments.add(Fragment.instantiate(this, Upcoming.class.getName()));
        this.adapter = new SportsOnPagerAdapter(super.getSupportFragmentManager(), fragments);
        this.pager = (ViewPager) findViewById(R.id.viewpager);
        this.pager.setAdapter(this.adapter);
        this.pager.addOnPageChangeListener(this);
    }

    private void initialiseTabHost() {
        mTabHost = (TabHost) findViewById(android.R.id.tabhost);
        mTabHost.setup();
        TabWidget widget = mTabHost.getTabWidget();

        widget.removeAllViews();
        UserProfileScreen_Activity.AddTab(this, this.mTabHost, this.mTabHost.newTabSpec("Tab1").setIndicator("About"));
        UserProfileScreen_Activity.AddTab(this, this.mTabHost,
                this.mTabHost.newTabSpec("Tab2").setIndicator("Friends"));
        // UserProfileScreen_Activity.AddTab(this, this.mTabHost,
        // this.mTabHost.newTabSpec("Tab3").setIndicator("Photos"));
        UserProfileScreen_Activity.AddTab(this, this.mTabHost,
                this.mTabHost.newTabSpec("Tab3").setIndicator("Upcoming"));
        mTabHost.setOnTabChangedListener(this);
        for (int i = 0; i < widget.getChildCount(); i++) {
            View v = widget.getChildAt(i);
            TextView tv = (TextView) v.findViewById(android.R.id.title);
            tv.setTextSize(Constants.TABHOST_TITLE_SIZE);
            v.setBackgroundResource(R.drawable.tab_bg);
        }
    }

    private static void AddTab(UserProfileScreen_Activity activity, TabHost tabHost, TabHost.TabSpec tabSpec) {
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
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.edit_fab) {
            Intent intent = new Intent(user_profile_ctx, EditProfileScreen.class);
            startActivity(intent);
        } else if (id == R.id.back || id == R.id.toolbarTitle) {
            finish();
        } else if (id == R.id.cancel_popup) {
            popupWindow.dismiss();
        }
    }

    private void GetUserProfileData(String uid) {
        Map<String, String> params = new HashMap<>();
        params.put("user_id", uid);
        SportsOnDataHolder.getInstance().setRequest_id("personal_data");
        request.PostDataToServer(SportsOnConstants.USER_PRIVATE_PROFILE_URL, params);
    }

    @Override
    public void onSuccess(JSONObject obj) {
        if (obj != null) {
            if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("personal_data")) {
                if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                    JSONObject jobj = obj.optJSONObject("user");
                    image = jobj.optString("user_image");
                    user_profile_rating = jobj.optString("user_rating");
                    name = jobj.optString("user_name");
                    user_about = jobj.optString("user_about");
                    user_location = jobj.optString("user_location");
                    user_age = jobj.optString("user_age");

                    // Store in SportsOnDataHolder for fragments
                    SportsOnDataHolder.getInstance().setAbout_me(user_about);
                    SportsOnDataHolder.getInstance().setMy_location(user_location);
                    SportsOnDataHolder.getInstance().setMy_age(user_age);
                    SportsOnDataHolder.getInstance().setUserRating(user_profile_rating);

                    // Debug logging
                    System.out.println("API Response Debug - Name: " + name);
                    System.out.println("API Response Debug - Image: " + image);
                    System.out.println("API Response Debug - About: " + user_about);
                    System.out.println("API Response Debug - Location: " + user_location);
                    System.out.println("API Response Debug - Age: " + user_age);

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

                    // Image List
                    JSONArray iarr = obj.optJSONArray("images");
                    ArrayList<String> imageList = new ArrayList<>();
                    imageList.clear();
                    if (iarr.length() > 0) {
                        for (int k = 0; k < iarr.length(); k++) {
                            JSONObject img_obj = iarr.optJSONObject(k);
                            String img_name = img_obj.optString("event_image");
                            imageList.add(img_name);
                        }
                    }
                    SportsOnDataHolder.getInstance().setImages_list(imageList);

                    // Upcoming Events
                    JSONArray farr = obj.optJSONArray("events");
                    ArrayList<EventListModel> MyEventsList = new ArrayList<>();
                    MyEventsList.clear();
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
                            MyEventsList.add(model);
                        }
                    }
                    SportsOnDataHolder.getInstance().setEventsList(MyEventsList);

                    // Friends
                    JSONArray friendarr = obj.optJSONArray("friends");
                    ArrayList<ProfileFriendsModel> FriendsList = new ArrayList<>();
                    FriendsList.clear();
                    if (friendarr.length() > 0) {
                        for (int n = 0; n < friendarr.length(); n++) {
                            JSONObject friends_obj = friendarr.optJSONObject(n);
                            ProfileFriendsModel model = new ProfileFriendsModel();
                            model.setId(friends_obj.optString("user_id"));
                            model.setName(friends_obj.optString("user_name"));
                            model.setImage(friends_obj.optString("user_image"));
                            model.setRequest_active(friends_obj.optString("request_active"));
                            FriendsList.add(model);
                        }
                    }
                    SportsOnDataHolder.getInstance().setFriendsList(FriendsList);
                }
                SportsOnDataHolder.getInstance().setUserRating(user_profile_rating);
                SportsOnDataHolder.getInstance().setAbout_me(user_about);
                // Currently, I haven't found why the last character of user_location is \n,
                // which can make the location not display correct on the UI.
                // Therefore, i must do below step to replace any unexpected character.
                user_location = user_location.replaceAll("(\\r|\\n|\\t)", "");
                SportsOnDataHolder.getInstance().setMy_location(user_location);
                SportsOnDataHolder.getInstance().setMy_age(user_age);

                this.initialiseTabHost();
                if (sis != null) {
                    mTabHost.setCurrentTabByTag(sis.getString("tab"));
                }
                this.intialiseViewPager();
                SetDataToProfileView();

                // Refresh fragments to show updated data
                refreshFragments();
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
                            ReviewAdapter r_adapter = new ReviewAdapter(user_profile_ctx, rating_user_list);
                            r_adapter.notifyDataSetChanged();
                            LinearLayoutManager layoutManager = new LinearLayoutManager(user_profile_ctx);
                            layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
                            reviews_list.setLayoutManager(layoutManager);
                            reviews_list.setHasFixedSize(true);
                            reviews_list.setAdapter(r_adapter);
                        } else {
                            skill_rating.setRating(0);
                            sportmanship_rating.setRating(0);
                            reliablity_rating.setRating(0);
                            Toast.makeText(user_profile_ctx, "No rating data for this user.", Toast.LENGTH_SHORT)
                                    .show();
                        }
                    } else {
                        // No rating for this users.
                        skill_rating.setRating(0);
                        sportmanship_rating.setRating(0);
                        reliablity_rating.setRating(0);
                        Toast.makeText(user_profile_ctx, "No rating data for this user.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }

    @Override
    public void onError(Object error) {
    }

    private void SetDataToProfileView() {
        // Make the first letter to be Capital.
        if (name != null && name.length() >= 2) {
            name = name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
        } else {
            name = "User"; // Default name if null or empty
        }
        set_name.setText(name);

        // Debug logging
        System.out.println("Profile Debug - Name: " + name);
        System.out.println("Profile Debug - Image: " + image);
        System.out.println("Profile Debug - About: " + user_about);
        System.out.println("Profile Debug - Location: " + user_location);
        System.out.println("Profile Debug - Age: " + user_age);

        // Load profile image - handle base64 and URL images
        if (image != null && !image.isEmpty() && !image.equals("default_pic.jpeg")) {
            // Check if it's a base64 data URI
            if (image.startsWith("data:image")) {
                System.out.println("Profile Debug - Loading base64 image (length: " + image.length() + ")");
                try {
                    // Extract base64 data after the comma
                    String base64Data = image.substring(image.indexOf(',') + 1);
                    byte[] decodedString = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT);
                    android.graphics.Bitmap decodedBitmap = android.graphics.BitmapFactory
                            .decodeByteArray(decodedString, 0, decodedString.length);
                    if (decodedBitmap != null) {
                        user_banner_image.setImageBitmap(decodedBitmap);
                        System.out.println("Profile Debug - Base64 image loaded successfully");
                    } else {
                        System.out.println("Profile Debug - Failed to decode base64 image");
                        user_banner_image.setImageResource(R.mipmap.user_placeholder);
                    }
                } catch (Exception e) {
                    System.out.println("Profile Debug - Error decoding base64: " + e.getMessage());
                    user_banner_image.setImageResource(R.mipmap.user_placeholder);
                }
            } else {
                // For uploaded images, use the correct URL path
                String imageUrl = SportsOnConstants.BASE_IMAGE_URL_ORIGINAL + image;
                System.out.println("Profile Debug - Loading image from: " + imageUrl);
                aquery.id(user_banner_image).image(imageUrl, true, true, 0, 0,
                        new BitmapAjaxCallback() {
                            @Override
                            public void callback(String url, ImageView iv, Bitmap bm, AjaxStatus status) {
                                if (bm != null) {
                                    iv.setImageBitmap(bm);
                                    System.out.println("Profile Debug - Image loaded successfully");
                                } else {
                                    System.out
                                            .println("Profile Debug - Image load failed, status: " + status.getCode());
                                    iv.setImageResource(R.mipmap.user_placeholder);
                                }
                                // applyBlur();
                            }
                        });
            }
        } else {
            // For default image or no image, use default profile image
            System.out.println("Profile Debug - Using default image");
            aquery.id(user_banner_image).image(R.mipmap.user_placeholder);
        }
    }

    private void refreshFragments() {
        // Refresh the AboutMe fragment to show updated data
        try {
            // Get the current fragment and refresh it
            Fragment currentFragment = getSupportFragmentManager()
                    .findFragmentByTag("android:switcher:" + R.id.pager + ":0");
            if (currentFragment instanceof AboutMe) {
                ((AboutMe) currentFragment).onActivityCreated(null);
            }
        } catch (Exception e) {
            System.out.println("Error refreshing fragments: " + e.getMessage());
        }
    }

    public void showPhotosDetailImageFragment(String image) {
        Log.d(TAG, "showPhotosDetailImageFragment image is : " + image);
        // Create fragment and give it an argument for the selected article
        // Handle Table environment
        // TODO: fix
        // FragmentManager fm = getSupportFragmentManager();
        // MyPhotosDetailImageFragment detailImage = new MyPhotosDetailImageFragment();
        // Bundle args_tablet = new Bundle();
        // args_tablet.putString(String.valueOf(Constants.ARG_IMAGE_URL), image);
        // detailImage.setArguments(args_tablet);
        // detailImage.show(fm, "fragment_detail_image");
    }

    private void getRatingData() {
        Map<String, String> params = new HashMap<>();
        params.put("user_id", uid);
        SportsOnDataHolder.getInstance().setRequest_id("get_other_user_rating");
        request = new ApiCaller(this, user_profile_ctx);
        request.PostDataToServer(SportsOnConstants.GET_OTHER_USERS_RATING, params);
    }

    public void openRatingWindow() {
        LayoutInflater layoutInflater = (LayoutInflater) getBaseContext().getSystemService(LAYOUT_INFLATER_SERVICE);
        View popupView = layoutInflater.inflate(R.layout.rating_window, new LinearLayout(user_profile_ctx));
        popupWindow = new PopupWindow(popupView, ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);

        popupView.findViewById(R.id.cancel_popup).setOnClickListener(this);
        popupWindow.setFocusable(true);

        skill_rating = (RatingBar) popupView.findViewById(R.id.skill_rating);

        sportmanship_rating = (RatingBar) popupView.findViewById(R.id.sportmanship_rating);

        reliablity_rating = (RatingBar) popupView.findViewById(R.id.reliablity_rating);

        skill_rating.setEnabled(false);
        sportmanship_rating.setEnabled(false);
        reliablity_rating.setEnabled(false);

        TextView set_name = (TextView) popupView.findViewById(R.id.set_user_name);
        set_name.setText(name);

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
}
