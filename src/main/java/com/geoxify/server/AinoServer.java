package com.geoxify.server;

import com.geoxify.api.ApiClient;
import com.geoxify.model.Quiz;
import com.geoxify.model.StudyMaterial;
import com.geoxify.model.StudySession;
import com.geoxify.model.User;
import com.geoxify.service.QuizService;
import com.geoxify.service.StudyService;
import com.geoxify.storage.SessionStorage;
import com.geoxify.storage.UserStorage;
import com.geoxify.util.DateTimeUtil;
import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.Executors;

public class AinoServer {
    private static StudyService studyService;
    private static QuizService quizService;
    private static UserStorage userStorage;
    private static SessionStorage sessionStorage;
    private static final Gson gson = new Gson();

    public static void main(String[] args) throws IOException {
        ApiClient apiClient = new ApiClient();
        sessionStorage = new SessionStorage();
        userStorage = new UserStorage();
        studyService = new StudyService(apiClient, sessionStorage);
        quizService = new QuizService(apiClient, sessionStorage);

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/api/login", new LoginHandler());
        server.createContext("/api/explain", new ExplainHandler());
        server.createContext("/api/summarise", new SummariseHandler());
        server.createContext("/api/quiz/generate", new QuizGenerateHandler());
        server.createContext("/api/quiz/submit", new QuizSubmitHandler());
        server.createContext("/api/history", new HistoryHandler());

        // MULTI-THREADING: Apply a Thread Pool so the server can handle multiple clients concurrently
        server.setExecutor(Executors.newFixedThreadPool(20));
        server.start();
        System.out.println("Aino Server is running on port 8080...");
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, Object responseObj) throws IOException {
        String responseJson = gson.toJson(responseObj);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        byte[] bytes = responseJson.getBytes();
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                AuthRequest req = gson.fromJson(new InputStreamReader(exchange.getRequestBody()), AuthRequest.class);
                User user;
                if (userStorage.exists(req.username)) {
                    user = userStorage.load(req.username);
                } else {
                    user = new User(req.username, DateTimeUtil.getCurrentTimestamp(), 0, new HashMap<>());
                    userStorage.save(user);
                }
                sendResponse(exchange, 200, user);
            }
        }
    }

    static class ExplainHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                StudyRequest req = gson.fromJson(new InputStreamReader(exchange.getRequestBody()), StudyRequest.class);
                String result = studyService.explainTopic(req.material, req.username);

                User user = userStorage.load(req.username);
                user.setTotalSessions(user.getTotalSessions() + 1);
                userStorage.save(user);

                sendResponse(exchange, 200, new ServerResponse(result));
            }
        }
    }

    static class SummariseHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                StudyRequest req = gson.fromJson(new InputStreamReader(exchange.getRequestBody()), StudyRequest.class);
                String result = studyService.summariseMaterial(req.material, req.username);

                User user = userStorage.load(req.username);
                user.setTotalSessions(user.getTotalSessions() + 1);
                userStorage.save(user);

                sendResponse(exchange, 200, new ServerResponse(result));
            }
        }
    }

    static class QuizGenerateHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                QuizGenRequest req = gson.fromJson(new InputStreamReader(exchange.getRequestBody()), QuizGenRequest.class);
                try {
                    Quiz quiz = quizService.generateQuiz(req.material, req.difficulty, req.numQuestions);
                    sendResponse(exchange, 200, quiz);
                } catch (Exception e) {
                    sendResponse(exchange, 500, new ServerResponse("Failed: " + e.getMessage()));
                }
            }
        }
    }

    static class QuizSubmitHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                QuizSubmitRequest req = gson.fromJson(new InputStreamReader(exchange.getRequestBody()), QuizSubmitRequest.class);
                sessionStorage.save(req.session, req.username);

                User user = userStorage.load(req.username);
                int pct = (int)((req.session.getResult().getScore() * 100.0) / req.session.getResult().getTotalQuestions());
                int best = user.getTopicScores().getOrDefault(req.session.getTopic(), 0);
                if (pct > best) {
                    user.getTopicScores().put(req.session.getTopic(), pct);
                }
                user.setTotalSessions(user.getTotalSessions() + 1);
                userStorage.save(user);

                sendResponse(exchange, 200, new ServerResponse("Success"));
            }
        }
    }

    static class HistoryHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                AuthRequest req = gson.fromJson(new InputStreamReader(exchange.getRequestBody()), AuthRequest.class);
                ArrayList<StudySession> history = sessionStorage.loadAll(req.username);
                sendResponse(exchange, 200, history);
            }
        }
    }

    // --- DTOs ---
    private static class AuthRequest { String username; }
    private static class StudyRequest { StudyMaterial material; String username; }
    private static class QuizGenRequest { StudyMaterial material; String difficulty; int numQuestions; }
    private static class QuizSubmitRequest { StudySession session; String username; }
    private static class ServerResponse { String data; ServerResponse(String data) { this.data = data; } }
}