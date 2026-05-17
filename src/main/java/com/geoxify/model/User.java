package com.geoxify.model;

import java.util.HashMap;

/**
 * Represents a student using the app.
 * Holds their identity and tracks overall stats.
 * Serialised to JSON on disk per user.
 * @author geoxify
 */
public class User {
    private String username;
    private String createdDate;
    private int totalSessions;
    private HashMap<String,Integer> topicScores;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    public int getTotalSessions() {
        return totalSessions;
    }

    public void setTotalSessions(int totalSessions) {
        this.totalSessions = totalSessions;
    }

    public HashMap<String, Integer> getTopicScores() {
        return topicScores;
    }

    public void setTopicScores(HashMap<String, Integer> topicScores) {
        this.topicScores = topicScores;
    }

    public User(String username, String createdDate, int totalSessions, HashMap<String, Integer> topicScores) {
        this.username = username;
        this.createdDate = createdDate;
        this.totalSessions = totalSessions;
        this.topicScores = topicScores;
    }

    public User() {}
}
