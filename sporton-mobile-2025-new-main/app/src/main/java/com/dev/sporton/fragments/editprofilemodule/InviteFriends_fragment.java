package com.dev.sporton.fragments.editprofilemodule;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TabHost;
import android.widget.TabWidget;
import android.widget.TextView;
import android.widget.Toast;

import com.dev.sporton.R;
import com.dev.sporton.activity.CreateEventScreen_Activity;
import com.dev.sporton.adapters.SportsOnPagerAdapter;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.networking.MultipartUtility;

import org.json.JSONObject;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Vector;

public class InviteFriends_fragment extends Fragment
        implements TabHost.OnTabChangeListener, ViewPager.OnPageChangeListener, View.OnClickListener {
    private static final String TAG = InviteFriends_fragment.class.getName();

    static Context ctx;
    private ViewPager pager;
    SportsOnPagerAdapter adapter;
    private TabHost mTabHost;
    View view;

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

    // Response String
    private String Edit_Profile_Response = "";
    // Login Preferences
    SharedPreferences LoginPref;

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        ctx = activity;
        LoginPref = ctx.getSharedPreferences("LoginPref", 0);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.friends_invite_fragment, container, false);
        this.initialiseTabHost();
        if (savedInstanceState != null) {
            mTabHost.setCurrentTabByTag(savedInstanceState.getString("tab"));
        }
        this.intialiseViewPager();
        SetLayoutReferences(view);
        return view;
    }

    private void SetLayoutReferences(View view) {
        view.findViewById(R.id.btn_finish_edit_profile).setOnClickListener(this);
    }

    private void intialiseViewPager() {
        List<Fragment> fragments = new Vector<>();
        fragments.add(Fragment.instantiate(ctx, FaceBookFriendz_Fragment.class.getName()));
        fragments.add(Fragment.instantiate(ctx, Suggested_Friends.class.getName()));
        this.adapter = new SportsOnPagerAdapter(super.getChildFragmentManager(), fragments);
        this.pager = (ViewPager) view.findViewById(R.id.viewpager);
        this.pager.setAdapter(this.adapter);
        this.pager.setAdapter(this.adapter);
        this.pager.addOnPageChangeListener(this);
    }

    private void initialiseTabHost() {
        mTabHost = (TabHost) view.findViewById(android.R.id.tabhost);
        mTabHost.setup();
        InviteFriends_fragment.AddTab(this, this.mTabHost,
                this.mTabHost.newTabSpec("Tab1").setIndicator("Facebook Friends"));
        InviteFriends_fragment.AddTab(this, this.mTabHost,
                this.mTabHost.newTabSpec("Tab2").setIndicator("Suggested Users"));
        mTabHost.setOnTabChangedListener(this);
        TabWidget widget = mTabHost.getTabWidget();
        for (int i = 0; i < widget.getChildCount(); i++) {
            View v = widget.getChildAt(i);
            TextView tv = (TextView) v.findViewById(android.R.id.title);
            tv.setAllCaps(false);
            tv.setTextColor(Color.WHITE);
            tv.setTextSize(14);
            v.setBackgroundResource(R.drawable.tab_bg);
        }
    }

    private static void AddTab(InviteFriends_fragment activity, TabHost tabHost, TabHost.TabSpec tabSpec) {
        tabSpec.setContent(activity.new TabFactory(ctx));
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
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
        TextView ed_profile_title = (TextView) getActivity().findViewById(R.id.ed_profile_title);
        ed_profile_title.setText(getString(R.string.add_friends));
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_finish_edit_profile) {
            LoginPref = ctx.getSharedPreferences("LoginPref", 0);
            new SubmitData().execute();
        }
    }

    private void SendAllDataToServer() {
        try {
            MultipartUtility multipart = new MultipartUtility(SportsOnConstants.EDIT_PROFILE_URL, "UTF-8");
            String user_id = LoginPref.getString("USER_ID", "");
            multipart.addFormField("user_id", user_id);
            multipart.addFormField("user_name", SportsOnDataHolder.getInstance().getUsername());
            multipart.addFormField("user_dob", SportsOnDataHolder.getInstance().getUser_birthday());
            multipart.addFormField("user_about", SportsOnDataHolder.getInstance().getUser_about());
            multipart.addFormField("user_location", SportsOnDataHolder.getInstance().getUser_location());
            multipart.addFormField("user_sex", SportsOnDataHolder.getInstance().getUser_sex());
            multipart.addFormField("user_sports", SportsOnDataHolder.getInstance().getUser_selected_sports());
            // kevin add current time to test.
            multipart.addFormField("request_time", getCurrentDateAndTime());
            if (Suggested_Friends.list.size() > 0) {
                String fid = TextUtils.join(",", Suggested_Friends.list);
                multipart.addFormField("suggested_users", fid);
            }

            File file = new File(SportsOnDataHolder.getInstance().getUserImageFile().getPath());
            if (!file.exists()) {
                System.out.println("File does not exist: " + file.getPath());
            } else {
                multipart.addFilePart("image", file);
            }

            List<String> response = multipart.finish();

            Edit_Profile_Response = String.join("\n", response);

            Log.d(TAG, "Response is" + Edit_Profile_Response);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Final Submission Of Profile Data To SportsOn Server
    private class SubmitData extends AsyncTask<String, String, String> {
        private ProgressDialog dialog;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            dialog = new ProgressDialog(ctx);
            dialog.setMessage("Loading...");
            dialog.show();
            dialog.setCancelable(false);
        }

        @Override
        protected String doInBackground(String[] params) {
            SendAllDataToServer();
            return null;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            if (dialog.isShowing()) {
                dialog.dismiss();
            }
            try {
                JSONObject jobj = new JSONObject(Edit_Profile_Response);
                if (jobj.optString("responseCode").equalsIgnoreCase("1")) {
                    JSONObject register_obj = jobj.optJSONObject("user");
                    SharedPreferences.Editor e = LoginPref.edit();
                    e.putString("USER_ID", register_obj.optString("user_id"));
                    e.putString("USER_NAME", register_obj.optString("user_name"));
                    e.putString("USER_IMAGE", register_obj.optString("user_image"));
                    e.apply();
                    Toast.makeText(ctx, "Profile updated Successfully", Toast.LENGTH_SHORT).show();
                    getActivity().finish();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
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
