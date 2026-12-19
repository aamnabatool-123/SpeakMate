package com.example.speakmate.repository;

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
 * Repository for managing saved Speak Freely recordings using SharedPreferences persistence.
 */
public class RecordingsRepository {

    private static final String PREF_NAME = "speakmate_recordings_prefs";
    private static final String KEY_RECORDINGS_JSON = "key_recordings_json";

    public static class RecordingItem {
        public String id;
        public String prompt;
        public String transcript;
        public String dateTimeStr;
        public int durationSeconds;
        public int overallScore;
        public long timestamp;

        public RecordingItem(String id, String prompt, String transcript, String dateTimeStr, int durationSeconds, int overallScore, long timestamp) {
            this.id = id;
            this.prompt = prompt;
            this.transcript = transcript;
            this.dateTimeStr = dateTimeStr;
            this.durationSeconds = durationSeconds;
            this.overallScore = overallScore;
            this.timestamp = timestamp;
        }
    }

    public static synchronized void saveRecording(Context context, String prompt, String transcript, int durationSeconds, int overallScore) {
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        List<RecordingItem> list = getAllRecordings(context);

        long now = System.currentTimeMillis();
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
        String dateStr = sdf.format(new Date(now));
        String id = "REC-" + now;

        RecordingItem newItem = new RecordingItem(id, prompt, transcript, dateStr, durationSeconds, overallScore, now);
        list.add(0, newItem); // newest first

        saveListToPrefs(prefs, list);
    }

    public static synchronized List<RecordingItem> getAllRecordings(Context context) {
        List<RecordingItem> list = new ArrayList<>();
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_RECORDINGS_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                list.add(new RecordingItem(
                        o.optString("id"),
                        o.optString("prompt"),
                        o.optString("transcript"),
                        o.optString("dateTimeStr"),
                        o.optInt("durationSeconds"),
                        o.optInt("overallScore"),
                        o.optLong("timestamp")
                ));
            }
        } catch (JSONException ignored) {}
        return list;
    }

    public static synchronized void deleteRecording(Context context, String id) {
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        List<RecordingItem> list = getAllRecordings(context);
        list.removeIf(item -> item.id.equals(id));
        saveListToPrefs(prefs, list);
    }

    private static void saveListToPrefs(SharedPreferences prefs, List<RecordingItem> list) {
        try {
            JSONArray arr = new JSONArray();
            for (RecordingItem item : list) {
                JSONObject o = new JSONObject();
                o.put("id", item.id);
                o.put("prompt", item.prompt);
                o.put("transcript", item.transcript);
                o.put("dateTimeStr", item.dateTimeStr);
                o.put("durationSeconds", item.durationSeconds);
                o.put("overallScore", item.overallScore);
                o.put("timestamp", item.timestamp);
                arr.put(o);
            }
            prefs.edit().putString(KEY_RECORDINGS_JSON, arr.toString()).apply();
        } catch (JSONException ignored) {}
    }
}

// Updated for SpeakMate modular release
