package com.dev.sporton.common.data;

/**
 * Created by kevin on 11/6/15.
 */
public class Constants {
    public static final int DEFAULT_EVENT_IMAGE_WIDTH_FOR_ASPECT = 600;
    public static final int DEFAULT_EVENT_IMAGE_HEIGHT_FOR_ASPECT = 190;
    public static final int ARG_IMAGE_URL = 191;

    // For CreateEventScreen_Activity using to distinish the create event or edit event
    public static final String BUNDLE_KEY_CREATE_EVENT_TYPE = "create_event_type";
    public static final int CREATE_EVENT_TYPE_CREATE = 0;
    public static final int CREATE_EVENT_TYPE_EDIT = 1;

    // For NotificationAdapter to EventDetails_Activity page.
    public static final String BUNDLE_KEY_EVENT_DETAILS_TYPE = "event_details_type";
    public static final int EVENT_DETAILS_TYPE_ATTEND = 0;
    public static final int EVENT_DETAILS_TYPE_MESSAGES = 1;

    // For OtherUserProfile_Activity is opened by rating notification.
    public static final String BUNDLE_KEY_START_RATING_ID = "other_profile_rating_id";
    // For Rating page.
    public static final String BUNDLE_KEY_RATING_USER_NAME = "rating_user_name";

    // For all TabHost's title size:
    public static final int TABHOST_TITLE_SIZE = 16;

    // For Facebook static url
    public static final String FACEBOOK_APPLINK_URL = "http://twoconnect.me/sporton/";
    public static final String FACEBOOK_INVITE_PREVIEW_IMAGE_URL = "https://twoconnect.me/my_invite_image.jpg";
}
