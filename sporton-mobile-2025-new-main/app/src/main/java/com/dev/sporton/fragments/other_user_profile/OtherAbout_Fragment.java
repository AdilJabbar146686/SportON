package com.dev.sporton.fragments.other_user_profile;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import com.dev.sporton.R;
import com.dev.sporton.common.data.SportsOnDataHolder;

/**
 * Created by Dev on 7/5/15.
 */
public class OtherAbout_Fragment extends Fragment{
    Context ctx;
    private TextView set_about, set_location,set_age;
    private RadioGroup games;
    private static final String TAG = OtherAbout_Fragment.class.getName();


    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        ctx = activity;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.other_about_fragment, container, false);
        SetLayoutReferences(view);
        return view;
    }

    private void SetLayoutReferences(View view){
        games = (RadioGroup) view.findViewById(R.id.games);
        set_about = (TextView)view.findViewById(R.id.set_about);
        set_location = (TextView)view.findViewById(R.id.set_location);
        set_age = (TextView)view.findViewById(R.id.set_age);
        games = (RadioGroup)view.findViewById(R.id.games);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        set_about.setText(SportsOnDataHolder.getInstance().getAbout_me());
        set_location.setText(SportsOnDataHolder.getInstance().getMy_location());
        set_age.setText(SportsOnDataHolder.getInstance().getMy_age());
        if (SportsOnDataHolder.getInstance().getSport_list().size()>0) {
            SetCateGoriesToView();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    private void SetCateGoriesToView(){
        for (int i = 0; i < SportsOnDataHolder.getInstance().getSport_list().size(); i++) {
            LayoutInflater inflater = LayoutInflater.from(ctx);
            View radioButtonView = inflater.inflate(R.layout.profile_sports_inflator, null);
            RadioButton button = (RadioButton)radioButtonView.findViewById(R.id.radio_button);
            button.setPadding(10, 10, 10, 10);
            button.setId(i);
            button.setText(SportsOnDataHolder.getInstance().getSport_list().get(i).getCatagory_name());
            String sportImageName  = SportsOnDataHolder.getInstance().getSport_list().get(i).getCatagory_icon().toLowerCase().replace(".png", "1").trim();
            Log.d(TAG, "SetCateGoriesToView sportImageName is:" + sportImageName);
            int sportImageResourceId = ctx.getResources().getIdentifier(sportImageName, "drawable", ctx.getPackageName());
            Drawable sportDrable;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                sportDrable = getResources().getDrawable(sportImageResourceId, ctx.getTheme());
            }  else {
                sportDrable = getResources().getDrawable(sportImageResourceId);
            }
            button.setCompoundDrawablesWithIntrinsicBounds(null, sportDrable, null, null);
            games.addView(button);
        }
    }
}
