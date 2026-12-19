package com.example.speakmate.repository;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.speakmate.model.UserProfile;
import com.example.speakmate.model.UserSession;
import com.example.speakmate.util.ProgressTracker;
import com.example.speakmate.util.Resource;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.List;

/**
 * Repository for managing user profile & onboarding preferences in Firestore
 * and local account-scoped SharedPreferences fallback.
 */
public class UserProfileRepository {

    private static final String PREF_BASE_NAME = "speakmate_user_prefs_";
    private static final String KEY_NATIVE_LANG = "native_lang";
    private static final String KEY_ENGLISH_LEVEL = "english_level";
    private static final String KEY_LEARNING_GOAL = "learning_goal";
    private static final String KEY_TOPICS = "topics_csv";
    private static final String KEY_LEARNING_FOCUS = "learning_focus";
    private static final String KEY_PRACTICE_PLAN = "practice_plan";
    private static final String KEY_REMINDERS = "reminders_enabled";
    private static final String KEY_ONBOARDING_DONE = "onboarding_done";

    private final FirebaseFirestore firestore;
    private final FirebaseAuth auth;
    private final SharedPreferences preferences;

    public UserProfileRepository(Context context) {
        UserSession.checkGuestReset(context);
        this.firestore = FirebaseFirestore.getInstance();
        this.auth = FirebaseAuth.getInstance();
        String accountKey = ProgressTracker.getAccountKey();
        this.preferences = context.getApplicationContext().getSharedPreferences(PREF_BASE_NAME + accountKey, Context.MODE_PRIVATE);
    }

    /**
     * Saves user onboarding profile to Firestore and local SharedPreferences.
     */
    public LiveData<Resource<UserProfile>> saveUserProfile(UserProfile profile) {
        MutableLiveData<Resource<UserProfile>> resultLiveData = new MutableLiveData<>();
        resultLiveData.setValue(Resource.loading());

        // 1. Save locally to SharedPreferences first (safe guest fallback)
        saveProfileLocally(profile);

        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            profile.setUid(user.getUid());
            profile.setEmail(user.getEmail());

            // 2. Save to Firestore users/{uid}
            firestore.collection("users")
                    .document(user.getUid())
                    .set(profile)
                    .addOnSuccessListener(aVoid -> resultLiveData.setValue(Resource.success(profile)))
                    .addOnFailureListener(e -> {
                        // Return local success even if remote sync fails
                        resultLiveData.setValue(Resource.success(profile));
                    });
        } else {
            // Guest mode profile saved locally
            profile.setUid("guest_user");
            resultLiveData.setValue(Resource.success(profile));
        }

        return resultLiveData;
    }

    /**
     * Retrieves saved profile from SharedPreferences.
     */
    public UserProfile getLocalUserProfile() {
        String nativeLang = preferences.getString(KEY_NATIVE_LANG, "English");
        String level = preferences.getString(KEY_ENGLISH_LEVEL, "B1 Intermediate");
        String goal = preferences.getString(KEY_LEARNING_GOAL, "Fluency & Pronunciation");
        String topicsCsv = preferences.getString(KEY_TOPICS, "Daily Life, Travel & Culture");
        String focus = preferences.getString(KEY_LEARNING_FOCUS, "Reducing Hesitation");
        String plan = preferences.getString(KEY_PRACTICE_PLAN, "10 mins/day");
        boolean reminders = preferences.getBoolean(KEY_REMINDERS, true);
        boolean done = preferences.getBoolean(KEY_ONBOARDING_DONE, false);

        List<String> topicsList = Arrays.asList(topicsCsv.split(",\\s*"));

        FirebaseUser currentUser = auth.getCurrentUser();
        String uid = currentUser != null ? currentUser.getUid() : "guest_user";
        String email = currentUser != null ? currentUser.getEmail() : "guest@speakmate.app";

        return new UserProfile(uid, email, nativeLang, level, goal, topicsList, focus, plan, reminders, done);
    }

    public boolean isOnboardingCompleted() {
        return preferences.getBoolean(KEY_ONBOARDING_DONE, false);
    }

    private void saveProfileLocally(UserProfile profile) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_NATIVE_LANG, profile.getNativeLanguage());
        editor.putString(KEY_ENGLISH_LEVEL, profile.getEnglishLevel());
        editor.putString(KEY_LEARNING_GOAL, profile.getLearningGoal());

        String topicsCsv = profile.getSelectedTopics() != null ?
                String.join(", ", profile.getSelectedTopics()) : "";
        editor.putString(KEY_TOPICS, topicsCsv);

        editor.putString(KEY_LEARNING_FOCUS, profile.getLearningFocus());
        editor.putString(KEY_PRACTICE_PLAN, profile.getDailyPracticePlan());
        editor.putBoolean(KEY_REMINDERS, profile.isRemindersEnabled());
        editor.putBoolean(KEY_ONBOARDING_DONE, true);
        editor.apply();
    }
}

// Updated for SpeakMate modular release
