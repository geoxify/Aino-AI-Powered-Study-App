package com.geoxify.api;

import com.geoxify.model.QuizQuestion;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

/**
 * Parses raw JSON responses from the Gemini API.
 * Extracts the inner text and deserializes JSON strings into Java objects.
 */
public class ResponseParser {

    /**
     * Navigates the Gemini response JSON tree to extract the actual text content.
     */
    public static String extractText(String rawJson) {
        // GUARD CLAUSE: Prevent Gson from crashing if the API returned an HTTP error string
        if (rawJson == null || rawJson.startsWith("Error:")) {
            throw new IllegalStateException("API call failed. Expected JSON but received: " + rawJson);
        }

        JsonObject root = JsonParser.parseString(rawJson).getAsJsonObject();

        // GUARD CLAUSE: Handle Gemini safety filter blocks or empty responses
        JsonArray candidates = root.getAsJsonArray("candidates");
        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalStateException("No candidates in response — may be safety-blocked.");
        }

        // Navigate the specific Gemini response hierarchy safely
        return candidates
                .get(0).getAsJsonObject()
                .getAsJsonObject("content")
                .getAsJsonArray("parts")
                .get(0).getAsJsonObject()
                .get("text").getAsString();
    }

    /**
     * Extracts the inner JSON string from the API response and deserializes it
     * into an ArrayList of QuizQuestion objects.
     */
    public static ArrayList<QuizQuestion> parseQuiz(String rawJson) {
        String innerText = extractText(rawJson);

        // Clean potential Markdown formatting (LLMs often wrap JSON in ```json ... ```)
        String cleanedJson = innerText.trim();
        if (cleanedJson.startsWith("```json")) {
            cleanedJson = cleanedJson.substring(7);
        } else if (cleanedJson.startsWith("```")) {
            cleanedJson = cleanedJson.substring(3);
        }
        if (cleanedJson.endsWith("```")) {
            cleanedJson = cleanedJson.substring(0, cleanedJson.length() - 3);
        }
        cleanedJson = cleanedJson.trim();

        try {
            Type listType = new TypeToken<ArrayList<QuizQuestion>>() {}.getType();

            // RESILIENCE: Check if Gemini returned a full Object or just the Array
            if (cleanedJson.startsWith("{")) {
                // It's an object. Parse it and extract the "questions" array.
                JsonObject rootObject = JsonParser.parseString(cleanedJson).getAsJsonObject();
                if (rootObject.has("questions")) {
                    JsonArray questionsArray = rootObject.getAsJsonArray("questions");
                    return new Gson().fromJson(questionsArray, listType);
                } else {
                    throw new IllegalStateException("JSON object returned, but missing 'questions' array.");
                }
            } else if (cleanedJson.startsWith("[")) {
                // It's already a raw array. Parse it directly.
                return new Gson().fromJson(cleanedJson, listType);
            } else {
                throw new IllegalStateException("Unrecognized JSON format. Expected Object or Array.");
            }

        } catch (JsonSyntaxException | IllegalStateException e) {
            System.err.println("Failed to parse the extracted text into ArrayList<QuizQuestion>.");
            System.err.println("Raw cleaned JSON was:\n" + cleanedJson); // Prints the AI's exact output for debugging
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}