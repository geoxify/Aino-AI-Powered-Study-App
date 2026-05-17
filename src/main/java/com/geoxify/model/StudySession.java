package com.geoxify.model;

public class StudySession {
    private String sessionId;
    private String topic;
    private String timestamp;
    private String summary;
    private QuizResult result;

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public QuizResult getResult() {
        return result;
    }

    public void setResult(QuizResult result) {
        this.result = result;
    }

    public StudySession(String sessionId, String topic, String timestamp, String summary, QuizResult result) {
        this.sessionId = sessionId;
        this.topic = topic;
        this.timestamp = timestamp;
        this.summary = summary;
        this.result = result;
    }

    public StudySession() {}
}
