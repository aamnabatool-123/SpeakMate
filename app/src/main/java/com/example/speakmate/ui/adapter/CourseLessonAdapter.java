package com.example.speakmate.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ItemCourseLessonBinding;
import com.example.speakmate.repository.CourseDataRepository;

import java.util.List;

public class CourseLessonAdapter extends RecyclerView.Adapter<CourseLessonAdapter.ViewHolder> {

    public interface OnLessonClickListener {
        void onLessonClick(CourseDataRepository.CourseLesson lesson);
    }

    private final List<CourseDataRepository.CourseLesson> lessons;
    private final OnLessonClickListener listener;

    public CourseLessonAdapter(List<CourseDataRepository.CourseLesson> lessons, OnLessonClickListener listener) {
        this.lessons = lessons;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCourseLessonBinding binding = ItemCourseLessonBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CourseDataRepository.CourseLesson lesson = lessons.get(position);
        holder.binding.tvLessonTitle.setText(lesson.getTitle());
        holder.binding.tvDifficulty.setText(lesson.getDifficulty());

        // Skill icon background and image
        String skill = lesson.getSkillType();
        int bgDrawable = R.drawable.bg_skill_circle_blue;
        int iconDrawable = R.drawable.ic_mic;

        if ("wave".equalsIgnoreCase(skill)) {
            bgDrawable = R.drawable.bg_skill_circle_purple;
            iconDrawable = R.drawable.ic_speaker_slow;
        } else if ("headphone".equalsIgnoreCase(skill)) {
            bgDrawable = R.drawable.bg_skill_circle_red;
            iconDrawable = R.drawable.ic_speaker;
        } else if ("chat".equalsIgnoreCase(skill)) {
            bgDrawable = R.drawable.bg_skill_circle_purple;
            iconDrawable = R.drawable.ic_chat;
        } else if ("book".equalsIgnoreCase(skill)) {
            bgDrawable = R.drawable.bg_skill_circle_green;
            iconDrawable = R.drawable.ic_book;
        } else if ("pencil".equalsIgnoreCase(skill)) {
            bgDrawable = R.drawable.bg_skill_circle_orange;
            iconDrawable = R.drawable.ic_info;
        }

        holder.binding.imgSkillCircle.setBackgroundResource(bgDrawable);
        holder.binding.imgSkillCircle.setImageResource(iconDrawable);

        holder.itemView.setOnClickListener(v -> listener.onLessonClick(lesson));
    }

    @Override
    public int getItemCount() {
        return lessons.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemCourseLessonBinding binding;

        public ViewHolder(ItemCourseLessonBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

// Updated for SpeakMate modular release
