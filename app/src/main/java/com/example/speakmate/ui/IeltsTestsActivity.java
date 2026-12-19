package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.databinding.ActivityIeltsTestsBinding;
import com.example.speakmate.databinding.ItemIeltsTestBinding;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.List;

/**
 * Screen listing 10 IELTS Practice Tests with part selection bottom sheet.
 */
public class IeltsTestsActivity extends AppCompatActivity {

    private ActivityIeltsTestsBinding binding;
    private List<TestModel> testList;

    public static class TestModel {
        public int testNumber;
        public String title;
        public String topics;
        public TestModel(int testNumber, String title, String topics) {
            this.testNumber = testNumber;
            this.title = title;
            this.topics = topics;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityIeltsTestsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        testList = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            String topics = getTopicsForTest(i);
            testList.add(new TestModel(i, "Practice Test " + i, topics));
        }

        IeltsTestAdapter adapter = new IeltsTestAdapter(testList, test -> showTestBottomSheet(test));
        binding.recyclerViewIeltsTests.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewIeltsTests.setAdapter(adapter);
    }

    private String getTopicsForTest(int testNum) {
        switch (testNum) {
            case 1: return "Topics: Hometown, Work, Hobbies • 15 minutes";
            case 2: return "Topics: Accommodation, Travel, Weather • 15 minutes";
            case 3: return "Topics: Education, Technology, Books • 15 minutes";
            case 4: return "Topics: Food, Transport, Fitness • 15 minutes";
            case 5: return "Topics: Art, Music, Environment • 15 minutes";
            case 6: return "Topics: Shopping, Celebrations, Friends • 15 minutes";
            case 7: return "Topics: Media, Science, Career • 15 minutes";
            case 8: return "Topics: Sports, Animals, Accommodation • 15 minutes";
            case 9: return "Topics: Museums, History, Language • 15 minutes";
            default: return "Topics: Globalisation, Innovation, Future • 15 minutes";
        }
    }

    private void showTestBottomSheet(TestModel test) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 48);
        layout.setBackgroundColor(0xFF182238);

        TextView title = new TextView(this);
        title.setText(test.title);
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(20f);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText(test.topics);
        subtitle.setTextColor(0xFF94A3B8);
        subtitle.setTextSize(14f);
        subtitle.setPadding(0, 8, 0, 24);
        layout.addView(subtitle);

        addPartButton(layout, "Part 1 - Interview Questions (4-5 mins)", () -> {
            dialog.dismiss();
            startTestFlow(test.testNumber, 1);
        });
        addPartButton(layout, "Part 2 - Individual Long Turn (2 mins)", () -> {
            dialog.dismiss();
            startTestFlow(test.testNumber, 2);
        });
        addPartButton(layout, "Part 3 - Follow-up Discussion (4-5 mins)", () -> {
            dialog.dismiss();
            startTestFlow(test.testNumber, 3);
        });
        addPartButton(layout, "Start Full Test (15 mins)", () -> {
            dialog.dismiss();
            startTestFlow(test.testNumber, 0); // 0 means full test
        });

        dialog.setContentView(layout);
        dialog.show();
    }

    private void addPartButton(android.widget.LinearLayout parent, String text, Runnable onClick) {
        com.google.android.material.button.MaterialButton btn = new com.google.android.material.button.MaterialButton(this);
        btn.setText(text);
        btn.setTextColor(0xFFFFFFFF);
        btn.setBackgroundColor(0xFF2563EB);
        btn.setCornerRadius(14);
        android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 6, 0, 6);
        btn.setLayoutParams(params);
        btn.setOnClickListener(v -> onClick.run());
        parent.addView(btn);
    }

    private void startTestFlow(int testNumber, int partFilter) {
        Intent intent = new Intent(this, IeltsTestFlowActivity.class);
        intent.putExtra("test_number", testNumber);
        intent.putExtra("part_filter", partFilter);
        startActivity(intent);
    }

    private static class IeltsTestAdapter extends RecyclerView.Adapter<IeltsTestAdapter.ViewHolder> {
        public interface OnTestClickListener { void onTestClick(TestModel test); }
        private final List<TestModel> tests;
        private final OnTestClickListener listener;

        public IeltsTestAdapter(List<TestModel> tests, OnTestClickListener listener) {
            this.tests = tests;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemIeltsTestBinding binding = ItemIeltsTestBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            TestModel test = tests.get(position);
            holder.binding.tvTestTitle.setText(test.title);
            holder.binding.tvTestTopics.setText(test.topics);
            holder.binding.btnStartTest.setOnClickListener(v -> {
                if (listener != null) listener.onTestClick(test);
            });
        }

        @Override
        public int getItemCount() { return tests.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ItemIeltsTestBinding binding;
            ViewHolder(ItemIeltsTestBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}

// Integrated for SpeakMate release v1.0
