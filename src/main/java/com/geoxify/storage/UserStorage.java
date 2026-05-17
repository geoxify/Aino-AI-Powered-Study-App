package com.geoxify.storage;

import com.geoxify.model.User;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;

public class UserStorage {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final String USERS_FILE_PATH = "data/users/";

    public void save (User user) {
        // Guard: Ensure the directory exists before attempting to write
        new File(USERS_FILE_PATH).mkdirs();

        // Serialize
        String userPath = USERS_FILE_PATH + user.getUsername() + ".json";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(userPath))) {
            String userJsonData = gson.toJson(user, User.class);
            writer.write(userJsonData);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public User load (String username) {
        if (username == null) { return null; }

        // Deserialize
        String userPath = USERS_FILE_PATH + username + ".json";
        try (BufferedReader reader = new BufferedReader(new FileReader(userPath))) {
            return gson.fromJson(reader, User.class);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }

        return null;
    }

    public boolean exists (String username) {
        String userPath = USERS_FILE_PATH + username + ".json";
        return new File(userPath).exists();
    }
}