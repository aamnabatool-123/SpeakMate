package com.example.speakmate.util;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.speakmate.BuildConfig;
import com.example.speakmate.model.AiChatMessage;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Configurable configuration and API client class for AI Tutor integration.
 * Reads GEMINI_API_KEY cleanly from BuildConfig / local.properties and executes
 * asynchronous requests to the Gemini API using SELECTED_MODEL (e.g. gemini-2.5-flash),
 * falling back gracefully to local tutor reply logic on network or quota errors.
 */
public class AiTutorConfig {

    private static final String TAG = "AiTutorConfig";

    public static String API_KEY = ""; // Optional manual override for Gemini API key
    public static String MODEL_GEMINI_3_8_FLASH = "gemini-3.8-flash";
    public static String MODEL_GEMINI_3_5_FLASH_LITE = "gemini-3.5-flash-lite";
    public static String MODEL_CLAUDE_3_5_SONNET = "claude-3-5-sonnet";
    public static String SELECTED_MODEL = MODEL_GEMINI_3_8_FLASH;

    private static final String SYSTEM_PROMPT_PREFIX =
            "Instruction: You are SpeakMate AI English Tutor. Reply in 1 to 2 short, encouraging sentences with gentle grammar fixes.\n\nUser message: ";

    public interface TutorCallback {
        void onSuccess(String reply);
        void onError(String errorMessage, String fallbackReply);
    }

    /**
     * Retrieves the active Gemini API key from BuildConfig (configured via local.properties)
     * or manual API_KEY property.
     */
    public static String getApiKey() {
        if (BuildConfig.GEMINI_API_KEY != null && !BuildConfig.GEMINI_API_KEY.trim().isEmpty()) {
            return BuildConfig.GEMINI_API_KEY.trim();
        }
        return API_KEY != null ? API_KEY.trim() : "";
    }

    /**
     * Sends conversation history and user message to the Gemini REST API asynchronously.
     * Uses SELECTED_MODEL with existing Gemini API request setup.
     */
    public static void generateGeminiTutorReply(List<AiChatMessage> history, String userMessage, TutorCallback callback) {
        String apiKey = getApiKey();
        String fallbackReply = generateLocalTutorReply(userMessage);

        if (apiKey == null || apiKey.isEmpty() || apiKey.equalsIgnoreCase("null") || apiKey.startsWith("YOUR_")) {
            new Handler(Looper.getMainLooper()).post(() -> {
                if (callback != null) {
                    callback.onError("Gemini API key is missing in local.properties. Using local tutor mode.", fallbackReply);
                }
            });
            return;
        }

        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            sendMultiEndpointApiRequest(apiKey, history, userMessage, callback, fallbackReply);
            executor.shutdown();
        });
    }

    private static void sendMultiEndpointApiRequest(String apiKey, List<AiChatMessage> history, String userMessage, TutorCallback callback, String fallbackReply) {
        String activeModel = (SELECTED_MODEL != null && !SELECTED_MODEL.trim().isEmpty()) ? SELECTED_MODEL.trim() : MODEL_GEMINI_3_8_FLASH;

        String[] endpointUrls = new String[]{
                "https://generativelanguage.googleapis.com/v1beta/models/" + activeModel + ":generateContent?key=" + apiKey,
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=" + apiKey
        };

        String lastErrorMsg = null;

        for (String endpoint : endpointUrls) {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(endpoint);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(15000);
                conn.setDoOutput(true);

                // Build Request Body with clean contents array
                JSONObject requestBody = new JSONObject();
                JSONArray contents = new JSONArray();
                String lastRole = null;

                if (history != null && !history.isEmpty()) {
                    int start = Math.max(0, history.size() - 4);
                    for (int i = start; i < history.size(); i++) {
                        AiChatMessage msg = history.get(i);
                        if (msg.getMessage() == null || msg.getMessage().trim().isEmpty()
                                || msg.getMessage().startsWith("Gemini API Error")
                                || msg.getMessage().startsWith("Gemini API key")
                                || msg.getMessage().startsWith("Hello! I'm your AI English Tutor")
                                || msg.getMessage().equals("AI Tutor is typing...")) {
                            continue;
                        }

                        String currentRole = msg.isUser() ? "user" : "model";
                        if (contents.length() == 0 && !"user".equals(currentRole)) {
                            continue; // First item must be user
                        }
                        if (currentRole.equals(lastRole)) {
                            continue; // Alternating roles only
                        }

                        JSONObject item = new JSONObject();
                        item.put("role", currentRole);
                        JSONArray parts = new JSONArray();
                        JSONObject textPart = new JSONObject();
                        textPart.put("text", msg.getMessage());
                        parts.put(textPart);
                        item.put("parts", parts);
                        contents.put(item);
                        lastRole = currentRole;
                    }
                }

                // Always append latest user message
                JSONObject currentUserItem = new JSONObject();
                currentUserItem.put("role", "user");
                JSONArray parts = new JSONArray();
                JSONObject textPart = new JSONObject();
                String formattedText = (contents.length() == 0) ? SYSTEM_PROMPT_PREFIX + userMessage : userMessage;
                textPart.put("text", formattedText);
                parts.put(textPart);
                currentUserItem.put("parts", parts);
                contents.put(currentUserItem);

                requestBody.put("contents", contents);

                // Write Payload
                byte[] input = requestBody.toString().getBytes("UTF-8");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(input, 0, input.length);
                }

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    String responseStr = readStream(conn.getInputStream());
                    JSONObject jsonResp = new JSONObject(responseStr);
                    JSONArray candidates = jsonResp.optJSONArray("candidates");
                    if (candidates != null && candidates.length() > 0) {
                        JSONObject candidate = candidates.getJSONObject(0);
                        JSONObject contentObj = candidate.optJSONObject("content");
                        if (contentObj != null) {
                            JSONArray partsArr = contentObj.optJSONArray("parts");
                            if (partsArr != null && partsArr.length() > 0) {
                                String replyText = partsArr.getJSONObject(0).optString("text", "").trim();
                                if (!replyText.isEmpty()) {
                                    final String finalReply = replyText;
                                    new Handler(Looper.getMainLooper()).post(() -> {
                                        if (callback != null) callback.onSuccess(finalReply);
                                    });
                                    return; // Success! Exit immediately
                                }
                            }
                        }
                    }
                } else if (responseCode == HttpURLConnection.HTTP_NOT_FOUND) {
                    Log.e(TAG, "Gemini API HTTP 404 Model Not Found at URL: " + endpoint);
                    lastErrorMsg = "Gemini API Error (404): Model Not Found at " + endpoint;
                } else {
                    String errorStr = readStream(conn.getErrorStream());
                    lastErrorMsg = parseErrorMessage(errorStr, responseCode);
                    Log.e(TAG, "Gemini API HTTP Error [" + responseCode + "] at URL: " + endpoint + " Details: " + errorStr);
                    if (responseCode == 400 || responseCode == 401 || responseCode == 403 || responseCode == 429) {
                        break;
                    }
                }

            } catch (Exception e) {
                Log.e(TAG, "Gemini API Exception at URL: " + endpoint, e);
                lastErrorMsg = "Network error connecting to Gemini API (" + e.getClass().getSimpleName() + "). Using local tutor fallback.";
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }

        // Immediately return last error and fallback reply without getting stuck
        final String finalErrorMsg = (lastErrorMsg != null) ? lastErrorMsg : "Gemini API unavailable. Using local tutor fallback.";
        new Handler(Looper.getMainLooper()).post(() -> {
            if (callback != null) {
                callback.onError(finalErrorMsg, fallbackReply);
            }
        });
    }

    private static String readStream(InputStream inputStream) throws IOException {
        if (inputStream == null) return "";
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append("\n");
        }
        reader.close();
        return sb.toString();
    }

    private static String parseErrorMessage(String errorStreamJson, int responseCode) {
        if (errorStreamJson != null && !errorStreamJson.trim().isEmpty()) {
            try {
                JSONObject json = new JSONObject(errorStreamJson);
                JSONObject errObj = json.optJSONObject("error");
                if (errObj != null) {
                    String msg = errObj.optString("message", "");
                    if (!msg.isEmpty()) {
                        return "Gemini API Error (" + responseCode + "): " + msg;
                    }
                }
            } catch (Exception ignored) {}
        }
        if (responseCode == 400) return "Gemini API Error (400): Bad Request or Invalid API Key.";
        if (responseCode == 401 || responseCode == 403) return "Gemini API Error (401/403): Unauthorized or Invalid API Key.";
        if (responseCode == 404) return "Gemini API Error (404): Model Endpoint Not Found.";
        if (responseCode == 429) return "Gemini API Error (429): Quota Exceeded / Rate Limit.";
        return "Gemini API Error (HTTP " + responseCode + "). Using local tutor fallback.";
    }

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
            reply.append("What topic would you like to discuss, or shall we practice an everyday conversation scenario?");
        } else if (messageLower.contains("interview") || messageLower.contains("job")) {
            reply.append("Great choice! Let me simulate a job interview with you. ");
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
