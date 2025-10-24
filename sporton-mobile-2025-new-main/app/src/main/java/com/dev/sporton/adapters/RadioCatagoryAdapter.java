package com.dev.sporton.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.RadioButton;

import com.dev.sporton.R;

/**
 * Created by jst on 5/26/15.
 */
public class RadioCatagoryAdapter extends BaseAdapter {
    Context context;
    String[] objectTypeData;
    LayoutInflater inflater;


    public void RadioCatagoryAdapter(Context ctx, String[] data){
        this.context = ctx;
        this.objectTypeData = data;
        inflater = LayoutInflater.from(ctx);
    }

    @Override
    public int getCount() {
        return objectTypeData.length;
    }

    @Override
    public Object getItem(int position) {
        return objectTypeData[position];
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewGroup vg;

        if (convertView != null) {
            vg = (ViewGroup) convertView;
        } else {
            vg = (ViewGroup) inflater.inflate(R.layout.radiogroup_inflator, new LinearLayout(context));
        }
        RadioButton radioButton = (RadioButton) vg.findViewById(R.id.radio_button);
        radioButton.setText(objectTypeData[position]);

        return  vg;
    }
}
