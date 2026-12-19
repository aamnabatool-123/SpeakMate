package com.example.speakmate.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Model representing user preferences and onboarding profile.
 * Fully compatible with Firebase Firestore deserialization and SharedPreferences JSON caching.
 */
public class UserProfile {

    private String uid;
    private String email;
    private String nativeLanguage;
    private String englishLevel;
    private String learningGoal;
    private List<String> selectedTopics;
    private String learningFocus;
    private String dailyPracticePlan;
    private boolean remindersEnabled;
    private boolean onboardingCompleted;
    private long createdAt;

    /**
     * Default no-arg constructor required for Firestore.
     */
    public UserProfile() {
        this.selectedTopics = new ArrayList<>();
    }

    public UserProfile(String uid, String email, String nativeLanguage, String englishLevel,
                       String learningGoal, List<String> selectedTopics, String learningFocus,
                       String dailyPracticePlan, boolean remindersEnabled, boolean onboardingCompleted) {
        this.uid = uid;
        this.email = email;
        this.nativeLanguage = nativeLanguage;
        this.englishLevel = englishLevel;
        this.learningGoal = learningGoal;
        this.selectedTopics = selectedTopics != null ? selectedTopics : new ArrayList<>();
        this.learningFocus = learningFocus;
        this.dailyPracticePlan = dailyPracticePlan;
        this.remindersEnabled = remindersEnabled;
        this.onboardingCompleted = onboardingCompleted;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNativeLanguage() {
        return nativeLanguage;
    }

    public void setNativeLanguage(String nativeLanguage) {
        this.nativeLanguage = nativeLanguage;
    }

    public String getEnglishLevel() {
        return englishLevel;
    }

    public void setEnglishLevel(String englishLevel) {
        this.englishLevel = englishLevel;
    }

    public String getLearningGoal() {
        return learningGoal;
    }

    public void setLearningGoal(String learningGoal) {
        this.learningGoal = learningGoal;
    }

    public List<String> getSelectedTopics() {
        return selectedTopics;
    }

    public void setSelectedTopics(List<String> selectedTopics) {
        this.selectedTopics = selectedTopics;
    }

    public String getLearningFocus() {
        return learningFocus;
    }

    public void setLearningFocus(String learningFocus) {
        this.learningFocus = learningFocus;
    }

    public String getDailyPracticePlan() {
        return dailyPracticePlan;
    }

    public void setDailyPracticePlan(String dailyPracticePlan) {
        this.dailyPracticePlan = dailyPracticePlan;
    }

    public boolean isRemindersEnabled() {
        return remindersEnabled;
    }

    public void setRemindersEnabled(boolean remindersEnabled) {
        this.remindersEnabled = remindersEnabled;
    }

    public boolean isOnboardingCompleted() {
        return onboardingCompleted;
    }

    public void setOnboardingCompleted(boolean onboardingCompleted) {
        this.onboardingCompleted = onboardingCompleted;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}

// Updated for SpeakMate modular release
