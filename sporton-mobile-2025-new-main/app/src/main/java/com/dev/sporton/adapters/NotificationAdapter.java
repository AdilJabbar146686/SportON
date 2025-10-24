package com.dev.sporton.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.androidquery.AQuery;
import com.dev.sporton.activity.EventDetails_Activity;
import com.dev.sporton.R;
import com.dev.sporton.activity.RatingOtherUserActivity;
import com.dev.sporton.common.data.Constants;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.model.NotificationModel;

import java.util.ArrayList;


/**
 * Created by Dev on 7/18/15.
 */
public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {
    private static final String TAG = NotificationAdapter.class.getSimpleName();
    private ArrayList<NotificationModel> data;
    Context ctx;
    AQuery aquery;

    public NotificationAdapter(Context context, ArrayList<NotificationModel>  list) {
        this.data = list;
        this.ctx  = context;
        aquery = new AQuery(context);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent,int viewType) {
        // create a new view
        View itemLayoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.notification_inflator, new LinearLayout(ctx));
        // create ViewHolder
        ViewHolder viewHolder = new ViewHolder(itemLayoutView);
        return viewHolder;
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(ViewHolder viewHolder, final int position) {
        // - get data from your itemsData at this position
        // - replace the contents of the view with that itemsData
        NotificationModel model = data.get(position);
        viewHolder.notification.setText(model.getNotification_message());
        aquery.id(viewHolder.img).image(SportsOnConstants.BASE_IMAGE_URL + model.getUser_image());
        // For highlight unread notifications.
        if (model.getNotificationState().equalsIgnoreCase("0")) {
            viewHolder.notification.setTypeface(null, Typeface.BOLD);
        } else {
            viewHolder.notification.setTypeface(null, Typeface.NORMAL);
        }

        // We only trigger detail page when this model have event id.
        viewHolder.notification.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Update notification state, then refresh the Table.
                data.get(position).setNotificationState("1");
                notifyDataSetChanged();
                if (data.get(position).getEvent_id() != null) {
                    SportsOnDataHolder.getInstance().setEvent_id(data.get(position).getEvent_id());
                    if (data.get(position).getNotification_type().equalsIgnoreCase("event_rating")) {
//                        Intent i = new Intent(ctx, OtherUserProfile_Activity.class);
//                        // Add bundle to distinish the different between the message and attend notification type.
//                        Bundle mBundle = new Bundle();
//                        mBundle.putString(common.data.Constants.BUNDLE_KEY_START_RATING_ID, data.get(position).getEvent_caption_id());
//                        i.putExtras(mBundle);
//                        ctx.startActivity(i);
                        // New Rating page:
                        Intent i = new Intent(ctx, RatingOtherUserActivity.class);
                        Bundle mBundle = new Bundle();
                        mBundle.putString(Constants.BUNDLE_KEY_START_RATING_ID, data.get(position).getEvent_caption_id());
                        mBundle.putString(Constants.BUNDLE_KEY_RATING_USER_NAME, data.get(position).getEvent_caption_name());
                        i.putExtras(mBundle);
                        ctx.startActivity(i);

                    } else {
                        Intent i = new Intent(ctx, EventDetails_Activity.class);
                        // Add bundle to distinish the different between the message and attend notification type.
                        Bundle mBundle = new Bundle();
                        if (data.get(position).getNotification_type().equalsIgnoreCase("event_message")) {
                            mBundle.putInt(Constants.BUNDLE_KEY_EVENT_DETAILS_TYPE, Constants.EVENT_DETAILS_TYPE_MESSAGES);
                        } else if ((data.get(position).getNotification_type().equalsIgnoreCase("event_attend"))) {
                            mBundle.putInt(Constants.BUNDLE_KEY_EVENT_DETAILS_TYPE, Constants.EVENT_DETAILS_TYPE_ATTEND);
                        }
                        i.putExtras(mBundle);
                        ctx.startActivity(i);
                    }
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView notification;
        ImageView img;
        public LinearLayout lyContainer;
        public ViewHolder(View itemLayoutView) {
            super(itemLayoutView);
            lyContainer = (LinearLayout) itemLayoutView.findViewById(R.id.lycontiner);
            notification = (TextView) itemLayoutView.findViewById(R.id.notification);
            img = (ImageView)itemLayoutView.findViewById(R.id.user_image);

        }
    }
}
