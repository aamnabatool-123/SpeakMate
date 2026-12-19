package com.example.speakmate.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.databinding.ItemSpeakingCoachBinding;
import com.example.speakmate.model.SpeakingCoach;

import java.util.List;

public class CoachAdapter extends RecyclerView.Adapter<CoachAdapter.CoachViewHolder> {

    public interface OnCoachClickListener {
        void onCoachClick(SpeakingCoach coach);
    }

    private final List<SpeakingCoach> coaches;
    private final OnCoachClickListener listener;

    public CoachAdapter(List<SpeakingCoach> coaches, OnCoachClickListener listener) {
        this.coaches = coaches;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CoachViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSpeakingCoachBinding binding = ItemSpeakingCoachBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CoachViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CoachViewHolder holder, int position) {
        holder.bind(coaches.get(position));
    }

    @Override
    public int getItemCount() {
        return coaches != null ? coaches.size() : 0;
    }

    class CoachViewHolder extends RecyclerView.ViewHolder {
        private final ItemSpeakingCoachBinding binding;

        CoachViewHolder(ItemSpeakingCoachBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(SpeakingCoach coach) {
            binding.tvCoachEmoji.setText(coach.getEmojiIcon());
            binding.tvCoachName.setText(coach.getName());
            binding.tvCoachRole.setText(coach.getRoleTitle());
            binding.tvCoachLevel.setText(coach.getDifficultyLevel());
            binding.tvCoachDescription.setText(coach.getDescription());

            binding.btnStartCoachSession.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCoachClick(coach);
                }
            });

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCoachClick(coach);
                }
            });
        }
    }
}

// Updated for SpeakMate modular release
