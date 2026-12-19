package com.example.speakmate.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.databinding.ItemStudySetBinding;
import com.example.speakmate.model.StudySet;

import java.util.List;

public class StudySetAdapter extends RecyclerView.Adapter<StudySetAdapter.StudySetViewHolder> {

    public interface OnStudySetClickListener {
        void onSetClick(StudySet set);
    }

    private final List<StudySet> studySets;
    private final OnStudySetClickListener listener;

    public StudySetAdapter(List<StudySet> studySets, OnStudySetClickListener listener) {
        this.studySets = studySets;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StudySetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStudySetBinding binding = ItemStudySetBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new StudySetViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StudySetViewHolder holder, int position) {
        holder.bind(studySets.get(position));
    }

    @Override
    public int getItemCount() {
        return studySets != null ? studySets.size() : 0;
    }

    class StudySetViewHolder extends RecyclerView.ViewHolder {
        private final ItemStudySetBinding binding;

        StudySetViewHolder(ItemStudySetBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(StudySet set) {
            binding.tvSetEmoji.setText(set.getEmoji());
            binding.tvSetTitle.setText(set.getTitle());
            binding.tvSetLevel.setText(set.getLevelBadge());
            binding.tvSetDescription.setText(set.getDescription());
            binding.tvSetMeta.setText("🎴 " + set.getCardCount() + " Cards  •  ⏱️ " + set.getEstimatedMinutes() + " mins");

            binding.btnExploreSet.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSetClick(set);
                }
            });

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSetClick(set);
                }
            });
        }
    }
}

// Updated for SpeakMate modular release
