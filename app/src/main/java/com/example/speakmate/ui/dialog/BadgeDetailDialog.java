package com.example.speakmate.ui.dialog;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.speakmate.databinding.DialogBadgeDetailBinding;

/**
 * Dialog showing badge details, unlock condition, and progress.
 */
public class BadgeDetailDialog extends DialogFragment {

    private static final String ARG_TITLE = "arg_title";
    private static final String ARG_CONDITION = "arg_condition";
    private static final String ARG_PROGRESS = "arg_progress";

    public static BadgeDetailDialog newInstance(String title, String condition, int progress) {
        BadgeDetailDialog dialog = new BadgeDetailDialog();
        Bundle args = new Bundle();
        args.putString(ARG_TITLE, title);
        args.putString(ARG_CONDITION, condition);
        args.putInt(ARG_PROGRESS, progress);
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        DialogBadgeDetailBinding binding = DialogBadgeDetailBinding.inflate(LayoutInflater.from(getContext()));

        String title = "Badge";
        String condition = "Unlock condition";
        int progress = 100;

        if (getArguments() != null) {
            title = getArguments().getString(ARG_TITLE, title);
            condition = getArguments().getString(ARG_CONDITION, condition);
            progress = getArguments().getInt(ARG_PROGRESS, progress);
        }

        binding.tvBadgeName.setText(title);
        binding.tvUnlockCondition.setText(condition);
        binding.progressBarBadge.setProgress(progress);

        binding.btnClose.setOnClickListener(v -> dismiss());

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setView(binding.getRoot());
        return builder.create();
    }
}

// Integrated for SpeakMate release v1.0
