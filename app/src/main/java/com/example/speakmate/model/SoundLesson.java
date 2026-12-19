package com.example.speakmate.model;

import java.util.List;

/**
 * Model representing a sound practice lesson across the portions.
 */
public class SoundLesson {
    private String id;
    private String portionTitle;
    private String title;
    private String phonemeTag;
    private String type; // "LISTENING", "SPEAKING_WORDS", "SPEAKING_PHRASES", "WORD_STRESS", "SPEAKING_SENTENCES", "DIALOGUE_ROLEPLAY"
    private String description;
    private boolean completed;
    private List<SoundQuestion> questions;

    public SoundLesson() {
    }

    // Legacy constructor for dialog
    public SoundLesson(String id, String title, String phonemeTag, String description, boolean completed, List<SoundQuestion> questions) {
        this.id = id;
        this.title = title;
        this.phonemeTag = phonemeTag;
        this.description = description;
        this.completed = completed;
        this.questions = questions;
        this.portionTitle = "Sound Practice";
        this.type = "LISTENING";
    }

    // Full 30-lesson curriculum constructor
    public SoundLesson(String id, String portionTitle, String title, String type, String description, boolean completed, List<SoundQuestion> questions) {
        this.id = id;
        this.portionTitle = portionTitle;
        this.title = title;
        this.type = type;
        this.description = description;
        this.completed = completed;
        this.questions = questions;
        this.phonemeTag = "/eɪ/ /ɛ/ /æ/";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPortionTitle() {
        return portionTitle;
    }

    public void setPortionTitle(String portionTitle) {
        this.portionTitle = portionTitle;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPhonemeTag() {
        return phonemeTag;
    }

    public void setPhonemeTag(String phonemeTag) {
        this.phonemeTag = phonemeTag;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public List<SoundQuestion> getQuestions() {
        return questions;
    }

    public void setQuestions(List<SoundQuestion> questions) {
        this.questions = questions;
    }
}

// Updated for SpeakMate modular release
