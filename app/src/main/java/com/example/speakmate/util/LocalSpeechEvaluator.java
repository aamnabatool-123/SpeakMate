package com.example.speakmate.util;

import com.example.speakmate.model.SpeakingEvaluationResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Fast, on-device local speech evaluator calibrated with stepped score bands:
 * - 0 when no meaningful match / completely mismatched or empty
 * - 25 when only a small/minor part matches
 * - 50 when roughly half matches
 * - 75 when more than half matches (strong match, not exact)
 * - 100 when exact or near-exact match
 * Automatically persists evaluations to Firestore under users/{userId}/evaluations when logged in.
 */
public class LocalSpeechEvaluator {

    public static SpeakingEvaluationResult evaluate(String prompt, String userResponse) {
        String textToEvaluate = userResponse != null ? userResponse : "";
        String trimmed = textToEvaluate.trim();
        if (trimmed.isEmpty()) {
            return createEmptyResult(prompt);
        }

        String lower = trimmed.toLowerCase(Locale.ROOT);
        String safePrompt = prompt != null ? prompt.trim().toLowerCase(Locale.ROOT) : "";

        // Calculate Match Ratio against target prompt
        double matchRatio = 1.0;
        if (!safePrompt.isEmpty()) {
            String[] promptWords = safePrompt.split("[^a-zA-Z0-9']+");
            String[] responseWords = lower.split("[^a-zA-Z0-9']+");

            Set<String> promptSet = new HashSet<>(Arrays.asList(promptWords));
            promptSet.remove("");

            if (!promptSet.isEmpty()) {
                int matches = 0;
                for (String rw : responseWords) {
                    if (promptSet.contains(rw)) {
                        matches++;
                    }
                }
                matchRatio = (double) matches / promptSet.size();
            }

            // Check exact string equality ignoring case and whitespace
            if (trimmed.equalsIgnoreCase(prompt.trim())) {
                matchRatio = 1.0;
            }
        }

        // Stepped Score Bands (0, 25, 50, 75, 100)
        int score;
        String proficiency;
        if (matchRatio < 0.1) {
            score = 0;
            proficiency = "Needs_Practice";
        } else if (matchRatio < 0.35) {
            score = 25; // small/minor part matches
            proficiency = "Needs_Practice";
        } else if (matchRatio < 0.65) {
            score = 50; // roughly half matches
            proficiency = "Developing";
        } else if (matchRatio < 0.95) {
            score = 75; // strong match, not exact
            proficiency = "Developing";
        } else {
            score = 100; // exact or near-exact match
            proficiency = "Fluent";
        }

        String feedback = generateFeedbackNotes(score);

        SpeakingEvaluationResult result = new SpeakingEvaluationResult(
                UUID.randomUUID().toString(),
                "guest_user",
                prompt,
                trimmed,
                score,
                score,
                score,
                proficiency,
                feedback
        );
        result.setTimestamp(new Date());

        // Automatically sync to Firestore if authenticated
        saveResultToFirestore(result);

        return result;
    }

    private static void saveResultToFirestore(SpeakingEvaluationResult result) {
        try {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            FirebaseUser user = auth.getCurrentUser();
            if (user != null) {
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

    private static String generateFeedbackNotes(int score) {
        if (score == 100) {
            return "Exact match! Excellent pronunciation and accuracy.";
        } else if (score == 75) {
            return "Strong match. More than half matches, with minor variations from the target.";
        } else if (score == 50) {
            return "Partial match. Roughly half matches the target phrase.";
        } else if (score == 25) {
            return "Weak match. Only a small part matches the target.";
        } else {
            return "No meaningful match or empty input. Please try speaking or typing again.";
        }
    }

    private static SpeakingEvaluationResult createEmptyResult(String prompt) {
        SpeakingEvaluationResult result = new SpeakingEvaluationResult(
                UUID.randomUUID().toString(),
                "guest_user",
                prompt,
                "",
                0,
                0,
                0,
                "Needs_Practice",
                "No meaningful match or empty input. Please try speaking or typing again."
        );
        result.setTimestamp(new Date());
        return result;
    }
}

// Updated for SpeakMate modular release
