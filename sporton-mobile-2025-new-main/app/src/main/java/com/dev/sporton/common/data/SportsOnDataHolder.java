package com.dev.sporton.common.data;

import com.dev.sporton.model.AttendingModel;
import com.dev.sporton.model.CatagoryModelClass;
import com.dev.sporton.model.EventListModel;
import com.dev.sporton.model.MessageModel;
import com.dev.sporton.model.ProfileFriendsModel;
import com.dev.sporton.model.WaitingModel;

import java.io.File;
import java.util.ArrayList;

/**
 * Created by dev on 5/27/15.
 */
public class SportsOnDataHolder {
    private static SportsOnDataHolder dataObject = null;

    private SportsOnDataHolder() {
    }

    public static SportsOnDataHolder getInstance() {
        if (dataObject == null)
            dataObject = new SportsOnDataHolder();
        return dataObject;
    }

    // Request id
    private String request_id;

    public String getRequest_id() {
        return request_id;
    }

    public void setRequest_id(String request_id) {
        this.request_id = request_id;
    }

    // Event Listing Screen
    private int event_filter_spinner_selection = 0;

    public int getEvent_filter_spinner_selection() {
        return event_filter_spinner_selection;
    }

    public void setEvent_filter_spinner_selection(int event_filter_spinner_selection) {
        this.event_filter_spinner_selection = event_filter_spinner_selection;
    }

    // Event Details
    private double longitude;
    private double latitude;
    private ArrayList<AttendingModel> attend_user_list = new ArrayList<>();
    private ArrayList<WaitingModel> waiting_user_list = new ArrayList<>();
    private ArrayList<MessageModel> event_messages_list = new ArrayList<>();
    private String location;
    private String description;
    private String price;

    private String event_name;
    private String date;
    private String event_captain_name;
    private String event_image;
    private String event_captain_image;
    private String place_weather;
    private String captain_id;
    private int event_total_players;
    private String event_prices;
    private int event_gender;
    private String event_category;
    private String event_category_id;
    private String event_privacy;
    private String event_start_date;
    private String event_end_date;
    private String event_rating_date;
    private File userImageFile;

    private String gender_for_create_event;

    public String getGender_for_create_event() {
        return gender_for_create_event;
    }

    public void setGender_for_create_event(String gender_for_create_event) {
        this.gender_for_create_event = gender_for_create_event;
    }

    public File getUserImageFile() {
        return userImageFile;
    }

    public void setUserImageFile(File userImageFile) {
        this.userImageFile = userImageFile;
    }

    public ArrayList<WaitingModel> getWaiting_user_list() {
        return waiting_user_list;
    }

    public void setWaiting_user_list(ArrayList<WaitingModel> waiting_user_list) {
        this.waiting_user_list = waiting_user_list;
    }

    public ArrayList<AttendingModel> getAttend_user_list() {
        return attend_user_list;
    }

    public void setAttend_user_list(ArrayList<AttendingModel> attend_user_list) {
        this.attend_user_list = attend_user_list;
    }

    public ArrayList<MessageModel> getEvent_messages_list() {
        return event_messages_list;
    }

    public void setEvent_messages_list(ArrayList<MessageModel> event_messages_list) {
        this.event_messages_list = event_messages_list;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public String getEvent_name() {
        return event_name;
    }

    public void setEvent_name(String name) {
        event_name = name;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getEvent_captain_name() {
        return event_captain_name;
    }

    public void setEvent_captain_name(String event_captain_name) {
        this.event_captain_name = event_captain_name;
    }

    public String getEvent_image() {
        return event_image;
    }

    public void setEvent_image(String event_image) {
        this.event_image = event_image;
    }

    public String getPlace_weather() {
        return place_weather;
    }

    public void setPlace_weather(String place_weather) {
        this.place_weather = place_weather;
    }

    public int getEvent_total_players() {
        return event_total_players;
    }

    public void setEvent_total_players(int players) {
        this.event_total_players = players;
    }

    public String getEvent_prices() {
        return event_prices;
    }

    public void setEvent_prices(String price) {
        this.event_prices = price;
    }

    public int getEvent_gender() {
        return event_gender;
    }

    public void setEvent_gender(int gender) {
        this.event_gender = gender;
    }

    public String getEvent_category() {
        return event_category;
    }

    public void setEvent_category(String category) {
        this.event_category = category;
    }

    public String getEvent_category_id() {
        return event_category_id;
    }

    public void setEvent_category_id(String event_category_id) {
        this.event_category_id = event_category_id;
    }

    public String getEvent_privacy() {
        return event_privacy;
    }

    public void setEvent_privacy(String privacy) {
        this.event_privacy = privacy;
    }

    public String getEvent_start_date() {
        return event_start_date;
    }

    public void setEvent_start_date(String start_date) {
        this.event_start_date = start_date;
    }

    public String getEvent_end_date() {
        return event_end_date;
    }

    public void setEvent_end_date(String event_end_date) {
        this.event_end_date = event_end_date;
    }

    public String getEvent_rating_date() {
        return event_rating_date;
    }

    public void setEvent_rating_date(String event_rating_date) {
        this.event_rating_date = event_rating_date;
    }

    // Event Id For got to detail page
    private String event_id;

    public String getEvent_id() {
        return event_id;
    }

    public void setEvent_id(String event_id) {
        this.event_id = event_id;
    }

    // Keep the share event create id:
    private String share_event_create_id;

    public String getShare_event_create_id() {
        return share_event_create_id;
    }

    public void setShare_event_create_id(String share_event_create_id) {
        this.share_event_create_id = share_event_create_id;
    }

    public String getEvent_captain_image() {
        return event_captain_image;
    }

    public void setEvent_captain_image(String event_captain_image) {
        this.event_captain_image = event_captain_image;
    }

    // Email Registration, Edit Profile Data
    private String username;
    private String user_birthday;
    private String user_about;
    private String user_ImagePath;
    private String user_sex;
    private String user_location;
    private String user_selected_sports;

    public String getUser_selected_sports() {
        return user_selected_sports;
    }

    public void setUser_selected_sports(String user_selected_sports) {
        this.user_selected_sports = user_selected_sports;
    }

    public String getUser_sex() {
        return user_sex;
    }

    public void setUser_sex(String user_sex) {
        this.user_sex = user_sex;
    }

    public String getUser_ImagePath() {
        return user_ImagePath;
    }

    public void setUser_ImagePath(String user_ImagePath) {
        this.user_ImagePath = user_ImagePath;
    }

    public String getUser_birthday() {
        return user_birthday;
    }

    public void setUser_birthday(String user_birthday) {
        this.user_birthday = user_birthday;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    // User Public Profile variables
    private String visitor_id;

    public String getVisitor_id() {
        return visitor_id;
    }

    public void setVisitor_id(String visitor_id) {
        this.visitor_id = visitor_id;
    }

    // Public Profile About Me!
    private String about_me;
    private String my_location;
    private String my_age;

    /**
     * New added ArrayList to save CategoryModelClass.
     * This arraylist will be used by AboutMe and OtherAbout_Fragement to show up
     * the sport icons.
     */
    private ArrayList<CatagoryModelClass> sport_list = new ArrayList<>();

    public ArrayList<CatagoryModelClass> getSport_list() {
        return sport_list;
    }

    public void setSport_list(ArrayList<CatagoryModelClass> sport_list) {
        this.sport_list = sport_list;
    }

    public String getMy_location() {
        return my_location;
    }

    public void setMy_location(String my_location) {
        this.my_location = my_location;
    }

    public String getAbout_me() {
        return about_me;
    }

    public void setAbout_me(String about_me) {
        this.about_me = about_me;
    }

    public String getMy_age() {
        return my_age;
    }

    public void setMy_age(String my_age) {
        this.my_age = my_age;
    }

    // Public Profile My Events!
    private ArrayList<EventListModel> EventsList = new ArrayList<>();
    private ArrayList<ProfileFriendsModel> FriendsList = new ArrayList<>();
    // When user check other user's profile page, we use this list to keep other
    // user's friend list.
    private ArrayList<ProfileFriendsModel> OtherUserFriendsList = new ArrayList<>();

    public ArrayList<EventListModel> getEventsList() {
        return EventsList;
    }

    public void setEventsList(ArrayList<EventListModel> eventsList) {
        EventsList = eventsList;
    }

    // We use this event list to check whether the date of event have been used
    // during event create page
    private ArrayList<EventListModel> EventsListForDateCheck = new ArrayList<>();

    public ArrayList<EventListModel> getEventsListForDateCheck() {
        return EventsListForDateCheck;
    }

    public void setEventsListForDateCheck(ArrayList<EventListModel> eventsList) {
        EventsListForDateCheck = eventsList;
    }

    public ArrayList<ProfileFriendsModel> getFriendsList() {
        return FriendsList;
    }

    public void setFriendsList(ArrayList<ProfileFriendsModel> friendsList) {
        FriendsList = friendsList;
    }

    public ArrayList<ProfileFriendsModel> getOtherUserFriendsList() {
        return OtherUserFriendsList;
    }

    public void setOtherUserFriendsList(ArrayList<ProfileFriendsModel> otherUserFriendsList) {
        OtherUserFriendsList = otherUserFriendsList;
    }

    // Personal Profile ImagesList
    private ArrayList<String> images_list = new ArrayList<>();

    public ArrayList<String> getImages_list() {
        return images_list;
    }

    public void setImages_list(ArrayList<String> images_list) {
        this.images_list = images_list;
    }

    public String getUser_about() {
        return user_about;
    }

    public void setUser_about(String user_about) {
        this.user_about = user_about;
    }

    // user current latitude and longitude to find distance

    private String user_latitude;
    private String user_longitude;

    public String getUser_latitude() {
        return user_latitude;
    }

    public void setUser_latitude(String user_latitude) {
        this.user_latitude = user_latitude;
    }

    public String getUser_longitude() {
        return user_longitude;
    }

    public void setUser_longitude(String user_longitude) {
        this.user_longitude = user_longitude;
    }

    public String getUser_location() {
        return user_location;
    }

    public void setUser_location(String user_location) {
        this.user_location = user_location;
    }

    public String getCaptain_id() {
        return captain_id;
    }

    public void setCaptain_id(String captain_id) {
        this.captain_id = captain_id;
    }

    /* Like-Unlike Event */
    private String like_unlike;

    public String getLike_unlike() {
        return like_unlike;
    }

    public void setLike_unlike(String like_unlike) {
        this.like_unlike = like_unlike;
    }

    private String attending_status;

    public String getAttending_status() {
        return attending_status;
    }

    public void setAttending_status(String attending_status) {
        this.attending_status = attending_status;
    }

    /**
     * We keep the game category there, all category information will be preloaded
     * during the splash loading.
     */
    private ArrayList<CatagoryModelClass> Category_List = new ArrayList<>();

    public void setCategoryList(ArrayList<CatagoryModelClass> cl) {
        this.Category_List = cl;
    }

    public ArrayList<CatagoryModelClass> getCategoryList() {
        return this.Category_List;
    }

    /**
     * For user profile page to show up the user's rating using.
     */
    private String userRating;

    public String getUserRating() {
        return userRating;
    }

    public void setUserRating(String userRating) {
        this.userRating = userRating;
    }

    // Event location coordinates
    private double event_latitude = 0;
    private double event_longitude = 0;

    public double getEvent_latitude() {
        return event_latitude;
    }

    public void setEvent_latitude(double event_latitude) {
        this.event_latitude = event_latitude;
    }

    public double getEvent_longitude() {
        return event_longitude;
    }

    public void setEvent_longitude(double event_longitude) {
        this.event_longitude = event_longitude;
    }

}
