package com.example.speakmate.util;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.util.Log;

import com.example.speakmate.model.DatasetItem;
import com.example.speakmate.model.SpeakingEvaluationResult;

import org.json.JSONArray;
import org.json.JSONObject;
import org.tensorflow.lite.Interpreter;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * On-device TensorFlow Lite speech evaluation engine.
 * Loads speakmate_model.tflite and speakmate_model_meta.json from assets to execute
 * model inference predicting grammar_score, fluency_score, overall_score, proficiency_label,
 * and error_tag.
 *
 * Includes safe fallback logic to dataset/rule-based evaluation if model files are absent,
 * input is empty/unseen, or inference encounters any error.
 */
public class TfliteSpeechEvaluator {

    private static final String TAG = "TfliteSpeechEvaluator";

    private static Interpreter tfliteInterpreter = null;
    private static List<String> vocabulary = new ArrayList<>();
    private static List<String> fillersList = new ArrayList<>();
    private static List<String> connectivesList = new ArrayList<>();
    private static List<String> proficiencyLabels = new ArrayList<>();
    private static List<String> errorTags = new ArrayList<>();
    private static boolean isInitialized = false;

    public static synchronized boolean initialize(Context context) {
        if (isInitialized) return tfliteInterpreter != null;

        try {
            // Load Metadata
            String metaJson = loadAssetString(context, "speakmate_model_meta.json");
            if (metaJson != null && !metaJson.isEmpty()) {
                JSONObject obj = new JSONObject(metaJson);
                vocabulary = jsonArrayToList(obj.optJSONArray("vocabulary"));
                fillersList = jsonArrayToList(obj.optJSONArray("fillers"));
                connectivesList = jsonArrayToList(obj.optJSONArray("connectives"));
                proficiencyLabels = jsonArrayToList(obj.optJSONArray("proficiency_labels"));
                errorTags = jsonArrayToList(obj.optJSONArray("error_tags"));
            }

            // Load TFLite Model
            MappedByteBuffer buffer = loadModelFile(context, "speakmate_model.tflite");
            if (buffer != null) {
                Interpreter.Options options = new Interpreter.Options();
                options.setNumThreads(2);
                tfliteInterpreter = new Interpreter(buffer, options);
                Log.i(TAG, "TFLite model loaded successfully.");
            } else {
                Log.w(TAG, "speakmate_model.tflite not found in assets. Will use dataset fallback evaluation.");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error initializing TFLite Speech Evaluator", e);
            tfliteInterpreter = null;
        }

        isInitialized = true;
        return tfliteInterpreter != null;
    }

    public static SpeakingEvaluationResult evaluate(Context context, String prompt, String userResponse) {
        if (context != null && !isInitialized) {
            initialize(context);
        }

        String safePrompt = prompt != null ? prompt.trim() : "";
        String safeResponse = userResponse != null ? userResponse.trim() : "";

        if (safeResponse.isEmpty()) {
            return createEmptyResponseResult(safePrompt);
        }

        // Attempt TFLite Model Inference if initialized
        if (tfliteInterpreter != null) {
            try {
                float[] featureVector = extractFeatures(safePrompt, safeResponse);
                float[][] inputTensor = new float[1][featureVector.length];
                inputTensor[0] = featureVector;

                float[][] grammarOut = new float[1][1];
                float[][] fluencyOut = new float[1][1];
                float[][] labelOut = new float[1][Math.max(3, proficiencyLabels.size())];
                float[][] tagOut = new float[1][Math.max(9, errorTags.size())];

                Map<Integer, Object> outputs = new HashMap<>();
                outputs.put(0, grammarOut);
                outputs.put(1, fluencyOut);
                outputs.put(2, labelOut);
                outputs.put(3, tagOut);

                tfliteInterpreter.runForMultipleInputsOutputs(new Object[]{inputTensor}, outputs);

                float rawGrammar = grammarOut[0][0];
                float rawFluency = fluencyOut[0][0];

                double grammarScore = Math.max(0.0, Math.min(100.0, rawGrammar));
                double fluencyScore = Math.max(0.0, Math.min(100.0, rawFluency));
                double overallScore = Math.round((grammarScore + fluencyScore) / 2.0);

                int labelIdx = argmax(labelOut[0]);
                String label = (labelIdx >= 0 && labelIdx < proficiencyLabels.size())
                        ? proficiencyLabels.get(labelIdx)
                        : (overallScore >= 80.0 ? "Fluent" : (overallScore >= 60.0 ? "Developing" : "Needs_Practice"));

                int tagIdx = argmax(tagOut[0]);
                String errorTag = (tagIdx >= 0 && tagIdx < errorTags.size())
                        ? errorTags.get(tagIdx)
                        : "none";

                String feedback = generateModelFeedback(overallScore, label, errorTag, safeResponse);

                SpeakingEvaluationResult result = new SpeakingEvaluationResult(
                        "TFLITE-" + System.currentTimeMillis(),
                        "user_local",
                        safePrompt,
                        safeResponse,
                        (int) Math.round(grammarScore),
                        (int) Math.round(fluencyScore),
                        (int) Math.round(overallScore),
                        label,
                        feedback
                );
                result.setTimestamp(new Date());
                return result;
            } catch (Exception e) {
                Log.e(TAG, "TFLite inference failed, falling back to dataset evaluation", e);
            }
        }

        // Safe Fallback: Dataset Match or Rule Evaluation
        return DatasetEvaluator.evaluateFallback(context, safePrompt, safeResponse);
    }

    private static float[] extractFeatures(String prompt, String response) {
        int vocabSize = !vocabulary.isEmpty() ? vocabulary.size() : 100;
        float[] features = new float[vocabSize + 8];

        String combined = (prompt + " " + response).toLowerCase(Locale.ROOT);
        String rLower = response.toLowerCase(Locale.ROOT);
        String pLower = prompt.toLowerCase(Locale.ROOT);

        // TF-IDF / Term Frequencies for top vocabulary
        if (!vocabulary.isEmpty()) {
            for (int i = 0; i < vocabulary.size(); i++) {
                String term = vocabulary.get(i).toLowerCase(Locale.ROOT);
                if (!term.isEmpty() && combined.contains(term)) {
                    features[i] = 1.0f;
                }
            }
        }

        // 8 Linguistic Features
        String[] words = rLower.split("[^a-zA-Z0-9']+");
        List<String> validWords = new ArrayList<>();
        for (String w : words) {
            if (!w.isEmpty()) validWords.add(w);
        }

        int wordCount = validWords.size();
        int charCount = rLower.length();

        List<String> fillers = !fillersList.isEmpty() ? fillersList : Arrays.asList("um", "er", "uh", "ah", "like", "you know");
        int fillerCount = 0;
        for (String f : fillers) {
            int pos = 0;
            while ((pos = rLower.indexOf(f, pos)) != -1) {
                fillerCount++;
                pos += f.length();
            }
        }

        List<String> connectives = !connectivesList.isEmpty() ? connectivesList : Arrays.asList("because", "although", "however", "furthermore", "therefore");
        int connCount = 0;
        for (String c : connectives) {
            if (rLower.contains(c)) connCount++;
        }

        int repCount = 0;
        for (int i = 0; i < validWords.size() - 1; i++) {
            if (validWords.get(i).equalsIgnoreCase(validWords.get(i + 1)) && validWords.get(i).length() > 2) {
                repCount++;
            }
        }

        float avgWordLen = 0f;
        int totalCharLen = 0;
        for (String w : validWords) totalCharLen += w.length();
        if (wordCount > 0) avgWordLen = (float) totalCharLen / wordCount;

        Set<String> promptWords = new HashSet<>();
        for (String pw : pLower.split("[^a-zA-Z0-9']+")) {
            if (pw.length() > 3) promptWords.add(pw);
        }

        int overlapCount = 0;
        for (String w : validWords) {
            if (promptWords.contains(w)) overlapCount++;
        }

        int offset = vocabSize;
        features[offset] = (float) wordCount;
        features[offset + 1] = (float) charCount;
        features[offset + 2] = (float) fillerCount;
        features[offset + 3] = (float) connCount;
        features[offset + 4] = (float) repCount;
        features[offset + 5] = avgWordLen;
        features[offset + 6] = (float) overlapCount;
        features[offset + 7] = (float) promptWords.size();

        return features;
    }

    private static int argmax(float[] logits) {
        if (logits == null || logits.length == 0) return -1;
        int maxIdx = 0;
        float maxVal = logits[0];
        for (int i = 1; i < logits.length; i++) {
            if (logits[i] > maxVal) {
                maxVal = logits[i];
                maxIdx = i;
            }
        }
        return maxIdx;
    }

    private static String generateModelFeedback(double overallScore, String label, String errorTag, String response) {
        StringBuilder sb = new StringBuilder();
        if ("Fluent".equalsIgnoreCase(label)) {
            sb.append("Fluent delivery with clear sentence flow and good vocabulary range.");
        } else if ("Developing".equalsIgnoreCase(label)) {
            sb.append("Good effort! Clear communication structure with room for minor grammar refinements.");
        } else {
            sb.append("Keep practicing! Try speaking in longer sentences with more descriptive vocabulary.");
        }

        if (!"none".equalsIgnoreCase(errorTag) && !errorTag.isEmpty()) {
            sb.append(" Primary focus area: ").append(errorTag.replace("_", " ")).append(".");
        }
        return sb.toString();
    }

    private static SpeakingEvaluationResult createEmptyResponseResult(String prompt) {
        SpeakingEvaluationResult result = new SpeakingEvaluationResult(
                "EMPTY-RESP",
                "user_local",
                prompt,
                "",
                0,
                0,
                0,
                "Needs_Practice",
                "Spoken response was empty. Please speak or type your response clearly."
        );
        result.setTimestamp(new Date());
        return result;
    }

    private static MappedByteBuffer loadModelFile(Context context, String assetFileName) {
        try {
            AssetFileDescriptor fileDescriptor = context.getAssets().openFd(assetFileName);
            FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
            FileChannel fileChannel = inputStream.getChannel();
            long startOffset = fileDescriptor.getStartOffset();
            long declaredLength = fileDescriptor.getDeclaredLength();
            return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
        } catch (Exception e) {
            Log.w(TAG, "Could not load asset file: " + assetFileName);
            return null;
        }
    }

    private static String loadAssetString(Context context, String assetFileName) {
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(context.getAssets().open(assetFileName))
            );
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            reader.close();
            return sb.toString();
        } catch (Exception e) {
            Log.w(TAG, "Could not load asset text string: " + assetFileName);
            return null;
        }
    }

    private static List<String> jsonArrayToList(JSONArray arr) {
        List<String> list = new ArrayList<>();
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                list.add(arr.optString(i, ""));
            }
        }
        return list;
    }
}

// Updated for SpeakMate modular release
