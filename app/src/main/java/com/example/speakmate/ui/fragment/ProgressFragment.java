package com.example.speakmate.ui.fragment;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.speakmate.R;
import com.example.speakmate.databinding.FragmentProgressBinding;
import com.example.speakmate.model.UserSession;
import com.example.speakmate.ui.LoginActivity;
import com.example.speakmate.ui.ProfileEditActivity;
import com.example.speakmate.ui.SettingsActivity;
import com.example.speakmate.util.ProgressTracker;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ProgressFragment extends Fragment {

    private FragmentProgressBinding binding;
    private UserSession userSession;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProgressBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        userSession = new UserSession(requireContext());

        setupLaunchers();
        setupListeners();
        loadUserData();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (userSession != null) {
            userSession.reload();
            loadUserData();
        }
    }

    private void setupLaunchers() {
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            saveImageToInternalStorage(uri);
                        }
                    }
                }
        );

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                        Bundle extras = result.getData().getExtras();
                        if (extras != null && extras.get("data") instanceof Bitmap) {
                            Bitmap bitmap = (Bitmap) extras.get("data");
                            saveBitmapToInternalStorage(bitmap);
                        }
                    }
                }
        );
    }

    private void setupListeners() {
        binding.btnSettings.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), SettingsActivity.class)));

        binding.btnEditProfile.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ProfileEditActivity.class)));

        binding.containerAvatar.setOnClickListener(v -> showPhotoPickerBottomSheet());

        binding.btnSignupGuest.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), LoginActivity.class)));
    }

    private void loadUserData() {
        if (userSession.isGuest()) {
            binding.tvUserName.setText("Guest User");
            binding.tvUserSubtitle.setText("CEFR " + userSession.getCefrLevel() + " • Self Rated");
            binding.btnSignupGuest.setVisibility(View.VISIBLE);
        } else {
            binding.tvUserName.setText(userSession.getUserName());
            binding.tvUserSubtitle.setText("CEFR " + userSession.getCefrLevel() + " • Tested");
            binding.btnSignupGuest.setVisibility(View.GONE);
        }

        if (userSession.getUserPhoto() != null && !userSession.getUserPhoto().isEmpty()) {
            File file = new File(userSession.getUserPhoto());
            if (file.exists()) {
                binding.ivUserAvatar.setImageURI(Uri.fromFile(file));
            }
        }

        int points = ProgressTracker.getPoints(requireContext());
        int gems = ProgressTracker.getGems(requireContext());
        int streak = ProgressTracker.getStreak(requireContext());
        int lessons = ProgressTracker.getLessonsCompleted(requireContext());
        String learningTime = ProgressTracker.getLearningTimeString(requireContext());
        String rank = ProgressTracker.getRank(requireContext());

        binding.tvPointsValue.setText(String.valueOf(points));
        binding.tvRankValue.setText(rank);
        binding.tvGemsValue.setText(String.valueOf(gems));
        binding.tvStreakValue.setText(String.valueOf(streak));

        binding.tvLessonsCompletedValue.setText(String.valueOf(lessons));
        binding.tvLearningTimeValue.setText(learningTime);

        // Proficiency scores
        int pron = ProgressTracker.getSkillScore(requireContext(), "Pronunciation");
        int voc = ProgressTracker.getSkillScore(requireContext(), "Vocabulary");
        int flu = ProgressTracker.getSkillScore(requireContext(), "Fluency");
        int gram = ProgressTracker.getSkillScore(requireContext(), "Grammar");
        int into = ProgressTracker.getSkillScore(requireContext(), "Intonation");

        binding.tvProfPronunciation.setText(pron >= 0 ? pron + "%" : "--");
        binding.tvProfVocabulary.setText(voc >= 0 ? voc + "%" : "--");
        binding.tvProfFluency.setText(flu >= 0 ? flu + "%" : "--");
        binding.tvProfGrammar.setText(gram >= 0 ? gram + "%" : "--");
        binding.tvProfIntonation.setText(into >= 0 ? into + "%" : "--");

        populateLast7DaysChart();
    }

    private void populateLast7DaysChart() {
        if (binding == null) return;
        binding.containerLast7Days.removeAllViews();
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());
        SimpleDateFormat keyFormat = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());

        List<ProgressTracker.HistoryItem> history = ProgressTracker.getLessonHistory(requireContext());
        Map<String, Integer> countPerDay = new HashMap<>();
        if (history != null) {
            for (ProgressTracker.HistoryItem item : history) {
                String key = keyFormat.format(new Date(item.timestamp));
                int current = countPerDay.containsKey(key) ? countPerDay.get(key) : 0;
                countPerDay.put(key, current + 1);
            }
        }

        for (int i = 6; i >= 0; i--) {
            Calendar c = (Calendar) cal.clone();
            c.add(Calendar.DAY_OF_YEAR, -i);
            String dayLabel = dayFormat.format(c.getTime());
            String dayKey = keyFormat.format(c.getTime());

            int completedCount = countPerDay.containsKey(dayKey) ? countPerDay.get(dayKey) : 0;
            int barHeightDp = completedCount > 0 ? Math.min(60, 16 + completedCount * 12) : 6;
            int barColor = completedCount > 0
                    ? getResources().getColor(R.color.discover_blue_btn, null)
                    : getResources().getColor(R.color.discover_grey_text, null);

            float density = getResources().getDisplayMetrics().density;
            int barHeightPx = (int) (barHeightDp * density);
            int barWidthPx = (int) (12 * density);

            LinearLayout col = new LinearLayout(requireContext());
            col.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(android.view.Gravity.CENTER);

            View bar = new View(requireContext());
            bar.setBackgroundColor(barColor);
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(barWidthPx, barHeightPx);
            barParams.setMargins(0, 8, 0, 4);
            bar.setLayoutParams(barParams);

            TextView tvDay = new TextView(requireContext());
            tvDay.setText(dayLabel);
            tvDay.setTextColor(getResources().getColor(R.color.discover_grey_text, null));
            tvDay.setTextSize(11f);
            tvDay.setGravity(android.view.Gravity.CENTER);

            col.addView(bar);
            col.addView(tvDay);
            binding.containerLast7Days.addView(col);
        }
    }

    private void showPhotoPickerBottomSheet() {
        String[] options = {"Camera", "Photo library", "Cancel"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Select Profile Photo")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cameraLauncher.launch(intent);
                    } else if (which == 1) {
                        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                        intent.setType("image/*");
                        galleryLauncher.launch(intent);
                    } else {
                        dialog.dismiss();
                    }
                })
                .show();
    }

    private void saveImageToInternalStorage(Uri uri) {
        try {
            InputStream is = requireContext().getContentResolver().openInputStream(uri);
            if (is != null) {
                File file = new File(requireContext().getFilesDir(), "profile_avatar_" + System.currentTimeMillis() + ".jpg");
                FileOutputStream fos = new FileOutputStream(file);
                byte[] buf = new byte[1024];
                int len;
                while ((len = is.read(buf)) > 0) {
                    fos.write(buf, 0, len);
                }
                fos.close();
                is.close();

                userSession.setUserPhoto(file.getAbsolutePath());
                userSession.save();
                loadUserData();
                Toast.makeText(requireContext(), "Profile photo updated", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Failed to load image", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveBitmapToInternalStorage(Bitmap bitmap) {
        try {
            File file = new File(requireContext().getFilesDir(), "profile_avatar_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.close();

            userSession.setUserPhoto(file.getAbsolutePath());
            userSession.save();
            loadUserData();
            Toast.makeText(requireContext(), "Profile photo updated", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Failed to save photo", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

// Updated for SpeakMate modular release
