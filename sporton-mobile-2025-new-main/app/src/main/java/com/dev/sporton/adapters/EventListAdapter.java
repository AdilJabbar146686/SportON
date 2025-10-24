package com.dev.sporton.adapters;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.androidquery.AQuery;
import com.dev.sporton.R;
import com.dev.sporton.activity.EventListingScreen_Activity;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.model.EventListModel;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * Created by dev on 6/9/15.
 */
public class EventListAdapter extends RecyclerView.Adapter<EventListAdapter.ViewHolder> {
    private static final String TAG = EventListAdapter.class.getSimpleName();
    private ArrayList<EventListModel> data;
    Context ctx;
    AQuery aquery;

    // Login Preferences
    SharedPreferences LoginPref;

    public EventListAdapter(Context context, ArrayList<EventListModel> list) {
        this.data = list;
        this.ctx = context;
        aquery = new AQuery(ctx);
        LoginPref = ctx.getSharedPreferences("LoginPref", 0);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // create a new view
        View itemLayoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.eventlist_inflator,
                new LinearLayout(ctx));
        // create ViewHolder
        return new ViewHolder(itemLayoutView);
    }

    // Replace the contents of a view (invoked by the layout manager)
    @Override
    public void onBindViewHolder(final ViewHolder viewHolder, final int position) {
        final EventListModel model = data.get(position);

        // Set title - always show even if empty
        viewHolder.set_title.setText(model.getEvent_title() != null ? model.getEvent_title() : "Untitled Event");

        // Set location - show location name AND distance
        String location = model.getEvent_location();
        String distance = model.getDistance_from_event(); // This now contains distance like "1.2 km away"

        // Build location text
        StringBuilder locationText = new StringBuilder("📍 ");

        if (location != null && !location.isEmpty() && !location.equals("Location TBD")) {
            locationText.append(location);
            // Add distance if available and not zero
            if (distance != null && !distance.equals("0 km away") && !distance.equals(location)) {
                locationText.append(" • ").append(distance);
            }
        } else if (distance != null && !distance.isEmpty()) {
            locationText.append(distance);
        } else {
            locationText.append("Location TBD");
        }

        viewHolder.set_location.setText(locationText.toString());

        // Set category
        viewHolder.category
                .setText(model.getEvent_catagory() != null ? model.getEvent_catagory().toUpperCase() : "GENERAL");

        // Set date and time with fallback
        try {
            if (model.getEvent_start_date() != null && !model.getEvent_start_date().isEmpty()) {
                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date dtStartOK = format.parse(model.getEvent_start_date());

                SimpleDateFormat formatDate = new SimpleDateFormat("dd MMM");
                String finalDay = formatDate.format(dtStartOK);
                viewHolder.set_date.setText(finalDay);

                // Show time range: start - end
                String startTime = model.getStart_time() != null ? model.getStart_time()
                        : DateFormat.getTimeInstance(SimpleDateFormat.SHORT).format(dtStartOK);
                String endTime = model.getEnd_time() != null ? model.getEnd_time() : "";

                if (!endTime.isEmpty()) {
                    viewHolder.set_time.setText("🕒 " + startTime + " - " + endTime);
                } else {
                    viewHolder.set_time.setText("🕒 " + startTime);
                }
            } else {
                viewHolder.set_date.setText("TBD");
                viewHolder.set_time.setText("Time TBD");
            }
        } catch (ParseException e) {
            e.printStackTrace();
            viewHolder.set_date.setText("Date TBD");
            viewHolder.set_time.setText("Time TBD");
        }

        viewHolder.save.setChecked(data.get(position).isSelected());
        viewHolder.save.setTag(data.get(position));

        aquery.id(viewHolder.event_image).progress(viewHolder.progress)
                .image(SportsOnConstants.BASE_IMAGE_URL + model.getEvent_image());

        viewHolder.save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!((EventListingScreen_Activity) ctx).isLoginUser()) {
                    Toast.makeText(ctx, ctx.getResources().getString(R.string.error_message_not_login_user),
                            Toast.LENGTH_SHORT).show();
                    ((EventListingScreen_Activity) ctx).goToLoginSignup_Activity();
                    // TEMPORARY: Disabled for testing - uncomment for production
                    // } else if (!((EventListingScreen_Activity) ctx).isActivedUser()) {
                    // Toast.makeText(ctx,
                    // ctx.getResources().getString(R.string.error_message_not_active_user),
                    // Toast.LENGTH_SHORT).show();
                } else {
                    CheckBox cb = (CheckBox) v;
                    EventListModel contact = (EventListModel) cb.getTag();
                    contact.setSelected(cb.isChecked());
                    data.get(position).setSelected(cb.isChecked());
                    if (cb.isChecked()) {
                        SportsOnDataHolder.getInstance().setLike_unlike("0");
                        ((EventListingScreen_Activity) ctx).SaveEvent(data.get(position).getEvent_id());
                    } else {
                        SportsOnDataHolder.getInstance().setLike_unlike("1");
                        ((EventListingScreen_Activity) ctx).SaveEvent(data.get(position).getEvent_id());
                    }
                }
            }
        });

        viewHolder.share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ctx instanceof EventListingScreen_Activity) {
                    if (!((EventListingScreen_Activity) ctx).isLoginUser()) {
                        Toast.makeText(ctx, ctx.getResources().getString(R.string.error_message_not_login_user),
                                Toast.LENGTH_SHORT).show();
                        ((EventListingScreen_Activity) ctx).goToLoginSignup_Activity();
                        // TEMPORARY: Disabled for testing - uncomment for production
                        // } else if (!((EventListingScreen_Activity) ctx).isActivedUser()) {
                        // Toast.makeText(ctx,
                        // ctx.getResources().getString(R.string.error_message_not_active_user),
                        // Toast.LENGTH_SHORT).show();
                    } else {
                        // Keep the event id for the future share to filter out the owner of the shared
                        // event.
                        SportsOnDataHolder.getInstance().setEvent_id(model.getEvent_id());
                        SportsOnDataHolder.getInstance().setShare_event_create_id(model.getCreater_id());
                        ((EventListingScreen_Activity) ctx).SocialSharingOfEvent(v,
                                SportsOnConstants.BASE_IMAGE_URL + data.get(position).getEvent_image(),
                                data.get(position).getEvent_title());
                    }
                }
            }
        });

        viewHolder.event_image.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!((EventListingScreen_Activity) ctx).isLoginUser()) {
                    Toast.makeText(ctx, ctx.getResources().getString(R.string.error_message_not_login_user),
                            Toast.LENGTH_SHORT).show();
                    ((EventListingScreen_Activity) ctx).goToLoginSignup_Activity();
                    // TEMPORARY: Disabled for testing - uncomment for production
                    // } else if (!((EventListingScreen_Activity) ctx).isActivedUser()) {
                    // Toast.makeText(ctx,
                    // ctx.getResources().getString(R.string.error_message_not_active_user),
                    // Toast.LENGTH_SHORT).show();
                } else {
                    SportsOnDataHolder.getInstance().setEvent_id(data.get(position).getEvent_id());
                    ((EventListingScreen_Activity) ctx).goToEventDetails_Activity();
                }
            }
        });

    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView set_date, set_title, set_location, set_time, category;
        ImageView event_image;
        Button share;
        ProgressBar progress;
        CheckBox save;

        public ViewHolder(View itemLayoutView) {
            super(itemLayoutView);
            set_date = (TextView) itemLayoutView.findViewById(R.id.set_date);
            set_title = (TextView) itemLayoutView.findViewById(R.id.set_title);
            set_location = (TextView) itemLayoutView.findViewById(R.id.set_location);
            set_time = (TextView) itemLayoutView.findViewById(R.id.set_time);
            category = (TextView) itemLayoutView.findViewById(R.id.category);
            progress = (ProgressBar) itemLayoutView.findViewById(R.id.progress);
            share = (Button) itemLayoutView.findViewById(R.id.share);
            save = (CheckBox) itemLayoutView.findViewById(R.id.save);
            event_image = (ImageView) itemLayoutView.findViewById(R.id.event_image);
        }
    }

    // private String convertStartTime(String originalStartTime) {
    // SimpleDateFormat sdfFormatFromString = new SimpleDateFormat("yyyy-MM-dd'
    // 'HH:mm:ss"); // For get date from string.
    // SimpleDateFormat sdfTime = new SimpleDateFormat("h:mm aa"); // For retrieve
    // time.
    // try {
    // Date date = sdfFormatFromString.parse(originalStartTime);
    // return sdfTime.format(date);
    // } catch (ParseException e) {
    // // TODO Auto-generated catch block
    // e.printStackTrace();
    // }
    // return "";
    // }
}
