package com.example.speakmate.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.speakmate.model.UserSession;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Central Progress Tracker backed by account-scoped SharedPreferences.
 * Maintains strictly deterministic points (+10 per completed lesson, 0 when 0),
 * gems (+1 per 5 completed lessons, 0 when 0), rank brackets, total learning time,
 * consecutive day streak tracking, and skill proficiency scores derived from real completions.
 */
public class ProgressTracker {

    private static final String PREF_BASE_NAME = "speakmate_progress_tracker_";
    private static final String KEY_POINTS = "tracker_points";
    private static final String KEY_GEMS = "tracker_gems";
    private static final String KEY_STREAK = "tracker_streak";
    private static final String KEY_WORDS = "tracker_words";
    private static final String KEY_LESSONS = "tracker_lessons";
    private static final String KEY_TOTAL_SECONDS = "tracker_total_seconds";
    private static final String KEY_LAST_DATE = "tracker_last_date";
    private static final String KEY_HISTORY_JSON = "tracker_history_json";
    private static final String KEY_SKILL_SCORES_JSON = "tracker_skill_scores_json";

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

    private static SharedPreferences getPrefs(Context context) {
        UserSession.checkGuestReset(context);
        String accountKey = getAccountKey();
        return context.getApplicationContext().getSharedPreferences(PREF_BASE_NAME + accountKey, Context.MODE_PRIVATE);
    }

    public static class HistoryItem {
        public String itemId;
        public String title;
        public String skillCategory;
        public int scorePercent;
        public int wordsLearned;
        public int durationSeconds;
        public long timestamp;

        public HistoryItem(String itemId, String title, String skillCategory, int scorePercent, int wordsLearned, int durationSeconds, long timestamp) {
            this.itemId = itemId;
            this.title = title;
            this.skillCategory = skillCategory;
            this.scorePercent = scorePercent;
            this.wordsLearned = wordsLearned;
            this.durationSeconds = durationSeconds;
            this.timestamp = timestamp;
        }

        public String getFormattedDate() {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
            return sdf.format(new Date(timestamp));
        }

        public String getDateKey() {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
            return sdf.format(new Date(timestamp));
        }
    }

    public static synchronized void recordCompletion(Context context, String itemId, String title,
                                                      String skillCategory, int scorePercent,
                                                      int wordsLearned, int durationSeconds, long completedAtMillis) {
        if (context == null) return;
        SharedPreferences prefs = getPrefs(context);

        int currentLessons = prefs.getInt(KEY_LESSONS, 0) + 1;
        int currentPoints = currentLessons * 10;
        int currentGems = currentLessons / 5;

        int currentWords = prefs.getInt(KEY_WORDS, 0) + Math.max(1, wordsLearned);
        int currentSeconds = prefs.getInt(KEY_TOTAL_SECONDS, 0) + Math.max(10, durationSeconds);

        // Strict Date-based Streak Calculation
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
        String today = sdf.format(new Date(completedAtMillis));
        String lastDate = prefs.getString(KEY_LAST_DATE, "");
        int currentStreak = prefs.getInt(KEY_STREAK, 0);

        if (lastDate.isEmpty()) {
            currentStreak = 1;
        } else if (!lastDate.equals(today)) {
            Calendar yesterdayCal = Calendar.getInstance();
            yesterdayCal.setTimeInMillis(completedAtMillis);
            yesterdayCal.add(Calendar.DAY_OF_YEAR, -1);
            String yesterdayStr = sdf.format(yesterdayCal.getTime());

            if (lastDate.equals(yesterdayStr)) {
                currentStreak += 1;
            } else {
                currentStreak = 1;
            }
        }

        // Update skill score tracking
        updateSkillScore(prefs, skillCategory, scorePercent);

        // Add history item
        addHistoryItem(prefs, new HistoryItem(itemId, title, skillCategory, scorePercent, wordsLearned, durationSeconds, completedAtMillis));

        // Save back
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_POINTS, currentPoints);
        editor.putInt(KEY_GEMS, currentGems);
        editor.putInt(KEY_STREAK, currentStreak);
        editor.putInt(KEY_WORDS, currentWords);
        editor.putInt(KEY_LESSONS, currentLessons);
        editor.putInt(KEY_TOTAL_SECONDS, currentSeconds);
        editor.putString(KEY_LAST_DATE, today);
        editor.apply();
    }

    public static int getPoints(Context context) {
        if (context == null) return 0;
        int lessons = getLessonsCompleted(context);
        return lessons * 10;
    }

    public static int getGems(Context context) {
        if (context == null) return 0;
        int lessons = getLessonsCompleted(context);
        return lessons / 5;
    }

    public static int getStreak(Context context) {
        if (context == null) return 0;
        int lessons = getLessonsCompleted(context);
        if (lessons == 0) return 0;
        return getPrefs(context).getInt(KEY_STREAK, 0);
    }

    public static int getWords(Context context) {
        if (context == null) return 0;
        return getPrefs(context).getInt(KEY_WORDS, 0);
    }

    public static int getLessonsCompleted(Context context) {
        if (context == null) return 0;
        return getPrefs(context).getInt(KEY_LESSONS, 0);
    }

    public static String getLearningTimeString(Context context) {
        if (context == null) return "0m 0s";
        int totalSeconds = getPrefs(context).getInt(KEY_TOTAL_SECONDS, 0);
        if (totalSeconds <= 0) return "0m 0s";
        int mins = totalSeconds / 60;
        int secs = totalSeconds % 60;
        return mins + "m " + secs + "s";
    }

    public static String getRank(Context context) {
        int points = getPoints(context);
        if (points == 0) return "--";
        if (points >= 500) return "Top 1%";
        if (points >= 200) return "Top 5%";
        if (points >= 100) return "Top 10%";
        if (points >= 50) return "Top 25%";
        return "Top 50%";
    }

    public static int getSkillScore(Context context, String skillName) {
        if (context == null || skillName == null || skillName.isEmpty()) return -1;
        SharedPreferences prefs = getPrefs(context);
        String jsonStr = prefs.getString(KEY_SKILL_SCORES_JSON, "{}");
        try {
            JSONObject obj = new JSONObject(jsonStr);
            if (obj.has(skillName)) {
                return Math.max(0, Math.min(100, obj.getInt(skillName)));
            }
        } catch (JSONException ignored) {}
        return -1; // -1 means unmeasured / inactive ("--")
    }

    private static void updateSkillScore(SharedPreferences prefs, String skillCategory, int scorePercent) {
        if (skillCategory == null || skillCategory.trim().isEmpty()) return;
        String jsonStr = prefs.getString(KEY_SKILL_SCORES_JSON, "{}");
        try {
            JSONObject obj = new JSONObject(jsonStr);
            int existingSum = obj.optInt(skillCategory + "_sum", 0);
            int existingCount = obj.optInt(skillCategory + "_count", 0);
            existingSum += Math.max(0, Math.min(100, scorePercent));
            existingCount += 1;
            int avg = existingSum / existingCount;
            obj.put(skillCategory, avg);
            obj.put(skillCategory + "_sum", existingSum);
            obj.put(skillCategory + "_count", existingCount);
            prefs.edit().putString(KEY_SKILL_SCORES_JSON, obj.toString()).apply();
        } catch (JSONException ignored) {}
    }

    public static List<HistoryItem> getLessonHistory(Context context) {
        List<HistoryItem> list = new ArrayList<>();
        if (context == null) return list;
        SharedPreferences prefs = getPrefs(context);
        String jsonStr = prefs.getString(KEY_HISTORY_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(jsonStr);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                list.add(new HistoryItem(
                        o.optString("itemId"),
                        o.optString("title"),
                        o.optString("skillCategory"),
                        o.optInt("scorePercent"),
                        o.optInt("wordsLearned"),
                        o.optInt("durationSeconds"),
                        o.optLong("timestamp")
                ));
            }
        } catch (JSONException ignored) {}
        return list;
    }

    private static void addHistoryItem(SharedPreferences prefs, HistoryItem item) {
        List<HistoryItem> list = new ArrayList<>();
        String jsonStr = prefs.getString(KEY_HISTORY_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(jsonStr);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                list.add(new HistoryItem(
                        o.optString("itemId"),
                        o.optString("title"),
                        o.optString("skillCategory"),
                        o.optInt("scorePercent"),
                        o.optInt("wordsLearned"),
                        o.optInt("durationSeconds"),
                        o.optLong("timestamp")
                ));
            }
        } catch (JSONException ignored) {}

        list.add(0, item); // newest first

        try {
            JSONArray newArr = new JSONArray();
            for (HistoryItem h : list) {
                JSONObject o = new JSONObject();
                o.put("itemId", h.itemId);
                o.put("title", h.title);
                o.put("skillCategory", h.skillCategory);
                o.put("scorePercent", h.scorePercent);
                o.put("wordsLearned", h.wordsLearned);
                o.put("durationSeconds", h.durationSeconds);
                o.put("timestamp", h.timestamp);
                newArr.put(o);
            }
            prefs.edit().putString(KEY_HISTORY_JSON, newArr.toString()).apply();
        } catch (JSONException ignored) {}
    }
}

// Updated for SpeakMate modular release
