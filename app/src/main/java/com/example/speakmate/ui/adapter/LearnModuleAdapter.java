package com.example.speakmate.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.databinding.ItemLearnModuleBinding;
import com.example.speakmate.model.LearnModule;

import java.util.List;

public class LearnModuleAdapter extends RecyclerView.Adapter<LearnModuleAdapter.LearnViewHolder> {

    public interface OnLearnClickListener {
        void onModuleClick(LearnModule module);
    }

    private final List<LearnModule> modules;
    private final OnLearnClickListener listener;

    public LearnModuleAdapter(List<LearnModule> modules, OnLearnClickListener listener) {
        this.modules = modules;
        this.listener = listener;
    }

    @NonNull
    @Override
    public LearnViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLearnModuleBinding binding = ItemLearnModuleBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LearnViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LearnViewHolder holder, int position) {
        holder.bind(modules.get(position));
    }

    @Override
    public int getItemCount() {
        return modules != null ? modules.size() : 0;
    }

    class LearnViewHolder extends RecyclerView.ViewHolder {
        private final ItemLearnModuleBinding binding;

        LearnViewHolder(ItemLearnModuleBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(LearnModule module) {
            binding.tvCategoryBadge.setText(module.getCategory().toUpperCase());
            binding.tvDuration.setText("⏱️ " + module.getDurationMinutes() + " mins");
            binding.tvLessonTitle.setText(module.getEmoji() + " " + module.getLessonTitle());
            binding.tvLessonDescription.setText(module.getDescription());

            binding.btnStartLesson.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onModuleClick(module);
                }
            });

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onModuleClick(module);
                }
            });
        }
    }
}

// Updated for SpeakMate modular release
