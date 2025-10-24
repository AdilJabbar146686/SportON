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
import com.dev.sporton.model.WaitingModel;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Created by jst on 6/11/15.
 */
public class WaitingAdapter extends RecyclerView.Adapter<WaitingAdapter.ViewHolder> {
    private ArrayList<WaitingModel> data;
    Context ctx;
    AQuery aquery;

    public WaitingAdapter(Context context, ArrayList<WaitingModel>  list) {
        this.data = list;
        this.ctx  = context;
        aquery = new AQuery(ctx);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent,int viewType) {
        // create a new view
        View itemLayoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.attanding_inflator, new LinearLayout(ctx));
        // create ViewHolder
        ViewHolder viewHolder = new ViewHolder(itemLayoutView);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, int position) {
        WaitingModel model = data.get(position);
        viewHolder.txtViewTitle.setText(model.getName());
        aquery.id(viewHolder.imgViewIcon).progress(viewHolder.progress).image(SportsOnConstants.BASE_IMAGE_URL+model.getImage());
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
    public void swap(ArrayList<WaitingModel> datas){
        data = datas;
        notifyDataSetChanged();
    }
}
