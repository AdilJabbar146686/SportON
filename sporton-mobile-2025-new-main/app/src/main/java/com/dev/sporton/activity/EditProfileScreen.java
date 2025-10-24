package com.dev.sporton.activity;

import android.Manifest;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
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
import android.os.AsyncTask;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ImageView;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.androidquery.AQuery;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

import com.dev.sporton.R;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.common.data.SportsOnDataHolder;
//import com.fourmob.datetimepicker.date.DatePickerDialog;
//import com.fourmob.datetimepicker.date.DatePickerDialog.OnDateSetListener;

import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.ApiResponseFetcher;
import com.dev.sporton.networking.MultipartUtility;
import com.dev.sporton.utils.UtilsImageProcess;
import com.soundcloud.android.crop.Crop;

public class EditProfileScreen extends AppCompatActivity implements View.OnClickListener, ApiResponseFetcher {
    Context ctx = EditProfileScreen.this;
    ApiCaller request;
    // Login Preferences
    SharedPreferences LoginPref;
    private EditText ed_username, ed_user_bornon, ed_user_about, ed_user_city;
    private ImageButton changePhoto;
    public static final String DATEPICKER_TAG = "datepicker";
    private CircleImageView profile_image;
    public static final int REQUEST_IMAGE_CAPTURE = 1;
    public static final int PICK_IMAGE = 155;

    // Profile Image Variables
    private static int RESULT_LOAD_IMG = 1110;

    private String ImagePath = "";
    private String name = "", dob = "", about = "", image = "", location = "";
    AQuery aquery;
    Calendar myCalendar = Calendar.getInstance();
    DatePickerDialog datePickerDialog;
    // Response String
    private String Edit_Profile_Response = "";
    // Camera take picture use.
    String path = "";
    public static int MY_CAMERA_REQUEST_CODE = 1000;
    Bitmap forwardedBitmap;

    // First-time setup flag
    private boolean isFirstTimeSetup = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile_screen);

        // Check if this is first-time profile setup after registration
        isFirstTimeSetup = getIntent().getBooleanExtra("IS_FIRST_TIME_SETUP", false);

        setLayoutReferences();
        // datePickerDialog =
        // com.fourmob.datetimepicker.date.DatePickerDialog.newInstance(this,
        // myCalendar.get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
        // myCalendar.get(Calendar.DAY_OF_MONTH));
        // TODO: Replcae
        // if (savedInstanceState != null) {
        // DatePickerDialog dpd = (DatePickerDialog)
        // getSupportFragmentManager().findFragmentByTag(DATEPICKER_TAG);
        // if (dpd != null) {
        // dpd.setOnDateSetListener(this);
        // }
        // }
    }

    private void setLayoutReferences() {
        request = new ApiCaller(this, ctx);
        LoginPref = ctx.getSharedPreferences("LoginPref", 0);
        findViewById(R.id.back).setOnClickListener(this);
        findViewById(R.id.ed_profile_title).setOnClickListener(this);
        findViewById(R.id.save_data).setOnClickListener(this);

        changePhoto = findViewById(R.id.change_photo);
        changePhoto.setOnClickListener(this);
        registerForContextMenu(changePhoto);
        ed_username = (EditText) findViewById(R.id.name);
        ed_username.setOnEditorActionListener(new EditText.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i == EditorInfo.IME_ACTION_NEXT) {
                    // TODO: Replcae
                    // datePickerDialog.setYearRange(1960, 1997);
                    // datePickerDialog.show(getSupportFragmentManager(), DATEPICKER_TAG);
                    return true;
                }
                return false;
            }
        });
        ed_user_bornon = (EditText) findViewById(R.id.dob);
        ed_user_bornon.setOnClickListener(this);
        ed_user_about = (EditText) findViewById(R.id.about);
        ed_user_city = (EditText) findViewById(R.id.city);
        profile_image = (CircleImageView) findViewById(R.id.profile_image_edit_prof_activity);
        profile_image.setOnClickListener(this);
        registerForContextMenu(profile_image);

        getProfileData();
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
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        requestPermissions(new String[] { Manifest.permission.CAMERA }, MY_CAMERA_REQUEST_CODE);
                    } else {
                        dispatchTakePictureIntent();
                    }
                } else {
                    dispatchTakePictureIntent();
                }
            } catch (Exception e) {
                e.printStackTrace();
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            int CAMERA = checkSelfPermission(Manifest.permission.CAMERA);
            if ((CAMERA != PackageManager.PERMISSION_GRANTED)) {
                ActivityCompat.requestPermissions(EditProfileScreen.this, new String[] { Manifest.permission.CAMERA },
                        MY_CAMERA_REQUEST_CODE);
                return false;
            }
        }
        return true;
    }

    private void getProfileData() {
        Map<String, String> params = new HashMap<>();
        String user_id = LoginPref.getString("USER_ID", "");
        params.put("user_id", user_id);

        // Load data from SharedPreferences as fallback
        name = LoginPref.getString("USER_NAME", "");
        dob = LoginPref.getString("USER_DOB", "");
        about = LoginPref.getString("USER_ABOUT", "");
        location = LoginPref.getString("USER_LOCATION", "");
        image = LoginPref.getString("USER_IMAGE", "");

        // Display the data immediately
        SetDataInViews();

        SportsOnDataHolder.getInstance().setRequest_id("get_profile");
        request.PostDataToServer(SportsOnConstants.PROFILE_URL, params);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.back || id == R.id.ed_profile_title) {
            // If first-time setup, show reminder to complete profile
            if (isFirstTimeSetup) {
                new AlertDialog.Builder(ctx)
                        .setTitle("Complete Your Profile")
                        .setMessage(
                                "Please complete your profile to get the best experience. You can skip this for now, but we recommend filling it out.")
                        .setPositiveButton("Complete Profile", (dialog, which) -> dialog.dismiss())
                        .setNegativeButton("Skip for Now", (dialog, which) -> {
                            // Go to main app
                            Intent intent = new Intent(ctx, EventListingScreen_Activity.class);
                            startActivity(intent);
                            finish();
                        })
                        .show();
            } else {
                EditProfileScreen.this.finish();
            }
        } else if (id == R.id.save_data) {
            String name = ((EditText) findViewById(R.id.name)).getText().toString();
            String birth = ((EditText) findViewById(R.id.dob)).getText().toString();
            String about = ((EditText) findViewById(R.id.about)).getText().toString();
            String location = ((EditText) findViewById(R.id.city)).getText().toString();
            if (name.length() == 0) {
                ShowError("Please Enter Your Name!");
            } else if (birth.length() == 0) {
                ShowError("Please Enter Your Birth Date!");
            } else if (about.length() == 0) {
                ShowError("Please Enter Something about yourself!");
            } else if (location.length() == 0) {
                ShowError("Please Enter Your City!");
            } else {
                new SubmitData().execute();
            }
        } else if (id == R.id.change_photo) {
            // Check permissions before showing context menu
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (ActivityCompat.checkSelfPermission(this,
                        Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this, new String[] { Manifest.permission.CAMERA },
                            MY_CAMERA_REQUEST_CODE);
                } else {
                    v.showContextMenu();
                }
            } else {
                v.showContextMenu();
            }
        } else if (id == R.id.dob) {
            // Show date picker dialog
            final Calendar c = Calendar.getInstance();
            int mYear = c.get(Calendar.YEAR);
            int mMonth = c.get(Calendar.MONTH);
            int mDay = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dpd = new DatePickerDialog(EditProfileScreen.this,
                    (view, year, monthOfYear, dayOfMonth) -> {
                        // Format date as YYYY-MM-DD for backend compatibility
                        String formattedDate = String.format("%04d-%02d-%02d", year, monthOfYear + 1, dayOfMonth);
                        ed_user_bornon.setText(formattedDate);
                    }, mYear, mMonth, mDay);

            // Set date range (18-65 years old)
            dpd.getDatePicker().setMaxDate(System.currentTimeMillis() - (18L * 365 * 24 * 60 * 60 * 1000));
            dpd.getDatePicker().setMinDate(System.currentTimeMillis() - (65L * 365 * 24 * 60 * 60 * 1000));
            dpd.show();
        }
    }

    private DatePickerDialog.OnDateSetListener datePickerListener = (datePicker, i, i1, i2) -> {

    };

    private void ShowError(String msg) {
        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE) {
            if (resultCode == Activity.RESULT_OK) {
                forwardedBitmap = (Bitmap) data.getExtras().get("data");
                System.out.println("Camera capture - Bitmap: " + (forwardedBitmap != null ? "Success" : "Failed"));
                if (forwardedBitmap != null) {
                    ((ImageView) findViewById(R.id.profile_image_edit_prof_activity)).setImageBitmap(forwardedBitmap);
                    System.out.println("Camera capture - Image set successfully");
                }
            }
        } else if (requestCode == PICK_IMAGE && resultCode == RESULT_OK) {
            try {
                Uri imageUri = data.getData();
                System.out.println("Gallery pick - URI: " + imageUri);
                InputStream imageStream = getContentResolver().openInputStream(imageUri);
                forwardedBitmap = BitmapFactory.decodeStream(imageStream);
                System.out.println("Gallery pick - Bitmap: " + (forwardedBitmap != null ? "Success" : "Failed"));
                if (forwardedBitmap != null) {
                    ((ImageView) findViewById(R.id.profile_image_edit_prof_activity)).setImageBitmap(forwardedBitmap);
                    System.out.println("Gallery pick - Image set successfully");
                }
            } catch (Exception e) {
                System.out.println("Gallery pick error: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            Toast.makeText(ctx, "Try Again!!", Toast.LENGTH_SHORT).show();
        }
    }

    private void beginCrop(Uri source) {
        Uri destination = Uri.fromFile(
                new File(Environment.getExternalStorageDirectory() + UtilsImageProcess.packageLocation, "profile.jpg"));
        Crop.of(source, destination).asSquare().start(this);
    }

    private void handleCrop(int resultCode, Intent result) {
        if (resultCode == RESULT_OK) {
            // 1st, update imageView
            ((ImageView) findViewById(R.id.profile_image_edit_prof_activity)).setImageURI(Crop.getOutput(result));

            // 2nd, update object, then save all data to backend.
            try {
                Bitmap bmp = MediaStore.Images.Media.getBitmap(ctx.getContentResolver(), Crop.getOutput(result)); // load
                                                                                                                  // image
                                                                                                                  // from
                                                                                                                  // URI
                ImagePath = UtilsImageProcess.getPath(bmp, "");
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

    /**
     * Abandoned, replaced by UtilsImageProcess help function.
     * Since if user manually delete the Pictures folder, then cannot crop any more
     * pictures.
     */
    public Uri getImageUri(Context inContext, Bitmap inImage) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        inImage.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "Title", null);
        return Uri.parse(path);
    }

    /**
     * Abandoned, replaced by UtilsImageProcess help function.
     * Since if user manually delete the Pictures folder, then cannot crop any more
     * pictures.
     */
    public String getRealPathFromURI(Uri uri) {
        Cursor cursor = ctx.getContentResolver().query(uri, null, null, null, null);
        cursor.moveToFirst();
        int idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
        String data = cursor.getString(idx);
        cursor.close();
        return data;
    }

    // TODO: Change Layout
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

    @Override
    public void onSuccess(JSONObject obj) {
        if (obj != null) {
            if (SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("get_profile")) {
                if (obj.optString("responseCode").equalsIgnoreCase("1")) {
                    JSONObject uobj = obj.optJSONObject("user");
                    name = uobj.optString("user_name");
                    dob = uobj.optString("user_dob");
                    about = uobj.optString("user_about");
                    image = uobj.optString("user_image");
                    location = uobj.optString("user_location");

                    SetDataInViews();
                }
            }
        } else {
            Toast.makeText(ctx, getString(R.string.server_error), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onError(Object error) {
    }

    private void SetDataInViews() {
        // Use the correct EditText IDs from the layout
        findViewById(R.id.name).setVisibility(View.VISIBLE);
        ((EditText) findViewById(R.id.name)).setText(name);
        ((EditText) findViewById(R.id.dob)).setText(dob);
        ((EditText) findViewById(R.id.about)).setText(about);
        ((EditText) findViewById(R.id.city)).setText(location);

        aquery = new AQuery(ctx);

        // Load profile image - handle base64 and URL images
        if (image != null && !image.isEmpty() && !image.equals("default_pic.jpeg")) {
            ImageView profileImage = findViewById(R.id.profile_image_edit_prof_activity);
            // Check if it's a base64 data URI
            if (image.startsWith("data:image")) {
                System.out.println("Edit Profile Debug - Loading base64 image (length: " + image.length() + ")");
                try {
                    // Extract base64 data after the comma
                    String base64Data = image.substring(image.indexOf(',') + 1);
                    byte[] decodedString = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT);
                    android.graphics.Bitmap decodedBitmap = android.graphics.BitmapFactory
                            .decodeByteArray(decodedString, 0, decodedString.length);
                    if (decodedBitmap != null) {
                        profileImage.setImageBitmap(decodedBitmap);
                        System.out.println("Edit Profile Debug - Base64 image loaded successfully");
                    } else {
                        System.out.println("Edit Profile Debug - Failed to decode base64 image");
                        profileImage.setImageResource(R.mipmap.user_placeholder);
                    }
                } catch (Exception e) {
                    System.out.println("Edit Profile Debug - Error decoding base64: " + e.getMessage());
                    profileImage.setImageResource(R.mipmap.user_placeholder);
                }
            } else {
                // For uploaded images, use the correct URL path
                String imageUrl = SportsOnConstants.BASE_IMAGE_URL_ORIGINAL + image;
                System.out.println("Edit Profile Debug - Loading image from: " + imageUrl);
                aquery.id(R.id.profile_image_edit_prof_activity).image(imageUrl);
            }
        } else {
            // For default image or no image, use default profile image
            System.out.println("Edit Profile Debug - Using default image");
            aquery.id(R.id.profile_image_edit_prof_activity).image(R.mipmap.user_placeholder);
        }
    }

    public static File bitmapToFile(Context context, Bitmap bitmap, String fileNameToSave) {
        File file = null;
        try {
            // Use app's internal storage instead of external storage
            File cacheDir = context.getCacheDir();
            File myDir = new File(cacheDir, "images");
            if (!myDir.exists()) {
                myDir.mkdirs();
            }

            String fname = fileNameToSave + "_" + System.currentTimeMillis() + ".jpg";
            file = new File(myDir, fname);
            if (file.exists()) {
                file.delete();
            }

            System.out.println("Creating file at: " + file.getAbsolutePath());

            file.createNewFile();
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            out.flush();
            out.close();

            System.out.println("File created successfully: " + file.exists());
            System.out.println("File size: " + file.length());

        } catch (Exception e) {
            System.out.println("Error creating file: " + e.getMessage());
            e.printStackTrace();
        }
        return file;
    }

    private void SendAllDataToServer() {
        // Declare variables outside try block for scope
        String user_id = LoginPref.getString("USER_ID", "");
        String user_name = ((EditText) findViewById(R.id.name)).getText().toString();
        String user_dob = ((EditText) findViewById(R.id.dob)).getText().toString();
        String user_about = ((EditText) findViewById(R.id.about)).getText().toString();
        String user_location = ((EditText) findViewById(R.id.city)).getText().toString();
        String user_sex = "1";

        try {
            System.out.println("Edit Profile Debug - URL: " + SportsOnConstants.EDIT_PROFILE_URL);

            // Check if we have an image to upload
            if (forwardedBitmap != null) {
                System.out.println("Edit Profile Debug - Image detected, using multipart upload");
                // Use MultipartUtility for image upload
                MultipartUtility multipart = new MultipartUtility(SportsOnConstants.EDIT_PROFILE_URL, "UTF-8");
                multipart.addFormField("user_id", user_id);
                multipart.addFormField("user_name", user_name);
                multipart.addFormField("user_dob", user_dob);
                multipart.addFormField("user_about", user_about);
                multipart.addFormField("user_location", user_location);
                multipart.addFormField("user_sex", user_sex);

                // Add image file
                File imageFile = bitmapToFile(getApplicationContext(), forwardedBitmap, "Sporton");
                System.out.println("Edit Profile Debug - Image File: " + imageFile.getAbsolutePath());
                System.out.println("Edit Profile Debug - Image File Exists: " + imageFile.exists());
                System.out.println("Edit Profile Debug - Image File Size: " + imageFile.length());

                if (imageFile.exists() && imageFile.length() > 0) {
                    multipart.addFilePart("image", imageFile);
                    System.out.println("Edit Profile Debug - Image file added to multipart");
                } else {
                    System.out.println("Edit Profile Debug - Image file is empty or doesn't exist");
                }

                List<String> response = multipart.finish();
                Edit_Profile_Response = String.join("\n", response);
                System.out.println("Edit Profile Debug - Multipart Response: " + Edit_Profile_Response);
            } else {
                System.out.println("Edit Profile Debug - No image, using simple HTTP request");
                // Use simple HTTP request for text-only updates
                URL url = new URL(SportsOnConstants.EDIT_PROFILE_URL);
                System.out.println("Edit Profile Debug - Connecting to: " + url.toString());
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(20000);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                conn.setRequestProperty("User-Agent", "SportON-Android-App");

                String postData = "user_id=" + user_id +
                        "&user_name=" + user_name +
                        "&user_dob=" + user_dob +
                        "&user_about=" + user_about +
                        "&user_location=" + user_location +
                        "&user_sex=" + user_sex;

                System.out.println("Edit Profile Debug - Sending data: " + postData);

                // Send data
                conn.getOutputStream().write(postData.getBytes());

                int responseCode = conn.getResponseCode();
                System.out.println("Edit Profile Debug - Response code: " + responseCode);

                if (responseCode == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    Edit_Profile_Response = response.toString();
                    System.out.println("Edit Profile Debug - Response: " + Edit_Profile_Response);
                } else {
                    Edit_Profile_Response = "{\"responseCode\":\"0\",\"message\":\"Server error: " + responseCode
                            + "\"}";
                }
                conn.disconnect();
            }

        } catch (Exception e) {
            System.out.println("Edit Profile Debug - General Error: " + e.getMessage());
            e.printStackTrace();

            // Try fallback with original IP
            try {
                System.out.println("Edit Profile Debug - Trying fallback with IP address");
                String fallbackUrl = "http://192.168.1.9/mobile/update_user";
                URL fallbackUrlObj = new URL(fallbackUrl);
                HttpURLConnection fallbackConn = (HttpURLConnection) fallbackUrlObj.openConnection();
                fallbackConn.setRequestMethod("POST");
                fallbackConn.setDoOutput(true);
                fallbackConn.setConnectTimeout(5000);
                fallbackConn.setReadTimeout(10000);
                fallbackConn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                String postData = "user_id=" + user_id +
                        "&user_name=" + user_name +
                        "&user_dob=" + user_dob +
                        "&user_about=" + user_about +
                        "&user_location=" + user_location +
                        "&user_sex=" + user_sex;

                fallbackConn.getOutputStream().write(postData.getBytes());
                int fallbackResponseCode = fallbackConn.getResponseCode();
                System.out.println("Edit Profile Debug - Fallback response code: " + fallbackResponseCode);

                if (fallbackResponseCode == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(fallbackConn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    Edit_Profile_Response = response.toString();
                    System.out.println("Edit Profile Debug - Fallback response: " + Edit_Profile_Response);
                } else {
                    Edit_Profile_Response = "{\"responseCode\":\"0\",\"message\":\"Connection failed: " + e.getMessage()
                            + "\"}";
                }
                fallbackConn.disconnect();
            } catch (Exception fallbackException) {
                System.out.println("Edit Profile Debug - Fallback also failed: " + fallbackException.getMessage());
                Edit_Profile_Response = "{\"responseCode\":\"0\",\"message\":\"Connection failed: " + e.getMessage()
                        + "\"}";
            }
        }
    }

    // Final Submission Of Profile Data To SportsOn Server
    private class SubmitData extends AsyncTask<String, String, String> {
        private ProgressDialog dialog;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            dialog = new ProgressDialog(ctx);
            dialog.setMessage("Loading...");
            dialog.show();
            dialog.setCancelable(false);
        }

        @Override
        protected String doInBackground(String[] params) {
            SendAllDataToServer();
            return null;
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            dialog.dismiss();
            try {
                System.out.println("Edit Profile Debug - Response: " + Edit_Profile_Response);

                if (Edit_Profile_Response == null || Edit_Profile_Response.isEmpty()) {
                    Toast.makeText(ctx, "No response from server", Toast.LENGTH_SHORT).show();
                    return;
                }

                JSONObject jobj = new JSONObject(Edit_Profile_Response);
                System.out.println("Edit Profile Debug - Response Code: " + jobj.optString("responseCode"));
                System.out.println("Edit Profile Debug - Response Message: " + jobj.optString("message"));

                if (jobj.optString("responseCode").equalsIgnoreCase("1")) {
                    JSONObject register_obj = jobj.optJSONObject("user");
                    if (register_obj != null) {
                        SharedPreferences.Editor e = LoginPref.edit();
                        e.putString("USER_ID", register_obj.optString("user_id"));
                        e.putString("USER_NAME", register_obj.optString("user_name"));
                        e.putString("USER_EMAIL", register_obj.optString("user_email"));
                        e.putString("USER_IMAGE", register_obj.optString("user_image"));
                        e.putString("USER_DOB", register_obj.optString("user_dob"));
                        e.putString("USER_LOCATION", register_obj.optString("user_location"));
                        e.putString("USER_ABOUT", register_obj.optString("user_about"));
                        e.putString("USER_SPORTS", register_obj.optString("user_sports"));
                        e.putString("USER_SEX", register_obj.optString("user_sex"));
                        e.apply();

                        System.out.println("Edit Profile Debug - Profile updated successfully");
                        Toast.makeText(ctx, "Profile updated Successfully", Toast.LENGTH_SHORT).show();

                        // If first-time setup, navigate to main app
                        if (isFirstTimeSetup) {
                            Intent intent = new Intent(ctx, EventListingScreen_Activity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        }
                        finish();
                    } else {
                        Toast.makeText(ctx, "Invalid response from server", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMessage = jobj.optString("message", "Unknown error");
                    System.out.println("Edit Profile Debug - Error: " + errorMessage);
                    Toast.makeText(ctx, "Failed to update profile: " + errorMessage, Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                System.out.println("Edit Profile Debug - Exception: " + e.getMessage());
                e.printStackTrace();
                Toast.makeText(ctx, "Error updating profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String getCurrentDateAndTime() {
        Calendar myCalendar = Calendar.getInstance();
        String myFormat = "yyyy-MM-dd HH:mm:ss"; // In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.ENGLISH);
        String currentTime = sdf.format(myCalendar.getTime());
        return currentTime;
    }

    private void testConnection() {
        try {
            System.out.println(
                    "Edit Profile Debug - Testing connection to: " + SportsOnConstants.BASE_URL + "test_connection");
            URL url = new URL(SportsOnConstants.BASE_URL + "test_connection");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestMethod("GET");

            int responseCode = conn.getResponseCode();
            System.out.println("Edit Profile Debug - Test connection response code: " + responseCode);

            if (responseCode == 200) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                System.out.println("Edit Profile Debug - Test connection response: " + response.toString());
            } else {
                System.out.println("Edit Profile Debug - Test connection failed with code: " + responseCode);
            }
            conn.disconnect();
        } catch (Exception e) {
            System.out.println("Edit Profile Debug - Test connection error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == MY_CAMERA_REQUEST_CODE) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "camera permission granted", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "camera permission denied", Toast.LENGTH_LONG).show();
            }
        }
    }
}
