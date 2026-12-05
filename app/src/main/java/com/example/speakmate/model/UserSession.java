package com.example.speakmate.model;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Model and SharedPreferences helper representing UserSession data:
 * isGuest, userName, userEmail, userPhoto, cefrLevel, points, rank, gems, streak, words, lessonsCompleted.
 */
public class UserSession {

    private static final String PREF_NAME = "speakmate_session_prefs";
    private static final String KEY_IS_GUEST = "is_guest";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_PHOTO = "user_photo";
    private static final String KEY_CEFR_LEVEL = "cefr_level";
    private static final String KEY_POINTS = "points";
    private static final String KEY_RANK = "rank";
    private static final String KEY_GEMS = "gems";
    private static final String KEY_STREAK = "streak";
    private static final String KEY_WORDS = "words";
    private static final String KEY_LESSONS = "lessons_completed";

    private boolean isGuest;
    private String userName;
    private String userEmail;
    private String userPhoto;
    private String cefrLevel;
    private int points;
    private String rank;
    private int gems;
    private int streak;
    private int words;
    private int lessonsCompleted;

    private final SharedPreferences prefs;

    public UserSession(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        reload();
    }

    public void reload() {
        this.isGuest = prefs.getBoolean(KEY_IS_GUEST, true);
        this.userName = prefs.getString(KEY_USER_NAME, "Guest User");
        this.userEmail = prefs.getString(KEY_USER_EMAIL, "guest@speakmate.app");
        this.userPhoto = prefs.getString(KEY_USER_PHOTO, "");
        this.cefrLevel = prefs.getString(KEY_CEFR_LEVEL, "A1");
        this.points = prefs.getInt(KEY_POINTS, 26);
        this.rank = prefs.getString(KEY_RANK, "10000+");
        this.gems = prefs.getInt(KEY_GEMS, 10);
        this.streak = prefs.getInt(KEY_STREAK, 1);
        this.words = prefs.getInt(KEY_WORDS, 5);
        this.lessonsCompleted = prefs.getInt(KEY_LESSONS, 2);
    }

    public void save() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_IS_GUEST, isGuest);
        editor.putString(KEY_USER_NAME, userName);
        editor.putString(KEY_USER_EMAIL, userEmail);
        editor.putString(KEY_USER_PHOTO, userPhoto);
        editor.putString(KEY_CEFR_LEVEL, cefrLevel);
        editor.putInt(KEY_POINTS, points);
        editor.putString(KEY_RANK, rank);
        editor.putInt(KEY_GEMS, gems);
        editor.putInt(KEY_STREAK, streak);
        editor.putInt(KEY_WORDS, words);
        editor.putInt(KEY_LESSONS, lessonsCompleted);
        editor.apply();
    }

    public void addLessonCompletion(int earnedPoints, int wordsGained) {
        this.points += earnedPoints;
        this.words += wordsGained;
        this.lessonsCompleted += 1;
        if (this.lessonsCompleted % 5 == 0) {
            this.gems += 1;
        }
        save();
    }

    // Getters and Setters
    public boolean isGuest() { return isGuest; }
    public void setGuest(boolean guest) { isGuest = guest; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getUserPhoto() { return userPhoto; }
    public void setUserPhoto(String userPhoto) { this.userPhoto = userPhoto; }

    public String getCefrLevel() { return cefrLevel; }
    public void setCefrLevel(String cefrLevel) { this.cefrLevel = cefrLevel; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public String getRank() { return rank; }
    public void setRank(String rank) { this.rank = rank; }

    public int getGems() { return gems; }
    public void setGems(int gems) { this.gems = gems; }

    public int getStreak() { return streak; }
    public void setStreak(int streak) { this.streak = streak; }

    public int getWords() { return words; }
    public void setWords(int words) { this.words = words; }

    public int getLessonsCompleted() { return lessonsCompleted; }
    public void setLessonsCompleted(int lessonsCompleted) { this.lessonsCompleted = lessonsCompleted; }
}
