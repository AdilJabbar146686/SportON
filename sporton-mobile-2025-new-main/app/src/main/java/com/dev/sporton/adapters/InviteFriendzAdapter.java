package com.dev.sporton.adapters;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import com.androidquery.AQuery;
import com.dev.sporton.R;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.model.InviteFriendsModel;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;
/**
 * Created by dev on 6/2/15.
 */
public class InviteFriendzAdapter extends BaseAdapter{
    Context context;
    private ArrayList<InviteFriendsModel> data;
    AQuery aquery;
    public static ArrayList<String> list = new ArrayList<>();

    public InviteFriendzAdapter(Context ctx, ArrayList<InviteFriendsModel> friendslist){
        this.context = ctx;
        this.data = friendslist;
        list.clear();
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
        if(row == null){
            LayoutInflater inflater = ((Activity)context).getLayoutInflater();
            row = inflater.inflate(R.layout.friend_inflator, parent, false);
            holder = new Holder();
            holder.checks = (CheckBox) row.findViewById(R.id.check_box);
            holder.name = (TextView) row.findViewById(R.id.name);
            holder.image = (CircleImageView) row.findViewById(R.id.image);
            holder.checks.setChecked(data.get(position).isSelected());
            holder.checks.setTag(position);
        }else{
            holder = (Holder)row.getTag();
        }
        InviteFriendsModel obj = data.get(position);
        holder.name.setText(obj.getName());
        aquery.id(holder.image).image(SportsOnConstants.BASE_IMAGE_URL + obj.getImage(), true, true, 0, R.drawable.no_image_default);

        holder.checks.setChecked(data.get(position).isSelected());
        holder.checks.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isAllowByGender(data.get(position).getSex())) {
                    if (buttonView.isChecked()) {
                        String uid = data.get(position).getId();
                        if (!list.contains(uid)) {
                            list.add(uid);
                        }
                    } else {
                        String uid = data.get(position).getId();
                        list.remove(uid);

                    }
                } else {
                    buttonView.setChecked(false);
                    String gender = "Male";
                    if(SportsOnDataHolder.getInstance().getGender_for_create_event().equalsIgnoreCase("1")) {
                        gender = "Male";
                    } else if (SportsOnDataHolder.getInstance().getGender_for_create_event().equalsIgnoreCase("2")) {
                        gender = "Female";
                    }
                    Toast.makeText(context, "This event only allow " + gender + " to attend!", Toast.LENGTH_SHORT).show();
                }
            }
        });
        return row;
    }

    class Holder{
        TextView name;
        CircleImageView image;
        CheckBox checks;
    }

    public boolean isAllowByGender(String gender) {
        String event_gender = SportsOnDataHolder.getInstance().getGender_for_create_event();
        if (event_gender == null) {
            return true;
        }
        if (event_gender.equalsIgnoreCase("3")) {
            return true;
        } else if (event_gender.equalsIgnoreCase(gender)) {
            return true;
        }

        return false;
    }
}
