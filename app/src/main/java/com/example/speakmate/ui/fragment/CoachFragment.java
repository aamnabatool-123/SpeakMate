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
import com.example.speakmate.databinding.FragmentCoachBinding;
import com.example.speakmate.model.SpeakingCoach;
import com.example.speakmate.ui.CoachLessonActivity;
import com.example.speakmate.ui.GrammarMasteryActivity;
import com.example.speakmate.ui.adapter.CoachAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment displaying all 13 AI Speaking Coaches with filtering, stats, streak row, and 3-step lesson flows.
 */
public class CoachFragment extends Fragment {

    private FragmentCoachBinding binding;
    private final List<SpeakingCoach> allCoaches = new ArrayList<>();
    private final List<SpeakingCoach> filteredCoaches = new ArrayList<>();
    private CoachAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCoachBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initCoaches();
        setupRecyclerView();
        setupFilters();
        setupMostPopularClick();
    }

    private void initCoaches() {
        allCoaches.clear();
        allCoaches.add(new SpeakingCoach("c1", "Pronunciation Coach", "Learn clear English pronunciation",
                "Phonemes, intonation, and vowel articulation tuning.", "🎙️", "LANGUAGE", "All Levels", "Focus on clear vowel sounds and syllable stress."));
        allCoaches.add(new SpeakingCoach("c2", "Grammar Coach", "Improve your grammar skills with personalized exercises.",
                "Tense slips, article rules, and structure correction.", "✏️", "LANGUAGE", "Intermediate", "Focus on present perfect and sentence flow."));
        allCoaches.add(new SpeakingCoach("c3", "Everyday English Coach [NEW] [BETA]", "Simple English to ask, order and get help.",
                "Practical phrasing for daily life, shopping, and asking directions.", "🛍️", "SOCIAL", "Beginner", "Everyday polite expressions."));
        allCoaches.add(new SpeakingCoach("c4", "Meeting Coach [NEW]", "Practice work meetings",
                "Starting meetings, giving opinions, and professional etiquette.", "💼", "PROFESSIONAL", "Intermediate", "Corporate meeting readiness."));
        allCoaches.add(new SpeakingCoach("c5", "Interview Coach", "Practice live interview conversations with AI interviewers",
                "Behavioral questions, strengths/weaknesses, and salary negotiation.", "👔", "PROFESSIONAL", "Intermediate+", "Ace your upcoming interviews."));
        allCoaches.add(new SpeakingCoach("c6", "Public Speaking Coach", "Present with confidence to a live AI audience",
                "Opening strong, managing nervousness, and vocal projection.", "🎤", "PROFESSIONAL", "Advanced", "Speak with charisma and authority."));
        allCoaches.add(new SpeakingCoach("c7", "Presentation Coach [BETA]", "Upload your slide deck and rehearse it end to end",
                "Slide transitions, pacing, and Q&A handling.", "📊", "PROFESSIONAL", "Advanced", "Master professional slide presentations."));
        allCoaches.add(new SpeakingCoach("c8", "Sales Coach [BETA]", "Practice live sales calls and get instant feedback",
                "Opening calls, handling objections like 'It's too expensive', and closing.", "📈", "PROFESSIONAL", "Intermediate+", "Drive revenue and conversion."));
        allCoaches.add(new SpeakingCoach("c9", "Negotiation Coach [NEW]", "Practice real workplace negotiations - a job offer, a raise, a tough client",
                "Asking for a raise and securing optimal job offers.", "🤝", "PROFESSIONAL", "Advanced", "Win mutually beneficial outcomes."));
        allCoaches.add(new SpeakingCoach("c10", "Conflict Management Coach [NEW]", "Handle disagreements without damaging the relationship",
                "De-escalation tactics and professional apologies.", "⚖️", "SOCIAL", "Intermediate", "Maintain harmony under pressure."));
        allCoaches.add(new SpeakingCoach("c11", "Communicate Like a Leader [NEW] [BETA]", "Practice leadership communication at work",
                "Giving constructive feedback and motivating teams.", "⭐", "PROFESSIONAL", "Advanced", "Inspire team performance."));
        allCoaches.add(new SpeakingCoach("c12", "Business Storytelling [NEW] [BETA]", "Turn metrics and initiatives into stories that move people.",
                "Problem-Action-Result narrative frameworks.", "💡", "PROFESSIONAL", "Advanced", "Compelling business storytelling."));
        allCoaches.add(new SpeakingCoach("c13", "Leadership Coach [NEW] [BETA]", "Build self-awareness, judgment and influence to lead at any level.",
                "Executive presence and strategic decision making.", "👑", "PROFESSIONAL", "Advanced", "Executive communication excellence."));

        filteredCoaches.clear();
        filteredCoaches.addAll(allCoaches);
    }

    private void setupRecyclerView() {
        adapter = new CoachAdapter(filteredCoaches, coach -> {
            if ("c2".equals(coach.getId())) {
                // Special Rule: Grammar Coach opens GrammarMasteryActivity
                Intent intent = new Intent(requireContext(), GrammarMasteryActivity.class);
                startActivity(intent);
            } else {
                Intent intent = new Intent(requireContext(), CoachLessonActivity.class);
                intent.putExtra("coach_id", coach.getId());
                intent.putExtra("lesson_index", 0);
                startActivity(intent);
            }
        });
        binding.rvCoaches.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvCoaches.setAdapter(adapter);
    }

    private void setupMostPopularClick() {
        binding.cardMostPopular.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), CoachLessonActivity.class);
            intent.putExtra("coach_id", "c1");
            intent.putExtra("lesson_index", 0);
            startActivity(intent);
        });
    }

    private void setupFilters() {
        binding.btnFilterAll.setOnClickListener(v -> filterCategory("ALL", binding.btnFilterAll));
        binding.btnFilterLanguage.setOnClickListener(v -> filterCategory("LANGUAGE", binding.btnFilterLanguage));
        binding.btnFilterProfessional.setOnClickListener(v -> filterCategory("PROFESSIONAL", binding.btnFilterProfessional));
        binding.btnFilterSocial.setOnClickListener(v -> filterCategory("SOCIAL", binding.btnFilterSocial));
    }

    private void filterCategory(String category, TextView selectedPill) {
        resetPillStyles();
        selectedPill.setBackgroundResource(R.drawable.bg_pill_selected);
        selectedPill.setTextColor(getResources().getColor(R.color.white, null));

        filteredCoaches.clear();
        if ("ALL".equalsIgnoreCase(category)) {
            filteredCoaches.addAll(allCoaches);
        } else {
            for (SpeakingCoach c : allCoaches) {
                if (c.getTargetSkill() != null && c.getTargetSkill().equalsIgnoreCase(category)) {
                    filteredCoaches.add(c);
                }
            }
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void resetPillStyles() {
        TextView[] pills = new TextView[]{
                binding.btnFilterAll, binding.btnFilterLanguage,
                binding.btnFilterProfessional, binding.btnFilterSocial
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
