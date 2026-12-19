package com.example.speakmate.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.databinding.ItemDailyTaskBinding;
import com.example.speakmate.model.DailyTask;

import java.util.List;

public class DailyTaskAdapter extends RecyclerView.Adapter<DailyTaskAdapter.TaskViewHolder> {

    public interface OnTaskClickListener {
        void onTaskClick(DailyTask task);
        void onTaskToggleCompleted(DailyTask task, boolean isChecked);
    }

    private final List<DailyTask> tasks;
    private final OnTaskClickListener listener;

    public DailyTaskAdapter(List<DailyTask> tasks, OnTaskClickListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDailyTaskBinding binding = ItemDailyTaskBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TaskViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(tasks.get(position));
    }

    @Override
    public int getItemCount() {
        return tasks != null ? tasks.size() : 0;
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private final ItemDailyTaskBinding binding;

        TaskViewHolder(ItemDailyTaskBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(DailyTask task) {
            binding.tvTaskTitle.setText(task.getTitle());
            binding.tvTaskSubtitle.setText(task.getSubtitle());
            binding.tvTaskXp.setText("+" + task.getXpReward() + " XP ⚡");

            binding.cbTaskCompleted.setOnCheckedChangeListener(null);
            binding.cbTaskCompleted.setChecked(task.isCompleted());

            binding.cbTaskCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
                task.setCompleted(isChecked);
                if (listener != null) {
                    listener.onTaskToggleCompleted(task, isChecked);
                }
            });

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTaskClick(task);
                }
            });
        }
    }
}

// Updated for SpeakMate modular release
