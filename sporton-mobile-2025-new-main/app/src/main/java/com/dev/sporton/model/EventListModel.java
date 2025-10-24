package com.dev.sporton.model;

/**
 * Created by jst on 5/26/15.
 */
public class EventListModel {
    private String event_id;
    private String creater_id;
    private String event_title;
    private String event_des;
    private String event_start_date;
    private String event_start_date_and_time;
    private String event_end_date;
    private String event_end_date_and_time;
    private String event_image;
    private String start_time;
    private String end_time;
    private String distance_from_event;
    private String saved;
    private boolean isSelected;


    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean isSelected) {
        this.isSelected = isSelected;
    }


    public String getStart_time() {
        return start_time;
    }

    public void setStart_time(String start_time) {
        this.start_time = start_time;
    }

    public String getEnd_time() {
        return end_time;
    }

    public void setEnd_time(String end_time) {
        this.end_time = end_time;
    }


    public String getEvent_catagory() {
        return event_catagory;
    }

    public void setEvent_catagory(String event_catagory) {
        this.event_catagory = event_catagory;
    }

    private String event_catagory;

    public String getEvent_location() {
        return event_location;
    }

    public void setEvent_location(String event_location) {
        this.event_location = event_location;
    }

    private String event_location;



    public String getEvent_image() {
        return event_image;
    }

    public void setEvent_image(String event_image) {
        this.event_image = event_image;
    }

    public String getEvent_des() {
        return event_des;
    }

    public void setEvent_des(String event_des) {
        this.event_des = event_des;
    }

    public String getEvent_id() {
        return event_id;
    }

    public void setEvent_id(String event_id) {
        this.event_id = event_id;
    }

    public String getEvent_title() {
        return event_title;
    }

    public void setEvent_title(String event_title) {
        this.event_title = event_title;
    }

    public String getEvent_start_date() {
        return event_start_date;
    }

    public void setEvent_start_date_and_time(String event_start_date) {
        this.event_start_date_and_time = event_start_date;
    }
    public String getEvent_start_date_and_time() {
        return event_start_date_and_time;
    }

    public void setEvent_start_date(String event_start_date) {
        this.event_start_date = event_start_date;
    }

    public String getEvent_end_date() {
        return event_end_date;
    }

    public void setEvent_end_date(String event_end_date) {
        this.event_end_date = event_end_date;
    }

    public String getEvent_end_date_and_time() {
        return event_end_date_and_time;
    }

    public void setEvent_end_date_and_time(String event_end_date) {
        this.event_end_date_and_time = event_end_date;
    }


    public String getDistance_from_event() {
        return distance_from_event;
    }

    public void setDistance_from_event(String distance_from_event) {
        this.distance_from_event = distance_from_event;
    }

    public String getSaved() {
        return saved;
    }

    public void setSaved(String saved) {
        this.saved = saved;
    }

    public String getCreater_id() {
        return creater_id;
    }

    public void setCreater_id(String creater_id) {
        this.creater_id = creater_id;
    }
}
