package com.example.speakmate.model;

/**
 * Model representing a single row from speakmate_dataset.csv.
 */
public class DatasetItem {
    private String id;
    private String topic;
    private String level;
    private String prompt;
    private String userResponse;
    private double grammarScore;
    private double fluencyScore;
    private double overallScore;
    private String proficiencyLabel;
    private String errorTag;
    private String feedbackSummary;

    public DatasetItem(String id, String topic, String level, String prompt, String userResponse,
                       double grammarScore, double fluencyScore, double overallScore,
                       String proficiencyLabel, String errorTag, String feedbackSummary) {
        this.id = id;
        this.topic = topic;
        this.level = level;
        this.prompt = prompt;
        this.userResponse = userResponse;
        this.grammarScore = grammarScore;
        this.fluencyScore = fluencyScore;
        this.overallScore = overallScore;
        this.proficiencyLabel = proficiencyLabel;
        this.errorTag = errorTag;
        this.feedbackSummary = feedbackSummary;
    }

    public String getId() { return id; }
    public String getTopic() { return topic; }
    public String getLevel() { return level; }
    public String getPrompt() { return prompt; }
    public String getUserResponse() { return userResponse; }
    public double getGrammarScore() { return grammarScore; }
    public double getFluencyScore() { return fluencyScore; }
    public double getOverallScore() { return overallScore; }
    public String getProficiencyLabel() { return proficiencyLabel; }
    public String getErrorTag() { return errorTag; }
    public String getFeedbackSummary() { return feedbackSummary; }
}

// Updated for SpeakMate modular release
