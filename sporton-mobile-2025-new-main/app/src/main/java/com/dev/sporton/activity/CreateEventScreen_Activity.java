package com.dev.sporton.activity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.ContextMenu;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.view.animation.ScaleAnimation;
import android.view.animation.Transformation;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.SimpleAdapter;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.androidquery.AQuery;
import com.dev.sporton.R;
import com.dev.sporton.adapters.InviteFriendzAdapter;
//import com.google.android.gms.maps.model.LatLng;
import com.dev.sporton.common.data.Constants;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.custom.views.PlaceJSONParser;
import com.dev.sporton.custom.views.SportsOnAutoCompleteTextView;
import com.dev.sporton.model.CatagoryModelClass;
import com.dev.sporton.model.EventListModel;
import com.dev.sporton.model.InviteFriendsModel;
import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.ApiResponseFetcher;
import com.dev.sporton.networking.MultipartUtility;
import com.dev.sporton.utils.StorageHelper;
import com.dev.sporton.utils.UtilsImageProcess;
import com.google.android.gms.maps.model.LatLng;
import com.soundcloud.android.crop.Crop;
//import com.fourmob.datetimepicker.date.DatePickerDialog;
//import com.sleepbot.datetimepicker.time.RadialPickerLayout;
//import com.sleepbot.datetimepicker.time.TimePickerDialog;

import java.util.Calendar;

import android.provider.MediaStore;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import android.util.Log;

public class CreateEventScreen_Activity extends AppCompatActivity implements View.OnClickListener, ApiResponseFetcher,
        AdapterView.OnItemClickListener, RadioGroup.OnCheckedChangeListener {
    Context create_event_ctx = CreateEventScreen_Activity.this;
    private static final String TAG = CreateEventScreen_Activity.class.getName();
    // Obtain Server key from https://code.google.com/apis/console
    protected final String key = "key=AIzaSyBYl3dLHCDrZybdfaBDEewQsdUCvDGyKwg";// + getString(R.string.places_api_key);

    private ImageButton take_picture;
    private RadioGroup games;
    ApiCaller request;
    private ArrayList<CatagoryModelClass> All_Category_List = new ArrayList<>();
    private ArrayList<CatagoryModelClass> Category_List = new ArrayList<>();
    private ArrayList<InviteFriendsModel> Friend_List = new ArrayList<>();

    // Event Image Variables
    private static final int CAMERA_CAPTURE_IMAGE_REQUEST_CODE = 100;
    private static int RESULT_LOAD_IMG = 111;
    private static final int REQUEST_MAP_LOCATION = 200;
    private ImageView banner_image;

    PlacesTask placesTask;
    ParserTask parserTask;

    // Submit Event Variables
    private EditText title, description, start_date, enter_price, edt_players, endDate;
    private SportsOnAutoCompleteTextView location;
    private String category_id = "", user_id = "";

    // Response Variable
    private String ResponseFromServer;

    // Login Preferences
    SharedPreferences LoginPref;

    LinearLayout panel1;
    View openLayout;
    Button select_params;
    private String FilePath = "";

    // Invite Friends Module
    ImageButton btn_get_friends;
    PopupWindow pwindo;
    private ScrollView scroll;

    private Spinner drop_privacy, drop_gender;
    private Button btn_submit;
    private String privacy = "", gender = "3", skill_level = "", event_start_date_and_time = "",
            event_end_date_and_time = "", event_rating_date_and_time = "";
    Calendar calendar = Calendar.getInstance();
    public DatePickerDialog datePickerDialog;
    public TimePickerDialog timePickerDialog;
    public static final String DATEPICKER_TAG = "datepicker";
    public static final String TIMEPICKER_TAG = "timepicker";
    // Camera take picture use.
    String path = "";

    // Using to distinish the different between creat_event and edit_event.
    // 0: create event.
    // 1: edit event.
    int type = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_event_screen);

        // Places.initialize(getApplicationContext(),
        // "AIzaSyBYl3dLHCDrZybdfaBDEewQsdUCvDGyKwg");

        // TODO: TO replace
        // datePickerDialog = DatePickerDialog.newInstance(this,
        // calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
        // calendar.get(Calendar.DAY_OF_MONTH));
        // datePickerDialog.setOnDateSetListener(this);
        // timePickerDialog = TimePickerDialog.newInstance(this,
        // calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false,
        // false);
        // timePickerDialog.setOnTimeSetListener(this);
        SetLayoutReferences();

        // Check if the activity is created for edit event purpose. Then we should
        // populate all field with the detail event data.
        if (isForEditEvent()) {
            user_id = SportsOnDataHolder.getInstance().getCaptain_id();

            // 1. Setup event image.
            AQuery aquery = new AQuery(create_event_ctx);
            aquery.id(banner_image)
                    .image(SportsOnConstants.BASE_IMAGE_URL + SportsOnDataHolder.getInstance().getEvent_image());
            // 2. Setup the event title.
            title.setText(SportsOnDataHolder.getInstance().getEvent_name());
            // 3. Setup the descfription.
            description.setText(SportsOnDataHolder.getInstance().getDescription());

            // 4. Setup the event start date and time.
            event_start_date_and_time = SportsOnDataHolder.getInstance().getEvent_start_date();
            event_end_date_and_time = SportsOnDataHolder.getInstance().getEvent_end_date();
            event_rating_date_and_time = SportsOnDataHolder.getInstance().getEvent_rating_date();
            start_date.setText(SportsOnDataHolder.getInstance().getEvent_start_date());
            // 5. Setup the location.
            location.setText(SportsOnDataHolder.getInstance().getLocation());
            // 6. Setup the total player.
            edt_players.setText("" + SportsOnDataHolder.getInstance().getEvent_total_players());
            // 7. Setup the price.
            enter_price.setText(SportsOnDataHolder.getInstance().getEvent_prices());
            // 8. Setup the gender.
            int genderFrom = SportsOnDataHolder.getInstance().getEvent_gender();
            genderFrom = genderFrom;
            if (genderFrom == 3) {
                drop_gender.setSelection(0);
            } else {
                drop_gender.setSelection(genderFrom);
            }
            // 9. Setup the category be checked.
            category_id = SportsOnDataHolder.getInstance().getEvent_category_id();
            String category = SportsOnDataHolder.getInstance().getEvent_category();
            int count = games.getChildCount();
            for (int i = 0; i < count; i++) {
                RadioButton o = (RadioButton) games.getChildAt(i);
                if (o.getText().toString().equalsIgnoreCase(category)) {
                    o.setChecked(true);
                    break;
                }
            }
            // 10. Setup the privacy.
            if (SportsOnDataHolder.getInstance().getEvent_privacy().equalsIgnoreCase("Public")) {
                drop_privacy.setSelection(0);
            } else if (SportsOnDataHolder.getInstance().getEvent_privacy().equalsIgnoreCase("Friends Only")) {
                drop_privacy.setSelection(1);
            }
            privacy = drop_privacy.getSelectedItem().toString();
            // 11. Update the submit button text to save.
            btn_submit.setText("Save");
        }

    }

    private void SetLayoutReferences() {
        LoginPref = create_event_ctx.getSharedPreferences("LoginPref", 0);
        calendar = Calendar.getInstance();
        calendar.add(Calendar.YEAR, 1);

        findViewById(R.id.select_start_date).setOnClickListener(this);
        findViewById(R.id.create_event_bck_btn).setOnClickListener(this);
        findViewById(R.id.title_new_event).setOnClickListener(this);

        take_picture = (ImageButton) findViewById(R.id.take_picture);
        take_picture.setOnClickListener(this);
        registerForContextMenu(take_picture);

        btn_submit = (Button) findViewById(R.id.submit_new_event);
        btn_submit.setOnClickListener(this);
        // Initially disable until form is complete
        updateSubmitButtonState();

        scroll = (ScrollView) findViewById(R.id.scroll);
        start_date = (EditText) findViewById(R.id.start_date);
        endDate = (EditText) findViewById(R.id.endDate);
        location = (SportsOnAutoCompleteTextView) findViewById(R.id.location);
        start_date.setOnClickListener(this);
        endDate.setOnClickListener(this);
        title = (EditText) findViewById(R.id.title);
        description = (EditText) findViewById(R.id.description);
        banner_image = (ImageView) findViewById(R.id.banner_image);
        games = (RadioGroup) findViewById(R.id.games_create_event_activity);
        games.setOnCheckedChangeListener(this);

        // Add text watchers to update button state
        title.addTextChangedListener(formWatcher);
        location.addTextChangedListener(formWatcher);
        start_date.addTextChangedListener(formWatcher);

        panel1 = (LinearLayout) findViewById(R.id.panel1);
        select_params = (Button) findViewById(R.id.select_params);
        select_params.setOnClickListener(this);

        btn_get_friends = (ImageButton) findViewById(R.id.btn_get_friends);
        btn_get_friends.setOnClickListener(this);

        // Map button for location selection
        findViewById(R.id.btn_select_location_map).setOnClickListener(this);

        findViewById(R.id.invite_friends_title).setOnClickListener(this);

        drop_privacy = (Spinner) findViewById(R.id.drop_privacy);
        drop_gender = (Spinner) findViewById(R.id.drop_gender);
        enter_price = (EditText) findViewById(R.id.etPrice);
        edt_players = (EditText) findViewById(R.id.et_min_players);
        edt_players.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus && !isValidOfPlayers()) {
                    edt_players.setText("1");
                    Toast.makeText(create_event_ctx, getResources().getString(R.string.error_message_play_number_limit),
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
        /**
         * In order to reduce the space between spinner dropdown items,
         * we must custom the spinner layout for the 5 spinners as below codes did.
         */

        drop_privacy.setOnItemSelectedListener(myListener);
        ArrayAdapter<CharSequence> privacyAdapter = ArrayAdapter.createFromResource(
                this, R.array.privacy_arrays, R.layout.spinner_layout);
        privacyAdapter.setDropDownViewResource(R.layout.spinner_layout);
        drop_privacy.setAdapter(privacyAdapter);

        drop_gender.setOnItemSelectedListener(myListener);
        ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(
                this, R.array.gender_arrays, R.layout.spinner_layout);
        genderAdapter.setDropDownViewResource(R.layout.spinner_layout);
        drop_gender.setAdapter(genderAdapter);

        try {
            Map<String, String> params = new HashMap<>();
            user_id = LoginPref.getString("USER_ID", "");
            params.put("user_id", user_id);
            request = new ApiCaller(this, create_event_ctx);
            request.PostDataToServer(SportsOnConstants.CATAGORIES_LIST_URL, params);
        } catch (Exception e) {
            e.printStackTrace();
        }

        location.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                placesTask = new PlacesTask();
                placesTask.execute(s.toString());
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        /**
         * Since the former Evenetlisting page alreday retrieced all sprots categories,
         * then we only need to setup radiobutton here.
         */
        SetCateGoriesToView();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.start_date || id == R.id.select_start_date) {
            // TODO: To replace
            // datePickerDialog.setYearRange(2014, 2028);
            // datePickerDialog.setCloseOnSingleTapDay(true);
            // datePickerDialog.show(getSupportFragmentManager(), DATEPICKER_TAG);
            final Calendar currentDate = Calendar.getInstance();
            Calendar date = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(CreateEventScreen_Activity.this,
                    new DatePickerDialog.OnDateSetListener() {
                        @Override
                        public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                            TimePickerDialog mTimePicker;
                            Calendar mcurrentTime = Calendar.getInstance();
                            int hour = mcurrentTime.get(Calendar.HOUR_OF_DAY);
                            int minute = mcurrentTime.get(Calendar.MINUTE);
                            mTimePicker = new TimePickerDialog(CreateEventScreen_Activity.this,
                                    new TimePickerDialog.OnTimeSetListener() {
                                        @Override
                                        public void onTimeSet(TimePicker timePicker, int selectedHour,
                                                int selectedMinute) {
                                            start_date.setText(String.valueOf(year) + "-" +
                                                    String.format("%02d", monthOfYear + 1) + "-"
                                                    + String.format("%02d", dayOfMonth) + " "
                                                    + String.format("%02d", selectedHour) + ":"
                                                    + String.format("%02d", selectedMinute) + ":00");
                                            event_start_date_and_time = start_date.getText().toString();
                                        }
                                    }, hour, minute, true);
                            mTimePicker.setTitle("Select Time");
                            mTimePicker.show();
                        }
                    }, currentDate.get(Calendar.YEAR), currentDate.get(Calendar.MONTH), currentDate.get(Calendar.DATE));
            datePickerDialog.show();
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        } else if (id == R.id.endDate) {
            final Calendar currentEndDate = Calendar.getInstance();
            Calendar endDateCalendar = Calendar.getInstance();
            DatePickerDialog dpd = new DatePickerDialog(CreateEventScreen_Activity.this,
                    new DatePickerDialog.OnDateSetListener() {
                        @Override
                        public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                            TimePickerDialog mTimePicker;
                            Calendar mcurrentTime = Calendar.getInstance();
                            int hour = mcurrentTime.get(Calendar.HOUR_OF_DAY);
                            int minute = mcurrentTime.get(Calendar.MINUTE);
                            mTimePicker = new TimePickerDialog(CreateEventScreen_Activity.this,
                                    new TimePickerDialog.OnTimeSetListener() {
                                        @Override
                                        public void onTimeSet(TimePicker timePicker, int selectedHour,
                                                int selectedMinute) {
                                            endDate.setText(String.valueOf(year) + "-" +
                                                    String.format("%02d", monthOfYear + 1) + "-"
                                                    + String.format("%02d", dayOfMonth) + " "
                                                    + String.format("%02d", selectedHour) + ":"
                                                    + String.format("%02d", selectedMinute) + ":00");
                                            event_end_date_and_time = endDate.getText().toString();
                                        }
                                    }, hour, minute, true);
                            mTimePicker.setTitle("Select Time");
                            mTimePicker.show();
                        }
                    }, currentEndDate.get(Calendar.YEAR), currentEndDate.get(Calendar.MONTH),
                    currentEndDate.get(Calendar.DATE));
            dpd.show();
            dpd.getDatePicker().setMinDate(System.currentTimeMillis());
        } else if (id == R.id.take_picture) {
            openContextMenu(take_picture);
        } else if (id == R.id.btn_select_location_map) {
            // Open map location picker dialog
            openMapLocationPicker();
        } else if (id == R.id.submit_new_event) {
            // kevin test purpose:
            // isValidLocation(location.getText().toString());

            user_id = LoginPref.getString("USER_ID", "");
            if (title.getText().toString().length() == 0) {
                Toast.makeText(create_event_ctx, "Please Enter Title!", Toast.LENGTH_SHORT).show();
            } else if (description.getText().toString().length() == 0) {
                Toast.makeText(create_event_ctx, "Please Enter Description!", Toast.LENGTH_SHORT).show();
            } else if (category_id.length() == 0) {
                Toast.makeText(create_event_ctx, "Please Select Category!", Toast.LENGTH_SHORT).show();
            } else if (location.getText().toString().length() == 0) {
                Toast.makeText(create_event_ctx, "Please Select Location!", Toast.LENGTH_SHORT).show();
            } else if (start_date.length() == 0) {
                Toast.makeText(create_event_ctx, "Please Select Start Date!", Toast.LENGTH_SHORT).show();
                // TEMPORARY: Disabled date validation for testing
                // } else if (!startDateIsValid()) {
                // start_date.setText("");
                // Toast.makeText(create_event_ctx,
                // getResources().getString(R.string.error_message_time_conflict_with_already_have_events),
                // Toast.LENGTH_SHORT).show();
            } else if (!isValidOfPlayers()) {
                edt_players.setText("1");
                Toast.makeText(create_event_ctx, getResources().getString(R.string.error_message_play_number_limit),
                        Toast.LENGTH_SHORT).show();
            } else {
                new SubmitData().execute();
            }
        } else if (id == R.id.select_params) {
            HideOthers(v);
        } else if (id == R.id.invite_friends_title || id == R.id.btn_get_friends) {
            if (Friend_List.size() > 0) {
                // Hidden the soft key automatic.
                getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
                GetFriendsFromServer();
            } else {
                Toast.makeText(create_event_ctx, "You have no friends!", Toast.LENGTH_SHORT).show();
            }
        } else if (id == R.id.cancel) {
            pwindo.dismiss();
        } else if (id == R.id.ok_invite) {
            pwindo.dismiss();
        } else if (id == R.id.title_new_event || id == R.id.create_event_bck_btn) {
            CreateEventScreen_Activity.this.finish();
            /*
             * case R.id.forward:
             * hsv.scrollTo(0, hsv.getMaxScrollAmount());
             * break;
             * 
             * case R.id.back:
             * hsv.scrollTo(hsv.getScrollX() + 30, hsv.getScrollY());
             * break;
             */
            // }else{
            // Toast.makeText(create_event_ctx, "Please Enter Price!",
            // Toast.LENGTH_SHORT).show();
            // }
            // break;

        }
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.add(0, v.getId(), 0, "Camera");
        menu.add(0, v.getId(), 0, "Gallery");
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        if (item.getTitle() == "Camera") {
            try {
                path = UtilsImageProcess.getSavePath();
                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                intent.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(new File(path)));
                startActivityForResult(intent, CAMERA_CAPTURE_IMAGE_REQUEST_CODE);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (item.getTitle() == "Gallery") {
            Crop.pickImage(this);
        } else {
            return false;
        }
        return true;
    }

    @Override
    public void onSuccess(JSONObject obj) {
        if (obj != null) {
            if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                JSONArray arr = obj.optJSONArray("categories");
                if (arr != null && arr.length() > 0) {
                    Category_List.clear();
                    All_Category_List.clear();

                    for (int k = 0; k < arr.length(); k++) {
                        JSONObject cat_obj = arr.optJSONObject(k);
                        CatagoryModelClass model = new CatagoryModelClass();
                        model.setCatagory_id(cat_obj.optString("category_id"));
                        model.setCatagory_name(cat_obj.optString("category_name"));
                        model.setCatagory_icon(cat_obj.optString("category_icon"));
                        Category_List.add(model);
                        All_Category_List.add(model);
                    }

                    Log.d(TAG, "Categories loaded from API: " + Category_List.size());

                    // Store in SportsOnDataHolder for other screens
                    SportsOnDataHolder.getInstance().setCategoryList(All_Category_List);

                    // NOW DISPLAY THEM!
                    initRadioCategoryToViewforAllSportsCategory();
                }

                JSONArray fri_arr = obj.optJSONArray("friends");
                if (fri_arr != null && fri_arr.length() > 0) {
                    for (int h = 0; h < fri_arr.length(); h++) {
                        JSONObject fr_obj = fri_arr.optJSONObject(h);
                        InviteFriendsModel fr_model = new InviteFriendsModel();
                        fr_model.setId(fr_obj.optString("user_id"));
                        fr_model.setName(fr_obj.optString("user_name"));
                        fr_model.setImage(fr_obj.optString("user_image"));
                        fr_model.setSex(fr_obj.optString("user_sex"));
                        Friend_List.add(fr_model);
                    }
                }
            }
        } else {
            Toast.makeText(create_event_ctx, "Server Error!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onError(Object error) {
    }

    private void SetCateGoriesToView() {
        // Get categories from SportsOnDataHolder
        All_Category_List = SportsOnDataHolder.getInstance().getCategoryList();

        Log.d(TAG, "SetCateGoriesToView - Category list size: " + All_Category_List.size());

        // If empty, categories weren't loaded yet - fetch them now
        if (All_Category_List == null || All_Category_List.size() == 0) {
            Log.d(TAG, "Categories not loaded, fetching from API...");
            // Categories will be loaded in onSuccess callback
            // initRadioCategoryToViewforAllSportsCategory will be called after API response
            return;
        }

        // Move Others item to the last one
        for (int j = 0; j < All_Category_List.size(); j++) {
            if (All_Category_List.get(j).getCatagory_name().equalsIgnoreCase("Others")) {
                // Move the available one to the last items of All_Category_List
                CatagoryModelClass itemToMove = All_Category_List.get(j);
                int index = All_Category_List.indexOf(itemToMove);
                All_Category_List.remove(index);
                All_Category_List.add(itemToMove);
                break;
            }
        }
        initRadioCategoryToViewforAllSportsCategory();
    }

    /**
     * New Solution for create events pages.
     */
    private void initRadioCategoryToViewforAllSportsCategory() {
        if (All_Category_List.size() > 0) {
            for (int i = 0; i < All_Category_List.size(); i++) {
                LayoutInflater inflater = LayoutInflater.from(create_event_ctx);
                View radioButtonView = inflater.inflate(R.layout.radiogroup_inflator, null);
                RadioButton button = (RadioButton) radioButtonView.findViewById(R.id.radio_button);
                button.setId(i);
                button.setText(All_Category_List.get(i).getCatagory_name());

                StateListDrawable stalistDrawable = new StateListDrawable();
                int checked = android.R.attr.state_checked;
                Drawable checkedDrable;
                Drawable uncheckedDrable;
                String imageNameUnchecked = "";
                String imageNameChecked = "";
                imageNameUnchecked = All_Category_List.get(i).getCatagory_icon().toLowerCase().replace(".png", "")
                        .trim();
                imageNameChecked = All_Category_List.get(i).getCatagory_icon().toLowerCase().replace(".png", "1")
                        .trim();
                int uncheckedResourceId = create_event_ctx.getResources().getIdentifier(imageNameUnchecked, "drawable",
                        create_event_ctx.getPackageName());
                int checkedResourceId = create_event_ctx.getResources().getIdentifier(imageNameChecked, "drawable",
                        create_event_ctx.getPackageName());

                // Load drawable icons - with fallback if not found
                try {
                    if (uncheckedResourceId != 0 && checkedResourceId != 0) {
                        // Icons found - use them
                        checkedDrable = getResources().getDrawable(checkedResourceId, create_event_ctx.getTheme());
                        uncheckedDrable = getResources().getDrawable(uncheckedResourceId, create_event_ctx.getTheme());
                        stalistDrawable.addState(new int[] { checked }, checkedDrable);
                        stalistDrawable.addState(new int[] { -checked }, uncheckedDrable);
                        button.setCompoundDrawablesWithIntrinsicBounds(null, stalistDrawable, null, null);
                    } else {
                        // Icons not found - use default or no icon
                        Log.d(TAG, "Icon not found for: " + imageNameUnchecked + ", using text only");
                        // Just show text without icon
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error loading category icon: " + e.getMessage());
                    // Continue without icon
                }
                games.addView(button);
            }
        }
    }

    // Setting File Path
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // New Solution.
        if (requestCode == CAMERA_CAPTURE_IMAGE_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                Bitmap bitmap = UtilsImageProcess.getSmallBitmap(path);
                // Within some variants android phones, the camera will rotate the image,
                // therefore we should rotate back
                // according by the exif file's information.
                ExifInterface ei = null;
                try {
                    ei = new ExifInterface(path);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                int orientation = ei.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);

                switch (orientation) {
                    case ExifInterface.ORIENTATION_ROTATE_90:
                        bitmap = RotateBitmap(bitmap, 90);
                        break;
                    case ExifInterface.ORIENTATION_ROTATE_180:
                        bitmap = RotateBitmap(bitmap, 180);
                        break;
                    // etc.
                }
                Uri source = UtilsImageProcess.saveBitmap(bitmap, "/event.jpg");

                beginCrop(source);
            }
        }
        // Handle map location picker result
        else if (requestCode == REQUEST_MAP_LOCATION && resultCode == Activity.RESULT_OK && data != null) {
            double latitude = data.getDoubleExtra("latitude", 0.0);
            double longitude = data.getDoubleExtra("longitude", 0.0);
            String address = data.getStringExtra("address");

            // Set location text field
            if (address != null && !address.isEmpty()) {
                location.setText(address);
            }

            // Store coordinates
            SportsOnDataHolder.getInstance().setEvent_latitude(latitude);
            SportsOnDataHolder.getInstance().setEvent_longitude(longitude);

            // Update button state
            updateSubmitButtonState();

            Log.d(TAG, String.format("Location selected: %s (%.6f, %.6f)", address, latitude, longitude));
            Toast.makeText(create_event_ctx, "Location selected: " + address, Toast.LENGTH_SHORT).show();
        }
        // Handle crop feature.
        else if (requestCode == Crop.REQUEST_PICK && resultCode == RESULT_OK) {
            beginCrop(data.getData());
        } else if (requestCode == Crop.REQUEST_CROP) {
            handleCrop(resultCode, data);
        } else {
            Toast.makeText(create_event_ctx, "Try Again!!", Toast.LENGTH_SHORT).show();
        }
    }

    private void beginCrop(Uri source) {
        String destPath = "";
        if (StorageHelper.isExternalStorageReadableAndWritable()) {
            destPath = Environment.getExternalStorageDirectory() + UtilsImageProcess.packageLocation;
            Log.d(TAG, "beginCrop external storage is ready, destPath is:" + destPath);
        } else {
            File cacheDir = getCacheDir();
            destPath = cacheDir.getPath();
            Log.d(TAG, "beginCrop external storage is not ready and destPath is:" + destPath);
        }

        Uri destination = Uri.fromFile(new File(destPath, "event.jpg"));
        Crop.of(source, destination).withAspect(16, 9).start(this);
    }

    private void handleCrop(int resultCode, Intent result) {
        if (resultCode == RESULT_OK) {
            // 1st, update imageView, at the very begining, we should clear up the URI
            // information.
            banner_image.setImageURI(null);
            banner_image.setImageURI(Crop.getOutput(result));

            // 2nd, update object, then save all data to backend.
            try {
                Bitmap bmp = MediaStore.Images.Media.getBitmap(create_event_ctx.getContentResolver(),
                        Crop.getOutput(result)); // load image from URI
                FilePath = UtilsImageProcess.getPath(bmp, "/event.jpg");
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (resultCode == Crop.RESULT_ERROR) {
            Toast.makeText(this, Crop.getError(result).getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public static Bitmap RotateBitmap(Bitmap source, float angle) {
        Matrix matrix = new Matrix();
        matrix.postRotate(angle);
        return Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        banner_image = null;
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

    }

    /**
     * The implement function of DatePickerDialog.OnDateSetListener
     *
     * @param datePickerDialog
     * @param year
     * @param month
     * @param day
     */
    // TODO: TO replace
    // @Override
    // public void onDateSet(DatePickerDialog datePickerDialog, int year, int month,
    // int day) {
    // calendar.set(Calendar.YEAR, year);
    // calendar.set(Calendar.MONTH, month);
    // calendar.set(Calendar.DAY_OF_MONTH, day);
    // timePickerDialog.setCloseOnSingleTapMinute(false);
    // timePickerDialog.show(getSupportFragmentManager(), TIMEPICKER_TAG);
    // }

    /**
     * The implement function of TimePickerDialog.OnTimeSetListener
     *
     * @param view
     * @param hourOfDay
     * @param minute
     */
    // TODO: replace
    // @Override
    // public void onTimeSet(RadialPickerLayout view, int hourOfDay, int minute) {
    // calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
    // calendar.set(Calendar.MINUTE, minute);
    //
    // SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
    // Locale.ENGLISH);
    //
    // if (calendar.getTime().before(new Date())) {
    // Toast.makeText(create_event_ctx,
    // getResources().getString(R.string.error_message_incorrect_time),
    // Toast.LENGTH_SHORT).show();
    // } else {
    //
    // event_start_date_and_time = sdf.format(calendar.getTime());
    //
    // calendar.add(Calendar.HOUR_OF_DAY, 2);
    //
    // event_rating_date_and_time = sdf.format(calendar.getTime());
    //
    // calendar.add(Calendar.HOUR_OF_DAY, 3);
    //
    // event_end_date_and_time = sdf.format(calendar.getTime());
    //
    // updateTime(hourOfDay, minute);
    // }
    // Log.d(TAG, "SportON, start time is:" + event_start_date_and_time);
    //// Log.d(TAG, "SportON, end time is:" + event_end_date_and_time);
    //// Log.d(TAG, "SportON, rating time is:" + event_rating_date_and_time);
    // }

    // **********************************************************************************************//
    // Using the google map Geocoding API to search place result.
    private class PlacesTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... place) {
            // For storing data from web service
            String data = "";
            String input = "";
            try {
                input = "input=" + URLEncoder.encode(place[0], "utf-8");
            } catch (UnsupportedEncodingException e1) {
                e1.printStackTrace();
            }
            // place type to be searched
            // String types = "types=geocode";
            // Sensor enabled
            String sensor = "sensor=true";
            // Building the parameters to the web service
            // String parameters = input + "&" + types + "&" + key + "&" + sensor;
            String parameters = input + "&" + key + "&" + sensor;
            // Output format
            String output = "json";
            // Building the url to the web service
            String url = "https://maps.googleapis.com/maps/api/place/autocomplete/" + output + "?" + parameters;
            try {
                // Fetching the data from we service
                data = downloadUrl(url);
            } catch (Exception e) {
                Log.d(TAG, "SportsOn Background Task" + e.toString());
            }
            return data;
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            // Creating ParserTask
            parserTask = new ParserTask();
            // Starting Parsing the JSON string returned by Web Service
            parserTask.execute(result);
        }
    }

    /**
     * A class to parse the Google Places in JSON format
     */
    private class ParserTask extends AsyncTask<String, Integer, List<HashMap<String, String>>> {
        JSONObject jObject;

        @Override
        protected List<HashMap<String, String>> doInBackground(String... jsonData) {
            List<HashMap<String, String>> places = null;
            PlaceJSONParser placeJsonParser = new PlaceJSONParser();
            try {
                jObject = new JSONObject(jsonData[0]);
                places = placeJsonParser.parse(jObject);
                Log.d(TAG, "kevin the places is:" + places);
            } catch (Exception e) {
                Log.d(TAG, "SportsOn exceptions is: " + e.toString());
            }
            return places;
        }

        @Override
        protected void onPostExecute(List<HashMap<String, String>> result) {
            if (result == null) {
                return;
            }
            String[] from = new String[] { "description" };
            int[] to = new int[] { android.R.id.text1 };
            SimpleAdapter adapter = new SimpleAdapter(getBaseContext(), result, android.R.layout.simple_list_item_1,
                    from, to);
            location.setAdapter(adapter);
            adapter.notifyDataSetChanged();
        }
    }

    /**
     * A method to download json data from url
     */
    private String downloadUrl(String strUrl) throws IOException {
        String data = "";
        try {
            URL url = new URL(strUrl);
            // Creating an http connection to communicate with url
            HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
            // Connecting to url
            urlConnection.connect();
            // Reading data from url
            InputStream iStream = urlConnection.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(iStream));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            data = sb.toString();
            br.close();
        } catch (Exception e) {
            Log.d(TAG, "SportsOn downloadURL exception happened!");
            e.printStackTrace();
        }
        return data;
    }

    // Send Event Data
    private void SendCreateEventDataToSportsOnServer() {
        try {
            MultipartUtility multipart = new MultipartUtility(SportsOnConstants.CREATE_EVENTS_URL, "UTF-8");
            multipart.addFormField("event_title", title.getText().toString());
            multipart.addFormField("event_description", description.getText().toString());
            multipart.addFormField("user_id", user_id);
            multipart.addFormField("category_id", category_id);
            multipart.addFormField("event_location", location.getText().toString());
            multipart.addFormField("event_start_date", event_start_date_and_time);
            multipart.addFormField("event_end_date", event_end_date_and_time);
            multipart.addFormField("event_rating_date", event_rating_date_and_time);

            multipart.addFormField("event_privacy", privacy);
            multipart.addFormField("event_gender", gender);
            multipart.addFormField("event_minimum_skills", skill_level);
            multipart.addFormField("event_players", edt_players.getText().toString());
            multipart.addFormField("event_price", enter_price.getText().toString());
            multipart.addFormField("request_time", getCurrentDateAndTime());

            multipart.addFormField("event_latitude", "464");
            multipart.addFormField("event_longitude", "5463");

            if (!InviteFriendzAdapter.list.isEmpty()) {
                String fid = TextUtils.join(",", InviteFriendzAdapter.list);
                multipart.addFormField("send_invite", fid);
            } else {
                multipart.addFormField("send_invite", "");
            }

            if (!FilePath.isEmpty()) {
                System.out.println("error" + FilePath + "  " + FilePath.length());
                File file = new File(FilePath);
                multipart.addFilePart("image", file);
            }

            List<String> response = multipart.finish();
            ResponseFromServer = String.join("\n", response);

            Log.d(TAG, "SportON Multiple Part Response is: " + ResponseFromServer);

        } catch (Exception e) {
            // Error happen, then we close the create event page.
            CreateEventScreen_Activity.this.finish();
            e.printStackTrace();
        }
    }

    // Sent Edit Event Data
    private void SendEditEventDataToSportsOnServer() {
        try {
            MultipartUtility multipart = new MultipartUtility(SportsOnConstants.UPDATE_EVENT_URL, "UTF-8");
            multipart.addFormField("event_id", SportsOnDataHolder.getInstance().getEvent_id());
            multipart.addFormField("event_title", title.getText().toString());
            multipart.addFormField("event_description", description.getText().toString());
            multipart.addFormField("user_id", user_id);
            multipart.addFormField("category_id", category_id);
            multipart.addFormField("event_location", location.getText().toString());
            multipart.addFormField("event_start_date", event_start_date_and_time);
            multipart.addFormField("event_end_date", event_end_date_and_time);
            multipart.addFormField("event_rating_date", event_rating_date_and_time);

            multipart.addFormField("event_privacy", privacy);
            multipart.addFormField("event_gender", gender);
            multipart.addFormField("event_minimum_skills", skill_level);
            multipart.addFormField("event_players", edt_players.getText().toString());
            multipart.addFormField("event_price", enter_price.getText().toString());
            multipart.addFormField("request_time", getCurrentDateAndTime());

            multipart.addFormField("event_latitude", "464");
            multipart.addFormField("event_longitude", "5463");

            if (!InviteFriendzAdapter.list.isEmpty()) {
                String fid = TextUtils.join(",", InviteFriendzAdapter.list);
                multipart.addFormField("send_invite", fid);
            } else {
                multipart.addFormField("send_invite", "");
            }

            if (!FilePath.isEmpty()) {
                System.out.println("error" + FilePath + "  " + FilePath.length());
                File file = new File(FilePath);
                multipart.addFilePart("image", file);
            }

            List<String> response = multipart.finish();
            ResponseFromServer = String.join("\n", response);

            // Debugging line to print the response
            Log.d(TAG, "SportON Multiple Part Response is: " + ResponseFromServer);

        } catch (Exception e) {
            // Error happen, then we close the create event page.
            CreateEventScreen_Activity.this.finish();
            e.printStackTrace();
        }
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    @Override
    public void onCheckedChanged(RadioGroup group, int checkedId) {
        int allChilds = group.getChildCount();
        for (int i = 0; i < allChilds; i++) {
            RadioButton radioButton = (RadioButton) group.getChildAt(i);
            if (radioButton.getId() == checkedId) {
                radioButton.setBackground(getResources().getDrawable(R.drawable.selected_category_bg_create_event));
            } else {
                radioButton.setBackground(getResources().getDrawable(R.color.darker_gray));
            }
        }
        category_id = All_Category_List.get(checkedId).getCatagory_id();
        Log.d(TAG, "Category selected: " + category_id);
        // Update button state when category selected
        updateSubmitButtonState();
    }

    private class SubmitData extends AsyncTask<String, String, String> {
        private ProgressDialog dialog;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            dialog = new ProgressDialog(create_event_ctx);
            dialog.setMessage("Loading...");
            dialog.show();
            dialog.setCancelable(true);
        }

        @Override
        protected String doInBackground(String[] params) {
            // Check if the activity is created for edit event purpose. Then we should
            // populate all field with the detail event data.
            if (isForEditEvent()) {
                SendEditEventDataToSportsOnServer();
            } else {
                SendCreateEventDataToSportsOnServer();
            }

            return null;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            if (dialog.isShowing()) {
                dialog.dismiss();
            }
            try {

                JSONObject jobj = new JSONObject(ResponseFromServer);
                if (jobj.optString("responseCode").equalsIgnoreCase("1")) {
                    if (isForEditEvent()) {
                        Toast.makeText(create_event_ctx, "Event Updated Successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(create_event_ctx, "Event Added Successfully!", Toast.LENGTH_SHORT).show();
                    }
                    title.setText("");
                    description.setText("");
                    start_date.setText("");
                    // location.setText("");
                    if (isForEditEvent()) {
                        Intent returnIntent = new Intent();
                        setResult(Activity.RESULT_OK, returnIntent);
                        finish();
                    } else {
                        finish();
                    }
                    overridePendingTransition(R.anim.enter_new_screen, R.anim.exit_old_screen);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // Kevin new add teask to retieve the loc lat from address:
    // Testing Use now, not work not.
    private class RetrieveLocLatDataTask extends AsyncTask<String, String, String> {
        private ProgressDialog dialog;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            dialog = new ProgressDialog(create_event_ctx);
            dialog.setMessage("Validating the location...");
            dialog.show();
            dialog.setCancelable(true);
        }

        @Override
        protected String doInBackground(String[] params) {
            // Check if the activity is created for edit event purpose. Then we should
            // populate all field with the detail event data.
            // LatLng geo = getLocationFromAddress(create_event_ctx, params[0]);
            // if (geo != null) {
            // return geo.toString();
            // }
            return "";
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            if (dialog.isShowing()) {
                dialog.dismiss();
            }
            try {
                Log.d(TAG, "kevin the result is:" + s);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // Playing With Views
    private void HideOthers(View layoutView) {
        int v;
        if (layoutView.getId() == R.id.select_params) {
            v = panel1.getVisibility();
            if (v != View.VISIBLE) {
                panel1.setVisibility(View.VISIBLE);
            }
            hideThemAll();
            if (v != View.VISIBLE) {
                panel1.startAnimation(new ScaleAnimToShow(1.0f, 1.0f, 1.0f, 0.0f, 700, panel1, true));
            }
        }
    }

    private void hideThemAll() {
        if (openLayout == null)
            return;
        if (openLayout == panel1)
            panel1.startAnimation(new ScaleAnimToHide(1.0f, 1.0f, 1.0f, 0.0f, 500, panel1, true));
    }

    private class ScaleAnimToHide extends ScaleAnimation {
        private View mView;
        private LinearLayout.LayoutParams mLayoutParams;
        private int mMarginBottomFromY, mMarginBottomToY;
        private boolean mVanishAfter = false;

        public ScaleAnimToHide(float fromX, float toX, float fromY, float toY, int duration, View view,
                boolean vanishAfter) {
            super(fromX, toX, fromY, toY);
            setDuration(duration);
            openLayout = null;
            mView = view;
            mVanishAfter = vanishAfter;
            mLayoutParams = (LinearLayout.LayoutParams) view.getLayoutParams();
            int height = mView.getHeight();
            mMarginBottomFromY = (int) (height * fromY) + mLayoutParams.bottomMargin - height;
            mMarginBottomToY = (int) (0 - ((height * toY) + mLayoutParams.bottomMargin)) - height;
        }

        @Override
        protected void applyTransformation(float interpolatedTime, @NonNull Transformation t) {
            super.applyTransformation(interpolatedTime, t);
            if (interpolatedTime < 1.0f) {
                int newMarginBottom = mMarginBottomFromY
                        + (int) ((mMarginBottomToY - mMarginBottomFromY) * interpolatedTime);
                mLayoutParams.setMargins(mLayoutParams.leftMargin, mLayoutParams.topMargin, mLayoutParams.rightMargin,
                        newMarginBottom);
                mView.getParent().requestLayout();
            } else if (mVanishAfter) {
                mView.setVisibility(View.GONE);
            }
        }
    }

    private class ScaleAnimToShow extends ScaleAnimation {
        private View mView;
        private LinearLayout.LayoutParams mLayoutParams;
        private int mMarginBottomFromY, mMarginBottomToY;
        private boolean mVanishAfter = false;

        public ScaleAnimToShow(float toX, float fromX, float toY, float fromY, int duration, View view,
                boolean vanishAfter) {
            super(fromX, toX, fromY, toY);
            openLayout = view;
            setDuration(duration);
            mView = view;
            mVanishAfter = vanishAfter;
            mLayoutParams = (LinearLayout.LayoutParams) view.getLayoutParams();
            mView.setVisibility(View.VISIBLE);
            int height = mView.getHeight();

            mMarginBottomFromY = 0;
            mMarginBottomToY = height;

        }

        @Nullable
        @Override
        protected void applyTransformation(float interpolatedTime, Transformation t) {
            super.applyTransformation(interpolatedTime, t);
            if (interpolatedTime < 1.0f) {
                int newMarginBottom = (int) ((mMarginBottomToY - mMarginBottomFromY) * interpolatedTime)
                        - mMarginBottomToY;
                mLayoutParams.setMargins(mLayoutParams.leftMargin, mLayoutParams.topMargin, mLayoutParams.rightMargin,
                        newMarginBottom);
                mView.getParent().requestLayout();
                sendScroll();
            }
        }
    }

    // Invite Module Methods
    private void GetFriendsFromServer() {
        LayoutInflater inflater = (LayoutInflater) CreateEventScreen_Activity.this
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View layout = inflater.inflate(R.layout.invite_friends_popup, (ViewGroup) findViewById(R.id.popup_element));
        layout.setAnimation(AnimationUtils.loadAnimation(this, R.anim.popup_animation));
        pwindo = new PopupWindow(layout, FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT,
                true);
        pwindo.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        layout.findViewById(R.id.cancel).setOnClickListener(this);
        layout.findViewById(R.id.ok_invite).setOnClickListener(this);
        ListView friend_list = (ListView) layout.findViewById(R.id.friend_list);
        pwindo.showAtLocation(layout, Gravity.CENTER, 0, 0);

        InviteFriendzAdapter adapter = new InviteFriendzAdapter(create_event_ctx, Friend_List);
        adapter.notifyDataSetChanged();
        friend_list.setAdapter(adapter);
    }
    // DropDown Values

    AdapterView.OnItemSelectedListener myListener = new AdapterView.OnItemSelectedListener() {
        @Override
        public void onItemSelected(AdapterView<?> adapter, View v, int position, long arg3) {
            int id = adapter.getId();
            if (id == R.id.drop_privacy) {
                privacy = drop_privacy.getSelectedItem().toString();
            } else if (id == R.id.drop_gender) {
                if (position == 0) {
                    gender = "3";
                } else if (position == 1) {
                    gender = "1";
                } else if (position == 2) {
                    gender = "2";
                }
                // Save the gender for invite friend check using.
                SportsOnDataHolder.getInstance().setGender_for_create_event(gender);
            }

        }

        @Override
        public void onNothingSelected(AdapterView<?> arg0) {

        }
    };

    private void sendScroll() {
        final Handler handler = new Handler();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        scroll.fullScroll(View.FOCUS_DOWN);
                    }
                });
            }
        }).start();
    }

    // Used to convert 24hr format to 12hr format with AM/PM values
    private void updateTime(int hours, int mins) {
        String timeSet;
        if (hours > 12) {
            hours -= 12;
            timeSet = "PM";
        } else if (hours == 0) {
            hours += 12;
            timeSet = "AM";
        } else if (hours == 12)
            timeSet = "PM";
        else
            timeSet = "AM";

        String minutes;
        if (mins < 10)
            minutes = "0" + mins;
        else
            minutes = String.valueOf(mins);

        // Append in a StringBuilder
        String aTime = new StringBuilder().append(hours).append(':')
                .append(minutes).append(" ").append(timeSet).toString();

        String myFormat = "yyyy-MM-dd"; // In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.ENGLISH);
        String d = sdf.format(calendar.getTime());

        start_date.setText(d + " @ " + aTime);
    }

    // public static String convertDate(String dateInMilliseconds, String
    // dateFormat) {
    // return android.text.format.DateFormat.format(dateFormat,
    // Long.parseLong(dateInMilliseconds)).toString();
    // }

    private boolean startDateIsValid() {
        if (isForEditEvent()) {
            return true;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        // 1st, check the new selected events's start time and end time.

        Date newDateEndTime = new Date();
        Date newDateStartTime = new Date();
        try {
            newDateStartTime = dateFormat.parse(event_start_date_and_time);
            newDateEndTime = dateFormat.parse(event_end_date_and_time);

            if (newDateStartTime != null && newDateEndTime != null
                    && !newDateEndTime.after(newDateStartTime)) {
                return false;
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }

        // 2nd, Then loop the event list to check whether the new date time is ok or not
        ArrayList<EventListModel> EventsList = SportsOnDataHolder.getInstance().getEventsListForDateCheck();
        EventListModel event;
        for (int i = 0; i < EventsList.size(); i++) {
            event = EventsList.get(i);
            // The check event's created id must same as user's id.
            if (event.getCreater_id().equalsIgnoreCase(user_id)) {
                String startDateString = event.getEvent_start_date_and_time();
                String endDateString = event.getEvent_end_date_and_time();
                Date startDate = new Date();
                Date endDate = new Date();
                try {
                    startDate = dateFormat.parse(startDateString);
                    endDate = dateFormat.parse(endDateString);
                } catch (ParseException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                // Log.d(TAG, "SportsOn time start Date:" + startDate.toString());
                // Log.d(TAG, "SportsOn time end Date:" + endDate.toString());
                if (newDateStartTime.equals(startDate)
                        || (newDateStartTime.after(startDate) && newDateStartTime.before(endDate))
                        || ((newDateEndTime.after(startDate)) && newDateEndTime.before(endDate))
                        || newDateEndTime.equals(startDate)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Helper funciton to check whether the players user input is valid, it must
     * within 0-30.
     *
     * @return
     */
    private boolean isValidOfPlayers() {
        int players = Integer.parseInt(edt_players.getText().toString());
        if (players <= 30 && players > 0) {
            return true;
        }
        return false;
    }

    /**
     * Helper function to check the event's location is within User's current
     * location.
     * The current calibration is 20kilemeters.
     *
     * @return retrun true, <= 20 kilemeteres
     *         return false, > 20 kilemeteres
     */
    private boolean isValidLocation(String location) {
        RetrieveLocLatDataTask rt = new RetrieveLocLatDataTask();
        rt.execute(location);

        // LatLng geo = getLocationFromAddress(create_event_ctx, location);
        // if (geo != null) {
        // Log.d(TAG, "kevin the geo is:" + geo.toString());

        Location locationA = new Location("User Current Location");

        locationA.setLatitude(SportsOnDataHolder.getInstance().getLatitude());
        locationA.setLongitude(SportsOnDataHolder.getInstance().getLongitude());

        Location locationB = new Location("Event Location");

        locationB.setLatitude(0);
        locationB.setLongitude(0);

        float distance = locationA.distanceTo(locationB);
        Log.d(TAG, "kevin the distance is:" + distance);
        if (distance <= 20) {
            return true;
        } else {
            return false;
        }
        // }
        // else {
        // return false;
        // }
    }

    public LatLng getLocationFromAddress(Context context, String strAddress) {

        Geocoder coder = new Geocoder(context);
        List<Address> address;
        LatLng p1 = null;

        try {
            address = coder.getFromLocationName(strAddress, 1);
            if (address == null) {
                return null;
            }
            if (address != null && address.size() > 0) {
                Log.d(TAG, "kevin the address have");
                Address location = address.get(0);
                location.getLatitude();
                location.getLongitude();

                p1 = new LatLng(location.getLatitude(), location.getLongitude());
            }

        } catch (Exception ex) {

            ex.printStackTrace();
        }

        return p1;
    }

    /**
     * Retrieve the current Date and time for the time validation check using.
     *
     * @return
     */
    private String getCurrentDateAndTime() {
        Calendar myCalendar = Calendar.getInstance();
        String myFormat = "yyyy-MM-dd HH:mm:ss"; // In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.ENGLISH);
        String currentTime = sdf.format(myCalendar.getTime());
        return currentTime;
    }

    /**
     * Help funciton to check whether this page is opened for Create event or Edit
     * Event.
     *
     * @return true: For Edit Event.
     *         flase: For Create Event.
     */
    private boolean isForEditEvent() {
        if (getIntent().getExtras() != null) {
            type = getIntent().getExtras().getInt(Constants.BUNDLE_KEY_CREATE_EVENT_TYPE);
            // Means the activity is trigger by Edit button in EditDetails_Activity.java.
            if (type == Constants.CREATE_EVENT_TYPE_EDIT) {
                return true;
            } else {
                return false;
            }
        }
        return false;
    }

    /**
     * Open Google Maps location picker with 2km radius restriction
     * UPDATED: Using SimpleMapLocationPickerActivity (no Places API needed)
     */
    private void openMapLocationPicker() {
        Intent intent = new Intent(this, SimpleMapLocationPickerActivity.class);
        startActivityForResult(intent, REQUEST_MAP_LOCATION);
    }

    /**
     * TextWatcher to monitor form completion
     */
    private TextWatcher formWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            updateSubmitButtonState();
        }
    };

    /**
     * Check if form is complete and update submit button
     */
    private void updateSubmitButtonState() {
        boolean isFormComplete = isFormValid();

        if (isFormComplete) {
            // Form complete - green button, enabled
            btn_submit.setEnabled(true);
            btn_submit.setBackgroundColor(getResources().getColor(R.color.appcolor)); // Green
            btn_submit.setTextColor(getResources().getColor(android.R.color.white));
            btn_submit.setText("CREATE EVENT ✓");
        } else {
            // Form incomplete - gray button
            btn_submit.setEnabled(true); // Keep enabled to show validation errors
            btn_submit.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            btn_submit.setTextColor(getResources().getColor(android.R.color.white));
            btn_submit.setText("CREATE EVENT");
        }
    }

    /**
     * Validate if all required fields are filled
     */
    private boolean isFormValid() {
        // Check title
        if (title == null || title.getText().toString().trim().isEmpty()) {
            return false;
        }

        // Check location
        if (location == null || location.getText().toString().trim().isEmpty()) {
            return false;
        }

        // Check start date
        if (start_date == null || start_date.getText().toString().trim().isEmpty()) {
            return false;
        }

        // Check category selected
        if (category_id == null || category_id.isEmpty()) {
            return false;
        }

        return true;
    }
}