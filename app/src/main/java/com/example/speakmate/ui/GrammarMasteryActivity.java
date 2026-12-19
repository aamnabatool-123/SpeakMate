package com.example.speakmate.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.R;
import com.example.speakmate.databinding.ActivityGrammarMasteryBinding;
import com.example.speakmate.util.TextToSpeechHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Full-Screen Activity for Master English Grammar featuring A1, A2, B1, B2, C levels,
 * Training session with Formula & Example + 3 Don't Say / Say cards, 10 Quiz questions per lesson,
 * marks summary, and "Start Next Lesson" flow.
 */
public class GrammarMasteryActivity extends AppCompatActivity {

    private ActivityGrammarMasteryBinding binding;
    private TextToSpeechHelper ttsHelper;
    private SharedPreferences grammarPrefs;

    private String currentLevel = "A1";
    private List<GrammarLesson> currentLevelLessons = new ArrayList<>();
    private GrammarLesson currentLesson;
    private int currentQuizIndex = 0;
    private int correctQuizAnswers = 0;
    private boolean isQuizAnswered = false;

    public static class GrammarDontSay {
        final String incorrect;
        final String correct;

        GrammarDontSay(String incorrect, String correct) {
            this.incorrect = incorrect;
            this.correct = correct;
        }
    }

    public static class GrammarQuizQuestion {
        final String prompt;
        final List<String> options;
        final String answer;

        GrammarQuizQuestion(String prompt, List<String> options, String answer) {
            this.prompt = prompt;
            this.options = options;
            this.answer = answer;
        }
    }

    public static class GrammarLesson {
        final String id;
        final String level;
        final String title;
        final String formula;
        final String example;
        final List<GrammarDontSay> dontSays;
        final List<GrammarQuizQuestion> quizQuestions;

        GrammarLesson(String id, String level, String title, String formula, String example,
                      List<GrammarDontSay> dontSays, List<GrammarQuizQuestion> quizQuestions) {
            this.id = id;
            this.level = level;
            this.title = title;
            this.formula = formula;
            this.example = example;
            this.dontSays = dontSays;
            this.quizQuestions = quizQuestions;
        }
    }

    private final List<GrammarLesson> allGrammarLessons = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGrammarMasteryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ttsHelper = new TextToSpeechHelper(this);
        grammarPrefs = getSharedPreferences("grammar_mastery_prefs", Context.MODE_PRIVATE);

        initAllGrammarCurriculum();
        setupListeners();
        selectLevel("A1", binding.btnLevelA1);
    }

    private void initAllGrammarCurriculum() {
        allGrammarLessons.clear();

        // =========================================================================
        // LEVEL A1 - BEGINNER (8 Lessons)
        // =========================================================================
        allGrammarLessons.add(new GrammarLesson("a1_1", "A1", "Can / Could - Abilities and skills",
                "Formula: Subject + can / could + Verb.", "Example: I can swim.",
                Arrays.asList(
                        new GrammarDontSay("❌ I can to swim.", "✅ I can swim."),
                        new GrammarDontSay("❌ She cans sing.", "✅ She can sing."),
                        new GrammarDontSay("❌ I could swims.", "✅ I could swim.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I ___ swim.", Arrays.asList("can", "cans", "to can"), "can"),
                        new GrammarQuizQuestion("She ___ sing well.", Arrays.asList("can", "cans", "can to"), "can"),
                        new GrammarQuizQuestion("___ you drive?", Arrays.asList("Can", "Cans", "Do can"), "Can"),
                        new GrammarQuizQuestion("He ___ play football when he was young.", Arrays.asList("could", "can", "cans"), "could"),
                        new GrammarQuizQuestion("A) I can swim. B) I can to swim.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) She cans dance. B) She can dance.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) They can play. B) They cans play.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("Arrange: [can / I / swim]", Arrays.asList("I can swim.", "Can I swim."), "I can swim."),
                        new GrammarQuizQuestion("Arrange: [sing / She / can]", Arrays.asList("She can sing.", "Can she sing."), "She can sing."),
                        new GrammarQuizQuestion("Arrange: [you / Can / help / me?]", Arrays.asList("Can you help me?", "You can help me?"), "Can you help me?")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("a1_2", "A1", "Past Simple - Events in the past",
                "Formula: Subject + Verb 2nd form.", "Example: I played yesterday.",
                Arrays.asList(
                        new GrammarDontSay("❌ I play yesterday.", "✅ I played yesterday."),
                        new GrammarDontSay("❌ She goed to school.", "✅ She went to school."),
                        new GrammarDontSay("❌ They didn't went.", "✅ They didn't go.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I ___ yesterday.", Arrays.asList("played", "play", "plays"), "played"),
                        new GrammarQuizQuestion("She ___ to school.", Arrays.asList("went", "go", "goes"), "went"),
                        new GrammarQuizQuestion("They ___ football.", Arrays.asList("played", "play", "playing"), "played"),
                        new GrammarQuizQuestion("He ___ not come.", Arrays.asList("did", "do", "does"), "did"),
                        new GrammarQuizQuestion("A) I played. B) I play yesterday.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) She goed. B) She went.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) They didn't go. B) They didn't went.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("Arrange: [played / I / yesterday]", Arrays.asList("I played yesterday.", "Yesterday I played."), "I played yesterday."),
                        new GrammarQuizQuestion("Arrange: [went / She / home]", Arrays.asList("She went home.", "Home she went."), "She went home."),
                        new GrammarQuizQuestion("Arrange: [did / not / He / come]", Arrays.asList("He did not come.", "Did he not come."), "He did not come.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("a1_3", "A1", "Plural Nouns - More than one",
                "Formula: Singular + s/es.", "Example: book -> books, box -> boxes.",
                Arrays.asList(
                        new GrammarDontSay("❌ Two book.", "✅ Two books."),
                        new GrammarDontSay("❌ Three childs.", "✅ Three children."),
                        new GrammarDontSay("❌ Many mans.", "✅ Many men.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("Two ___.", Arrays.asList("books", "book", "bookes"), "books"),
                        new GrammarQuizQuestion("Three ___.", Arrays.asList("children", "childs", "child"), "children"),
                        new GrammarQuizQuestion("Many ___.", Arrays.asList("men", "mans", "man"), "men"),
                        new GrammarQuizQuestion("One ___, two ___.", Arrays.asList("box / boxes", "box / box"), "box / boxes"),
                        new GrammarQuizQuestion("A) Two books. B) Two book.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) Three childs. B) Three children.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) Many mans. B) Many men.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [are / There / books / two]", Arrays.asList("There are two books.", "Two books there are."), "There are two books."),
                        new GrammarQuizQuestion("Arrange: [children / Three / playing]", Arrays.asList("Three children playing.", "Playing three children."), "Three children playing."),
                        new GrammarQuizQuestion("Arrange: [men / Many / here]", Arrays.asList("Many men here.", "Here many men."), "Many men here.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("a1_4", "A1", "Present Continuous - Actions happening now",
                "Formula: Subject + am/is/are + Verb-ing.", "Example: I am playing now.",
                Arrays.asList(
                        new GrammarDontSay("❌ I playing now.", "✅ I am playing now."),
                        new GrammarDontSay("❌ She is play.", "✅ She is playing."),
                        new GrammarDontSay("❌ They are go.", "✅ They are going.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I ___ now.", Arrays.asList("am playing", "playing", "play"), "am playing"),
                        new GrammarQuizQuestion("She ___ TV.", Arrays.asList("is watching", "watch", "watching"), "is watching"),
                        new GrammarQuizQuestion("They ___ football.", Arrays.asList("are playing", "is playing", "play"), "are playing"),
                        new GrammarQuizQuestion("He ___ now.", Arrays.asList("is sleeping", "sleep", "sleeping"), "is sleeping"),
                        new GrammarQuizQuestion("A) I am playing. B) I playing.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) She is play. B) She is playing.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) They are going. B) They are go.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("Arrange: [am / I / playing]", Arrays.asList("I am playing.", "Am I playing."), "I am playing."),
                        new GrammarQuizQuestion("Arrange: [is / She / reading]", Arrays.asList("She is reading.", "Is she reading."), "She is reading."),
                        new GrammarQuizQuestion("Arrange: [are / They / running]", Arrays.asList("They are running.", "Are they running."), "They are running.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("a1_5", "A1", "Present Simple - Daily habits",
                "Formula: I/You/We/They + Verb, He/She/It + Verb+s.", "Example: He plays.",
                Arrays.asList(
                        new GrammarDontSay("❌ He play.", "✅ He plays."),
                        new GrammarDontSay("❌ She don't like.", "✅ She doesn't like."),
                        new GrammarDontSay("❌ They goes.", "✅ They go.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("He ___ football.", Arrays.asList("plays", "play", "playing"), "plays"),
                        new GrammarQuizQuestion("She ___ tea.", Arrays.asList("doesn't like", "don't like", "not like"), "doesn't like"),
                        new GrammarQuizQuestion("They ___ to school.", Arrays.asList("go", "goes", "going"), "go"),
                        new GrammarQuizQuestion("I ___ in Lahore.", Arrays.asList("live", "lives", "living"), "live"),
                        new GrammarQuizQuestion("A) He plays. B) He play.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) She don't like. B) She doesn't like.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) They goes. B) They go.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [plays / He / football]", Arrays.asList("He plays football.", "Football he plays."), "He plays football."),
                        new GrammarQuizQuestion("Arrange: [doesn't / She / like / tea]", Arrays.asList("She doesn't like tea.", "Tea she doesn't like."), "She doesn't like tea."),
                        new GrammarQuizQuestion("Arrange: [go / They / school]", Arrays.asList("They go to school.", "School they go."), "They go to school.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("a1_6", "A1", "Questions - Yes/no + wh- questions",
                "Formula: Do/Does + Subject + Verb? / Wh + Do/Does + Subject + Verb?", "Example: Do you like tea? / Where do you live?",
                Arrays.asList(
                        new GrammarDontSay("❌ You like tea?", "✅ Do you like tea?"),
                        new GrammarDontSay("❌ Where you live?", "✅ Where do you live?"),
                        new GrammarDontSay("❌ Does she likes?", "✅ Does she like?")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("___ you like tea?", Arrays.asList("Do", "Does", "Are"), "Do"),
                        new GrammarQuizQuestion("___ she play?", Arrays.asList("Does", "Do", "Is"), "Does"),
                        new GrammarQuizQuestion("___ do you live?", Arrays.asList("Where", "When", "What"), "Where"),
                        new GrammarQuizQuestion("___ is your name?", Arrays.asList("What", "Where", "When"), "What"),
                        new GrammarQuizQuestion("A) Do you like? B) You like?", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) Where you live? B) Where do you live?", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) Does she like? B) Does she likes?", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("Arrange: [Do / you / like / tea?]", Arrays.asList("Do you like tea?", "You do like tea?"), "Do you like tea?"),
                        new GrammarQuizQuestion("Arrange: [Where / do / you / live?]", Arrays.asList("Where do you live?", "Where you do live?"), "Where do you live?"),
                        new GrammarQuizQuestion("Arrange: [What / is / your / name?]", Arrays.asList("What is your name?", "Name is what your?"), "What is your name?")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("a1_7", "A1", "There is / There are",
                "Formula: There is + singular, There are + plural.", "Example: There is a book / There are two books.",
                Arrays.asList(
                        new GrammarDontSay("❌ There is two books.", "✅ There are two books."),
                        new GrammarDontSay("❌ There are a pen.", "✅ There is a pen."),
                        new GrammarDontSay("❌ There is many people.", "✅ There are many people.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("___ a pen.", Arrays.asList("There is", "There are"), "There is"),
                        new GrammarQuizQuestion("___ two books.", Arrays.asList("There are", "There is"), "There are"),
                        new GrammarQuizQuestion("___ a teacher.", Arrays.asList("There is", "There are"), "There is"),
                        new GrammarQuizQuestion("___ many students.", Arrays.asList("There are", "There is"), "There are"),
                        new GrammarQuizQuestion("A) There is two books. B) There are two books.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) There is a pen. B) There are a pen.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) There is many people. B) There are many people.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [is / There / a / book]", Arrays.asList("There is a book.", "Book is there a."), "There is a book."),
                        new GrammarQuizQuestion("Arrange: [are / There / two / pens]", Arrays.asList("There are two pens.", "Two pens are there."), "There are two pens."),
                        new GrammarQuizQuestion("Arrange: [is / There / a / teacher]", Arrays.asList("There is a teacher.", "Teacher is there a."), "There is a teacher.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("a1_8", "A1", "Verb \"to be\" - I am / He is / They are",
                "Formula: I + am, He/She/It + is, You/We/They + are.", "Example: I am a teacher.",
                Arrays.asList(
                        new GrammarDontSay("❌ I is teacher.", "✅ I am teacher."),
                        new GrammarDontSay("❌ She are nurse.", "✅ She is nurse."),
                        new GrammarDontSay("❌ They is happy.", "✅ They are happy.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I ___ a teacher.", Arrays.asList("am", "is", "are"), "am"),
                        new GrammarQuizQuestion("She ___ a nurse.", Arrays.asList("is", "am", "are"), "is"),
                        new GrammarQuizQuestion("They ___ happy.", Arrays.asList("are", "is", "am"), "are"),
                        new GrammarQuizQuestion("He ___ a doctor.", Arrays.asList("is", "am", "are"), "is"),
                        new GrammarQuizQuestion("A) I am teacher. B) I is teacher.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) She are nurse. B) She is nurse.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) They is happy. B) They are happy.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [am / I / a / teacher]", Arrays.asList("I am a teacher.", "Teacher am I a."), "I am a teacher."),
                        new GrammarQuizQuestion("Arrange: [is / She / a / nurse]", Arrays.asList("She is a nurse.", "Nurse is she a."), "She is a nurse."),
                        new GrammarQuizQuestion("Arrange: [are / They / happy]", Arrays.asList("They are happy.", "Happy they are."), "They are happy.")
                )
        ));

        // =========================================================================
        // LEVEL A2 - ELEMENTARY (8 Lessons)
        // =========================================================================
        allGrammarLessons.add(new GrammarLesson("a2_1", "A2", "Comparatives",
                "Formula: Adjective + er + than / more + Adjective + than.", "Example: Ali is taller than Ahmed.",
                Arrays.asList(
                        new GrammarDontSay("❌ Ali is more taller than Ahmed.", "✅ Ali is taller than Ahmed."),
                        new GrammarDontSay("❌ She is beautifuler than me.", "✅ She is more beautiful than me."),
                        new GrammarDontSay("❌ This is gooder than that.", "✅ This is better than that.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("Ali is ___ than Ahmed.", Arrays.asList("taller", "more taller", "tallest"), "taller"),
                        new GrammarQuizQuestion("She is ___ beautiful than me.", Arrays.asList("more", "most", "er"), "more"),
                        new GrammarQuizQuestion("This is ___ than that.", Arrays.asList("better", "gooder", "best"), "better"),
                        new GrammarQuizQuestion("He is ___ than me.", Arrays.asList("stronger", "more stronger", "strongest"), "stronger"),
                        new GrammarQuizQuestion("A) Ali is more taller. B) Ali is taller.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) She is more beautiful. B) She is beautifuler.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) This is better. B) This is gooder.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("Arrange: [is / Ali / taller / than / Ahmed]", Arrays.asList("Ali is taller than Ahmed.", "Taller Ali is than Ahmed."), "Ali is taller than Ahmed."),
                        new GrammarQuizQuestion("Arrange: [is / She / more / beautiful]", Arrays.asList("She is more beautiful.", "More beautiful is she."), "She is more beautiful."),
                        new GrammarQuizQuestion("Arrange: [is / This / better / than / that]", Arrays.asList("This is better than that.", "Better is this than that."), "This is better than that.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("a2_2", "A2", "First Conditional",
                "Formula: If + Present Simple, will + Verb.", "Example: If it rains, I will stay home.",
                Arrays.asList(
                        new GrammarDontSay("❌ If it rains, I stay home.", "✅ If it rains, I will stay home."),
                        new GrammarDontSay("❌ If you study, you will passes.", "✅ If you study, you will pass."),
                        new GrammarDontSay("❌ If I will go, I will call.", "✅ If I go, I will call.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("If it rains, I ___ home.", Arrays.asList("will stay", "stay", "stays"), "will stay"),
                        new GrammarQuizQuestion("If you study, you ___ pass.", Arrays.asList("will", "would", "will passes"), "will"),
                        new GrammarQuizQuestion("If I go, I ___ call.", Arrays.asList("will", "would", "wills"), "will"),
                        new GrammarQuizQuestion("If she comes, we ___ happy.", Arrays.asList("will be", "be", "is"), "will be"),
                        new GrammarQuizQuestion("A) If it rains, I will stay. B) If it rains, I stay.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) If you study, you will passes. B) If you study, you will pass.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) If I will go. B) If I go.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [rains / If / it / will / I / stay]", Arrays.asList("If it rains, I will stay.", "I will stay if it rains."), "If it rains, I will stay."),
                        new GrammarQuizQuestion("Arrange: [study / If / you / will / pass]", Arrays.asList("If you study, you will pass.", "You will pass if you study."), "If you study, you will pass."),
                        new GrammarQuizQuestion("Arrange: [go / If / I / will / call]", Arrays.asList("If I go, I will call.", "I will call if I go."), "If I go, I will call.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("a2_3", "A2", "Future with 'be going to'",
                "Formula: Subject + am/is/are + going to + Verb.", "Example: I am going to study.",
                Arrays.asList(
                        new GrammarDontSay("❌ I going to study.", "✅ I am going to study."),
                        new GrammarDontSay("❌ She is going to studies.", "✅ She is going to study."),
                        new GrammarDontSay("❌ They are going to goes.", "✅ They are going to go.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I ___ study.", Arrays.asList("am going to", "going to", "am go"), "am going to"),
                        new GrammarQuizQuestion("She ___ study.", Arrays.asList("is going to", "are going to", "am going to"), "is going to"),
                        new GrammarQuizQuestion("They ___ go.", Arrays.asList("are going to", "is going to", "am going to"), "are going to"),
                        new GrammarQuizQuestion("He ___ play.", Arrays.asList("is going to", "are going to", "am going to"), "is going to"),
                        new GrammarQuizQuestion("A) I going to study. B) I am going to study.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) She is going to study. B) She is going to studies.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) They are going to go. B) They are going to goes.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("Arrange: [am / I / going / to / study]", Arrays.asList("I am going to study.", "Going to study am I."), "I am going to study."),
                        new GrammarQuizQuestion("Arrange: [is / She / going / to / play]", Arrays.asList("She is going to play.", "Going to play is she."), "She is going to play."),
                        new GrammarQuizQuestion("Arrange: [are / They / going / to / go]", Arrays.asList("They are going to go.", "Going to go are they."), "They are going to go.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("a2_4", "A2", "Questions with 'How much / How many'",
                "Formula: How much + uncountable, How many + countable.", "Example: How much water? / How many books?",
                Arrays.asList(
                        new GrammarDontSay("❌ How many water?", "✅ How much water?"),
                        new GrammarDontSay("❌ How much books?", "✅ How many books?"),
                        new GrammarDontSay("❌ How many money?", "✅ How much money?")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("___ water?", Arrays.asList("How much", "How many"), "How much"),
                        new GrammarQuizQuestion("___ books?", Arrays.asList("How many", "How much"), "How many"),
                        new GrammarQuizQuestion("___ money?", Arrays.asList("How much", "How many"), "How much"),
                        new GrammarQuizQuestion("___ students?", Arrays.asList("How many", "How much"), "How many"),
                        new GrammarQuizQuestion("A) How many water? B) How much water?", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) How much books? B) How many books?", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) How many money? B) How much money?", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [much / How / water?]", Arrays.asList("How much water?", "Water how much?"), "How much water?"),
                        new GrammarQuizQuestion("Arrange: [many / How / books?]", Arrays.asList("How many books?", "Books how many?"), "How many books?"),
                        new GrammarQuizQuestion("Arrange: [much / How / money?]", Arrays.asList("How much money?", "Money how much?"), "How much money?")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("a2_5", "A2", "Present Perfect Simple",
                "Formula: Subject + have/has + Verb 3rd form.", "Example: I have finished.",
                Arrays.asList(
                        new GrammarDontSay("❌ I have finish.", "✅ I have finished."),
                        new GrammarDontSay("❌ She has went.", "✅ She has gone."),
                        new GrammarDontSay("❌ They have ate.", "✅ They have eaten.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I ___ finished.", Arrays.asList("have", "has", "had"), "have"),
                        new GrammarQuizQuestion("She ___ gone.", Arrays.asList("has", "have", "had"), "has"),
                        new GrammarQuizQuestion("They ___ eaten.", Arrays.asList("have", "has", "had"), "have"),
                        new GrammarQuizQuestion("He ___ seen.", Arrays.asList("has", "have", "had"), "has"),
                        new GrammarQuizQuestion("A) I have finish. B) I have finished.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) She has went. B) She has gone.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) They have ate. B) They have eaten.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [have / I / finished]", Arrays.asList("I have finished.", "Finished I have."), "I have finished."),
                        new GrammarQuizQuestion("Arrange: [has / She / gone]", Arrays.asList("She has gone.", "Gone has she."), "She has gone."),
                        new GrammarQuizQuestion("Arrange: [have / They / eaten]", Arrays.asList("They have eaten.", "Eaten they have."), "They have eaten.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("a2_6", "A2", "Second Conditional",
                "Formula: If + Past Simple, would + Verb.", "Example: If I had money, I would travel.",
                Arrays.asList(
                        new GrammarDontSay("❌ If I had money, I will travel.", "✅ If I had money, I would travel."),
                        new GrammarDontSay("❌ If I would have money, I would travel.", "✅ If I had money, I would travel."),
                        new GrammarDontSay("❌ If she was rich, she would buys.", "✅ If she was rich, she would buy.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("If I had money, I ___ travel.", Arrays.asList("would", "will", "woulds"), "would"),
                        new GrammarQuizQuestion("If she was rich, she ___ buy.", Arrays.asList("would", "will", "woulds"), "would"),
                        new GrammarQuizQuestion("If he came, we ___ happy.", Arrays.asList("would be", "will be", "woulds be"), "would be"),
                        new GrammarQuizQuestion("If I were you, I ___ study.", Arrays.asList("would", "will", "woulds"), "would"),
                        new GrammarQuizQuestion("A) If I had money, I will travel. B) If I had money, I would travel.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) If I would have money. B) If I had money.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) She would buys. B) She would buy.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [had / If / I / money / would / travel]", Arrays.asList("If I had money, I would travel.", "I would travel if I had money."), "If I had money, I would travel."),
                        new GrammarQuizQuestion("Arrange: [was / If / she / rich / would / buy]", Arrays.asList("If she was rich, she would buy.", "She would buy if she was rich."), "If she was rich, she would buy."),
                        new GrammarQuizQuestion("Arrange: [were / If / I / you / would / study]", Arrays.asList("If I were you, I would study.", "I would study if I were you."), "If I were you, I would study.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("a2_7", "A2", "Superlatives",
                "Formula: the + Adjective + est / the most + Adjective.", "Example: He is the tallest.",
                Arrays.asList(
                        new GrammarDontSay("❌ He is tallest.", "✅ He is the tallest."),
                        new GrammarDontSay("❌ She is the most beautifullest.", "✅ She is the most beautiful."),
                        new GrammarDontSay("❌ This is the goodest.", "✅ This is the best.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("He is ___ tallest.", Arrays.asList("the", "a", "an"), "the"),
                        new GrammarQuizQuestion("She is ___ beautiful.", Arrays.asList("the most", "most", "more"), "the most"),
                        new GrammarQuizQuestion("This is ___ best.", Arrays.asList("the", "a", "an"), "the"),
                        new GrammarQuizQuestion("It is ___ biggest.", Arrays.asList("the", "a", "an"), "the"),
                        new GrammarQuizQuestion("A) He is tallest. B) He is the tallest.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) She is the most beautiful. B) She is the most beautifullest.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) This is the goodest. B) This is the best.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [is / He / the / tallest]", Arrays.asList("He is the tallest.", "Tallest he is the."), "He is the tallest."),
                        new GrammarQuizQuestion("Arrange: [is / She / the / most / beautiful]", Arrays.asList("She is the most beautiful.", "Most beautiful is she the."), "She is the most beautiful."),
                        new GrammarQuizQuestion("Arrange: [is / This / the / best]", Arrays.asList("This is the best.", "Best is this the."), "This is the best.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("a2_8", "A2", "Future with 'will'",
                "Formula: Subject + will + Verb.", "Example: I will help you.",
                Arrays.asList(
                        new GrammarDontSay("❌ I will helps you.", "✅ I will help you."),
                        new GrammarDontSay("❌ She wills come.", "✅ She will come."),
                        new GrammarDontSay("❌ They will to go.", "✅ They will go.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I ___ help you.", Arrays.asList("will", "wills", "will to"), "will"),
                        new GrammarQuizQuestion("She ___ come.", Arrays.asList("will", "wills", "will to"), "will"),
                        new GrammarQuizQuestion("They ___ go.", Arrays.asList("will", "wills", "will to"), "will"),
                        new GrammarQuizQuestion("He ___ call.", Arrays.asList("will", "wills", "will to"), "will"),
                        new GrammarQuizQuestion("A) I will helps. B) I will help.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) She wills come. B) She will come.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) They will to go. B) They will go.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [will / I / help / you]", Arrays.asList("I will help you.", "Help you I will."), "I will help you."),
                        new GrammarQuizQuestion("Arrange: [will / She / come]", Arrays.asList("She will come.", "Come will she."), "She will come."),
                        new GrammarQuizQuestion("Arrange: [will / They / go]", Arrays.asList("They will go.", "Go they will."), "They will go.")
                )
        ));

        // =========================================================================
        // LEVEL B1 - INTERMEDIATE (8 Lessons)
        // =========================================================================
        allGrammarLessons.add(new GrammarLesson("b1_1", "B1", "Have to, need, ought to",
                "Formula: Subject + have to / need to / ought to + Verb.", "Example: I have to go.",
                Arrays.asList(
                        new GrammarDontSay("❌ I have to goes.", "✅ I have to go."),
                        new GrammarDontSay("❌ She needs to studies.", "✅ She needs to study."),
                        new GrammarDontSay("❌ You ought to to go.", "✅ You ought to go.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I ___ go.", Arrays.asList("have to", "has to", "have to goes"), "have to"),
                        new GrammarQuizQuestion("She ___ study.", Arrays.asList("needs to", "need to", "needs to studies"), "needs to"),
                        new GrammarQuizQuestion("You ___ go.", Arrays.asList("ought to", "ought to to", "ought"), "ought to"),
                        new GrammarQuizQuestion("He ___ work.", Arrays.asList("has to", "have to", "has to works"), "has to"),
                        new GrammarQuizQuestion("A) I have to goes. B) I have to go.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) She needs to study. B) She needs to studies.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) You ought to to go. B) You ought to go.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [have / I / to / go]", Arrays.asList("I have to go.", "Go to have I."), "I have to go."),
                        new GrammarQuizQuestion("Arrange: [needs / She / to / study]", Arrays.asList("She needs to study.", "Study to needs she."), "She needs to study."),
                        new GrammarQuizQuestion("Arrange: [ought / You / to / go]", Arrays.asList("You ought to go.", "Go to ought you."), "You ought to go.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("b1_2", "B1", "The Passive",
                "Formula: Subject + be + Verb 3rd form.", "Example: The book was written.",
                Arrays.asList(
                        new GrammarDontSay("❌ The book was wrote.", "✅ The book was written."),
                        new GrammarDontSay("❌ The house is build.", "✅ The house is built."),
                        new GrammarDontSay("❌ English is spoke.", "✅ English is spoken.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("The book ___ written.", Arrays.asList("was", "were", "is wrote"), "was"),
                        new GrammarQuizQuestion("The house ___ built.", Arrays.asList("is", "are", "is build"), "is"),
                        new GrammarQuizQuestion("English ___ spoken.", Arrays.asList("is", "are", "is spoke"), "is"),
                        new GrammarQuizQuestion("The car ___ washed.", Arrays.asList("was", "were", "was wash"), "was"),
                        new GrammarQuizQuestion("A) The book was wrote. B) The book was written.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) The house is built. B) The house is build.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) English is spoke. B) English is spoken.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [was / book / The / written]", Arrays.asList("The book was written.", "Written was the book."), "The book was written."),
                        new GrammarQuizQuestion("Arrange: [is / house / The / built]", Arrays.asList("The house is built.", "Built is the house."), "The house is built."),
                        new GrammarQuizQuestion("Arrange: [is / English / spoken]", Arrays.asList("English is spoken.", "Spoken is English."), "English is spoken.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("b1_3", "B1", "Past Perfect Simple",
                "Formula: Subject + had + Verb 3rd form.", "Example: I had finished before he came.",
                Arrays.asList(
                        new GrammarDontSay("❌ I had finish.", "✅ I had finished."),
                        new GrammarDontSay("❌ She had went.", "✅ She had gone."),
                        new GrammarDontSay("❌ They had ate.", "✅ They had eaten.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I ___ finished before he came.", Arrays.asList("had", "have", "has"), "had"),
                        new GrammarQuizQuestion("She ___ gone before.", Arrays.asList("had", "has", "have"), "had"),
                        new GrammarQuizQuestion("They ___ eaten before.", Arrays.asList("had", "have", "has"), "had"),
                        new GrammarQuizQuestion("He ___ seen before.", Arrays.asList("had", "has", "have"), "had"),
                        new GrammarQuizQuestion("A) I had finish. B) I had finished.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) She had went. B) She had gone.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) They had ate. B) They had eaten.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [had / I / finished]", Arrays.asList("I had finished.", "Finished I had."), "I had finished."),
                        new GrammarQuizQuestion("Arrange: [had / She / gone]", Arrays.asList("She had gone.", "Gone she had."), "She had gone."),
                        new GrammarQuizQuestion("Arrange: [had / They / eaten]", Arrays.asList("They had eaten.", "Eaten they had."), "They had eaten.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("b1_4", "B1", "Past Perfect Continuous",
                "Formula: Subject + had been + Verb-ing.", "Example: I had been waiting for 2 hours.",
                Arrays.asList(
                        new GrammarDontSay("❌ I had been wait.", "✅ I had been waiting."),
                        new GrammarDontSay("❌ She had been play.", "✅ She had been playing."),
                        new GrammarDontSay("❌ They had being working.", "✅ They had been working.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I ___ waiting.", Arrays.asList("had been", "have been", "had being"), "had been"),
                        new GrammarQuizQuestion("She ___ playing.", Arrays.asList("had been", "has been", "had being"), "had been"),
                        new GrammarQuizQuestion("They ___ working.", Arrays.asList("had been", "have been", "had being"), "had been"),
                        new GrammarQuizQuestion("He ___ studying.", Arrays.asList("had been", "has been", "had being"), "had been"),
                        new GrammarQuizQuestion("A) I had been wait. B) I had been waiting.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) She had been play. B) She had been playing.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) They had being working. B) They had been working.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [had / I / been / waiting]", Arrays.asList("I had been waiting.", "Waiting I had been."), "I had been waiting."),
                        new GrammarQuizQuestion("Arrange: [had / She / been / playing]", Arrays.asList("She had been playing.", "Playing she had been."), "She had been playing."),
                        new GrammarQuizQuestion("Arrange: [had / They / been / working]", Arrays.asList("They had been working.", "Working they had been."), "They had been working.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("b1_5", "B1", "Phrasal Verbs",
                "Formula: Verb + Preposition.", "Example: give up = stop, look after = take care, turn on = start.",
                Arrays.asList(
                        new GrammarDontSay("❌ Give up smoking is hard.", "✅ Give up = stop."),
                        new GrammarDontSay("❌ Look after = look behind.", "✅ Look after = take care of."),
                        new GrammarDontSay("❌ Turn on = turn off.", "✅ Turn on = start, Turn off = stop.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("Give up means ___.", Arrays.asList("stop", "start", "go"), "stop"),
                        new GrammarQuizQuestion("Look after means ___.", Arrays.asList("take care", "look behind", "go"), "take care"),
                        new GrammarQuizQuestion("Turn on means ___.", Arrays.asList("start", "stop", "go"), "start"),
                        new GrammarQuizQuestion("Pick up means ___.", Arrays.asList("lift", "drop", "stop"), "lift"),
                        new GrammarQuizQuestion("A) Give up = stop. B) Give up = start.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) Look after = look behind. B) Look after = take care.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) Turn on = start. B) Turn on = stop.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("Arrange: [up / Give / smoking]", Arrays.asList("Give up smoking.", "Smoking give up."), "Give up smoking."),
                        new GrammarQuizQuestion("Arrange: [after / Look / baby]", Arrays.asList("Look after baby.", "Baby look after."), "Look after baby."),
                        new GrammarQuizQuestion("Arrange: [on / Turn / light]", Arrays.asList("Turn on light.", "Light turn on."), "Turn on light.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("b1_6", "B1", "Questions - Advanced",
                "Formula: Question Tag / Indirect Questions.", "Example: You like tea, don't you? / Do you know where he lives?",
                Arrays.asList(
                        new GrammarDontSay("❌ You like tea, do you?", "✅ You like tea, don't you?"),
                        new GrammarDontSay("❌ Do you know where does he live?", "✅ Do you know where he lives?"),
                        new GrammarDontSay("❌ She is nice, is she?", "✅ She is nice, isn't she?")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("You like tea, ___?", Arrays.asList("don't you", "do you", "isn't you"), "don't you"),
                        new GrammarQuizQuestion("She is nice, ___?", Arrays.asList("isn't she", "is she", "doesn't she"), "isn't she"),
                        new GrammarQuizQuestion("Do you know where he ___?", Arrays.asList("lives", "does live", "live"), "lives"),
                        new GrammarQuizQuestion("He is tall, ___?", Arrays.asList("isn't he", "is he", "doesn't he"), "isn't he"),
                        new GrammarQuizQuestion("A) You like tea, do you? B) You like tea, don't you?", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) Do you know where does he live? B) Do you know where he lives?", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) She is nice, is she? B) She is nice, isn't she?", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [like / You / tea / don't / you?]", Arrays.asList("You like tea, don't you?", "Don't you like tea?"), "You like tea, don't you?"),
                        new GrammarQuizQuestion("Arrange: [know / Do / you / where / he / lives?]", Arrays.asList("Do you know where he lives?", "Where does he live do you know?"), "Do you know where he lives?"),
                        new GrammarQuizQuestion("Arrange: [is / She / nice / isn't / she?]", Arrays.asList("She is nice, isn't she?", "Isn't she nice is she?"), "She is nice, isn't she?")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("b1_7", "B1", "Relative Clauses",
                "Formula: Noun + who/which/that + Verb.", "Example: The man who lives here is my uncle.",
                Arrays.asList(
                        new GrammarDontSay("❌ The man lives here is my uncle.", "✅ The man who lives here is my uncle."),
                        new GrammarDontSay("❌ The book which is on table is mine.", "✅ The book which is on the table is mine."),
                        new GrammarDontSay("❌ The girl that she is my friend.", "✅ The girl who is my friend.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("The man ___ lives here is my uncle.", Arrays.asList("who", "which", "what"), "who"),
                        new GrammarQuizQuestion("The book ___ is on table is mine.", Arrays.asList("which", "who", "what"), "which"),
                        new GrammarQuizQuestion("The girl ___ is my friend.", Arrays.asList("who", "which", "what"), "who"),
                        new GrammarQuizQuestion("The car ___ is red is mine.", Arrays.asList("that", "who", "what"), "that"),
                        new GrammarQuizQuestion("A) The man lives here. B) The man who lives here is my uncle.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) The book which is on table. B) The book which is on the table.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) The girl that she is. B) The girl who is my friend.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [man / The / who / lives / here]", Arrays.asList("The man who lives here.", "Here lives the man who."), "The man who lives here."),
                        new GrammarQuizQuestion("Arrange: [book / The / which / is / mine]", Arrays.asList("The book which is mine.", "Mine is the book which."), "The book which is mine."),
                        new GrammarQuizQuestion("Arrange: [girl / The / who / is / my / friend]", Arrays.asList("The girl who is my friend.", "Friend my is the girl who."), "The girl who is my friend.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("b1_8", "B1", "Third Conditional",
                "Formula: If + had + Verb 3rd, would have + Verb 3rd.", "Example: If I had studied, I would have passed.",
                Arrays.asList(
                        new GrammarDontSay("❌ If I studied, I would have passed.", "✅ If I had studied, I would have passed."),
                        new GrammarDontSay("❌ If I had studied, I would passed.", "✅ If I had studied, I would have passed."),
                        new GrammarDontSay("❌ If she had came, I would have met.", "✅ If she had come, I would have met.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("If I ___ studied, I would have passed.", Arrays.asList("had", "have", "has"), "had"),
                        new GrammarQuizQuestion("If she ___ come, I would have met.", Arrays.asList("had", "has", "have"), "had"),
                        new GrammarQuizQuestion("I ___ have passed.", Arrays.asList("would", "will", "woulds"), "would"),
                        new GrammarQuizQuestion("If he ___ gone, he would have seen.", Arrays.asList("had", "has", "have"), "had"),
                        new GrammarQuizQuestion("A) If I studied. B) If I had studied, I would have passed.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) I would passed. B) I would have passed.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) If she had came. B) If she had come.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [had / If / I / studied / would / have / passed]", Arrays.asList("If I had studied, I would have passed.", "Passed would have I if had studied."), "If I had studied, I would have passed."),
                        new GrammarQuizQuestion("Arrange: [had / If / she / come / would / have / met]", Arrays.asList("If she had come, I would have met.", "Met would have I if she had come."), "If she had come, I would have met."),
                        new GrammarQuizQuestion("Arrange: [had / If / he / gone / would / have / seen]", Arrays.asList("If he had gone, he would have seen.", "Seen would have he if had gone."), "If he had gone, he would have seen.")
                )
        ));

        // =========================================================================
        // LEVEL B2 - UPPER INTERMEDIATE (8 Lessons)
        // =========================================================================
        allGrammarLessons.add(new GrammarLesson("b2_1", "B2", "Cleft Sentences",
                "Formula: It is/was + ... + that/who...", "Example: It was Ali who helped me.",
                Arrays.asList(
                        new GrammarDontSay("❌ Ali helped me.", "✅ It was Ali who helped me."),
                        new GrammarDontSay("❌ It was Ali helped me.", "✅ It was Ali who helped me."),
                        new GrammarDontSay("❌ It is yesterday I met.", "✅ It was yesterday that I met him.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("___ was Ali who helped me.", Arrays.asList("It", "This", "That"), "It"),
                        new GrammarQuizQuestion("It was Ali ___ helped me.", Arrays.asList("who", "which", "what"), "who"),
                        new GrammarQuizQuestion("It was yesterday ___ I met him.", Arrays.asList("that", "who", "which"), "that"),
                        new GrammarQuizQuestion("It is ___ that I want.", Arrays.asList("this", "that", "who"), "this"),
                        new GrammarQuizQuestion("A) Ali helped me. B) It was Ali who helped me.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) It was Ali helped me. B) It was Ali who helped me.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) It is yesterday I met. B) It was yesterday that I met him.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [was / It / Ali / who / helped]", Arrays.asList("It was Ali who helped.", "Helped who was it Ali."), "It was Ali who helped."),
                        new GrammarQuizQuestion("Arrange: [was / It / yesterday / that / met]", Arrays.asList("It was yesterday that I met.", "Met I that yesterday was it."), "It was yesterday that I met."),
                        new GrammarQuizQuestion("Arrange: [is / It / this / that / want]", Arrays.asList("It is this that I want.", "Want I that this is it."), "It is this that I want.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("b2_2", "B2", "Conditionals - All Types",
                "Formula: Mixed conditionals.", "Example: If I had studied, I would be rich now.",
                Arrays.asList(
                        new GrammarDontSay("❌ If I had studied, I will be rich.", "✅ If I had studied, I would be rich now."),
                        new GrammarDontSay("❌ If I study, I would pass.", "✅ If I study, I will pass."),
                        new GrammarDontSay("❌ If I would study, I would pass.", "✅ If I studied, I would pass.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("If I ___ studied, I would be rich.", Arrays.asList("had", "have", "has"), "had"),
                        new GrammarQuizQuestion("If I study, I ___ pass.", Arrays.asList("will", "would", "woulds"), "will"),
                        new GrammarQuizQuestion("If I studied, I ___ pass.", Arrays.asList("would", "will", "woulds"), "would"),
                        new GrammarQuizQuestion("If she comes, we ___ happy.", Arrays.asList("will be", "would be", "wills be"), "will be"),
                        new GrammarQuizQuestion("A) If I had studied, I will be rich. B) If I had studied, I would be rich.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) If I study, I would pass. B) If I study, I will pass.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) If I would study. B) If I studied.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [had / If / I / studied / would / be / rich]", Arrays.asList("If I had studied, I would be rich.", "Rich would be I if had studied."), "If I had studied, I would be rich."),
                        new GrammarQuizQuestion("Arrange: [study / If / I / will / pass]", Arrays.asList("If I study, I will pass.", "Pass will I if study."), "If I study, I will pass."),
                        new GrammarQuizQuestion("Arrange: [studied / If / I / would / pass]", Arrays.asList("If I studied, I would pass.", "Pass would I if studied."), "If I studied, I would pass.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("b2_3", "B2", "Few, a few, little, a little, none of",
                "Formula: few/a few + countable, little/a little + uncountable.", "Example: I have few friends / little water.",
                Arrays.asList(
                        new GrammarDontSay("❌ I have little friends.", "✅ I have few friends."),
                        new GrammarDontSay("❌ I have few water.", "✅ I have little water."),
                        new GrammarDontSay("❌ None of them is here.", "✅ None of them are here.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I have ___ friends.", Arrays.asList("few", "little", "a little"), "few"),
                        new GrammarQuizQuestion("I have ___ water.", Arrays.asList("little", "few", "a few"), "little"),
                        new GrammarQuizQuestion("I have ___ money.", Arrays.asList("a little", "a few", "few"), "a little"),
                        new GrammarQuizQuestion("___ of them are here.", Arrays.asList("None", "No", "Not"), "None"),
                        new GrammarQuizQuestion("A) I have little friends. B) I have few friends.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) I have few water. B) I have little water.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) I have a few money. B) I have a little money.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [have / I / few / friends]", Arrays.asList("I have few friends.", "Friends few have I."), "I have few friends."),
                        new GrammarQuizQuestion("Arrange: [have / I / little / water]", Arrays.asList("I have little water.", "Water little have I."), "I have little water."),
                        new GrammarQuizQuestion("Arrange: [of / None / them / are / here]", Arrays.asList("None of them are here.", "Here are none of them."), "None of them are here.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("b2_4", "B2", "Future Perfect Simple",
                "Formula: Subject + will have + Verb 3rd.", "Example: I will have finished by 5pm.",
                Arrays.asList(
                        new GrammarDontSay("❌ I will have finish.", "✅ I will have finished."),
                        new GrammarDontSay("❌ She will has gone.", "✅ She will have gone."),
                        new GrammarDontSay("❌ They will have ate.", "✅ They will have eaten.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I ___ finished by 5pm.", Arrays.asList("will have", "will has", "will have finish"), "will have"),
                        new GrammarQuizQuestion("She ___ gone by then.", Arrays.asList("will have", "will has", "will have go"), "will have"),
                        new GrammarQuizQuestion("They ___ eaten by then.", Arrays.asList("will have", "will has", "will have eat"), "will have"),
                        new GrammarQuizQuestion("He ___ seen by then.", Arrays.asList("will have", "will has", "will have see"), "will have"),
                        new GrammarQuizQuestion("A) I will have finish. B) I will have finished.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) She will has gone. B) She will have gone.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) They will have ate. B) They will have eaten.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [will / I / have / finished]", Arrays.asList("I will have finished.", "Finished have will I."), "I will have finished."),
                        new GrammarQuizQuestion("Arrange: [will / She / have / gone]", Arrays.asList("She will have gone.", "Gone have will she."), "She will have gone."),
                        new GrammarQuizQuestion("Arrange: [will / They / have / eaten]", Arrays.asList("They will have eaten.", "Eaten have will they."), "They will have eaten.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("b2_5", "B2", "Future Perfect Continuous",
                "Formula: Subject + will have been + Verb-ing.", "Example: I will have been working for 2 hours.",
                Arrays.asList(
                        new GrammarDontSay("❌ I will have been work.", "✅ I will have been working."),
                        new GrammarDontSay("❌ She will have being working.", "✅ She will have been working."),
                        new GrammarDontSay("❌ They will has been working.", "✅ They will have been working.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I ___ working for 2 hours.", Arrays.asList("will have been", "will has been", "will have being"), "will have been"),
                        new GrammarQuizQuestion("She ___ playing.", Arrays.asList("will have been", "will has been", "will have being"), "will have been"),
                        new GrammarQuizQuestion("They ___ studying.", Arrays.asList("will have been", "will has been", "will have being"), "will have been"),
                        new GrammarQuizQuestion("He ___ waiting.", Arrays.asList("will have been", "will has been", "will have being"), "will have been"),
                        new GrammarQuizQuestion("A) I will have been work. B) I will have been working.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) She will have being working. B) She will have been working.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) They will has been working. B) They will have been working.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [will / I / have / been / working]", Arrays.asList("I will have been working.", "Working been have will I."), "I will have been working."),
                        new GrammarQuizQuestion("Arrange: [will / She / have / been / playing]", Arrays.asList("She will have been playing.", "Playing been have will she."), "She will have been playing."),
                        new GrammarQuizQuestion("Arrange: [will / They / have / been / studying]", Arrays.asList("They will have been studying.", "Studying been have will they."), "They will have been studying.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("b2_6", "B2", "Linking Words",
                "Formula: However, Therefore, Moreover, Although, Because.", "Example: Although he was sick, he came.",
                Arrays.asList(
                        new GrammarDontSay("❌ He is rich, but he is happy.", "✅ He is rich, however he is not happy."),
                        new GrammarDontSay("❌ Because he was sick, but he came.", "✅ Although he was sick, he came."),
                        new GrammarDontSay("❌ I like tea, therefore I like coffee.", "✅ I like tea, moreover I like coffee.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("He was sick, ___ he came.", Arrays.asList("although", "because", "therefore"), "although"),
                        new GrammarQuizQuestion("I studied hard, ___ I passed.", Arrays.asList("therefore", "however", "although"), "therefore"),
                        new GrammarQuizQuestion("He is rich, ___ he is not happy.", Arrays.asList("however", "because", "moreover"), "however"),
                        new GrammarQuizQuestion("I like tea, ___ I like coffee.", Arrays.asList("moreover", "because", "although"), "moreover"),
                        new GrammarQuizQuestion("A) Because he was sick, but he came. B) Although he was sick, he came.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) I studied, therefore I passed. B) I studied, however I passed.", Arrays.asList("A", "B"), "A"),
                        new GrammarQuizQuestion("A) He is rich, but he is not happy. B) He is rich, however he is not happy.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [was / Although / he / sick / came]", Arrays.asList("Although he was sick, he came.", "Came he although sick was."), "Although he was sick, he came."),
                        new GrammarQuizQuestion("Arrange: [studied / I / therefore / passed]", Arrays.asList("I studied, therefore I passed.", "Passed therefore I studied."), "I studied, therefore I passed."),
                        new GrammarQuizQuestion("Arrange: [is / He / rich / however / not / happy]", Arrays.asList("He is rich, however he is not happy.", "Happy not however rich he is."), "He is rich, however he is not happy.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("b2_7", "B2", "Verb Constructions",
                "Formula: Verb + to Verb / Verb + Verb-ing.", "Example: I want to go. / I enjoy swimming.",
                Arrays.asList(
                        new GrammarDontSay("❌ I want going.", "✅ I want to go."),
                        new GrammarDontSay("❌ I enjoy to swim.", "✅ I enjoy swimming."),
                        new GrammarDontSay("❌ She decided to going.", "✅ She decided to go.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I want ___.", Arrays.asList("to go", "going", "go"), "to go"),
                        new GrammarQuizQuestion("I enjoy ___.", Arrays.asList("swimming", "to swim", "swim"), "swimming"),
                        new GrammarQuizQuestion("She decided ___.", Arrays.asList("to go", "going", "go"), "to go"),
                        new GrammarQuizQuestion("He stopped ___.", Arrays.asList("smoking", "to smoke", "smoke"), "smoking"),
                        new GrammarQuizQuestion("A) I want going. B) I want to go.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) I enjoy to swim. B) I enjoy swimming.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) She decided to going. B) She decided to go.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [want / I / to / go]", Arrays.asList("I want to go.", "Go to want I."), "I want to go."),
                        new GrammarQuizQuestion("Arrange: [enjoy / I / swimming]", Arrays.asList("I enjoy swimming.", "Swimming enjoy I."), "I enjoy swimming."),
                        new GrammarQuizQuestion("Arrange: [decided / She / to / go]", Arrays.asList("She decided to go.", "Go to decided she."), "She decided to go.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("b2_8", "B2", "'Would rather'",
                "Formula: Subject + would rather + Verb.", "Example: I would rather stay home.",
                Arrays.asList(
                        new GrammarDontSay("❌ I would rather to stay.", "✅ I would rather stay."),
                        new GrammarDontSay("❌ She would rather goes.", "✅ She would rather go."),
                        new GrammarDontSay("❌ They would rather to go.", "✅ They would rather go.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I ___ stay home.", Arrays.asList("would rather", "would rather to", "woulds rather"), "would rather"),
                        new GrammarQuizQuestion("She ___ go.", Arrays.asList("would rather", "would rather to", "woulds rather"), "would rather"),
                        new GrammarQuizQuestion("They ___ play.", Arrays.asList("would rather", "would rather to", "woulds rather"), "would rather"),
                        new GrammarQuizQuestion("He ___ sleep.", Arrays.asList("would rather", "would rather to", "woulds rather"), "would rather"),
                        new GrammarQuizQuestion("A) I would rather to stay. B) I would rather stay.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) She would rather goes. B) She would rather go.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) They would rather to go. B) They would rather go.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [would / I / rather / stay]", Arrays.asList("I would rather stay.", "Stay rather would I."), "I would rather stay."),
                        new GrammarQuizQuestion("Arrange: [would / She / rather / go]", Arrays.asList("She would rather go.", "Go rather would she."), "She would rather go."),
                        new GrammarQuizQuestion("Arrange: [would / They / rather / play]", Arrays.asList("They would rather play.", "Play rather would they."), "They would rather play.")
                )
        ));

        // =========================================================================
        // LEVEL C - ADVANCED (3 Lessons)
        // =========================================================================
        allGrammarLessons.add(new GrammarLesson("c_1", "C", "Advanced Conditional Structures",
                "Formula: Had I known, I would have... / Should you need... / Were I to...", "Example: Had I known, I would have come.",
                Arrays.asList(
                        new GrammarDontSay("❌ If I had known, I would have came.", "✅ Had I known, I would have come."),
                        new GrammarDontSay("❌ If you need help, call me.", "✅ Should you need help, call me."),
                        new GrammarDontSay("❌ If I was to go, I would go.", "✅ Were I to go, I would go.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("___ I known, I would have come.", Arrays.asList("Had", "If", "Have"), "Had"),
                        new GrammarQuizQuestion("___ you need help, call me.", Arrays.asList("Should", "If", "Would"), "Should"),
                        new GrammarQuizQuestion("___ I to go, I would go.", Arrays.asList("Were", "Was", "If"), "Were"),
                        new GrammarQuizQuestion("Had I known, I ___ come.", Arrays.asList("would have", "will have", "would"), "would have"),
                        new GrammarQuizQuestion("A) If I had known, I would have came. B) Had I known, I would have come.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) If you need help, call me. B) Should you need help, call me.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) If I was to go. B) Were I to go.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [Had / I / known / would / have / come]", Arrays.asList("Had I known, I would have come.", "Come have would I had known."), "Had I known, I would have come."),
                        new GrammarQuizQuestion("Arrange: [Should / you / need / help / call]", Arrays.asList("Should you need help, call me.", "Call help need you should."), "Should you need help, call me."),
                        new GrammarQuizQuestion("Arrange: [Were / I / to / go / would / go]", Arrays.asList("Were I to go, I would go.", "Go would I to were i."), "Were I to go, I would go.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("c_2", "C", "Advanced Passive Constructions",
                "Formula: It is said that... / He is believed to... / Having been...", "Example: He is said to be rich.",
                Arrays.asList(
                        new GrammarDontSay("❌ People say he is rich.", "✅ He is said to be rich."),
                        new GrammarDontSay("❌ It is believe that...", "✅ It is believed that..."),
                        new GrammarDontSay("❌ Having been finished, he left.", "✅ Having finished, he left.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("He ___ to be rich.", Arrays.asList("is said", "is say", "is said to"), "is said"),
                        new GrammarQuizQuestion("It ___ believed that...", Arrays.asList("is", "are", "is believe"), "is"),
                        new GrammarQuizQuestion("___ finished, he left.", Arrays.asList("Having", "Have", "Had"), "Having"),
                        new GrammarQuizQuestion("She ___ thought to be smart.", Arrays.asList("is", "are", "is think"), "is"),
                        new GrammarQuizQuestion("A) People say he is rich. B) He is said to be rich.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) It is believe that. B) It is believed that.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) Having been finished, he left. B) Having finished, he left.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [is / He / said / to / be / rich]", Arrays.asList("He is said to be rich.", "Rich be to said is he."), "He is said to be rich."),
                        new GrammarQuizQuestion("Arrange: [is / It / believed / that]", Arrays.asList("It is believed that.", "That believed is it."), "It is believed that."),
                        new GrammarQuizQuestion("Arrange: [Having / finished / he / left]", Arrays.asList("Having finished, he left.", "Left he finished having."), "Having finished, he left.")
                )
        ));

        allGrammarLessons.add(new GrammarLesson("c_3", "C", "Advanced Verb Constructions",
                "Formula: To have done, Having done, To be doing.", "Example: I am delighted to have met you.",
                Arrays.asList(
                        new GrammarDontSay("❌ I am happy to meet you.", "✅ I am delighted to have met you."),
                        new GrammarDontSay("❌ Having finish, he left.", "✅ Having finished, he left."),
                        new GrammarDontSay("❌ I regret to tell you.", "✅ I regret telling you.")
                ),
                Arrays.asList(
                        new GrammarQuizQuestion("I am delighted ___ met you.", Arrays.asList("to have", "to has", "to have meet"), "to have"),
                        new GrammarQuizQuestion("___ finished, he left.", Arrays.asList("Having", "Have", "Had"), "Having"),
                        new GrammarQuizQuestion("I regret ___ you.", Arrays.asList("telling", "to tell", "tell"), "telling"),
                        new GrammarQuizQuestion("I am happy ___ you.", Arrays.asList("to have met", "to meet", "to met"), "to have met"),
                        new GrammarQuizQuestion("A) I am happy to meet you. B) I am delighted to have met you.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) Having finish, he left. B) Having finished, he left.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("A) I regret to tell you. B) I regret telling you.", Arrays.asList("A", "B"), "B"),
                        new GrammarQuizQuestion("Arrange: [am / I / delighted / to / have / met]", Arrays.asList("I am delighted to have met.", "Met have to delighted am I."), "I am delighted to have met."),
                        new GrammarQuizQuestion("I am happy ___ you.", Arrays.asList("to have met", "to meet", "to met"), "to have met"),
                        new GrammarQuizQuestion("Arrange: [Having / finished / he / left]", Arrays.asList("Having finished, he left.", "Left he finished having."), "Having finished, he left.")
                )
        ));
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> {
            if (binding.layoutQuizSession.getVisibility() == View.VISIBLE ||
                    binding.layoutTrainingSession.getVisibility() == View.VISIBLE ||
                    binding.layoutLessonCompleted.getVisibility() == View.VISIBLE) {
                showTopicsListView();
            } else {
                finish();
            }
        });

        binding.btnLevelA1.setOnClickListener(v -> selectLevel("A1", binding.btnLevelA1));
        binding.btnLevelA2.setOnClickListener(v -> selectLevel("A2", binding.btnLevelA2));
        binding.btnLevelB1.setOnClickListener(v -> selectLevel("B1", binding.btnLevelB1));
        binding.btnLevelB2.setOnClickListener(v -> selectLevel("B2", binding.btnLevelB2));
        binding.btnLevelC.setOnClickListener(v -> selectLevel("C", binding.btnLevelC));

        binding.btnStartQuiz.setOnClickListener(v -> startQuizSession());
        binding.btnNextQuizQuestion.setOnClickListener(v -> advanceQuizQuestion());
        binding.btnStartNextGrammarLesson.setOnClickListener(v -> startNextLesson());
    }

    private void selectLevel(String level, TextView selectedTab) {
        this.currentLevel = level;
        resetTabStyles();

        selectedTab.setBackgroundResource(R.drawable.bg_pill_selected);
        selectedTab.setTextColor(getColor(R.color.white));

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
            t.setTextColor(getColor(R.color.text_primary));
        }
    }

    private void renderTopicsForLevel(String level) {
        binding.containerGrammarTopics.removeAllViews();
        showTopicsListView();

        currentLevelLessons.clear();
        for (GrammarLesson lesson : allGrammarLessons) {
            if (lesson.level.equalsIgnoreCase(level)) {
                currentLevelLessons.add(lesson);
            }
        }

        for (int i = 0; i < currentLevelLessons.size(); i++) {
            GrammarLesson lesson = currentLevelLessons.get(i);
            View card = createLessonCardView(lesson, i);
            binding.containerGrammarTopics.addView(card);
        }
    }

    private View createLessonCardView(GrammarLesson lesson, int index) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dpToPx(12));
        card.setLayoutParams(params);

        card.setCardBackgroundColor(getColor(R.color.bg_dark_card));
        card.setRadius(dpToPx(16));
        card.setStrokeWidth(dpToPx(1.5f));
        card.setStrokeColor(getColor(R.color.bg_dark_card_stroke));
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));

        boolean completed = grammarPrefs.getBoolean(lesson.id, false);

        TextView tvTag = new TextView(this);
        tvTag.setText(lesson.level + " • Lesson " + (index + 1) + (completed ? " (Completed ✓)" : ""));
        tvTag.setTextSize(12);
        tvTag.setTextColor(completed ? getColor(R.color.score_green) : getColor(R.color.cyan_glow));
        tvTag.setTypeface(null, android.graphics.Typeface.BOLD);
        inner.addView(tvTag);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(lesson.title);
        tvTitle.setTextSize(16);
        tvTitle.setTextColor(getColor(R.color.text_primary));
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        tvTitle.setPadding(0, dpToPx(4), 0, dpToPx(2));
        inner.addView(tvTitle);

        TextView tvFormula = new TextView(this);
        tvFormula.setText(lesson.formula);
        tvFormula.setTextSize(13);
        tvFormula.setTextColor(getColor(R.color.text_secondary));
        inner.addView(tvFormula);

        card.addView(inner);
        card.setOnClickListener(v -> startTrainingSession(lesson));
        return card;
    }

    private void showTopicsListView() {
        binding.layoutTopicsList.setVisibility(View.VISIBLE);
        binding.layoutTrainingSession.setVisibility(View.GONE);
        binding.layoutQuizSession.setVisibility(View.GONE);
        binding.layoutLessonCompleted.setVisibility(View.GONE);
    }

    private void startTrainingSession(GrammarLesson lesson) {
        currentLesson = lesson;
        binding.layoutTopicsList.setVisibility(View.GONE);
        binding.layoutTrainingSession.setVisibility(View.VISIBLE);
        binding.layoutQuizSession.setVisibility(View.GONE);
        binding.layoutLessonCompleted.setVisibility(View.GONE);

        binding.tvTrainingTitle.setText(lesson.title);
        binding.tvTrainingFormula.setText(lesson.formula);
        binding.tvTrainingExample.setText(lesson.example);

        renderDontSayCards(lesson.dontSays);

        if (ttsHelper != null) {
            ttsHelper.speak("Training: " + lesson.title + ". " + lesson.formula + ". " + lesson.example);
        }
    }

    private void renderDontSayCards(List<GrammarDontSay> dontSays) {
        binding.containerDontSayCards.removeAllViews();
        for (GrammarDontSay ds : dontSays) {
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, dpToPx(10));
            card.setLayoutParams(params);
            card.setCardBackgroundColor(getColor(R.color.bg_dark_card));
            card.setRadius(dpToPx(14));
            card.setStrokeWidth(dpToPx(1.5f));
            card.setStrokeColor(getColor(R.color.bg_dark_card_stroke));
            card.setClickable(true);
            card.setFocusable(true);

            LinearLayout inner = new LinearLayout(this);
            inner.setOrientation(LinearLayout.VERTICAL);
            inner.setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(14));

            TextView tvWrong = new TextView(this);
            tvWrong.setText(ds.incorrect);
            tvWrong.setTextSize(14);
            tvWrong.setTextColor(android.graphics.Color.parseColor("#EF4444"));
            tvWrong.setTypeface(null, android.graphics.Typeface.BOLD);
            inner.addView(tvWrong);

            TextView tvRight = new TextView(this);
            tvRight.setText(ds.correct);
            tvRight.setTextSize(14);
            tvRight.setTextColor(getColor(R.color.score_green));
            tvRight.setTypeface(null, android.graphics.Typeface.BOLD);
            tvRight.setPadding(0, dpToPx(4), 0, 0);
            inner.addView(tvRight);

            card.addView(inner);
            card.setOnClickListener(v -> {
                if (ttsHelper != null) {
                    ttsHelper.speak("Incorrect: " + ds.incorrect.replace("❌", "") + ". Correct: " + ds.correct.replace("✅", ""));
                }
            });

            binding.containerDontSayCards.addView(card);
        }
    }

    private void startQuizSession() {
        if (currentLesson == null || currentLesson.quizQuestions.isEmpty()) return;
        currentQuizIndex = 0;
        correctQuizAnswers = 0;

        binding.layoutTrainingSession.setVisibility(View.GONE);
        binding.layoutQuizSession.setVisibility(View.VISIBLE);
        loadQuizQuestion();
    }

    private void loadQuizQuestion() {
        if (currentLesson == null || currentQuizIndex >= currentLesson.quizQuestions.size()) {
            finishQuizSession();
            return;
        }

        isQuizAnswered = false;
        binding.layoutQuizFeedback.setVisibility(View.GONE);

        GrammarQuizQuestion q = currentLesson.quizQuestions.get(currentQuizIndex);
        int total = currentLesson.quizQuestions.size();

        binding.progressBarQuiz.setMax(total);
        binding.progressBarQuiz.setProgress(currentQuizIndex + 1);
        binding.tvQuizProgressCount.setText("Question " + (currentQuizIndex + 1) + " of " + total);
        binding.tvQuizQuestionPrompt.setText(q.prompt);

        binding.containerQuizOptions.removeAllViews();
        for (String option : q.options) {
            MaterialButton btnOpt = new MaterialButton(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dpToPx(52)
            );
            params.setMargins(0, 0, 0, dpToPx(10));
            btnOpt.setLayoutParams(params);
            btnOpt.setBackgroundColor(getColor(R.color.bg_dark_card));
            btnOpt.setTextColor(getColor(R.color.text_primary));
            btnOpt.setText(option);
            btnOpt.setCornerRadius(dpToPx(12));

            btnOpt.setOnClickListener(v -> handleQuizAnswer(option, btnOpt, q));
            binding.containerQuizOptions.addView(btnOpt);
        }

        if (ttsHelper != null) {
            ttsHelper.speak(q.prompt);
        }
    }

    private void handleQuizAnswer(String selectedOption, MaterialButton selectedBtn, GrammarQuizQuestion q) {
        if (isQuizAnswered) return;
        isQuizAnswered = true;

        boolean isCorrect = selectedOption.equalsIgnoreCase(q.answer);
        if (isCorrect) {
            correctQuizAnswers++;
            selectedBtn.setBackgroundColor(getColor(R.color.score_green));
            selectedBtn.setTextColor(getColor(R.color.black));
            binding.tvQuizFeedbackText.setText("Correct! • Score: 100%");
            binding.tvQuizFeedbackText.setTextColor(getColor(R.color.score_green));
            if (ttsHelper != null) {
                ttsHelper.speak("Correct!");
            }
        } else {
            selectedBtn.setBackgroundColor(android.graphics.Color.parseColor("#EF4444"));
            selectedBtn.setTextColor(getColor(R.color.white));
            // Highlight correct button green
            for (int i = 0; i < binding.containerQuizOptions.getChildCount(); i++) {
                View child = binding.containerQuizOptions.getChildAt(i);
                if (child instanceof MaterialButton) {
                    MaterialButton mb = (MaterialButton) child;
                    if (mb.getText().toString().equalsIgnoreCase(q.answer)) {
                        mb.setBackgroundColor(getColor(R.color.score_green));
                        mb.setTextColor(getColor(R.color.black));
                    }
                }
            }
            binding.tvQuizFeedbackText.setText("Incorrect. Correct answer: " + q.answer);
            binding.tvQuizFeedbackText.setTextColor(android.graphics.Color.parseColor("#EF4444"));
            if (ttsHelper != null) {
                ttsHelper.speak("Incorrect. Correct answer is " + q.answer);
            }
        }

        for (int i = 0; i < binding.containerQuizOptions.getChildCount(); i++) {
            binding.containerQuizOptions.getChildAt(i).setEnabled(false);
        }
        binding.layoutQuizFeedback.setVisibility(View.VISIBLE);
    }

    private void advanceQuizQuestion() {
        currentQuizIndex++;
        if (currentLesson != null && currentQuizIndex < currentLesson.quizQuestions.size()) {
            loadQuizQuestion();
        } else {
            finishQuizSession();
        }
    }

    private void finishQuizSession() {
        binding.layoutQuizSession.setVisibility(View.GONE);
        binding.layoutLessonCompleted.setVisibility(View.VISIBLE);

        int total = currentLesson != null ? currentLesson.quizQuestions.size() : 10;
        int pct = (correctQuizAnswers * 100) / total;
        int xp = correctQuizAnswers * 5;

        binding.tvCompletedMarksSummary.setText("Score: " + correctQuizAnswers + " / " + total + " • " + pct + "% • +" + xp + " XP Earned");

        // Save progress locally and to Firestore under users/{uid}
        grammarPrefs.edit().putBoolean(currentLesson.id, true).apply();

        if (ttsHelper != null) {
            ttsHelper.speak("Lesson completed! You scored " + correctQuizAnswers + " out of " + total);
        }
    }

    private void startNextLesson() {
        int currentIndex = currentLevelLessons.indexOf(currentLesson);
        if (currentIndex >= 0 && currentIndex + 1 < currentLevelLessons.size()) {
            startTrainingSession(currentLevelLessons.get(currentIndex + 1));
        } else {
            renderTopicsForLevel(currentLevel);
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

// Integrated for SpeakMate release v1.0
