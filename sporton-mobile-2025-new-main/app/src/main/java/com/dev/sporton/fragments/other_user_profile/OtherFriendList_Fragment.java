package com.dev.sporton.fragments.other_user_profile;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import com.androidquery.AQuery;
import com.dev.sporton.R;
import com.dev.sporton.activity.OtherUserProfile_Activity;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.model.ProfileFriendsModel;

import java.util.ArrayList;

/**
 * Created by Dev on 7/5/15.
 */
public class OtherFriendList_Fragment extends Fragment{
    private static final String TAG = OtherFriendList_Fragment.class.getSimpleName();
    Context ctx;
    private ListView friendz_list;
    ArrayList<ProfileFriendsModel> FriendsList;

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        ctx = activity;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.friends_fragment, container, false);

        // Retrieve the login user's friend list for further verify whether the other's friends already been the login user's friends.
        FriendsList = SportsOnDataHolder.getInstance().getFriendsList();

        SetLatoutReferences(view);
        return view;
    }

    private void SetLatoutReferences(View v){
        friendz_list = (ListView)v.findViewById(R.id.friendz_list);

    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        if (SportsOnDataHolder.getInstance().getOtherUserFriendsList().size()>0) {
            OtherProfileFriendListAdapter adapter = new OtherProfileFriendListAdapter(ctx, SportsOnDataHolder.getInstance().getOtherUserFriendsList());
            friendz_list.setAdapter(adapter);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }


    //Adapter Class
    public class OtherProfileFriendListAdapter extends BaseAdapter {
        Context context;
        private ArrayList<ProfileFriendsModel> list;
        AQuery aquery;

        public OtherProfileFriendListAdapter(Context ctx, ArrayList<ProfileFriendsModel> data){
            this.context = ctx;
            this.list = data;
            aquery = new AQuery(ctx);
        }

        @Override
        public int getCount() {
            return list.size();
        }

        @Override
        public Object getItem(int position) {
            return position;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            Holder holder;
            View row = convertView;
            if(row == null){
                LayoutInflater inflater = ((Activity)context).getLayoutInflater();
                row = inflater.inflate(R.layout.profile_friendlist_inflator, parent, false);
                holder = new Holder();
                holder.friend_name = (TextView)row.findViewById(R.id.friend_name);
                holder.friend_location = (TextView)row.findViewById(R.id.friend_location);
                holder.friend_image = (ImageView)row.findViewById(R.id.friend_image);
                holder.add = (ImageButton)row.findViewById(R.id.add);
                row.setTag(holder);

            }else{
                holder = (Holder)row.getTag();
            }

            try {
                final ProfileFriendsModel model = list.get(position);
                holder.friend_name.setText(model.getName());
                aquery.id(holder.friend_image).image(SportsOnConstants.BASE_IMAGE_URL + model.getImage());
                holder.friend_image.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        SportsOnDataHolder.getInstance().setVisitor_id(model.getId());
                        Intent intent = new Intent(ctx, OtherUserProfile_Activity.class);
                        startActivity(intent);
                    }
                });
                holder.add.setVisibility(View.VISIBLE);

                // Loop the user's friend list, check whether this other user is already friends. Then invisible the add button.
                if(FriendsList.size() > 0) {
                    for (ProfileFriendsModel friend : FriendsList) {
                        if (friend.getId().equalsIgnoreCase(model.getId())) {
                            // Found the already friends in the other user's friends list, then hidden the add button.
                            holder.add.setVisibility(View.INVISIBLE);
                            break;
                        }
                    }
                }

                holder.add.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        ((OtherUserProfile_Activity)getActivity()).SendFriendRequest(model.getId());
                    }
                });
            }catch(Exception e){
                e.printStackTrace();
            }
            return row;
        }
        class Holder {
            TextView friend_name, friend_location;
            ImageView friend_image;
            ImageButton add;
        }
    }
}