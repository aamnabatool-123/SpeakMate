package com.example.speakmate.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data repository for Topic categories, Category Chapters, Chapter Lessons, and Free 3-step flows.
 * STRICTLY FREE — NO Locks, NO Premium Prompts inside Topics.
 */
public class TopicDataRepository {

    private static TopicDataRepository instance;

    public static class TopicCategory {
        private String id;
        private String title;
        private int totalLessons;
        private String lessonsText;
        private boolean isNewBadge;

        public TopicCategory(String id, String title, int totalLessons, String lessonsText, boolean isNewBadge) {
            this.id = id;
            this.title = title;
            this.totalLessons = totalLessons;
            this.lessonsText = lessonsText;
            this.isNewBadge = isNewBadge;
        }

        public String getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public int getTotalLessons() {
            return totalLessons;
        }

        public String getLessonsText() {
            return lessonsText;
        }

        public boolean isNewBadge() {
            return isNewBadge;
        }
    }

    public static class TopicChapter {
        private String id;
        private String title;
        private String description;
        private int totalLessons;
        private String lessonsText;

        public TopicChapter(String id, String title, String description, int totalLessons, String lessonsText) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.totalLessons = totalLessons;
            this.lessonsText = lessonsText;
        }

        public String getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public int getTotalLessons() {
            return totalLessons;
        }

        public String getLessonsText() {
            return lessonsText;
        }
    }

    public static class TopicLesson {
        private String id;
        private int lessonNumber;
        private String title;
        private String difficulty; // "EASY", "MEDIUM", "DIFFICULT"

        public TopicLesson(String id, int lessonNumber, String title, String difficulty) {
            this.id = id;
            this.lessonNumber = lessonNumber;
            this.title = title;
            this.difficulty = difficulty;
        }

        public String getId() {
            return id;
        }

        public int getLessonNumber() {
            return lessonNumber;
        }

        public String getTitle() {
            return title;
        }

        public String getDifficulty() {
            return difficulty;
        }
    }

    private final List<TopicCategory> categories = new ArrayList<>();
    private final Map<String, List<TopicChapter>> categoryChaptersMap = new HashMap<>();
    private final Map<String, List<TopicLesson>> chapterLessonsMap = new HashMap<>();

    private TopicDataRepository() {
        initTopics();
    }

    public static synchronized TopicDataRepository getInstance() {
        if (instance == null) {
            instance = new TopicDataRepository();
        }
        return instance;
    }

    private void initTopics() {
        categories.clear();

        // 12 Categories
        categories.add(new TopicCategory("top_new", "New", 456, "0 / 456 Lessons", true));
        categories.add(new TopicCategory("top_intro", "Introductory English", 289, "0 / 289 Lessons", false));
        categories.add(new TopicCategory("top_basic", "Basic", 1060, "0 / 1060 Lessons", false));
        categories.add(new TopicCategory("top_trending", "Trending", 376, "0 / 376 Lessons", false));
        categories.add(new TopicCategory("top_popular", "Popular", 390, "0 / 390 Lessons", false));
        categories.add(new TopicCategory("top_lifestyle", "Lifestyle", 1262, "0 / 1262 Lessons", false));
        categories.add(new TopicCategory("top_relationship", "Relationship", 234, "0 / 234 Lessons", false));
        categories.add(new TopicCategory("top_health", "Health", 153, "0 / 153 Lessons", false));
        categories.add(new TopicCategory("top_ielts3", "IELTS Part 3", 105, "0 / 105 Lessons", false));
        categories.add(new TopicCategory("top_informal", "Using informal English", 174, "0 / 174 Lessons", false));
        categories.add(new TopicCategory("top_other", "Other", 51, "0 / 51 Lessons", false));
        categories.add(new TopicCategory("top_influencers", "Influencers", 784, "0 / 784 Lessons", false));

        // Chapters for 'New'
        List<TopicChapter> newChapters = new ArrayList<>();
        newChapters.add(new TopicChapter("ch_tt_challenge", "Tongue Twister Challenge!", "Master tricky English pronunciation with fun tongue twister speed challenges.", 77, "77 Lessons"));
        newChapters.add(new TopicChapter("ch_fb_expressions", "Simple Expressions for F&B", "Essential phrases for dining out, coffee shops, and taking orders.", 31, "31 Lessons"));
        newChapters.add(new TopicChapter("ch_world_holidays", "Different Ways of World Holidays", "Explore international holiday traditions, food, and greetings.", 19, "19 Lessons"));
        newChapters.add(new TopicChapter("ch_adv_users", "English for Advanced Users", "Sophisticated idiom usage, nuanced grammar, and formal vocabulary.", 109, "109 Lessons"));
        newChapters.add(new TopicChapter("ch_effective_comm", "Effective Communication for Advanced Learners", "Persuasive speaking, debate techniques, and active listening.", 15, "15 Lessons"));
        newChapters.add(new TopicChapter("ch_academic_english", "Help with Academic English", "Academic writing structures, citations, and essay discussion.", 20, "20 Lessons"));
        categoryChaptersMap.put("top_new", newChapters);

        // Lessons for 'Tongue Twister Challenge!' (33 exact lessons sequence)
        List<TopicLesson> ttLessons = new ArrayList<>();
        ttLessons.add(new TopicLesson("l_tt_1", 1, "Seashells", "EASY"));
        ttLessons.add(new TopicLesson("l_tt_2", 2, "A big bug", "EASY"));
        ttLessons.add(new TopicLesson("l_tt_3", 3, "How much wood?", "EASY"));
        ttLessons.add(new TopicLesson("l_tt_4", 4, "A cup of coffee", "EASY"));
        ttLessons.add(new TopicLesson("l_tt_5", 5, "Red lorry", "EASY"));
        ttLessons.add(new TopicLesson("l_tt_6", 6, "Challenge 2: Say them all!", "DIFFICULT"));
        ttLessons.add(new TopicLesson("l_tt_7", 7, "Three throws", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_8", 8, "She sells seashells", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_9", 9, "Peter Piper", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_10", 10, "Betty Botter", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_11", 11, "Challenge 3: Say them all!", "DIFFICULT"));
        ttLessons.add(new TopicLesson("l_tt_12", 12, "Fuzzy Wuzzy", "EASY"));
        ttLessons.add(new TopicLesson("l_tt_13", 13, "Fresh fried fish", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_14", 14, "Six sick hicks", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_15", 15, "Toy boat", "EASY"));
        ttLessons.add(new TopicLesson("l_tt_16", 16, "Challenge 5: Say them all!", "DIFFICULT"));
        ttLessons.add(new TopicLesson("l_tt_17", 17, "Selfish shellfish", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_18", 18, "Proper copper coffee pot", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_19", 19, "Silly Sally", "EASY"));
        ttLessons.add(new TopicLesson("l_tt_20", 20, "Rubber baby buggy bumpers", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_21", 21, "Challenge 6: Say them all!", "DIFFICULT"));
        ttLessons.add(new TopicLesson("l_tt_22", 22, "Unique New York", "EASY"));
        ttLessons.add(new TopicLesson("l_tt_23", 23, "I scream for ice cream", "EASY"));
        ttLessons.add(new TopicLesson("l_tt_24", 24, "Black back bat", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_25", 25, "Thin sticks", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_26", 26, "Green glass globes", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_27", 27, "Pad kid", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_28", 28, "Challenge 7: Say them all!", "DIFFICULT"));
        ttLessons.add(new TopicLesson("l_tt_29", 29, "Clam in a cram", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_30", 30, "Five frantic frogs", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_31", 31, "The actor", "EASY"));
        ttLessons.add(new TopicLesson("l_tt_32", 32, "33 thieves", "MEDIUM"));
        ttLessons.add(new TopicLesson("l_tt_33", 33, "Challenge 4: Say them all!", "DIFFICULT"));
        chapterLessonsMap.put("ch_tt_challenge", ttLessons);

        // Pre-populate chapters for other categories
        initDefaultChaptersAndLessons();
    }

    private void initDefaultChaptersAndLessons() {
        for (TopicCategory cat : categories) {
            if (!categoryChaptersMap.containsKey(cat.getId())) {
                List<TopicChapter> chapters = new ArrayList<>();
                int numChapters = 5;
                for (int c = 1; c <= numChapters; c++) {
                    String chId = "ch_" + cat.getId() + "_" + c;
                    String title = cat.getTitle() + " Chapter " + c;
                    String desc = "Master " + cat.getTitle().toLowerCase() + " expressions, dialogues, and real-life speaking practice.";
                    int count = 15 + (c * 3);
                    chapters.add(new TopicChapter(chId, title, desc, count, count + " Lessons"));

                    // Generate lessons for this chapter
                    List<TopicLesson> lessons = new ArrayList<>();
                    String[] diffs = new String[]{"EASY", "MEDIUM", "DIFFICULT"};
                    for (int l = 1; l <= count; l++) {
                        String lid = "l_" + chId + "_" + l;
                        String lTitle = (l % 5 == 0) ? "Challenge " + (l / 5) + ": Say them all!" : title + " - Lesson " + l;
                        String df = (l % 5 == 0) ? "DIFFICULT" : diffs[(l - 1) % diffs.length];
                        lessons.add(new TopicLesson(lid, l, lTitle, df));
                    }
                    chapterLessonsMap.put(chId, lessons);
                }
                categoryChaptersMap.put(cat.getId(), chapters);
            }
        }
    }

    public List<TopicCategory> getCategories() {
        return categories;
    }

    public List<TopicCategory> getDiscoverTopicsForYou() {
        List<TopicCategory> forYou = new ArrayList<>();
        for (TopicCategory c : categories) {
            if (c.getTitle().equalsIgnoreCase("New") || c.getTitle().equalsIgnoreCase("Introductory English") || c.getTitle().equalsIgnoreCase("Basic")) {
                forYou.add(c);
            }
        }
        return forYou;
    }

    public List<TopicChapter> getChaptersForCategory(String categoryId) {
        if (categoryChaptersMap.containsKey(categoryId)) {
            return categoryChaptersMap.get(categoryId);
        }
        return new ArrayList<>();
    }

    public List<TopicLesson> getLessonsForChapter(String chapterId) {
        if (chapterLessonsMap.containsKey(chapterId)) {
            return chapterLessonsMap.get(chapterId);
        }
        return new ArrayList<>();
    }

    public TopicCategory getCategoryById(String id) {
        for (TopicCategory c : categories) {
            if (c.getId().equalsIgnoreCase(id)) return c;
        }
        return null;
    }
}

// Updated for SpeakMate modular release
