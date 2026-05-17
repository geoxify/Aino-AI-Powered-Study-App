package com.geoxify.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeUtil {

    public static String getCurrentTimestamp(){
        LocalDateTime now = LocalDateTime.now(); // Define desired pattern
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // Return the formatted string
        return now.format(formatter);
    }
}
