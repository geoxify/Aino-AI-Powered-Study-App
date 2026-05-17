package com.geoxify.api;

/**
 * Utility class responsible for constructing structured prompts for the AI API.
 * Enforces strict JSON output schemas to ensure seamless Gson deserialization.
 */
public class PromptBuilder {

    // Private constructor to prevent instantiation of utility class
    private PromptBuilder() {}

    /**
     * Builds a prompt to explain a topic based on provided notes.
     */
    public static String buildExplainPrompt(String topic, String notes) {
        return "You are an expert AI tutor. Explain the following topic concisely based on these notes. " +
                "Respond ONLY with the explanation, no conversational filler.\n\n" +
                "Topic: " + topic + "\nNotes: " + notes;
    }

    /**
     * Builds a prompt to summarize study material for a StudySession.
     */
    public static String buildSummaryPrompt(String topic, String notes) {
        return "You are an expert AI tutor. Provide a concise, highly informative summary of the following material. " +
                "Extract the key concepts and bullet points. Respond ONLY with the summary text.\n\n" +
                "Topic: " + topic + "\nNotes:\n" + notes;
    }

    /**
     * Builds a prompt to generate a multiple-choice quiz from study material.
     */
    public static String buildQuizGenerationPrompt(String topic, String rawContent, String difficulty, int numQuestions) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are an expert educational AI. Generate a multiple-choice quiz based ONLY on the provided content.\n\n");
        prompt.append("Topic: ").append(topic).append("\n");
        prompt.append("Difficulty: ").append(difficulty).append("\n");
        prompt.append("Number of Questions: ").append(numQuestions).append("\n\n");
        prompt.append("Content:\n\"\"\"\n").append(rawContent).append("\n\"\"\"\n\n");

        // Strictly enforce JSON structure matching the com.geoxify.model.Quiz class
        prompt.append("CRITICAL INSTRUCTION: You must respond ONLY with a valid, raw JSON object. Do not include markdown formatting, code blocks (like ```json), or any conversational text. ");
        prompt.append("The JSON must strictly adhere to this structure:\n");
        prompt.append("{\n");
        prompt.append("  \"quizId\": \"<generate_a_unique_uuid>\",\n");
        prompt.append("  \"topic\": \"").append(topic).append("\",\n");
        prompt.append("  \"difficulty\": \"").append(difficulty).append("\",\n");
        prompt.append("  \"questions\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"questionText\": \"<question_string>\",\n");
        prompt.append("      \"choices\": [\"<choice_A>\", \"<choice_B>\", \"<choice_C>\", \"<choice_D>\"],\n");
        prompt.append("      \"correctIndex\": <integer_0_to_3>,\n");
        prompt.append("      \"explanation\": \"<brief_explanation_of_correct_answer>\"\n");
        prompt.append("    }\n");
        prompt.append("  ]\n");
        prompt.append("}");

        return prompt.toString();
    }
}