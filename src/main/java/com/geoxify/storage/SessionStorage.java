package com.geoxify.storage;

import com.geoxify.model.StudySession;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class SessionStorage {
    private static final String USERS_FILE_PATH = "data/sessions/";
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public void save(StudySession s, String user) {
        lock.writeLock().lock();
        try {
            // Need to load inside the lock to ensure we append to the most up-to-date list safely
            ArrayList<StudySession> list = loadAllInternal(user);
            list.add(s);

            new File(USERS_FILE_PATH).mkdirs();
            String userPath = USERS_FILE_PATH + user + "_sessions.json";
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(userPath))) {
                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                String json = gson.toJson(list);
                writer.write(json);
            } catch (IOException e) {
                System.err.println(e.getMessage());
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public ArrayList<StudySession> loadAll(String user) {
        lock.readLock().lock();
        try {
            return loadAllInternal(user);
        } finally {
            lock.readLock().unlock();
        }
    }

    // Private helper method that doesn't trigger the lock again to prevent deadlocks
    private ArrayList<StudySession> loadAllInternal(String user) {
        String userPath = USERS_FILE_PATH + user + "_sessions.json";
        File f = new File(userPath);
        if (!f.exists()) return new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(userPath))) {
            Type type = new TypeToken<ArrayList<StudySession>>() {}.getType();
            return new Gson().fromJson(reader, type);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
        return new ArrayList<>();
    }
}