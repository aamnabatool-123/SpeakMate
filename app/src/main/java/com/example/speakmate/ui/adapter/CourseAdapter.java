package com.example.speakmate.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.databinding.ItemCourseCardBinding;
import com.example.speakmate.repository.CourseDataRepository;

import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.ViewHolder> {

    public interface OnCourseClickListener {
        void onCourseClick(CourseDataRepository.CourseItem item);
    }

    private final List<CourseDataRepository.CourseItem> courses;
    private final OnCourseClickListener listener;

    public CourseAdapter(List<CourseDataRepository.CourseItem> courses, OnCourseClickListener listener) {
        this.courses = courses;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCourseCardBinding binding = ItemCourseCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CourseDataRepository.CourseItem item = courses.get(position);
        holder.binding.tvCourseTitle.setText(item.getTitle());
        holder.binding.tvLessonsCount.setText(item.getTotalLessonsText());
        holder.binding.progressCourse.setProgress(item.getCompletedLessons());

        holder.binding.imgCourseIcon.setImageResource(item.getImageRes());

        holder.itemView.setOnClickListener(v -> listener.onCourseClick(item));
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemCourseCardBinding binding;

        public ViewHolder(ItemCourseCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

// Updated for SpeakMate modular release
