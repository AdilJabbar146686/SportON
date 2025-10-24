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
 * Created by dev on 6/19/15.
 */
public class EventChoiceAdapter extends BaseAdapter {
    Context context;
    private String [] list;

    public EventChoiceAdapter(Context ctx, String [] data){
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
            row = inflater.inflate(R.layout.event_choice_inflator, parent, false);
            holder = new Holder();
            holder.choice = (TextView)row.findViewById(R.id.choice);
            holder.cir = (ImageView)row.findViewById(R.id.cir);
            holder.green_view = (View)row.findViewById(R.id.green_view);
            row.setTag(holder);

        }else{
            holder = (Holder)row.getTag();
        }

        try {
            if (position==0){
                holder.green_view.setVisibility(View.VISIBLE);
            }else{
                holder.green_view.setVisibility(View.GONE);
            }
            holder.choice.setText(list[position]);

        }catch(Exception e){
            e.printStackTrace();
        }
        return row;
    }
    class Holder {
        TextView choice;
        ImageView cir;
        View green_view;
    }
}