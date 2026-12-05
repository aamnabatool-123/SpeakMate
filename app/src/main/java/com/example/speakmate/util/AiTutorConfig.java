package com.example.speakmate.util;

import java.util.Locale;

/**
 * Configurable configuration class for AI Tutor integration.
 * Contains API_KEY placeholder and model configuration options.
 * Uses local English tutor reply logic by default without requiring a paid API key.
 */
public class AiTutorConfig {

    public static String API_KEY = ""; // Placeholder for Gemini / Claude API key if configured
    public static String MODEL_GEMINI_2_FLASH = "gemini-2.0-flash";
    public static String MODEL_CLAUDE_3_5_SONNET = "claude-3-5-sonnet";
    public static String SELECTED_MODEL = MODEL_GEMINI_2_FLASH;

    /**
     * Generates a natural, encouraging local English tutor response.
     * Answers in English, gently corrects grammar if needed, and appends a "Tip:" line.
     */
    public static String generateLocalTutorReply(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return "Hello! I'm your AI English Tutor. How can I help you practice your English speaking today?\n\nTip: Try asking me a question or picking a quick topic above!";
        }

        String messageLower = userMessage.toLowerCase(Locale.ROOT);
        StringBuilder reply = new StringBuilder();
        StringBuilder grammarCorrection = new StringBuilder();

        // Check for common basic grammar issues to gently correct
        if (messageLower.contains("he do") || messageLower.contains("she do")) {
            grammarCorrection.append("• Quick Grammar Check: Use 'does' with he/she/it (e.g. 'He does...').\n");
        } else if (messageLower.contains("i is") || messageLower.contains("you is")) {
            grammarCorrection.append("• Quick Grammar Check: Remember to say 'I am' or 'You are'.\n");
        } else if (messageLower.contains("more better")) {
            grammarCorrection.append("• Quick Grammar Check: Say 'much better' or 'better' instead of 'more better'.\n");
        }

        if (messageLower.contains("hello") || messageLower.contains("hi") || messageLower.contains("hey")) {
            reply.append("Hello! It's fantastic to practice with you today. ");
            reply.append("What topic would you like to discuss, or shall we practice a everyday conversation scenario?");
        } else if (messageLower.contains("interview") || messageLower.contains("job")) {
            reply.append("Great choice! Let's simulate a job interview. ");
            reply.append("Tell me about yourself and why you're interested in improving your English for your career.");
        } else if (messageLower.contains("grammar")) {
            reply.append("I'm happy to help you refine your grammar! ");
            reply.append("Send me any sentence you'd like to check, and I'll explain how to express it naturally.");
        } else if (messageLower.contains("food") || messageLower.contains("eat") || messageLower.contains("restaurant")) {
            reply.append("Food is a wonderful conversation topic! ");
            reply.append("What is your absolute favorite dish, and can you describe how it's prepared?");
        } else if (messageLower.contains("travel") || messageLower.contains("trip") || messageLower.contains("vacation")) {
            reply.append("I love traveling! ");
            reply.append("If you could visit any country in the world right now, where would you go and why?");
        } else {
            reply.append("That's a very interesting point! You expressed yourself clearly. ");
            reply.append("Can you tell me a little bit more about that using two or three additional sentences?");
        }

        if (grammarCorrection.length() > 0) {
            reply.append("\n\n").append(grammarCorrection.toString());
        }

        reply.append("\n\nTip: Expand your answers using transition words like 'because', 'also', or 'for instance'.");
        return reply.toString();
    }
}
