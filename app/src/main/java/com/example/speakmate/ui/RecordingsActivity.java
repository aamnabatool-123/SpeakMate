package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityRecordingsBinding;
import com.example.speakmate.databinding.ItemRecordingBinding;
import com.example.speakmate.repository.RecordingsRepository;
import com.example.speakmate.util.TextToSpeechHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Screen listing saved Speak Freely recordings with transcript, date/time, duration, score, TTS play action, and delete.
 */
public class RecordingsActivity extends AppCompatActivity {

    private ActivityRecordingsBinding binding;
    private RecordingsAdapter adapter;
    private List<RecordingsRepository.RecordingItem> recordingItemList = new ArrayList<>();
    private TextToSpeechHelper ttsHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRecordingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnGoToSpeakFreely.setOnClickListener(v -> {
            startActivity(new Intent(this, SpeakFreelyActivity.class));
            finish();
        });

        setupRecyclerView();
        loadRecordings();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecordings();
    }

    private void setupRecyclerView() {
        adapter = new RecordingsAdapter(recordingItemList, new RecordingsAdapter.OnRecordingActionListener() {
            @Override
            public void onDelete(RecordingsRepository.RecordingItem item) {
                RecordingsRepository.deleteRecording(RecordingsActivity.this, item.id);
                Toast.makeText(RecordingsActivity.this, "Recording deleted", Toast.LENGTH_SHORT).show();
                loadRecordings();
            }

            @Override
            public void onPlay(RecordingsRepository.RecordingItem item) {
                if (ttsHelper != null && item.transcript != null && !item.transcript.isEmpty()) {
                    ttsHelper.speak("Playing recording: " + item.transcript);
                }
            }
        });
        binding.recyclerViewRecordings.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewRecordings.setAdapter(adapter);
    }

    private void loadRecordings() {
        recordingItemList.clear();
        recordingItemList.addAll(RecordingsRepository.getAllRecordings(this));
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        if (recordingItemList.isEmpty()) {
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.recyclerViewRecordings.setVisibility(View.GONE);
        } else {
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.recyclerViewRecordings.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ttsHelper != null) {
            ttsHelper.shutdown();
        }
    }

    private static class RecordingsAdapter extends RecyclerView.Adapter<RecordingsAdapter.ViewHolder> {

        public interface OnRecordingActionListener {
            void onDelete(RecordingsRepository.RecordingItem item);
            void onPlay(RecordingsRepository.RecordingItem item);
        }

        private final List<RecordingsRepository.RecordingItem> items;
        private final OnRecordingActionListener actionListener;

        public RecordingsAdapter(List<RecordingsRepository.RecordingItem> items, OnRecordingActionListener actionListener) {
            this.items = items;
            this.actionListener = actionListener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemRecordingBinding binding = ItemRecordingBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            RecordingsRepository.RecordingItem item = items.get(position);
            holder.binding.tvPromptTitle.setText(item.prompt);
            holder.binding.tvScoreBadge.setText(item.overallScore + "%");
            holder.binding.tvDateTimeDuration.setText(item.dateTimeStr + " • " + item.durationSeconds + " seconds");
            holder.binding.tvTranscriptPreview.setText("Transcript: " + item.transcript);

            holder.binding.btnDelete.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onDelete(item);
                }
            });

            holder.itemView.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onPlay(item);
                }
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ItemRecordingBinding binding;
            ViewHolder(ItemRecordingBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}

// Integrated for SpeakMate release v1.0
