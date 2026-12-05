package com.example.speakmate.util;

import android.content.Context;

import com.example.speakmate.model.DatasetItem;
import com.example.speakmate.model.SpeakingEvaluationResult;

import java.util.List;

/**
 * Evaluates speech responses or lesson submissions using dataset/speakmate_dataset.csv records.
 */
public class DatasetEvaluator {

    public static SpeakingEvaluationResult evaluate(Context context, String prompt, String userResponse) {
        List<DatasetItem> items = DatasetLoader.loadDataset(context);

        DatasetItem bestMatch = null;
        int maxWordOverlap = -1;

        String query = (prompt + " " + userResponse).toLowerCase();

        for (DatasetItem item : items) {
            int overlap = 0;
            String itemText = (item.getPrompt() + " " + item.getUserResponse()).toLowerCase();
            for (String word : query.split("\\s+")) {
                if (word.length() > 3 && itemText.contains(word)) {
                    overlap++;
                }
            }
            if (overlap > maxWordOverlap) {
                maxWordOverlap = overlap;
                bestMatch = item;
            }
        }

        if (bestMatch != null && maxWordOverlap > 0) {
            int score = (int) Math.round(bestMatch.getOverallScore());
            int grammar = (int) Math.round(bestMatch.getGrammarScore());
            int fluency = (int) Math.round(bestMatch.getFluencyScore());
            return new SpeakingEvaluationResult(
                    bestMatch.getId(),
                    "user_local",
                    prompt,
                    userResponse,
                    grammar,
                    fluency,
                    score,
                    bestMatch.getProficiencyLabel(),
                    bestMatch.getFeedbackSummary()
            );
        }

        // Fallback calculation based on response length and basic quality
        int wordCount = userResponse != null ? userResponse.trim().split("\\s+").length : 0;
        int score = Math.min(95, Math.max(50, wordCount * 4 + 40));
        String label = score >= 85 ? "Fluent" : (score >= 70 ? "Developing" : "Needs_Practice");
        String feedback = wordCount > 5 ? "Good effort! Clear communication structure." : "Try speaking in longer sentences with more descriptive vocabulary.";

        return new SpeakingEvaluationResult(
                "SM-CUSTOM",
                "user_local",
                prompt,
                userResponse,
                score,
                score,
                score,
                label,
                feedback
        );
    }
}
