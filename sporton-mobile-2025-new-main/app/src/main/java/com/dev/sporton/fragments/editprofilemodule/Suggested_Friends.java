package com.dev.sporton.fragments.editprofilemodule;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ListView;
import android.widget.TextView;

import com.androidquery.AQuery;
import com.dev.sporton.R;
import com.dev.sporton.activity.OtherUserProfile_Activity;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.model.InviteFriendsModel;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Created by dev on 6/12/15.
 */
public class Suggested_Friends extends Fragment{
    Context ctx;
    private ListView suggested_friend_list;
    private AQuery aquery;
    public static ArrayList<String> list = new ArrayList<>();

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        ctx = activity;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.suggested_users_fragment, container, false);

    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        suggested_friend_list = (ListView)view.findViewById(R.id.suggested_friend_list);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        list.clear();
        SuggestedUserAdapter adapter = new SuggestedUserAdapter(ctx, EdirProfile_Fragment.Suggested_User_List);
        adapter.notifyDataSetChanged();
        suggested_friend_list.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    //Suggested User Adapter
    private class SuggestedUserAdapter extends BaseAdapter{

        Context context;
        private ArrayList<InviteFriendsModel> data;
        LayoutInflater inflater;
        AQuery aquery;

        public SuggestedUserAdapter(Context ctx, ArrayList<InviteFriendsModel> list){
            this.context = ctx;
            this.data = list;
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
            inflater = (LayoutInflater) context.getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            View itemView = inflater.inflate(R.layout.friend_inflator, parent, false);
            final CheckBox checks = (CheckBox) itemView.findViewById(R.id.check_box);
            final TextView name = (TextView) itemView.findViewById(R.id.name);
            final CircleImageView image = (CircleImageView)itemView.findViewById(R.id.image);
            checks.setChecked(data.get(position).isSelected());

            InviteFriendsModel obj = data.get(position);
            name.setText(obj.getName());
            checks.setTag(position);

            checks.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    data.get(position).setSelected(isChecked);
                    if (buttonView.isChecked()) {
                        String uid = EdirProfile_Fragment.Suggested_User_List.get(position).getId();
                        list.add(uid);
                    } else {
                        String uid = EdirProfile_Fragment.Suggested_User_List.get(position).getId();
                        list.remove(uid);
                    }
                }
            });

            aquery = new AQuery(ctx);
            if (!TextUtils.isEmpty(obj.getImage())) {
                aquery.id(image).image(SportsOnConstants.BASE_IMAGE_URL + obj.getImage());
            }
            final String id  = obj.getId();
            image.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    SportsOnDataHolder.getInstance().setVisitor_id(id);
                    Intent intent = new Intent(ctx, OtherUserProfile_Activity.class);
                    startActivity(intent);
                }
            });


            return itemView;
        }
    }
}
