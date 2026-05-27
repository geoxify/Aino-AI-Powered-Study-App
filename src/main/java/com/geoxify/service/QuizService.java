package com.geoxify.service;

import com.geoxify.api.ApiClient;
import com.geoxify.api.PromptBuilder;
import com.geoxify.api.ResponseParser;
import com.geoxify.model.Quiz;
import com.geoxify.model.QuizQuestion;
import com.geoxify.model.QuizResult;
import com.geoxify.model.StudyMaterial;
import com.geoxify.storage.SessionStorage;
import com.geoxify.util.DateTimeUtil;

import java.util.ArrayList;
import java.util.Scanner;
import java.util.UUID;

/**
 * Service responsible for generating and conducting interactive quizzes.
 */
public class QuizService {
    private final ApiClient apiClient;
    private final SessionStorage sessionStorage;

    public QuizService(ApiClient apiClient, SessionStorage sessionStorage) {
        this.apiClient = apiClient;
        this.sessionStorage = sessionStorage;
    }

    /**
     * Generates a Quiz object by calling the AI API.
     * Throws an exception if the API call fails or returns invalid JSON,
     * allowing the caller to display the exact error reason.
     */
    public Quiz generateQuiz(StudyMaterial m, String difficulty, int numQuestions) throws Exception {
        String prompt = PromptBuilder.buildQuizGenerationPrompt(m.getTopic(), m.getRawContent(), difficulty, numQuestions);
        String raw = apiClient.sendRequest(prompt);

        // 1. Intercept API errors before parsing
        if (raw.contains("\"code\": 503") || raw.contains("Error: 503") || raw.contains("UNAVAILABLE")) {
            throw new IllegalStateException("The AI model is currently busy. Please try again in a few moments.");
        }

        // Catch other non-JSON API errors your client might return
        if (!raw.trim().startsWith("{") && !raw.trim().startsWith("[")) {
            throw new IllegalStateException("Unexpected API response: " + raw);
        }


        ArrayList<QuizQuestion> questions = ResponseParser.parseQuiz(raw);

        if (questions == null || questions.isEmpty()) {
            throw new IllegalStateException("AI failed to return a valid JSON array of questions.");
        }

        return new Quiz(UUID.randomUUID().toString(), m.getTopic(), questions, difficulty);
    }

    /**
     * Conducts the quiz interactively via the console.
     */
    public QuizResult conductQuiz(Quiz quiz, Scanner scanner) {
        int score = 0;
        int totalQuestions = quiz.getQuestions().size();
        int[] userAnswers = new int[totalQuestions];
        String[] labels = {"A", "B", "C", "D"};

        System.out.println("\n=== Starting Quiz: " + quiz.getTopic() + " ===");

        for (int i = 0; i < totalQuestions; i++) {
            QuizQuestion q = quiz.getQuestions().get(i);
            System.out.println("\nQuestion " + (i + 1) + " of " + totalQuestions + ":");
            System.out.println(q.getQuestionText());

            // Display choices
            for (int j = 0; j < q.getChoices().length; j++) {
                System.out.println(" [" + labels[j] + "] " + q.getChoices()[j]);
            }

            // Input validation loop
            int answerIndex = -1;
            while (true) {
                System.out.print("Your answer (A/B/C/D): ");
                String answer = scanner.nextLine().trim().toUpperCase();

                if (answer.length() == 1 && answer.charAt(0) >= 'A' && answer.charAt(0) <= 'D') {
                    answerIndex = answer.charAt(0) - 'A';
                    break;
                } else {
                    System.out.println("Invalid input. Please enter A, B, C, or D.");
                }
            }

            userAnswers[i] = answerIndex;

            // Grade the answer
            if (answerIndex == q.getCorrectIndex()) {
                System.out.println("✅ Correct!");
                score++;
            } else {
                System.out.println("❌ Incorrect. The correct answer was [" + labels[q.getCorrectIndex()] + "].");
            }

            System.out.println("Explanation: " + q.getExplanation());
        }

        return new QuizResult(score, totalQuestions, DateTimeUtil.getCurrentTimestamp(), userAnswers);
    }
}