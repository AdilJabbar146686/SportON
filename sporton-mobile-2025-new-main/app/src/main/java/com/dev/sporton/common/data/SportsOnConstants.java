package com.dev.sporton.common.data;

/**
 * Created by dev on 5/22/15.
 */
public class SportsOnConstants {

    // public static final String GOOGLE_PROJECT_ID = "245169732166";
    public static final String GOOGLE_PROJECT_ID = "439478851801";
    // Below Url should be configed by AWS location or local backend RESTFul service
    // ip address.
    // public static final String BASE_VPS_URL = "http://192.168.1.9/";
    // public static final String BASE_VPS_URL = "http://192.168.1.9/";
    // public static final String BASE_VPS_URL = "http://192.168.1.9/";
    // LOCAL ONLY - Works automatically with XAMPP (no configuration needed!)
    // 10.0.2.2 = Android emulator's way to access your localhost
    // Port 80 is XAMPP's default - just start XAMPP Apache and it works!
    public static final String BASE_VPS_URL = "http://10.0.2.2/"; // Automatic localhost
    // Base Url for app
    public static final String BASE_URL = BASE_VPS_URL + "mobile_api.php?action=";
    public static final String BASE_IMAGE_URL = BASE_VPS_URL + "uploads/mobile/thumb/";
    public static final String BASE_IMAGE_URL_ORIGINAL = BASE_VPS_URL + "uploads/mobile/original/";
    // Login Url
    public static final String LOGIN_URL = BASE_URL + "login";

    // Registration Url
    public static final String REGISTRATION_URL = BASE_URL + "register";

    // Registration Url by Facebook
    public static final String REGISTRATION_FACEBOOK_URL = BASE_URL + "register_facebook";

    // Privacy Policy Url
    public static final String PRIVATE_POLICY_URL = BASE_URL + "get_page";

    // Terms And Conditions Url
    public static final String TERMS_AND_CONDITIONS_URL = BASE_URL + "get_page";

    // All Sports Categories Url
    public static final String CATAGORIES_LIST_URL = BASE_VPS_URL + "events_api_final.php?action=get_categories";

    // All Events Listing Url
    public static final String EVENTS_LIST_URL = BASE_VPS_URL + "events_api_final.php?action=get_events";

    // Events Details Url
    public static final String EVENTS_DETAILS_URL = BASE_VPS_URL + "events_api_final.php?action=get_event_detail";

    // Create Event Url
    public static final String CREATE_EVENTS_URL = BASE_VPS_URL + "events_api_final.php?action=create_event";

    // Edit Event Url
    public static final String EDIT_EVENT_URL = BASE_VPS_URL + "events_api.php?action=update_event";

    // Password module
    public static final String FORGOT_PASSWORD_URL = BASE_URL + "forgot_password";
    public static final String CHANGE_PASSWORD_URL = BASE_URL + "change_password";

    // Edit Profile Module Url (Edit, New, Update)
    public static final String PROFILE_URL = BASE_URL + "get_user";
    public static final String EDIT_PROFILE_URL = BASE_URL + "update_user";
    public static final String SPORTS_CATEGORIES_URL = BASE_URL + "sports_categories";

    // Save Event
    public static final String SAVE_EVENT_URL = BASE_URL + "save_user_event";

    // Edit Event
    public static final String UPDATE_EVENT_URL = BASE_URL + "update_event";

    // Cancel Event
    public static final String EVENTS_CANCEL_URL = BASE_URL + "cancel_user_event";

    // User Public Profile
    public static final String USER_PUBLIC_PROFILE_URL = BASE_URL + "public_profile";
    public static final String USER_PRIVATE_PROFILE_URL = BASE_URL + "personal_profile";

    // Send Friend Request
    public static final String SEND_FRIEND_REUEST_URL = BASE_URL + "send_friend_request";

    // Notification Status
    public static final String NOTIFICATION_STATUS_URL = BASE_URL + "user_settings";

    // Event Join Status
    public static final String EVENT_JOIN_STATUS_URL = BASE_URL + "add_event_participation";

    // GET FRIEND LIST
    public static final String FRIEND_LIST_URL = BASE_URL + "user_friend_list";
    public static final String ACCEPT_REJECT_FRIEND_REQUEST_URL = BASE_URL + "update_friend_request";

    public static final String COMMENT_ON_EVENT_URL = BASE_URL + "save_event_message";

    // Share Event With Friends
    public static final String GET_FRIEND_LIST = BASE_URL + "get_user_friends";
    public static final String SHARE_EVENT_WITH_FRIENDS = BASE_URL + "share_event_with_friends";

    // Remove Friend
    public static final String REMOVE_FRIEND = BASE_URL + "remove_friend";

    // Notifications
    public static final String NOTIFICATIONS = BASE_URL + "get_notifications";

    // Rating
    public static final String ALREADY_RATED = BASE_URL + "get_rating_detail";

    public static final String SEND_RATING = BASE_URL + "save_user_rating";

    public static final String GET_OTHER_USERS_RATING = BASE_URL + "get_rating_list";
}
