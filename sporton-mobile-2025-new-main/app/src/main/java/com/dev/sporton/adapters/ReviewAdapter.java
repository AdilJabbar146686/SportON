package com.dev.sporton.adapters;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.androidquery.AQuery;
import com.dev.sporton.R;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.model.RatingModel;
import com.dev.sporton.utils.OtherHelper;

import java.util.ArrayList;

import de.hdodenhof.circleimageview.CircleImageView;
/**
 * Created by Dell on 02-09-2015.
 */
public class ReviewAdapter extends  RecyclerView.Adapter<ReviewAdapter.ViewHolder> {

    private ArrayList<RatingModel> data;
    Context ctx;
    AQuery aquery;

    public ReviewAdapter(Context context, ArrayList<RatingModel>  list) {
        this.data = list;
        this.ctx  = context;
        aquery = new AQuery(ctx);
    }


    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent,int viewType) {
        // create a new view
        View itemLayoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.rating_inflator, new LinearLayout(ctx));
        return new ViewHolder(itemLayoutView);
    }
    @Override
    public void onBindViewHolder(ViewHolder viewHolder, int position) {
        // - get data from your itemsData at this position
        // - replace the contents of the view with that itemsData
        RatingModel model = data.get(position);
        viewHolder.txtViewTitle.setText(model.getRating_comment());
        if (model.getRating_add_time()!= null) {
            viewHolder.txtViewRatingDateAndTime.setText(OtherHelper.convertDateAndTime(model.getRating_add_time()));
        } else {
            viewHolder.txtViewRatingDateAndTime.setText("");
        }
        aquery.id(viewHolder.imgViewIcon).image(SportsOnConstants.BASE_IMAGE_URL+model.getUser_image());
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView txtViewTitle, txtViewRatingDateAndTime;
        public CircleImageView imgViewIcon;
        public ViewHolder(View itemLayoutView) {
            super(itemLayoutView);
            txtViewRatingDateAndTime = (TextView) itemLayoutView.findViewById(R.id.rating_date_and_time);
            txtViewTitle = (TextView) itemLayoutView.findViewById(R.id.message);
            imgViewIcon = (CircleImageView) itemLayoutView.findViewById(R.id.user_image);
        }
    }
}
