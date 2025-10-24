package com.dev.sporton.adapters;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.androidquery.AQuery;
import com.dev.sporton.activity.EventDetails_Activity;
import com.dev.sporton.R;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.model.EventListModel;

import java.util.ArrayList;

/**
 * Created by dev on 6/23/15.
 */
public class UpComingAdapter extends BaseAdapter{
    private ArrayList<EventListModel> data;
    Context ctx;
    AQuery aquery;

    public UpComingAdapter(Context context, ArrayList<EventListModel>  list) {
        this.data = list;
        this.ctx  = context;
        aquery = new AQuery(ctx);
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
        ViewHolder holder;
        View row = convertView;
        if(row == null){
            LayoutInflater inflater = ((Activity)ctx).getLayoutInflater();
            row = inflater.inflate(R.layout.eventlist_inflator, parent, false);
            holder = new ViewHolder();
            holder.set_date = (TextView)row.findViewById(R.id.set_date);
            holder.set_title = (TextView)row.findViewById(R.id.set_title);
            holder.set_location = (TextView)row.findViewById(R.id.set_location);
            holder.set_time = (TextView)row.findViewById(R.id.set_time);
            holder.category = (TextView)row.findViewById(R.id.category);
            holder.progress = (ProgressBar) row.findViewById(R.id.progress);
            holder.share = (Button)row.findViewById(R.id.share);
            holder.save = (Button)row.findViewById(R.id.save);
            holder.event_image = (ImageView)row.findViewById(R.id.event_image);
            row.setTag(holder);

        }else{
            holder = (ViewHolder)row.getTag();
        }

        try {
            EventListModel model = data.get(position);
            holder.set_date.setText(Html.fromHtml(model.getEvent_start_date()));
            holder.set_title.setText(model.getEvent_title());
            holder.set_location.setText(model.getEvent_location());
            holder.set_time.setText(model.getStart_time() + " - " + model.getEnd_time());
            holder.category.setText(model.getEvent_catagory());
            aquery.id(holder.event_image).progress(holder.progress).image(SportsOnConstants.BASE_IMAGE_URL + model.getEvent_image());
            holder.event_image.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    SportsOnDataHolder.getInstance().setEvent_id(data.get(position).getEvent_id());
                    ctx.startActivity(new Intent(ctx, EventDetails_Activity.class));
                }
            });
        }catch(Exception e){
            e.printStackTrace();
        }
        return row;
    }
    public static class ViewHolder {
        TextView set_date, set_title, set_location, set_time, category;
        ImageView event_image;
        Button share, save;
        ProgressBar progress;
    }
}
