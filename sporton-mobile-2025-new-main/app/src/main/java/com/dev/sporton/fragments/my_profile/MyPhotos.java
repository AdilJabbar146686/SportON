package com.dev.sporton.fragments.my_profile;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;

import com.androidquery.AQuery;
import com.dev.sporton.R;
import com.dev.sporton.activity.UserProfileScreen_Activity;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;

import java.util.ArrayList;


/**
 * Created by DEV on 6/9/15.
 */
public class MyPhotos extends Fragment{
    private static final String TAG = MyPhotos.class.getSimpleName();
    Context ctx;
    AQuery aq;
    private GridView image_grid;

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        ctx = activity;
        aq = new AQuery(ctx);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.photos_fragment, container, false);
        image_grid = (GridView)view.findViewById(R.id.image_grid);
        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        if (SportsOnDataHolder.getInstance().getImages_list().size()>0) {
            PhotosAdapter adapter = new PhotosAdapter(ctx, SportsOnDataHolder.getInstance().getImages_list());
            adapter.notifyDataSetChanged();
            image_grid.setAdapter(adapter);
            image_grid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                    String image = SportsOnDataHolder.getInstance().getImages_list().get(i);
                    Log.d(TAG, "The photo has been pressed, the number is : " + i + ".image is :" + image);
                    ((UserProfileScreen_Activity) getActivity()).showPhotosDetailImageFragment(image);
                }
            });
        }

    }

    @Override
    public void onResume() {
        super.onResume();
    }

    //Adapter Class
    private class PhotosAdapter extends BaseAdapter{
        Context mcontext;
        ArrayList<String> data;
        AQuery aquery;
        public PhotosAdapter(Context ctxx, ArrayList<String> list){
          this.mcontext = ctxx;
            this.data = list;
            aquery = new AQuery(mcontext);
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
                LayoutInflater inflater = ((Activity)mcontext).getLayoutInflater();
                row = inflater.inflate(R.layout.photos_inflator, parent, false);
                holder = new Holder();
                holder.imgView = (ImageView)row.findViewById(R.id.imgView);
                row.setTag(holder);

            }else{
                holder = (Holder)row.getTag();
            }

            try {
                aquery.id(holder.imgView).image(SportsOnConstants.BASE_IMAGE_URL+data.get(position));

            }catch(Exception e){
                e.printStackTrace();
            }
            return row;
        }
        class Holder {
            ImageView imgView;
        }
    }
}
