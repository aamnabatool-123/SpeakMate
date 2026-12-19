package com.example.speakmate.ui.dialog;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.speakmate.R;
import com.example.speakmate.databinding.DialogVoiceModulationBinding;
import com.example.speakmate.model.SpeakingEvaluationResult;
import com.example.speakmate.util.LocalSpeechEvaluator;
import com.example.speakmate.util.TextToSpeechHelper;
import com.google.android.material.bottomsheet.BottomSheetDialog;

/**
 * BottomSheetDialog for Voice Modulation & Pitch Coach with speed rates, pitch controls,
 * TTS sample playback, and local modulation evaluation.
 */
public class VoiceModulationDialog extends BottomSheetDialog {

    private DialogVoiceModulationBinding binding;
    private final TextToSpeechHelper ttsHelper;

    private float currentSpeechRate = 1.0f;
    private float currentPitch = 1.0f;

    public VoiceModulationDialog(@NonNull Context context, TextToSpeechHelper ttsHelper) {
        super(context);
        this.ttsHelper = ttsHelper;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DialogVoiceModulationBinding.inflate(LayoutInflater.from(getContext()));
        setContentView(binding.getRoot());

        setupListeners();
    }

    private void setupListeners() {
        binding.btnCloseModulationDialog.setOnClickListener(v -> dismiss());

        binding.btnPacingSlow.setOnClickListener(v -> setPacing(0.65f, binding.btnPacingSlow));
        binding.btnPacingNormal.setOnClickListener(v -> setPacing(1.0f, binding.btnPacingNormal));
        binding.btnPacingFast.setOnClickListener(v -> setPacing(1.2f, binding.btnPacingFast));

        binding.btnPitchLow.setOnClickListener(v -> setPitch(0.7f, binding.btnPitchLow));
        binding.btnPitchNatural.setOnClickListener(v -> setPitch(1.0f, binding.btnPitchNatural));
        binding.btnPitchHigh.setOnClickListener(v -> setPitch(1.3f, binding.btnPitchHigh));

        binding.btnListenModulatedSample.setOnClickListener(v -> playSampleText());

        binding.btnEvaluateModulation.setOnClickListener(v -> evaluateModulationSpeech());
    }

    private void setPacing(float rate, TextView selectedPill) {
        this.currentSpeechRate = rate;
        resetPacingPills();

        selectedPill.setBackgroundResource(R.drawable.bg_pill_selected);
        selectedPill.setTextColor(getContext().getColor(R.color.white));

        if (ttsHelper != null) {
            ttsHelper.speak("Set speech rate to " + (rate < 0.8f ? "slow" : rate > 1.1f ? "fast" : "normal"));
        }
    }

    private void resetPacingPills() {
        TextView[] pills = new TextView[]{binding.btnPacingSlow, binding.btnPacingNormal, binding.btnPacingFast};
        for (TextView p : pills) {
            p.setBackgroundResource(R.drawable.bg_pill_unselected);
            p.setTextColor(getContext().getColor(R.color.text_primary));
        }
    }

    private void setPitch(float pitch, TextView selectedPill) {
        this.currentPitch = pitch;
        resetPitchPills();

        selectedPill.setBackgroundResource(R.drawable.bg_pill_selected);
        selectedPill.setTextColor(getContext().getColor(R.color.white));

        if (ttsHelper != null) {
            ttsHelper.speak("Set pitch to " + (pitch < 0.8f ? "low" : pitch > 1.1f ? "high" : "natural"));
        }
    }

    private void resetPitchPills() {
        TextView[] pills = new TextView[]{binding.btnPitchLow, binding.btnPitchNatural, binding.btnPitchHigh};
        for (TextView p : pills) {
            p.setBackgroundResource(R.drawable.bg_pill_unselected);
            p.setTextColor(getContext().getColor(R.color.text_primary));
        }
    }

    private void playSampleText() {
        String samplePhrase = "Effective communication requires clear pitch, steady pacing, and confident delivery.";
        if (ttsHelper != null) {
            ttsHelper.speak("Voice setting: rate " + currentSpeechRate + "x, pitch " + currentPitch + "x. " + samplePhrase);
        }
    }

    private void evaluateModulationSpeech() {
        String input = binding.etModulationSpeech.getText() != null ?
                binding.etModulationSpeech.getText().toString().trim() : "";

        if (input.isEmpty()) {
            binding.tilModulationSpeech.setError("Please enter or record a response first");
            return;
        }
        binding.tilModulationSpeech.setError(null);

        String prompt = "Effective communication requires clear pitch, steady pacing, and confident delivery.";
        SpeakingEvaluationResult result = LocalSpeechEvaluator.evaluate(prompt, input);

        binding.layoutModulationResult.setVisibility(View.VISIBLE);
        binding.tvModulationScore.setText("Modulation Score: " + result.getFluencyScore() + "% (" + result.getProficiencyLevel() + " Flow)");
        binding.tvModulationFeedback.setText(result.getFeedbackNotes());

        if (ttsHelper != null) {
            ttsHelper.speak("Modulation Score " + result.getFluencyScore() + " percent. " + result.getProficiencyLevel());
        }
    }
}

// Integrated for SpeakMate release v1.0
