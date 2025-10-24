package com.dev.sporton.fragments.event_details;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.dev.sporton.R;
import com.dev.sporton.adapters.EventMessagesAdapter;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.model.MessageModel;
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

/**
 * Created by dev on 5/29/15.
 */
public class EventMessagesFragment extends Fragment implements View.OnClickListener, ApiResponseFetcher {
    Context ctx;
    private EditText message_bar;
    private ListView message_list;
    // Login Preferences
    SharedPreferences LoginPref;
    ApiCaller request;
    EventMessagesAdapter adapter;
    private TextView no_message_error;
    private Button send_message;

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        this.ctx = activity;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.event_messages_fragment, container, false);
        SetLayoutReferences(view);
        return view;
    }

    private void SetLayoutReferences(View v) {
        LoginPref = ctx.getSharedPreferences("LoginPref", 0);
        message_list = (ListView) v.findViewById(R.id.message_list);
        message_bar = (EditText) v.findViewById(R.id.message_bar);
        no_message_error = (TextView) v.findViewById(R.id.no_message_error);
        send_message = (Button) v.findViewById(R.id.send_message);
        send_message.setOnClickListener(this);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        set_data();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.send_message) {
            if (message_bar.getText().toString().length() == 0) {
                Toast.makeText(ctx, "Please enter your message", Toast.LENGTH_SHORT).show();
            } else {
                send_message(message_bar.getText().toString());
                message_bar.setText("");
            }
        }
    }

    // Send Message Function
    private void send_message(String message) {
        Map<String, String> params = new HashMap<>();
        String user_id = LoginPref.getString("USER_ID", "");
        params.put("user_id", user_id);
        params.put("event_id", SportsOnDataHolder.getInstance().getEvent_id());
        params.put("message", message);
        // kevin add current time to test.
        params.put("request_time", getCurrentDateAndTime());
        request = new ApiCaller(this, ctx);
        request.PostDataToServer(SportsOnConstants.COMMENT_ON_EVENT_URL, params);
    }

    @Override
    public void onSuccess(JSONObject obj) {
        if (obj.optString("responseCode").equals("1")) {
            JSONArray marr = obj.optJSONArray("messages");
            if (marr.length() > 0) {
                ArrayList<MessageModel> message_list = new ArrayList<>();
                for (int j = 0; j < marr.length(); j++) {
                    MessageModel model = new MessageModel();
                    JSONObject mobj = marr.optJSONObject(j);
                    model.setEvent_name(mobj.optString("user_name"));
                    model.setEvent_image(mobj.optString("user_image"));
                    model.setEvent_message(mobj.optString("message"));
                    model.setMessage_date_and_time(mobj.optString("event_message_create_user_time"));
                    message_list.add(model);
                }
                SportsOnDataHolder.getInstance().setEvent_messages_list(message_list);
                set_data();
            }
        }
    }

    @Override
    public void onError(Object error) {
    }

    public void set_data() {
        String user_id = LoginPref.getString("USER_ID", "");
        if (user_id.length() > 0
                && SportsOnDataHolder.getInstance().getAttending_status().equalsIgnoreCase("attending")) {
            message_list.setVisibility(View.VISIBLE);
            message_bar.setVisibility(View.VISIBLE);
            send_message.setVisibility(View.VISIBLE);
            if (SportsOnDataHolder.getInstance().getEvent_messages_list().size() > 0) {
                no_message_error.setVisibility(View.GONE);
                adapter = new EventMessagesAdapter(ctx, SportsOnDataHolder.getInstance().getEvent_messages_list());
                message_list.setAdapter(adapter);
                // Always make the new write message showing up.
                // TODO: replace
                // message_list.setSelection(adapter.() - 1);
            } else {
                no_message_error.setVisibility(View.VISIBLE);
                no_message_error.setText("No messages!");
            }
        } else if (user_id.length() > 0) {
            message_list.setVisibility(View.GONE);
            message_bar.setVisibility(View.GONE);
            send_message.setVisibility(View.GONE);
            no_message_error.setVisibility(View.VISIBLE);
            no_message_error.setText("You are not attending this event!");
        } else {
            message_list.setVisibility(View.GONE);
            message_bar.setVisibility(View.GONE);
            send_message.setVisibility(View.GONE);
            no_message_error.setVisibility(View.VISIBLE);
            no_message_error.setText("Login to see messages!");
        }
    }

    private String getCurrentDateAndTime() {
        Calendar myCalendar = Calendar.getInstance();
        String myFormat = "yyyy-MM-dd HH:mm:ss"; // In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.ENGLISH);
        String currentTime = sdf.format(myCalendar.getTime());
        return currentTime;
    }
}
