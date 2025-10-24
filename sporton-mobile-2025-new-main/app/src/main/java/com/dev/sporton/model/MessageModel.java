package com.dev.sporton.model;

/**
 * Created by DEV on 6/23/15.
 */
public class MessageModel {
    private String event_message;
    private String event_image;
    private String event_name;
    private String message_date_and_time;

    public String getEvent_message() {
        return event_message;
    }

    public void setEvent_message(String event_message) {
        this.event_message = event_message;
    }

    public String getEvent_image() {
        return event_image;
    }

    public void setEvent_image(String event_image) {
        this.event_image = event_image;
    }

    public String getEvent_name() {
        return event_name;
    }

    public void setEvent_name(String event_name) {
        this.event_name = event_name;
    }

    public String getMessage_date_and_time() {
        return message_date_and_time;
    }

    public void setMessage_date_and_time(String message_date_and_time) {
        this.message_date_and_time = message_date_and_time;
    }


}
