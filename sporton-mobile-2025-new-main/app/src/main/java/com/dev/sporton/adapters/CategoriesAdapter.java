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
import com.dev.sporton.model.CatagoryModelClass;

import java.util.ArrayList;


public class CategoriesAdapter extends BaseAdapter {
    Context context;
    private ArrayList<CatagoryModelClass> list;
    AQuery aquery;


    public CategoriesAdapter(Context ctx, ArrayList<CatagoryModelClass> data){
        this.context = ctx;
        this.list = data;
        aquery = new AQuery(context);
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public CatagoryModelClass getItem(int position) {
        return list.get(position);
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
            row = inflater.inflate(R.layout.list_item, parent, false);
            holder = new Holder();
            holder.cat_name = (TextView)row.findViewById(R.id.cat_name);
            holder.img = (ImageView)row.findViewById(R.id.img);
            row.setTag(holder);
        }else{
            holder = (Holder)row.getTag();
        }

        try {
            final CatagoryModelClass model = list.get(position);
            holder.cat_name.setText(model.getCatagory_name());
            aquery.id(holder.img).image(SportsOnConstants.BASE_IMAGE_URL + "/sporticon/" + model.getCatagory_icon());

        }catch(Exception e){
            e.printStackTrace();
        }
        return row;
    }
    class Holder {
        TextView cat_name;
        ImageView img;
    }
}

