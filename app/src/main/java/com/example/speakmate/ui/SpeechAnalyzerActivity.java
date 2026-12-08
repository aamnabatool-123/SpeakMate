package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SnapHelper;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivitySpeechAnalyzerBinding;
import com.example.speakmate.databinding.ItemSpeechCarouselCardBinding;
import com.example.speakmate.repository.RecordingsRepository;
import com.example.speakmate.util.ProgressTracker;

import java.util.List;
import java.util.Locale;

/**
 * Speech Analyzer screen featuring an auto-scrolling horizontal RecyclerView carousel for 6 metrics cards
 * (CEFR Level, IELTS Band, TOEFL Score, Speaking Pace, Hesitation, Grammar Score) showing "--" / "No data yet"
 * when no real data exists, with dot indicators, top Recordings button, Prepare for IELTS, and Speak Freely.
 */
public class SpeechAnalyzerActivity extends AppCompatActivity {

    private ActivitySpeechAnalyzerBinding binding;
    private CarouselAdapter carouselAdapter;
    private final Handler autoScrollHandler = new Handler(Looper.getMainLooper());
    private Runnable autoScrollRunnable;
    private int currentCardIndex = 0;
    private LinearLayoutManager layoutManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySpeechAnalyzerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupListeners();
        setupCarousel();
        startAutoScroll();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (carouselAdapter != null) {
            carouselAdapter.notifyDataSetChanged();
        }
        startAutoScroll();
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopAutoScroll();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAutoScroll();
        binding = null;
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnRecordings.setOnClickListener(v -> startActivity(new Intent(this, RecordingsActivity.class)));
        binding.btnPrepareIelts.setOnClickListener(v -> startActivity(new Intent(this, IeltsTestsActivity.class)));
        binding.btnSpeakFreely.setOnClickListener(v -> startActivity(new Intent(this, SpeakFreelyActivity.class)));
    }

    private void setupCarousel() {
        layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        carouselAdapter = new CarouselAdapter(this);
        binding.recyclerViewCarousel.setLayoutManager(layoutManager);
        binding.recyclerViewCarousel.setAdapter(carouselAdapter);

        SnapHelper snapHelper = new PagerSnapHelper();
        snapHelper.attachToRecyclerView(binding.recyclerViewCarousel);

        binding.recyclerViewCarousel.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    int centerPos = layoutManager.findFirstCompletelyVisibleItemPosition();
                    if (centerPos != RecyclerView.NO_POSITION) {
                        currentCardIndex = centerPos;
                        updateDots(centerPos);
                    }
                }
            }
        });
    }

    private void updateDots(int position) {
        if (binding == null) return;
        View[] dots = new View[]{
                binding.dot0, binding.dot1, binding.dot2, binding.dot3, binding.dot4, binding.dot5
        };
        for (int i = 0; i < dots.length; i++) {
            if (dots[i] != null) {
                if (i == position) {
                    dots[i].setBackgroundResource(R.drawable.dot_indicator_active);
                } else {
                    dots[i].setBackgroundResource(R.drawable.dot_indicator_inactive);
                }
            }
        }
    }

    private void startAutoScroll() {
        stopAutoScroll();
        autoScrollRunnable = new Runnable() {
            @Override
            public void run() {
                if (carouselAdapter != null && binding != null && binding.recyclerViewCarousel != null) {
                    currentCardIndex = (currentCardIndex + 1) % 6;
                    binding.recyclerViewCarousel.smoothScrollToPosition(currentCardIndex);
                    updateDots(currentCardIndex);
                    autoScrollHandler.postDelayed(this, 3000);
                }
            }
        };
        autoScrollHandler.postDelayed(autoScrollRunnable, 3000);
    }

    private void stopAutoScroll() {
        if (autoScrollRunnable != null) {
            autoScrollHandler.removeCallbacks(autoScrollRunnable);
        }
    }

    private static class CarouselAdapter extends RecyclerView.Adapter<CarouselAdapter.CardViewHolder> {

        private final SpeechAnalyzerActivity activity;

        public CarouselAdapter(SpeechAnalyzerActivity activity) {
            this.activity = activity;
        }

        @NonNull
        @Override
        public CardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemSpeechCarouselCardBinding cardBinding = ItemSpeechCarouselCardBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false
            );
            ViewGroup.LayoutParams params = cardBinding.getRoot().getLayoutParams();
            if (params != null) {
                params.width = (int) (parent.getResources().getDisplayMetrics().widthPixels * 0.82);
                cardBinding.getRoot().setLayoutParams(params);
            }
            return new CardViewHolder(cardBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull CardViewHolder holder, int position) {
            if (holder.binding == null) return;
            holder.binding.layoutCefrCard.setVisibility(View.GONE);
            holder.binding.layoutIeltsCard.setVisibility(View.GONE);
            holder.binding.layoutToeflCard.setVisibility(View.GONE);
            holder.binding.layoutPaceCard.setVisibility(View.GONE);
            holder.binding.layoutHesitationCard.setVisibility(View.GONE);
            holder.binding.layoutGrammarCard.setVisibility(View.GONE);

            List<RecordingsRepository.RecordingItem> recordings = RecordingsRepository.getAllRecordings(activity);
            List<ProgressTracker.HistoryItem> history = ProgressTracker.getLessonHistory(activity);

            boolean hasData = !recordings.isEmpty() || !history.isEmpty();

            int latestScore = -1;
            int wordCount = 0;
            int durationSecs = 0;

            if (!recordings.isEmpty()) {
                RecordingsRepository.RecordingItem rec = recordings.get(0);
                latestScore = rec.overallScore;
                wordCount = rec.transcript != null ? rec.transcript.split("\\s+").length : 15;
                durationSecs = Math.max(5, rec.durationSeconds);
            } else if (!history.isEmpty()) {
                ProgressTracker.HistoryItem item = history.get(0);
                latestScore = item.scorePercent;
                wordCount = item.wordsLearned;
                durationSecs = Math.max(5, item.durationSeconds);
            }

            double ieltsVal = hasData ? Math.min(9.0, Math.max(4.0, (latestScore / 10.0) + 1.0)) : 0.0;
            String cefrVal = hasData ? (ieltsVal >= 8.0 ? "C2" : (ieltsVal >= 7.0 ? "C1" : (ieltsVal >= 5.5 ? "B2" : "B1"))) : "--";
            int toeflVal = hasData ? 70 + (int) (ieltsVal * 4) : 0;
            int paceWpm = (hasData && durationSecs > 0) ? Math.min(220, Math.max(90, (int) ((wordCount / (double) durationSecs) * 60))) : 0;
            int grammarScore = hasData ? Math.min(98, Math.max(50, latestScore - 2)) : 0;
            String hesitationText = hasData ? (latestScore >= 80 ? "Low" : (latestScore >= 60 ? "Moderate" : "High")) : "--";

            switch (position) {
                case 0: // CEFR
                    holder.binding.layoutCefrCard.setVisibility(View.VISIBLE);
                    holder.binding.tvCardCefrVal.setText(cefrVal);
                    if (hasData) {
                        holder.binding.tvCardCefrSub.setText(cefrVal.startsWith("C") ? "Proficient User" : "Independent User");
                    } else {
                        holder.binding.tvCardCefrSub.setText("No data yet - Record to see your score");
                    }
                    break;

                case 1: // IELTS
                    holder.binding.layoutIeltsCard.setVisibility(View.VISIBLE);
                    if (hasData) {
                        holder.binding.tvCardIeltsVal.setText(String.format(Locale.getDefault(), "%.1f", ieltsVal));
                        holder.binding.tvCardIeltsSub.setText(ieltsVal >= 7.0 ? "Good User" : "Competent User");
                    } else {
                        holder.binding.tvCardIeltsVal.setText("--");
                        holder.binding.tvCardIeltsSub.setText("No data yet - Record to see your score");
                    }
                    break;

                case 2: // TOEFL
                    holder.binding.layoutToeflCard.setVisibility(View.VISIBLE);
                    if (hasData) {
                        holder.binding.tvCardToeflVal.setText(String.valueOf(toeflVal));
                        holder.binding.tvCardToeflSub.setText("High Proficiency");
                    } else {
                        holder.binding.tvCardToeflVal.setText("--");
                        holder.binding.tvCardToeflSub.setText("No data yet - Record to see your score");
                    }
                    break;

                case 3: // Speaking Pace
                    holder.binding.layoutPaceCard.setVisibility(View.VISIBLE);
                    if (hasData) {
                        holder.binding.tvCardPaceVal.setText(paceWpm + " wpm");
                        holder.binding.tvCardPaceSub.setText(paceWpm > 180 ? "Fast Pacing" : (paceWpm < 120 ? "Steady Pacing" : "Optimal Pacing"));
                    } else {
                        holder.binding.tvCardPaceVal.setText("--");
                        holder.binding.tvCardPaceSub.setText("No data yet - Record to see your score");
                    }
                    break;

                case 4: // Hesitation
                    holder.binding.layoutHesitationCard.setVisibility(View.VISIBLE);
                    if (hasData) {
                        holder.binding.tvCardHesitationVal.setText(hesitationText);
                        holder.binding.tvCardHesitationSub.setText(hesitationText.equals("Low") ? "Smooth Flow" : "Occasional Pauses");
                    } else {
                        holder.binding.tvCardHesitationVal.setText("--");
                        holder.binding.tvCardHesitationSub.setText("No data yet - Record to see your score");
                    }
                    break;

                case 5: // Grammar Score
                    holder.binding.layoutGrammarCard.setVisibility(View.VISIBLE);
                    if (hasData) {
                        holder.binding.tvCardGrammarVal.setText(grammarScore + "%");
                        holder.binding.tvCardGrammarSub.setText("Accurate Structure");
                    } else {
                        holder.binding.tvCardGrammarVal.setText("--");
                        holder.binding.tvCardGrammarSub.setText("No data yet - Record to see your score");
                    }
                    break;
            }
        }

        @Override
        public int getItemCount() {
            return 6;
        }

        static class CardViewHolder extends RecyclerView.ViewHolder {
            ItemSpeechCarouselCardBinding binding;
            CardViewHolder(ItemSpeechCarouselCardBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}
