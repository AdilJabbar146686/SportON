package com.dev.sporton.adapters;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.androidquery.AQuery;
import com.dev.sporton.R;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.model.AttendingModel;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Created by dev on 6/9/15.
 */
public class AttendingAdapter extends RecyclerView.Adapter<AttendingAdapter.ViewHolder> {
    private ArrayList<AttendingModel> data;
    Context ctx;
    AQuery aquery;

    public AttendingAdapter(Context context, ArrayList<AttendingModel>  list) {
        this.data = list;
        this.ctx  = context;
        aquery = new AQuery(ctx);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent,int viewType) {
        // create a new view
        View itemLayoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.attanding_inflator, new LinearLayout(ctx));

        return new ViewHolder(itemLayoutView);
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(ViewHolder viewHolder, int position) {
        // - get data from your itemsData at this position
        // - replace the contents of the view with that itemsData
        AttendingModel model = data.get(position);
        viewHolder.txtViewTitle.setText(model.getName());
        aquery.id(viewHolder.imgViewIcon).progress(viewHolder.progress).image(SportsOnConstants.BASE_IMAGE_URL+model.getImage());

        //viewHolder.imgViewIcon.setImageResource();
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView txtViewTitle;
        public CircleImageView imgViewIcon;
        ProgressBar progress;
        public ViewHolder(View itemLayoutView) {
            super(itemLayoutView);
            txtViewTitle = (TextView) itemLayoutView.findViewById(R.id.user_name);
            imgViewIcon = (CircleImageView) itemLayoutView.findViewById(R.id.user_image);
            progress = (ProgressBar) itemLayoutView.findViewById(R.id.progress);
        }
    }

    /**
     * Public function to update adapter's data.
     * @param datas
     */
    public void swap(ArrayList<AttendingModel> datas){
        data = datas;
        notifyDataSetChanged();
    }
}

