package com.geoxify.service;

import com.geoxify.model.QuizResult;
import com.geoxify.model.StudySession;
import com.geoxify.model.User;
import com.geoxify.storage.SessionStorage;
import com.geoxify.storage.UserStorage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Service responsible for generating user progress reports and visual charts.
 */
public class ProgressService {
    private final SessionStorage sessionStorage;
    private final UserStorage userStorage;

    public ProgressService(SessionStorage sessionStorage, UserStorage userStorage) {
        this.sessionStorage = sessionStorage;
        this.userStorage = userStorage;
    }

    /**
     * Loads all sessions, groups them by topic, and prints per-topic statistics.
     */
    public void printProgressReport(String username) {
        ArrayList<StudySession> sessions = sessionStorage.loadAll(username);
        HashMap<String, ArrayList<QuizResult>> byTopic = new HashMap<>();

        // Group sessions by topic (ignoring non-quiz sessions)
        for (StudySession s : sessions) {
            if (s.getResult() == null) continue;
            byTopic.computeIfAbsent(s.getTopic(), k -> new ArrayList<>()).add(s.getResult());
        }

        System.out.println("\n=== Progress Report for " + username + " ===");
        if (byTopic.isEmpty()) {
            System.out.println("No quiz data available yet. Take a quiz to see your progress!");
            return;
        }

        // Print stats for each topic
        for (Map.Entry<String, ArrayList<QuizResult>> entry : byTopic.entrySet()) {
            String topic = entry.getKey();
            ArrayList<QuizResult> results = entry.getValue();

            int numSessions = results.size();
            int bestScore = 0;
            QuizResult mostRecent = results.get(results.size() - 1);

            for (QuizResult r : results) {
                if (r.getScore() > bestScore) {
                    bestScore = r.getScore();
                }
            }

            System.out.println("Topic: " + topic);
            System.out.println("  Quizzes Taken: " + numSessions);
            System.out.println("  Best Score (Raw): " + bestScore);
            System.out.println("  Most Recent Score: " + mostRecent.getScore() + "/" + mostRecent.getTotalQuestions());
            System.out.println("----------------------------------------");
        }
    }

    /**
     * Prints a horizontal ASCII bar chart representing the user's best scores per topic.
     */
    public void printAsciiBarChart(String username) {
        User user = userStorage.load(username);
        if (user == null || user.getTopicScores() == null || user.getTopicScores().isEmpty()) {
            return; // Nothing to chart
        }

        System.out.println("\n=== Best Scores by Topic (Chart) ===");
        for (Map.Entry<String, Integer> entry : user.getTopicScores().entrySet()) {
            int scorePct = entry.getValue();

            // Scale to percentage: scorePct / 5 gives a maximum of 20 blocks for 100%
            int bars = scorePct / 5;
            String bar = "█".repeat(Math.max(0, bars));

            System.out.printf("%-20s | %s (%d%%)%n", entry.getKey(), bar, scorePct);
        }
        System.out.println("====================================");
    }
}