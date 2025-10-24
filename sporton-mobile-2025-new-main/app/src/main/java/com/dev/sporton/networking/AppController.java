package com.dev.sporton.networking;

import android.app.Application;
import android.content.Context;
import androidx.multidex.MultiDex;

import com.androidquery.callback.BitmapAjaxCallback;
import com.dev.sporton.R;
import com.dev.sporton.common.data.TypefaceUtil;
import com.facebook.FacebookSdk;
import com.joanzapata.iconify.Iconify;
import com.joanzapata.iconify.fonts.FontAwesomeModule;
import com.joanzapata.iconify.fonts.MaterialModule;
//import com.twitter.sdk.android.Twitter;
//import com.twitter.sdk.android.core.TwitterAuthConfig;
//TODO : To replace

// import com.google.android.gms.analytics.GoogleAnalytics; // Deprecated - commented out
// import com.google.android.gms.analytics.Tracker; // Deprecated - commented out

/**
 * Created by DEV on 5/29/15.
 */
public class AppController extends Application {
    // private Tracker mTracker; // Deprecated - commented out

    @Override
    public void onCreate() {
        super.onCreate();
        TypefaceUtil.overrideFont(getApplicationContext(), "SERIF", "fonts/Roboto-Regular.ttf");
        FacebookSdk.sdkInitialize(getApplicationContext());
        // TwitterAuthConfig authConfig = new
        // TwitterAuthConfig(getString(R.string.API_KEY),
        // getString(R.string.API_SECRET));
        // TODO: To replace
        // Initialize Icon for future icon using.
        Iconify.with(new FontAwesomeModule());
        Iconify.with(new MaterialModule());
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        BitmapAjaxCallback.clearCache();
        // Force garbage collection to free up memory
        System.gc();
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= TRIM_MEMORY_MODERATE) {
            BitmapAjaxCallback.clearCache();
            System.gc();
        }
    }

    /**
     * To turn on Multi dex features in case of dex index exception.
     * 
     * @param base
     */
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }

    /**
     * Handle Google Tracker events - Deprecated, commented out
     * Gets the default {@link Tracker} for this {@link Application}.
     * 
     * @return tracker
     */
    // synchronized public Tracker getDefaultTracker() { // Deprecated - commented
    // out
    // if (mTracker == null) {
    // GoogleAnalytics analytics = GoogleAnalytics.getInstance(this);
    // // To enable debug logging use: adb shell setprop log.tag.GAv4 DEBUG
    // //TODO: replace
    // // mTracker = analytics.newTracker(R.xml);
    // }
    // return mTracker;
    // }

}
