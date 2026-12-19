package com.example.speakmate.util;

import android.content.Context;

import com.example.speakmate.model.DatasetItem;
import com.example.speakmate.model.SpeakingEvaluationResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;
import java.util.List;

/**
 * Evaluates speech responses or lesson submissions using offline TFLite model or dataset/speakmate_dataset.csv records.
 * Automatically saves evaluation results to Firestore under users/{userId}/evaluations when logged in.
 */
public class DatasetEvaluator {

    public static SpeakingEvaluationResult evaluate(Context context, String prompt, String userResponse) {
        SpeakingEvaluationResult result = TfliteSpeechEvaluator.evaluate(context, prompt, userResponse);
        saveResultToFirestore(result);
        return result;
    }

    public static SpeakingEvaluationResult evaluateFallback(Context context, String prompt, String userResponse) {
        if (context != null) {
            List<DatasetItem> items = DatasetLoader.loadDataset(context);
            if (items != null && !items.isEmpty()) {
                DatasetItem bestMatch = null;
                int maxWordOverlap = -1;

                String query = ((prompt != null ? prompt : "") + " " + (userResponse != null ? userResponse : "")).toLowerCase();

                for (DatasetItem item : items) {
                    int overlap = 0;
                    String itemText = (item.getPrompt() + " " + item.getUserResponse()).toLowerCase();
                    for (String word : query.split("\\s+")) {
                        if (word.length() > 3 && itemText.contains(word)) {
                            overlap++;
                        }
                    }
                    if (overlap > maxWordOverlap) {
                        maxWordOverlap = overlap;
                        bestMatch = item;
                    }
                }

                if (bestMatch != null && maxWordOverlap > 0) {
                    int score = (int) Math.round(bestMatch.getOverallScore());
                    int grammar = (int) Math.round(bestMatch.getGrammarScore());
                    int fluency = (int) Math.round(bestMatch.getFluencyScore());
                    SpeakingEvaluationResult result = new SpeakingEvaluationResult(
                            bestMatch.getId(),
                            "user_local",
                            prompt,
                            userResponse,
                            grammar,
                            fluency,
                            score,
                            bestMatch.getProficiencyLabel(),
                            bestMatch.getFeedbackSummary()
                    );
                    result.setTimestamp(new Date());
                    saveResultToFirestore(result);
                    return result;
                }
            }
        }

        // Fallback calculation based on response length and basic quality
        int wordCount = userResponse != null && !userResponse.trim().isEmpty() ? userResponse.trim().split("\\s+").length : 0;
        int score = Math.min(95, Math.max(50, wordCount * 4 + 40));
        String label = score >= 85 ? "Fluent" : (score >= 70 ? "Developing" : "Needs_Practice");
        String feedback = wordCount > 5 ? "Good effort! Clear communication structure." : "Try speaking in longer sentences with more descriptive vocabulary.";

        SpeakingEvaluationResult result = new SpeakingEvaluationResult(
                "SM-FALLBACK",
                "user_local",
                prompt,
                userResponse,
                score,
                score,
                score,
                label,
                feedback
        );
        result.setTimestamp(new Date());
        saveResultToFirestore(result);
        return result;
    }

    private static void saveResultToFirestore(SpeakingEvaluationResult result) {
        try {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            FirebaseUser user = auth.getCurrentUser();
            if (user != null && result != null) {
                result.setUserId(user.getUid());
                FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(user.getUid())
                        .collection("evaluations")
                        .document(result.getId())
                        .set(result);
            }
        } catch (Exception ignored) {}
    }
}

// Updated for SpeakMate modular release
