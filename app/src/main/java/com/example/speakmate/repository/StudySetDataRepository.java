package com.example.speakmate.repository;

import com.example.speakmate.model.StudySet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Repository for managing Study Sets data across Discover, StudySetsActivity, and Detail views.
 */
public class StudySetDataRepository {

    private static StudySetDataRepository instance;
    private final List<StudySet> allSets = new ArrayList<>();
    private final Set<String> bookmarkedSetIds = new HashSet<>();
    private final List<StudySet> myCreatedSets = new ArrayList<>();
    private final Map<String, List<StudySetWord>> setWordsMap = new HashMap<>();

    public static class StudySetWord {
        private String word;
        private String phonetic;
        private String meaning;

        public StudySetWord(String word, String phonetic, String meaning) {
            this.word = word;
            this.phonetic = phonetic;
            this.meaning = meaning;
        }

        public String getWord() {
            return word;
        }

        public String getPhonetic() {
            return phonetic;
        }

        public String getMeaning() {
            return meaning;
        }
    }

    private StudySetDataRepository() {
        initData();
    }

    public static synchronized StudySetDataRepository getInstance() {
        if (instance == null) {
            instance = new StudySetDataRepository();
        }
        return instance;
    }

    private void initData() {
        allSets.clear();

        // 1. MOST LIKED (13 sets)
        addSet("s_ml_1", "phát âm", "MOST LIKED", "Essential pronunciation drills for difficult English sounds.", "tuyendo7799", 41200, "IELTS", "🗣️");
        addSet("s_ml_2", "thuc an 🍉🍅🍌", "MOST LIKED", "Delicious food items, fruits, and culinary terms.", "Unnamed Learner", 22200, "FOOD", "🍉");
        addSet("s_ml_3", "Tongue twisters", "MOST LIKED", "Tricky sentences to improve speech clarity and speed.", "Call me Val", 16100, "IELTS", "👅");
        addSet("s_ml_4", "vocabulary", "MOST LIKED", "High-frequency vocabulary for daily communication.", "liendt3", 15000, "POPULAR", "📚");
        addSet("s_ml_5", "Famous Basketball Teams", "MOST LIKED", "NBA teams, basketball positions, and sports slang.", "elsa.purchases.05", 10600, "SPORTS", "🏀");
        addSet("s_ml_6", "Daily routine", "MOST LIKED", "Morning habits, work schedule, and evening relaxation.", "Xuan", 9900, "DAILY", "⏰");
        addSet("s_ml_7", "School Items", "MOST LIKED", "Classroom supplies, stationery, and academic equipment.", "ELSA Learning", 655, "BASIC", "✏️");
        addSet("s_ml_8", "Olympic Paris 2024", "MOST LIKED", "Sports disciplines, medals, and ceremony terms.", "ParisFan", 8400, "SPORTS", "🥇");
        addSet("s_ml_9", "Th sounds", "MOST LIKED", "Voiced and unvoiced TH sound practice words.", "SpeechCoach", 7200, "PRONUNCIATION", "👄");
        addSet("s_ml_10", "Tasty foods", "MOST LIKED", "Describing flavors, dining out, and recipes.", "FoodieKey", 6800, "FOOD", "🍕");
        addSet("s_ml_11", "Superlatives", "MOST LIKED", "Biggest, best, fastest - comparative grammar phrases.", "GrammarPro", 5900, "GRAMMAR", "🌟");
        addSet("s_ml_12", "IELTS vocabulary", "MOST LIKED", "Academic word list for Band 7+ essay writing.", "Ela", 5200, "IELTS", "🎓");
        addSet("s_ml_13", "Grand practice", "MOST LIKED", "Comprehensive review of everyday expressions.", "MasterEnglish", 4800, "GENERAL", "🏆");

        // 2. IELTS (12 sets)
        addSet("s_ielts_1", "Ielts vocabulary", "IELTS", "Essential academic words for IELTS preparation.", "Ela", 295, "IELTS", "🎓");
        addSet("s_ielts_2", "Ielts speaking", "IELTS", "Part 1, 2, and 3 cue card phrases and topic vocabulary.", "Xuan", 284, "IELTS", "🗣️");
        addSet("s_ielts_3", "IELTS Reading", "IELTS", "Academic passage keywords and matching headings terms.", "Anya", 210, "IELTS", "📖");
        addSet("s_ielts_4", "IELTS Listening", "IELTS", "Number spelling, maps, and lecture signals.", "Val", 190, "IELTS", "🎧");
        addSet("s_ielts_5", "IELTS Idioms", "IELTS", "Idiomatic expressions for Band 8 speaking score.", "Tom", 175, "IELTS", "💡");
        addSet("s_ielts_6", "IELTS Phrasal Verbs", "IELTS", "High-scoring phrasal verbs for writing & speaking.", "Mark", 160, "IELTS", "✍️");
        addSet("s_ielts_7", "IELTS Essay Words", "IELTS", "Transitions and formal connectors for Task 2.", "Sarah", 150, "IELTS", "📝");
        addSet("s_ielts_8", "IELTS Collocations", "IELTS", "Natural word combinations for fluent expression.", "Dan", 140, "IELTS", "🔗");
        addSet("s_ielts_9", "IELTS Topic Cards", "IELTS", "Sample responses for people, places, and events.", "Lisa", 130, "IELTS", "🎴");
        addSet("s_ielts_10", "IELTS Synonyms", "IELTS", "Avoiding repetition in writing and speaking.", "Alex", 120, "IELTS", "🔄");
        addSet("s_ielts_11", "IELTS Band 8 Phrases", "IELTS", "Advanced discourse markers and complex structures.", "Chris", 110, "IELTS", "⭐");
        addSet("s_ielts_12", "IELTS Task 1 Vocabulary", "IELTS", "Describing graphs, charts, maps, and processes.", "Emma", 100, "IELTS", "📊");

        // 3. FOOD (12 sets)
        addSet("s_food_1", "thuc an 🍉🍅🍌", "FOOD", "Fruits, vegetables, and daily meals vocabulary.", "Unnamed Learner", 22200, "FOOD", "🍉");
        addSet("s_food_2", "Tasty foods", "FOOD", "Flavors, dishes, and culinary expressions.", "FoodieKey", 6800, "FOOD", "🍕");
        addSet("s_food_3", "Food and Drinks", "FOOD", "Beverages, coffee shop orders, and snacks.", "ChefJohn", 4500, "FOOD", "☕");
        addSet("s_food_4", "Fruits", "FOOD", "Tropical, berries, and seasonal fruits.", "GreenLife", 3800, "FOOD", "🍎");
        addSet("s_food_5", "Vegetables", "FOOD", "Leafy greens, root vegetables, and herbs.", "VeggieLover", 3200, "FOOD", "🥦");
        addSet("s_food_6", "Italian Cuisine", "FOOD", "Pasta types, pizza toppings, and Italian words.", "Mario", 2900, "FOOD", "🍝");
        addSet("s_food_7", "Cooking Verbs", "FOOD", "Chop, boil, fry, bake, sauté, and simmer.", "KitchenMaster", 2500, "FOOD", "🍳");
        addSet("s_food_8", "Restaurant Vocabulary", "FOOD", "Ordering food, asking for bill, and tipping.", "DiningOut", 2100, "FOOD", "🍽️");
        addSet("s_food_9", "Fast Food Words", "FOOD", "Burgers, fries, combos, and takeout phrases.", "SnackTime", 1800, "FOOD", "🍔");
        addSet("s_food_10", "Spices and Herbs", "FOOD", "Cinnamon, basil, garlic, and seasoning.", "SpiceGirl", 1500, "FOOD", "🧂");
        addSet("s_food_11", "Desserts & Sweets", "FOOD", "Cakes, pastries, ice cream, and chocolate.", "SweetTooth", 1300, "FOOD", "🍰");
        addSet("s_food_12", "Healthy Eating", "FOOD", "Calories, proteins, vitamins, and organic food.", "FitLife", 1100, "FOOD", "🥗");

        // 4. TRAVEL (12 sets)
        addSet("s_tr_1", "At the Airport", "TRAVEL", "Check-in, boarding pass, security, and gate info.", "FlyGlobal", 8900, "TRAVEL", "✈️");
        addSet("s_tr_2", "Hotel Booking", "TRAVEL", "Reservation, check-in, amenities, and room service.", "StayHotel", 7600, "TRAVEL", "🏨");
        addSet("s_tr_3", "Directions", "TRAVEL", "Asking for way, turn left, straight ahead, map terms.", "Explorer", 6400, "TRAVEL", "🗺️");
        addSet("s_tr_4", "Travel Phrases", "TRAVEL", "Essential expressions for foreign countries.", "Wanderlust", 5300, "TRAVEL", "🧳");
        addSet("s_tr_5", "Flight Survival", "TRAVEL", "In-flight requests, luggage, and turbulence.", "SkyHigh", 4200, "TRAVEL", "🛩️");
        addSet("s_tr_6", "Train Station", "TRAVEL", "Tickets, platform, schedule, and transfers.", "RailWay", 3500, "TRAVEL", "🚆");
        addSet("s_tr_7", "Car Rental", "TRAVEL", "Renting a car, insurance, GPS, and fuel.", "AutoDrive", 2800, "TRAVEL", "🚗");
        addSet("s_tr_8", "Asking for Help", "TRAVEL", "Emergency, lost items, doctor, and police.", "SafeTravel", 2400, "TRAVEL", "🆘");
        addSet("s_tr_9", "Ordering in a Cafe", "TRAVEL", "Espresso, croissant, payment, and wifi password.", "CafeHop", 2000, "TRAVEL", "☕");
        addSet("s_tr_10", "Packing List", "TRAVEL", "Suitcase items, passport, charger, and clothing.", "PackRight", 1700, "TRAVEL", "🎒");
        addSet("s_tr_11", "Sightseeing Words", "TRAVEL", "Monuments, museum tours, souvenirs, and guide.", "TouristGuide", 1400, "TRAVEL", "🏛️");
        addSet("s_tr_12", "Public Transit", "TRAVEL", "Subway, metro card, bus stop, and fare.", "CityMetro", 1200, "TRAVEL", "🚌");

        // 5. CULTURE (12 sets)
        addSet("s_cul_1", "Festivals", "CULTURE", "Carnival, fireworks, parade, and celebration terms.", "WorldCulture", 5400, "CULTURE", "🎉");
        addSet("s_cul_2", "World Holidays", "CULTURE", "Christmas, New Year, Thanksgiving, and Lunar New Year.", "HolidaySpirit", 4800, "CULTURE", "🎄");
        addSet("s_cul_3", "Traditions", "CULTURE", "Cultural customs, rituals, and family heritage.", "HeritagePass", 4100, "CULTURE", "🏮");
        addSet("s_cul_4", "Art and Music", "CULTURE", "Paintings, sculptures, orchestra, and gallery terms.", "ArtLover", 3600, "CULTURE", "🎨");
        addSet("s_cul_5", "Customs around the World", "CULTURE", "Greetings, body language, and etiquette globally.", "GlobalMind", 3100, "CULTURE", "🤝");
        addSet("s_cul_6", "Modern Media", "CULTURE", "Social media, podcasting, viral trends, and blogs.", "MediaTrends", 2700, "CULTURE", "📱");
        addSet("s_cul_7", "Theater and Film", "CULTURE", "Stage acting, plays, broadway, and drama terms.", "StageCraft", 2300, "CULTURE", "🎭");
        addSet("s_cul_8", "Museum Terms", "CULTURE", "Exhibits, artifacts, history, and curator words.", "HistoryBuff", 1900, "CULTURE", "🏛️");
        addSet("s_cul_9", "Cultural Etiquette", "CULTURE", "Do's and don'ts in different countries.", "MannersMatter", 1600, "CULTURE", "📜");
        addSet("s_cul_10", "Celebrations", "CULTURE", "Weddings, birthdays, anniversaries, and toasts.", "PartyTime", 1400, "CULTURE", "🥂");
        addSet("s_cul_11", "Folklore", "CULTURE", "Myths, legends, fairy tales, and traditional stories.", "Mythos", 1200, "CULTURE", "🐉");
        addSet("s_cul_12", "National Holidays", "CULTURE", "Independence day, memorial day, and patriotic terms.", "Patriot", 1000, "CULTURE", "🎆");

        // 6. MUSIC AND MOVIES (12 sets)
        addSet("s_mm_1", "Movie Words", "MUSIC AND MOVIES", "Director, screenplay, plot twist, and soundtrack.", "Cinephile", 6200, "MOVIES", "🎬");
        addSet("s_mm_2", "Song Lyrics", "MUSIC AND MOVIES", "Verse, chorus, melody, rhythm, and beat.", "Lyricist", 5100, "MUSIC", "🎵");
        addSet("s_mm_3", "Pop Stars", "MUSIC AND MOVIES", "Concerts, fan clubs, celebrity culture, and hits.", "PopFan", 4400, "MUSIC", "🎤");
        addSet("s_mm_4", "Film Genres", "MUSIC AND MOVIES", "Sci-fi, horror, comedy, romance, and thriller.", "MovieGeek", 3800, "MOVIES", "🍿");
        addSet("s_mm_5", "Music Instruments", "MUSIC AND MOVIES", "Guitar, piano, drums, violin, and saxophone.", "BandLeader", 3200, "MUSIC", "🎸");
        addSet("s_mm_6", "Cinema Terms", "MUSIC AND MOVIES", "Box office, premiere, red carpet, and sequel.", "HollywoodInside", 2700, "MOVIES", "🎥");
        addSet("s_mm_7", "Acting Phrases", "MUSIC AND MOVIES", "Audition, monologue, stage fright, and rehearsal.", "ActorStudio", 2200, "MOVIES", "🎭");
        addSet("s_mm_8", "Concert Vocabulary", "MUSIC AND MOVIES", "Stage, lights, encore, crowd, and venue.", "LiveShow", 1800, "MUSIC", "🎷");
        addSet("s_mm_9", "Album Reviews", "MUSIC AND MOVIES", "Rating, music critics, track list, and single.", "MusicReviewer", 1500, "MUSIC", "🎧");
        addSet("s_mm_10", "Award Shows", "MUSIC AND MOVIES", "Oscars, Grammys, red carpet, and acceptance speech.", "StarWatcher", 1300, "MOVIES", "🏆");
        addSet("s_mm_11", "Movie Quotes", "MUSIC AND MOVIES", "Famous catchphrases and memorable film dialogues.", "QuoteCollector", 1100, "MOVIES", "💬");
        addSet("s_mm_12", "Soundtracks", "MUSIC AND MOVIES", "Background score, composer, musical theme, and audio.", "SoundTrackFan", 950, "MUSIC", "🎼");

        // 7. WORK (12 sets)
        addSet("s_work_1", "Office Words", "WORK", "Desk, manager, report, deadline, and cubicle.", "WorkPro", 7100, "WORK", "💼");
        addSet("s_work_2", "Meeting Phrases", "WORK", "Agenda, brainstorming, minutes, and action items.", "CorporateLife", 5900, "WORK", "🤝");
        addSet("s_work_3", "Job Interview", "WORK", "Strengths, weaknesses, experience, and career goals.", "HRMaster", 4900, "WORK", "📄");
        addSet("s_work_4", "Email Writing", "WORK", "Formal greetings, sign-offs, attachments, and polite requests.", "BizComm", 4100, "WORK", "✉️");
        addSet("s_work_5", "Resume Terms", "WORK", "Skills, achievements, qualifications, and employment history.", "CareerCoach", 3400, "WORK", "📝");
        addSet("s_work_6", "Phone Etiquette", "WORK", "Answering calls, putting on hold, taking messages.", "OfficeAdmin", 2800, "WORK", "📞");
        addSet("s_work_7", "Business Presentation", "WORK", "Charts, graphs, introducing topics, Q&A session.", "SpeakerPro", 2300, "WORK", "📊");
        addSet("s_work_8", "Teamwork Phrases", "WORK", "Collaboration, delegation, feedback, and support.", "TeamLead", 1900, "WORK", "👥");
        addSet("s_work_9", "Project Management", "WORK", "Milestones, timeline, budget, and scope.", "PMGuy", 1600, "WORK", "📅");
        addSet("s_work_10", "Client Call Words", "WORK", "Consultation, proposals, negotiations, and agreement.", "SalesMaster", 1300, "WORK", "💻");
        addSet("s_work_11", "Salary Negotiation", "WORK", "Compensation package, benefits, promotion, and perks.", "JobSeeker", 1100, "WORK", "💵");
        addSet("s_work_12", "Work Environment", "WORK", "Remote work, hybrid model, company culture, and ergonomics.", "FutureWork", 950, "WORK", "🏢");

        // 8. TOEIC (12 sets)
        addSet("s_toeic_1", "TOEIC Listening Part 1", "TOEIC", "Photographs description vocabulary.", "TOEICMaster", 3200, "TOEIC", "📷");
        addSet("s_toeic_2", "TOEIC Reading Grammar", "TOEIC", "Part 5 and 6 incomplete sentences rules.", "GrammarKey", 2800, "TOEIC", "✏️");
        addSet("s_toeic_3", "TOEIC Business Terms", "TOEIC", "Commercial vocabulary, invoices, and shipping.", "BizExam", 2400, "TOEIC", "💼");
        addSet("s_toeic_4", "TOEIC Office Scenarios", "TOEIC", "Supplies, equipment repairs, and schedules.", "OfficePro", 2100, "TOEIC", "🗄️");
        addSet("s_toeic_5", "TOEIC Email Vocabulary", "TOEIC", "Business correspondence and memos.", "EmailGuide", 1800, "TOEIC", "📧");
        addSet("s_toeic_6", "TOEIC Photo Description", "TOEIC", "Action verbs and prepositional phrases.", "PhotoExam", 1500, "TOEIC", "🖼️");
        addSet("s_toeic_7", "TOEIC Incomplete Sentences", "TOEIC", "Word forms, tenses, and conjunctions.", "Score900", 1300, "TOEIC", "📝");
        addSet("s_toeic_8", "TOEIC Text Completion", "TOEIC", "Contextual word selection in short texts.", "TextAce", 1100, "TOEIC", "📖");
        addSet("s_toeic_9", "TOEIC Double Passages", "TOEIC", "Reading comprehension across connected texts.", "PassageMaster", 950, "TOEIC", "📑");
        addSet("s_toeic_10", "TOEIC Prepositions", "TOEIC", "Time, place, and direction preposition drills.", "PrepositionKey", 850, "TOEIC", "📍");
        addSet("s_toeic_11", "TOEIC Phrasal Verbs", "TOEIC", "Call off, set up, look forward to, fill out.", "VerbWizard", 750, "TOEIC", "⚡");
        addSet("s_toeic_12", "TOEIC Practice Test Set", "TOEIC", "Full mock exam key vocabulary words.", "TestPrepPro", 650, "TOEIC", "💯");

        // 9. OTHER (12 sets)
        addSet("s_oth_1", "General Expressions", "OTHER", "Idiomatic everyday phrases for casual talk.", "EnglishEveryday", 4200, "OTHER", "💬");
        addSet("s_oth_2", "Slang & Idioms", "OTHER", "Modern conversational English expressions.", "StreetTalk", 3600, "OTHER", "😎");
        addSet("s_oth_3", "Nature & Weather", "OTHER", "Climate, seasons, animals, and geography.", "EarthLover", 3000, "OTHER", "🌿");
        addSet("s_oth_4", "Animals & Pets", "OTHER", "Dogs, cats, wildlife, and veterinary terms.", "PetFriend", 2500, "OTHER", "🐶");
        addSet("s_oth_5", "Hobbies & Free Time", "OTHER", "Reading, gaming, gardening, and cooking.", "LeisureLife", 2100, "OTHER", "🎨");
        addSet("s_oth_6", "Shopping Words", "OTHER", "Discount, receipt, cashier, and size fitting.", "ShopperDelight", 1800, "OTHER", "🛍️");
        addSet("s_oth_7", "Computer Terms", "OTHER", "Hardware, software, internet, and cybersecurity.", "TechGeek", 1500, "OTHER", "💻");
        addSet("s_oth_8", "Daily Routines", "OTHER", "Waking up, commuting, cooking, and sleeping.", "LifeStyle", 1300, "OTHER", "🛌");
        addSet("s_oth_9", "Body Parts", "OTHER", "Head, shoulders, knees, toes, and anatomy.", "Health101", 1100, "OTHER", "🏃");
        addSet("s_oth_10", "Colors & Shapes", "OTHER", "Circle, square, crimson, turquoise, and patterns.", "DesignArt", 950, "OTHER", "🎨");
        addSet("s_oth_11", "Numbers & Time", "OTHER", "Fractions, percentages, telling time, and dates.", "MathBasic", 800, "OTHER", "🔢");
        addSet("s_oth_12", "Math Vocabulary", "OTHER", "Addition, subtraction, geometry, and equations.", "NumberCruncher", 700, "OTHER", "📐");

        // Pre-populate sample words for detail view
        initSampleWords();
    }

    private void addSet(String id, String title, String category, String description, String author, int likesCount, String levelBadge, String emoji) {
        StudySet set = new StudySet(id, title, category, description, 20, 10, levelBadge, emoji);
        set.setAuthor(author);
        set.setLikesCount(likesCount);
        allSets.add(set);
    }

    private void initSampleWords() {
        List<StudySetWord> phatAmWords = new ArrayList<>();
        phatAmWords.add(new StudySetWord("pronunciation", "/prəˌnʌn.siˈeɪ.ʃən/", "The way in which a word is pronounced."));
        phatAmWords.add(new StudySetWord("articulation", "/ɑːˌtɪk.jəˈleɪ.ʃən/", "The clear and distinct utterance of sounds."));
        phatAmWords.add(new StudySetWord("intonation", "/ˌɪn.təˈneɪ.ʃən/", "The rise and fall of the voice in speaking."));
        phatAmWords.add(new StudySetWord("rhythm", "/ˈrɪð.əm/", "A strong, regular, repeated pattern of sound."));
        phatAmWords.add(new StudySetWord("phonetics", "/fəˈnet.ɪks/", "The study and classification of speech sounds."));
        phatAmWords.add(new StudySetWord("syllable", "/ˈsɪl.ə.bəl/", "A unit of pronunciation having one vowel sound."));
        setWordsMap.put("s_ml_1", phatAmWords);
    }

    public List<StudySet> getSetsForFilter(String filter) {
        if ("MY SETS".equalsIgnoreCase(filter) || filter.startsWith("MY SETS")) {
            List<StudySet> mySets = new ArrayList<>(myCreatedSets);
            for (StudySet s : allSets) {
                if (bookmarkedSetIds.contains(s.getId()) && !mySets.contains(s)) {
                    mySets.add(s);
                }
            }
            return mySets;
        }

        if ("MOST LIKED".equalsIgnoreCase(filter) || filter.startsWith("MOST LIKED")) {
            List<StudySet> result = new ArrayList<>();
            for (StudySet s : allSets) {
                if ("MOST LIKED".equalsIgnoreCase(s.getCategory())) {
                    result.add(s);
                }
            }
            return result;
        }

        List<StudySet> result = new ArrayList<>();
        String cleanFilter = filter.replaceAll("\\s*\\d+.*", "").trim();
        for (StudySet s : allSets) {
            if (s.getCategory().equalsIgnoreCase(cleanFilter)) {
                result.add(s);
            }
        }
        if (result.isEmpty()) {
            // Fallback to top sets if filter clean match fails
            for (int i = 0; i < Math.min(12, allSets.size()); i++) {
                result.add(allSets.get(i));
            }
        }
        return result;
    }

    public List<StudySet> getDiscoverStudySetsForYou() {
        List<StudySet> forYou = new ArrayList<>();
        for (StudySet s : allSets) {
            if ("MOST LIKED".equalsIgnoreCase(s.getCategory())) {
                forYou.add(s);
                if (forYou.size() == 7) break;
            }
        }
        return forYou;
    }

    public void addCustomSet(StudySet set, List<StudySetWord> words) {
        myCreatedSets.add(set);
        allSets.add(0, set);
        if (words != null) {
            setWordsMap.put(set.getId(), words);
        }
    }

    public boolean toggleBookmark(String setId) {
        if (bookmarkedSetIds.contains(setId)) {
            bookmarkedSetIds.remove(setId);
            return false;
        } else {
            bookmarkedSetIds.add(setId);
            return true;
        }
    }

    public boolean isBookmarked(String setId) {
        return bookmarkedSetIds.contains(setId);
    }

    public List<StudySetWord> getWordsForSet(String setId) {
        if (setWordsMap.containsKey(setId)) {
            return setWordsMap.get(setId);
        }
        // Default words list if specific set is not in map
        List<StudySetWord> defaultWords = new ArrayList<>();
        defaultWords.add(new StudySetWord("pronunciation", "/prəˌnʌn.siˈeɪ.ʃən/", "The way in which a word is spoken."));
        defaultWords.add(new StudySetWord("fluency", "/ˈfluː.ən.si/", "The ability to speak or write easily and accurately."));
        defaultWords.add(new StudySetWord("vocabulary", "/vəˈkæb.jə.ler.i/", "The body of words used in a particular language."));
        defaultWords.add(new StudySetWord("confidence", "/ˈkɑːn.fə.dəns/", "A feeling of self-assurance arising from appreciation."));
        defaultWords.add(new StudySetWord("expression", "/ɪkˈspreʃ.ən/", "The process of making known one's thoughts or feelings."));
        return defaultWords;
    }

    public StudySet getSetById(String id) {
        for (StudySet s : allSets) {
            if (s.getId().equals(id)) return s;
        }
        return null;
    }
}

// Updated for SpeakMate modular release
