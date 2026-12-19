package com.example.speakmate.repository;

import com.example.speakmate.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data repository for Courses, Sections, Units/Chapters, Lessons, and 3-Step Flows.
 * Strictly adheres to exact specified course names, section order, and unit objectives.
 */
public class CourseDataRepository {

    private static CourseDataRepository instance;

    private static final int[] COURSE_IMAGE_POOL = new int[]{
            R.drawable.grid27,
            R.drawable.grid29,
            R.drawable.grid_27,
            R.drawable.grid_29,
            R.drawable.grid1,
            R.drawable.grid2,
            R.drawable.grid3,
            R.drawable.grid4,
            R.drawable.grid6,
            R.drawable.grid19,
            R.drawable.grid20,
            R.drawable.grid21,
            R.drawable.grid22,
            R.drawable.grid23jpeg,
            R.drawable.grid24,
            R.drawable.grid25,
            R.drawable.grid26
    };

    public static class CourseSection {
        private String sectionTitle;
        private List<CourseItem> courses;

        public CourseSection(String sectionTitle, List<CourseItem> courses) {
            this.sectionTitle = sectionTitle;
            this.courses = courses;
        }

        public String getSectionTitle() {
            return sectionTitle;
        }

        public List<CourseItem> getCourses() {
            return courses;
        }
    }

    public static class CourseItem {
        private String id;
        private String title;
        private String totalLessonsText;
        private int totalLessons;
        private int completedLessons;
        private String sectionName;
        private int imageRes;

        public CourseItem(String id, String title, String totalLessonsText, int totalLessons, int completedLessons, String sectionName, int imageRes) {
            this.id = id;
            this.title = title;
            this.totalLessonsText = totalLessonsText;
            this.totalLessons = totalLessons;
            this.completedLessons = completedLessons;
            this.sectionName = sectionName;
            this.imageRes = imageRes;
        }

        public String getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public String getTotalLessonsText() {
            return totalLessonsText;
        }

        public int getTotalLessons() {
            return totalLessons;
        }

        public int getCompletedLessons() {
            return completedLessons;
        }

        public String getSectionName() {
            return sectionName;
        }

        public int getImageRes() {
            return imageRes;
        }
    }

    public static class CourseUnit {
        private String id;
        private String unitLabel; // "UNIT 1", "CHAPTER 1"
        private String title;
        private String completedText; // "0 / 9 Lessons"
        private int totalLessons;
        private int completedLessons;

        public CourseUnit(String id, String unitLabel, String title, String completedText, int totalLessons, int completedLessons) {
            this.id = id;
            this.unitLabel = unitLabel;
            this.title = title;
            this.completedText = completedText;
            this.totalLessons = totalLessons;
            this.completedLessons = completedLessons;
        }

        public String getId() {
            return id;
        }

        public String getUnitLabel() {
            return unitLabel;
        }

        public String getTitle() {
            return title;
        }

        public String getCompletedText() {
            return completedText;
        }

        public int getTotalLessons() {
            return totalLessons;
        }

        public int getCompletedLessons() {
            return completedLessons;
        }
    }

    public static class CourseLesson {
        private String id;
        private String title;
        private String difficulty; // "EASY", "MEDIUM", "DIFFICULT"
        private String skillType; // "mic", "wave", "headphone", "chat", "book", "pencil"
        private boolean isLocked;

        public CourseLesson(String id, String title, String difficulty, String skillType, boolean isLocked) {
            this.id = id;
            this.title = title;
            this.difficulty = difficulty;
            this.skillType = skillType;
            this.isLocked = isLocked;
        }

        public String getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public String getDifficulty() {
            return difficulty;
        }

        public String getSkillType() {
            return skillType;
        }

        public boolean isLocked() {
            return isLocked;
        }
    }

    public static class TrainingCard {
        private String badge;
        private String content;

        public TrainingCard(String badge, String content) {
            this.badge = badge;
            this.content = content;
        }

        public String getBadge() {
            return badge;
        }

        public String getContent() {
            return content;
        }
    }

    public static class QuizQuestion {
        private String question;
        private String opt1, opt2, opt3, opt4;
        private int correctIndex; // 1-4
        private String rule;

        public QuizQuestion(String question, String opt1, String opt2, String opt3, String opt4, int correctIndex, String rule) {
            this.question = question;
            this.opt1 = opt1;
            this.opt2 = opt2;
            this.opt3 = opt3;
            this.opt4 = opt4;
            this.correctIndex = correctIndex;
            this.rule = rule;
        }

        public String getQuestion() { return question; }
        public String getOpt1() { return opt1; }
        public String getOpt2() { return opt2; }
        public String getOpt3() { return opt3; }
        public String getOpt4() { return opt4; }
        public int getCorrectIndex() { return correctIndex; }
        public String getRule() { return rule; }
    }

    public static class LessonContent {
        private List<TrainingCard> trainingCards;
        private List<QuizQuestion> quizQuestions;

        public LessonContent(List<TrainingCard> trainingCards, List<QuizQuestion> quizQuestions) {
            this.trainingCards = trainingCards;
            this.quizQuestions = quizQuestions;
        }

        public List<TrainingCard> getTrainingCards() {
            return trainingCards;
        }

        public List<QuizQuestion> getQuizQuestions() {
            return quizQuestions;
        }
    }

    private final List<CourseSection> sections = new ArrayList<>();
    private final Map<String, List<CourseUnit>> courseUnitsMap = new HashMap<>();
    private final Map<String, List<CourseLesson>> unitLessonsMap = new HashMap<>();

    private CourseDataRepository() {
        initCourses();
    }

    public static synchronized CourseDataRepository getInstance() {
        if (instance == null) {
            instance = new CourseDataRepository();
        }
        return instance;
    }

    private void initCourses() {
        sections.clear();
        int imageIndex = 0;

        // 1. EIKEN (Grade 3 & Pre-2)
        List<CourseItem> eikenCourses = new ArrayList<>();
        eikenCourses.add(new CourseItem("c_eiken", "EIKEN (Grades 3 & Pre-2)", "0 / 60 Lessons", 60, 0, "EIKEN (Grade 3 & Pre-2)", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        sections.add(new CourseSection("EIKEN (Grade 3 & Pre-2)", eikenCourses));

        // 2. Introduction to IELTS
        List<CourseItem> ieltsCourses = new ArrayList<>();
        ieltsCourses.add(new CourseItem("c_ielts_7", "IELTS Band 7", "0 / 90 Lessons", 90, 0, "Introduction to IELTS", R.drawable.grid5));
        ieltsCourses.add(new CourseItem("c_ielts_6", "IELTS Band 6", "0 / 90 Lessons", 90, 0, "Introduction to IELTS", R.drawable.grid7));
        ieltsCourses.add(new CourseItem("c_ielts_5", "IELTS Band 5", "0 / 90 Lessons", 90, 0, "Introduction to IELTS", R.drawable.grid8));
        sections.add(new CourseSection("Introduction to IELTS", ieltsCourses));

        // 3. Pearson PTE Prep
        List<CourseItem> pteCourses = new ArrayList<>();
        pteCourses.add(new CourseItem("c_pte_b2", "Pearson PTE Prep (B2)", "0 / 97 Lessons", 97, 0, "Pearson PTE Prep", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        pteCourses.add(new CourseItem("c_pte_b1", "Pearson PTE Prep (B1)", "0 / 96 Lessons", 96, 0, "Pearson PTE Prep", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        sections.add(new CourseSection("Pearson PTE Prep", pteCourses));

        // 4. The Oxford University Press Aviation Series
        List<CourseItem> aviationCourses = new ArrayList<>();
        aviationCourses.add(new CourseItem("c_aviation_ground", "English for Ground Staff", "0 / 59 Lessons", 59, 0, "The Oxford University Press Aviation Series", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        aviationCourses.add(new CourseItem("c_aviation_english", "Oxford Aviation English", "0 / 118 Lessons", 118, 0, "The Oxford University Press Aviation Series", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        aviationCourses.add(new CourseItem("c_aviation_pilots", "English for Pilots", "0 / 60 Lessons", 60, 0, "The Oxford University Press Aviation Series", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        sections.add(new CourseSection("The Oxford University Press Aviation Series", aviationCourses));

        // 5. English Exam Preparation Series
        List<CourseItem> examCourses = new ArrayList<>();
        examCourses.add(new CourseItem("c_toefl", "TOEFL by HarperCollins", "0 / 117 Lessons", 117, 0, "English Exam Preparation Series", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        examCourses.add(new CourseItem("c_toeic", "TOEIC by HarperCollins", "0 / 133 Lessons", 133, 0, "English Exam Preparation Series", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        examCourses.add(new CourseItem("c_sat", "SAT English", "0 / 100 Lessons", 100, 0, "English Exam Preparation Series", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        examCourses.add(new CourseItem("c_gre", "GRE Vocabulary", "0 / 90 Lessons", 90, 0, "English Exam Preparation Series", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        sections.add(new CourseSection("English Exam Preparation Series", examCourses));

        // 6. U.S. Citizenship
        List<CourseItem> usCourses = new ArrayList<>();
        usCourses.add(new CourseItem("c_us_citizenship", "US Citizenship", "0 / 32 Lessons", 32, 0, "U.S. Citizenship", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        sections.add(new CourseSection("U.S. Citizenship", usCourses));

        // 7. Business Result
        List<CourseItem> bizCourses = new ArrayList<>();
        bizCourses.add(new CourseItem("c_biz_elem", "Business Result Elementary", "0 / 50 Lessons", 50, 0, "Business Result", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        bizCourses.add(new CourseItem("c_biz_pre", "Business Result Pre-Intermediate", "0 / 55 Lessons", 55, 0, "Business Result", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        bizCourses.add(new CourseItem("c_biz_inter", "Business Result Intermediate", "0 / 60 Lessons", 60, 0, "Business Result", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        bizCourses.add(new CourseItem("c_biz_upper", "Business Result Upper-Intermediate", "0 / 65 Lessons", 65, 0, "Business Result", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        bizCourses.add(new CourseItem("c_biz_adv", "Business Result Advanced", "0 / 70 Lessons", 70, 0, "Business Result", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        bizCourses.add(new CourseItem("c_biz_meet", "Business English for Meetings", "0 / 40 Lessons", 40, 0, "Business Result", COURSE_IMAGE_POOL[imageIndex++ % COURSE_IMAGE_POOL.length]));
        sections.add(new CourseSection("Business Result", bizCourses));

        // Units for EIKEN (6 units)
        List<CourseUnit> eikenUnits = new ArrayList<>();
        eikenUnits.add(new CourseUnit("u_eiken_1", "UNIT 1", "Global cuisine", "0 / 9 Lessons", 9, 0));
        eikenUnits.add(new CourseUnit("u_eiken_2", "UNIT 2", "Day-to-day life", "0 / 9 Lessons", 9, 0));
        eikenUnits.add(new CourseUnit("u_eiken_3", "UNIT 3", "Entertainment", "0 / 10 Lessons", 10, 0));
        eikenUnits.add(new CourseUnit("u_eiken_4", "UNIT 4", "Work and studies", "0 / 10 Lessons", 10, 0));
        eikenUnits.add(new CourseUnit("u_eiken_5", "UNIT 5", "Financial independence", "0 / 11 Lessons", 11, 0));
        eikenUnits.add(new CourseUnit("u_eiken_6", "UNIT 6", "Volunteering", "0 / 11 Lessons", 11, 0));
        courseUnitsMap.put("c_eiken", eikenUnits);

        // Lessons for EIKEN Unit 1 (9 lessons)
        List<CourseLesson> eikenUnit1Lessons = new ArrayList<>();
        eikenUnit1Lessons.add(new CourseLesson("l_eiken_1_1", "Do you know these terms?", "EASY", "mic", true));
        eikenUnit1Lessons.add(new CourseLesson("l_eiken_1_2", "Types of meals", "EASY", "wave", true));
        eikenUnit1Lessons.add(new CourseLesson("l_eiken_1_3", "Can you stress these words?", "MEDIUM", "book", true));
        eikenUnit1Lessons.add(new CourseLesson("l_eiken_1_4", "Can you hear the difference?", "MEDIUM", "headphone", true));
        eikenUnit1Lessons.add(new CourseLesson("l_eiken_1_5", "Eating at home or eating in a restaurant?", "MEDIUM", "chat", true));
        eikenUnit1Lessons.add(new CourseLesson("l_eiken_1_6", "Food vocabulary", "EASY", "pencil", true));
        eikenUnit1Lessons.add(new CourseLesson("l_eiken_1_7", "Ordering food", "MEDIUM", "mic", true));
        eikenUnit1Lessons.add(new CourseLesson("l_eiken_1_8", "Listening: At a restaurant", "DIFFICULT", "headphone", true));
        eikenUnit1Lessons.add(new CourseLesson("l_eiken_1_9", "Challenge: Talk about your favourite food", "DIFFICULT", "mic", true));
        unitLessonsMap.put("u_eiken_1", eikenUnit1Lessons);

        // Lessons for EIKEN Unit 2 (9 lessons)
        List<CourseLesson> eikenUnit2Lessons = new ArrayList<>();
        eikenUnit2Lessons.add(new CourseLesson("l_eiken_2_1", "Morning routines", "EASY", "mic", true));
        eikenUnit2Lessons.add(new CourseLesson("l_eiken_2_2", "Daily schedules & time management", "EASY", "wave", true));
        eikenUnit2Lessons.add(new CourseLesson("l_eiken_2_3", "Household chores", "EASY", "pencil", true));
        eikenUnit2Lessons.add(new CourseLesson("l_eiken_2_4", "Commuting and transportation", "MEDIUM", "headphone", true));
        eikenUnit2Lessons.add(new CourseLesson("l_eiken_2_5", "Personal hygiene & wellness", "MEDIUM", "chat", true));
        eikenUnit2Lessons.add(new CourseLesson("l_eiken_2_6", "Evening relaxation", "EASY", "book", true));
        eikenUnit2Lessons.add(new CourseLesson("l_eiken_2_7", "Weekend plans & leisure", "MEDIUM", "mic", true));
        eikenUnit2Lessons.add(new CourseLesson("l_eiken_2_8", "Handling daily errands", "MEDIUM", "headphone", true));
        eikenUnit2Lessons.add(new CourseLesson("l_eiken_2_9", "Challenge: Describe your ideal day", "DIFFICULT", "mic", true));
        unitLessonsMap.put("u_eiken_2", eikenUnit2Lessons);

        // Lessons for EIKEN Unit 3 (10 lessons)
        List<CourseLesson> eikenUnit3Lessons = new ArrayList<>();
        eikenUnit3Lessons.add(new CourseLesson("l_eiken_3_1", "Movie genres & cinema", "EASY", "mic", true));
        eikenUnit3Lessons.add(new CourseLesson("l_eiken_3_2", "Music preferences & concerts", "EASY", "wave", true));
        eikenUnit3Lessons.add(new CourseLesson("l_eiken_3_3", "Reading books & literature", "EASY", "book", true));
        eikenUnit3Lessons.add(new CourseLesson("l_eiken_3_4", "Gaming and digital media", "MEDIUM", "pencil", true));
        eikenUnit3Lessons.add(new CourseLesson("l_eiken_3_5", "Sports & fitness activities", "MEDIUM", "headphone", true));
        eikenUnit3Lessons.add(new CourseLesson("l_eiken_3_6", "Arts and museum visits", "MEDIUM", "chat", true));
        eikenUnit3Lessons.add(new CourseLesson("l_eiken_3_7", "Theatre & live performances", "MEDIUM", "mic", true));
        eikenUnit3Lessons.add(new CourseLesson("l_eiken_3_8", "Outdoor recreation & parks", "EASY", "wave", true));
        eikenUnit3Lessons.add(new CourseLesson("l_eiken_3_9", "Sharing entertainment recommendations", "DIFFICULT", "headphone", true));
        eikenUnit3Lessons.add(new CourseLesson("l_eiken_3_10", "Challenge: Review your favorite movie", "DIFFICULT", "mic", true));
        unitLessonsMap.put("u_eiken_3", eikenUnit3Lessons);

        // Lessons for EIKEN Unit 4 (10 lessons)
        List<CourseLesson> eikenUnit4Lessons = new ArrayList<>();
        eikenUnit4Lessons.add(new CourseLesson("l_eiken_4_1", "School subjects & majors", "EASY", "book", true));
        eikenUnit4Lessons.add(new CourseLesson("l_eiken_4_2", "Classroom interactions", "EASY", "chat", true));
        eikenUnit4Lessons.add(new CourseLesson("l_eiken_4_3", "Job titles & responsibilities", "MEDIUM", "pencil", true));
        eikenUnit4Lessons.add(new CourseLesson("l_eiken_4_4", "Study habits & exams", "EASY", "wave", true));
        eikenUnit4Lessons.add(new CourseLesson("l_eiken_4_5", "Office communication", "MEDIUM", "mic", true));
        eikenUnit4Lessons.add(new CourseLesson("l_eiken_4_6", "Teamwork & project collaboration", "MEDIUM", "headphone", true));
        eikenUnit4Lessons.add(new CourseLesson("l_eiken_4_7", "Career aspirations", "MEDIUM", "chat", true));
        eikenUnit4Lessons.add(new CourseLesson("l_eiken_4_8", "Workplace etiquette & meetings", "DIFFICULT", "book", true));
        eikenUnit4Lessons.add(new CourseLesson("l_eiken_4_9", "Online learning & remote work", "MEDIUM", "headphone", true));
        eikenUnit4Lessons.add(new CourseLesson("l_eiken_4_10", "Challenge: Present your career plan", "DIFFICULT", "mic", true));
        unitLessonsMap.put("u_eiken_4", eikenUnit4Lessons);

        // Lessons for EIKEN Unit 5 (11 lessons)
        List<CourseLesson> eikenUnit5Lessons = new ArrayList<>();
        eikenUnit5Lessons.add(new CourseLesson("l_eiken_5_1", "Budgeting & monthly expenses", "EASY", "pencil", true));
        eikenUnit5Lessons.add(new CourseLesson("l_eiken_5_2", "Saving money & piggy banks", "EASY", "book", true));
        eikenUnit5Lessons.add(new CourseLesson("l_eiken_5_3", "Banking basics & accounts", "MEDIUM", "mic", true));
        eikenUnit5Lessons.add(new CourseLesson("l_eiken_5_4", "Shopping & smart spending", "EASY", "wave", true));
        eikenUnit5Lessons.add(new CourseLesson("l_eiken_5_5", "Credit cards & digital payments", "MEDIUM", "headphone", true));
        eikenUnit5Lessons.add(new CourseLesson("l_eiken_5_6", "Earning income & side jobs", "MEDIUM", "chat", true));
        eikenUnit5Lessons.add(new CourseLesson("l_eiken_5_7", "Understanding bills & receipts", "MEDIUM", "pencil", true));
        eikenUnit5Lessons.add(new CourseLesson("l_eiken_5_8", "Investing & wealth growth", "DIFFICULT", "book", true));
        eikenUnit5Lessons.add(new CourseLesson("l_eiken_5_9", "Renting an apartment", "MEDIUM", "headphone", true));
        eikenUnit5Lessons.add(new CourseLesson("l_eiken_5_10", "Financial decision making", "DIFFICULT", "chat", true));
        eikenUnit5Lessons.add(new CourseLesson("l_eiken_5_11", "Challenge: Plan a personal monthly budget", "DIFFICULT", "mic", true));
        unitLessonsMap.put("u_eiken_5", eikenUnit5Lessons);

        // Lessons for EIKEN Unit 6 (11 lessons)
        List<CourseLesson> eikenUnit6Lessons = new ArrayList<>();
        eikenUnit6Lessons.add(new CourseLesson("l_eiken_6_1", "Community service overview", "EASY", "mic", true));
        eikenUnit6Lessons.add(new CourseLesson("l_eiken_6_2", "Environmental cleanups", "EASY", "wave", true));
        eikenUnit6Lessons.add(new CourseLesson("l_eiken_6_3", "Animal shelter support", "EASY", "pencil", true));
        eikenUnit6Lessons.add(new CourseLesson("l_eiken_6_6", "Tutoring & youth mentoring", "MEDIUM", "chat", true));
        eikenUnit6Lessons.add(new CourseLesson("l_eiken_6_5", "Tutoring & youth mentoring", "MEDIUM", "chat", true));
        eikenUnit6Lessons.add(new CourseLesson("l_eiken_6_6", "Elderly care & nursing homes", "MEDIUM", "book", true));
        eikenUnit6Lessons.add(new CourseLesson("l_eiken_6_7", "Disaster relief & charity events", "DIFFICULT", "mic", true));
        eikenUnit6Lessons.add(new CourseLesson("l_eiken_6_8", "Teamwork in non-profits", "MEDIUM", "headphone", true));
        eikenUnit6Lessons.add(new CourseLesson("l_eiken_6_9", "Promoting social causes", "MEDIUM", "pencil", true));
        eikenUnit6Lessons.add(new CourseLesson("l_eiken_6_10", "Impact & personal rewards of volunteering", "DIFFICULT", "chat", true));
        eikenUnit6Lessons.add(new CourseLesson("l_eiken_6_11", "Challenge: Organize a community project", "DIFFICULT", "mic", true));
        unitLessonsMap.put("u_eiken_6", eikenUnit6Lessons);

        // Default units generator for other courses
        initDefaultUnitsAndLessons();
    }

    private void initDefaultUnitsAndLessons() {
        for (CourseSection sec : sections) {
            for (CourseItem item : sec.getCourses()) {
                if (!courseUnitsMap.containsKey(item.getId())) {
                    List<CourseUnit> units = new ArrayList<>();
                    int total = item.getTotalLessons();
                    int numUnits = 4;
                    int lessonsPerUnit = total / numUnits;
                    for (int u = 1; u <= numUnits; u++) {
                        String uid = "u_" + item.getId() + "_" + u;
                        String label = "CHAPTER " + u;
                        String title = getChapterTitle(sec.getSectionTitle(), u);
                        units.add(new CourseUnit(uid, label, title, "0 / " + lessonsPerUnit + " Lessons", lessonsPerUnit, 0));

                        // Generate 8-10 lessons for each unit
                        List<CourseLesson> lessons = new ArrayList<>();
                        String[] skills = new String[]{"mic", "wave", "headphone", "chat", "book", "pencil"};
                        String[] diffs = new String[]{"EASY", "MEDIUM", "DIFFICULT"};
                        for (int l = 1; l <= Math.min(10, lessonsPerUnit); l++) {
                            String lid = "l_" + uid + "_" + l;
                            String ltitle = title + " - Lesson " + l;
                            String sk = skills[(l - 1) % skills.length];
                            String df = diffs[(l - 1) % diffs.length];
                            lessons.add(new CourseLesson(lid, ltitle, df, sk, true));
                        }
                        unitLessonsMap.put(uid, lessons);
                    }
                    courseUnitsMap.put(item.getId(), units);
                }
            }
        }
    }

    private String getChapterTitle(String sectionTitle, int chapterNum) {
        if (sectionTitle.contains("IELTS")) {
            String[] titles = new String[]{"Listening Strategies", "Reading & Vocab", "Speaking Cue Cards", "Writing Essays"};
            return titles[(chapterNum - 1) % titles.length];
        } else if (sectionTitle.contains("PTE")) {
            String[] titles = new String[]{"Speaking & Pronunciation", "Writing Summaries", "Reading Comprehension", "Listening Dictation"};
            return titles[(chapterNum - 1) % titles.length];
        } else if (sectionTitle.contains("Aviation")) {
            String[] titles = new String[]{"Ground Staff Comm", "Flight Operations", "Air Traffic Signals", "Emergency Vocabulary"};
            return titles[(chapterNum - 1) % titles.length];
        } else if (sectionTitle.contains("Citizenship")) {
            String[] titles = new String[]{"American History", "Civics & Government", "Rights & Responsibilities", "N-400 Interview"};
            return titles[(chapterNum - 1) % titles.length];
        } else if (sectionTitle.contains("Business")) {
            String[] titles = new String[]{"Company Profiles", "Workplace Communication", "Meetings & Calls", "Negotiations & Deals"};
            return titles[(chapterNum - 1) % titles.length];
        }
        return "Unit " + chapterNum + " Core Foundations";
    }

    public List<CourseSection> getSections() {
        return sections;
    }

    public List<CourseItem> getDiscoverCoursesForYou() {
        List<CourseItem> forYou = new ArrayList<>();
        for (CourseSection s : sections) {
            for (CourseItem item : s.getCourses()) {
                if (item.getTitle().contains("EIKEN") || item.getTitle().contains("Band 7") || item.getTitle().contains("PTE Prep (B2)")) {
                    forYou.add(item);
                }
            }
        }
        return forYou;
    }

    public List<CourseUnit> getUnitsForCourse(String courseId) {
        if (courseUnitsMap.containsKey(courseId)) {
            return courseUnitsMap.get(courseId);
        }
        return new ArrayList<>();
    }

    public List<CourseLesson> getLessonsForUnit(String unitId) {
        if (unitLessonsMap.containsKey(unitId)) {
            return unitLessonsMap.get(unitId);
        }
        return new ArrayList<>();
    }

    public String getUnitObjective(String unitTitle) {
        if (unitTitle.contains("Global cuisine") || unitTitle.contains("food") || unitTitle.contains("Food")) {
            return "Discuss food and eating habits";
        } else if (unitTitle.contains("Day-to-day") || unitTitle.contains("life")) {
            return "Describe your daily schedule and personal routines confidently";
        } else if (unitTitle.contains("Entertainment")) {
            return "Talk about favorite movies, music genres, and hobbies";
        } else if (unitTitle.contains("Work") || unitTitle.contains("studies")) {
            return "Explain your job role, academic subjects, and career goals";
        } else if (unitTitle.contains("Financial")) {
            return "Express opinions on budgeting, savings, and shopping expenses";
        } else if (unitTitle.contains("Volunteering")) {
            return "Discuss community projects, teamwork, and social causes";
        } else if (unitTitle.contains("Listening")) {
            return "Master key listening cues, dictation, and accent recognition";
        } else if (unitTitle.contains("Speaking")) {
            return "Deliver fluent 2-minute answers with Band 7+ vocabulary";
        }
        return "Master core communication skills and key vocabulary";
    }

    public CourseItem getCourseById(String id) {
        for (CourseSection sec : sections) {
            for (CourseItem c : sec.getCourses()) {
                if (c.getId().equalsIgnoreCase(id)) return c;
            }
        }
        return null;
    }

    public LessonContent getLessonContent(String lessonId, String lessonTitle) {
        return CourseContentProvider.getLessonContent(lessonId, lessonTitle, "");
    }
}

// Updated for SpeakMate modular release
