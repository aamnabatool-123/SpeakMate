package com.example.speakmate.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityCreateStudySetBinding;
import com.example.speakmate.model.StudySet;
import com.example.speakmate.repository.StudySetDataRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CreateStudySetActivity extends AppCompatActivity {

    private ActivityCreateStudySetBinding binding;
    private final String[] categories = new String[]{
            "IELTS", "TOEIC", "TRAVEL", "FOOD", "CULTURE", "MUSIC AND MOVIES", "WORK", "OTHER"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateStudySetBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        setupCategorySpinner();
        setupWordInputs();

        binding.btnAddWord.setOnClickListener(v -> addWordInputRow("", "", ""));
        binding.btnSaveSet.setOnClickListener(v -> saveSet());
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        binding.spinnerCategory.setAdapter(spinnerAdapter);
    }

    private void setupWordInputs() {
        binding.layoutWordsContainer.removeAllViews();
        addWordInputRow("pronunciation", "/prəˌnʌn.siˈeɪ.ʃən/", "The way in which a word is spoken.");
        addWordInputRow("fluency", "/ˈfluː.ən.si/", "The ability to speak or write easily.");
    }

    private void addWordInputRow(String defaultWord, String defaultPhonetic, String defaultMeaning) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_word_input, binding.layoutWordsContainer, false);
        EditText etWord = row.findViewById(R.id.etWord);
        EditText etPhonetic = row.findViewById(R.id.etPhonetic);
        EditText etMeaning = row.findViewById(R.id.etMeaning);

        etWord.setText(defaultWord);
        etPhonetic.setText(defaultPhonetic);
        etMeaning.setText(defaultMeaning);

        binding.layoutWordsContainer.addView(row);
    }

    private void saveSet() {
        String title = binding.etSetTitle.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a title for your study set.", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedCategory = (String) binding.spinnerCategory.getSelectedItem();
        List<StudySetDataRepository.StudySetWord> wordList = new ArrayList<>();

        for (int i = 0; i < binding.layoutWordsContainer.getChildCount(); i++) {
            View child = binding.layoutWordsContainer.getChildAt(i);
            EditText etWord = child.findViewById(R.id.etWord);
            EditText etPhonetic = child.findViewById(R.id.etPhonetic);
            EditText etMeaning = child.findViewById(R.id.etMeaning);

            String w = etWord.getText().toString().trim();
            String p = etPhonetic.getText().toString().trim();
            String m = etMeaning.getText().toString().trim();

            if (!w.isEmpty()) {
                wordList.add(new StudySetDataRepository.StudySetWord(w, p, m));
            }
        }

        if (wordList.isEmpty()) {
            Toast.makeText(this, "Please add at least one word to your set.", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = "my_set_" + UUID.randomUUID().toString();
        StudySet newSet = new StudySet(id, title, selectedCategory, "User created study set", wordList.size(), 10, selectedCategory, "📚");
        newSet.setAuthor("You");
        newSet.setLikesCount(1);

        StudySetDataRepository.getInstance().addCustomSet(newSet, wordList);
        StudySetDataRepository.getInstance().toggleBookmark(newSet.getId());

        Toast.makeText(this, "Study Set '" + title + "' saved to MY SETS!", Toast.LENGTH_SHORT).show();
        finish();
    }
}

// Integrated for SpeakMate release v1.0
