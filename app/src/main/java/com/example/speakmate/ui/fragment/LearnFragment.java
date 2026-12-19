package com.example.speakmate.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.speakmate.R;
import com.example.speakmate.databinding.FragmentLearnBinding;
import com.example.speakmate.model.LearnModule;
import com.example.speakmate.ui.UnitPreviewActivity;
import com.example.speakmate.ui.adapter.LearnModuleAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment displaying ~10 chapters/units with distinct topic-specific lessons across Pronunciation, Vocabulary, Grammar, Conversation, and Word Stress.
 */
public class LearnFragment extends Fragment {

    private FragmentLearnBinding binding;
    private final List<LearnModule> allModules = new ArrayList<>();
    private final List<LearnModule> filteredModules = new ArrayList<>();
    private LearnModuleAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLearnBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initData();
        setupRecyclerView();
        setupFilterListeners();
    }

    private void initData() {
        allModules.clear();
        allModules.add(new LearnModule("l1", "Pronunciation", "Unit 1", "What's Your Job? • Pronunciation",
                "Master vowel articulation and professional introductions.", 10, false, "🗣️"));
        allModules.add(new LearnModule("l2", "Vocabulary", "Unit 1", "What's Your Job? • Vocabulary",
                "Essential career terminology and workplace collocations.", 15, false, "📚"));
        allModules.add(new LearnModule("l3", "Grammar", "Unit 1", "What's Your Job? • Grammar",
                "Present Simple for daily work routines and responsibilities.", 12, false, "⚡"));
        allModules.add(new LearnModule("l4", "Conversation", "Unit 1", "What's Your Job? • Dialogue",
                "Roleplaying a professional job interview introduction.", 15, false, "💬"));
        allModules.add(new LearnModule("l5", "Word Stress", "Unit 1", "What's Your Job? • Stress",
                "Syllable emphasis in professional titles.", 8, false, "🎵"));

        allModules.add(new LearnModule("l6", "Pronunciation", "Unit 2", "Travel & Airport • Pronunciation",
                "Consonant clusters and check-in clarity.", 10, false, "✈️"));
        allModules.add(new LearnModule("l7", "Vocabulary", "Unit 2", "Travel & Airport • Vocabulary",
                "Airport, baggage claim, and boarding pass phrasing.", 12, false, "📚"));
        allModules.add(new LearnModule("l8", "Grammar", "Unit 2", "Travel & Airport • Grammar",
                "Modal verbs for requests ('Could you please...').", 10, false, "⚡"));
        allModules.add(new LearnModule("l9", "Conversation", "Unit 2", "Travel & Airport • Dialogue",
                "Navigating international airport check-in desks.", 15, false, "💬"));
        allModules.add(new LearnModule("l10", "Word Stress", "Unit 2", "Travel & Airport • Stress",
                "Intonation when asking for assistance.", 8, false, "🎵"));

        allModules.add(new LearnModule("l11", "Pronunciation", "Unit 3", "Daily Routine & Hobbies", "Mastering rhythm in daily routines.", 10, false, "🗣️"));
        allModules.add(new LearnModule("l12", "Vocabulary", "Unit 3", "Daily Routine & Hobbies", "Leisure and weekend activity vocabulary.", 12, false, "📚"));
        allModules.add(new LearnModule("l13", "Grammar", "Unit 3", "Daily Routine & Hobbies", "Adverbs of frequency in conversation.", 10, false, "⚡"));
        allModules.add(new LearnModule("l14", "Conversation", "Unit 3", "Daily Routine & Hobbies", "Discussing hobbies with friends.", 15, false, "💬"));
        allModules.add(new LearnModule("l15", "Word Stress", "Unit 3", "Daily Routine & Hobbies", "Sentence stress on key activities.", 8, false, "🎵"));

        allModules.add(new LearnModule("l16", "Pronunciation", "Unit 4", "Business & Meetings", "Professional pitch and vocal authority.", 12, false, "🗣️"));
        allModules.add(new LearnModule("l17", "Vocabulary", "Unit 4", "Business & Meetings", "Negotiation and project update phrasing.", 15, false, "📚"));
        allModules.add(new LearnModule("l18", "Grammar", "Unit 4", "Business & Meetings", "Passive voice in formal corporate updates.", 12, false, "⚡"));
        allModules.add(new LearnModule("l19", "Conversation", "Unit 4", "Business & Meetings", "Running a quarterly team sync.", 15, false, "💬"));
        allModules.add(new LearnModule("l20", "Word Stress", "Unit 4", "Business & Meetings", "Emphasizing key project milestones.", 8, false, "🎵"));

        allModules.add(new LearnModule("l21", "Pronunciation", "Unit 5", "Food & Restaurant", "Clear menu pronunciation and requests.", 10, false, "🍽️"));
        allModules.add(new LearnModule("l22", "Vocabulary", "Unit 5", "Food & Restaurant", "Culinary terms and dining etiquette.", 10, false, "📚"));
        allModules.add(new LearnModule("l23", "Grammar", "Unit 5", "Food & Restaurant", "Polite conditional requests ('I would like...').", 10, false, "⚡"));
        allModules.add(new LearnModule("l24", "Conversation", "Unit 5", "Food & Restaurant", "Ordering dinner at a fine dining restaurant.", 15, false, "💬"));
        allModules.add(new LearnModule("l25", "Word Stress", "Unit 5", "Food & Restaurant", "Polite intonation patterns.", 8, false, "🎵"));

        allModules.add(new LearnModule("l26", "Pronunciation", "Unit 6", "Health & Doctor", "Describing symptoms with clarity.", 10, false, "🩺"));
        allModules.add(new LearnModule("l27", "Vocabulary", "Unit 6", "Health & Doctor", "Medical terms and wellness checkups.", 12, false, "📚"));
        allModules.add(new LearnModule("l28", "Grammar", "Unit 6", "Health & Doctor", "Giving advice with 'should' and 'ought to'.", 10, false, "⚡"));
        allModules.add(new LearnModule("l29", "Conversation", "Unit 6", "Health & Doctor", "Consulting a physician about symptoms.", 15, false, "💬"));
        allModules.add(new LearnModule("l30", "Word Stress", "Unit 6", "Health & Doctor", "Emphasizing urgency and pain areas.", 8, false, "🎵"));

        allModules.add(new LearnModule("l31", "Pronunciation", "Unit 7", "Shopping & Fashion", "Discussing styles and sizes.", 10, false, "🛍️"));
        allModules.add(new LearnModule("l32", "Vocabulary", "Unit 7", "Shopping & Fashion", "Fabrics, fittings, and return policies.", 12, false, "📚"));
        allModules.add(new LearnModule("l33", "Grammar", "Unit 7", "Shopping & Fashion", "Comparatives and superlatives for items.", 10, false, "⚡"));
        allModules.add(new LearnModule("l34", "Conversation", "Unit 7", "Shopping & Fashion", "Bargaining and asking for discounts.", 15, false, "💬"));
        allModules.add(new LearnModule("l35", "Word Stress", "Unit 7", "Shopping & Fashion", "Highlighting preferred features.", 8, false, "🎵"));

        allModules.add(new LearnModule("l36", "Pronunciation", "Unit 8", "Technology & Apps", "Technical terminology articulation.", 10, false, "💻"));
        allModules.add(new LearnModule("l37", "Vocabulary", "Unit 8", "Technology & Apps", "Software, cloud, and AI vocabulary.", 12, false, "📚"));
        allModules.add(new LearnModule("l38", "Grammar", "Unit 8", "Technology & Apps", "Relative clauses for describing software features.", 10, false, "⚡"));
        allModules.add(new LearnModule("l39", "Conversation", "Unit 8", "Technology & Apps", "Explaining a mobile app workflow.", 15, false, "💬"));
        allModules.add(new LearnModule("l40", "Word Stress", "Unit 8", "Technology & Apps", "Technical compound noun stress.", 8, false, "🎵"));

        allModules.add(new LearnModule("l41", "Pronunciation", "Unit 9", "Weather & Nature", "Describing climate and forecasts.", 10, false, "🌦️"));
        allModules.add(new LearnModule("l42", "Vocabulary", "Unit 9", "Weather & Nature", "Meteorological terms and outdoor activities.", 10, false, "📚"));
        allModules.add(new LearnModule("l43", "Grammar", "Unit 9", "Weather & Nature", "Future predictions with 'will' vs 'going to'.", 10, false, "⚡"));
        allModules.add(new LearnModule("l44", "Conversation", "Unit 9", "Weather & Nature", "Discussing weekend weather plans.", 15, false, "💬"));
        allModules.add(new LearnModule("l45", "Word Stress", "Unit 9", "Weather & Nature", "Expressing surprise or change.", 8, false, "🎵"));

        allModules.add(new LearnModule("l46", "Pronunciation", "Unit 10", "Advanced Debate", "Persuasive rhetoric and cadence.", 12, false, "🎓"));
        allModules.add(new LearnModule("l47", "Vocabulary", "Unit 10", "Advanced Debate", "Sophisticated discourse markers.", 15, false, "📚"));
        allModules.add(new LearnModule("l48", "Grammar", "Unit 10", "Advanced Debate", "Advanced inversion and subjunctive structures.", 15, false, "⚡"));
        allModules.add(new LearnModule("l49", "Conversation", "Unit 10", "Advanced Debate", "Defending an intellectual thesis.", 20, false, "💬"));
        allModules.add(new LearnModule("l50", "Word Stress", "Unit 10", "Advanced Debate", "Rhetorical emphasis and pauses.", 10, false, "🎵"));

        filteredModules.clear();
        filteredModules.addAll(allModules);
    }

    private void setupRecyclerView() {
        adapter = new LearnModuleAdapter(filteredModules, module -> {
            Intent intent = new Intent(requireContext(), UnitPreviewActivity.class);
            intent.putExtra("unit_title", module.getUnitTitle() + ": " + module.getLessonTitle());
            int uIndex = 0;
            try {
                String uStr = module.getUnitTitle().replaceAll("[^0-9]", "");
                if (!uStr.isEmpty()) {
                    uIndex = Integer.parseInt(uStr) - 1;
                }
            } catch (Exception ignored) {}
            intent.putExtra("unit_index", Math.max(0, Math.min(9, uIndex)));
            startActivity(intent);
        });
        binding.rvLearnModules.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvLearnModules.setAdapter(adapter);
    }

    private void setupFilterListeners() {
        binding.btnFilterAll.setOnClickListener(v -> filterCategory("ALL", binding.btnFilterAll));
        binding.btnFilterPronunciation.setOnClickListener(v -> filterCategory("Pronunciation", binding.btnFilterPronunciation));
        binding.btnFilterVocabulary.setOnClickListener(v -> filterCategory("Vocabulary", binding.btnFilterVocabulary));
        binding.btnFilterGrammar.setOnClickListener(v -> filterCategory("Grammar", binding.btnFilterGrammar));
        binding.btnFilterStress.setOnClickListener(v -> filterCategory("Word Stress", binding.btnFilterStress));
    }

    private void filterCategory(String category, TextView selectedPill) {
        resetPillStyles();
        selectedPill.setBackgroundResource(R.drawable.bg_pill_selected);
        selectedPill.setTextColor(getResources().getColor(R.color.white, null));

        filteredModules.clear();
        if ("ALL".equalsIgnoreCase(category)) {
            filteredModules.addAll(allModules);
        } else {
            for (LearnModule m : allModules) {
                if (m.getCategory().equalsIgnoreCase(category)) {
                    filteredModules.add(m);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void resetPillStyles() {
        TextView[] pills = new TextView[]{
                binding.btnFilterAll, binding.btnFilterPronunciation,
                binding.btnFilterVocabulary, binding.btnFilterGrammar, binding.btnFilterStress
        };
        for (TextView p : pills) {
            p.setBackgroundResource(R.drawable.bg_pill_unselected);
            p.setTextColor(getResources().getColor(R.color.text_primary, null));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

// Updated for SpeakMate modular release
