package com.example.speakmate.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ItemStudySetCardBinding;
import com.example.speakmate.model.StudySet;
import com.example.speakmate.repository.StudySetDataRepository;

import java.util.List;

public class StudySetGridAdapter extends RecyclerView.Adapter<StudySetGridAdapter.ViewHolder> {

    public interface OnSetClickListener {
        void onSetClick(StudySet set);
        void onBookmarkToggle(StudySet set);
    }

    private final List<StudySet> sets;
    private final OnSetClickListener listener;

    public StudySetGridAdapter(List<StudySet> sets, OnSetClickListener listener) {
        this.sets = sets;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStudySetCardBinding binding = ItemStudySetCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StudySet set = sets.get(position);
        holder.binding.tvTitle.setText(set.getTitle());
        holder.binding.tvAuthor.setText(set.getAuthor());
        holder.binding.tvBadgeEmoji.setText(set.getEmoji() + " " + set.getCategory());

        String likes = set.getLikesCount() >= 1000 ? String.format("%.1fK", set.getLikesCount() / 1000.0) : String.valueOf(set.getLikesCount());
        holder.binding.tvLikesCount.setText(likes);

        boolean isBookmarked = StudySetDataRepository.getInstance().isBookmarked(set.getId());
        holder.binding.btnBookmark.setImageResource(isBookmarked ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark);

        holder.itemView.setOnClickListener(v -> listener.onSetClick(set));
        holder.binding.btnBookmark.setOnClickListener(v -> listener.onBookmarkToggle(set));
    }

    @Override
    public int getItemCount() {
        return sets.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemStudySetCardBinding binding;

        public ViewHolder(ItemStudySetCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
