package com.example.speakmate.model;

/**
 * Model representing a daily learning or speaking practice task.
 */
public class DailyTask {
    private String id;
    private String title;
    private String subtitle;
    private int xpReward;
    private boolean completed;
    private String category;

    public DailyTask() {
    }

    public DailyTask(String id, String title, String subtitle, int xpReward, boolean completed, String category) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.xpReward = xpReward;
        this.completed = completed;
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public int getXpReward() {
        return xpReward;
    }

    public void setXpReward(int xpReward) {
        this.xpReward = xpReward;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}

// Updated for SpeakMate modular release
