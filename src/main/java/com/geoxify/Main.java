package com.geoxify;

import com.geoxify.client.ServerClient;
import com.geoxify.model.Quiz;
import com.geoxify.model.QuizQuestion;
import com.geoxify.model.QuizResult;
import com.geoxify.model.StudyMaterial;
import com.geoxify.model.StudySession;
import com.geoxify.model.User;
import com.geoxify.util.ConsoleSpinner;
import com.geoxify.util.ConsoleUtil;
import com.geoxify.util.DateTimeUtil;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class Main {
    private static User currentUser = null;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ServerClient serverClient = new ServerClient();

        System.out.println("========================================");
        System.out.println("  Welcome to Aino - AI Study Assistant  ");
        System.out.println("========================================");

        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        try {
            currentUser = serverClient.login(username);
            System.out.println("\nWelcome back, " + currentUser.getUsername() + "!");
            System.out.println("Total Sessions Completed: " + currentUser.getTotalSessions());

            if (!currentUser.getTopicScores().isEmpty()) {
                String bestTopic = "";
                int highest = -1;
                for (Map.Entry<String, Integer> entry : currentUser.getTopicScores().entrySet()) {
                    if (entry.getValue() > highest) {
                        highest = entry.getValue();
                        bestTopic = entry.getKey();
                    }
                }
                System.out.println("Strongest Topic: " + bestTopic + " (Best Score: " + highest + "%)");
            }
        } catch (Exception e) {
            System.out.println("Failed to connect to Aino Server. Ensure the server is running.");
            return;
        }

        while (true) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("[1] Explain a topic");
            System.out.println("[2] Summarise notes");
            System.out.println("[3] Take a quiz");
            System.out.println("[4] View session history");
            System.out.println("[5] View progress chart");
            System.out.println("[6] Exit");

            // Loop until they actually type something, ignoring accidental blank 'Enters'
            String choice = "";
            while (choice.isEmpty()) {
                System.out.print("Choose an option: ");
                choice = scanner.nextLine().trim();
            }

            if (choice.equals("6")) {
                System.out.println("Exiting Aino. Goodbye!");
                break;
            } else if (choice.equals("5")) {
                printProgressChart(currentUser);
            } else if (choice.equals("4")) {
                try {
                    ArrayList<StudySession> history = serverClient.getHistory(username);
                    if (history.isEmpty()) {
                        System.out.println("No session history found.");
                    } else {
                        System.out.println("\n--- Session History ---");
                        for (StudySession session : history) {
                            System.out.println("Date: " + session.getTimestamp() + " | Topic: " + session.getTopic());
                            if (session.getResult() != null) {
                                System.out.println("Quiz Score: " + session.getResult().getScore() + "/" + session.getResult().getTotalQuestions());
                            } else {
                                System.out.println("Summary:\n" + session.getSummary());
                            }
                            System.out.println("----------------------------------------");
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Failed to fetch history: " + e.getMessage());
                }
            } else if (choice.equals("1") || choice.equals("2") || choice.equals("3")) {
                System.out.print("Enter topic: ");
                String topic = scanner.nextLine().trim();

                if (topic.isEmpty()) continue;

                System.out.println("Enter notes/content (Type 'END' on a new line to finish): ");
                StringBuilder notesBuilder = new StringBuilder();
                while (true) {
                    String line = scanner.nextLine();
                    if (line.trim().equalsIgnoreCase("END")) break;
                    notesBuilder.append(line).append("\n");
                }
                String notes = notesBuilder.toString().trim();

                if (notes.isEmpty()) continue;

                StudyMaterial material = new StudyMaterial(UUID.randomUUID().toString(), topic, notes, DateTimeUtil.getCurrentTimestamp());

                if (choice.equals("3")) {
                    System.out.print("Difficulty (E=Easy, M=Medium, H=Hard): ");
                    String diffInput = scanner.nextLine().trim().toUpperCase();
                    String difficulty = diffInput.startsWith("H") ? "Hard" : diffInput.startsWith("M") ? "Medium" : "Easy";

                    System.out.print("Number of questions (default 5): ");
                    String numInput = scanner.nextLine().trim();
                    int numQuestions = 5;
                    if (!numInput.isEmpty()) {
                        try { numQuestions = Integer.parseInt(numInput); } catch (Exception ignored) {}
                    }

                    ConsoleSpinner spinner = new ConsoleSpinner();
                    spinner.start();

                    try {
                        Quiz quiz = serverClient.requestQuizAsync(material, difficulty, numQuestions).join();
                        stopSpinner(spinner);

                        // Clear out any "Enters" pressed while it was thinking
                        clearInputBuffer();

                        QuizResult result = conductQuizLocal(quiz, scanner);
                        StudySession session = new StudySession(UUID.randomUUID().toString(), topic, DateTimeUtil.getCurrentTimestamp(), "Quiz taken", result);

                        serverClient.submitQuizSession(session, username);
                        currentUser = serverClient.login(username); // Reload stats dynamically
                    } catch (Exception e) {
                        stopSpinner(spinner);
                        Throwable cause = e.getCause() != null ? e.getCause() : e;
                        System.out.println("\nFailed to generate quiz: " + cause.getMessage());
                    }

                } else {
                    ConsoleSpinner spinner = new ConsoleSpinner();
                    spinner.start();

                    try {
                        CompletableFuture<String> future = choice.equals("1")
                                ? serverClient.requestExplanationAsync(material, username)
                                : serverClient.requestSummaryAsync(material, username);

                        String result = future.join();
                        stopSpinner(spinner);

                        System.out.println("\n--- AI Response ---");
                        ConsoleUtil.printTypewriter(result);

                        // Clear out any "Enters" pressed while the Typewriter was printing
                        clearInputBuffer();

                        // Force the user to type exactly Y or N (ignores empty enters)
                        String exportChoice = "";
                        while (!exportChoice.equalsIgnoreCase("Y") && !exportChoice.equalsIgnoreCase("N")) {
                            System.out.print("\nExport to file? (Y/N): ");
                            exportChoice = scanner.nextLine().trim();
                        }

                        if (exportChoice.equalsIgnoreCase("Y")) {
                            exportSessionToFile(topic, result);
                        }
                    } catch (Exception e) {
                        stopSpinner(spinner);
                        Throwable cause = e.getCause() != null ? e.getCause() : e;
                        System.out.println("\nError: " + cause.getMessage());
                    }
                }
            }
        }
        scanner.close();
    }

    private static QuizResult conductQuizLocal(Quiz quiz, Scanner scanner) {
        int score = 0;
        int totalQuestions = quiz.getQuestions().size();
        int[] userAnswers = new int[totalQuestions];
        String[] labels = {"A", "B", "C", "D"};

        System.out.println("\n=== Starting Quiz: " + quiz.getTopic() + " ===");

        for (int i = 0; i < totalQuestions; i++) {
            QuizQuestion q = quiz.getQuestions().get(i);
            System.out.println("\nQuestion " + (i + 1) + " of " + totalQuestions + ":\n" + q.getQuestionText());
            for (int j = 0; j < q.getChoices().length; j++) {
                System.out.println(" [" + labels[j] + "] " + q.getChoices()[j]);
            }

            int answerIndex = -1;
            while (true) {
                System.out.print("Your answer (A/B/C/D): ");
                String answer = scanner.nextLine().trim().toUpperCase();

                if (answer.length() == 1 && answer.charAt(0) >= 'A' && answer.charAt(0) <= 'D') {
                    answerIndex = answer.charAt(0) - 'A';
                    break;
                }

                // Only complain if they actually typed a wrong character, ignore accidental blanks
                if (!answer.isEmpty()) {
                    System.out.println("Invalid input. Please enter A, B, C, or D.");
                }
            }
            userAnswers[i] = answerIndex;

            if (answerIndex == q.getCorrectIndex()) {
                System.out.println("✅ Correct!");
                score++;
            } else {
                System.out.println("❌ Incorrect. The correct answer was [" + labels[q.getCorrectIndex()] + "].");
            }
            System.out.println("Explanation: " + q.getExplanation());
        }

        int pct = (int)((score * 100.0) / totalQuestions);
        System.out.println("\n=== Quiz Complete ===");
        System.out.println("Score: " + score + " / " + totalQuestions + " (" + pct + "%)");
        return new QuizResult(score, totalQuestions, DateTimeUtil.getCurrentTimestamp(), userAnswers);
    }

    private static void printProgressChart(User user) {
        if (user == null || user.getTopicScores().isEmpty()) {
            System.out.println("No progress data available yet.");
            return;
        }
        System.out.println("\n=== Best Scores by Topic (Chart) ===");
        for (Map.Entry<String, Integer> entry : user.getTopicScores().entrySet()) {
            int scorePct = entry.getValue();
            int bars = scorePct / 5;
            System.out.printf("%-20s | %s (%d%%)%n", entry.getKey(), "█".repeat(Math.max(0, bars)), scorePct);
        }
        System.out.println("====================================");
    }

    private static void stopSpinner(ConsoleSpinner spinner) {
        spinner.stopSpinner();
        try { spinner.join(); } catch (InterruptedException ignored) {}
    }

    /**
     * Drains the OS keyboard buffer.
     * If the user was spamming 'Enter' while the AI was generating or typing,
     * this throws those keystrokes in the trash so they don't break the menus.
     */
    private static void clearInputBuffer() {
        try {
            Thread.sleep(100); // Give the OS a tiny fraction of a second to log the keystrokes
            while (System.in.available() > 0) {
                System.in.read(); // Read and discard
            }
        } catch (Exception ignored) {
        }
    }

    private static void exportSessionToFile(String topic, String content) {
        new Thread(() -> {
            new File("exports/").mkdirs();
            String filename = "exports/" + topic.replaceAll("[^a-zA-Z0-9-_\\.]", "_") + "_" +
                    DateTimeUtil.getCurrentTimestamp().replace(":", "-").replace(" ", "_") + ".txt";
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
                writer.write("Topic: " + topic + "\nDate: " + DateTimeUtil.getCurrentTimestamp() + "\n\n" + content);
                System.out.println("\n✅ Background Export Complete: Saved to " + filename);
            } catch (IOException e) {
                System.out.println("\n❌ Background Export failed: " + e.getMessage());
            }
        }).start();
    }
}