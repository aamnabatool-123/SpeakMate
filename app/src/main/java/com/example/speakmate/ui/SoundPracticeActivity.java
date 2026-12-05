package com.example.speakmate.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivitySoundPracticeBinding;
import com.example.speakmate.model.SoundLesson;
import com.example.speakmate.model.SoundQuestion;
import com.example.speakmate.model.SpeakingEvaluationResult;
import com.example.speakmate.util.LocalSpeechEvaluator;
import com.example.speakmate.util.TextToSpeechHelper;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Full-Screen Activity running the 5 Portions x 6 Lessons (30 Lessons) curriculum
 * with clean headed list sections, lock/green completion badges, 5 working questions per lesson,
 * and reliable Got it -> Q1..Q5 progression.
 */
public class SoundPracticeActivity extends AppCompatActivity {

    private ActivitySoundPracticeBinding binding;
    private TextToSpeechHelper ttsHelper;
    private SharedPreferences soundPrefs;

    private final List<SoundLesson> allLessons = new ArrayList<>();
    private SoundLesson currentLesson;
    private int currentItemIndex = 0;
    private int totalScoreAccumulator = 0;
    private boolean isAnswered = false;

    private ActivityResultLauncher<Intent> speechRecognizerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySoundPracticeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);
        soundPrefs = getSharedPreferences("sound_practice_prefs", Context.MODE_PRIVATE);

        initCurriculumData();
        setupSpeechRecognizerLauncher();
        setupListeners();
        showLessonsListView();
    }

    private void initCurriculumData() {
        allLessons.clear();

        // =============================================================
        // PORTION 1: SOCIAL LIFE (Lessons 1 to 6)
        // =============================================================
        String p1 = "Portion 1: SOCIAL LIFE";
        allLessons.add(new SoundLesson("p1_l1", p1, "Lesson 1: Can you hear the difference between met & mate?", "LISTENING", "5 listening minimal pair questions.", isCompleted("p1_l1"),
                Arrays.asList(
                        new SoundQuestion("Listen & select met vs mate:", "met", "mate", 1, "Correct! 'mate' uses the /eɪ/ diphthong."),
                        new SoundQuestion("Select met vs mate:", "met", "mate", 0, "Correct! 'met' uses short /ɛ/."),
                        new SoundQuestion("Select bed vs bade:", "bed", "bade", 1, "Correct! 'bade' is /eɪ/."),
                        new SoundQuestion("Select debt vs date:", "debt", "date", 1, "Correct! 'date' glides /eɪ/."),
                        new SoundQuestion("Select men vs main:", "men", "main", 1, "Correct! 'main' is /eɪ/.")
                )));

        allLessons.add(new SoundLesson("p1_l2", p1, "Lesson 2: Social life words", "SPEAKING_WORDS", "Practice 5 core social life words.", isCompleted("p1_l2"),
                Arrays.asList(
                        new SoundQuestion("Pronounce word:", "mate", "", 0, "Practice /eɪ/ diphthong."),
                        new SoundQuestion("Pronounce word:", "met", "", 0, "Practice /ɛ/ vowel."),
                        new SoundQuestion("Pronounce word:", "friend", "", 0, "Clear /ɛ/ sound."),
                        new SoundQuestion("Pronounce word:", "date", "", 0, "Long /eɪ/ glide."),
                        new SoundQuestion("Pronounce word:", "bed", "", 0, "Relaxed /ɛ/.")
                )));

        allLessons.add(new SoundLesson("p1_l3", p1, "Lesson 3: Social life phrases", "SPEAKING_PHRASES", "Practice 5 social life phrases.", isCompleted("p1_l3"),
                Arrays.asList(
                        new SoundQuestion("Pronounce phrase:", "meet my mate", "", 0, "Smooth connection."),
                        new SoundQuestion("Pronounce phrase:", "met my friend", "", 0, "Clear consonants."),
                        new SoundQuestion("Pronounce phrase:", "let's catch up later", "", 0, "Natural pacing."),
                        new SoundQuestion("Pronounce phrase:", "see you at eight", "", 0, "Long vowels."),
                        new SoundQuestion("Pronounce phrase:", "plan a date", "", 0, "Crisp /æ/ and /eɪ/.")
                )));

        allLessons.add(new SoundLesson("p1_l4", p1, "Lesson 4: Stress these words", "WORD_STRESS", "Master syllable stress in social vocabulary.", isCompleted("p1_l4"),
                Arrays.asList(
                        new SoundQuestion("Stress word:", "roommate", "", 0, "ROOM-mate"),
                        new SoundQuestion("Stress word:", "everyone", "", 0, "EV-ery-one"),
                        new SoundQuestion("Stress word:", "understand", "", 0, "under-STAND"),
                        new SoundQuestion("Stress word:", "together", "", 0, "to-GETH-er"),
                        new SoundQuestion("Stress word:", "alone", "", 0, "a-LONE")
                )));

        allLessons.add(new SoundLesson("p1_l5", p1, "Lesson 5: Social life sentences", "SPEAKING_SENTENCES", "Practice 5 conversational social sentences.", isCompleted("p1_l5"),
                Arrays.asList(
                        new SoundQuestion("Pronounce sentence:", "I met my roommate yesterday", "", 0, "Clear past tense."),
                        new SoundQuestion("Pronounce sentence:", "Let's plan a date for Friday", "", 0, "Natural phrasing."),
                        new SoundQuestion("Pronounce sentence:", "I can't wait to see you again", "", 0, "Enthusiastic tone."),
                        new SoundQuestion("Pronounce sentence:", "Everyone is coming to the party", "", 0, "Smooth cadence."),
                        new SoundQuestion("Pronounce sentence:", "I understand what you said", "", 0, "Clear vowels.")
                )));

        allLessons.add(new SoundLesson("p1_l6", p1, "Lesson 6: Reconnecting with friends", "DIALOGUE_ROLEPLAY", "Role play dialogue turn-by-turn.", isCompleted("p1_l6"),
                Arrays.asList(
                        new SoundQuestion("Turn 1 (Say: 'I've been great! I just moved back.')", "I've been great! I just moved back.", "", 0, "Friendly tone."),
                        new SoundQuestion("Turn 2 (Say: 'Yes, let's plan a date this weekend.')", "Yes, let's plan a date this weekend.", "", 0, "Confident cadence."),
                        new SoundQuestion("Turn 3 (Say: 'See you at the cafe at eight.')", "See you at the cafe at eight.", "", 0, "Clear timing."),
                        new SoundQuestion("Turn 4 (Say: 'I can't wait to catch up.')", "I can't wait to catch up.", "", 0, "Warm expression."),
                        new SoundQuestion("Turn 5 (Say: 'Goodbye for now!')", "Goodbye for now!", "", 0, "Clear closing.")
                )));

        // =============================================================
        // PORTION 2: WORK (Lessons 7 to 12)
        // =============================================================
        String p2 = "Portion 2: WORK";
        allLessons.add(new SoundLesson("p2_l1", p2, "Lesson 1: Is it paid or pad?", "LISTENING", "5 work minimal pair questions.", isCompleted("p2_l1"),
                Arrays.asList(
                        new SoundQuestion("Select paid vs pad:", "paid", "pad", 0, "Correct! 'paid' is /eɪ/."),
                        new SoundQuestion("Select late vs let:", "late", "let", 0, "Correct! 'late' is /eɪ/."),
                        new SoundQuestion("Select mail vs Mel:", "mail", "Mel", 0, "Correct! 'mail' is /eɪ/."),
                        new SoundQuestion("Select sale vs sell:", "sale", "sell", 0, "Correct! 'sale' is /eɪ/."),
                        new SoundQuestion("Select test vs taste:", "test", "taste", 1, "Correct! 'taste' is /eɪ/.")
                )));

        allLessons.add(new SoundLesson("p2_l2", p2, "Lesson 2: Work words", "SPEAKING_WORDS", "Practice 5 professional work words.", isCompleted("p2_l2"),
                Arrays.asList(
                        new SoundQuestion("Pronounce word:", "paid", "", 0, "Clear /eɪ/."),
                        new SoundQuestion("Pronounce word:", "pad", "", 0, "Clear /æ/."),
                        new SoundQuestion("Pronounce word:", "late", "", 0, "Clear /eɪ/."),
                        new SoundQuestion("Pronounce word:", "mail", "", 0, "Clear /eɪ/."),
                        new SoundQuestion("Pronounce word:", "sale", "", 0, "Clear /eɪ/.")
                )));

        allLessons.add(new SoundLesson("p2_l3", p2, "Lesson 3: Work phrases", "SPEAKING_PHRASES", "Practice 5 professional work phrases.", isCompleted("p2_l3"),
                Arrays.asList(
                        new SoundQuestion("Pronounce phrase:", "get paid today", "", 0, "Professional tone."),
                        new SoundQuestion("Pronounce phrase:", "send an email", "", 0, "Smooth linking."),
                        new SoundQuestion("Pronounce phrase:", "check the plan", "", 0, "Clear vowels."),
                        new SoundQuestion("Pronounce phrase:", "late for the meeting", "", 0, "Steady pacing."),
                        new SoundQuestion("Pronounce phrase:", "finish the test", "", 0, "Crisp articulation.")
                )));

        allLessons.add(new SoundLesson("p2_l4", p2, "Lesson 4: Stress these job words", "WORD_STRESS", "Master syllable stress in job terms.", isCompleted("p2_l4"),
                Arrays.asList(
                        new SoundQuestion("Stress word:", "manager", "", 0, "MAN-a-ger"),
                        new SoundQuestion("Stress word:", "project", "", 0, "PRO-ject"),
                        new SoundQuestion("Stress word:", "deadline", "", 0, "DEAD-line"),
                        new SoundQuestion("Stress word:", "email", "", 0, "e-MAIL"),
                        new SoundQuestion("Stress word:", "report", "", 0, "re-PORT")
                )));

        allLessons.add(new SoundLesson("p2_l5", p2, "Lesson 5: Work sentences", "SPEAKING_SENTENCES", "Practice 5 professional work sentences.", isCompleted("p2_l5"),
                Arrays.asList(
                        new SoundQuestion("Pronounce sentence:", "I got paid late this month", "", 0, "Professional delivery."),
                        new SoundQuestion("Pronounce sentence:", "Please check the email I sent", "", 0, "Clear intonation."),
                        new SoundQuestion("Pronounce sentence:", "The meeting is at ten today", "", 0, "Precise timing."),
                        new SoundQuestion("Pronounce sentence:", "I need to finish this task", "", 0, "Confident cadence."),
                        new SoundQuestion("Pronounce sentence:", "Let's discuss the plan tomorrow", "", 0, "Professional flow.")
                )));

        allLessons.add(new SoundLesson("p2_l6", p2, "Lesson 6: Job search", "DIALOGUE_ROLEPLAY", "Roleplay job interview search.", isCompleted("p2_l6"),
                Arrays.asList(
                        new SoundQuestion("Turn 1 (Say: 'Yes, I'm excited about this role.')", "Yes, I'm excited about this role.", "", 0, "Enthusiastic tone."),
                        new SoundQuestion("Turn 2 (Say: 'I worked in sales for two years.')", "I worked in sales for two years.", "", 0, "Professional tone."),
                        new SoundQuestion("Turn 3 (Say: 'I can start next Monday.')", "I can start next Monday.", "", 0, "Clear readiness."),
                        new SoundQuestion("Turn 4 (Say: 'Thank you for the opportunity.')", "Thank you for the opportunity.", "", 0, "Polite delivery."),
                        new SoundQuestion("Turn 5 (Say: 'Have a wonderful day.')", "Have a wonderful day.", "", 0, "Warm closing.")
                )));

        // =============================================================
        // PORTION 3: EXERCISE (Lessons 13 to 18)
        // =============================================================
        String p3 = "Portion 3: EXERCISE";
        allLessons.add(new SoundLesson("p3_l1", p3, "Lesson 1: Similar words: rest & raced", "LISTENING", "5 exercise minimal pair questions.", isCompleted("p3_l1"),
                Arrays.asList(
                        new SoundQuestion("Select rest vs raced:", "rest", "raced", 1, "Correct! 'raced' is /eɪ/."),
                        new SoundQuestion("Select sweat vs sweet:", "sweat", "sweet", 1, "Correct! 'sweet' is /i:/."),
                        new SoundQuestion("Select set vs seat:", "set", "seat", 1, "Correct! 'seat' is /i:/."),
                        new SoundQuestion("Select run vs rain:", "run", "rain", 1, "Correct! 'rain' is /eɪ/."),
                        new SoundQuestion("Select gym vs game:", "gym", "game", 1, "Correct! 'game' is /eɪ/.")
                )));

        allLessons.add(new SoundLesson("p3_l2", p3, "Lesson 2: Exercise words", "SPEAKING_WORDS", "Practice 5 fitness words.", isCompleted("p3_l2"),
                Arrays.asList(
                        new SoundQuestion("Pronounce word:", "rest", "", 0, "Clear /ɛ/."),
                        new SoundQuestion("Pronounce word:", "raced", "", 0, "Clear /eɪ/."),
                        new SoundQuestion("Pronounce word:", "sweat", "", 0, "Clear /ɛ/."),
                        new SoundQuestion("Pronounce word:", "run", "", 0, "Clear /ʌ/."),
                        new SoundQuestion("Pronounce word:", "gym", "", 0, "Clear /ɪ/.")
                )));

        allLessons.add(new SoundLesson("p3_l3", p3, "Lesson 3: Exercise phrases", "SPEAKING_PHRASES", "Practice 5 fitness phrases.", isCompleted("p3_l3"),
                Arrays.asList(
                        new SoundQuestion("Pronounce phrase:", "take a rest", "", 0, "Relaxed tone."),
                        new SoundQuestion("Pronounce phrase:", "run every day", "", 0, "Steady rhythm."),
                        new SoundQuestion("Pronounce phrase:", "stretch your legs", "", 0, "Clear consonants."),
                        new SoundQuestion("Pronounce phrase:", "take a deep breath", "", 0, "Calm cadence."),
                        new SoundQuestion("Pronounce phrase:", "work out", "", 0, "Strong voicing.")
                )));

        allLessons.add(new SoundLesson("p3_l4", p3, "Lesson 4: Word stress: physical exercise", "WORD_STRESS", "Master stress in fitness terminology.", isCompleted("p3_l4"),
                Arrays.asList(
                        new SoundQuestion("Stress word:", "physical", "", 0, "PHY-si-cal"),
                        new SoundQuestion("Stress word:", "exercise", "", 0, "EX-er-cise"),
                        new SoundQuestion("Stress word:", "stretching", "", 0, "STRETCH-ing"),
                        new SoundQuestion("Stress word:", "running", "", 0, "RUN-ning"),
                        new SoundQuestion("Stress word:", "muscle", "", 0, "MUS-cle")
                )));

        allLessons.add(new SoundLesson("p3_l5", p3, "Lesson 5: Exercise sentences", "SPEAKING_SENTENCES", "Practice 5 fitness sentences.", isCompleted("p3_l5"),
                Arrays.asList(
                        new SoundQuestion("Pronounce sentence:", "I need to rest after my run", "", 0, "Calm cadence."),
                        new SoundQuestion("Pronounce sentence:", "Let's stretch before we exercise", "", 0, "Clear rhythm."),
                        new SoundQuestion("Pronounce sentence:", "I ran five kilometers today", "", 0, "Confident pacing."),
                        new SoundQuestion("Pronounce sentence:", "Take a deep breath and relax", "", 0, "Relaxed tone."),
                        new SoundQuestion("Pronounce sentence:", "Exercise makes me feel great", "", 0, "Energetic delivery.")
                )));

        allLessons.add(new SoundLesson("p3_l6", p3, "Lesson 6: Looking for a gym", "DIALOGUE_ROLEPLAY", "Roleplay gym inquiry.", isCompleted("p3_l6"),
                Arrays.asList(
                        new SoundQuestion("Turn 1 (Say: 'Welcome! Do you want a tour?')", "Welcome! Do you want a tour?", "", 0, "Welcoming tone."),
                        new SoundQuestion("Turn 2 (Say: 'Yes, we have classes at seven.')", "Yes, we have classes at seven.", "", 0, "Informative delivery."),
                        new SoundQuestion("Turn 3 (Say: 'Here is our schedule.')", "Here is our schedule.", "", 0, "Clear delivery."),
                        new SoundQuestion("Turn 4 (Say: 'Let me know if you have questions.')", "Let me know if you have questions.", "", 0, "Helpful tone."),
                        new SoundQuestion("Turn 5 (Say: 'Enjoy your workout!')", "Enjoy your workout!", "", 0, "Warm closing.")
                )));

        // =============================================================
        // PORTION 4: EDUCATION (Lessons 19 to 24)
        // =============================================================
        String p4 = "Portion 4: EDUCATION";
        allLessons.add(new SoundLesson("p4_l1", p4, "Lesson 1: Don't confuse test & taste", "LISTENING", "5 education minimal pair questions.", isCompleted("p4_l1"),
                Arrays.asList(
                        new SoundQuestion("Select test vs taste:", "test", "taste", 1, "Correct! 'taste' is /eɪ/."),
                        new SoundQuestion("Select class vs glass:", "class", "glass", 0, "Correct! 'class'."),
                        new SoundQuestion("Select pen vs pain:", "pen", "pain", 1, "Correct! 'pain' is /eɪ/."),
                        new SoundQuestion("Select lesson vs listen:", "lesson", "listen", 0, "Correct! 'lesson'."),
                        new SoundQuestion("Select exam vs aim:", "exam", "aim", 1, "Correct! 'aim' is /eɪ/.")
                )));

        allLessons.add(new SoundLesson("p4_l2", p4, "Lesson 2: Education words", "SPEAKING_WORDS", "Practice 5 academic words.", isCompleted("p4_l2"),
                Arrays.asList(
                        new SoundQuestion("Pronounce word:", "test", "", 0, "Clear /ɛ/."),
                        new SoundQuestion("Pronounce word:", "taste", "", 0, "Clear /eɪ/."),
                        new SoundQuestion("Pronounce word:", "class", "", 0, "Clear /æ/."),
                        new SoundQuestion("Pronounce word:", "grade", "", 0, "Clear /eɪ/."),
                        new SoundQuestion("Pronounce word:", "exam", "", 0, "Clear /æ/.")
                )));

        allLessons.add(new SoundLesson("p4_l3", p4, "Lesson 3: Education phrases", "SPEAKING_PHRASES", "Practice 5 academic phrases.", isCompleted("p4_l3"),
                Arrays.asList(
                        new SoundQuestion("Pronounce phrase:", "take a test", "", 0, "Clear consonants."),
                        new SoundQuestion("Pronounce phrase:", "study for exams", "", 0, "Academic tone."),
                        new SoundQuestion("Pronounce phrase:", "read the lesson", "", 0, "Smooth phrasing."),
                        new SoundQuestion("Pronounce phrase:", "go to class", "", 0, "Steady rhythm."),
                        new SoundQuestion("Pronounce phrase:", "ask the teacher", "", 0, "Clear delivery.")
                )));

        allLessons.add(new SoundLesson("p4_l4", p4, "Lesson 4: Can you stress semester?", "WORD_STRESS", "Master stress in academic terms.", isCompleted("p4_l4"),
                Arrays.asList(
                        new SoundQuestion("Stress word:", "semester", "", 0, "se-MES-ter"),
                        new SoundQuestion("Stress word:", "lesson", "", 0, "LES-son"),
                        new SoundQuestion("Stress word:", "student", "", 0, "STU-dent"),
                        new SoundQuestion("Stress word:", "teacher", "", 0, "TEA-cher"),
                        new SoundQuestion("Stress word:", "exam", "", 0, "e-XAM")
                )));

        allLessons.add(new SoundLesson("p4_l5", p4, "Lesson 5: Education sentences", "SPEAKING_SENTENCES", "Practice 5 academic sentences.", isCompleted("p4_l5"),
                Arrays.asList(
                        new SoundQuestion("Pronounce sentence:", "I have a test tomorrow", "", 0, "Academic clarity."),
                        new SoundQuestion("Pronounce sentence:", "I need to study for my exam", "", 0, "Focused tone."),
                        new SoundQuestion("Pronounce sentence:", "The teacher explained the lesson", "", 0, "Professional delivery."),
                        new SoundQuestion("Pronounce sentence:", "I got a good grade in class", "", 0, "Proud cadence."),
                        new SoundQuestion("Pronounce sentence:", "Learning English is fun", "", 0, "Positive tone.")
                )));

        allLessons.add(new SoundLesson("p4_l6", p4, "Lesson 6: Choosing classes", "DIALOGUE_ROLEPLAY", "Roleplay choosing courses.", isCompleted("p4_l6"),
                Arrays.asList(
                        new SoundQuestion("Turn 1 (Say: 'I'm taking English and Math.')", "I'm taking English and Math.", "", 0, "Clear articulation."),
                        new SoundQuestion("Turn 2 (Say: 'My teacher is Mr. James.')", "My teacher is Mr. James.", "", 0, "Confident delivery."),
                        new SoundQuestion("Turn 3 (Say: 'Classes start at nine.')", "Classes start at nine.", "", 0, "Precise timing."),
                        new SoundQuestion("Turn 4 (Say: 'I bought my textbooks.')", "I bought my textbooks.", "", 0, "Clear tone."),
                        new SoundQuestion("Turn 5 (Say: 'See you in class!')", "See you in class!", "", 0, "Friendly closing.")
                )));

        // =============================================================
        // PORTION 5: TRAVEL (Lessons 25 to 30)
        // =============================================================
        String p5 = "Portion 5: TRAVEL";
        allLessons.add(new SoundLesson("p5_l1", p5, "Lesson 1: Is it plan or plane?", "LISTENING", "5 travel minimal pair questions.", isCompleted("p5_l1"),
                Arrays.asList(
                        new SoundQuestion("Select plan vs plane:", "plan", "plane", 1, "Correct! 'plane' is /eɪ/."),
                        new SoundQuestion("Select bag vs beg:", "bag", "beg", 1, "Correct! 'beg' is /ɛ/."),
                        new SoundQuestion("Select land vs lend:", "land", "lend", 1, "Correct! 'lend' is /ɛ/."),
                        new SoundQuestion("Select hotel vs hate:", "hotel", "hate", 1, "Correct! 'hate' is /eɪ/."),
                        new SoundQuestion("Select map vs mop:", "map", "mop", 0, "Correct! 'map'.")
                )));

        allLessons.add(new SoundLesson("p5_l2", p5, "Lesson 2: Travel words", "SPEAKING_WORDS", "Practice 5 travel words.", isCompleted("p5_l2"),
                Arrays.asList(
                        new SoundQuestion("Pronounce word:", "plan", "", 0, "Clear /æ/."),
                        new SoundQuestion("Pronounce word:", "plane", "", 0, "Clear /eɪ/."),
                        new SoundQuestion("Pronounce word:", "bag", "", 0, "Clear /æ/."),
                        new SoundQuestion("Pronounce word:", "travel", "", 0, "Clear /æ/."),
                        new SoundQuestion("Pronounce word:", "hotel", "", 0, "Clear vowels.")
                )));

        allLessons.add(new SoundLesson("p5_l3", p5, "Lesson 3: Travel phrases", "SPEAKING_PHRASES", "Practice 5 travel phrases.", isCompleted("p5_l3"),
                Arrays.asList(
                        new SoundQuestion("Pronounce phrase:", "book a hotel", "", 0, "Clear articulation."),
                        new SoundQuestion("Pronounce phrase:", "catch a plane", "", 0, "Smooth diphthong."),
                        new SoundQuestion("Pronounce phrase:", "pack my bag", "", 0, "Crisp vowels."),
                        new SoundQuestion("Pronounce phrase:", "check the map", "", 0, "Steady rhythm."),
                        new SoundQuestion("Pronounce phrase:", "take a taxi", "", 0, "Clear delivery.")
                )));

        allLessons.add(new SoundLesson("p5_l4", p5, "Lesson 4: Stress hotel vacation words", "WORD_STRESS", "Master stress in travel terminology.", isCompleted("p5_l4"),
                Arrays.asList(
                        new SoundQuestion("Stress word:", "hotel", "", 0, "ho-TEL"),
                        new SoundQuestion("Stress word:", "vacation", "", 0, "va-CA-tion"),
                        new SoundQuestion("Stress word:", "travel", "", 0, "TRA-vel"),
                        new SoundQuestion("Stress word:", "airport", "", 0, "AIR-port"),
                        new SoundQuestion("Stress word:", "passport", "", 0, "PASS-port")
                )));

        allLessons.add(new SoundLesson("p5_l5", p5, "Lesson 5: Travel sentences", "SPEAKING_SENTENCES", "Practice 5 travel sentences.", isCompleted("p5_l5"),
                Arrays.asList(
                        new SoundQuestion("Pronounce sentence:", "I plan to travel next week", "", 0, "Excited cadence."),
                        new SoundQuestion("Pronounce sentence:", "We booked a hotel near the beach", "", 0, "Relaxed tone."),
                        new SoundQuestion("Pronounce sentence:", "The plane lands at eight", "", 0, "Precise timing."),
                        new SoundQuestion("Pronounce sentence:", "Please bring your passport", "", 0, "Clear instruction."),
                        new SoundQuestion("Pronounce sentence:", "Let's take a taxi to the airport", "", 0, "Confident delivery.")
                )));

        allLessons.add(new SoundLesson("p5_l6", p5, "Lesson 6: A relaxing trip", "DIALOGUE_ROLEPLAY", "Roleplay vacation discussion.", isCompleted("p5_l6"),
                Arrays.asList(
                        new SoundQuestion("Turn 1 (Say: 'I'm going to the beach.')", "I'm going to the beach.", "", 0, "Relaxed tone."),
                        new SoundQuestion("Turn 2 (Say: 'Yes, I need a break from work.')", "Yes, I need a break from work.", "", 0, "Relieved cadence."),
                        new SoundQuestion("Turn 3 (Say: 'The weather is amazing.')", "The weather is amazing.", "", 0, "Enthusiastic tone."),
                        new SoundQuestion("Turn 4 (Say: 'I will take lots of photos.')", "I will take lots of photos.", "", 0, "Clear phrasing."),
                        new SoundQuestion("Turn 5 (Say: 'Have a great trip!')", "Have a great trip!", "", 0, "Warm closing.")
                )));
    }

    private boolean isCompleted(String lessonId) {
        return soundPrefs.getBoolean(lessonId, false);
    }

    private void saveLessonCompleted(String lessonId) {
        soundPrefs.edit().putBoolean(lessonId, true).apply();
        for (SoundLesson l : allLessons) {
            if (l.getId().equals(lessonId)) {
                l.setCompleted(true);
            }
        }
    }

    private void setupSpeechRecognizerLauncher() {
        speechRecognizerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                        if (matches != null && !matches.isEmpty()) {
                            String spoken = matches.get(0);
                            handleSpokenEvaluation(spoken);
                        }
                    }
                }
        );
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> {
            if (binding.layoutQuestionPractice.getVisibility() == View.VISIBLE ||
                    binding.layoutLessonIntro.getVisibility() == View.VISIBLE ||
                    binding.layoutLessonCompleted.getVisibility() == View.VISIBLE ||
                    binding.layoutLessonRetry.getVisibility() == View.VISIBLE) {
                showLessonsListView();
            } else {
                finish();
            }
        });

        binding.btnStartNextLesson.setOnClickListener(v -> startNextIncompleteLesson());
        binding.btnGotIt.setOnClickListener(v -> startQuestionSession());

        binding.btnAudioNormal.setOnClickListener(v -> playCurrentAudio());
        binding.btnAudioSlow.setOnClickListener(v -> playCurrentAudio());

        binding.btnChoiceA.setOnClickListener(v -> handleListeningChoice(0));
        binding.btnChoiceB.setOnClickListener(v -> handleListeningChoice(1));

        binding.btnRecordMic.setOnClickListener(v -> launchSpeechRecognizer());
        binding.btnEvaluate.setOnClickListener(v -> handleManualEvaluation());

        binding.btnNextQuestion.setOnClickListener(v -> goToNextItem());
        binding.btnRetryLesson.setOnClickListener(v -> startLesson(allLessons.indexOf(currentLesson)));
        binding.btnShareStreak.setOnClickListener(v ->
                Toast.makeText(this, "Streak shared successfully! 🔥", Toast.LENGTH_SHORT).show());
        binding.btnFinishLesson.setOnClickListener(v -> showLessonsListView());
    }

    private void showLessonsListView() {
        binding.layoutLessonsList.setVisibility(View.VISIBLE);
        binding.layoutLessonIntro.setVisibility(View.GONE);
        binding.layoutQuestionPractice.setVisibility(View.GONE);
        binding.layoutLessonCompleted.setVisibility(View.GONE);
        binding.layoutLessonRetry.setVisibility(View.GONE);
        renderLessonsGroupedList();
    }

    private void renderLessonsGroupedList() {
        binding.containerLessonsList.removeAllViews();

        String currentPortion = "";
        for (int i = 0; i < allLessons.size(); i++) {
            SoundLesson lesson = allLessons.get(i);

            // Add clean header if portion changes
            if (!lesson.getPortionTitle().equals(currentPortion)) {
                currentPortion = lesson.getPortionTitle();
                TextView header = new TextView(this);
                LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                headerParams.setMargins(0, dpToPx(16), 0, dpToPx(8));
                header.setLayoutParams(headerParams);
                header.setText(currentPortion);
                header.setTextSize(14);
                header.setTextColor(getColor(R.color.cyan_glow));
                header.setTypeface(null, android.graphics.Typeface.BOLD);
                binding.containerLessonsList.addView(header);
            }

            View card = createLessonCardView(lesson, i);
            binding.containerLessonsList.addView(card);
        }
    }

    private View createLessonCardView(SoundLesson lesson, int index) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dpToPx(8));
        card.setLayoutParams(params);

        card.setCardBackgroundColor(getColor(R.color.bg_dark_card));
        card.setRadius(dpToPx(14));
        card.setStrokeWidth(dpToPx(1.5f));
        card.setStrokeColor(getColor(R.color.bg_dark_card_stroke));
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.HORIZONTAL);
        inner.setGravity(android.view.Gravity.CENTER_VERTICAL);
        inner.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));

        LinearLayout textLayout = new LinearLayout(this);
        textLayout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
        textLayout.setLayoutParams(textParams);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(lesson.getTitle());
        tvTitle.setTextSize(15);
        tvTitle.setTextColor(getColor(R.color.text_primary));
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        textLayout.addView(tvTitle);

        TextView tvDesc = new TextView(this);
        tvDesc.setText(lesson.getDescription());
        tvDesc.setTextSize(12);
        tvDesc.setTextColor(getColor(R.color.text_secondary));
        textLayout.addView(tvDesc);

        inner.addView(textLayout);

        TextView tvBadge = new TextView(this);
        tvBadge.setPadding(dpToPx(10), dpToPx(5), dpToPx(10), dpToPx(5));
        tvBadge.setTextSize(12);
        tvBadge.setTypeface(null, android.graphics.Typeface.BOLD);

        if (lesson.isCompleted()) {
            tvBadge.setText("Completed ✓");
            tvBadge.setBackgroundResource(R.drawable.bg_badge_fluent);
            tvBadge.setTextColor(getColor(R.color.badge_text_fluent));
        } else {
            tvBadge.setText("🔒 Start");
            tvBadge.setBackgroundResource(R.drawable.bg_pill_unselected);
            tvBadge.setTextColor(getColor(R.color.text_secondary));
        }
        inner.addView(tvBadge);

        card.addView(inner);
        card.setOnClickListener(v -> startLesson(index));
        return card;
    }

    private void startNextIncompleteLesson() {
        for (int i = 0; i < allLessons.size(); i++) {
            if (!allLessons.get(i).isCompleted()) {
                startLesson(i);
                return;
            }
        }
        startLesson(0);
    }

    private void startLesson(int index) {
        if (index < 0 || index >= allLessons.size()) return;
        currentLesson = allLessons.get(index);
        currentItemIndex = 0;
        totalScoreAccumulator = 0;

        binding.layoutLessonsList.setVisibility(View.GONE);
        binding.layoutLessonIntro.setVisibility(View.VISIBLE);
        binding.layoutQuestionPractice.setVisibility(View.GONE);
        binding.layoutLessonCompleted.setVisibility(View.GONE);
        binding.layoutLessonRetry.setVisibility(View.GONE);

        binding.tvIntroTitle.setText(currentLesson.getTitle());
        binding.tvIntroSubtitle.setText(currentLesson.getPortionTitle() + "\n\n" + currentLesson.getDescription() + "\n\nTap 'Got It, Start Practice' below to begin questions 1 through 5.");

        if (ttsHelper != null) {
            ttsHelper.speak("Starting " + currentLesson.getTitle() + ". " + currentLesson.getDescription());
        }
    }

    private void startQuestionSession() {
        binding.layoutLessonIntro.setVisibility(View.GONE);
        binding.layoutQuestionPractice.setVisibility(View.VISIBLE);
        loadCurrentItem();
    }

    private void loadCurrentItem() {
        if (currentLesson == null || currentLesson.getQuestions() == null) return;

        isAnswered = false;
        binding.layoutQuestionFeedback.setVisibility(View.GONE);
        binding.etManualInput.setText("");
        binding.tilManualInput.setError(null);

        SoundQuestion q = currentLesson.getQuestions().get(currentItemIndex);
        int totalItems = currentLesson.getQuestions().size();

        binding.progressBarQuestions.setMax(totalItems);
        binding.progressBarQuestions.setProgress(currentItemIndex + 1);
        binding.tvQuestionNumber.setText("Question " + (currentItemIndex + 1) + " of " + totalItems + " • " + currentLesson.getType());
        binding.tvQuestionPrompt.setText(q.getPromptText());

        boolean isListening = "LISTENING".equals(currentLesson.getType());
        if (isListening) {
            binding.layoutListeningChoices.setVisibility(View.VISIBLE);
            binding.layoutSpeakingInput.setVisibility(View.GONE);
            binding.btnAudioNormal.setVisibility(View.VISIBLE);
            binding.btnAudioSlow.setVisibility(View.VISIBLE);

            binding.btnChoiceA.setText(q.getWordA());
            binding.btnChoiceB.setText(q.getWordB());
            binding.btnChoiceA.setEnabled(true);
            binding.btnChoiceB.setEnabled(true);
            binding.btnChoiceA.setBackgroundColor(getColor(R.color.bg_dark_card));
            binding.btnChoiceB.setBackgroundColor(getColor(R.color.bg_dark_card));
            binding.btnChoiceA.setTextColor(getColor(R.color.text_primary));
            binding.btnChoiceB.setTextColor(getColor(R.color.text_primary));

            if (ttsHelper != null) {
                ttsHelper.speak(q.getPromptText() + ". Option A: " + q.getWordA() + ". Option B: " + q.getWordB());
            }
        } else {
            binding.layoutListeningChoices.setVisibility(View.GONE);
            binding.layoutSpeakingInput.setVisibility(View.VISIBLE);
            binding.btnAudioNormal.setVisibility(View.VISIBLE);
            binding.btnAudioSlow.setVisibility(View.GONE);

            binding.tilManualInput.setHint("Target: " + q.getWordA());
            if (ttsHelper != null) {
                ttsHelper.speak("Please pronounce: " + q.getWordA());
            }
        }
    }

    private void playCurrentAudio() {
        if (currentLesson == null || currentLesson.getQuestions() == null) return;
        SoundQuestion q = currentLesson.getQuestions().get(currentItemIndex);
        String target = "LISTENING".equals(currentLesson.getType()) ?
                (q.getCorrectAnswerIndex() == 0 ? q.getWordA() : q.getWordB()) : q.getWordA();
        if (ttsHelper != null) {
            ttsHelper.speak(target);
        }
    }

    private void handleListeningChoice(int selectedIndex) {
        if (isAnswered || currentLesson == null || currentLesson.getQuestions() == null) return;
        isAnswered = true;

        SoundQuestion q = currentLesson.getQuestions().get(currentItemIndex);
        boolean isCorrect = (selectedIndex == q.getCorrectAnswerIndex());
        int itemScore = isCorrect ? 100 : 0;
        totalScoreAccumulator += itemScore;

        if (isCorrect) {
            if (selectedIndex == 0) {
                binding.btnChoiceA.setBackgroundColor(getColor(R.color.score_green));
                binding.btnChoiceA.setTextColor(getColor(R.color.black));
            } else {
                binding.btnChoiceB.setBackgroundColor(getColor(R.color.score_green));
                binding.btnChoiceB.setTextColor(getColor(R.color.black));
            }
            binding.tvFeedbackMessage.setText("Score: 100% (Correct) • " + q.getExplanationTip());
        } else {
            if (selectedIndex == 0) {
                binding.btnChoiceA.setBackgroundColor(android.graphics.Color.parseColor("#EF4444"));
                binding.btnChoiceA.setTextColor(getColor(R.color.white));
            } else {
                binding.btnChoiceB.setBackgroundColor(android.graphics.Color.parseColor("#EF4444"));
                binding.btnChoiceB.setTextColor(getColor(R.color.white));
            }
            if (q.getCorrectAnswerIndex() == 0) {
                binding.btnChoiceA.setBackgroundColor(getColor(R.color.score_green));
            } else {
                binding.btnChoiceB.setBackgroundColor(getColor(R.color.score_green));
            }
            binding.tvFeedbackMessage.setText("Score: 0% (Incorrect) • " + q.getExplanationTip());
        }

        binding.btnChoiceA.setEnabled(false);
        binding.btnChoiceB.setEnabled(false);
        binding.layoutQuestionFeedback.setVisibility(View.VISIBLE);
    }

    private void launchSpeechRecognizer() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak clearly into the microphone...");
        try {
            speechRecognizerLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Speech recognition unavailable", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleSpokenEvaluation(String spokenText) {
        binding.etManualInput.setText(spokenText);
        evaluateResponseString(spokenText);
    }

    private void handleManualEvaluation() {
        String input = binding.etManualInput.getText() != null ?
                binding.etManualInput.getText().toString().trim() : "";
        if (input.isEmpty()) {
            binding.tilManualInput.setError("Please speak or enter text first");
            return;
        }
        binding.tilManualInput.setError(null);
        evaluateResponseString(input);
    }

    private void evaluateResponseString(String userSpeech) {
        if (isAnswered || currentLesson == null || currentLesson.getQuestions() == null) return;
        isAnswered = true;

        SoundQuestion q = currentLesson.getQuestions().get(currentItemIndex);
        String targetWord = q.getWordA();

        SpeakingEvaluationResult result = LocalSpeechEvaluator.evaluate(targetWord, userSpeech);
        int score = result.getOverallScore();
        totalScoreAccumulator += score;

        binding.tvFeedbackMessage.setText("Score: " + score + "% (" + result.getProficiencyLevel() + ") • " + result.getFeedbackNotes());
        binding.layoutQuestionFeedback.setVisibility(View.VISIBLE);

        if (ttsHelper != null) {
            ttsHelper.speak("Score " + score + " percent.");
        }
    }

    private void goToNextItem() {
        if (currentLesson == null || currentLesson.getQuestions() == null) return;

        currentItemIndex++;
        if (currentItemIndex < currentLesson.getQuestions().size()) {
            loadCurrentItem();
        } else {
            finishLessonSession();
        }
    }

    private void finishLessonSession() {
        int totalItems = currentLesson.getQuestions().size();
        int averageScore = totalItems > 0 ? (totalScoreAccumulator / totalItems) : 0;

        if (averageScore >= 50) {
            saveLessonCompleted(currentLesson.getId());
            showLessonCompletedScreen(averageScore);
        } else {
            showLessonRetryScreen(averageScore);
        }
    }

    private void showLessonCompletedScreen(int score) {
        binding.layoutQuestionPractice.setVisibility(View.GONE);
        binding.layoutLessonCompleted.setVisibility(View.VISIBLE);

        int xp = score / 2;
        binding.tvCompletedScoreSummary.setText("Average Score: " + score + "% • +" + xp + " XP Earned");

        if (ttsHelper != null) {
            ttsHelper.speak("Great Job! Lesson completed with " + score + " percent average score.");
        }
    }

    private void showLessonRetryScreen(int score) {
        binding.layoutQuestionPractice.setVisibility(View.GONE);
        binding.layoutLessonRetry.setVisibility(View.VISIBLE);
        binding.tvRetryScoreSummary.setText("Average Score: " + score + "% (Below 50%)");

        if (ttsHelper != null) {
            ttsHelper.speak("Score was " + score + " percent. Please practice again.");
        }
    }

    private int dpToPx(float dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ttsHelper != null) {
            ttsHelper.shutdown();
        }
    }
}
