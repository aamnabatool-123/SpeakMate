package com.example.speakmate.ui.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.speakmate.databinding.DialogEditProfileBinding;
import com.example.speakmate.model.UserSession;

/**
 * Dialog to edit user name and email.
 */
public class EditProfileDialog extends DialogFragment {

    public interface OnProfileUpdatedListener {
        void onProfileUpdated();
    }

    private OnProfileUpdatedListener listener;

    public void setOnProfileUpdatedListener(OnProfileUpdatedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        DialogEditProfileBinding binding = DialogEditProfileBinding.inflate(LayoutInflater.from(getContext()));
        UserSession session = new UserSession(requireContext());

        binding.etName.setText(session.getUserName());
        binding.etEmail.setText(session.getUserEmail());

        binding.btnCancel.setOnClickListener(v -> dismiss());

        binding.btnSave.setOnClickListener(v -> {
            String newName = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
            String newEmail = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";

            if (!newName.isEmpty()) {
                session.setUserName(newName);
            }
            if (!newEmail.isEmpty()) {
                session.setUserEmail(newEmail);
            }
            session.setGuest(false);
            session.save();

            if (listener != null) {
                listener.onProfileUpdated();
            }
            dismiss();
        });

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setView(binding.getRoot());
        return builder.create();
    }
}

// Integrated for SpeakMate release v1.0
