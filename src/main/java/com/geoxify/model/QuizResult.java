package com.geoxify.model;

public class QuizResult {
    private int score;
    private int totalQuestions;
    private String dateTaken;
    private int[] userAnswers;

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public String getDateTaken() {
        return dateTaken;
    }

    public void setDateTaken(String dateTaken) {
        this.dateTaken = dateTaken;
    }

    public int[] getUserAnswers() {
        return userAnswers;
    }

    public void setUserAnswers(int[] userAnswers) {
        this.userAnswers = userAnswers;
    }

    public QuizResult(int score, int totalQuestions, String dateTaken, int[] userAnswers) {
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.dateTaken = dateTaken;
        this.userAnswers = userAnswers;
    }

    public QuizResult() {}
}
