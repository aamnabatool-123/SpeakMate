package com.example.speakmate.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.speakmate.model.SpeakingEvaluationResult;
import com.example.speakmate.util.LocalSpeechEvaluator;
import com.example.speakmate.util.Resource;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository responsible for evaluating speech and managing evaluation data
 * in Cloud Firestore with on-device fast local scoring logic.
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
     * Evaluates user speech response against a prompt locally on device and saves the result to Firestore if authenticated.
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

        // 1. Perform fast local scoring calculation derived from dataset & linguistic heuristics
        SpeakingEvaluationResult result = LocalSpeechEvaluator.evaluate(prompt, userResponse);

        FirebaseUser user = auth != null ? auth.getCurrentUser() : null;

        if (user != null) {
            result.setUserId(user.getUid());

            // 2. Save result to Firestore under users/{userId}/evaluations
            try {
                if (firestore != null) {
                    firestore.collection("users")
                            .document(user.getUid())
                            .collection("evaluations")
                            .document(result.getId())
                            .set(result)
                            .addOnSuccessListener(aVoid -> liveData.setValue(Resource.success(result)))
                            .addOnFailureListener(e -> {
                                // Return local result even if Firestore save fails temporarily or offline
                                liveData.setValue(Resource.success(result));
                            });
                } else {
                    liveData.setValue(Resource.success(result));
                }
            } catch (Exception e) {
                liveData.setValue(Resource.success(result));
            }
        } else {
            // Guest or unauthenticated mode fallback
            result.setUserId("guest_user");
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

        FirebaseUser user = auth != null ? auth.getCurrentUser() : null;

        if (user == null) {
            liveData.setValue(Resource.success(new ArrayList<>()));
            return liveData;
        }

        try {
            if (firestore != null) {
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
            } else {
                liveData.setValue(Resource.success(new ArrayList<>()));
            }
        } catch (Exception e) {
            liveData.setValue(Resource.success(new ArrayList<>()));
        }

        return liveData;
    }
}

// Updated for SpeakMate modular release
