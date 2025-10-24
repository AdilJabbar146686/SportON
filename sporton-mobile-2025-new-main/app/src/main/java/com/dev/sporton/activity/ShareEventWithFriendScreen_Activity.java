package com.dev.sporton.activity;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.androidquery.AQuery;
import com.dev.sporton.R;
import com.dev.sporton.checkinternet.ConnectionDetector;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.model.InviteFriendsModel;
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
import de.hdodenhof.circleimageview.CircleImageView;

public class ShareEventWithFriendScreen_Activity extends AppCompatActivity
        implements ApiResponseFetcher, View.OnClickListener {
    private static final String TAG = ShareEventWithFriendScreen_Activity.class.getSimpleName();
    Context ctx = ShareEventWithFriendScreen_Activity.this;
    // Login Preferences
    SharedPreferences LoginPref;
    private String user_id;

    // Check Network
    ConnectionDetector cd;

    // NetWork Request Class
    ApiCaller request;

    private ArrayList<String> list = new ArrayList<>();

    private ListView friends_list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_share_event_with_friend_screen);
        SetLayoutReferences();
    }

    private void SetLayoutReferences() {
        // Network Class Object
        request = new ApiCaller(this, ctx);

        // Internet Class Object
        cd = new ConnectionDetector(getApplicationContext());

        // Getting Shared Preferences
        LoginPref = ctx.getSharedPreferences("LoginPref", 0);
        user_id = LoginPref.getString("USER_ID", "");

        friends_list = (ListView) findViewById(R.id.friends_list);
        findViewById(R.id.okay).setOnClickListener(this);

        // Sending Request to Fetch Friends From SportON Server
        if (cd.isConnectingToInternet()) {
            GetFriendList();
        } else {
            Toast.makeText(ctx, "No Internet!", Toast.LENGTH_SHORT).show();
        }
    }

    private void GetFriendList() {
        Map<String, String> params = new HashMap<>();
        params.put("user_id", user_id);
        SportsOnDataHolder.getInstance().setRequest_id("get_friends");
        request.PostDataToServer(SportsOnConstants.GET_FRIEND_LIST, params);
    }

    @Override
    public void onSuccess(JSONObject obj) {
        if (obj != null) {
            if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("get_friends")) {
                if (obj.optString("responseCode").equals("1")) {
                    JSONArray fri_arr = obj.optJSONArray("friends");
                    if (fri_arr.length() > 0) {
                        ArrayList<InviteFriendsModel> Friend_List = new ArrayList<>();
                        for (int h = 0; h < fri_arr.length(); h++) {
                            JSONObject fr_obj = fri_arr.optJSONObject(h);

                            // No need to show the event create's information:
                            if (SportsOnDataHolder.getInstance().getShare_event_create_id() != null) {
                                String create_id = SportsOnDataHolder.getInstance().getShare_event_create_id();
                                if (create_id.equalsIgnoreCase(fr_obj.optString("user_id"))) {
                                    continue;
                                }
                            }

                            InviteFriendsModel fr_model = new InviteFriendsModel();
                            fr_model.setId(fr_obj.optString("user_id"));
                            fr_model.setName(fr_obj.optString("user_name"));
                            fr_model.setImage(fr_obj.optString("user_image"));
                            Friend_List.add(fr_model);

                            // Setting Adapter in ListView
                            FriendListAdapter adapter = new FriendListAdapter(ctx, Friend_List);
                            adapter.notifyDataSetChanged();
                            friends_list.setAdapter(adapter);
                        }
                    } else {
                        finish();
                        Toast.makeText(ctx, "You have no friends", Toast.LENGTH_SHORT).show();
                    }
                }
            } else if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("send_invite_share")) {
                finish();
                Toast.makeText(ctx, "Event Successfully shared!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onError(Object error) {
    }

    // Adapter Class
    public class FriendListAdapter extends BaseAdapter {
        Context context;
        private ArrayList<InviteFriendsModel> data;
        AQuery aquery;

        public FriendListAdapter(Context ctx, ArrayList<InviteFriendsModel> list) {
            this.context = ctx;
            this.data = list;
            aquery = new AQuery(context);
        }

        @Override
        public int getCount() {
            return data.size();
        }

        @Override
        public Object getItem(int position) {
            return data.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(final int position, View convertView, ViewGroup parent) {
            Holder holder;
            View row = convertView;
            if (row == null) {
                LayoutInflater inflater = ((Activity) context).getLayoutInflater();
                row = inflater.inflate(R.layout.friend_inflator, parent, false);
                holder = new Holder();
                holder.checks = (CheckBox) row.findViewById(R.id.check_box);
                holder.name = (TextView) row.findViewById(R.id.name);
                holder.image = (CircleImageView) row.findViewById(R.id.image);
                holder.checks.setChecked(data.get(position).isSelected());
                holder.checks.setTag(position);
            } else {
                holder = (Holder) row.getTag();
            }
            if (holder != null) {
                InviteFriendsModel obj = data.get(position);
                if (holder.name != null && obj.getName() != null) {
                    holder.name.setText(obj.getName());
                }
                aquery.id(holder.image).image(SportsOnConstants.BASE_IMAGE_URL + obj.getImage());

                holder.checks.setChecked(data.get(position).isSelected());
                holder.checks.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        if (buttonView.isChecked()) {
                            String uid = data.get(position).getId();
                            list.add(uid);

                        } else {
                            String uid = data.get(position).getId();
                            list.remove(uid);

                        }
                    }
                });
            }

            return row;
        }

        class Holder {
            TextView name;
            CircleImageView image;
            CheckBox checks;
        }
    }

    // OnClick Of share Button

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.okay) {
            if (list.size() > 0) {
                String fid = TextUtils.join(",", list);
                ShareWithFriends(fid);
            } else {
                Toast.makeText(ctx, "Please select friends!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Sharing
    private void ShareWithFriends(String id) {
        Map<String, String> params = new HashMap<>();
        params.put("user_id", user_id);
        params.put("event_id", SportsOnDataHolder.getInstance().getEvent_id());
        params.put("friends_ids", id);
        // kevin add current time to test.
        params.put("request_time", getCurrentDateAndTime());
        SportsOnDataHolder.getInstance().setRequest_id("send_invite_share");
        request.PostDataToServer(SportsOnConstants.SHARE_EVENT_WITH_FRIENDS, params);

    }

    private String getCurrentDateAndTime() {
        Calendar myCalendar = Calendar.getInstance();
        String myFormat = "yyyy-MM-dd HH:mm:ss"; // In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.ENGLISH);
        String currentTime = sdf.format(myCalendar.getTime());
        return currentTime;
    }
}
