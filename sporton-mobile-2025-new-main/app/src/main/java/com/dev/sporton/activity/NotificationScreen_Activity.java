package com.dev.sporton.activity;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.View;
import android.widget.TextView;

import com.dev.sporton.R;
import com.dev.sporton.adapters.NotificationAdapter;
import com.dev.sporton.checkinternet.ConnectionDetector;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.model.NotificationModel;
import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.ApiResponseFetcher;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class NotificationScreen_Activity extends AppCompatActivity implements ApiResponseFetcher, View.OnClickListener {
    private static final String TAG = NotificationScreen_Activity.class.getSimpleName();
    Context notification_list_ctx = NotificationScreen_Activity.this;
    private RecyclerView notification_list;
    TextView noData;

    // Login Preferences
    SharedPreferences LoginPref;

    // NetWork Request Class
    ApiCaller request;

    // Check Network
    ConnectionDetector cd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_screen);
        SetLayoutReferences();
    }

    private void SetLayoutReferences() {
        cd = new ConnectionDetector(getApplicationContext());
        // Fetching Shared Preferences
        LoginPref = notification_list_ctx.getSharedPreferences("LoginPref", 0);
        String user_id = LoginPref.getString("USER_ID", "");

        // Fetching RecyclerView ID
        notification_list = (RecyclerView) findViewById(R.id.notification_list);
        noData = (TextView) findViewById(R.id.noData);

        findViewById(R.id.back).setOnClickListener(this);
        findViewById(R.id.toolbarTitle).setOnClickListener(this);

        getNotifications(user_id);
    }

    @Override
    public void onSuccess(JSONObject obj) {
        if (obj != null) {
            if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                JSONArray noti_array = obj.optJSONArray("notifications");
                if (noti_array != null && noti_array.length() > 0) {

                    ArrayList<NotificationModel> list = new ArrayList<>();
                    for (int i = 0; i < noti_array.length(); i++) {
                        JSONObject noti_object = noti_array.optJSONObject(i);
                        NotificationModel model = new NotificationModel();
                        model.setNotification_type(noti_object.optString("notification_type"));
                        model.setNotification_message(noti_object.optString("notification_message"));
                        model.setUser_image(noti_object.optString("user_image"));
                        model.setNotificationState(noti_object.optString("notification_read_status"));
                        if (checkWhetherTheNotificationTypeIsRelatedWithEvent(model.getNotification_type())) {
                            model.setEvent_id(noti_object.optString("notification_type_id"));
                            model.setEvent_caption_id(noti_object.optString("notification_send_by_id"));
                            model.setEvent_caption_name(noti_object.optString("user_name"));
                        }
                        list.add(model);
                    }
                    setNotificationData(list);

                    notification_list.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
                    noData.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    notification_list.setVisibility(View.GONE);
                }
            }
        }

    }

    @Override
    public void onError(Object error) {
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.back || id == R.id.toolbarTitle) {
            finish();
            overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
        }
    }

    // Fetch Notifications
    private void getNotifications(String id) {
        Map<String, String> params = new HashMap<>();
        params.put("user_id", id);
        // kevin add notification request time
        params.put("request_time", getCurrentDateAndTime());
        request = new ApiCaller(this, notification_list_ctx);
        request.PostDataToServer(SportsOnConstants.NOTIFICATIONS, params);
    }

    // Notification Adapter Class

    // Set Data
    private void setNotificationData(ArrayList<NotificationModel> notificationlist) {
        notification_list.setHasFixedSize(true);
        final LinearLayoutManager layoutManager = new LinearLayoutManager(notification_list_ctx);
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        notification_list.setLayoutManager(layoutManager);
        NotificationAdapter adapter = new NotificationAdapter(notification_list_ctx, notificationlist);
        notification_list.setAdapter(adapter);
        notification_list.setItemAnimator(new DefaultItemAnimator());
    }

    private boolean checkWhetherTheNotificationTypeIsRelatedWithEvent(String type) {
        if (type.equalsIgnoreCase("event_invite") || type.equalsIgnoreCase("event_attend")
                || type.equalsIgnoreCase("event_message") || type.equalsIgnoreCase("event_sharing")
                || type.equalsIgnoreCase("event_rating")) {
            return true;
        }
        return false;
    }

    private String getCurrentDateAndTime() {
        Calendar myCalendar = Calendar.getInstance();
        String myFormat = "yyyy-MM-dd HH:mm:ss"; // In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.ENGLISH);
        String currentTime = sdf.format(myCalendar.getTime());
        return currentTime;
    }
}
