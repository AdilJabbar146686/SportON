package com.dev.sporton.activity;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.androidquery.AQuery;
import com.dev.sporton.R;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.model.FriendsModel;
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

public class FriendScreen_Activity extends AppCompatActivity implements ApiResponseFetcher, View.OnClickListener {
    Context friends_ctx = FriendScreen_Activity.this;
    // Login Preferences
    SharedPreferences LoginPref;
    ApiCaller request;
    private ListView recieved_request_list;
    private TextView error_message;
    private ArrayList<FriendsModel> received_request_list;
    private ReceivedRequestAdapter adapter;
    int pos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_friend_screen);
        SetLayoutReferences();
    }

    private void SetLayoutReferences() {
        LoginPref = friends_ctx.getSharedPreferences("LoginPref", 0);
        String user_id = LoginPref.getString("USER_ID", "");
        findViewById(R.id.back).setOnClickListener(this);
        findViewById(R.id.toolbarTextView).setOnClickListener(this);

        recieved_request_list = (ListView) findViewById(R.id.recieved_request_list);
        error_message = (TextView) findViewById(R.id.error_message);

        getfriendlist(user_id);
    }

    // Get Friendlist from server
    private void getfriendlist(String uid) {
        Map<String, String> params = new HashMap<>();
        params.put("user_id", uid);
        SportsOnDataHolder.getInstance().setRequest_id("friendslist");
        request = new ApiCaller(this, friends_ctx);
        request.PostDataToServer(SportsOnConstants.FRIEND_LIST_URL, params);
    }

    @Override
    public void onSuccess(JSONObject obj) {
        if (obj != null) {
            if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("friendslist")) {
                if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                    // List Of Received Request
                    JSONArray received_request_array = obj.optJSONArray("friend_requests");
                    if (received_request_array.length() > 0) {
                        received_request_list = new ArrayList<>();
                        for (int k = 0; k < received_request_array.length(); k++) {
                            JSONObject received_request_obj = received_request_array.optJSONObject(k);
                            FriendsModel received_request_model = new FriendsModel();
                            received_request_model.setId(received_request_obj.optString("user_id"));
                            received_request_model.setName(received_request_obj.optString("user_name"));
                            received_request_model.setImage(received_request_obj.optString("user_image"));
                            received_request_list.add(received_request_model);
                        }
                        adapter = new ReceivedRequestAdapter(friends_ctx, received_request_list);
                        adapter.notifyDataSetChanged();
                        recieved_request_list.setAdapter(adapter);
                    } else {
                        recieved_request_list.setVisibility(View.GONE);
                        error_message.setVisibility(View.VISIBLE);
                    }
                }
            } else if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("accept_reject")) {
                if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                    received_request_list.remove(pos);
                    adapter.notifyDataSetChanged();
                } else if (obj.optString("responseCode").equalsIgnoreCase("0")) {
                    Toast.makeText(friends_ctx, obj.optString("message"), Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            Toast.makeText(friends_ctx, "Server Error!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onError(Object error) {
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.back || id == R.id.toolbarTextView) {
            finish();
            overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
        }
    }

    // Adapter Class
    private class ReceivedRequestAdapter extends BaseAdapter {
        Context context;
        private ArrayList<FriendsModel> list;
        AQuery aquery;

        public ReceivedRequestAdapter(Context ctx, ArrayList<FriendsModel> data) {
            this.context = ctx;
            this.list = data;
            aquery = new AQuery(context);
        }

        @Override
        public int getCount() {
            return list.size();
        }

        @Override
        public Object getItem(int position) {
            return list.get(position);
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
                row = inflater.inflate(R.layout.received_request_inflator, parent, false);
                holder = new Holder();
                holder.name = (TextView) row.findViewById(R.id.name);
                holder.image = (ImageView) row.findViewById(R.id.image);
                holder.cancel_request = (Button) row.findViewById(R.id.cancel_request);
                holder.accept_request = (Button) row.findViewById(R.id.accept_request);
                row.setTag(holder);

            } else {
                holder = (Holder) row.getTag();
            }

            try {
                final FriendsModel model = list.get(position);
                holder.name.setText(model.getName());
                aquery.id(holder.image).image(SportsOnConstants.BASE_IMAGE_URL + model.getImage(), true, true, 0,
                        R.drawable.no_image_default);

                holder.cancel_request.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        accept_reject(model.getId(), "3");
                        pos = position;
                    }
                });

                holder.accept_request.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        accept_reject(model.getId(), "1");
                        pos = position;
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
            return row;
        }
    }

    class Holder {
        TextView name;
        ImageView image;
        Button accept_request, cancel_request;
    }

    // Accept/Reject friend request

    private void accept_reject(String friendid, String request_type) {
        Map<String, String> params = new HashMap<>();
        String user_id = LoginPref.getString("USER_ID", "");
        params.put("user_id", user_id);
        params.put("friend_id", friendid);
        params.put("request_type", request_type);
        // kevin add current time to test.
        params.put("request_time", getCurrentDateAndTime());
        SportsOnDataHolder.getInstance().setRequest_id("accept_reject");
        request = new ApiCaller(this, friends_ctx);
        request.PostDataToServer(SportsOnConstants.ACCEPT_REJECT_FRIEND_REQUEST_URL, params);
    }

    private String getCurrentDateAndTime() {
        Calendar myCalendar = Calendar.getInstance();
        String myFormat = "yyyy-MM-dd HH:mm:ss"; // In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.ENGLISH);
        String currentTime = sdf.format(myCalendar.getTime());
        return currentTime;
    }
}
