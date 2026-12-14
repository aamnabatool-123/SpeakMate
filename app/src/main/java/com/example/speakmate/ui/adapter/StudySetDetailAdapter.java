package com.example.speakmate.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.databinding.ItemStudySetWordBinding;
import com.example.speakmate.repository.StudySetDataRepository;

import java.util.List;

public class StudySetDetailAdapter extends RecyclerView.Adapter<StudySetDetailAdapter.ViewHolder> {

    public interface OnWordAudioClickListener {
        void onPlayAudio(StudySetDataRepository.StudySetWord word);
    }

    private final List<StudySetDataRepository.StudySetWord> wordList;
    private final OnWordAudioClickListener listener;

    public StudySetDetailAdapter(List<StudySetDataRepository.StudySetWord> wordList, OnWordAudioClickListener listener) {
        this.wordList = wordList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStudySetWordBinding binding = ItemStudySetWordBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StudySetDataRepository.StudySetWord word = wordList.get(position);
        holder.binding.tvWord.setText(word.getWord());
        holder.binding.tvPhonetic.setText(word.getPhonetic());

        if (position == 0) {
            holder.binding.tvScoreCircle.setText("83%");
        } else {
            int score = 75 + ((position * 7) % 20);
            holder.binding.tvScoreCircle.setText(score + "%");
        }

        holder.binding.btnPlayAudio.setOnClickListener(v -> listener.onPlayAudio(word));
    }

    @Override
    public int getItemCount() {
        return wordList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemStudySetWordBinding binding;

        public ViewHolder(ItemStudySetWordBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
