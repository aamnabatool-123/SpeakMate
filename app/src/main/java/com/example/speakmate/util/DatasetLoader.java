package com.example.speakmate.util;

import android.content.Context;
import android.util.Log;

import com.example.speakmate.model.DatasetItem;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility to safely load and parse speakmate_dataset.csv from assets.
 */
public class DatasetLoader {

    private static final String TAG = "DatasetLoader";
    private static List<DatasetItem> cachedItems = null;

    public static synchronized List<DatasetItem> loadDataset(Context context) {
        if (cachedItems != null) {
            return cachedItems;
        }

        List<DatasetItem> items = new ArrayList<>();
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(context.getApplicationContext().getAssets().open("speakmate_dataset.csv"))
            );

            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                String[] tokens = parseCsvLine(line);
                if (tokens.length >= 11) {
                    try {
                        String id = tokens[0].trim();
                        String topic = tokens[1].trim();
                        String level = tokens[2].trim();
                        String prompt = tokens[3].trim();
                        String userResponse = tokens[4].trim();
                        double grammar = parseDoubleSafely(tokens[5], 70.0);
                        double fluency = parseDoubleSafely(tokens[6], 70.0);
                        double overall = parseDoubleSafely(tokens[7], 70.0);
                        String label = tokens[8].trim();
                        String errorTag = tokens[9].trim();
                        String feedback = tokens[10].trim();

                        items.add(new DatasetItem(id, topic, level, prompt, userResponse,
                                grammar, fluency, overall, label, errorTag, feedback));
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing row: " + line, e);
                    }
                }
            }
            reader.close();
        } catch (Exception e) {
            Log.e(TAG, "Failed to load speakmate_dataset.csv from assets", e);
        }

        cachedItems = items;
        return cachedItems;
    }

    private static String[] parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                tokens.add(sb.toString().replaceAll("^\"|\"$", ""));
                sb = new StringBuilder();
            } else {
                sb.append(c);
            }
        }
        tokens.add(sb.toString().replaceAll("^\"|\"$", ""));
        return tokens.toArray(new String[0]);
    }

    private static double parseDoubleSafely(String val, double defaultVal) {
        try {
            return Double.parseDouble(val.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }
}
