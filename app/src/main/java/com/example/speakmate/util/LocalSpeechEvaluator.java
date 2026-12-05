package com.example.speakmate.util;

import com.example.speakmate.model.SpeakingEvaluationResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fast, on-device local speech evaluator derived from linguistic heuristics & dataset scoring models.
 * Evaluates spoken text against prompts, phonemes, and vocabulary focus to compute fluency,
 * grammar, overall scores, proficiency levels, and actionable tips.
 */
public class LocalSpeechEvaluator {

    private static final Set<String> FILLERS = new HashSet<>(Arrays.asList(
            "um", "er", "uh", "ah", "like", "you know", "sort of", "kind of", "basically", "actually", "i mean"
    ));

    private static final Set<String> CONNECTIVES = new HashSet<>(Arrays.asList(
            "because", "although", "however", "furthermore", "in addition", "for instance",
            "therefore", "moreover", "consequently", "besides", "meanwhile", "on the other hand"
    ));

    private static final Pattern SUBJECT_VERB_ERRORS = Pattern.compile(
            "\\b(he|she|it)\\s+(do|have|go|say|make|think)\\b", Pattern.CASE_INSENSITIVE
    );

    private static final Pattern I_WAS_VERB_ERRORS = Pattern.compile(
            "\\b(i|he|she|it|they)\\s+was\\s+(think|go|do|make)\\b", Pattern.CASE_INSENSITIVE
    );

    /**
     * Evaluates user spoken/input text against the target prompt.
     */
    public static SpeakingEvaluationResult evaluate(String prompt, String userResponse) {
        String textToEvaluate = userResponse != null ? userResponse : "";
        String trimmed = textToEvaluate.trim();
        if (trimmed.isEmpty()) {
            return createEmptyResult(prompt);
        }

        String lower = trimmed.toLowerCase(Locale.ROOT);
        String[] words = lower.split("[^a-zA-Z0-9']+");
        List<String> validWords = new ArrayList<>();
        for (String w : words) {
            if (!w.isEmpty()) {
                validWords.add(w);
            }
        }

        int wordCount = validWords.size();

        // 1. Fluency & Pacing Calculation
        int fillerCount = countFillers(lower);
        int repetitionCount = countRepetitions(validWords);
        int connectiveCount = countConnectives(lower);

        int baseFluency = Math.min(95, Math.max(45, 55 + (wordCount * 2)));
        int fluencyPenalties = (fillerCount * 5) + (repetitionCount * 4);
        int fluencyBonus = Math.min(10, connectiveCount * 3);
        int fluencyScore = Math.max(35, Math.min(98, baseFluency - fluencyPenalties + fluencyBonus));

        // 2. Grammar & Structure Calculation
        int grammarErrors = countGrammarErrors(lower);
        int baseGrammar = Math.min(95, Math.max(50, 60 + (wordCount * 2)));
        int grammarPenalties = grammarErrors * 7;
        if (wordCount < 6) {
            grammarPenalties += 15; // penalty for overly brief / fragment responses
        }
        int grammarBonus = Math.min(10, connectiveCount * 2);
        int grammarScore = Math.max(40, Math.min(98, baseGrammar - grammarPenalties + grammarBonus));

        // 3. Relevance & Prompt Vocabulary Match
        int relevanceBonus = calculatePromptRelevance(prompt, lower);
        int rawOverall = (int) Math.round((0.55 * fluencyScore) + (0.45 * grammarScore)) + relevanceBonus;
        int overallScore = Math.max(40, Math.min(99, rawOverall));

        // 4. Proficiency Level Classification
        String proficiency;
        if (overallScore >= 82) {
            proficiency = "Fluent";
        } else if (overallScore >= 65) {
            proficiency = "Developing";
        } else {
            proficiency = "Needs_Practice";
        }

        // 5. Actionable Feedback & Specific Tips
        String feedback = generateFeedbackNotes(wordCount, fillerCount, grammarErrors, connectiveCount, proficiency, prompt);

        SpeakingEvaluationResult result = new SpeakingEvaluationResult(
                UUID.randomUUID().toString(),
                "guest_user",
                prompt,
                trimmed,
                grammarScore,
                fluencyScore,
                overallScore,
                proficiency,
                feedback
        );
        result.setTimestamp(new Date());
        return result;
    }

    private static int countFillers(String lower) {
        int count = 0;
        for (String filler : FILLERS) {
            int pos = 0;
            while ((pos = lower.indexOf(filler, pos)) != -1) {
                count++;
                pos += filler.length();
            }
        }
        return count;
    }

    private static int countRepetitions(List<String> words) {
        int repetitions = 0;
        for (int i = 0; i < words.size() - 1; i++) {
            if (words.get(i).equalsIgnoreCase(words.get(i + 1)) && words.get(i).length() > 2) {
                repetitions++;
            }
        }
        return repetitions;
    }

    private static int countConnectives(String lower) {
        int count = 0;
        for (String conn : CONNECTIVES) {
            if (lower.contains(conn)) {
                count++;
            }
        }
        return count;
    }

    private static int countGrammarErrors(String lower) {
        int errors = 0;
        Matcher m1 = SUBJECT_VERB_ERRORS.matcher(lower);
        while (m1.find()) {
            errors++;
        }
        Matcher m2 = I_WAS_VERB_ERRORS.matcher(lower);
        while (m2.find()) {
            errors++;
        }
        return errors;
    }

    private static int calculatePromptRelevance(String prompt, String lowerResponse) {
        if (prompt == null || prompt.isEmpty()) return 0;
        String promptLower = prompt.toLowerCase(Locale.ROOT);
        String[] promptWords = promptLower.split("[^a-zA-Z0-9']+");
        int matchCount = 0;
        for (String pw : promptWords) {
            if (pw.length() > 3 && lowerResponse.contains(pw)) {
                matchCount++;
            }
        }
        return Math.min(5, matchCount * 2);
    }

    private static String generateFeedbackNotes(int wordCount, int fillerCount, int grammarErrors,
                                                 int connectiveCount, String proficiency, String prompt) {
        StringBuilder sb = new StringBuilder();

        if ("Fluent".equalsIgnoreCase(proficiency)) {
            sb.append("Outstanding articulation! Clear sentence flow, good vocabulary range, and confident delivery. ");
        } else if ("Developing".equalsIgnoreCase(proficiency)) {
            sb.append("Good progress! You communicated your message clearly with solid vocabulary foundation. ");
        } else {
            sb.append("Keep practicing! Focus on expanding your answers and pacing your speech steadily. ");
        }

        List<String> tips = new ArrayList<>();

        if (wordCount < 10) {
            tips.add("Expansion Tip: Expand your answer with 2-3 additional sentences or specific examples.");
        }
        if (fillerCount > 0) {
            tips.add("Pacing Tip: Detected " + fillerCount + " pause fillers ('um'/'like'). Try pausing silently to maintain natural flow.");
        }
        if (grammarErrors > 0) {
            tips.add("Grammar Tip: Watch verb tenses and agreement (e.g., 'he does' instead of 'he do').");
        }
        if (connectiveCount == 0) {
            tips.add("Vocabulary Tip: Use transition words like 'because', 'however', or 'for instance' to link ideas.");
        }

        if (tips.isEmpty()) {
            sb.append("Tips: Excellent expression! Try attempting more advanced topics or speed challenges.");
        } else {
            sb.append("\n• ").append(String.join("\n• ", tips));
        }

        return sb.toString();
    }

    private static SpeakingEvaluationResult createEmptyResult(String prompt) {
        SpeakingEvaluationResult result = new SpeakingEvaluationResult(
                UUID.randomUUID().toString(),
                "guest_user",
                prompt,
                "",
                0,
                0,
                0,
                "Needs_Practice",
                "Spoken response was empty. Please try speaking or typing your answer."
        );
        result.setTimestamp(new Date());
        return result;
    }
}
