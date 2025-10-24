package com.dev.sporton.adapters;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.androidquery.AQuery;
import com.dev.sporton.R;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.model.MessageModel;
import com.dev.sporton.utils.OtherHelper;

import java.util.ArrayList;


/**
 * Created by dev on 6/23/15.
 */
public class EventMessagesAdapter extends BaseAdapter{
    Context context;
    private ArrayList<MessageModel> data;
    AQuery aquery;

    public  EventMessagesAdapter(Context ctx, ArrayList<MessageModel> list){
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
    public View getView(int position, View convertView, ViewGroup parent) {
        Holder holder;
        View row = convertView;
        if(row == null){
            LayoutInflater inflater = ((Activity)context).getLayoutInflater();
            row = inflater.inflate(R.layout.message_list_inflator, parent, false);
            holder = new Holder();
            holder.message = (TextView)row.findViewById(R.id.message);
            holder.tvDateAndTime = (TextView)row.findViewById(R.id.message_date_and_time);
            holder.img = (ImageView)row.findViewById(R.id.user_image);
            row.setTag(holder);

        }else{
            holder = (Holder)row.getTag();
        }

        try {
            MessageModel model = data.get(position);
            holder.message.setText(model.getEvent_message());
            holder.tvDateAndTime.setText(OtherHelper.convertDateAndTime(model.getMessage_date_and_time()));
            aquery.id(holder.img).image(SportsOnConstants.BASE_IMAGE_URL+model.getEvent_image());
        }catch(Exception e){
            e.printStackTrace();
        }
        return row;
    }
    class Holder {
        TextView tvDateAndTime;
        TextView message;
        ImageView img;
    }


}
