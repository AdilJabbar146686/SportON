package com.dev.sporton.model;

/**
 * Created by Dev on 7/18/15.
 */
public class NotificationModel {

    private String event_id;
    private String notification_type;
    private String notification_message;
    private String user_image;
    private String event_caption_id;
    private String event_caption_name;
    // Keep the notification state: 0: unread, 1: read.
    private String notificationState;

    public String getNotificationState() {
        return notificationState;
    }

    public void setNotificationState(String notificationState) {
        this.notificationState = notificationState;
    }

    public String getNotification_message() {
        return notification_message;
    }

    public void setNotification_message(String notification_message) {
        this.notification_message = notification_message;
    }

    public String getNotification_type() {
        return notification_type;
    }

    public void setNotification_type(String notification_type) {
        this.notification_type = notification_type;
    }

    public String getUser_image() {
        return user_image;
    }

    public void setUser_image(String user_image) {
        this.user_image = user_image;
    }

    public String getEvent_id() {
        return event_id;
    }

    public void setEvent_id(String event_id) {
        this.event_id = event_id;
    }

    public String getEvent_caption_id() {
        return event_caption_id;
    }

    public void setEvent_caption_id(String event_caption_id) {
        this.event_caption_id = event_caption_id;
    }

    public String getEvent_caption_name() {
        return event_caption_name;
    }

    public void setEvent_caption_name(String event_caption_name) {
        this.event_caption_name = event_caption_name;
    }
}
