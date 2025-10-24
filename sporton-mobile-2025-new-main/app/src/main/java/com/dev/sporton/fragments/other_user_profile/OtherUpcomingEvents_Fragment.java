package com.dev.sporton.fragments.other_user_profile;


import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import com.dev.sporton.R;
import com.dev.sporton.adapters.UpComingAdapter;
import com.dev.sporton.common.data.SportsOnDataHolder;

/**
 * Created by Dev on 7/5/15.
 */
public class OtherUpcomingEvents_Fragment extends Fragment {
    Context ctx;
    private ListView profile_upcoming_events;

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        ctx = activity;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.upcoming_fragment, container, false);
        SetLayoutReferences(view);
        return view;
    }

    private void SetLayoutReferences(View view){
        profile_upcoming_events  = (ListView)view.findViewById(R.id.profile_upcoming_events);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        if (SportsOnDataHolder.getInstance().getEventsList().size()>0){
            UpComingAdapter adapter = new UpComingAdapter(ctx, SportsOnDataHolder.getInstance().getEventsList());
            adapter.notifyDataSetChanged();
            profile_upcoming_events.setAdapter(adapter);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }
}
