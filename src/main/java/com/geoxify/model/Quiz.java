package com.geoxify.model;

import java.util.List;

public class Quiz {
    private String quizId;
    private String topic;
    private List<QuizQuestion> questions;
    private String difficulty;

    public String getQuizId() {
        return quizId;
    }

    public void setQuizId(String quizId) {
        this.quizId = quizId;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public List<QuizQuestion> getQuestions() {
        return questions;
    }

    public void setQuestions(List<QuizQuestion> questions) {
        this.questions = questions;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public Quiz(String quizId, String topic, List<QuizQuestion> questions, String difficulty) {
        this.quizId = quizId;
        this.topic = topic;
        this.questions = questions;
        this.difficulty = difficulty;
    }

    public Quiz() {}
}
