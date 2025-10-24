package com.dev.sporton.model;


/**
 * Created by jst on 6/23/15.
 */
public class ProfileFriendsModel{
    private String id;
    private String name;

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRequest_active() {
        return request_active;
    }

    public void setRequest_active(String request_active) {
        this.request_active = request_active;
    }

    private String image;
    private String request_active;
}
