package com.example.speakmate.model;

/**
 * Model representing a lesson unit / module for Learn tab.
 * Covers Pronunciation, Vocabulary, Grammar, and Word Stress.
 */
public class LearnModule {
    private String id;
    private String category; // "Pronunciation", "Vocabulary", "Grammar", "Word Stress"
    private String unitTitle;
    private String lessonTitle;
    private String description;
    private int durationMinutes;
    private boolean completed;
    private String emoji;

    public LearnModule() {
    }

    public LearnModule(String id, String category, String unitTitle, String lessonTitle, String description, int durationMinutes, boolean completed, String emoji) {
        this.id = id;
        this.category = category;
        this.unitTitle = unitTitle;
        this.lessonTitle = lessonTitle;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.completed = completed;
        this.emoji = emoji;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getUnitTitle() {
        return unitTitle;
    }

    public void setUnitTitle(String unitTitle) {
        this.unitTitle = unitTitle;
    }

    public String getLessonTitle() {
        return lessonTitle;
    }

    public void setLessonTitle(String lessonTitle) {
        this.lessonTitle = lessonTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String getEmoji() {
        return emoji;
    }

    public void setEmoji(String emoji) {
        this.emoji = emoji;
    }
}

// Updated for SpeakMate modular release
