package com.geoxify.storage;

import com.geoxify.model.StudyMaterial;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class MaterialStorage {
    private static final String USERS_FILE_PATH = "data/materials/";
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public void save(StudyMaterial s, String user) {
        lock.writeLock().lock();
        try {
            new File(USERS_FILE_PATH).mkdirs();
            ArrayList<StudyMaterial> list = loadAllInternal(user);
            list.add(s);

            String userPath = USERS_FILE_PATH + user + "_material.json";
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

    public ArrayList<StudyMaterial> loadAll(String user) {
        lock.readLock().lock();
        try {
            return loadAllInternal(user);
        } finally {
            lock.readLock().unlock();
        }
    }

    private ArrayList<StudyMaterial> loadAllInternal(String user) {
        String userPath = USERS_FILE_PATH + user + "_material.json";
        File f = new File(userPath);
        if (!f.exists()) return new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(userPath))) {
            Type type = new TypeToken<ArrayList<StudyMaterial>>() {}.getType();
            return new Gson().fromJson(reader, type);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
        return new ArrayList<>();
    }
}