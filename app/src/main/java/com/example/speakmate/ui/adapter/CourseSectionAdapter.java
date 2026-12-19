package com.example.speakmate.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.databinding.ItemCourseSectionBinding;
import com.example.speakmate.repository.CourseDataRepository;

import java.util.List;

public class CourseSectionAdapter extends RecyclerView.Adapter<CourseSectionAdapter.ViewHolder> {

    private final List<CourseDataRepository.CourseSection> sections;
    private final CourseAdapter.OnCourseClickListener listener;

    public CourseSectionAdapter(List<CourseDataRepository.CourseSection> sections, CourseAdapter.OnCourseClickListener listener) {
        this.sections = sections;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCourseSectionBinding binding = ItemCourseSectionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CourseDataRepository.CourseSection section = sections.get(position);
        holder.binding.tvSectionTitle.setText(section.getSectionTitle());

        CourseAdapter adapter = new CourseAdapter(section.getCourses(), listener);
        holder.binding.rvHorizontalCourses.setLayoutManager(
                new LinearLayoutManager(holder.itemView.getContext(), LinearLayoutManager.HORIZONTAL, false));
        holder.binding.rvHorizontalCourses.setAdapter(adapter);

        holder.binding.btnSeeAll.setOnClickListener(v -> {
            if (!section.getCourses().isEmpty()) {
                listener.onCourseClick(section.getCourses().get(0));
            }
        });
    }

    @Override
    public int getItemCount() {
        return sections.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemCourseSectionBinding binding;

        public ViewHolder(ItemCourseSectionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

// Updated for SpeakMate modular release
