package com.example.speakmate.model;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

/**
 * Model class representing the evaluation result of a speech practice session.
 * Fully compatible with Firebase Firestore serialization.
 */
public class SpeakingEvaluationResult {

    private String id;
    private String userId;
    private String promptText;
    private String spokenText;
    private int grammarScore;
    private int fluencyScore;
    private int overallScore;
    private String proficiencyLevel; // "Needs_Practice", "Developing", "Fluent"
    private String feedbackNotes;

    @ServerTimestamp
    private Date timestamp;

    /**
     * Default constructor required for Firebase Firestore deserialization.
     */
    public SpeakingEvaluationResult() {
    }

    public SpeakingEvaluationResult(String id, String userId, String promptText, String spokenText,
                                    int grammarScore, int fluencyScore, int overallScore,
                                    String proficiencyLevel, String feedbackNotes) {
        this.id = id;
        this.userId = userId;
        this.promptText = promptText;
        this.spokenText = spokenText;
        this.grammarScore = grammarScore;
        this.fluencyScore = fluencyScore;
        this.overallScore = overallScore;
        this.proficiencyLevel = proficiencyLevel;
        this.feedbackNotes = feedbackNotes;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPromptText() {
        return promptText;
    }

    public void setPromptText(String promptText) {
        this.promptText = promptText;
    }

    public String getSpokenText() {
        return spokenText;
    }

    public void setSpokenText(String spokenText) {
        this.spokenText = spokenText;
    }

    public int getGrammarScore() {
        return grammarScore;
    }

    public void setGrammarScore(int grammarScore) {
        this.grammarScore = grammarScore;
    }

    public int getFluencyScore() {
        return fluencyScore;
    }

    public void setFluencyScore(int fluencyScore) {
        this.fluencyScore = fluencyScore;
    }

    public int getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(int overallScore) {
        this.overallScore = overallScore;
    }

    public String getProficiencyLevel() {
        return proficiencyLevel;
    }

    public void setProficiencyLevel(String proficiencyLevel) {
        this.proficiencyLevel = proficiencyLevel;
    }

    public String getFeedbackNotes() {
        return feedbackNotes;
    }

    public void setFeedbackNotes(String feedbackNotes) {
        this.feedbackNotes = feedbackNotes;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}

// Updated for SpeakMate modular release
