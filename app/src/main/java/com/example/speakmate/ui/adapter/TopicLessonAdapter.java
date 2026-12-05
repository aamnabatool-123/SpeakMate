package com.example.speakmate.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ItemTopicLessonBinding;
import com.example.speakmate.repository.TopicDataRepository;

import java.util.List;

public class TopicLessonAdapter extends RecyclerView.Adapter<TopicLessonAdapter.ViewHolder> {

    public interface OnTopicLessonClickListener {
        void onLessonCLick(TopicDataRepository.TopicLesson lesson);
    }

    private final List<TopicDataRepository.TopicLesson> lessons;
    private final OnTopicLessonClickListener listener;

    public TopicLessonAdapter(List<TopicDataRepository.TopicLesson> lessons, OnTopicLessonClickListener listener) {
        this.lessons = lessons;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTopicLessonBinding binding = ItemTopicLessonBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TopicDataRepository.TopicLesson lesson = lessons.get(position);
        holder.binding.tvLessonTitle.setText(lesson.getLessonNumber() + ". " + lesson.getTitle());
        holder.binding.tvDifficulty.setText(lesson.getDifficulty());

        if ("DIFFICULT".equalsIgnoreCase(lesson.getDifficulty())) {
            holder.binding.tvDifficulty.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.discover_orange_btn, null));
        } else if ("MEDIUM".equalsIgnoreCase(lesson.getDifficulty())) {
            holder.binding.tvDifficulty.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.score_cyan, null));
        } else {
            holder.binding.tvDifficulty.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.discover_green_accent, null));
        }

        holder.itemView.setOnClickListener(v -> listener.onLessonCLick(lesson));
    }

    @Override
    public int getItemCount() {
        return lessons.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemTopicLessonBinding binding;

        public ViewHolder(ItemTopicLessonBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
