package com.example.speakmate.model;

/**
 * Model representing a study set or topic course for Discover tab.
 */
public class StudySet {
    private String id;
    private String title;
    private String category; // "Popular", "IELTS Prep", "Business", "Travel", "Daily"
    private String description;
    private int cardCount;
    private int estimatedMinutes;
    private String levelBadge;
    private String emoji;
    private String author = "ELSA Learning";
    private int likesCount = 1200;

    public StudySet() {
    }

    public StudySet(String id, String title, String category, String description, int cardCount, int estimatedMinutes, String levelBadge, String emoji) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.description = description;
        this.cardCount = cardCount;
        this.estimatedMinutes = estimatedMinutes;
        this.levelBadge = levelBadge;
        this.emoji = emoji;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getCardCount() {
        return cardCount;
    }

    public void setCardCount(int cardCount) {
        this.cardCount = cardCount;
    }

    public int getEstimatedMinutes() {
        return estimatedMinutes;
    }

    public void setEstimatedMinutes(int estimatedMinutes) {
        this.estimatedMinutes = estimatedMinutes;
    }

    public String getLevelBadge() {
        return levelBadge;
    }

    public void setLevelBadge(String levelBadge) {
        this.levelBadge = levelBadge;
    }

    public String getEmoji() {
        return emoji;
    }

    public void setEmoji(String emoji) {
        this.emoji = emoji;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getLikesCount() {
        return likesCount;
    }

    public void setLikesCount(int likesCount) {
        this.likesCount = likesCount;
    }
}

// Updated for SpeakMate modular release
