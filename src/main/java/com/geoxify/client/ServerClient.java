package com.geoxify.client;

import com.geoxify.model.Quiz;
import com.geoxify.model.StudyMaterial;
import com.geoxify.model.StudySession;
import com.geoxify.model.User;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;

public class ServerClient {
    private final HttpClient httpClient;
    private final Gson gson;
    private final String serverUrl = "http://localhost:8080";

    public ServerClient() {
        this.httpClient = HttpClient.newHttpClient();
        this.gson = new Gson();
    }

    private HttpResponse<String> post(String endpoint, Object payload) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(serverUrl + endpoint))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(payload)))
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    public User login(String username) throws Exception {
        JsonObject payload = new JsonObject();
        payload.addProperty("username", username);
        HttpResponse<String> res = post("/api/login", payload);
        return gson.fromJson(res.body(), User.class);
    }

    public String requestExplanation(StudyMaterial material, String username) throws Exception {
        return requestTextResult("/api/explain", material, username);
    }

    // MULTI-THREADING: Async version of Explanation
    public CompletableFuture<String> requestExplanationAsync(StudyMaterial material, String username) {
        return CompletableFuture.supplyAsync(() -> {
            try { return requestExplanation(material, username); }
            catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    public String requestSummary(StudyMaterial material, String username) throws Exception {
        return requestTextResult("/api/summarise", material, username);
    }

    // MULTI-THREADING: Async version of Summary
    public CompletableFuture<String> requestSummaryAsync(StudyMaterial material, String username) {
        return CompletableFuture.supplyAsync(() -> {
            try { return requestSummary(material, username); }
            catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    private String requestTextResult(String endpoint, StudyMaterial material, String username) throws Exception {
        JsonObject payload = new JsonObject();
        payload.add("material", gson.toJsonTree(material));
        payload.addProperty("username", username);

        HttpResponse<String> res = post(endpoint, payload);
        if (res.statusCode() == 200) {
            return JsonParser.parseString(res.body()).getAsJsonObject().get("data").getAsString();
        }
        throw new IOException("Server error: " + res.statusCode());
    }

    public Quiz requestQuiz(StudyMaterial material, String difficulty, int numQuestions) throws Exception {
        JsonObject payload = new JsonObject();
        payload.add("material", gson.toJsonTree(material));
        payload.addProperty("difficulty", difficulty);
        payload.addProperty("numQuestions", numQuestions);

        HttpResponse<String> res = post("/api/quiz/generate", payload);
        if (res.statusCode() == 200) {
            return gson.fromJson(res.body(), Quiz.class);
        }
        throw new IOException("Failed to generate quiz. Status: " + res.statusCode() + ", Body: " + res.body());
    }

    // MULTI-THREADING: Async version of Quiz Generation
    public CompletableFuture<Quiz> requestQuizAsync(StudyMaterial material, String difficulty, int numQuestions) {
        return CompletableFuture.supplyAsync(() -> {
            try { return requestQuiz(material, difficulty, numQuestions); }
            catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    public void submitQuizSession(StudySession session, String username) throws Exception {
        JsonObject payload = new JsonObject();
        payload.add("session", gson.toJsonTree(session));
        payload.addProperty("username", username);
        post("/api/quiz/submit", payload);
    }

    public ArrayList<StudySession> getHistory(String username) throws Exception {
        JsonObject payload = new JsonObject();
        payload.addProperty("username", username);
        HttpResponse<String> res = post("/api/history", payload);

        Type type = new TypeToken<ArrayList<StudySession>>() {}.getType();
        return gson.fromJson(res.body(), type);
    }
}