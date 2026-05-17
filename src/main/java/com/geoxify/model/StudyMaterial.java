package com.geoxify.model;

public class StudyMaterial {
    private String materialId;
    private String topic;
    private String rawContent;
    private String dateAdded;

    public String getMaterialId() {
        return materialId;
    }

    public void setMaterialId(String materialId) {
        this.materialId = materialId;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getRawContent() {
        return rawContent;
    }

    public void setRawContent(String rawContent) {
        this.rawContent = rawContent;
    }

    public String getDateAdded() {
        return dateAdded;
    }

    public void setDateAdded(String dateAdded) {
        this.dateAdded = dateAdded;
    }

    public StudyMaterial(String materialId, String topic, String rawContent, String dateAdded) {
        this.materialId = materialId;
        this.topic = topic;
        this.rawContent = rawContent;
        this.dateAdded = dateAdded;
    }

    public StudyMaterial() {
    }
}
