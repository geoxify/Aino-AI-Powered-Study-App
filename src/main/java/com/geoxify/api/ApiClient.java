package com.geoxify.api;

import com.geoxify.util.ConfigLoader;
import com.google.gson.Gson;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class ApiClient {
    private final String apiKey;
    private final String apiUrl;
    private final HttpClient httpClient;
    private final Gson gson;

    public ApiClient() {
        this.apiKey = ConfigLoader.get("api.key");
        this.apiUrl = ConfigLoader.get("api.url");

        // Guard: Prevent NullPointerException deep inside HTTP client if config is missing
        if (this.apiKey == null || this.apiUrl == null) {
            throw new IllegalStateException("API key or URL missing from config.properties");
        }

        this.httpClient = HttpClient.newHttpClient();
        this.gson = new Gson();
    }

    public String sendRequest(String prompt) throws IOException, InterruptedException {
        // 1. Create the Object hierarchy
        GeminiRequest requestObj = new GeminiRequest(prompt);

        // 2. Serialize to JSON (Handles all escaping automatically)
        String body = gson.toJson(requestObj);

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl + "?key=" + apiKey))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
        return res.statusCode() == 200 ? res.body() : "Error: " + res.statusCode() + " - " + res.body();
    }

    // --- Private Inner Classes for JSON Structure ---

    private static class GeminiRequest {
        List<Content> contents;

        GeminiRequest(String text) {
            this.contents = List.of(new Content(text));
        }
    }

    private static class Content {
        List<Part> parts;

        Content(String text) {
            this.parts = List.of(new Part(text));
        }
    }

    private static class Part {
        String text;

        Part(String text) {
            this.text = text;
        }
    }
}