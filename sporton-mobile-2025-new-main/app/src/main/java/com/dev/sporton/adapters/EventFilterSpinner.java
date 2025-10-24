package com.dev.sporton.adapters;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.dev.sporton.R;
/**
 * Created by Dev on 6/17/15.
 */
public class EventFilterSpinner extends BaseAdapter {
    Context context;
    private String [] list;

    public EventFilterSpinner(Context ctx, String [] data){
        this.context = ctx;
        this.list = data;
    }
    @Override
    public int getCount() {
        return list.length;
    }

    @Override
    public Object getItem(int position) {
        return list[position];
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
            row = inflater.inflate(R.layout.event_filter_inflator, parent, false);
            holder = new Holder();
            holder.filter_by = (TextView)row.findViewById(R.id.filter_by);
            holder.cir = (ImageView)row.findViewById(R.id.cir);
            holder.green_view = row.findViewById(R.id.green_view);
            row.setTag(holder);

        }else{
            holder = (Holder)row.getTag();
        }

        if (position==0){
            holder.green_view.setVisibility(View.VISIBLE);
        }else{
            holder.green_view.setVisibility(View.GONE);
        }
        holder.filter_by.setText(list[position]);

        return row;
    }
    class Holder {
        TextView filter_by;
        ImageView cir;
        View green_view;
    }
}
