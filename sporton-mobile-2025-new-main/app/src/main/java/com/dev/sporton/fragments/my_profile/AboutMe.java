package com.dev.sporton.fragments.my_profile;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import com.dev.sporton.R;
import com.dev.sporton.activity.UserProfileScreen_Activity;
import com.dev.sporton.common.data.SportsOnDataHolder;

/**
 * Created by dev on 6/9/15.
 */
public class AboutMe extends Fragment {
    Context ctx;
    private TextView set_about, set_location, set_age;
    private RadioGroup games;
    private RatingBar ratingBar;
    private static final String TAG = AboutMe.class.getName();

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        ctx = activity;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.about_me_fragment, container, false);
        SetLayoutReferences(view);
        return view;
    }

    private void SetLayoutReferences(View view) {
        ratingBar = (RatingBar) view.findViewById(R.id.ratingBar);

        ratingBar.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    ((UserProfileScreen_Activity) ctx).openRatingWindow();
                }
                return true;
            }
        });

        games = (RadioGroup) view.findViewById(R.id.games);
        set_about = (TextView) view.findViewById(R.id.set_about);
        set_location = (TextView) view.findViewById(R.id.set_location);
        set_age = (TextView) view.findViewById(R.id.set_age);
        games = (RadioGroup) view.findViewById(R.id.games);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        try {
            System.out.println("00000000000000000000000 >>>>>>><<<<< AboutMe.java "
                    + SportsOnDataHolder.getInstance().getUserRating());
            // Handle null values gracefully
            String userRating = SportsOnDataHolder.getInstance().getUserRating();
            if (userRating != null && !userRating.isEmpty()) {
                ratingBar.setRating(Float.parseFloat(userRating));
            } else {
                ratingBar.setRating(0);
            }

            String aboutMe = SportsOnDataHolder.getInstance().getAbout_me();
            set_about.setText(aboutMe != null && !aboutMe.isEmpty() ? aboutMe : "No description provided");

            String location = SportsOnDataHolder.getInstance().getMy_location();
            set_location.setText(location != null && !location.isEmpty() ? location : "Not specified");

            String age = SportsOnDataHolder.getInstance().getMy_age();
            set_age.setText(age != null && !age.isEmpty() ? age : "Not specified");
            if (SportsOnDataHolder.getInstance().getSport_list().size() > 0) {
                SetCateGoriesToView();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void SetCateGoriesToView() {
        for (int i = 0; i < SportsOnDataHolder.getInstance().getSport_list().size(); i++) {
            LayoutInflater inflater = LayoutInflater.from(ctx);
            View radioButtonView = inflater.inflate(R.layout.profile_sports_inflator, null);
            RadioButton button = (RadioButton) radioButtonView.findViewById(R.id.radio_button);
            button.setPadding(10, 10, 10, 10);
            button.setId(i);
            button.setText(SportsOnDataHolder.getInstance().getSport_list().get(i).getCatagory_name());
            String sportImageName = SportsOnDataHolder.getInstance().getSport_list().get(i).getCatagory_icon()
                    .toLowerCase().replace(".png", "1").trim();
            Log.d(TAG, "SetCateGoriesToView sportImageName is:" + sportImageName);

            if (sportImageName != null && sportImageName.length() > 0) {
                int sportImageResourceId = ctx.getResources().getIdentifier(sportImageName, "drawable",
                        ctx.getPackageName());
                Drawable sportDrable = getResources().getDrawable(sportImageResourceId, ctx.getTheme());
                button.setCompoundDrawablesWithIntrinsicBounds(null, sportDrable, null, null);

            }

            games.addView(button);
        }
    }
}
