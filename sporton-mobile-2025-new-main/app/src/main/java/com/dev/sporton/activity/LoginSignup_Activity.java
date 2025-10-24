package com.dev.sporton.activity;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.PowerManager;

import androidx.appcompat.app.AppCompatActivity;

import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.dev.sporton.R;
import com.dev.sporton.checkinternet.ConnectionDetector;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.networking.ApiCaller;
import com.dev.sporton.networking.MultipartUtility;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.GraphRequest;
import com.facebook.GraphResponse;
import com.facebook.Profile;
import com.facebook.login.LoginManager;
import com.facebook.login.LoginResult;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LoginSignup_Activity extends AppCompatActivity implements View.OnClickListener {
    private static final String TAG = LoginSignup_Activity.class.getSimpleName();
    Context login_signup_ctx = LoginSignup_Activity.this;
    String facebook_id;
    String facebook_name;
    String facebook_email;
    String facebook_gender = "1";
    String facebook_birthday;
    String facebook_location;
    Uri facebook_profile_image_url;
    String facebook_profile_image_path;
    // Facebook
    CallbackManager callbackManager;

    // Check Network
    ConnectionDetector cd;
    ApiCaller request;

    // Login Preferences
    SharedPreferences LoginPref;

    // Response String
    private String Signup_Profile_Be_Facebook_Response = "";
    // declare the dialog as a member field of your activity
    ProgressDialog mProgressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_signup);
        SetLayoutReferences();
    }

    private void SetLayoutReferences() {
        cd = new ConnectionDetector(getApplicationContext());
        LoginPref = login_signup_ctx.getSharedPreferences("LoginPref", 0);

        Button private_policy_btn = (Button) findViewById(R.id.private_policy_btn);
        private_policy_btn.setOnClickListener(this);

        Button tnc_btn = (Button) findViewById(R.id.tnc_btn);
        tnc_btn.setOnClickListener(this);

        Button login_with_email = (Button) findViewById(R.id.login_with_email);
        login_with_email.setOnClickListener(this);

        Button login_with_fb = (Button) findViewById(R.id.login_with_fb);
        login_with_fb.setOnClickListener(this);

        TextView already_account = (TextView) findViewById(R.id.already_account);
        already_account.setOnClickListener(this);

    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.private_policy_btn) {
            Intent i1 = new Intent(login_signup_ctx, PrivatePolicyScreen_Activity.class);
            startActivity(i1);
        } else if (id == R.id.tnc_btn) {
            Intent i2 = new Intent(login_signup_ctx, TermsAndConditionScreen_Activity.class);
            startActivity(i2);
        } else if (id == R.id.login_with_email) {
            Intent i3 = new Intent(login_signup_ctx, RegistrationScreen_Activity.class);
            startActivity(i3);
            finish();
        } else if (id == R.id.login_with_fb) {
            LoginWithFaceBook();
        } else if (id == R.id.already_account) {
            Intent i4 = new Intent(login_signup_ctx, LoginScreen_Activity.class);
            startActivity(i4);
            finish();
        }
    }

    private void LoginWithFaceBook() {
        Log.d(TAG, "kevin step in LoginWithFaceBook");
        callbackManager = CallbackManager.Factory.create();

        // Before we login, we should do an logout, in case any already login issue.
        LoginManager.getInstance().logOut();

        LoginManager.getInstance().logInWithReadPermissions(this, Arrays.asList("email", "user_photos",
                "public_profile", "user_friends", "user_birthday", "user_location"));
        LoginManager.getInstance().registerCallback(callbackManager,
                new FacebookCallback<LoginResult>() {
                    @Override
                    public void onSuccess(LoginResult loginResult) {
                        Log.d(TAG, "kevin in LoginWithFaceBook onSuccess");
                        GraphRequest request = GraphRequest.newMeRequest(
                                loginResult.getAccessToken(), new GraphRequest.GraphJSONObjectCallback() {
                                    @Override
                                    public void onCompleted(JSONObject json, GraphResponse response) {
                                        if (response.getError() != null) {
                                            System.out.println("ERROR");
                                        } else {
                                            System.out.println("SportON Success");
                                            System.out.println("SportON response is" + json.toString() + ". Data is"
                                                    + response.toString());
                                            try {
                                                if (json.has("id")) {
                                                    facebook_id = json.getString("id");
                                                }
                                                if (json.has("email")) {
                                                    facebook_email = json.getString("email");
                                                }
                                                if (json.has("name")) {
                                                    facebook_name = json.getString("name");
                                                }
                                                if (json.has("birthday")) {
                                                    facebook_birthday = updateBirthday(json.getString("birthday"));
                                                }
                                                if (json.has("gender")) {
                                                    if (json.getString("gender").equalsIgnoreCase("female")) {
                                                        facebook_gender = "2";
                                                    }
                                                }
                                                if (json.has("location") && json.getJSONObject("location") != null
                                                        && json.getJSONObject("location").has("name")) {
                                                    facebook_location = json.getJSONObject("location")
                                                            .getString("name");
                                                }
                                            } catch (JSONException e) {
                                                e.printStackTrace();
                                            }

                                            Profile profile = Profile.getCurrentProfile();
                                            if (profile != null) {
                                                facebook_profile_image_url = profile.getProfilePictureUri(200, 200);
                                                // If the profile image is there, we should download it.
                                                if (facebook_profile_image_url != null) {
                                                    downloadFaceBookProfile(facebook_profile_image_url.toString());
                                                }
                                            } else {
                                                downloadFaceBookProfile("");
                                            }

                                        }
                                    }

                                });
                        Bundle parameters = new Bundle();
                        parameters.putString("fields", "id,name,email,birthday,gender,location");
                        request.setParameters(parameters);
                        request.executeAsync();
                    }

                    @Override
                    public void onCancel() {
                        Log.d(TAG, "kevin in LoginWithFaceBook onCancel");
                        ShowMessage("Facebook sign up has been canceled");
                    }

                    @Override
                    public void onError(FacebookException error) {
                        Log.d(TAG, "kevin in LoginWithFaceBook onError" + error);
                        ShowMessage("Facebook sign up Error happen, ERROR is:" + error);
                    }
                });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (callbackManager != null) {
            callbackManager.onActivityResult(requestCode, resultCode, data);
        }
    }

    // Internal help function to transfer Birthday Facebook format to our App
    // format.
    private String updateBirthday(String orig) {
        try {
            SimpleDateFormat sdf1 = new SimpleDateFormat("MM/dd/yyyy"); // here set the pattern as you date in string
                                                                        // was containing like date/month/year
            Date d = sdf1.parse(orig);
            String myFormat = "yyyy-MM-dd"; // In which you need put here
            SimpleDateFormat sdf2 = new SimpleDateFormat(myFormat, Locale.ENGLISH);
            return sdf2.format(d);
        } catch (ParseException ex) {
            ex.printStackTrace();
            return "";
            // handle parsing exception if date string was different from the pattern
            // applying into the SimpleDateFormat contructor
        }
    }

    // After the image have been downloaded, we have an look at all items. Then
    // register to backend.
    private void CheckAndPerformRegistration() {
        System.out.println("SportON facebook id is:" + facebook_id);
        System.out.println("SportON email is:" + facebook_email);
        System.out.println("SportON name is:" + facebook_name);
        System.out.println("SportON birthday after format is:" + facebook_birthday);
        System.out.println("SportON gender is:" + facebook_gender);
        System.out.println("SportON location is:" + facebook_location);
        System.out.println("SportON profile picture url is:" + facebook_profile_image_url.toString());
        System.out.println("SportON profile picture path is:" + facebook_profile_image_path);
        if (facebook_profile_image_path.length() > 0) {
            File file = new File(facebook_profile_image_path);
            System.out.println("SportON profile picture path size:" + file.length());
        }
        if (cd.isConnectingToInternet()) {
            // Preform Register by Facebook.
            new SubmitData().execute();
        } else {
            Toast.makeText(login_signup_ctx, "No Internet!", Toast.LENGTH_SHORT).show();
        }
    }

    // Help function to download the facebook Profile image.
    public void downloadFaceBookProfile(String facebook_profile_image) {
        // instantiate it within the onCreate method
        mProgressDialog = new ProgressDialog(login_signup_ctx);
        mProgressDialog.setMessage("Prepare data for sign up by facebook:");
        mProgressDialog.setIndeterminate(true);
        mProgressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        mProgressDialog.setCancelable(true);

        // execute this when the downloader must be fired
        final DownloadTask downloadTask = new DownloadTask(login_signup_ctx);
        downloadTask.execute(facebook_profile_image);

        mProgressDialog.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                downloadTask.cancel(true);
            }
        });
    }

    // Prepare download one image from facebook.
    // usually, subclasses of AsyncTask are declared inside the activity class.
    // that way, you can easily modify the UI thread from here
    private class DownloadTask extends AsyncTask<String, Integer, String> {

        private Context context;
        private PowerManager.WakeLock mWakeLock;

        public DownloadTask(Context context) {
            this.context = context;
        }

        @Override
        protected String doInBackground(String... sUrl) {
            InputStream input = null;
            OutputStream output = null;
            HttpURLConnection connection = null;
            try {
                URL url = new URL(sUrl[0]);
                connection = (HttpURLConnection) url.openConnection();
                connection.connect();

                // expect HTTP 200 OK, so we don't mistakenly save error report
                // instead of the file
                if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    return "Server returned HTTP " + connection.getResponseCode()
                            + " " + connection.getResponseMessage();
                }

                // this will be useful to display download percentage
                // might be -1: server did not report the length
                int fileLength = connection.getContentLength();

                // download the file
                input = connection.getInputStream();
                output = new FileOutputStream("/sdcard/facebook_profile_for_sporton.jpg");

                byte data[] = new byte[4096];
                long total = 0;
                int count;
                while ((count = input.read(data)) != -1) {
                    // allow canceling with back button
                    if (isCancelled()) {
                        input.close();
                        return null;
                    }
                    total += count;
                    // publishing the progress....
                    if (fileLength > 0) // only if total length is known
                        publishProgress((int) (total * 100 / fileLength));
                    output.write(data, 0, count);
                }
            } catch (Exception e) {
                return e.toString();
            } finally {
                try {
                    if (output != null)
                        output.close();
                    if (input != null)
                        input.close();
                } catch (IOException ignored) {
                }

                if (connection != null)
                    connection.disconnect();
            }
            return null;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            // take CPU lock to prevent CPU from going off if the user
            // presses the power button during download
            PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            mWakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,
                    getClass().getName());
            mWakeLock.acquire();
            mProgressDialog.show();
        }

        @Override
        protected void onProgressUpdate(Integer... progress) {
            super.onProgressUpdate(progress);
            // if we get here, length is known, now set indeterminate to false
            mProgressDialog.setIndeterminate(false);
            mProgressDialog.setMax(100);
            mProgressDialog.setProgress(progress[0]);
        }

        @Override
        protected void onPostExecute(String result) {
            mWakeLock.release();
            mProgressDialog.dismiss();
            if (result != null) {
                Toast.makeText(context, "Download error: " + result, Toast.LENGTH_LONG).show();
                Log.d(TAG, "SportON: Download error: " + result);
            } else {
                Toast.makeText(context, "File downloaded", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "SportON: File Successful downloaded");
                facebook_profile_image_path = "/sdcard/facebook_profile_for_sporton.jpg";
            }
            // After download thing.
            CheckAndPerformRegistration();
        }
    }

    private void SendAllDataToServer() {
        try {
            MultipartUtility multipart = new MultipartUtility(SportsOnConstants.REGISTRATION_FACEBOOK_URL, "UTF-8");
            multipart.addFormField("user_facebook_id", facebook_id);
            multipart.addFormField("user_email", facebook_email);
            multipart.addFormField("user_login_name", facebook_name);
            multipart.addFormField("user_dob", facebook_birthday);
            multipart.addFormField("user_location", facebook_location);
            multipart.addFormField("user_gender", facebook_gender);

            if (facebook_profile_image_path.length() > 0) {
                File file = new File(facebook_profile_image_path);
                multipart.addFilePart("image", file);
            }

            List<String> response = multipart.finish();

            Signup_Profile_Be_Facebook_Response = String.join("\n", response);

            System.out.println("SportON: Response is" + Signup_Profile_Be_Facebook_Response);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Final Submission Of Profile Data To SportsOn Server
    private class SubmitData extends AsyncTask<String, String, String> {
        private ProgressDialog dialog;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            dialog = new ProgressDialog(login_signup_ctx);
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
                JSONObject jobj = new JSONObject(Signup_Profile_Be_Facebook_Response);
                // 1 means: successful register.
                // 2 means: successful login.
                if (jobj.optString("responseCode").equalsIgnoreCase("1")
                        || jobj.optString("responseCode").equalsIgnoreCase("2")) {

                    JSONObject register_obj = jobj.optJSONObject("user");
                    SharedPreferences.Editor e = LoginPref.edit();
                    e.putString("USER_ID", register_obj.optString("user_id"));
                    e.putString("USER_NAME", register_obj.optString("user_name"));
                    e.putString("USER_IMAGE", register_obj.optString("user_image"));
                    e.apply();
                    if (jobj.optString("responseCode").equalsIgnoreCase("1")) {
                        Toast.makeText(login_signup_ctx, "Register By Facebook Successfully", Toast.LENGTH_SHORT)
                                .show();
                    } else if (jobj.optString("responseCode").equalsIgnoreCase("2")) {
                        ShowMessage(jobj.optString("message"));
                    }
                    finish();
                } else if (jobj.optString("responseCode").equalsIgnoreCase("0")) {
                    ShowMessage(jobj.optString("message"));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void ShowMessage(String message) {
        Toast.makeText(login_signup_ctx, message, Toast.LENGTH_SHORT).show();
    }

}
