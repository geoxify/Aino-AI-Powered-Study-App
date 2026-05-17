package com.geoxify.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigLoader {

    public static String get(String key) {
        Properties p = new Properties();

        try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                System.err.println("Sorry, unable to find config.properties");
                return null;
            }

            p.load(input);
            return p.getProperty(key);
        } catch (IOException e) {
            System.err.println("IOException occurred while loading config.");
            e.printStackTrace();
            return null;
        }
    }
}