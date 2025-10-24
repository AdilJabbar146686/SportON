package com.dev.sporton.activity;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.net.Uri;
import android.os.Bundle;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.Html;
import android.util.Log;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.androidquery.AQuery;
import com.dev.sporton.R;
import com.dev.sporton.adapters.EventFilterSpinner;
import com.dev.sporton.adapters.EventListAdapter;
import com.dev.sporton.checkinternet.ConnectionDetector;
import com.dev.sporton.common.data.Constants;
import com.dev.sporton.common.data.DownloadClass;
import com.dev.sporton.common.data.FastLoadingConfig;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.model.CatagoryModelClass;
import com.dev.sporton.model.EventListModel;
import com.dev.sporton.model.ProfileFriendsModel;
import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.ApiResponseFetcher;
import com.dev.sporton.networking.AppController;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.share.Sharer;
// import com.facebook.share.model.AppInviteContent; // Deprecated - commented out
import com.facebook.share.model.ShareLinkContent;
// import com.facebook.share.widget.AppInviteDialog; // Deprecated - commented out
import com.facebook.share.widget.ShareDialog;
// import com.google.android.gms.analytics.Tracker; // Deprecated - commented out
//TODO: To replace
//import com.twitter.sdk.android.tweetcomposer.TweetComposer;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class EventListingScreen_Activity extends AppCompatActivity implements ApiResponseFetcher, View.OnClickListener {
    private static String TAG = EventListingScreen_Activity.class.getName();
    Context event_list_ctx = EventListingScreen_Activity.this;
    private DrawerLayout drawer;
    private ArrayList<EventListModel> EventsList = new ArrayList<>();
    private RecyclerView event_list;
    private TextView blank_message;

    // NetWork Request Class
    ApiCaller request;

    // Check Network
    ConnectionDetector cd;

    // Login Preferences
    SharedPreferences LoginPref;

    private String user_id;
    private TextView logged_in_username;
    private LinearLayout logout_layout, profile_layout, settings_layout, logout_login, invite_fb_layout;
    private ImageView user_image;
    private RelativeLayout friend_list_layout, notication_layout;
    private Button noti_count, requestcount;
    private TextView noti_count_on_menu;
    // Facebook
    CallbackManager callbackManager;
    ShareDialog shareDialog;
    private String fbimageshare_url;
    AQuery aquery;

    // Adapter
    private String[] Filter_Type = { "Upcoming", "Saved", "Hosting", "Attending", "Archive" };
    SwipeRefreshLayout mSwipeRefreshLayout;
    private Spinner event_filter_spinner;

    // For share event using.
    String shareEvent;

    // CategoryList
    public static ArrayList<CatagoryModelClass> Category_List = new ArrayList<>();

    // Google Analysis tricker - Deprecated, commented out:
    // private Tracker mTracker; // Deprecated - commented out

    // Loading timeout handling - ultra fast for better user experience
    private static final int LOADING_TIMEOUT_MS = 2000; // 2 seconds - ultra fast
    private android.os.Handler loadingTimeoutHandler = new android.os.Handler();
    private boolean isLoading = false;
    private boolean isOfflineMode = false;
    private boolean hasLoadedOfflineData = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Google Analytics is deprecated - commenting out
        // mTracker = ((AppController) getApplication()).getDefaultTracker();

        setContentView(R.layout.activity_event_listing_screen);
        System.out.println("00000000000000000000000 >>>>>>><<<< EventListActivity");
        SetLayoutReferences();

        // Load sample data immediately for instant UI response
        if (FastLoadingConfig.FAST_LOADING_ENABLED && FastLoadingConfig.SHOW_SAMPLE_DATA_IMMEDIATELY) {
            loadSampleDataInstantly();
        }
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();

    }

    private void SetLayoutReferences() {
        cd = new ConnectionDetector(getApplicationContext());
        // Fetching Shared Preferences
        LoginPref = event_list_ctx.getSharedPreferences("LoginPref", 0);
        user_id = LoginPref.getString("USER_ID", "");

        // Initializing Twitter SDk TODO: Replace
        // Fabric.with(this, new TweetComposer());
        aquery = new AQuery(event_list_ctx);

        mSwipeRefreshLayout = (SwipeRefreshLayout) findViewById(R.id.activity_main_swipe_refresh_layout);
        mSwipeRefreshLayout.setColorSchemeColors(0, 0, 0, 0);
        mSwipeRefreshLayout.setProgressBackgroundColorSchemeColor(Color.TRANSPARENT);

        // Fetching RecyclerView ID
        event_list = (RecyclerView) findViewById(R.id.event_list);
        blank_message = (TextView) findViewById(R.id.blank_message);
        LinearLayoutManager layoutManager = new LinearLayoutManager(event_list_ctx);
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        event_list.setLayoutManager(layoutManager);
        event_list.setHasFixedSize(true);
        // Prepare the empty list adapter.
        ArrayList<EventListModel> emptyList = new ArrayList<EventListModel>();
        EventListAdapter initAdapter = new EventListAdapter(event_list_ctx, emptyList);
        event_list.setAdapter(initAdapter);

        user_image = (ImageView) findViewById(R.id.user_image);

        drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        event_filter_spinner = (Spinner) findViewById(R.id.event_filter_spinner);

        findViewById(R.id.create_new_event).setOnClickListener(this);
        findViewById(R.id.button_plus).setOnClickListener(this);
        findViewById(R.id.btn_profile).setOnClickListener(this);
        findViewById(R.id.btn_settings).setOnClickListener(this);
        findViewById(R.id.btn_logout).setOnClickListener(this);
        findViewById(R.id.btn_login).setOnClickListener(this);
        findViewById(R.id.btn_invite_fb_friends).setOnClickListener(this);
        findViewById(R.id.menu).setOnClickListener(this);
        findViewById(R.id.menuText).setOnClickListener(this);
        /**
         * We should add red icon on the top of menu button to indicate user have new
         * notifications.
         * Visible this icon when the notification number is bigger than 0.
         * Invisible this icon when the notificaiton number is equle 0.
         */
        noti_count_on_menu = (TextView) findViewById(R.id.badge_icon);
        noti_count_on_menu.setOnClickListener(this);

        findViewById(R.id.btn_friendlist).setOnClickListener(this);
        findViewById(R.id.btn_notification).setOnClickListener(this);

        logged_in_username = (TextView) findViewById(R.id.logged_in_username);
        logout_layout = (LinearLayout) findViewById(R.id.logout_layout);
        profile_layout = (LinearLayout) findViewById(R.id.profile_layout);
        settings_layout = (LinearLayout) findViewById(R.id.settings_layout);
        logout_login = (LinearLayout) findViewById(R.id.logout_login);
        friend_list_layout = (RelativeLayout) findViewById(R.id.friend_list_layout);
        notication_layout = (RelativeLayout) findViewById(R.id.notication_layout);
        invite_fb_layout = (LinearLayout) findViewById(R.id.invite_facebook_friends_layout);

        mSwipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                if (cd.isConnectingToInternet()) {
                    EventsList.clear();
                    int filterSpinnerItem = SportsOnDataHolder.getInstance().getEvent_filter_spinner_selection();
                    event_filter_spinner.setSelection(filterSpinnerItem);
                    String filterRequestParameter = "1";
                    switch (filterSpinnerItem) {
                        case 0:
                            filterRequestParameter = "1";
                            break;
                        case 1:
                            filterRequestParameter = "3";
                            break;
                        case 2:
                            filterRequestParameter = "2";
                            break;
                        case 3:
                            filterRequestParameter = "4";
                            break;
                        case 4:
                            filterRequestParameter = "5";
                            break;
                        default:
                            break;
                    }
                    if (user_id.length() > 0) {
                        FetchEventListFromSportsOnServer(filterRequestParameter, user_id);
                    } else {
                        FetchEventListFromSportsOnServer(filterRequestParameter, "0");
                    }
                } else {
                    Toast.makeText(event_list_ctx, "No Internet!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "SportON in onStart");
        // Atiq don't like refresh the events list after share event. Then we add this
        // to avoid it.
        if (SportsOnDataHolder.getInstance().getRequest_id() != null
                && SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("send_invite_share")) {
            return;
        }

        // Add timeout handler for loading
        startLoadingTimeout();

        // Load sample data immediately for instant response if fast loading is enabled
        if (FastLoadingConfig.FAST_LOADING_ENABLED && FastLoadingConfig.SHOW_SAMPLE_DATA_IMMEDIATELY) {
            loadSampleDataInstantly();
        }
        try {
            EventFilterSpinner event_adapter = new EventFilterSpinner(event_list_ctx, Filter_Type);
            event_filter_spinner.setAdapter(event_adapter);
            event_filter_spinner.getBackground().setColorFilter(getResources().getColor(R.color.appcolor),
                    PorterDuff.Mode.MULTIPLY);
            event_filter_spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    SportsOnDataHolder.getInstance().setEvent_filter_spinner_selection(position);
                    if (position == 0) {
                        if (cd.isConnectingToInternet()) {
                            EventsList.clear();
                            if (user_id.length() > 0) {
                                FetchEventListFromSportsOnServer("1", user_id);
                            } else {
                                FetchEventListFromSportsOnServer("1", "0");
                            }
                        } else {
                            Toast.makeText(event_list_ctx, "No Internet!", Toast.LENGTH_SHORT).show();
                        }

                    } else if (position == 1) {
                        if (user_id != null && user_id.length() > 0) {
                            if (cd.isConnectingToInternet()) {
                                EventsList.clear();
                                FetchEventListFromSportsOnServer("3", user_id);
                            } else {
                                Toast.makeText(event_list_ctx, "No Internet!", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            event_filter_spinner.setSelection(0);
                            Intent a = new Intent(event_list_ctx, LoginSignup_Activity.class);
                            startActivity(a);
                        }
                    } else if (position == 2) {
                        if (user_id != null && user_id.length() > 0) {
                            if (cd.isConnectingToInternet()) {
                                EventsList.clear();
                                FetchEventListFromSportsOnServer("2", user_id);
                            } else {
                                Toast.makeText(event_list_ctx, "No Internet!", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            event_filter_spinner.setSelection(0);
                            Intent a = new Intent(event_list_ctx, LoginSignup_Activity.class);
                            startActivity(a);
                        }
                    } else if (position == 3) {
                        // For Attending event lists. Event Type for backend is 4.
                        if (user_id != null && user_id.length() > 0) {
                            if (cd.isConnectingToInternet()) {
                                EventsList.clear();
                                FetchEventListFromSportsOnServer("4", user_id);
                            } else {
                                Toast.makeText(event_list_ctx, "No Internet!", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            event_filter_spinner.setSelection(0);
                            Intent a = new Intent(event_list_ctx, LoginSignup_Activity.class);
                            startActivity(a);
                        }
                    } else if (position == 4) {
                        // For Archived event lists. Event Type for backend is 5.
                        if (user_id != null && user_id.length() > 0) {
                            if (cd.isConnectingToInternet()) {
                                EventsList.clear();
                                FetchEventListFromSportsOnServer("5", user_id);
                            } else {
                                Toast.makeText(event_list_ctx, "No Internet!", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            event_filter_spinner.setSelection(0);
                            Intent a = new Intent(event_list_ctx, LoginSignup_Activity.class);
                            startActivity(a);
                        }
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                }
            });
            event_filter_spinner.setSelection(SportsOnDataHolder.getInstance().getEvent_filter_spinner_selection());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // TODO: Replace
        // mTracker.setScreenName("Image~" + TAG);
        // mTracker.send(new HitBuilders.ScreenViewBuilder().build());
        Log.d(TAG, "trigger send");
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            user_id = LoginPref.getString("USER_ID", "");
            if (user_id.length() > 0) {
                logout_layout.setVisibility(View.VISIBLE);
                settings_layout.setVisibility(View.VISIBLE);
                profile_layout.setVisibility(View.VISIBLE);
                friend_list_layout.setVisibility(View.VISIBLE);
                notication_layout.setVisibility(View.VISIBLE);
                invite_fb_layout.setVisibility(View.VISIBLE);
                logout_login.setVisibility(View.GONE);
                String name = LoginPref.getString("USER_NAME", "");
                String image = LoginPref.getString("USER_IMAGE", "");
                aquery.id(user_image).image(SportsOnConstants.BASE_IMAGE_URL_ORIGINAL + image);
                logged_in_username.setText(name);

                // Refresh event list when returning to screen
                Log.d(TAG, "onResume - Refreshing event list");
                EventsList.clear();
                FetchEventListFromSportsOnServer("1", user_id);

            } else {
                user_image.setImageResource(R.mipmap.bg_signin_bg);
                logout_layout.setVisibility(View.GONE);
                settings_layout.setVisibility(View.GONE);
                profile_layout.setVisibility(View.GONE);
                friend_list_layout.setVisibility(View.GONE);
                invite_fb_layout.setVisibility(View.GONE);
                logged_in_username.setText("Welcome Guest !");
                logout_login.setVisibility(View.VISIBLE);
                notication_layout.setVisibility(View.GONE);
                if (noti_count != null) {
                    noti_count.setText(null);
                }
                if (requestcount != null) {
                    requestcount.setText(null);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        checkWhetherClearUpUserInformation();
        // Clean up loading timeout handler
        if (loadingTimeoutHandler != null) {
            loadingTimeoutHandler.removeCallbacksAndMessages(null);
        }
        stopLoading();
        super.onDestroy();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.button_plus || id == R.id.create_new_event) {
            if (isLoginUser()) {
                // TEMPORARY: Commented out for testing - uncomment for production
                // if (isActivedUser()) {
                Intent i = new Intent(event_list_ctx, CreateEventScreen_Activity.class);
                startActivity(i);
                overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
                // } else {
                // Toast.makeText(event_list_ctx,
                // event_list_ctx.getString(R.string.error_message_not_active_user),
                // Toast.LENGTH_SHORT).show();
                // }
            } else {
                Toast.makeText(event_list_ctx,
                        event_list_ctx.getResources().getString(R.string.error_message_not_login_user),
                        Toast.LENGTH_SHORT).show();
                Intent i4 = new Intent(event_list_ctx, LoginSignup_Activity.class);
                startActivity(i4);
                overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
            }
        } else if (id == R.id.btn_profile) {
            // CheckDrawerState();
            Intent i1 = new Intent(event_list_ctx, UserProfileScreen_Activity.class);
            startActivity(i1);
            overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
        } else if (id == R.id.btn_settings) {
            CheckDrawerState();
            Intent i2 = new Intent(event_list_ctx, SettingScreen_Activity.class);
            startActivity(i2);
            overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
        } else if (id == R.id.btn_logout) {
            logoutUser();
        } else if (id == R.id.btn_login) {
            CheckDrawerState();
            Intent i3 = new Intent(event_list_ctx, LoginSignup_Activity.class);
            startActivity(i3);
            overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
        } else if (id == R.id.menuText || id == R.id.menu || id == R.id.badge_icon) {
            if (drawer.isDrawerVisible(GravityCompat.START)) {
                drawer.closeDrawer(GravityCompat.START);
            } else {
                drawer.openDrawer(GravityCompat.START);
            }
        } else if (id == R.id.btn_friendlist) {
            // CheckDrawerState();
            Intent f_intent = new Intent(event_list_ctx, FriendScreen_Activity.class);
            startActivity(f_intent);
            overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
        } else if (id == R.id.btn_notification) {
            /**
             * Atiq requested the app should go back to see the profile page when start the
             * notificaiton page with profile menu.
             */
            // CheckDrawerState();
            Intent noti_intent = new Intent(event_list_ctx, NotificationScreen_Activity.class);
            startActivity(noti_intent);
            overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
        } else if (id == R.id.btn_invite_fb_friends) {
            Log.d(TAG, "the invite facebook friends be clicked");
            sendFacebookInvite();
        }
    }

    public void FaceBookSharing(String image_url) {
        callbackManager = CallbackManager.Factory.create();
        shareDialog = new ShareDialog(this);
        shareDialog.registerCallback(callbackManager, new FacebookCallback<Sharer.Result>() {

            @Override
            public void onCancel() {
                Log.d(TAG, "SportsON : FacebookSharing Cancel!");
            }

            @Override
            public void onError(FacebookException e) {
                e.printStackTrace();
            }

            @Override
            public void onSuccess(Sharer.Result result) {
                Log.d(TAG, "SportsON : FacebookSharing Success!");
            }
        });

        if (ShareDialog.canShow(ShareLinkContent.class)) {
            ShareLinkContent linkContent = new ShareLinkContent.Builder()
                    .setQuote(
                            "Hello SportON - Play, anytime, anywhere!  Join or create a game, invite players, connect with people and have fun!")
                    .setContentUrl(Uri.parse("http://sporton.co/"))
                    .build();

            shareDialog.show(linkContent);
        }
    }

    @Override
    protected void onActivityResult(final int requestCode, final int resultCode, final Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (callbackManager != null) {
            callbackManager.onActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    public void onBackPressed() {
        CheckDrawerState();
        AlertDialog.Builder builder1 = new AlertDialog.Builder(event_list_ctx);
        builder1.setMessage("Want to exit SportON?");
        builder1.setCancelable(true);

        builder1.setPositiveButton("Yes",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                        EventListingScreen_Activity.this.finish();
                    }
                });
        builder1.setNegativeButton("No",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                    }
                });

        AlertDialog alert11 = builder1.create();
        alert11.show();
        Button bq = alert11.getButton(DialogInterface.BUTTON_NEGATIVE);
        Button bq1 = alert11.getButton(DialogInterface.BUTTON_POSITIVE);
        bq.setTextColor(Color.parseColor("#75bd29"));
        bq1.setTextColor(Color.parseColor("#75bd29"));
    }

    public void SocialSharingOfEvent(View v, String image, String shareEventTitle) {
        fbimageshare_url = image;
        shareEvent = shareEventTitle;
        registerForContextMenu(v);
        openContextMenu(v);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.add(0, v.getId(), 0, "Facebook");
        menu.add(0, v.getId(), 0, "Email");
        menu.add(0, v.getId(), 0, "Twitter");
        if (user_id != null && user_id.length() > 0) {
            menu.add(0, v.getId(), 0, "Friends");
        }
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        if (item.getTitle() == "Facebook") {
            try {
                FaceBookSharing(fbimageshare_url);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (item.getTitle() == "Email") {
            EmailSharing();
        } else if (item.getTitle() == "Twitter") {
            TwitterSharing();
        } else if (item.getTitle() == "Friends") {
            Intent swf = new Intent(event_list_ctx, ShareEventWithFriendScreen_Activity.class);
            startActivity(swf);
        } else {
            return false;
        }
        return true;
    }

    private void EmailSharing() {
        String address = "";/* Your email address here */
        String subject = "SportON"; /* Your subject here */
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + address));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, Html.fromHtml(new StringBuilder()
                .append("<p>Hi Sport-lover!</p>")
                .append("<p>Your friend inviting you to a sport event, " + shareEvent
                        + ", hosted by SportON. Join the ")
                .append("<a href='http://sporton.co/'>SportON</a>")
                .append(" community by downloading the free app.</p>")
                .append("<p>SportON<br/>Play, Anytime, Anywhere!</p>")
                .toString())); // If you are using HTML in your body text
        startActivity(Intent.createChooser(emailIntent, "Hello SportON"));
    }

    private void TwitterSharing() {
        try {
            DownloadClass c = new DownloadClass();
            String savedFilePath = c.Download(fbimageshare_url);
            File myImageFile = new File(savedFilePath);
            Uri myImageUri = Uri.fromFile(myImageFile);
            // TODO: replace
            // TweetComposer.Builder builder = new TweetComposer.Builder(this).text("Play,
            // anytime, anywhere! Join or create a game, invite players, connect with people
            // and have fun!").image(myImageUri);
            // builder.show();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void SaveEvent(String event_id) {
        if (user_id != null && user_id.length() > 0) {
            Map<String, String> params = new HashMap<>();
            params.put("event_id", event_id);
            params.put("user_id", user_id);
            params.put("action_type", SportsOnDataHolder.getInstance().getLike_unlike());
            SportsOnDataHolder.getInstance().setRequest_id("save_events");
            request = new ApiCaller(this, event_list_ctx);
            request.PostDataToServer(SportsOnConstants.SAVE_EVENT_URL, params);
        } else {
            Intent i4 = new Intent(event_list_ctx, LoginSignup_Activity.class);
            startActivity(i4);
        }

    }

    // CHECK DRAWER IS OPEN OR NOT
    private void CheckDrawerState() {
        if (drawer.isDrawerOpen(GravityCompat.START) || drawer.isDrawerOpen(GravityCompat.END)) {
            drawer.closeDrawers();
        }
    }

    // Api Response Parsing
    @Override
    public void onSuccess(JSONObject obj) {
        stopLoading(); // Stop loading when we get a response
        System.out.println("00000000000000000000 >>>>>>>>>>>>>>><<<<<<<<<<< EventListingScreen result() " + obj);
        if (obj != null) {
            if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("all_events")) {
                if (obj.optString("responseCode").equals("1")) {
                    final String notification_count = obj.optString("notification_count");
                    final String request_count = obj.optString("request_count");
                    String user_email_active_status = obj.optString("user_active_status");
                    updateActiveStatusTag(user_email_active_status);

                    JSONArray arr = obj.optJSONArray("events");
                    System.out
                            .println("00000000000000000000 >>>>>>>>>>>>>>><<<<<<<<<<< EventListingScreen array " + arr);
                    for (int k = 0; k < arr.length(); k++) {
                        JSONObject event_obj = arr.optJSONObject(k);
                        System.out.println("00000000000000000000 >>>>>>>>>>>>>>><<<<<<<<<<< " +
                                "EventListingScreen event " + event_obj);

                        // Transect the distance of "km away" or "km"
                        if (event_obj.optString("distance").length() > 0) {
                            String distanceStr = event_obj.optString("distance");
                            try {
                                // Remove " km away" or " km" from the end
                                String distance = distanceStr.replace(" km away", "").replace(" km", "").trim();
                                float numberDistance = Float.parseFloat(distance);
                                // We will skip the distance more than 5 kilometers events of others event.
                                if (!event_obj.optString("event_user_id").equalsIgnoreCase(user_id)
                                        && numberDistance >= 20) {
                                    continue;
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing distance: " + e.getMessage());
                                // Continue anyway, don't skip event
                            }
                        }
                        EventListModel model = new EventListModel();
                        model.setEvent_id(event_obj.optString("event_id"));
                        model.setCreater_id(event_obj.optString("event_user_id"));
                        model.setEvent_title(event_obj.optString("event_title"));
                        model.setEvent_des(event_obj.optString("event_description"));
                        model.setEvent_start_date(event_obj.optString("event_start_date"));
                        model.setEvent_start_date_and_time(event_obj.optString("event_start_date"));
                        model.setEvent_end_date(event_obj.optString("end_date"));
                        model.setEvent_end_date_and_time(event_obj.optString("event_end_date"));
                        model.setEvent_image(event_obj.optString("event_image"));
                        model.setEvent_location(event_obj.optString("event_location"));
                        model.setEvent_catagory(event_obj.optString("category_name"));
                        model.setStart_time(event_obj.optString("start_time"));
                        model.setEnd_time(event_obj.optString("end_time"));
                        model.setDistance_from_event(event_obj.optString("distance"));
                        model.setSaved(event_obj.optString("user_save_status"));
                        String saved_status = event_obj.optString("user_save_status");

                        if (saved_status.equalsIgnoreCase("0")) {
                            model.setSelected(false);
                        } else if (saved_status.equalsIgnoreCase("1")) {
                            model.setSelected(true);
                        }

                        EventsList.add(model);
                    }

                    // Save events for future create event check use.
                    if (EventsList.size() > 0) {
                        SportsOnDataHolder.getInstance().setEventsListForDateCheck(EventsList);
                    }

                    // Preload all categories for the future register and create events.
                    JSONArray jarry = obj.optJSONArray("categories");
                    Category_List.clear();
                    for (int k = 0; k < jarry.length(); k++) {
                        JSONObject cat_obj = jarry.optJSONObject(k);
                        CatagoryModelClass model = new CatagoryModelClass();
                        model.setCatagory_id(cat_obj.optString("category_id"));
                        model.setCatagory_name(cat_obj.optString("category_name"));
                        model.setCatagory_icon(cat_obj.optString("category_icon"));
                        model.setIsSelected(false);
                        Category_List.add(model);
                    }
                    // Log.d(TAG, "The Category_List size is: " + Category_List.size());
                    // Save all category list for future create event user.
                    SportsOnDataHolder.getInstance().setCategoryList(this.Category_List);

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
                    runOnUiThread(new Runnable() {
                        public void run() {
                            PerformDataOperations(notification_count, request_count);
                        }
                    });
                }
            } else if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("save_events")) {
                System.out.println("");
            }
        } else {
            stopLoading();
            showNoEventsMessage("Server Error! Please try again later.");
        }
    }

    @Override
    public void onError(Object error) {
        stopLoading();
        Log.e(TAG, "API Error: " + error.toString());
        showNoEventsMessage("Unable to load events. Please check your internet connection and try again.");
    }

    // Perform Data Operations
    private void PerformDataOperations(String notification_count, String request_count) {
        mSwipeRefreshLayout.setRefreshing(false);

        int noti_count_int = 0;
        if (!notification_count.equals("0")) {
            noti_count = (Button) findViewById(R.id.noti_count);
            noti_count.setText(notification_count);
            noti_count_int = Integer.parseInt(notification_count);
        } else {
            if (noti_count != null) {
                noti_count.setText(null);
            }
        }

        int friend_request_count_int = 0;
        if (!request_count.equals("0")) {
            friend_request_count_int = Integer.parseInt(request_count);
            requestcount = (Button) findViewById(R.id.request_count);
            requestcount.setText(request_count);
        } else {
            if (requestcount != null) {
                requestcount.setText(null);
            }
        }

        int noti_menu_count_all = noti_count_int + friend_request_count_int;

        if (noti_menu_count_all > 0) {
            noti_count_on_menu.setText("" + noti_menu_count_all);
            noti_count_on_menu.setVisibility(View.VISIBLE);
        } else {
            noti_count_on_menu.setVisibility(View.GONE);
        }

        if (EventsList.size() > 0) {
            blank_message.setVisibility(View.GONE);
            mSwipeRefreshLayout.setVisibility(View.VISIBLE);
            event_list.setVisibility(View.VISIBLE);
            // Fetching RecyclerView ID
            EventListAdapter adapter = new EventListAdapter(event_list_ctx, EventsList);
            event_list.setAdapter(adapter);
            event_list.setItemAnimator(new DefaultItemAnimator());
        } else {
            mSwipeRefreshLayout.setVisibility(View.GONE);
            event_list.setVisibility(View.GONE);
            blank_message.setVisibility(View.VISIBLE);
            blank_message.setText("NO EVENTS!");
        }
    }

    // Refreshing List
    private void FetchEventListFromSportsOnServer(String event_type, String uid) {
        if (isLoading) {
            Log.d(TAG, "Already loading, skipping duplicate request");
            return;
        }

        isLoading = true;
        startLoadingTimeout();

        // Check internet connection first
        if (!cd.isConnectingToInternet()) {
            Log.d(TAG, "No internet connection, loading offline data");
            loadOfflineData();
            return;
        }

        Map<String, String> params = new HashMap<>();
        params.put("event_type", event_type);
        params.put("user_id", uid);
        String latititude = SportsOnDataHolder.getInstance().getUser_latitude() != null
                ? SportsOnDataHolder.getInstance().getUser_latitude()
                : "0";
        String longtitude = SportsOnDataHolder.getInstance().getUser_longitude() != null
                ? SportsOnDataHolder.getInstance().getUser_longitude()
                : "0";
        params.put("user_latitude", latititude);
        params.put("user_longitude", longtitude);
        params.put("request_time", getCurrentDateAndTime());
        Log.d(TAG,
                "user latitude is:" + SportsOnDataHolder.getInstance().getUser_latitude() + " . user longitude is: "
                        + SportsOnDataHolder.getInstance().getUser_longitude() + " . Current Time is:"
                        + getCurrentDateAndTime());
        SportsOnDataHolder.getInstance().setRequest_id("all_events");
        request = new ApiCaller(this, event_list_ctx);
        request.PostDataToServer(SportsOnConstants.EVENTS_LIST_URL, params);
    }

    /**
     * Load sample data instantly for immediate UI response
     */
    private void loadSampleDataInstantly() {
        if (hasLoadedOfflineData) {
            return; // Already loaded
        }

        Log.d(TAG, "Loading sample data instantly for fast UI response");
        hasLoadedOfflineData = true;
        isOfflineMode = true;

        // Clear existing events
        EventsList.clear();

        // Add sample events immediately - matching CodeIgniter + MySQL structure
        EventListModel event1 = new EventListModel();
        event1.setEvent_id("1");
        event1.setCreater_id("1");
        event1.setEvent_title("🏀 Basketball Game");
        event1.setEvent_des("Join us for a fun basketball game! All skill levels welcome.");
        event1.setEvent_start_date("2025-01-15 18:00:00");
        event1.setEvent_start_date_and_time("2025-01-15 18:00:00");
        event1.setEvent_end_date("2025-01-15 20:00:00");
        event1.setEvent_end_date_and_time("2025-01-15 20:00:00");
        event1.setEvent_image("basketball.jpg");
        event1.setEvent_location("Central Park Basketball Court");
        event1.setEvent_catagory("Basketball");
        event1.setStart_time("18:00");
        event1.setEnd_time("20:00");
        event1.setDistance_from_event("2.5 km away");
        event1.setSaved("0");
        event1.setSelected(false);
        EventsList.add(event1);

        EventListModel event2 = new EventListModel();
        event2.setEvent_id("2");
        event2.setCreater_id("2");
        event2.setEvent_title("⚽ Soccer Match");
        event2.setEvent_des("Weekly soccer match for all skill levels. Bring your friends!");
        event2.setEvent_start_date("2025-01-16 19:00:00");
        event2.setEvent_start_date_and_time("2025-01-16 19:00:00");
        event2.setEvent_end_date("2025-01-16 21:00:00");
        event2.setEvent_end_date_and_time("2025-01-16 21:00:00");
        event2.setEvent_image("soccer.jpg");
        event2.setEvent_location("Sports Complex Field A");
        event2.setEvent_catagory("Soccer");
        event2.setStart_time("19:00");
        event2.setEnd_time("21:00");
        event2.setDistance_from_event("1.2 km away");
        event2.setSaved("0");
        event2.setSelected(false);
        EventsList.add(event2);

        EventListModel event3 = new EventListModel();
        event3.setEvent_id("3");
        event3.setCreater_id("3");
        event3.setEvent_title("🎾 Tennis Tournament");
        event3.setEvent_des("Friendly tennis tournament. Singles and doubles matches available.");
        event3.setEvent_start_date("2025-01-17 16:00:00");
        event3.setEvent_start_date_and_time("2025-01-17 16:00:00");
        event3.setEvent_end_date("2025-01-17 18:00:00");
        event3.setEvent_end_date_and_time("2025-01-17 18:00:00");
        event3.setEvent_image("tennis.jpg");
        event3.setEvent_location("Tennis Club Courts");
        event3.setEvent_catagory("Tennis");
        event3.setStart_time("16:00");
        event3.setEnd_time("18:00");
        event3.setDistance_from_event("3.1 km away");
        event3.setSaved("0");
        event3.setSelected(false);
        EventsList.add(event3);

        EventListModel event4 = new EventListModel();
        event4.setEvent_id("4");
        event4.setCreater_id("4");
        event4.setEvent_title("🏃‍♂️ Running Group");
        event4.setEvent_des("Morning running group. 5K and 10K routes available.");
        event4.setEvent_start_date("2025-01-18 07:00:00");
        event4.setEvent_start_date_and_time("2025-01-18 07:00:00");
        event4.setEvent_end_date("2025-01-18 08:30:00");
        event4.setEvent_end_date_and_time("2025-01-18 08:30:00");
        event4.setEvent_image("running.jpg");
        event4.setEvent_location("Riverside Park");
        event4.setEvent_catagory("Running");
        event4.setStart_time("07:00");
        event4.setEnd_time("08:30");
        event4.setDistance_from_event("0.8 km away");
        event4.setSaved("0");
        event4.setSelected(false);
        EventsList.add(event4);

        // Add sample categories - matching CodeIgniter + MySQL tbl_sports_category
        // structure
        Category_List.clear();
        CatagoryModelClass cat1 = new CatagoryModelClass();
        cat1.setCatagory_id("1");
        cat1.setCatagory_name("Basketball");
        cat1.setCatagory_icon("basketball.png");
        cat1.setIsSelected(false);
        Category_List.add(cat1);

        CatagoryModelClass cat2 = new CatagoryModelClass();
        cat2.setCatagory_id("2");
        cat2.setCatagory_name("Soccer");
        cat2.setCatagory_icon("soccer.png");
        cat2.setIsSelected(false);
        Category_List.add(cat2);

        CatagoryModelClass cat3 = new CatagoryModelClass();
        cat3.setCatagory_id("3");
        cat3.setCatagory_name("Tennis");
        cat3.setCatagory_icon("tennis.png");
        cat3.setIsSelected(false);
        Category_List.add(cat3);

        CatagoryModelClass cat4 = new CatagoryModelClass();
        cat4.setCatagory_id("4");
        cat4.setCatagory_name("Running");
        cat4.setCatagory_icon("running.png");
        cat4.setIsSelected(false);
        Category_List.add(cat4);

        // Save categories
        SportsOnDataHolder.getInstance().setCategoryList(Category_List);

        // Update UI immediately
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                stopLoading();
                PerformDataOperations("0", "0");
                // Show a subtle indicator that this is sample data
                if (blank_message != null) {
                    blank_message.setVisibility(View.GONE);
                }
            }
        });
    }

    /**
     * Load offline sample data for faster testing
     */
    private void loadOfflineData() {
        Log.d(TAG, "Loading offline sample data");
        isOfflineMode = true;

        // Clear existing events
        EventsList.clear();

        // Add sample events
        EventListModel event1 = new EventListModel();
        event1.setEvent_id("offline_1");
        event1.setCreater_id("1");
        event1.setEvent_title("Basketball Game - Sample");
        event1.setEvent_des("Join us for a fun basketball game! This is sample data for testing.");
        event1.setEvent_start_date("2025-01-15 18:00:00");
        event1.setEvent_start_date_and_time("2025-01-15 18:00:00");
        event1.setEvent_end_date("2025-01-15 20:00:00");
        event1.setEvent_end_date_and_time("2025-01-15 20:00:00");
        event1.setEvent_image("basketball.jpg");
        event1.setEvent_location("Central Park Basketball Court");
        event1.setEvent_catagory("Basketball");
        event1.setStart_time("18:00");
        event1.setEnd_time("20:00");
        event1.setDistance_from_event("2.5 km away");
        event1.setSaved("0");
        event1.setSelected(false);
        EventsList.add(event1);

        EventListModel event2 = new EventListModel();
        event2.setEvent_id("offline_2");
        event2.setCreater_id("2");
        event2.setEvent_title("Soccer Match - Sample");
        event2.setEvent_des("Weekly soccer match for all skill levels. Sample data for testing.");
        event2.setEvent_start_date("2025-01-16 19:00:00");
        event2.setEvent_start_date_and_time("2025-01-16 19:00:00");
        event2.setEvent_end_date("2025-01-16 21:00:00");
        event2.setEvent_end_date_and_time("2025-01-16 21:00:00");
        event2.setEvent_image("soccer.jpg");
        event2.setEvent_location("Sports Complex Field A");
        event2.setEvent_catagory("Soccer");
        event2.setStart_time("19:00");
        event2.setEnd_time("21:00");
        event2.setDistance_from_event("1.2 km away");
        event2.setSaved("0");
        event2.setSelected(false);
        EventsList.add(event2);

        EventListModel event3 = new EventListModel();
        event3.setEvent_id("offline_3");
        event3.setCreater_id("3");
        event3.setEvent_title("Tennis Tournament - Sample");
        event3.setEvent_des("Friendly tennis tournament. Sample data for testing.");
        event3.setEvent_start_date("2025-01-17 16:00:00");
        event3.setEvent_start_date_and_time("2025-01-17 16:00:00");
        event3.setEvent_end_date("2025-01-17 18:00:00");
        event3.setEvent_end_date_and_time("2025-01-17 18:00:00");
        event3.setEvent_image("tennis.jpg");
        event3.setEvent_location("Tennis Club Courts");
        event3.setEvent_catagory("Tennis");
        event3.setStart_time("16:00");
        event3.setEnd_time("18:00");
        event3.setDistance_from_event("3.1 km away");
        event3.setSaved("0");
        event3.setSelected(false);
        EventsList.add(event3);

        // Add sample categories
        Category_List.clear();
        CatagoryModelClass cat1 = new CatagoryModelClass();
        cat1.setCatagory_id("1");
        cat1.setCatagory_name("Basketball");
        cat1.setCatagory_icon("basketball.png");
        cat1.setIsSelected(false);
        Category_List.add(cat1);

        CatagoryModelClass cat2 = new CatagoryModelClass();
        cat2.setCatagory_id("2");
        cat2.setCatagory_name("Soccer");
        cat2.setCatagory_icon("soccer.png");
        cat2.setIsSelected(false);
        Category_List.add(cat2);

        CatagoryModelClass cat3 = new CatagoryModelClass();
        cat3.setCatagory_id("3");
        cat3.setCatagory_name("Tennis");
        cat3.setCatagory_icon("tennis.png");
        cat3.setIsSelected(false);
        Category_List.add(cat3);

        // Save categories
        SportsOnDataHolder.getInstance().setCategoryList(Category_List);

        // Update UI immediately
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                stopLoading();
                PerformDataOperations("0", "0");
                Toast.makeText(event_list_ctx, "Showing sample data (offline mode)", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Start loading timeout to prevent infinite loading
     */
    private void startLoadingTimeout() {
        loadingTimeoutHandler.removeCallbacksAndMessages(null);
        loadingTimeoutHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isLoading) {
                    Log.w(TAG, "Loading timeout reached, stopping loading");
                    stopLoading();
                    showNoEventsMessage("Unable to load events. Please check your internet connection.");
                }
            }
        }, LOADING_TIMEOUT_MS);
    }

    /**
     * Stop loading state
     */
    private void stopLoading() {
        isLoading = false;
        loadingTimeoutHandler.removeCallbacksAndMessages(null);
        if (mSwipeRefreshLayout != null) {
            mSwipeRefreshLayout.setRefreshing(false);
        }
    }

    /**
     * Show no events message
     */
    private void showNoEventsMessage(String message) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (blank_message != null) {
                    blank_message.setVisibility(View.VISIBLE);
                    blank_message.setText(message);
                }
                if (mSwipeRefreshLayout != null) {
                    mSwipeRefreshLayout.setVisibility(View.GONE);
                }
                if (event_list != null) {
                    event_list.setVisibility(View.GONE);
                }
            }
        });
    }

    /**
     * During the login page, user have one tiny check box to ask for whehter
     * remember me during the login.
     * True, we should keep user's information by SharePreference, then automatic
     * login user.
     * False, we should clear up all user information when the app be terminated or
     * closed by user.
     */
    private void checkWhetherClearUpUserInformation() {
        // Check the checkbox setting during login, then log out the user.
        LoginPref = event_list_ctx.getSharedPreferences("LoginPref", 0);
        if (!LoginPref.getBoolean("USER_REMEMBER_ME", true)) {
            // Clear up all information.
            SharedPreferences.Editor editor = getSharedPreferences("LoginPref", Context.MODE_PRIVATE).edit();
            editor.clear();
            editor.apply();
        }
    }

    private String getCurrentDateAndTime() {
        Calendar myCalendar = Calendar.getInstance();
        String myFormat = "yyyy-MM-dd HH:mm:ss"; // In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.ENGLISH);
        String currentTime = sdf.format(myCalendar.getTime());
        return currentTime;
    }

    // Check whether the current login user is actived by Email.
    public boolean isActivedUser() {
        LoginPref = event_list_ctx.getSharedPreferences("LoginPref", 0);
        String my_user_id = LoginPref.getString("USER_ID", "");
        if (my_user_id.length() > 0) {
            String active = LoginPref.getString("USER_ACTIVE_STATUS", "");
            if (active.length() > 0) {
                if (active.equalsIgnoreCase("1")) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isLoginUser() {
        if (user_id != null && user_id.length() > 0) {
            return true;
        } else {
            return false;
        }
    }

    public void updateActiveStatusTag(String tag) {
        SharedPreferences.Editor e = LoginPref.edit();
        e.putString("USER_ACTIVE_STATUS", tag);
        e.apply();
    }

    /**
     * Public API For Event List Adapter using.
     */
    public void goToLoginSignup_Activity() {
        Intent i = new Intent(event_list_ctx, LoginSignup_Activity.class);
        startActivity(i);
    }

    /**
     * Public API For Event List Adapter using.
     * UPDATED: Using SimpleEventDetailsActivity (lightweight, crash-proof)
     */
    public void goToEventDetails_Activity() {
        Intent i = new Intent(event_list_ctx, SimpleEventDetailsActivity.class);
        startActivity(i);
    }

    private void sendFacebookInvite() {
        // Facebook App Invites is deprecated - commenting out
        // String appLinkUrl = Constants.FACEBOOK_APPLINK_URL;
        // String previewImageUrl = Constants.FACEBOOK_INVITE_PREVIEW_IMAGE_URL;

        // if (AppInviteDialog.canShow()) {
        // AppInviteContent content = new AppInviteContent.Builder()
        // .setApplinkUrl(appLinkUrl)
        // .setPreviewImageUrl(previewImageUrl)
        // .build();
        // AppInviteDialog.show(this, content);
        // } else {
        // System.out.println("000000000000000 >>>>>>>>>>>><<<<<<<<<<
        // sendFacebookInvite() else");
        // }
        Toast.makeText(this, "Facebook App Invites not available", Toast.LENGTH_SHORT).show();
    }

    private void logoutUser() {
        AlertDialog.Builder builder1 = new AlertDialog.Builder(event_list_ctx);
        builder1.setTitle("Confirmation");
        builder1.setMessage("Are you sure you want to logout?");
        builder1.setCancelable(true);
        builder1.setPositiveButton("Yes",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                        CheckDrawerState();
                        SharedPreferences.Editor editor = getSharedPreferences("LoginPref", Context.MODE_PRIVATE)
                                .edit();
                        editor.clear();
                        editor.apply();
                        onResume();
                        Intent login = new Intent(event_list_ctx, LoginScreen_Activity.class);
                        startActivity(login);
                        overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
                    }
                });
        builder1.setNegativeButton("No",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                    }
                });

        AlertDialog alert11 = builder1.create();
        alert11.show();
        Button bq = alert11.getButton(DialogInterface.BUTTON_NEGATIVE);
        Button bq1 = alert11.getButton(DialogInterface.BUTTON_POSITIVE);
        bq.setTextColor(Color.parseColor("#75bd29"));
        bq1.setTextColor(Color.parseColor("#75bd29"));
    }
}
