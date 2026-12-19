package com.example.speakmate.model;

/**
 * Model representing a specialized AI Speaking Coach for Coach tab.
 */
public class SpeakingCoach {
    private String id;
    private String name;
    private String roleTitle;
    private String description;
    private String emojiIcon;
    private String targetSkill;
    private String difficultyLevel;
    private String focusPrompt;

    public SpeakingCoach() {
    }

    public SpeakingCoach(String id, String name, String roleTitle, String description, String emojiIcon, String targetSkill, String difficultyLevel, String focusPrompt) {
        this.id = id;
        this.name = name;
        this.roleTitle = roleTitle;
        this.description = description;
        this.emojiIcon = emojiIcon;
        this.targetSkill = targetSkill;
        this.difficultyLevel = difficultyLevel;
        this.focusPrompt = focusPrompt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRoleTitle() {
        return roleTitle;
    }

    public void setRoleTitle(String roleTitle) {
        this.roleTitle = roleTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEmojiIcon() {
        return emojiIcon;
    }

    public void setEmojiIcon(String emojiIcon) {
        this.emojiIcon = emojiIcon;
    }

    public String getTargetSkill() {
        return targetSkill;
    }

    public void setTargetSkill(String targetSkill) {
        this.targetSkill = targetSkill;
    }

    public String getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(String difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public String getFocusPrompt() {
        return focusPrompt;
    }

    public void setFocusPrompt(String focusPrompt) {
        this.focusPrompt = focusPrompt;
    }
}

// Updated for SpeakMate modular release
