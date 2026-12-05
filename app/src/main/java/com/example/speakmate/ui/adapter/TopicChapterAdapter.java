package com.example.speakmate.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.databinding.ItemTopicChapterBinding;
import com.example.speakmate.repository.TopicDataRepository;

import java.util.List;

public class TopicChapterAdapter extends RecyclerView.Adapter<TopicChapterAdapter.ViewHolder> {

    public interface OnChapterClickListener {
        void onChapterClick(TopicDataRepository.TopicChapter chapter);
    }

    private final List<TopicDataRepository.TopicChapter> chapters;
    private final OnChapterClickListener listener;

    public TopicChapterAdapter(List<TopicDataRepository.TopicChapter> chapters, OnChapterClickListener listener) {
        this.chapters = chapters;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTopicChapterBinding binding = ItemTopicChapterBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TopicDataRepository.TopicChapter ch = chapters.get(position);
        holder.binding.tvChapterTitle.setText(ch.getTitle());
        holder.binding.tvDescription.setText(ch.getDescription());
        holder.binding.tvLessonsText.setText(ch.getLessonsText());

        holder.itemView.setOnClickListener(v -> listener.onChapterClick(ch));
    }

    @Override
    public int getItemCount() {
        return chapters.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemTopicChapterBinding binding;

        public ViewHolder(ItemTopicChapterBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
