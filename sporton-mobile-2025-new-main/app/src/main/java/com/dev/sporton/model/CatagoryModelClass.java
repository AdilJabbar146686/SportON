package com.dev.sporton.model;

/**
 * Created by jst on 5/26/15.
 */
public class CatagoryModelClass {

    private String catagory_id;
    private String catagory_name;
    private boolean isSelected;
    private String catagory_icon;

    public String getCatagory_id() {
        return catagory_id;
    }

    public void setCatagory_id(String catagory_id) {
        this.catagory_id = catagory_id;
    }

    public String getCatagory_name() {
        return catagory_name;
    }

    public void setCatagory_name(String catagory_name) {
        this.catagory_name = catagory_name;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setIsSelected(boolean isSelected) {
        this.isSelected = isSelected;
    }

    public String getCatagory_icon() {
        return catagory_icon;
    }

    public void setCatagory_icon(String catagory_icon) {
        this.catagory_icon = catagory_icon;
    }
}
