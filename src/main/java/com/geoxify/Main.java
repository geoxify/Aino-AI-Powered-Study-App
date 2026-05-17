package com.geoxify;

import com.geoxify.api.ApiClient;
import com.geoxify.model.Quiz;
import com.geoxify.model.QuizResult;
import com.geoxify.model.StudyMaterial;
import com.geoxify.model.StudySession;
import com.geoxify.model.User;
import com.geoxify.service.ProgressService;
import com.geoxify.service.QuizService;
import com.geoxify.service.StudyService;
import com.geoxify.storage.SessionStorage;
import com.geoxify.storage.UserStorage;
import com.geoxify.util.ConsoleSpinner;
import com.geoxify.util.DateTimeUtil;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Initialize dependencies
        UserStorage userStorage = new UserStorage();
        SessionStorage sessionStorage = new SessionStorage();
        ApiClient apiClient = new ApiClient();

        StudyService studyService = new StudyService(apiClient, sessionStorage);
        QuizService quizService = new QuizService(apiClient, sessionStorage);
        ProgressService progressService = new ProgressService(sessionStorage, userStorage);

        System.out.println("========================================");
        System.out.println("  Welcome to Aino - AI Study Assistant  ");
        System.out.println("========================================");

        // Authentication Flow
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        User currentUser;
        if (userStorage.exists(username)) {
            currentUser = userStorage.load(username);
            System.out.println("\nWelcome back, " + currentUser.getUsername() + "!");
            System.out.println("Total Sessions Completed: " + currentUser.getTotalSessions());

            // Calculate and display strongest topic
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
        } else {
            currentUser = new User(username, DateTimeUtil.getCurrentTimestamp(), 0, new HashMap<>());
            userStorage.save(currentUser);
            System.out.println("\nNew user registered. Welcome, " + username + "!");
        }

        // Main CLI Loop
        while (true) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("[1] Explain a topic");
            System.out.println("[2] Summarise notes");
            System.out.println("[3] Take a quiz");
            System.out.println("[4] View session history");
            System.out.println("[5] View progress report");
            System.out.println("[6] Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("6")) {
                System.out.println("Exiting Aino. Goodbye!");
                break;
            } else if (choice.equals("5")) {
                progressService.printProgressReport(username);
                progressService.printAsciiBarChart(username);
            } else if (choice.equals("4")) {
                ArrayList<StudySession> history = sessionStorage.loadAll(username);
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
            } else if (choice.equals("1") || choice.equals("2") || choice.equals("3")) {
                System.out.print("Enter topic: ");
                String topic = scanner.nextLine().trim();

                if (topic.isEmpty()) {
                    System.out.println("Topic cannot be empty.");
                    continue;
                }

                // Multi-line input handling to prevent buffer overflow on paste
                System.out.println("Enter notes/content (Type 'END' on a new line to finish): ");
                StringBuilder notesBuilder = new StringBuilder();
                while (true) {
                    String line = scanner.nextLine();
                    if (line.trim().equalsIgnoreCase("END")) {
                        break;
                    }
                    notesBuilder.append(line).append("\n");
                }
                String notes = notesBuilder.toString().trim();

                // Guard clause for empty notes
                if (notes.isEmpty()) {
                    System.out.println("Notes cannot be empty.");
                    continue;
                }

                StudyMaterial material = new StudyMaterial(
                        UUID.randomUUID().toString(),
                        topic,
                        notes,
                        DateTimeUtil.getCurrentTimestamp()
                );

                if (choice.equals("3")) {
                    // --- QUIZ PATH ---
                    System.out.print("Difficulty (E=Easy, M=Medium, H=Hard): ");
                    String diffInput = scanner.nextLine().trim().toUpperCase();
                    String difficulty = diffInput.startsWith("H") ? "Hard" : diffInput.startsWith("M") ? "Medium" : "Easy";

                    System.out.print("Number of questions (default 5): ");
                    String numInput = scanner.nextLine().trim();
                    int numQuestions = 5;
                    if (!numInput.isEmpty()) {
                        try {
                            numQuestions = Integer.parseInt(numInput);
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid number, defaulting to 5.");
                        }
                    }

                    ConsoleSpinner spinner = new ConsoleSpinner();
                    spinner.start();

                    try {
                        Quiz quiz = quizService.generateQuiz(material, difficulty, numQuestions);
                        stopSpinner(spinner);

                        if (quiz != null && quiz.getQuestions() != null && !quiz.getQuestions().isEmpty()) {
                            QuizResult result = quizService.conductQuiz(quiz, scanner);

                            // Save session
                            StudySession session = new StudySession(
                                    UUID.randomUUID().toString(),
                                    topic,
                                    DateTimeUtil.getCurrentTimestamp(),
                                    "Quiz taken on " + topic + " (" + difficulty + ")",
                                    result
                            );
                            sessionStorage.save(session, username);

                            // Update user profile stats
                            int pct = (int)((result.getScore() * 100.0) / result.getTotalQuestions());
                            int best = currentUser.getTopicScores().getOrDefault(topic, 0);
                            if (pct > best) {
                                currentUser.getTopicScores().put(topic, pct);
                            }
                            currentUser.setTotalSessions(currentUser.getTotalSessions() + 1);
                            userStorage.save(currentUser);

                            // Print summary
                            System.out.println("\n=== Quiz Complete ===");
                            System.out.println("Score: " + result.getScore() + " / " + result.getTotalQuestions() + " (" + pct + "%)");
                        }
                    } catch (Exception e) {
                        stopSpinner(spinner);
                        System.out.println("Failed to generate quiz: " + e.getMessage());
                    }

                } else {
                    // --- EXPLAIN / SUMMARISE PATH ---
                    ConsoleSpinner spinner = new ConsoleSpinner();
                    spinner.start();

                    String result = null;
                    try {
                        if (choice.equals("1")) {
                            result = studyService.explainTopic(material, username);
                        } else {
                            result = studyService.summariseMaterial(material, username);
                        }
                    } finally {
                        stopSpinner(spinner);
                    }

                    if (result != null) {
                        System.out.println("\n--- AI Response ---");
                        System.out.println(result);

                        // Update user profile stats for non-quiz sessions
                        currentUser.setTotalSessions(currentUser.getTotalSessions() + 1);
                        userStorage.save(currentUser);

                        // Optional: Export to file
                        System.out.print("\nExport to file? (Y/N): ");
                        String exportChoice = scanner.nextLine().trim().toUpperCase();
                        if (exportChoice.equals("Y")) {
                            exportSessionToFile(topic, result);
                        }
                    } else {
                        System.out.println("Failed to get a response from the AI.");
                    }
                }
            } else {
                System.out.println("Invalid choice. Please try again.");
            }
        }

        scanner.close();
    }

    /**
     * Helper method to safely stop the spinner and wait for its thread to die,
     * ensuring the console line is cleared before the next print statement.
     */
    private static void stopSpinner(ConsoleSpinner spinner) {
        spinner.stopSpinner();
        try {
            spinner.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Exports the AI response to a text file in the exports/ directory.
     */
    private static void exportSessionToFile(String topic, String content) {
        new File("exports/").mkdirs();

        // Sanitize topic and timestamp for safe file naming
        String safeTopic = topic.replaceAll("[^a-zA-Z0-9-_\\.]", "_");
        String safeTime = DateTimeUtil.getCurrentTimestamp().replace(":", "-").replace(" ", "_");
        String filename = "exports/" + safeTopic + "_" + safeTime + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("Topic: " + topic + "\n");
            writer.write("Date: " + DateTimeUtil.getCurrentTimestamp() + "\n");
            writer.write("----------------------------------------\n\n");
            writer.write(content);
            System.out.println("✅ Successfully exported to " + filename);
        } catch (IOException e) {
            System.out.println("❌ Failed to export file: " + e.getMessage());
        }
    }
}