package com.geoxify.model;

public class QuizQuestion {
    private String questionText;
    private String[] choices = new String[4];
    private int correctIndex;
    private String explanation;

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String[] getChoices() {
        return choices;
    }

    public void setChoices(String[] choices) {
        this.choices = choices;
    }

    public int getCorrectIndex() {
        return correctIndex;
    }

    public void setCorrectIndex(int correctIndex) {
        this.correctIndex = correctIndex;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public QuizQuestion(String questionText, String[] choices, int correctIndex, String explanation) {
        this.questionText = questionText;
        this.choices = choices;
        this.correctIndex = correctIndex;
        this.explanation = explanation;
    }

    public QuizQuestion() {}
}
