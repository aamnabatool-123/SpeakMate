package com.example.speakmate.ui.dialog;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.speakmate.R;
import com.example.speakmate.databinding.DialogGrammarMasteryBinding;
import com.example.speakmate.util.TextToSpeechHelper;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

/**
 * BottomSheetDialog for Master English Grammar with level tabs A1, A2, B1, B2, C
 * and interactive topic card practice.
 */
public class GrammarMasteryDialog extends BottomSheetDialog {

    public interface OnGrammarTopicClickListener {
        void onTopicClick(String level, String topicTitle);
    }

    private DialogGrammarMasteryBinding binding;
    private final TextToSpeechHelper ttsHelper;
    private OnGrammarTopicClickListener listener;
    private String currentLevel = "B1";

    public GrammarMasteryDialog(@NonNull Context context, TextToSpeechHelper ttsHelper) {
        super(context);
        this.ttsHelper = ttsHelper;
    }

    public void setOnGrammarTopicClickListener(OnGrammarTopicClickListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DialogGrammarMasteryBinding.inflate(LayoutInflater.from(getContext()));
        setContentView(binding.getRoot());

        setupListeners();
        selectLevel("B1", binding.btnLevelB1);
    }

    private void setupListeners() {
        binding.btnCloseGrammarDialog.setOnClickListener(v -> dismiss());

        binding.btnLevelA1.setOnClickListener(v -> selectLevel("A1", binding.btnLevelA1));
        binding.btnLevelA2.setOnClickListener(v -> selectLevel("A2", binding.btnLevelA2));
        binding.btnLevelB1.setOnClickListener(v -> selectLevel("B1", binding.btnLevelB1));
        binding.btnLevelB2.setOnClickListener(v -> selectLevel("B2", binding.btnLevelB2));
        binding.btnLevelC.setOnClickListener(v -> selectLevel("C", binding.btnLevelC));
    }

    private void selectLevel(String level, TextView selectedTab) {
        this.currentLevel = level;
        resetTabStyles();

        selectedTab.setBackgroundResource(R.drawable.bg_pill_selected);
        selectedTab.setTextColor(getContext().getColor(R.color.white));

        if (ttsHelper != null) {
            ttsHelper.speak("Selected Grammar Level " + level);
        }

        renderTopicsForLevel(level);
    }

    private void resetTabStyles() {
        TextView[] tabs = new TextView[]{
                binding.btnLevelA1, binding.btnLevelA2, binding.btnLevelB1,
                binding.btnLevelB2, binding.btnLevelC
        };
        for (TextView t : tabs) {
            t.setBackgroundResource(R.drawable.bg_pill_unselected);
            t.setTextColor(getContext().getColor(R.color.text_primary));
        }
    }

    private static class GrammarTopic {
        final String title;
        final String desc;
        final String tag;

        GrammarTopic(String title, String desc, String tag) {
            this.title = title;
            this.desc = desc;
            this.tag = tag;
        }
    }

    private void renderTopicsForLevel(String level) {
        binding.containerGrammarTopics.removeAllViews();

        List<GrammarTopic> topics = new ArrayList<>();
        switch (level) {
            case "A1":
                topics.add(new GrammarTopic("Present Simple vs Continuous", "Discussing habits vs actions happening right now.", "A1 CORE"));
                topics.add(new GrammarTopic("Basic Articles (A, An, The)", "Mastering indefinite vs definite article rules.", "A1 CORE"));
                topics.add(new GrammarTopic("Singular & Plural Nouns", "Irregular plurals and countable noun rules.", "A1 ESSENTIAL"));
                break;
            case "A2":
                topics.add(new GrammarTopic("Past Simple Irregular Verbs", "Mastering high-frequency past tense verb forms.", "A2 CORE"));
                topics.add(new GrammarTopic("Comparative & Superlative", "Expressing differences and degrees between objects.", "A2 CORE"));
                topics.add(new GrammarTopic("Prepositions of Time & Place", "Using 'in', 'on', 'at' accurately in context.", "A2 ESSENTIAL"));
                break;
            case "B1":
                topics.add(new GrammarTopic("Present Perfect for Life Experiences", "Discussing past achievements without fixed timestamps.", "B1 CORE"));
                topics.add(new GrammarTopic("First Conditional & Future Possibility", "If-clauses for realistic future outcomes.", "B1 CORE"));
                topics.add(new GrammarTopic("Modal Verbs of Obligation", "Using 'must', 'should', and 'have to' in speech.", "B1 ESSENTIAL"));
                break;
            case "B2":
                topics.add(new GrammarTopic("Passive Voice in Formal Speech", "Structuring objective statements in business contexts.", "B2 CORE"));
                topics.add(new GrammarTopic("Second & Third Conditionals", "Hypothetical present and past scenarios.", "B2 CORE"));
                topics.add(new GrammarTopic("Relative Clauses (Who, Which, That)", "Connecting complex thoughts smoothly.", "B2 ADVANCED"));
                break;
            case "C":
                topics.add(new GrammarTopic("Inversion for Rhetorical Emphasis", "Advanced structures like 'Rarely have I seen...'", "C1/C2 MASTERY"));
                topics.add(new GrammarTopic("Subjunctive Mood & Formal Registers", "Expressing demands, wishes, and recommendations.", "C1/C2 MASTERY"));
                topics.add(new GrammarTopic("Advanced Mixed Conditionals", "Combining past causes with present hypothetical effects.", "C1/C2 MASTERY"));
                break;
        }

        for (GrammarTopic topic : topics) {
            View cardView = createTopicCardView(topic);
            binding.containerGrammarTopics.addView(cardView);
        }
    }

    private View createTopicCardView(GrammarTopic topic) {
        MaterialCardView card = new MaterialCardView(getContext());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dpToPx(12));
        card.setLayoutParams(params);

        card.setCardBackgroundColor(getContext().getColor(R.color.bg_dark_card));
        card.setRadius(dpToPx(16));
        card.setStrokeWidth(dpToPx(1));
        card.setStrokeColor(getContext().getColor(R.color.bg_dark_card_stroke));

        LinearLayout inner = new LinearLayout(getContext());
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));

        TextView tvTag = new TextView(getContext());
        tvTag.setText(topic.tag);
        tvTag.setTextSize(12);
        tvTag.setTypeface(null, android.graphics.Typeface.BOLD);
        tvTag.setTextColor(getContext().getColor(R.color.cyan_glow));
        tvTag.setBackgroundResource(R.drawable.bg_pill_selected);
        tvTag.setPadding(dpToPx(10), dpToPx(4), dpToPx(10), dpToPx(4));

        TextView tvTitle = new TextView(getContext());
        tvTitle.setText(topic.title);
        tvTitle.setTextSize(16);
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        tvTitle.setTextColor(getContext().getColor(R.color.text_primary));
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        titleParams.setMargins(0, dpToPx(8), 0, 0);
        tvTitle.setLayoutParams(titleParams);

        TextView tvDesc = new TextView(getContext());
        tvDesc.setText(topic.desc);
        tvDesc.setTextSize(13);
        tvDesc.setTextColor(getContext().getColor(R.color.text_secondary));
        LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        descParams.setMargins(0, dpToPx(4), 0, 0);
        tvDesc.setLayoutParams(descParams);

        com.google.android.material.button.MaterialButton btnStart = new com.google.android.material.button.MaterialButton(getContext());
        btnStart.setText("Practice Topic ▶");
        btnStart.setTextColor(getContext().getColor(R.color.indigo_bright));
        btnStart.setStrokeColor(android.content.res.ColorStateList.valueOf(getContext().getColor(R.color.indigo_bright)));
        btnStart.setCornerRadius(dpToPx(10));

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        btnParams.gravity = android.view.Gravity.END;
        btnParams.setMargins(0, dpToPx(8), 0, 0);
        btnStart.setLayoutParams(btnParams);

        btnStart.setOnClickListener(v -> {
            dismiss();
            if (listener != null) {
                listener.onTopicClick(currentLevel, topic.title);
            }
        });

        inner.addView(tvTag);
        inner.addView(tvTitle);
        inner.addView(tvDesc);
        inner.addView(btnStart);

        card.addView(inner);
        return card;
    }

    private int dpToPx(int dp) {
        return (int) (dp * getContext().getResources().getDisplayMetrics().density);
    }
}

// Integrated for SpeakMate release v1.0
