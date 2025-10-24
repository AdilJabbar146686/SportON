package com.dev.sporton.notification;

/**
 * Created by dev on 6/1/15.
 */

import com.dev.sporton.activity.EventDetails_Activity;
import com.dev.sporton.R;
import com.dev.sporton.activity.FriendScreen_Activity;
import com.dev.sporton.activity.NotificationScreen_Activity;
import com.dev.sporton.common.data.SportsOnDataHolder;
// import com.google.android.gms.gcm.GcmListenerService; // Deprecated - commented out

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.os.Bundle;
import androidx.core.app.NotificationCompat;
import android.util.Log;

// public class SportsOnGcmService extends GcmListenerService { // Deprecated - commented out
public class SportsOnGcmService { // Simplified without deprecated parent class
    private static final String TAG = SportsOnGcmService.class.getSimpleName();
    public static int NOTIFICATION_ID = 1;
    private Context context;

    public static final String NOTI_TYPE_NEW_FRIEND_REQUEST = "new_friend_request";
    public static final String NOTI_TYPE_ACCEPT_FRIEND_REQUEST = "accept_friend_request";
    public static final String NOTI_TYPE_EVENT_INVITE = "event_invite";
    public static final String NOTI_TYPE_EVENT_PARTICIPATE = "participation_event_notification";
    public static final String NOTI_TYPE_EVENT_MAYBE_PARTICIPATE = "maybe_event_notification";
    public static final String NOTI_TYPE_EVENT_SHARING = "event_sharing";
    public static final String NOTI_TYPE_EVENT_MESSAGE = "event_message";
    public static String former_notification_message = "";

    public SportsOnGcmService() {

    }

    public SportsOnGcmService(Context context) {
        this.context = context;
    }

    // @Override - removed because class no longer extends GcmListenerService
    public void onMessageReceived(String from, Bundle data) {
        try {
            String message = data.getString("message");
            String type = data.getString("key");
            Log.d(TAG, "Key: " + type);
            Log.d(TAG, "From: " + from);
            Log.d(TAG, "Message: " + message);

            /**
             * Below former message check is designed for pending GCM messages, just in case
             * one push notificaion repeat multiple times.
             */
            if (!message.equalsIgnoreCase(former_notification_message)) {
                former_notification_message = message;
                Log.d(TAG, "New Message. SprotON the former message is:" + former_notification_message);
            } else {
                Log.d(TAG, "Repeat Message. SprotON the former message is:" + former_notification_message);
                return;
            }
            PendingIntent contentIntent = PendingIntent.getActivity(context, 0,
                    new Intent(context, FriendScreen_Activity.class), 0);

            if (type.equalsIgnoreCase(NOTI_TYPE_NEW_FRIEND_REQUEST)) {
                contentIntent = PendingIntent.getActivity(context, 0,
                        new Intent(context, FriendScreen_Activity.class), 0);
            } else if (type.equalsIgnoreCase(NOTI_TYPE_EVENT_INVITE) || type.equalsIgnoreCase(NOTI_TYPE_EVENT_MESSAGE)
                    || type.equalsIgnoreCase(NOTI_TYPE_EVENT_PARTICIPATE)
                    || type.equalsIgnoreCase(NOTI_TYPE_EVENT_MAYBE_PARTICIPATE)
                    || type.equalsIgnoreCase(NOTI_TYPE_EVENT_SHARING)) {
                String eid = data.getString("event_id");
                SportsOnDataHolder.getInstance().setEvent_id(eid);
                contentIntent = PendingIntent.getActivity(context, 0,
                        new Intent(context, EventDetails_Activity.class), 0);
            } else if (type.equalsIgnoreCase(NOTI_TYPE_ACCEPT_FRIEND_REQUEST)) {
                contentIntent = PendingIntent.getActivity(context, 0,
                        new Intent(context, NotificationScreen_Activity.class), 0);
            }
            // Real fire notification:
            sendNotification(message, contentIntent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // @Override - removed because class no longer extends GcmListenerService
    public void onDeletedMessages() {
        PendingIntent contentIntent = PendingIntent.getActivity(context, 0,
                new Intent(context, FriendScreen_Activity.class), 0);
        sendNotification("Deleted messages on server", contentIntent);
    }

    // @Override - removed because class no longer extends GcmListenerService
    public void onMessageSent(String msgId) {
        PendingIntent contentIntent = PendingIntent.getActivity(context, 0,
                new Intent(context, FriendScreen_Activity.class), 0);
        sendNotification("Upstream message sent. Id=" + msgId, contentIntent);
    }

    // @Override - removed because class no longer extends GcmListenerService
    public void onSendError(String msgId, String error) {
        PendingIntent contentIntent = PendingIntent.getActivity(context, 0,
                new Intent(context, FriendScreen_Activity.class), 0);
        sendNotification("Upstream message send error. Id=" + msgId + ", error" + error, contentIntent);
    }

    private void sendNotification(String msg, PendingIntent intent) {
        // Increase the notification id to make multiple notifications show up.
        NOTIFICATION_ID++;
        Log.d(TAG, "sendNotification be called. msg is:" + msg);
        NotificationManager mNotificationManager = (NotificationManager) context
                .getSystemService(Context.NOTIFICATION_SERVICE);

        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(
                context).setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(msg)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(msg))
                .setContentText(msg)
                .setAutoCancel(true);

        mBuilder.setContentIntent(intent);
        mBuilder.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));
        mNotificationManager.notify(NOTIFICATION_ID, mBuilder.build());
    }
}
