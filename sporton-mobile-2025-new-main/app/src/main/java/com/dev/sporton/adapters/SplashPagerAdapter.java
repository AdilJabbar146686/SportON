package com.dev.sporton.adapters;

import android.content.Context;
import androidx.viewpager.widget.PagerAdapter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.dev.sporton.R;

public class SplashPagerAdapter extends PagerAdapter{
    Context ctx;
    private String []data;
    LayoutInflater mLayoutInflater;

    public SplashPagerAdapter(Context context,String[] list){
        this.ctx = context;
        this.data = list;
        mLayoutInflater = (LayoutInflater) ctx.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }


    @Override
    public int getCount() {
        return data.length;
    }

    @Override
    public boolean isViewFromObject(View view, Object object) {
        return view == ((LinearLayout) object);
    }
    @Override
    public Object instantiateItem(ViewGroup container, int position) {
        View itemView = mLayoutInflater.inflate(R.layout.splash_pager_inflator, container, false);

        TextView line = (TextView) itemView.findViewById(R.id.pager_strip);
        line.setText(data[position]);
        container.addView(itemView);

        return itemView;
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        container.removeView((LinearLayout) object);
    }

}
