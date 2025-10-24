package com.dev.sporton.fragments.editprofilemodule;

import static com.dev.sporton.activity.EditProfileScreen.MY_CAMERA_REQUEST_CODE;
import static com.dev.sporton.activity.EditProfileScreen.PICK_IMAGE;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.dev.sporton.R;
//import com.fourmob.datetimepicker.date.DatePickerDialog;
//import com.fourmob.datetimepicker.date.DatePickerDialog.OnDateSetListener;
import com.dev.sporton.activity.CompleteProfile_Activity;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
import com.dev.sporton.model.CatagoryModelClass;
import com.dev.sporton.model.InviteFriendsModel;
import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.ApiResponseFetcher;
import com.dev.sporton.utils.UtilsImageProcess;
import com.soundcloud.android.crop.Crop;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class EdirProfile_Fragment extends Fragment
        implements View.OnClickListener, CompoundButton.OnCheckedChangeListener, ApiResponseFetcher {
    private static final String TAG = EdirProfile_Fragment.class.getSimpleName();
    Context ctx;
    private EditText ed_username, ed_user_bornon, ed_user_about, ed_user_city;

    // For the lasting number of edittext:
    private int CAMERA_PERMISSION_REQUEST = 3;
    private static int MAX_LINE_NUMBER_OF_EDITTEXT = 100;
    private TextView tv_lastingNumber;
    public static final int REQUEST_IMAGE_CAPTURE = 1;

    public static final String DATEPICKER_TAG = "datepicker";
    Bitmap forwardedBitmap;

    // Profile Image Variables
    private File photoFile;
    private static final int CAMERA_CAPTURE_IMAGE_REQUEST_CODE = 1000;
    private static int RESULT_LOAD_IMG = 1110;
    private CircleImageView profile_image;
    private String ImagePath = "", UserSex = "";

    private CheckBox male_check, female_check;
    ApiCaller request;
    // Login Preferences
    SharedPreferences LoginPref;

    // Category List
    public static ArrayList<CatagoryModelClass> Category_List = new ArrayList<>();
    public static ArrayList<InviteFriendsModel> Suggested_User_List = new ArrayList<>();

    Calendar myCalendar = Calendar.getInstance();

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        ctx = activity;
        request = new ApiCaller(this, ctx);
        LoginPref = ctx.getSharedPreferences("LoginPref", 0);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.edit_profile_fragment, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SetLayoutReferences(view);
        // TODO: replace
        // datePickerDialog =
        // com.fourmob.datetimepicker.date.DatePickerDialog.newInstance(this,
        // myCalendar.get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
        // myCalendar.get(Calendar.DAY_OF_MONTH));
        // if (savedInstanceState != null) {
        // DatePickerDialog dpd = (DatePickerDialog)
        // getChildFragmentManager().findFragmentByTag(DATEPICKER_TAG);
        // if (dpd != null) {
        // dpd.setOnDateSetListener(this);
        // }
        // }
    }

    private void SetLayoutReferences(View view) {
        ed_username = (EditText) view.findViewById(R.id.ed_username);
        /**
         * Add below function to fix the username next focus issue.
         * User input name, then press 'NEXT' within the keyboard, the screen should go
         * to dataPickerDialog.
         * Without below listener, the next directly jump to ed_user_about field.
         */
        // TODO: replace
        // ed_username.setOnKeyListener(new View.OnKeyListener() {
        // @Override
        // public boolean onKey(View view, int i, KeyEvent keyEvent) {
        // if ((keyEvent.getAction() == KeyEvent.ACTION_DOWN) && (i ==
        // KeyEvent.KEYCODE_ENTER)) {
        // datePickerDialog.setYearRange(1960, 1997);
        // datePickerDialog.show(getChildFragmentManager(), DATEPICKER_TAG);
        // return true;
        // }
        // return false;
        // }
        // });

        ed_user_bornon = (EditText) view.findViewById(R.id.ed_user_bornon);
        ed_user_bornon.setOnClickListener(this);
        ed_user_about = (EditText) view.findViewById(R.id.ed_user_about);
        // Must add below 2 lines, otherwise the next button not works.
        ed_user_about.setHorizontallyScrolling(false);
        ed_user_about.setMaxLines(Integer.MAX_VALUE);
        // 2015-10-23 Add below line to watcher the lasting characters number.
        ed_user_about.addTextChangedListener(mTextEditorWatcher);
        tv_lastingNumber = (TextView) view.findViewById(R.id.tv_lasting_number);
        ed_user_city = (EditText) view.findViewById(R.id.ed_user_city);
        profile_image = (CircleImageView) view.findViewById(R.id.profile_image);
        profile_image.setOnClickListener(this);

        male_check = (CheckBox) view.findViewById(R.id.male_check);
        male_check.setOnCheckedChangeListener(this);
        female_check = (CheckBox) view.findViewById(R.id.female_check);
        female_check.setOnCheckedChangeListener(this);

        registerForContextMenu(profile_image);
        view.findViewById(R.id.btn_next_ed_profile).setOnClickListener(this);
        TextView picture_title = (TextView) view.findViewById(R.id.picture_title);
        picture_title.setOnClickListener(this);
        registerForContextMenu(picture_title);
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
                if (ContextCompat.checkSelfPermission(ctx,
                        Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(getActivity(), new String[] { Manifest.permission.CAMERA,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE }, CAMERA_PERMISSION_REQUEST);
                } else {
                    dispatchTakePictureIntent();
                }
            } catch (Exception ee) {
                Log.v("--@@##-- ", "Error : " + ee.getLocalizedMessage());
            }
        } else if (item.getTitle() == "Gallery") {
            pickImageFromGallery();
        } else {
            return false;
        }
        return true;
    }

    public void pickImageFromGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE);
    }

    public void dispatchTakePictureIntent() {
        if (isCameraPermissionGranted()) {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            try {
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
            } catch (ActivityNotFoundException e) {
                // display error state to the user
            }
        }
    }

    public boolean isCameraPermissionGranted() {
        int CAMERA = getActivity().checkSelfPermission(Manifest.permission.CAMERA);
        if ((CAMERA != PackageManager.PERMISSION_GRANTED)) {
            ActivityCompat.requestPermissions(getActivity(), new String[] { Manifest.permission.CAMERA },
                    MY_CAMERA_REQUEST_CODE);
            return false;
        }
        return true;
    }

    private File createImageFile() throws IOException {
        // Create an image file name
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date(System.currentTimeMillis()));
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = ctx.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName, /* prefix */
                ".jpg", /* suffix */
                storageDir /* directory */
        );

        // Save a file: path for use with ACTION_VIEW intents
        // mCurrentPhotoPath = image.getAbsolutePath();
        return image;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        Category_List.clear();
        Map<String, String> params = new HashMap<>();
        String user_id = LoginPref.getString("USER_ID", "");
        params.put("user_id", user_id);
        SportsOnDataHolder.getInstance().setRequest_id("get_sports_categories");
        request.PostDataToServer(SportsOnConstants.SPORTS_CATEGORIES_URL, params);
    }

    @Override
    public void onResume() {
        super.onResume();
        TextView ed_profile_title = (TextView) getActivity().findViewById(R.id.ed_profile_title);
        ed_profile_title.setText(getString(R.string.edit_profile));
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_next_ed_profile) {
            String name = ed_username.getText().toString();
            String birth = ed_user_bornon.getText().toString();
            String about = ed_user_about.getText().toString();
            String location = ed_user_city.getText().toString();
            if (name.length() == 0) {
                ShowError("Please Enter Your Name!");
            } else if (birth.length() == 0) {
                ShowError("Please Enter Your Birth Date!");
            } else if (about.length() == 0) {
                ShowError("Please Enter Something about yourself!");
            } else if (UserSex.length() == 0) {
                ShowError("Please Select Your Sex!");
            } else if (location.length() == 0) {
                ShowError("Please Enter Your City!");
            } else {
                SportsOnDataHolder.getInstance().setUsername(ed_username.getText().toString());
                SportsOnDataHolder.getInstance().setUser_birthday(ed_user_bornon.getText().toString());
                SportsOnDataHolder.getInstance().setUser_about(ed_user_about.getText().toString());
                SportsOnDataHolder.getInstance()
                        .setUserImageFile(bitmapToFile(getActivity(), forwardedBitmap, "Sporton"));
                SportsOnDataHolder.getInstance().setUser_sex(UserSex);
                SportsOnDataHolder.getInstance().setUser_location(ed_user_city.getText().toString());
                EditSportsFragment ed_sports = new EditSportsFragment();
                ((CompleteProfile_Activity) getActivity()).ScreenReplacement(R.id.layout_container, ed_sports,
                        "EDIT_SPORTS");
            }
        } else if (id == R.id.picture_title) {
            // case R.id.profile_image:
            v.showContextMenu();
        } else if (id == R.id.ed_user_bornon) {
            // TODO: replace
            // datePickerDialog.setYearRange(1960, 1997);
            // datePickerDialog.show(getChildFragmentManager(), DATEPICKER_TAG);

            final Calendar currentDate = Calendar.getInstance();
            Calendar date = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(),
                    new DatePickerDialog.OnDateSetListener() {
                        @SuppressLint("SetTextI18n")
                        @Override
                        public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                            ed_user_bornon.setText(dayOfMonth + "-" + monthOfYear + "-" + year);
                        }
                    }, currentDate.get(Calendar.YEAR), currentDate.get(Calendar.MONTH), currentDate.get(Calendar.DATE));

            datePickerDialog.getDatePicker().setMaxDate(new Date().getTime());

            datePickerDialog.show();
        }
    }

    public static File bitmapToFile(Context context, Bitmap bitmap, String fileNameToSave) {
        String root = Environment.getExternalStorageDirectory().toString();
        File myDir = new File(root + "/saved_images");
        if (!myDir.exists()) {
            myDir.mkdirs();
        }

        String fname = fileNameToSave;
        File file = new File(myDir, fname);
        if (file.exists())
            file.delete();
        try {
            file.createNewFile();
        } catch (IOException e) {
            e.printStackTrace();
        }
        try {
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            out.flush();
            out.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return file;
    }

    private void ShowError(String msg) {
        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE) {
            if (resultCode == Activity.RESULT_OK) {
                forwardedBitmap = (Bitmap) data.getExtras().get("data");
                profile_image.setImageBitmap(forwardedBitmap);
            }
        } else if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK) {
            try {
                Uri imageUri = data.getData();
                InputStream imageStream = getActivity().getContentResolver().openInputStream(imageUri);
                forwardedBitmap = BitmapFactory.decodeStream(imageStream);
                profile_image.setImageBitmap(forwardedBitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            Toast.makeText(ctx, "Try Again!!", Toast.LENGTH_SHORT).show();
        }
    }

    private void beginCrop(Uri source) {
        Log.d(TAG, "kevin in beginCrop");
        Uri destination = Uri.fromFile(
                new File(Environment.getExternalStorageDirectory() + UtilsImageProcess.packageLocation, "profile.jpg"));
        Crop.of(source, destination).asSquare().start(ctx, this);
    }

    private void handleCrop(int resultCode, Intent result) {
        if (resultCode == AppCompatActivity.RESULT_OK) {
            Log.d(TAG, "kevin in handleCrop resultCode == Activity.RESULT_OK");
            // 1st, update imageView
            profile_image.setImageURI(null);
            profile_image.setImageURI(Crop.getOutput(result));
            // 2nd, update object, then save all data to backend.
            try {
                // Bitmap bmp = MediaStore.Images.Media.getBitmap(ctx.getContentResolver(),
                // Crop.getOutput(result)); //load image from URI
                // ImagePath = UtilsImageProcess.getPath(bmp, "");
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (resultCode == Crop.RESULT_ERROR) {
            Toast.makeText(getActivity(), Crop.getError(result).getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public static Bitmap RotateBitmap(Bitmap source, float angle) {
        Matrix matrix = new Matrix();
        matrix.postRotate(angle);
        return Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
    }

    public Uri getImageUri(Context inContext, Bitmap inImage) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        inImage.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "Title", null);
        return Uri.parse(path);
    }

    public String getRealPathFromURI(Uri uri) {
        Cursor cursor = getActivity().getContentResolver().query(uri, null, null, null, null);
        cursor.moveToFirst();
        int idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
        String data = cursor.getString(idx);
        cursor.close();
        return data;
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        if (isChecked) {
            int id = buttonView.getId();
            if (id == R.id.male_check) {
                UserSex = "1";
                male_check.setChecked(true);
                female_check.setChecked(false);
            } else if (id == R.id.female_check) {
                UserSex = "2";
                male_check.setChecked(false);
                female_check.setChecked(true);
            } else {
                male_check.setChecked(false);
                female_check.setChecked(false);
            }
        }
    }

    @Override
    public void onSuccess(JSONObject obj) {
        if (obj != null) {
            if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("get_sports_categories")) {
                if (obj.optString("responseCode").equalsIgnoreCase("1")) {

                    JSONArray jarry = obj.optJSONArray("categories");
                    for (int k = 0; k < jarry.length(); k++) {
                        JSONObject cat_obj = jarry.optJSONObject(k);
                        CatagoryModelClass model = new CatagoryModelClass();
                        model.setCatagory_id(cat_obj.optString("category_id"));
                        model.setCatagory_name(cat_obj.optString("category_name"));
                        model.setCatagory_icon(cat_obj.optString("category_icon"));
                        model.setIsSelected(false);
                        Category_List.add(model);
                    }

                    // Store in SportsOnDataHolder for other fragments
                    SportsOnDataHolder.getInstance().setCategoryList(Category_List);
                }
            } else if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("get_profile")) {
                if (obj.optString("responseCode").equalsIgnoreCase("1")) {

                    JSONArray jarry = obj.optJSONArray("categories");
                    for (int k = 0; k < jarry.length(); k++) {
                        JSONObject cat_obj = jarry.optJSONObject(k);
                        CatagoryModelClass model = new CatagoryModelClass();
                        model.setCatagory_id(cat_obj.optString("category_id"));
                        model.setCatagory_name(cat_obj.optString("category_name"));
                        model.setCatagory_icon(cat_obj.optString("category_icon"));
                        model.setIsSelected(false);
                        Category_List.add(model);
                    }

                    JSONArray suarr = obj.optJSONArray("suggested_users");
                    for (int j = 0; j < suarr.length(); j++) {
                        JSONObject suobj = suarr.optJSONObject(j);
                        InviteFriendsModel smodel = new InviteFriendsModel();
                        smodel.setId(suobj.optString("user_id"));
                        smodel.setName(suobj.optString("user_name"));
                        smodel.setImage(suobj.optString("user_image"));
                        Suggested_User_List.add(smodel);
                    }
                }
            }
        } else {
            Toast.makeText(getActivity(), getString(R.string.server_error), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onError(Object error) {
    }

    // TODO: To replace
    // @Override
    // public void onDateSet(DatePickerDialog datePickerDialog, int year, int month,
    // int day) {
    // myCalendar.set(Calendar.YEAR, year);
    // myCalendar.set(Calendar.MONTH, month);
    // myCalendar.set(Calendar.DAY_OF_MONTH, day);
    // updateLabel();
    // }

    private void updateLabel() {
        String myFormat = "yyyy-MM-dd"; // In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.ENGLISH);
        ed_user_bornon.setText(sdf.format(myCalendar.getTime()));
    }

    /**
     * Private watcher for the lasting number of Myself description's text.
     */
    private final TextWatcher mTextEditorWatcher = new TextWatcher() {

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            // TODO Auto-generated method stub
        }

        @Override
        public void afterTextChanged(Editable editable) {
            String lastingNumber = String.valueOf(MAX_LINE_NUMBER_OF_EDITTEXT - editable.length());
            tv_lastingNumber.setText("About Me (Max " + lastingNumber + " characters.)");
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count,
                int after) {
            // TODO Auto-generated method stub
        }
    };
}
