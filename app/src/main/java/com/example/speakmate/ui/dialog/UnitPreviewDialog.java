package com.example.speakmate.ui.dialog;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;

import com.example.speakmate.databinding.DialogUnitPreviewBinding;
import com.example.speakmate.util.TextToSpeechHelper;
import com.google.android.material.bottomsheet.BottomSheetDialog;

/**
 * BottomSheetDialog providing unit preview with vocabulary audio items,
 * grammar highlight rules, and "Start Now" action.
 */
public class UnitPreviewDialog extends BottomSheetDialog {

    public interface OnStartLessonListener {
        void onStartLesson(String unitTitle);
    }

    private DialogUnitPreviewBinding binding;
    private final TextToSpeechHelper ttsHelper;
    private final String unitTitle;
    private OnStartLessonListener listener;

    public UnitPreviewDialog(@NonNull Context context, TextToSpeechHelper ttsHelper, String unitTitle) {
        super(context);
        this.ttsHelper = ttsHelper;
        this.unitTitle = unitTitle != null ? unitTitle : "Unit 1: Core Speaking Foundations";
    }

    public void setOnStartLessonListener(OnStartLessonListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DialogUnitPreviewBinding.inflate(LayoutInflater.from(getContext()));
        setContentView(binding.getRoot());

        binding.tvUnitTitle.setText(unitTitle);

        binding.btnCloseUnitPreview.setOnClickListener(v -> dismiss());

        binding.btnListenVocab1.setOnClickListener(v -> {
            if (ttsHelper != null) {
                ttsHelper.speak("Articulation. Clear and distinct pronunciation of speech sounds.");
            }
        });

        binding.btnListenVocab2.setOnClickListener(v -> {
            if (ttsHelper != null) {
                ttsHelper.speak("Intonation. The rise and fall of pitch in natural spoken dialogue.");
            }
        });

        binding.btnStartUnitNow.setOnClickListener(v -> {
            dismiss();
            if (listener != null) {
                listener.onStartLesson(unitTitle);
            }
        });
    }
}

// Integrated for SpeakMate release v1.0
