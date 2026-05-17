package com.geoxify.service;

import com.geoxify.api.ApiClient;
import com.geoxify.api.PromptBuilder;
import com.geoxify.api.ResponseParser;
import com.geoxify.model.StudyMaterial;
import com.geoxify.model.StudySession;
import com.geoxify.storage.SessionStorage;
import com.geoxify.util.DateTimeUtil;

import java.util.UUID;

public class StudyService {
    private final ApiClient apiClient;
    private final SessionStorage sessionStorage;

    public StudyService(ApiClient apiClient, SessionStorage sessionStorage) {
        this.apiClient = apiClient;
        this.sessionStorage = sessionStorage;
    }

    public String explainTopic(StudyMaterial m, String username) {
        try {
            // 1. Build prompt -> 2. Send -> 3. Extract text
            String prompt = PromptBuilder.buildExplainPrompt(m.getTopic(), m.getRawContent());
            String raw = apiClient.sendRequest(prompt);
            String explanation = ResponseParser.extractText(raw);

            // Wire StudyService to save sessions
            StudySession session = new StudySession(
                    UUID.randomUUID().toString(),
                    m.getTopic(),
                    DateTimeUtil.getCurrentTimestamp(),
                    explanation,
                    null // No quiz result for an explanation session
            );
            sessionStorage.save(session, username);

            return explanation;
        } catch (Exception e) {
            System.err.println("Error during explanation generation: " + e.getMessage());
            return null;
        }
    }

    public String summariseMaterial(StudyMaterial m, String username) {
        try {
            // 1. Build prompt -> 2. Send -> 3. Extract text
            String prompt = PromptBuilder.buildSummaryPrompt(m.getTopic(), m.getRawContent());
            String raw = apiClient.sendRequest(prompt);
            String summary = ResponseParser.extractText(raw);

            // Wire StudyService to save sessions
            StudySession session = new StudySession(
                    UUID.randomUUID().toString(),
                    m.getTopic(),
                    DateTimeUtil.getCurrentTimestamp(),
                    summary,
                    null
            );
            sessionStorage.save(session, username);

            return summary;
        } catch (Exception e) {
            System.err.println("Error during summarisation: " + e.getMessage());
            return null;
        }
    }
}