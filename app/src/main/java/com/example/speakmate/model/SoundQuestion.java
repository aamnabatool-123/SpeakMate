package com.example.speakmate.model;

/**
 * Model representing an interactive audio/sound question.
 */
public class SoundQuestion {
    private String promptText;
    private String wordA;
    private String wordB;
    private int correctAnswerIndex; // 0 for wordA, 1 for wordB
    private String explanationTip;

    public SoundQuestion() {
    }

    public SoundQuestion(String promptText, String wordA, String wordB, int correctAnswerIndex, String explanationTip) {
        this.promptText = promptText;
        this.wordA = wordA;
        this.wordB = wordB;
        this.correctAnswerIndex = correctAnswerIndex;
        this.explanationTip = explanationTip;
    }

    public String getPromptText() {
        return promptText;
    }

    public void setPromptText(String promptText) {
        this.promptText = promptText;
    }

    public String getWordA() {
        return wordA;
    }

    public void setWordA(String wordA) {
        this.wordA = wordA;
    }

    public String getWordB() {
        return wordB;
    }

    public void setWordB(String wordB) {
        this.wordB = wordB;
    }

    public int getCorrectAnswerIndex() {
        return correctAnswerIndex;
    }

    public void setCorrectAnswerIndex(int correctAnswerIndex) {
        this.correctAnswerIndex = correctAnswerIndex;
    }

    public String getExplanationTip() {
        return explanationTip;
    }

    public void setExplanationTip(String explanationTip) {
        this.explanationTip = explanationTip;
    }
}

// Updated for SpeakMate modular release
