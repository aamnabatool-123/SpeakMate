package com.example.speakmate.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.speakmate.model.SpeakingEvaluationResult;
import com.example.speakmate.util.Resource;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Repository responsible for evaluating speech and managing evaluation data
 * in Cloud Firestore with a local mock evaluator fallback for testing.
 */
public class SpeakingRepository {

    private final FirebaseFirestore firestore;
    private final FirebaseAuth auth;

    public SpeakingRepository() {
        this.firestore = FirebaseFirestore.getInstance();
        this.auth = FirebaseAuth.getInstance();
    }

    public SpeakingRepository(FirebaseFirestore firestore, FirebaseAuth auth) {
        this.firestore = firestore;
        this.auth = auth;
    }

    /**
     * Evaluates user speech response against a prompt and saves the result to Firestore.
     * Uses a heuristic mock scorer before external API/ML integration.
     *
     * @param prompt The speaking topic / question prompt.
     * @param userResponse The transcript of user's spoken answer.
     * @return LiveData containing Resource state with evaluation result.
     */
    public LiveData<Resource<SpeakingEvaluationResult>> evaluateSpeech(String prompt, String userResponse) {
        MutableLiveData<Resource<SpeakingEvaluationResult>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading());

        if (userResponse == null || userResponse.trim().isEmpty()) {
            liveData.setValue(Resource.error("Spoken response cannot be empty. Please try speaking again."));
            return liveData;
        }

        // 1. Perform mock scoring calculation for offline/testing phase
        SpeakingEvaluationResult result = calculateMockEvaluation(prompt, userResponse);

        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            result.setUserId(user.getUid());

            // 2. Save result to Firestore under users/{userId}/evaluations
            firestore.collection("users")
                    .document(user.getUid())
                    .collection("evaluations")
                    .document(result.getId())
                    .set(result)
                    .addOnSuccessListener(aVoid -> liveData.setValue(Resource.success(result)))
                    .addOnFailureListener(e -> {
                        // Return local result even if Firestore save fails temporarily
                        liveData.setValue(Resource.success(result));
                    });
        } else {
            // Guest or unauthenticated mode fallback
            liveData.setValue(Resource.success(result));
        }

        return liveData;
    }

    /**
     * Fetches saved evaluation history for current authenticated user.
     */
    public LiveData<Resource<List<SpeakingEvaluationResult>>> getEvaluationHistory() {
        MutableLiveData<Resource<List<SpeakingEvaluationResult>>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading());

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            liveData.setValue(Resource.success(new ArrayList<>()));
            return liveData;
        }

        firestore.collection("users")
                .document(user.getUid())
                .collection("evaluations")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<SpeakingEvaluationResult> list = queryDocumentSnapshots.toObjects(SpeakingEvaluationResult.class);
                    liveData.setValue(Resource.success(list));
                })
                .addOnFailureListener(e -> {
                    String msg = e.getMessage() != null ? e.getMessage() : "Failed to load evaluation history.";
                    liveData.setValue(Resource.error(msg));
                });

        return liveData;
    }

    /**
     * Internal heuristic mock evaluator for initial testing before ML backend integration.
     */
    private SpeakingEvaluationResult calculateMockEvaluation(String prompt, String response) {
        String trimmed = response.trim();
        String[] words = trimmed.split("\\s+");
        int wordCount = words.length;

        // Base scores based on response length and detail
        int baseGrammar = Math.min(95, 60 + wordCount * 2);
        int baseFluency = Math.min(95, 55 + wordCount * 2);

        // Check for common hesitation fillers (um, er, ah, like)
        String lower = trimmed.toLowerCase();
        int hesitationCount = 0;
        String[] fillers = {"um", "er", "ah", "like", "you know"};
        for (String filler : fillers) {
            if (lower.contains(filler)) {
                hesitationCount++;
            }
        }

        int grammarScore = Math.max(40, baseGrammar - (hesitationCount * 4));
        int fluencyScore = Math.max(35, baseFluency - (hesitationCount * 6));
        int overallScore = (int) Math.round(0.5 * grammarScore + 0.5 * fluencyScore);

        String proficiency;
        String feedback;
        if (overallScore >= 80) {
            proficiency = "Fluent";
            feedback = "Great job! Clear articulation, good vocabulary, and strong sentence flow.";
        } else if (overallScore >= 60) {
            proficiency = "Developing";
            feedback = "Good response! Try reducing pause fillers ('um', 'er') and expanding sentence length.";
        } else {
            proficiency = "Needs_Practice";
            feedback = "Keep practicing! Focus on basic past/present tenses and smooth sentence structures.";
        }

        SpeakingEvaluationResult result = new SpeakingEvaluationResult(
                UUID.randomUUID().toString(),
                "guest_user",
                prompt,
                trimmed,
                grammarScore,
                fluencyScore,
                overallScore,
                proficiency,
                feedback
        );
        result.setTimestamp(new Date());

        return result;
    }
}
