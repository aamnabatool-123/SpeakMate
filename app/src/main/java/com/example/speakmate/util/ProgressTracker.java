package com.example.speakmate.util;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Central Progress Tracker backed by SharedPreferences that persists user points, streak,
 * gems, rank, skill proficiency breakdown, activity stats, and lesson history.
 */
public class ProgressTracker {

    private static final String PREF_NAME = "speakmate_progress_tracker";
    private static final String KEY_POINTS = "tracker_points";
    private static final String KEY_GEMS = "tracker_gems";
    private static final String KEY_STREAK = "tracker_streak";
    private static final String KEY_WORDS = "tracker_words";
    private static final String KEY_LESSONS = "tracker_lessons";
    private static final String KEY_TOTAL_SECONDS = "tracker_total_seconds";
    private static final String KEY_LAST_DATE = "tracker_last_date";
    private static final String KEY_HISTORY_JSON = "tracker_history_json";
    private static final String KEY_SKILL_SCORES_JSON = "tracker_skill_scores_json";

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
    }

    public static synchronized void recordCompletion(Context context, String itemId, String title,
                                                   String skillCategory, int scorePercent,
                                                   int wordsLearned, int durationSeconds, long completedAtMillis) {
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        int currentPoints = prefs.getInt(KEY_POINTS, 0);
        int currentGems = prefs.getInt(KEY_GEMS, 0);
        int currentStreak = prefs.getInt(KEY_STREAK, 0);
        int currentWords = prefs.getInt(KEY_WORDS, 0);
        int currentLessons = prefs.getInt(KEY_LESSONS, 0);
        int currentSeconds = prefs.getInt(KEY_TOTAL_SECONDS, 0);

        int earnedPoints = Math.max(10, scorePercent / 2);
        currentPoints += earnedPoints;
        currentWords += Math.max(1, wordsLearned);
        currentLessons += 1;
        currentSeconds += Math.max(10, durationSeconds);

        if (currentLessons % 5 == 0) {
            currentGems += 1;
        }

        // Streak logic
        String today = new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(new Date(completedAtMillis));
        String lastDate = prefs.getString(KEY_LAST_DATE, "");
        if (lastDate.isEmpty()) {
            currentStreak = 1;
        } else if (!lastDate.equals(today)) {
            // Check if consecutive day
            currentStreak += 1;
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
        return context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt(KEY_POINTS, 0);
    }

    public static int getGems(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt(KEY_GEMS, 0);
    }

    public static int getStreak(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt(KEY_STREAK, 0);
    }

    public static int getWords(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt(KEY_WORDS, 0);
    }

    public static int getLessonsCompleted(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt(KEY_LESSONS, 0);
    }

    public static String getLearningTimeString(Context context) {
        int totalSeconds = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt(KEY_TOTAL_SECONDS, 0);
        int mins = totalSeconds / 60;
        int secs = totalSeconds % 60;
        return mins + "m " + secs + "s";
    }

    public static String getRank(Context context) {
        int points = getPoints(context);
        if (points >= 1000) return "#1";
        if (points >= 500) return "#10";
        if (points >= 200) return "#50";
        if (points >= 50) return "#500";
        if (points > 0) return "#1200";
        return "10000+";
    }

    public static int getSkillScore(Context context, String skillName) {
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String jsonStr = prefs.getString(KEY_SKILL_SCORES_JSON, "{}");
        try {
            JSONObject obj = new JSONObject(jsonStr);
            if (obj.has(skillName)) {
                return obj.getInt(skillName);
            }
        } catch (JSONException ignored) {}
        return -1; // -1 means unmeasured / locked ("--")
    }

    private static void updateSkillScore(SharedPreferences prefs, String skillCategory, int scorePercent) {
        if (skillCategory == null || skillCategory.isEmpty()) return;
        String jsonStr = prefs.getString(KEY_SKILL_SCORES_JSON, "{}");
        try {
            JSONObject obj = new JSONObject(jsonStr);
            int existingSum = obj.has(skillCategory + "_sum") ? obj.getInt(skillCategory + "_sum") : 0;
            int existingCount = obj.has(skillCategory + "_count") ? obj.getInt(skillCategory + "_count") : 0;
            existingSum += scorePercent;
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
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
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
