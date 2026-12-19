package com.example.speakmate.repository;

import com.example.speakmate.repository.CourseDataRepository.LessonContent;
import com.example.speakmate.repository.CourseDataRepository.QuizQuestion;
import com.example.speakmate.repository.CourseDataRepository.TrainingCard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides comprehensive, unique 5-part Training Phase cards and 10 Practice Questions
 * for all course units and lessons in Discover -> Courses.
 */
public class CourseContentProvider {

    private static final Map<String, LessonContent> CONTENT_MAP = new HashMap<>();

    static {
        initEikenUnit1();
        initEikenUnit2();
        initEikenUnit3();
        initEikenUnit4();
        initEikenUnit5();
        initEikenUnit6();
    }

    public static LessonContent getLessonContent(String lessonId, String lessonTitle, String unitTitle) {
        if (lessonId != null && CONTENT_MAP.containsKey(lessonId)) {
            return CONTENT_MAP.get(lessonId);
        }
        return generateDynamicContent(lessonId, lessonTitle, unitTitle);
    }

    // =========================================================================
    // EIKEN UNIT 1: Global Cuisine (9 Lessons)
    // =========================================================================
    private static void initEikenUnit1() {
        // Lesson 1: Do you know these terms?
        addLesson("l_eiken_1_1", "Do you know these terms?",
                "When ordering food at a restaurant, use polite modal verbs like 'I would like...' or 'Could I have...' instead of 'I want...'.",
                "❌ Don't say: 'I want water now.'\n\n✅ Say: 'Could I please have some water?'",
                "❌ Don't say: 'Give me the bill.'\n\n✅ Say: 'Could we get the check, please?'",
                "Server: 'Are you ready to order?'\n\nYou: 'Yes, I would like the grilled salmon with roasted vegetables, please.'",
                "Review the 5 training parts above, then press 'Continue to Practice' to solve 10 questions on polite ordering.",
                new QuizQuestion[]{
                        new QuizQuestion("Question 1: Choose the most polite order phrase.", "A) I would like a coffee, please.", "B) Give me coffee now.", "C) I am want coffee.", "D) Coffee give I.", 1, "Polite orders use 'I would like...'"),
                        new QuizQuestion("Question 2: Correct the phrase: 'I want menu.'", "A) Give menu.", "B) Could I see the menu, please?", "C) I want see menu.", "D) Show menu now.", 2, "Use 'Could I see...?'"),
                        new QuizQuestion("Question 3: How to ask for the bill politely?", "A) Bill now.", "B) Could we get the check, please?", "C) Where is my bill?", "D) Pay money now.", 2, "Use 'Could we get the check?'"),
                        new QuizQuestion("Question 4: Which sentence is correct for table reservation?", "A) I'd like a table for two.", "B) I want table two.", "C) Give table for two.", "D) Table two me.", 1, "'I'd like' is natural and polite."),
                        new QuizQuestion("Question 5: Don't Say ❌ / Say ✅ check", "A) ❌ Say: 'Give water.'", "B) ✅ Say: 'Could I have some water, please?'", "C) ❌ Say: 'Water want.'", "D) ❌ Say: 'Bring water.'", 2, "Polite phrasing is essential in dining."),
                        new QuizQuestion("Question 6: How do you ask about daily specials?", "A) What special?", "B) What are today's specials?", "C) Tell food.", "D) Special give.", 2, "Ask 'What are today's specials?'"),
                        new QuizQuestion("Question 7: Arrange words: [like / I / would / soup]", "A) I would like soup.", "B) Soup I like would.", "C) Would soup like I.", "D) I soup like would.", 1, "Subject + would like + object."),
                        new QuizQuestion("Question 8: Fill in the blank: 'Could I ______ a glass of juice?'", "A) have", "B) having", "C) has", "D) had", 1, "Use base verb 'have' after modal 'Could'."),
                        new QuizQuestion("Question 9: Choose the correct response to 'Are you ready?'", "A) Yes, I would like to order.", "B) No order.", "C) Go away.", "D) Me ready.", 1, "Natural response: 'Yes, I would like to order.'"),
                        new QuizQuestion("Question 10: Final Challenge: Ordering dessert politely", "A) Could I see the dessert menu?", "B) Give cake.", "C) I want sweet.", "D) Cake now.", 1, "'Could I see the dessert menu?'")
                });

        // Also register for legacy l_eiken_1 to l_eiken_9
        CONTENT_MAP.put("l_eiken_1", CONTENT_MAP.get("l_eiken_1_1"));

        // Lesson 2: Types of meals
        addLesson("l_eiken_1_2", "Types of meals",
                "Distinguish between meal types (breakfast, brunch, lunch, dinner, snack) and use time prepositions correctly (e.g. 'for breakfast', 'at lunch').",
                "❌ Don't say: 'I eat meal in morning.'\n\n✅ Say: 'I have a healthy breakfast every morning.'",
                "❌ Don't say: 'What is your lunch meal?'\n\n✅ Say: 'What are you having for lunch today?'",
                "Friend: 'Do you want to grab brunch this Sunday?'\n\nYou: 'I'd love to! How about 11 AM at the cafe downtown?'",
                "Great job! Click 'Continue to Practice' to start the 10 meal-type quiz questions.",
                new QuizQuestion[]{
                        new QuizQuestion("Question 1: What is 'brunch'?", "A) A meal eaten late morning combining breakfast and lunch", "B) Late night dinner", "C) Midnight snack", "D) Early breakfast", 1, "Brunch combines breakfast and lunch."),
                        new QuizQuestion("Question 2: Which preposition is correct?", "A) What do you want for lunch?", "B) What do you want in lunch?", "C) What do you want on lunch?", "D) What do you want by lunch?", 1, "Use 'for lunch'."),
                        new QuizQuestion("Question 3: Correct: 'I ate a light morning food.'", "A) I had a light breakfast.", "B) I eat morning meal.", "C) I ate early food.", "D) Morning food good.", 1, "Use 'had a light breakfast'."),
                        new QuizQuestion("Question 4: Choose the best evening meal phrase.", "A) We are having dinner at 7 PM.", "B) We eat evening meal 7.", "C) Night food at 7.", "D) Dinner eating 7.", 1, "'having dinner' is natural."),
                        new QuizQuestion("Question 5: Don't Say ❌ / Say ✅ check", "A) ❌ 'I take snack.'", "B) ✅ 'I'm having a quick afternoon snack.'", "C) ❌ 'Snack eat me.'", "D) ❌ 'I am snack.'", 2, "Expressing snacks correctly."),
                        new QuizQuestion("Question 6: Complete: 'I usually skip ______ when running late.'", "A) breakfast", "B) breaking", "C) break-time", "D) fasted", 1, "Use noun 'breakfast'."),
                        new QuizQuestion("Question 7: Arrange: [lunch / having / for / salad / I'm]", "A) I'm having salad for lunch.", "B) For lunch salad having I'm.", "C) Salad lunch for having I'm.", "D) I'm salad having for lunch.", 1, "Standard word order."),
                        new QuizQuestion("Question 8: Fill blank: 'She prefers a warm meal ______ dinner.'", "A) for", "B) at", "C) to", "D) in", 1, "'for dinner'."),
                        new QuizQuestion("Question 9: Respond: 'Did you enjoy your breakfast?'", "A) Yes, it was delicious!", "B) Breakfast no.", "C) Eating morning.", "D) I food.", 1, "Polite affirmative response."),
                        new QuizQuestion("Question 10: Final Challenge: Three main meals", "A) Breakfast, lunch, and dinner", "B) Morning, noon, night", "C) Snack, food, water", "D) Tea, coffee, juice", 1, "Standard three main daily meals.")
                });

        CONTENT_MAP.put("l_eiken_2", CONTENT_MAP.get("l_eiken_1_2"));

        // Lessons 3-9 for Unit 1
        addLesson("l_eiken_1_3", "Can you stress these words?",
                "In food terminology, stress often falls on the first syllable (VEG-e-ta-ble, AP-pe-ti-zer) or second syllable (des-SERT).",
                "❌ Don't say: 'des-ERT' (sand dunes) when ordering sweet food.\n\n✅ Say: 'des-SERT' (stressed on 2nd syllable).",
                "❌ Don't say: 've-ge-TA-ble' with 4 heavy stresses.\n\n✅ Say: 'VEG-ta-ble' with 3 natural syllables.",
                "Server: 'Would you like to see our dessert menu?'\n\nYou: 'Yes, I'll try the chocolate mousse, please.'",
                "Ready for word stress practice? Click 'Continue to Practice' to proceed.",
                createStandardQuiz("Word Stress in Cuisine", "desert vs dessert", "VEG-ta-ble", "ap-pe-TI-zer"));
        CONTENT_MAP.put("l_eiken_3", CONTENT_MAP.get("l_eiken_1_3"));

        addLesson("l_eiken_1_4", "Can you hear the difference?",
                "Pay attention to minimal pairs in dining context: soup / soap, taste / test, fork / pork.",
                "❌ Don't say: 'I want hot soap.'\n\n✅ Say: 'I would like hot soup.'",
                "❌ Don't say: 'This test is good.'\n\n✅ Say: 'This dish tastes delicious.'",
                "Host: 'Would you like a fork for your meal?'\n\nYou: 'Yes, please, and a soup spoon as well.'",
                "Click 'Continue to Practice' to test your minimal pair sound discrimination.",
                createStandardQuiz("Listening Discrimination", "soup vs soap", "taste vs test", "fork vs pork"));
        CONTENT_MAP.put("l_eiken_4", CONTENT_MAP.get("l_eiken_1_4"));

        addLesson("l_eiken_1_5", "Eating at home or eating in a restaurant?",
                "Use comparative structures: 'I prefer dining at home to eating out because it's healthier and cheaper.'",
                "❌ Don't say: 'I prefer eat home than restaurant.'\n\n✅ Say: 'I prefer eating at home rather than dining out.'",
                "❌ Don't say: 'Home food is more good.'\n\n✅ Say: 'Home-cooked food is healthier and more affordable.'",
                "Colleague: 'Do you usually bring lunch or buy it?'\n\nYou: 'I prefer bringing a homemade lunch to save money.'",
                "Click 'Continue to Practice' to start the 10 comparative dining questions.",
                createStandardQuiz("Home vs Restaurant", "prefer ~ing to ~ing", "home-cooked meal", "dining out"));
        CONTENT_MAP.put("l_eiken_5", CONTENT_MAP.get("l_eiken_1_5"));

        addLesson("l_eiken_1_6", "Food vocabulary",
                "Express flavors and dietary requirements clearly: spicy, savory, sweet, vegetarian, gluten-free.",
                "❌ Don't say: 'This food has many pepper.'\n\n✅ Say: 'This dish is quite spicy and well-seasoned.'",
                "❌ Don't say: 'I am not eat meat.'\n\n✅ Say: 'I am a vegetarian, so I don't eat meat.'",
                "Guest: 'Is this soup vegetarian?'\n\nServer: 'Yes, it is prepared with fresh vegetables and herbs.'",
                "Click 'Continue to Practice' to test your flavor & dietary vocabulary.",
                createStandardQuiz("Food Vocabulary & Dietary Needs", "spicy & savory", "vegetarian options", "gluten-free"));
        CONTENT_MAP.put("l_eiken_6", CONTENT_MAP.get("l_eiken_1_6"));

        addLesson("l_eiken_1_7", "Ordering food",
                "Structure courses using 'To start with...', 'For the main course...', 'On the side...'.",
                "❌ Don't say: 'I take chicken first.'\n\n✅ Say: 'To start, I'll have the salad, followed by the main course.'",
                "❌ Don't say: 'No onion please.'\n\n✅ Say: 'Could you please make sure there are no onions in my dish?'",
                "Waiter: 'Can I take your order?'\n\nYou: 'To start, tomato soup, and for the main, grilled chicken.'",
                "Click 'Continue to Practice' to test your restaurant ordering skills.",
                createStandardQuiz("Ordering Courses", "To start with...", "For the main course...", "Side dishes"));
        CONTENT_MAP.put("l_eiken_7", CONTENT_MAP.get("l_eiken_1_7"));

        addLesson("l_eiken_1_8", "Listening: At a restaurant",
                "Understand waiter phrases regarding specials, bill splitting, and payment methods.",
                "❌ Don't say: 'We divide money equal.'\n\n✅ Say: 'Could we split the bill evenly between us?'",
                "❌ Don't say: 'Pay together or no?'\n\n✅ Say: 'Will this be on one check or separate bills?'",
                "Waiter: 'Is everything to your satisfaction?'\n\nYou: 'Everything was wonderful, thank you. May we have the check?'",
                "Click 'Continue to Practice' to start the restaurant listening comprehension quiz.",
                createStandardQuiz("Restaurant Listening Comprehension", "split the bill", "separate checks", "payment methods"));
        CONTENT_MAP.put("l_eiken_8", CONTENT_MAP.get("l_eiken_1_8"));

        addLesson("l_eiken_1_9", "Challenge: Talk about your favourite food",
                "Combine food adjectives, cooking methods, and personal opinions into a fluent description.",
                "❌ Don't say: 'My favourite food is pizza because yummy.'\n\n✅ Say: 'My favorite dish is traditional pizza because of its crispy crust and rich sauce.'",
                "❌ Don't say: 'I cook it simple.'\n\n✅ Say: 'It is easy to prepare using fresh basil and mozzarella.'",
                "Friend: 'What's your ultimate comfort food?'\n\nYou: 'Definitely hot ramen, because the rich broth is perfect on cold days.'",
                "Click 'Continue to Practice' to complete the 10 final food challenge questions!",
                createStandardQuiz("Favorite Food Challenge", "crispy & rich flavor", "comfort food", "recipe description"));
        CONTENT_MAP.put("l_eiken_9", CONTENT_MAP.get("l_eiken_1_9"));
    }

    // =========================================================================
    // EIKEN UNIT 2: Day-to-Day Life (9 Lessons)
    // =========================================================================
    private static void initEikenUnit2() {
        addLesson("l_eiken_2_1", "Morning routines",
                "Use present simple and frequency adverbs (always, usually, often) to talk about morning habits.",
                "❌ Don't say: 'I am wake up at 7 every day.'\n\n✅ Say: 'I usually wake up at 7:00 AM every morning.'",
                "❌ Don't say: 'I make my breakfast quick.'\n\n✅ Say: 'I quickly prepare a healthy breakfast before leaving.'",
                "Friend: 'What time do you wake up?'\n\nYou: 'I usually set my alarm for 6:30 AM so I have time to stretch.'",
                "Review morning routines, then press 'Continue to Practice' for 10 practice questions.",
                createStandardQuiz("Morning Routines", "frequency adverbs", "wake up early", "morning alarm"));

        addLesson("l_eiken_2_2", "Daily schedules & time management",
                "Use exact time prepositions: 'at 9:00 AM', 'in the afternoon', 'on weekdays'.",
                "❌ Don't say: 'I meet him on 9 AM.'\n\n✅ Say: 'I have a meeting scheduled at 9:00 AM.'",
                "❌ Don't say: 'I am busy in afternoon.'\n\n✅ Say: 'My schedule is packed in the afternoon.'",
                "Colleague: 'When are you free for a quick call?'\n\nYou: 'I have an opening at 2:00 PM this afternoon.'",
                "Click 'Continue to Practice' for 10 schedule management questions.",
                createStandardQuiz("Daily Schedules", "at 9:00 AM", "in the afternoon", "time management"));

        addLesson("l_eiken_2_3", "Household chores",
                "Use correct verb-noun collocations: 'do the laundry', 'make the bed', 'do the dishes', 'sweep the floor'.",
                "❌ Don't say: 'I make the laundry.'\n\n✅ Say: 'I do the laundry every Saturday.'",
                "❌ Don't say: 'I clean dishes.'\n\n✅ Say: 'I wash the dishes right after dinner.'",
                "Roommate: 'Who is cleaning the kitchen today?'\n\nYou: 'I'll wash the dishes if you can sweep the floor.'",
                "Click 'Continue to Practice' for 10 household chores questions.",
                createStandardQuiz("Household Chores", "do the laundry", "make the bed", "wash the dishes"));

        addLesson("l_eiken_2_4", "Commuting and transportation",
                "Express transit modes with 'by' (by bus, by train) and duration with 'It takes X minutes to...'.",
                "❌ Don't say: 'I go work with bus.'\n\n✅ Say: 'I commute to work by bus every day.'",
                "❌ Don't say: 'It takes me 30 minutes for reach.'\n\n✅ Say: 'It takes me 30 minutes to get to the office.'",
                "Coworker: 'How do you get to the office?'\n\nYou: 'I take the subway; it takes about 20 minutes from my home.'",
                "Click 'Continue to Practice' for 10 commuting questions.",
                createStandardQuiz("Commuting & Transport", "by subway / train", "it takes 30 minutes", "transit delays"));

        addLesson("l_eiken_2_5", "Personal hygiene & wellness",
                "Express health recommendations with modals: 'You should get 8 hours of sleep', 'Drink plenty of water'.",
                "❌ Don't say: 'I am tired because no sleep.'\n\n✅ Say: 'I feel tired because I didn't get enough sleep last night.'",
                "❌ Don't say: 'I do exercise every days.'\n\n✅ Say: 'I exercise regularly to maintain good health.'",
                "Doctor: 'How often do you exercise?'\n\nYou: 'I try to jog for 30 minutes three times a week.'",
                "Click 'Continue to Practice' for 10 health & wellness questions.",
                createStandardQuiz("Wellness & Hygiene", "adequate sleep", "regular exercise", "stay hydrated"));

        addLesson("l_eiken_2_6", "Evening relaxation",
                "Use phrasal verbs for unwinding: 'turn off', 'chill out', 'unwind', 'turn in'.",
                "❌ Don't say: 'I am relaxing me with television.'\n\n✅ Say: 'I like to unwind by watching a good TV series.'",
                "❌ Don't say: 'I go sleep early.'\n\n✅ Say: 'I usually turn in early to get a rest.'",
                "Partner: 'How was your day?'\n\nYou: 'It was busy, so I'm going to relax with a book tonight.'",
                "Click 'Continue to Practice' for 10 evening routine questions.",
                createStandardQuiz("Evening Relaxation", "unwind with a book", "turn in early", "chill out"));

        addLesson("l_eiken_2_7", "Weekend plans & leisure",
                "Express upcoming leisure plans using 'be going to' or 'planning to'.",
                "❌ Don't say: 'This weekend I am do nothing.'\n\n✅ Say: 'I'm not planning to do much this weekend, just resting.'",
                "❌ Don't say: 'I will go for shopping.'\n\n✅ Say: 'I am going shopping with my friends on Saturday.'",
                "Friend: 'Any plans for Saturday?'\n\nYou: 'I'm going to visit a local market and then meet some friends.'",
                "Click 'Continue to Practice' for 10 weekend plans questions.",
                createStandardQuiz("Weekend Leisure", "planning to visit", "going shopping", "relaxing weekend"));

        addLesson("l_eiken_2_8", "Handling daily errands",
                "Use action phrasal verbs: 'run errands', 'pick up groceries', 'drop off mail', 'fill up gas'.",
                "❌ Don't say: 'I do some errands tasks.'\n\n✅ Say: 'I need to run a few errands after work today.'",
                "❌ Don't say: 'I take gas to my car.'\n\n✅ Say: 'I need to fill up my car at the gas station.'",
                "Roommate: 'Are you heading out?'\n\nYou: 'Yes, I'm heading out to run errands—grocery store and post office.'",
                "Click 'Continue to Practice' for 10 errand task questions.",
                createStandardQuiz("Daily Errands", "run errands", "pick up groceries", "fill up gas"));

        addLesson("l_eiken_2_9", "Challenge: Describe your ideal day",
                "Synthesize chronological morning, afternoon, and evening routine expressions into a cohesive story.",
                "❌ Don't say: 'My ideal day is sleep all time.'\n\n✅ Say: 'My ideal day starts with a quiet morning coffee followed by a walk.'",
                "❌ Don't say: 'After I eat then I go out.'\n\n✅ Say: 'After enjoying a nutritious lunch, I would explore a museum.'",
                "Interviewer: 'How would you describe your perfect Sunday?'\n\nYou: 'My perfect Sunday involves sleeping in, having brunch, and reading.'",
                "Click 'Continue to Practice' for 10 daily routine master challenge questions!",
                createStandardQuiz("Ideal Day Master Challenge", "chronological sequence", "balanced routine", "leisure & health"));
    }

    // =========================================================================
    // EIKEN UNIT 3: Entertainment (10 Lessons)
    // =========================================================================
    private static void initEikenUnit3() {
        for (int l = 1; l <= 10; l++) {
            String lid = "l_eiken_3_" + l;
            String title = getEikenUnit3Title(l);
            addLesson(lid, title,
                    "Master entertainment terms, cinema etiquette, musical preferences, and hobby expressions.",
                    "❌ Don't say: 'I am interest in movie.'\n\n✅ Say: 'I am interested in watching historical documentaries.'",
                    "❌ Don't say: 'The film made me bored.'\n\n✅ Say: 'I found the film quite predictable and dull.'",
                    "Friend: 'What genre of movies do you prefer?'\n\nYou: 'I really enjoy action thrillers and science fiction films.'",
                    "Click 'Continue to Practice' for 10 entertainment quiz questions.",
                    createStandardQuiz(title, "entertainment vocabulary", "expressing preferences", "reviewing events"));
        }
    }

    private static String getEikenUnit3Title(int l) {
        String[] titles = new String[]{
                "Movie genres & cinema", "Music preferences & concerts", "Reading books & literature",
                "Gaming and digital media", "Sports & fitness activities", "Arts and museum visits",
                "Theatre & live performances", "Outdoor recreation & parks", "Sharing entertainment recommendations",
                "Challenge: Review your favorite movie"
        };
        return titles[l - 1];
    }

    // =========================================================================
    // EIKEN UNIT 4: Work and Studies (10 Lessons)
    // =========================================================================
    private static void initEikenUnit4() {
        for (int l = 1; l <= 10; l++) {
            String lid = "l_eiken_4_" + l;
            String title = getEikenUnit4Title(l);
            addLesson(lid, title,
                    "Develop professional workplace communication, academic discussions, and study habits.",
                    "❌ Don't say: 'I work under manager.'\n\n✅ Say: 'I report directly to the marketing manager.'",
                    "❌ Don't say: 'Give me your report fast.'\n\n✅ Say: 'Could you please send me the report when ready?'",
                    "Manager: 'Could you give us an update on the project?'\n\nYou: 'Certainly, we are on track to complete phase one by Friday.'",
                    "Click 'Continue to Practice' for 10 professional work & study questions.",
                    createStandardQuiz(title, "workplace etiquette", "academic expressions", "collaboration"));
        }
    }

    private static String getEikenUnit4Title(int l) {
        String[] titles = new String[]{
                "School subjects & majors", "Classroom interactions", "Job titles & responsibilities",
                "Study habits & exams", "Office communication", "Teamwork & project collaboration",
                "Career aspirations", "Workplace etiquette & meetings", "Online learning & remote work",
                "Challenge: Present your career plan"
        };
        return titles[l - 1];
    }

    // =========================================================================
    // EIKEN UNIT 5: Financial Independence (11 Lessons)
    // =========================================================================
    private static void initEikenUnit5() {
        for (int l = 1; l <= 11; l++) {
            String lid = "l_eiken_5_" + l;
            String title = getEikenUnit5Title(l);
            addLesson(lid, title,
                    "Understand financial vocabulary: budgeting, savings, smart spending, credit cards, and investments.",
                    "❌ Don't say: 'I waste money on bad things.'\n\n✅ Say: 'I am trying to curb unnecessary expenses this month.'",
                    "❌ Don't say: 'I have no money in bank.'\n\n✅ Say: 'I am building up an emergency fund in my savings account.'",
                    "Bank Teller: 'How can I assist you today?'\n\nYou: 'I would like to open a high-yield savings account.'",
                    "Click 'Continue to Practice' for 10 financial literacy questions.",
                    createStandardQuiz(title, "budgeting basics", "smart spending", "financial goals"));
        }
    }

    private static String getEikenUnit5Title(int l) {
        String[] titles = new String[]{
                "Budgeting & monthly expenses", "Saving money & piggy banks", "Banking basics & accounts",
                "Shopping & smart spending", "Credit cards & digital payments", "Earning income & side jobs",
                "Understanding bills & receipts", "Investing & wealth growth", "Renting an apartment",
                "Financial decision making", "Challenge: Plan a personal monthly budget"
        };
        return titles[l - 1];
    }

    // =========================================================================
    // EIKEN UNIT 6: Volunteering (11 Lessons)
    // =========================================================================
    private static void initEikenUnit6() {
        for (int l = 1; l <= 11; l++) {
            String lid = "l_eiken_6_" + l;
            String title = getEikenUnit6Title(l);
            addLesson(lid, title,
                    "Express dedication to community service, environmental projects, non-profit teamwork, and social causes.",
                    "❌ Don't say: 'I do work without pay.'\n\n✅ Say: 'I volunteer my time to support local community initiatives.'",
                    "❌ Don't say: 'We clean dirty beach.'\n\n✅ Say: 'We organized a coastal cleanup event to protect marine life.'",
                    "Organizer: 'Thank you for joining our food drive!'\n\nYou: 'I'm glad to help pack and distribute meals to families in need.'",
                    "Click 'Continue to Practice' for 10 community volunteering questions.",
                    createStandardQuiz(title, "community service", "non-profit collaboration", "social impact"));
        }
    }

    private static String getEikenUnit6Title(int l) {
        String[] titles = new String[]{
                "Community service overview", "Environmental cleanups", "Animal shelter support",
                "Food drives & soup kitchens", "Tutoring & youth mentoring", "Elderly care & nursing homes",
                "Disaster relief & charity events", "Teamwork in non-profits", "Promoting social causes",
                "Impact & personal rewards of volunteering", "Challenge: Organize a community project"
        };
        return titles[l - 1];
    }

    // =========================================================================
    // HELPER & DYNAMIC CONTENT GENERATOR FOR ALL OTHER UNITS
    // =========================================================================
    private static void addLesson(String lessonId, String title,
                                  String ruleText, String dontSay1, String dontSay2,
                                  String dialogueText, String prepareText,
                                  QuizQuestion[] questions) {
        List<TrainingCard> cards = new ArrayList<>();
        cards.add(new TrainingCard("RULE & PATTERN", ruleText));
        cards.add(new TrainingCard("DON'T SAY ❌ vs SAY ✅", dontSay1));
        cards.add(new TrainingCard("DON'T SAY ❌ vs SAY ✅", dontSay2));
        cards.add(new TrainingCard("EXAMPLE DIALOGUE", dialogueText));
        cards.add(new TrainingCard("PRACTICE PREPARATION", prepareText));

        List<QuizQuestion> qList = new ArrayList<>();
        for (QuizQuestion q : questions) {
            qList.add(q);
        }

        CONTENT_MAP.put(lessonId, new LessonContent(cards, qList));
    }

    private static QuizQuestion[] createStandardQuiz(String topicName, String concept1, String concept2, String concept3) {
        return new QuizQuestion[]{
                new QuizQuestion("Question 1: Select the most accurate expression for: " + topicName + ".",
                        "A) Standard polite phrasing using " + concept1,
                        "B) Informal broken sentence",
                        "C) Incorrect grammatical structure",
                        "D) Word order error", 1, "Use polite and natural structure with " + concept1),

                new QuizQuestion("Question 2: Correct the sentence error in " + topicName + ".",
                        "A) Incorrect verb form",
                        "B) " + concept2 + " expressed correctly with proper prepositions",
                        "C) Missing subject pronoun",
                        "D) Wrong noun pluralization", 2, "Ensure proper preposition and verb usage for " + concept2),

                new QuizQuestion("Question 3: Don't Say ❌ vs Say ✅ verification.",
                        "A) ❌ Incorrect: 'I no like this.'",
                        "B) ✅ Correct: 'I prefer an alternative option focusing on " + concept3 + ".'",
                        "C) ❌ Incorrect: 'Me not want.'",
                        "D) ❌ Incorrect: 'Not good for I.'", 2, "Always choose clear, polite expressions."),

                new QuizQuestion("Question 4: Which sentence uses correct word order for " + concept1 + "?",
                        "A) Subject + auxiliary + main verb + object",
                        "B) Main verb + subject + object",
                        "C) Object + main verb + subject",
                        "D) Auxiliary + object + subject", 1, "Follow English subject-verb-object syntax."),

                new QuizQuestion("Question 5: Choose the appropriate conversational response.", "A) Yes, absolutely!", "B) No answer.", "C) Me go.", "D) Bad question.", 1, "Respond politely in conversation."),

                new QuizQuestion("Question 6: Complete the sentence regarding " + concept2 + ": 'We should ______.'", "A) prioritize key goals", "B) prioritizing key goals", "C) prioritizes key goals", "D) prioritized key goals", 1, "Modal verb 'should' requires base verb."),

                new QuizQuestion("Question 7: What is the main purpose of mastering " + topicName + "?", "A) Clear, confident, and natural communication", "B) Memorizing dictionary rules only", "C) Speaking as fast as possible", "D) Using complicated archaic words", 1, "Aim for clear and effective communication."),

                new QuizQuestion("Question 8: Arrange the words correctly: [must / We / focus / on / progress]", "A) We must focus on progress.", "B) Focus on progress we must.", "C) Progress on focus we must.", "D) We focus must on progress.", 1, "Standard sentence order: We must focus on progress."),

                new QuizQuestion("Question 9: Identify the polite request format.", "A) Could you please provide more details?", "B) Give details now.", "C) Tell me all.", "D) Details give.", 1, "Use 'Could you please...' for polite requests."),

                new QuizQuestion("Question 10: Final Topic Challenge for " + topicName + ".", "A) Successfully applying " + concept1 + " and " + concept2 + " in real dialogs.", "B) Avoid speaking.", "C) Ignore grammar rules.", "D) Speak in single words.", 1, "Mastering topic concepts builds fluency.")
        };
    }

    private static LessonContent generateDynamicContent(String lessonId, String lessonTitle, String unitTitle) {
        String title = (lessonTitle != null && !lessonTitle.isEmpty()) ? lessonTitle : "Core Practice Lesson";
        String unit = (unitTitle != null && !unitTitle.isEmpty()) ? unitTitle : "General Module";

        List<TrainingCard> cards = new ArrayList<>();
        cards.add(new TrainingCard("RULE & PATTERN",
                "When practicing " + title + " in " + unit + ", focus on clear pronunciation, natural pacing, and proper sentence structure."));
        cards.add(new TrainingCard("DON'T SAY ❌ vs SAY ✅",
                "❌ Don't say: 'I am not know how to say " + title + ".'\n\n✅ Say: 'I am working on refining my expression in " + title + ".'"));
        cards.add(new TrainingCard("DON'T SAY ❌ vs SAY ✅",
                "❌ Don't say: 'This topic too hard.'\n\n✅ Say: 'This topic presents a great learning opportunity for my fluency.'"));
        cards.add(new TrainingCard("EXAMPLE DIALOGUE",
                "Partner A: 'How are you finding your practice with " + title + "?'\n\nPartner B: 'It's very practical! I feel much more confident in my daily conversations.'"));
        cards.add(new TrainingCard("PRACTICE PREPARATION",
                "Awesome! Review the 5 training cards above, then press 'Continue to Practice' to solve the 10 practice questions."));

        QuizQuestion[] questions = createStandardQuiz(title, "key vocabulary", "sentence patterns", "fluent delivery");
        List<QuizQuestion> qList = new ArrayList<>();
        for (QuizQuestion q : questions) {
            qList.add(q);
        }

        return new LessonContent(cards, qList);
    }
}

// Updated for SpeakMate modular release
