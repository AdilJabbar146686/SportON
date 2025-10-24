package com.dev.sporton.fragments.my_profile;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;

import com.dev.sporton.R;
import com.dev.sporton.adapters.ProfileScreenFriendListAdapter;
import com.dev.sporton.common.data.SportsOnDataHolder;

/**
 * Created by dev on 6/9/15.
 */
public class MyFriends extends Fragment {
    Context ctx;
    private ListView friendz_list;
    private TextView noData;

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        ctx = activity;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.friends_fragment, container, false);
        SetLatoutReferences(view);
        return view;
    }

    private void SetLatoutReferences(View v){
        friendz_list = v.findViewById(R.id.friendz_list);
        noData = v.findViewById(R.id.noData);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        if (SportsOnDataHolder.getInstance().getFriendsList().size()>0) {
            ProfileScreenFriendListAdapter adapter = new ProfileScreenFriendListAdapter(ctx, SportsOnDataHolder.getInstance().getFriendsList());
            friendz_list.setAdapter(adapter);
        } else {
            noData.setVisibility(View.VISIBLE);
            friendz_list.setVisibility(View.GONE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }
}
