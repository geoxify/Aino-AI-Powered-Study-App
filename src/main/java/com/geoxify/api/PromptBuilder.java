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
     * Forces the AI to synthesize a lesson rather than copy-pasting the input.
     */
    public static String buildExplainPrompt(String topic, String notes) {
        return "You are an expert AI tutor. Your task is to TEACH and EXPLAIN the topic: '" + topic + "'.\n" +
                "I will provide you with some raw notes. DO NOT just copy and paste the notes back to me. " +
                "Instead, synthesize these notes into a cohesive, easy-to-understand lesson. " +
                "Connect the concepts together, provide context, and explain it as if you are talking to a student.\n\n" +
                "FORMATTING RULES: Do NOT use Markdown formatting (no asterisks **, no underscores _, no hash symbols #). " +
                "Use plain text only. Use ALL CAPS for emphasis or headings.\n\n" +
                "Raw Notes to base your lesson on:\n" + notes;
    }

    /**
     * Builds a prompt to summarize study material for a StudySession.
     * Forces the AI to extract key points rather than repeating the text.
     */
    public static String buildSummaryPrompt(String topic, String notes) {
        return "You are an expert AI tutor. Provide a high-level, concise SUMMARY of the following topic: '" + topic + "'.\n" +
                "DO NOT just repeat the notes. Extract the most critical concepts and present them as a brief overview.\n\n" +
                "FORMATTING RULES: Do NOT use Markdown formatting (no asterisks **, no underscores _, no hash symbols #). " +
                "Use plain text only. Use standard dashes (-) for bullet points and ALL CAPS for headings.\n\n" +
                "Raw Notes to summarize:\n" + notes;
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
        prompt.append("Ensure all text fields (questionText, choices, explanation) contain plain text only, with NO Markdown formatting (no asterisks **).\n");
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