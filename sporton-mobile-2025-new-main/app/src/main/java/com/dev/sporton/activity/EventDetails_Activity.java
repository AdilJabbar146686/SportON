package com.dev.sporton.activity;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;
import androidx.appcompat.app.AppCompatActivity;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TabHost;
import android.widget.TabWidget;
import android.widget.TextView;
import android.widget.Toast;

import com.androidquery.AQuery;
import com.bumptech.glide.Glide;
import com.cocosw.bottomsheet.BottomSheet;
import com.dev.sporton.R;
import com.dev.sporton.adapters.SportsOnPagerAdapter;
import com.dev.sporton.checkinternet.ConnectionDetector;
import com.dev.sporton.common.data.Constants;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.custom.views.HackyViewPager;
import com.dev.sporton.fragments.event_details.EventDetailsFragment;
import com.dev.sporton.fragments.event_details.EventMessagesFragment;
import com.dev.sporton.model.AttendingModel;
import com.dev.sporton.model.MessageModel;
import com.dev.sporton.model.WaitingModel;
import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.ApiResponseFetcher;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.share.Sharer;
import com.facebook.share.model.ShareLinkContent;
import com.facebook.share.widget.ShareDialog;
import com.melnykov.fab.FloatingActionButton;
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

public class EventDetails_Activity extends AppCompatActivity implements ApiResponseFetcher, View.OnClickListener,
        TabHost.OnTabChangeListener, ViewPager.OnPageChangeListener {
    private static final String TAG = EventDetails_Activity.class.getSimpleName();
    Context event_detail_ctx = EventDetails_Activity.this;
    ApiCaller request;
    private TextView set_event_name, set_event_catagory, title_text;
    private ImageView banner_image;
    private String event_image, event_title, category, event_id, event_description, event_owner_user_id;

    private HackyViewPager pager;
    SportsOnPagerAdapter adapter;
    private TabHost mTabHost;
    Bundle sis;

    // Login Preferences
    SharedPreferences LoginPref;
    // Facebook
    CallbackManager callbackManager;
    ShareDialog shareDialog;
    // Check Network
    ConnectionDetector cd;

    private Button join_event, share_event;
    private FloatingActionButton edit_event;
    private LinearLayout cancelLayout, joinAndShareLayout;

    private int totalPlayers = 0;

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
        setContentView(R.layout.activity_event_details);
        cd = new ConnectionDetector(getApplicationContext());
        sis = savedInstanceState;

        SetLayoutReferences();
    }

    private void SetLayoutReferences() {
        LoginPref = event_detail_ctx.getSharedPreferences("LoginPref", 0);
        // Initializing Twitter SDk
        // Fabric.with(this, new TweetComposer());
        set_event_name = (TextView) findViewById(R.id.set_event_name);
        title_text = (TextView) findViewById(R.id.title_text);
        title_text.setOnClickListener(this);
        set_event_catagory = (TextView) findViewById(R.id.set_event_catagory);
        banner_image = (ImageView) findViewById(R.id.banner_image);
        share_event = (Button) findViewById(R.id.share_event);
        findViewById(R.id.share_event).setOnClickListener(this);
        join_event = (Button) findViewById(R.id.join_event);
        join_event.setOnClickListener(this);

        edit_event = (FloatingActionButton) findViewById(R.id.edit_event);
        edit_event.setOnClickListener(this);

        joinAndShareLayout = (LinearLayout) findViewById(R.id.join_and_share);

        findViewById(R.id.back).setOnClickListener(this);
        SportsOnDataHolder.getInstance().setAttending_status("");

        if (cd.isConnectingToInternet()) {
            GetEventDetails();
        } else {
            Toast.makeText(event_detail_ctx, "No Internet!", Toast.LENGTH_SHORT).show();
        }

    }

    protected void onSaveInstanceState(Bundle outState) {
        if (mTabHost != null) {
            outState.putString("tab", mTabHost.getCurrentTabTag());
        }
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        LoginPref = event_detail_ctx.getSharedPreferences("LoginPref", 0);

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1) {
            if (resultCode == Activity.RESULT_OK) {
                if (cd.isConnectingToInternet()) {
                    GetEventDetails();
                } else {
                    Toast.makeText(event_detail_ctx, "No Internet!", Toast.LENGTH_SHORT).show();
                }
            }
            if (resultCode == Activity.RESULT_CANCELED) {
                // Write your code if there's no result
            }
        }
    }// onActivityResult

    private void intialiseViewPager() {
        List<Fragment> fragments = new Vector<>();
        fragments.add(Fragment.instantiate(this, EventDetailsFragment.class.getName()));
        fragments.add(Fragment.instantiate(this, EventMessagesFragment.class.getName()));
        this.adapter = new SportsOnPagerAdapter(super.getSupportFragmentManager(), fragments);
        this.pager = findViewById(R.id.pager);
        this.pager.setAdapter(this.adapter);
        this.pager.addOnPageChangeListener(this);

    }

    private void initialiseTabHost() {
        mTabHost = findViewById(android.R.id.tabhost);
        mTabHost.setup();
        EventDetails_Activity.AddTab(this, this.mTabHost,
                this.mTabHost.newTabSpec("Tab1").setIndicator("Event Details"));
        EventDetails_Activity.AddTab(this, this.mTabHost, this.mTabHost.newTabSpec("Tab2").setIndicator("Messages"));
        mTabHost.setOnTabChangedListener(this);
        TabWidget widget = mTabHost.getTabWidget();
        widget.setShowDividers(0);
        for (int i = 0; i < widget.getChildCount(); i++) {
            View v = widget.getChildAt(i);
            TextView tv = (TextView) v.findViewById(android.R.id.title);
            tv.setAllCaps(true);
            tv.setTextSize(Constants.TABHOST_TITLE_SIZE);
            v.setBackgroundResource(R.drawable.tab_bg);
        }
    }

    private static void AddTab(EventDetails_Activity activity, TabHost tabHost, TabHost.TabSpec tabSpec) {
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

    public void CancelEvent() {
        Map<String, String> params = new HashMap<>();

        params.put("event_id", SportsOnDataHolder.getInstance().getEvent_id());
        if (getpreferences() != null && getpreferences().length() > 0) {
            params.put("user_id", getpreferences());
        } else {
            params.put("user_id", "0");
        }
        SportsOnDataHolder.getInstance().setRequest_id("event_cancel");
        request = new ApiCaller(this, event_detail_ctx);
        request.PostDataToServer(SportsOnConstants.EVENTS_CANCEL_URL, params);
    }

    private void GetEventDetails() {
        Map<String, String> params = new HashMap<>();
        params.put("event_id", SportsOnDataHolder.getInstance().getEvent_id());
        if (getpreferences() != null && getpreferences().length() > 0) {
            params.put("user_id", getpreferences());
        } else {
            params.put("user_id", "0");
        }
        SportsOnDataHolder.getInstance().setRequest_id("event_deatils");
        request = new ApiCaller(this, event_detail_ctx);
        request.PostDataToServer(SportsOnConstants.EVENTS_DETAILS_URL, params);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.share_event) {
            // ShareEvent();
            new BottomSheet.Builder(this).sheet(R.menu.sharing_list).listener(new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    int whichId = which;
                    if (whichId == R.id.share_on_fb) {
                        if (event_image.length() > 0) {
                            ShareOnFaceBook(event_image);
                        } else {
                            System.out.println("error");
                        }
                    } else if (whichId == R.id.share_on_email) {
                        if (event_image.length() > 0) {
                            ShareOnEmail(event_image);
                        } else {
                            System.out.println("error");
                        }
                    } else if (whichId == R.id.share_on_twitter) {
                        // TODO: Replace
                        // TwitterSharing();
                    } else if (whichId == R.id.share_with_friends) {
                        if (getpreferences() != null && getpreferences().length() > 0) {
                            // Keep the event id for the future share to filter out the owner of the shared
                            // event.
                            SportsOnDataHolder.getInstance().setShare_event_create_id(event_owner_user_id);
                            Intent swf = new Intent(event_detail_ctx, ShareEventWithFriendScreen_Activity.class);
                            startActivity(swf);
                        } else {
                            Intent i4 = new Intent(event_detail_ctx, LoginSignup_Activity.class);
                            startActivity(i4);
                        }
                    }
                }
            }).show();
        } else if (id == R.id.join_event) {
            // ShareEvent();
            new BottomSheet.Builder(this).sheet(R.menu.attending_list).listener(new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    int whichId = which;
                    if (whichId == R.id.attending) {
                        if (getpreferences() != null && getpreferences().length() > 0) {
                            if (isGenderCorrect()) {
                                boolean haveFreePosition = false;
                                // Loop the waiting list to check whether the attending list have poisition.
                                for (int i = 0; i < SportsOnDataHolder.getInstance().getAttend_user_list()
                                        .size(); i++) {
                                    if (SportsOnDataHolder.getInstance().getAttend_user_list().get(i).getName()
                                            .equalsIgnoreCase("User")) {
                                        haveFreePosition = true;
                                        break;
                                    }
                                }
                                if (haveFreePosition) {
                                    SendRquestToJoin(getpreferences(), event_id, "1");
                                } else {
                                    Toast.makeText(getApplicationContext(),
                                            "The attending users are match the max number.",
                                            Toast.LENGTH_LONG).show();
                                }
                            } else {
                                Log.d(TAG, "The gender is not matching for this event!");
                            }
                        } else {
                            Intent i4 = new Intent(event_detail_ctx, LoginSignup_Activity.class);
                            startActivity(i4);
                        }
                    } else if (whichId == R.id.waiting) {
                        if (getpreferences() != null && getpreferences().length() > 0) {
                            if (isGenderCorrect()) {
                                SendRquestToJoin(getpreferences(), event_id, "2");
                            } else {
                                Log.d(TAG, "The gender is not matching for this event!");
                            }
                        } else {
                            Intent i4 = new Intent(event_detail_ctx, LoginSignup_Activity.class);
                            startActivity(i4);
                        }
                    } else if (whichId == R.id.not_attending) {
                        if (getpreferences() != null && getpreferences().length() > 0) {
                            SendRquestToJoin(getpreferences(), event_id, "3");
                        } else {
                            Intent i4 = new Intent(event_detail_ctx, LoginSignup_Activity.class);
                            startActivity(i4);
                        }
                    }
                }
            }).show();
        } else if (id == R.id.back || id == R.id.title_text) {
            finish();
        }
    }

    @Override
    public void onSuccess(JSONObject obj) {
        if (obj != null) {
            Log.d(TAG, "onSuccess called with response: " + obj.toString());
            if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("event_deatils")) {
                Log.d(TAG, "Processing event_deatils request");
                if (obj.optString("responseCode").equals("1")) {
                    Log.d(TAG, "ResponseCode is 1 - SUCCESS");
                    JSONObject detail_obj = obj.optJSONObject("event");
                    if (detail_obj == null) {
                        Log.e(TAG, "ERROR: event object is NULL in response!");
                        Toast.makeText(event_detail_ctx, "Event data not found", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Log.d(TAG, "Event object received: " + detail_obj.toString());
                    // returning array issues
                    event_id = detail_obj.optString("event_id");
                    event_owner_user_id = detail_obj.optString("event_user_id");
                    event_image = detail_obj.optString("event_image");
                    event_title = detail_obj.optString("event_title");
                    category = detail_obj.optString("category_name");
                    double lati = detail_obj.optDouble("latitude");
                    double longi = detail_obj.optDouble("longitude");
                    event_description = detail_obj.optString("event_description");
                    totalPlayers = detail_obj.optInt("event_players");
                    String event_location = detail_obj.optString("event_location");
                    String event_price = detail_obj.optString("event_price");
                    String captain_id = detail_obj.optString("captain_id");
                    String event_user_status = detail_obj.optString("event_user_status");
                    int event_gender = detail_obj.optInt("event_gender");
                    String event_privacy = detail_obj.optString("event_privacy");

                    SportsOnDataHolder.getInstance().setAttending_status(event_user_status);

                    String event_start_date = detail_obj.optString("event_start_date_original") + " to "
                            + detail_obj.optString("event_end_date_original");
                    String user_image = detail_obj.optString("user_image");
                    String user_name = detail_obj.optString("user_name");
                    String weather = detail_obj.optString("temperature") + " \u00B0" + "C, "
                            + detail_obj.optString("forecast");

                    if (event_user_status.equals("attending")) {
                        join_event.setText("ATTENDING");
                    } else if (event_user_status.equals("maybe")) {
                        join_event.setText("MayBe");
                    }

                    SportsOnDataHolder.getInstance().setEvent_name(event_title);
                    SportsOnDataHolder.getInstance().setDescription(event_description);
                    SportsOnDataHolder.getInstance().setCaptain_id(captain_id);
                    SportsOnDataHolder.getInstance().setLocation(event_location);
                    SportsOnDataHolder.getInstance().setPrice(event_price);
                    SportsOnDataHolder.getInstance().setLatitude(lati);
                    SportsOnDataHolder.getInstance().setLongitude(longi);
                    SportsOnDataHolder.getInstance().setEvent_captain_name(user_name);
                    SportsOnDataHolder.getInstance().setEvent_image(event_image);
                    SportsOnDataHolder.getInstance().setEvent_captain_image(user_image);
                    SportsOnDataHolder.getInstance().setDate(event_start_date);
                    SportsOnDataHolder.getInstance()
                            .setEvent_start_date(detail_obj.optString("event_start_date_original"));
                    SportsOnDataHolder.getInstance().setEvent_end_date(detail_obj.optString("event_end_date_original"));
                    SportsOnDataHolder.getInstance()
                            .setEvent_rating_date(detail_obj.optString("event_rating_date_original"));
                    SportsOnDataHolder.getInstance().setPlace_weather(weather);
                    SportsOnDataHolder.getInstance().setEvent_total_players(totalPlayers);
                    SportsOnDataHolder.getInstance().setEvent_prices(event_price);
                    SportsOnDataHolder.getInstance().setEvent_gender(event_gender);
                    SportsOnDataHolder.getInstance().setEvent_category(category);
                    SportsOnDataHolder.getInstance().setEvent_category_id(detail_obj.optString("event_category_id"));
                    SportsOnDataHolder.getInstance().setEvent_privacy(event_privacy);

                    JSONArray jarr = obj.optJSONArray("attending");
                    ArrayList<AttendingModel> attend_list = new ArrayList<>();
                    attend_list.clear();
                    if (jarr.length() > 0) {
                        for (int k = 0; k < jarr.length(); k++) {
                            AttendingModel model = new AttendingModel();
                            JSONObject jobj = jarr.optJSONObject(k);
                            model.setId(jobj.optString("user_id"));
                            model.setName(jobj.optString("user_name"));
                            model.setImage(jobj.optString("user_image"));
                            attend_list.add(model);
                        }
                    }
                    SportsOnDataHolder.getInstance().setAttend_user_list(attend_list);

                    JSONArray warr = obj.optJSONArray("maybe");
                    ArrayList<WaitingModel> waiting_list = new ArrayList<>();
                    waiting_list.clear();
                    if (warr.length() > 0) {

                        for (int j = 0; j < warr.length(); j++) {
                            WaitingModel model = new WaitingModel();
                            JSONObject wobj = warr.optJSONObject(j);
                            model.setId(wobj.optString("user_id"));
                            model.setName(wobj.optString("user_name"));
                            model.setImage(wobj.optString("user_image"));
                            waiting_list.add(model);
                        }
                    }
                    SportsOnDataHolder.getInstance().setWaiting_user_list(waiting_list);

                    JSONArray marr = obj.optJSONArray("messages");
                    ArrayList<MessageModel> message_list = new ArrayList<>();
                    message_list.clear();
                    if (marr.length() > 0) {
                        for (int j = 0; j < marr.length(); j++) {
                            MessageModel model = new MessageModel();
                            JSONObject mobj = marr.optJSONObject(j);
                            model.setEvent_name(mobj.optString("user_name"));
                            model.setEvent_image(mobj.optString("user_image"));
                            model.setEvent_message(mobj.optString("message"));
                            model.setMessage_date_and_time(mobj.optString("event_message_create_user_time"));
                            message_list.add(model);
                        }
                    }
                    SportsOnDataHolder.getInstance().setEvent_messages_list(message_list);
                    // SetdataToView();
                    /**
                     * We should check whether this event is host by the login user before init
                     * tabs.
                     * After that, the create user can send message directly after create event.
                     */
                    String currentUser = getpreferences();
                    if (!TextUtils.isEmpty(currentUser) && !TextUtils.isEmpty(event_owner_user_id)
                            && currentUser.equalsIgnoreCase(event_owner_user_id)) {
                        // Yes, the user owned this event. Of courese The user is attending this events.
                        SportsOnDataHolder.getInstance().setAttending_status("attending");
                    }
                    if (mTabHost == null) {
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
                    Log.d(TAG, "Calling SetdataToView() now...");
                    SetdataToView();
                    Log.d(TAG, "SetdataToView() completed!");
                } else {
                    Log.e(TAG, "ResponseCode is NOT 1: " + obj.optString("responseCode"));
                    Log.e(TAG, "Message: " + obj.optString("message"));
                    Toast.makeText(event_detail_ctx, "Error: " + obj.optString("message"), Toast.LENGTH_LONG).show();
                }
            } else if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("join_request")) {
                if (obj.optString("responseCode").equals("1")) {
                    String type = obj.optString("request_type");
                    if (type.equals("1")) {
                        join_event.setText("ATTEND");
                        // Update the tag of statue.
                        SportsOnDataHolder.getInstance().setAttending_status("attending");
                        // Notify the message fragemnt do the correct thing.
                        ((EventMessagesFragment) this.adapter.getItem(1)).set_data();
                        addCurrentUserToAttendingList();
                        // Update the Waiting List view part.
                        removeCurrentUserFromWaitingList();
                    } else if (type.equals("2")) {
                        join_event.setText("MayBe");
                        // Update the tag of statue.
                        SportsOnDataHolder.getInstance().setAttending_status("");
                        // Notify the message fragemnt do the correct thing.
                        ((EventMessagesFragment) this.adapter.getItem(1)).set_data();
                        // Update the attending list UI.
                        removeCurrentUserToAttendingList();
                        // Update the maybe list UI.
                        addCurrentUserToMaybeList();
                    } else if (type.equals("3")) {
                        join_event.setText("No");
                        SportsOnDataHolder.getInstance().setAttending_status("");
                        this.finish();
                    }
                }
            } else if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("event_cancel")) {
                if (obj.optString("responseCode").equals("1")) {
                    this.finish();
                }
            }

        } else {
            Log.e(TAG, "onSuccess called with NULL object!");
            Toast.makeText(event_detail_ctx, "Server Error - No response!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onError(Object error) {
        Log.e(TAG, "onError called: " + (error != null ? error.toString() : "NULL"));
        Toast.makeText(event_detail_ctx, "Network Error: " + error, Toast.LENGTH_LONG).show();
    }

    private void SetdataToView() {
        try {
            if (set_event_name != null && event_title != null) {
                set_event_name.setText(event_title);
            }
            if (title_text != null && event_title != null) {
                title_text.setText(event_title);
            }
            if (set_event_catagory != null && category != null) {
                set_event_catagory.setText(category);
            }

            // Load event image
            if (banner_image != null && event_image != null && !event_image.isEmpty()) {
                try {
                    Glide.with(getApplicationContext())
                            .load(SportsOnConstants.BASE_IMAGE_URL + event_image)
                            .into(banner_image);
                } catch (Exception e) {
                    Log.e(TAG, "Error loading image: " + e.getMessage());
                }
            }

            // kevin add to check whether this activity is opened from Notification page.
            if (getIntent().getExtras() != null) {
                int type = getIntent().getExtras().getInt(Constants.BUNDLE_KEY_EVENT_DETAILS_TYPE);
                if (type == Constants.EVENT_DETAILS_TYPE_MESSAGES) {
                    if (mTabHost != null) {
                        mTabHost.setCurrentTab(1);
                    }
                }
            }

            String currentUser = getpreferences();
            if (!TextUtils.isEmpty(currentUser) && !TextUtils.isEmpty(event_owner_user_id)
                    && currentUser.equalsIgnoreCase(event_owner_user_id)) {
                if (edit_event != null)
                    edit_event.setVisibility(View.VISIBLE);
                if (joinAndShareLayout != null)
                    joinAndShareLayout.setVisibility(View.GONE);
            } else {
                if (edit_event != null)
                    edit_event.setVisibility(View.GONE);
                if (joinAndShareLayout != null)
                    joinAndShareLayout.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in SetdataToView: " + e.getMessage(), e);
            Toast.makeText(event_detail_ctx, "Error displaying event details: " + e.getMessage(), Toast.LENGTH_LONG)
                    .show();
        }
    }

    private String getpreferences() {
        LoginPref = event_detail_ctx.getSharedPreferences("LoginPref", 0);
        return LoginPref.getString("USER_ID", "");
    }

    // EVENT:- Join, Attending, Maybe, Not
    private void SendRquestToJoin(String uid, String eventid, String request_type) {
        Map<String, String> params = new HashMap<>();
        params.put("user_id", uid);
        params.put("event_id", eventid);
        params.put("request_type", request_type);
        params.put("request_time", getCurrentDateAndTime());
        SportsOnDataHolder.getInstance().setRequest_id("join_request");
        request = new ApiCaller(this, event_detail_ctx);
        request.PostDataToServer(SportsOnConstants.EVENT_JOIN_STATUS_URL, params);
    }

    // Share Event On Facebook
    public void ShareOnFaceBook(String image_url) {
        image_url = SportsOnConstants.BASE_IMAGE_URL + image_url;
        callbackManager = CallbackManager.Factory.create();
        shareDialog = new ShareDialog(this);
        shareDialog.registerCallback(callbackManager, new FacebookCallback<Sharer.Result>() {

            @Override
            public void onCancel() {
                System.out.println("Cancel");
            }

            @Override
            public void onError(FacebookException e) {
                e.printStackTrace();
            }

            @Override
            public void onSuccess(Sharer.Result result) {
                System.out.println("Success");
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

    private void ShareOnEmail(String image_url) {
        String address = "";/* Your email address here */
        String subject = "SportON"; /* Your subject here */
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + address));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, Html.fromHtml(new StringBuilder()
                .append("<b>Hi Sport-lover!</b>")
                .append("<p>Your friend has inviting you to a sport event, " + event_title
                        + ", hosted by SportON. Join the ")
                .append("<a href='http://sporton.co/'> SportON</a>")
                .append(" community by downloading the free app.</p>")
                .append("<p>SportON<br/>Play, Anytime, Anywhere!</p>")
                .toString())); // If you are using HTML in your body text
        startActivity(Intent.createChooser(emailIntent, "Hello SportON"));
    }

    // TODO: to replace
    // // Share Event On Twitter
    // private void TwitterSharing(){
    // try {
    // DownloadClass c = new DownloadClass();
    // String
    // savedFilePath=c.Download(SportsOnConstants.BASE_IMAGE_URL+event_image);
    // File myImageFile = new File(savedFilePath);
    // Uri myImageUri = Uri.fromFile(myImageFile);
    // TweetComposer.Builder builder = new TweetComposer.Builder(this).text("SportON
    // " +
    // "Play, anytime, anywhere! Join or create a game, invite players, connect with
    // people and have fun!").image(myImageUri);
    // builder.show();
    // }catch(Exception e){
    // e.printStackTrace();
    // }
    // }

    /**
     * Atiq required: The current login user's information(name and image) should
     * immediately
     * be added to the attending list when the user pressed attending button.
     */
    private void addCurrentUserToAttendingList() {
        /**
         * Automatic add the current user to attending list
         */
        ArrayList<AttendingModel> attend_list = new ArrayList<>();
        attend_list.clear();
        attend_list = SportsOnDataHolder.getInstance().getAttend_user_list();
        // 1 Retrieve the current login user's information
        LoginPref = event_detail_ctx.getSharedPreferences("LoginPref", 0);
        String userId = LoginPref.getString("USER_ID", "");
        String name = LoginPref.getString("USER_NAME", "");
        String image = LoginPref.getString("USER_IMAGE", "");
        // Loop check wether the user already in the attending list.
        for (int i = 0; i < attend_list.size(); i++) {
            if (attend_list.get(i).getName().equalsIgnoreCase(name)) {
                return;
            }
        }
        // 2 Prepare new data
        AttendingModel currentUsermodel = new AttendingModel();
        currentUsermodel.setId(userId);
        currentUsermodel.setName(name);
        currentUsermodel.setImage(image);
        for (int i = 0; i < attend_list.size(); i++) {
            if (attend_list.get(i).getName().equalsIgnoreCase("User")) {
                attend_list.set(i, currentUsermodel);
                break;
            }
        }
        // 3 Add to list
        SportsOnDataHolder.getInstance().setAttend_user_list(attend_list);
        // 4 Update the fragment
        ((EventDetailsFragment) this.adapter.getItem(0)).updateAtteingList();
    }

    /**
     * Atiq required: The current login user's information(name and image) should
     * immediately
     * be removed to the attending list when the user pressed "Maybe" button.
     */
    private void removeCurrentUserToAttendingList() {
        // 1 Retrieve the current login user's information
        LoginPref = event_detail_ctx.getSharedPreferences("LoginPref", 0);
        String name = LoginPref.getString("USER_NAME", "");
        ArrayList<AttendingModel> attend_list = new ArrayList<>();
        attend_list.clear();
        attend_list = SportsOnDataHolder.getInstance().getAttend_user_list();

        // Creaete default user.
        AttendingModel emptyUser = new AttendingModel();
        emptyUser.setName("User");
        emptyUser.setImage("default_attending_pics.png");
        for (int i = 0; i < attend_list.size(); i++) {
            if (attend_list.get(i).getName().equalsIgnoreCase(name)) {
                attend_list.set(i, emptyUser);
                break;
            }
        }
        // 3 Add to list
        SportsOnDataHolder.getInstance().setAttend_user_list(attend_list);
        // 4 Update the fragment
        ((EventDetailsFragment) this.adapter.getItem(0)).updateAtteingList();
    }

    /**
     * Atiq required: The current login user's information(name and image) should
     * immediately
     * be added to the attending list when the user pressed attending button.
     */
    private void addCurrentUserToMaybeList() {
        /**
         * Automatic add the current user to attending list
         */
        ArrayList<WaitingModel> waitingList = new ArrayList<>();
        waitingList.clear();
        waitingList = SportsOnDataHolder.getInstance().getWaiting_user_list();
        // 1 Retrieve the current login user's information
        LoginPref = event_detail_ctx.getSharedPreferences("LoginPref", 0);
        String userId = LoginPref.getString("USER_ID", "");
        String name = LoginPref.getString("USER_NAME", "");
        String image = LoginPref.getString("USER_IMAGE", "");

        // 2 Prepare new data
        WaitingModel currentUsermodel = new WaitingModel();
        currentUsermodel.setId(userId);
        currentUsermodel.setName(name);
        currentUsermodel.setImage(image);
        boolean alreadyInWaiting = false;
        if (waitingList.size() > 0) {
            for (int i = 0; i < waitingList.size(); i++) {
                if (waitingList.get(i).getName().equalsIgnoreCase(name)) {
                    alreadyInWaiting = true;
                    break;
                }
            }
        }
        if (!alreadyInWaiting) {
            waitingList.add(currentUsermodel);
        }
        // 3 Add to list
        SportsOnDataHolder.getInstance().setWaiting_user_list(waitingList);
        // 4 Update the fragment
        ((EventDetailsFragment) this.adapter.getItem(0)).updateWaitingList();
    }

    private void removeCurrentUserFromWaitingList() {
        // 1 Retrieve the current login user's information
        LoginPref = event_detail_ctx.getSharedPreferences("LoginPref", 0);
        String userId = LoginPref.getString("USER_ID", "");
        String name = LoginPref.getString("USER_NAME", "");
        String image = LoginPref.getString("USER_IMAGE", "");
        ArrayList<WaitingModel> waitingList = new ArrayList<>();
        waitingList.clear();
        waitingList = SportsOnDataHolder.getInstance().getWaiting_user_list();

        // Creaete default user.
        AttendingModel emptyUser = new AttendingModel();
        emptyUser.setName("User");
        emptyUser.setImage("default_attending_pics.png");
        for (int i = 0; i < waitingList.size(); i++) {
            if (waitingList.get(i).getName().equalsIgnoreCase(name)) {
                waitingList.remove(i);
                break;
            }
        }
        // 3 Add to list
        SportsOnDataHolder.getInstance().setWaiting_user_list(waitingList);
        // 4 Update the fragment
        ((EventDetailsFragment) this.adapter.getItem(0)).updateWaitingList();
    }

    private String getCurrentDateAndTime() {
        Calendar myCalendar = Calendar.getInstance();
        String myFormat = "yyyy-MM-dd HH:mm:ss"; // In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.ENGLISH);
        String currentTime = sdf.format(myCalendar.getTime());
        Log.d(TAG, "kevin the currentDateAndTime is: " + currentTime);
        return currentTime;
    }

    private Boolean isGenderCorrect() {
        int gender = SportsOnDataHolder.getInstance().getEvent_gender();
        if (gender == 3) {
            return true;
        }
        String userGenderString = LoginPref.getString("USER_SEX", "");
        int userGender = Integer.parseInt(userGenderString);
        if (gender == userGender) {
            return true;
        } else {

            String genderTag = "Male";
            if (gender == 1) {
                genderTag = "Girls";
            } else if (gender == 2) {
                genderTag = "Men's";
            }
            Toast.makeText(event_detail_ctx, "Sorry! " + genderTag + " event only.",
                    Toast.LENGTH_SHORT).show();
            return false;
        }
    }
}