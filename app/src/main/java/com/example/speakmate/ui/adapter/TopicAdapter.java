package com.example.speakmate.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ItemTopicCategoryCardBinding;
import com.example.speakmate.repository.TopicDataRepository;

import java.util.List;

public class TopicAdapter extends RecyclerView.Adapter<TopicAdapter.ViewHolder> {

    // Sequence using grid1-8, grid19-26, grid27, grid29, grid_27, grid_29, skipping grid9-18
    private static final int[] TOPIC_IMAGES = new int[]{
            R.drawable.grid27,
            R.drawable.grid29,
            R.drawable.grid_27,
            R.drawable.grid_29,
            R.drawable.grid1,
            R.drawable.grid2,
            R.drawable.grid3,
            R.drawable.grid4,
            R.drawable.grid5,
            R.drawable.grid6,
            R.drawable.grid7,
            R.drawable.grid8,
            R.drawable.grid19,
            R.drawable.grid20,
            R.drawable.grid21,
            R.drawable.grid22,
            R.drawable.grid23jpeg,
            R.drawable.grid24,
            R.drawable.grid25,
            R.drawable.grid26
    };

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

        int imgRes = TOPIC_IMAGES[Math.abs(position % TOPIC_IMAGES.length)];
        holder.binding.imgCategoryIcon.setImageResource(imgRes);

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
