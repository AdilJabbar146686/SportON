package com.dev.sporton.fragments.event_details;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.androidquery.AQuery;
import com.dev.sporton.activity.EventDetails_Activity;
import com.dev.sporton.R;
import com.dev.sporton.adapters.AttendingAdapter;
import com.dev.sporton.adapters.WaitingAdapter;
import com.dev.sporton.activity.LoginSignup_Activity;
import com.dev.sporton.activity.OtherUserProfile_Activity;
import com.dev.sporton.activity.UserProfileScreen_Activity;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.custom.views.RecyclerItemClickListener;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.Locale;
import de.hdodenhof.circleimageview.CircleImageView;

public class EventDetailsFragment extends Fragment implements View.OnClickListener {
    private static final String TAG = EventDetailsFragment.class.getSimpleName();
    Context ctx;
    MapView mapView;
    GoogleMap map;
    private RecyclerView recyclerView_hor, recyclerView_hor_waiting;
    private TextView set_loc, set_day_date_time, set_type, des, count_attending, count_waiting, set_weather,
            set_captain_name;
    AQuery aquery;
    private CircleImageView captain_image;
    private Button cancel_event;
    // Login Preferences
    SharedPreferences LoginPref;

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        this.ctx = activity;
        aquery = new AQuery(ctx);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.event_detail_fragment, container, false);
        SetLayoutRefrences(view, savedInstanceState);
        return view;
    }

    private void SetLayoutRefrences(View view, Bundle savedInstanceState) {
        recyclerView_hor = (RecyclerView) view.findViewById(R.id.recyclerView_hor);
        recyclerView_hor.addOnItemTouchListener(
                new RecyclerItemClickListener(ctx, new RecyclerItemClickListener.OnItemClickListener() {
                    @Override
                    public void onItemClick(View view, int position) {
                        if (getpreferences() != null && getpreferences().length() > 0) {
                            String profile_id = SportsOnDataHolder.getInstance().getAttend_user_list().get(position)
                                    .getId();
                            if (profile_id.length() == 0) {
                                System.out.println("blank");
                            } else {
                                SportsOnDataHolder.getInstance().setVisitor_id(profile_id);
                                if (getpreferences().equals(profile_id)) {
                                    Intent intent = new Intent(ctx, UserProfileScreen_Activity.class);
                                    startActivity(intent);

                                } else {
                                    Intent intent = new Intent(ctx, OtherUserProfile_Activity.class);
                                    startActivity(intent);
                                }
                            }
                        } else {
                            Intent i = new Intent(ctx, LoginSignup_Activity.class);
                            startActivity(i);
                        }
                    }
                }));

        recyclerView_hor_waiting = (RecyclerView) view.findViewById(R.id.recyclerView_hor_waiting);
        recyclerView_hor_waiting.addOnItemTouchListener(
                new RecyclerItemClickListener(ctx, new RecyclerItemClickListener.OnItemClickListener() {
                    @Override
                    public void onItemClick(View view, int position) {
                        if (getpreferences() != null && getpreferences().length() > 0) {
                            String profile_id = SportsOnDataHolder.getInstance().getWaiting_user_list().get(position)
                                    .getId();
                            SportsOnDataHolder.getInstance().setVisitor_id(profile_id);
                            if (getpreferences().equals(profile_id)) {
                                Intent intent = new Intent(ctx, UserProfileScreen_Activity.class);
                                startActivity(intent);
                            } else {
                                Intent intent = new Intent(ctx, OtherUserProfile_Activity.class);
                                startActivity(intent);
                            }
                        } else {
                            Intent i4 = new Intent(ctx, LoginSignup_Activity.class);
                            startActivity(i4);
                        }
                    }
                }));

        set_loc = (TextView) view.findViewById(R.id.set_loc);
        set_day_date_time = (TextView) view.findViewById(R.id.set_day_date_time);
        set_type = (TextView) view.findViewById(R.id.set_type);
        des = (TextView) view.findViewById(R.id.des);
        count_attending = (TextView) view.findViewById(R.id.count_attending);
        count_waiting = (TextView) view.findViewById(R.id.count_waiting);
        set_weather = (TextView) view.findViewById(R.id.set_weather);
        set_captain_name = (TextView) view.findViewById(R.id.set_captain_name);
        view.findViewById(R.id.captain).setOnClickListener(this);
        captain_image = (CircleImageView) view.findViewById(R.id.captain_image);
        captain_image.setOnClickListener(this);

        mapView = (MapView) view.findViewById(R.id.mapview);
        mapView.onCreate(savedInstanceState);
        mapView.setClickable(true);
        mapView.setFocusable(true);
        mapView.setDuplicateParentStateEnabled(false);
        mapView.getMapAsync(new OnMapReadyCallback() {
            @Override
            public void onMapReady(GoogleMap googleMap) {
                map = googleMap;
                map.setMyLocationEnabled(false);
            }
        });
        try {
            MapsInitializer.initialize(this.getActivity());
        } catch (Exception e) {
            e.printStackTrace();
        }
        cancel_event = (Button) view.findViewById(R.id.cancel_event);
        cancel_event.setOnClickListener(this);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        final double lat = SportsOnDataHolder.getInstance().getLatitude();
        final double lon = SportsOnDataHolder.getInstance().getLongitude();

        CameraPosition position = new CameraPosition.Builder().target(new LatLng(lat, lon)).zoom(17f).tilt(90).build();
        map.animateCamera(CameraUpdateFactory.newCameraPosition(position));

        MarkerOptions marker = new MarkerOptions().position(new LatLng(lat, lon));
        marker.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
        map.addMarker(marker);

        map.setOnMapClickListener(new GoogleMap.OnMapClickListener() {
            @Override
            public void onMapClick(LatLng latLng) {
                try {
                    String eventName = SportsOnDataHolder.getInstance().getEvent_name();
                    String uri = String.format(Locale.ENGLISH, "geo:%f,%f?q=%f,%f(" + eventName + ")", lat, lon, lat,
                            lon);
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                    startActivity(intent);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        set_loc.setText(SportsOnDataHolder.getInstance().getLocation());
        set_day_date_time.setText(SportsOnDataHolder.getInstance().getDate());
        set_weather.setText(SportsOnDataHolder.getInstance().getPlace_weather());
        set_captain_name.setText(SportsOnDataHolder.getInstance().getEvent_captain_name());
        set_type.setText(SportsOnDataHolder.getInstance().getPrice());
        des.setText(SportsOnDataHolder.getInstance().getDescription());
        aquery.id(captain_image)
                .image(SportsOnConstants.BASE_IMAGE_URL + SportsOnDataHolder.getInstance().getEvent_captain_image());

        if (SportsOnDataHolder.getInstance().getAttend_user_list().size() > 0) {
            recyclerView_hor.setHasFixedSize(true);
            count_attending.setText(getCountingMessage());
            final LinearLayoutManager layoutManager = new LinearLayoutManager(ctx);
            layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
            recyclerView_hor.setLayoutManager(layoutManager);
            AttendingAdapter adapter = new AttendingAdapter(ctx,
                    SportsOnDataHolder.getInstance().getAttend_user_list());
            recyclerView_hor.setAdapter(adapter);
            recyclerView_hor.setItemAnimator(new DefaultItemAnimator());
        } else {
            recyclerView_hor.setVisibility(View.INVISIBLE);
            count_attending.setText("Attending List");
        }

        if (SportsOnDataHolder.getInstance().getWaiting_user_list().size() > 0) {
            recyclerView_hor_waiting.setHasFixedSize(true);
            if (SportsOnDataHolder.getInstance().getWaiting_user_list().size() >= SportsOnDataHolder.getInstance()
                    .getEvent_total_players()) {
                count_waiting.setText("Create a new event");
            } else {
                count_waiting.setText(
                        SportsOnDataHolder.getInstance().getWaiting_user_list().size() + " Potential player(s)");
            }
            final LinearLayoutManager layoutManager = new LinearLayoutManager(ctx);
            layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
            recyclerView_hor_waiting.setLayoutManager(layoutManager);
            WaitingAdapter adapter = new WaitingAdapter(ctx, SportsOnDataHolder.getInstance().getWaiting_user_list());
            recyclerView_hor_waiting.setAdapter(adapter);
            recyclerView_hor_waiting.setItemAnimator(new DefaultItemAnimator());
        } else {
            recyclerView_hor_waiting.setVisibility(View.INVISIBLE);
            count_waiting.setText("Potential player(s)");
        }
        if (SportsOnDataHolder.getInstance().getCaptain_id() != null) {
            String event_owner_id = SportsOnDataHolder.getInstance().getCaptain_id();
            String currentUser = getpreferences();
            if (!TextUtils.isEmpty(currentUser) && !TextUtils.isEmpty(event_owner_id)
                    && currentUser.equalsIgnoreCase(event_owner_id)) {
                cancel_event.setVisibility(View.VISIBLE);
            } else {
                cancel_event.setVisibility(View.GONE);
            }
        }

    }

    @Override
    public void onResume() {
        mapView.onResume();
        super.onResume();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mapView.onDestroy();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }

    private String getpreferences() {
        LoginPref = ctx.getSharedPreferences("LoginPref", 0);
        return LoginPref.getString("USER_ID", "");
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.captain || id == R.id.captain_image) {
            if (getpreferences() != null && getpreferences().length() > 0) {
                SportsOnDataHolder.getInstance().setVisitor_id(SportsOnDataHolder.getInstance().getCaptain_id());
                if (getpreferences().equals(SportsOnDataHolder.getInstance().getCaptain_id())) {
                    Intent intent = new Intent(ctx, UserProfileScreen_Activity.class);
                    startActivity(intent);
                } else {
                    Intent intent = new Intent(ctx, OtherUserProfile_Activity.class);
                    startActivity(intent);
                }
            } else {
                Intent i4 = new Intent(ctx, LoginSignup_Activity.class);
                startActivity(i4);
            }
        } else if (id == R.id.cancel_event) {
            new AlertDialog.Builder(getActivity())
                    .setTitle("Cancel Event")
                    .setMessage("Are you sure you want to cancel the event?")
                    .setPositiveButton(android.R.string.yes, (DialogInterface.OnClickListener) (dialog, which) -> {
                        ((EventDetails_Activity) getActivity()).CancelEvent();
                    })
                    .setNegativeButton("Close", null)
                    .show();
        }
    }

    /**
     * Public function for activity to update fragments's view.
     * Within this fragment, only update the fragment's recycler view.
     */
    public void updateAtteingList() {
        getActivity().runOnUiThread(new Runnable() {
            public void run() {
                count_attending.setText(getCountingMessage());
                ((AttendingAdapter) recyclerView_hor.getAdapter())
                        .swap(SportsOnDataHolder.getInstance().getAttend_user_list());
            }
        });
    }

    public String getCountingMessage() {
        int totalSize = SportsOnDataHolder.getInstance().getAttend_user_list().size();
        int availableSpots = 0;
        int attendingUserNumber = 0;
        for (int i = 0; i < totalSize; i++) {
            if (SportsOnDataHolder.getInstance().getAttend_user_list().get(i).getName().equalsIgnoreCase("User")) {
                availableSpots++;
            }
        }
        attendingUserNumber = totalSize - availableSpots;

        String message;
        if (availableSpots == totalSize) {
            message = (availableSpots == 1) ? availableSpots + " spot available" : availableSpots + " spots available";
        } else {
            message = (availableSpots == 1) ? attendingUserNumber + " attending, " + availableSpots + " spot available"
                    : attendingUserNumber + " attending, " + availableSpots + " spots available";
        }
        Log.d(TAG, "TotalSize is:" + totalSize + ". AvailableSize is:" + availableSpots + ". attendingUserNumber is:"
                + attendingUserNumber + ". Message is:" + message);
        return message;
    }

    /**
     * Public function for activity to update fragment's view.
     * Within this fragment, only update the fragment's recycler view.
     */
    public void updateWaitingList() {
        if (SportsOnDataHolder.getInstance().getWaiting_user_list().size() > 0) {
            if (SportsOnDataHolder.getInstance().getWaiting_user_list().size() >= SportsOnDataHolder.getInstance()
                    .getEvent_total_players()) {
                count_waiting.setText("Create a new event");
            } else {
                count_waiting.setText(
                        SportsOnDataHolder.getInstance().getWaiting_user_list().size() + " Potential player(s)");
            }
            recyclerView_hor_waiting.setVisibility(View.VISIBLE);
            if (recyclerView_hor_waiting.getAdapter() == null) {
                recyclerView_hor_waiting.setHasFixedSize(true);
                final LinearLayoutManager layoutManager = new LinearLayoutManager(ctx);
                layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
                recyclerView_hor_waiting.setLayoutManager(layoutManager);
                WaitingAdapter adapter = new WaitingAdapter(ctx,
                        SportsOnDataHolder.getInstance().getWaiting_user_list());
                recyclerView_hor_waiting.setAdapter(adapter);
                recyclerView_hor_waiting.setItemAnimator(new DefaultItemAnimator());
            } else {
                ((WaitingAdapter) recyclerView_hor_waiting.getAdapter())
                        .swap(SportsOnDataHolder.getInstance().getWaiting_user_list());
            }
        } else {
            Log.d(TAG, "updateWaitingList be called and size is 0");
            getActivity().runOnUiThread(new Runnable() {
                public void run() {
                    // something here
                    recyclerView_hor_waiting.setVisibility(View.INVISIBLE);
                    count_waiting.setText("Potential player(s)");
                }
            });
        }
    }
}
