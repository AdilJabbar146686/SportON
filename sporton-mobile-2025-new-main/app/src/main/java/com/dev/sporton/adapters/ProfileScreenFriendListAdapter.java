package com.dev.sporton.adapters;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.androidquery.AQuery;
import com.dev.sporton.R;
import com.dev.sporton.activity.OtherUserProfile_Activity;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.model.ProfileFriendsModel;

import java.util.ArrayList;


/**
 * Created by dev on 6/18/15.
 */
public class ProfileScreenFriendListAdapter extends BaseAdapter {
    Context context;
    private ArrayList<ProfileFriendsModel> list;
    AQuery aquery;

    public ProfileScreenFriendListAdapter(Context ctx, ArrayList<ProfileFriendsModel> data){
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
            holder.add.setVisibility(View.GONE);
            holder.friend_name.setText(model.getName());
            holder.friend_name.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    SportsOnDataHolder.getInstance().setVisitor_id(model.getId());
                    Intent intent = new Intent(context, OtherUserProfile_Activity.class);
                    context.startActivity(intent);
                }
            });
            aquery.id(holder.friend_image).image(SportsOnConstants.BASE_IMAGE_URL + model.getImage());
            holder.friend_image.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    SportsOnDataHolder.getInstance().setVisitor_id(model.getId());
                    Intent intent = new Intent(context, OtherUserProfile_Activity.class);
                    context.startActivity(intent);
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
