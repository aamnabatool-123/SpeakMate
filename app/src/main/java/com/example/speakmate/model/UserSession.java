package com.example.speakmate.model;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Locale;

/**
 * Model and SharedPreferences helper representing UserSession data scoped by account identity:
 * isGuest, userName, userEmail, userPhoto, cefrLevel, points, rank, gems, streak, words, lessonsCompleted.
 */
public class UserSession {

    private static final String PREF_BASE_NAME = "speakmate_session_prefs_";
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

    private static boolean guestResetChecked = false;

    public static void checkGuestReset(Context context) {
        if (guestResetChecked || context == null) return;
        guestResetChecked = true;
        try {
            if (getAccountKey().equals("guest")) {
                context.getApplicationContext().getSharedPreferences("speakmate_session_prefs_guest", Context.MODE_PRIVATE).edit().clear().apply();
                context.getApplicationContext().getSharedPreferences("speakmate_progress_tracker_guest", Context.MODE_PRIVATE).edit().clear().apply();
                context.getApplicationContext().getSharedPreferences("speakmate_user_prefs_guest", Context.MODE_PRIVATE).edit().clear().apply();
            }
        } catch (Exception ignored) {}
    }

    public static String getAccountKey() {
        try {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            FirebaseUser user = auth.getCurrentUser();
            if (user != null && user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
                return user.getEmail().trim().toLowerCase(Locale.ROOT);
            }
        } catch (Exception ignored) {}
        return "guest";
    }

    public UserSession(Context context) {
        checkGuestReset(context);
        String accountKey = getAccountKey();
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_BASE_NAME + accountKey, Context.MODE_PRIVATE);
        reload();
    }

    public void reload() {
        String accountKey = getAccountKey();
        boolean defaultIsGuest = accountKey.equals("guest");

        this.isGuest = prefs.getBoolean(KEY_IS_GUEST, defaultIsGuest);

        String defaultName;
        String defaultEmail;
        if (defaultIsGuest) {
            defaultName = "Guest User";
            defaultEmail = "guest@speakmate.app";
        } else {
            String prefix = accountKey.contains("@") ? accountKey.substring(0, accountKey.indexOf('@')) : accountKey;
            if (!prefix.isEmpty()) {
                defaultName = Character.toUpperCase(prefix.charAt(0)) + (prefix.length() > 1 ? prefix.substring(1) : "");
            } else {
                defaultName = "User";
            }
            defaultEmail = accountKey;
        }

        this.userName = prefs.getString(KEY_USER_NAME, defaultName);
        this.userEmail = prefs.getString(KEY_USER_EMAIL, defaultEmail);
        this.userPhoto = prefs.getString(KEY_USER_PHOTO, ""); // Default avatar for new account/guest, never leaking previous account photo
        this.cefrLevel = prefs.getString(KEY_CEFR_LEVEL, "A1");
        this.points = prefs.getInt(KEY_POINTS, 0);
        this.rank = prefs.getString(KEY_RANK, "10000+");
        this.gems = prefs.getInt(KEY_GEMS, 0);
        this.streak = prefs.getInt(KEY_STREAK, 0);
        this.words = prefs.getInt(KEY_WORDS, 0);
        this.lessonsCompleted = prefs.getInt(KEY_LESSONS, 0);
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

// Updated for SpeakMate modular release
