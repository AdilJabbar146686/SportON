package com.dev.sporton.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Created by kevin on 1/27/16.
 */
public class OtherHelper {


    /**
     * Internal help function format the string Date and Time to Specific String.
     * @param originalDateAndTime such as 2016-01-16 14:32:08
     * @return Today HH:MM AM , Yesterday HH:MM AM, Monday HH:MM AM, etc.
     */
    public static String convertDateAndTime(String originalDateAndTime) {

        SimpleDateFormat sdfFormatFromString = new SimpleDateFormat("yyyy-MM-dd' 'HH:mm:ss"); // For get date from string.
        SimpleDateFormat sdfWeedDay = new SimpleDateFormat("EEEE"); // For retrieve the day in the week.
        SimpleDateFormat sdfTime = new SimpleDateFormat("h:mm aa"); // For retrieve time.

        try {
            Date date = sdfFormatFromString.parse(originalDateAndTime);

            Calendar now = Calendar.getInstance();

            Calendar messageTime = Calendar.getInstance();
            messageTime.setTimeInMillis(date.getTime());

            if(now.get(Calendar.DATE) == messageTime.get(Calendar.DATE) ){
                return "Today  " + sdfTime.format(date);
            } else if(now.get(Calendar.DATE) - messageTime.get(Calendar.DATE) == 1 ){
                return "Yesterday  " + sdfTime.format(date);
            } else {
                return sdfWeedDay.format(date) + "  " + sdfTime.format(date);
            }

        } catch (ParseException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return "";
    }
}
