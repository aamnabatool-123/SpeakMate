package com.example.speakmate.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ItemCourseUnitBinding;
import com.example.speakmate.repository.CourseDataRepository;

import java.util.List;

public class CourseUnitAdapter extends RecyclerView.Adapter<CourseUnitAdapter.ViewHolder> {

    // Sequence using grid1-8, grid19-26, grid27, grid29, grid_27, grid_29, skipping grid9-18
    private static final int[] UNIT_IMAGES = new int[]{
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

    public interface OnUnitClickListener {
        void onUnitClick(CourseDataRepository.CourseUnit unit);
    }

    private final List<CourseDataRepository.CourseUnit> units;
    private final OnUnitClickListener listener;

    public CourseUnitAdapter(List<CourseDataRepository.CourseUnit> units, OnUnitClickListener listener) {
        this.units = units;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCourseUnitBinding binding = ItemCourseUnitBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CourseDataRepository.CourseUnit unit = units.get(position);
        holder.binding.tvUnitLabel.setText(unit.getUnitLabel());
        holder.binding.tvUnitTitle.setText(unit.getTitle());
        holder.binding.tvCompletedCount.setText(unit.getCompletedText());

        int pct = unit.getTotalLessons() > 0 ? (unit.getCompletedLessons() * 100) / unit.getTotalLessons() : 0;
        holder.binding.progressUnit.setProgress(pct);

        int imgRes = UNIT_IMAGES[Math.abs(position % UNIT_IMAGES.length)];
        holder.binding.imgUnitIcon.setImageResource(imgRes);

        holder.itemView.setOnClickListener(v -> listener.onUnitClick(unit));
    }

    @Override
    public int getItemCount() {
        return units.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemCourseUnitBinding binding;

        public ViewHolder(ItemCourseUnitBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

// Updated for SpeakMate modular release
