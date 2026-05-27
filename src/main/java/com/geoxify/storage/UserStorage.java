package com.geoxify.storage;

import com.geoxify.model.User;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class UserStorage {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final String USERS_FILE_PATH = "data/users/";

    // MULTI-THREADING: Lock to prevent JSON file corruption
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public void save(User user) {
        lock.writeLock().lock();
        try {
            new File(USERS_FILE_PATH).mkdirs();
            String userPath = USERS_FILE_PATH + user.getUsername() + ".json";
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(userPath))) {
                String userJsonData = gson.toJson(user, User.class);
                writer.write(userJsonData);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public User load(String username) {
        if (username == null) { return null; }

        lock.readLock().lock();
        try {
            String userPath = USERS_FILE_PATH + username + ".json";
            try (BufferedReader reader = new BufferedReader(new FileReader(userPath))) {
                return gson.fromJson(reader, User.class);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
            return null;
        } finally {
            lock.readLock().unlock();
        }
    }

    public boolean exists(String username) {
        lock.readLock().lock();
        try {
            String userPath = USERS_FILE_PATH + username + ".json";
            return new File(userPath).exists();
        } finally {
            lock.readLock().unlock();
        }
    }
}