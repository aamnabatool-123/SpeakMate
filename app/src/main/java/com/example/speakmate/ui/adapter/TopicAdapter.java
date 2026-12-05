package com.example.speakmate.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.databinding.ItemTopicCategoryCardBinding;
import com.example.speakmate.repository.TopicDataRepository;

import java.util.List;

public class TopicAdapter extends RecyclerView.Adapter<TopicAdapter.ViewHolder> {

    public interface OnTopicClickListener {
        void onTopicClick(TopicDataRepository.TopicCategory category);
    }

    private final List<TopicDataRepository.TopicCategory> categories;
    private final OnTopicClickListener listener;

    public TopicAdapter(List<TopicDataRepository.TopicCategory> categories, OnTopicClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTopicCategoryCardBinding binding = ItemTopicCategoryCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TopicDataRepository.TopicCategory cat = categories.get(position);
        holder.binding.tvCategoryTitle.setText(cat.getTitle());
        holder.binding.tvLessonsCount.setText(cat.getLessonsText());

        if (cat.isNewBadge()) {
            holder.binding.tvNewBadge.setVisibility(View.VISIBLE);
        } else {
            holder.binding.tvNewBadge.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> listener.onTopicClick(cat));
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemTopicCategoryCardBinding binding;

        public ViewHolder(ItemTopicCategoryCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
