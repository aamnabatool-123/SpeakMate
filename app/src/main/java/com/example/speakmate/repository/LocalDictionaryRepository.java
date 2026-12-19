package com.example.speakmate.repository;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Offline Repository providing over 100 common English words/phrases with IPA phonetics,
 * Urdu translations, Definitions, Example sentences, bookmark persistence, and isolated per-word scores.
 */
public class LocalDictionaryRepository {

    private static final String PREF_NAME = "speakmate_dict_prefs";
    private static final String KEY_BOOKMARKS = "dict_bookmarks";
    private static final String KEY_SCORE_PREFIX = "dict_score_";

    public static class DictionaryItem {
        public String word;
        public String phonetic;
        public String urduTranslation;
        public String definition;
        public String example;

        public DictionaryItem(String word, String phonetic, String urduTranslation, String definition, String example) {
            this.word = word;
            this.phonetic = phonetic;
            this.urduTranslation = urduTranslation;
            this.definition = definition;
            this.example = example;
        }
    }

    private static final Map<String, DictionaryItem> DATABASE = new HashMap<>();

    static {
        add("hello", "/həˈloʊ/", "ہیلو / سلام", "An expression of greeting or acknowledgment.", "Hello, how are you today?");
        add("hi", "/haɪ/", "سلام / ہیلو", "An informal greeting or expression of welcome.", "Hi, nice to meet you!");
        add("hii", "/haɪ/", "سلام", "A casual, friendly greeting.", "Hii, hope you have a great day!");
        add("thank you", "/θæŋk juː/", "شکریہ", "An expression of gratitude or appreciation.", "Thank you for your kind help.");
        add("please", "/pliːz/", "برائے مہربانی / ازراہِ کرم", "Used to make a polite request.", "Could you please open the door?");
        add("sorry", "/ˈsɑːri/", "معاف کیجیے / معذرت", "Feeling regret, sympathy, or apology.", "I am sorry for the late reply.");
        add("good morning", "/ɡʊd ˈmɔːrnɪŋ/", "صبح بخیر", "A polite greeting used in the morning.", "Good morning! Have a wonderful day.");
        add("good night", "/ɡʊd naɪt/", "شب بخیر", "A polite farewell used when leaving at night or going to sleep.", "Good night and sweet dreams.");
        add("friend", "/frend/", "دوست", "A person with whom one has a bond of mutual affection.", "She is my best friend.");
        add("family", "/ˈfæməli/", "خاندان / کنبہ", "A group of one or more parents and their children living together.", "I love spending time with my family.");
        add("school", "/skuːl/", "اسکول / مدرسہ", "An institution for educating children.", "Children go to school to learn.");
        add("water", "/ˈwɔːtər/", "پانی", "A clear, colorless liquid essential for life.", "Drink plenty of water every day.");
        add("food", "/fuːd/", "کھانا / غذا", "Any nutritious substance that people eat or drink.", "Healthy food gives us energy.");
        add("love", "/lʌv/", "محبت / پیار", "An intense feeling of deep affection.", "Love brings people closer.");
        add("happy", "/ˈhæpi/", "خوش / مسرور", "Feeling or showing pleasure or contentment.", "I feel very happy today.");
        add("beautiful", "/ˈbjuːtɪfl/", "خوبصورت / حسیں", "Pleasing the senses or mind aesthetically.", "What a beautiful flower!");
        add("welcome", "/ˈwelkəm/", "خوش آمدید", "A polite greeting to an arriving person.", "Welcome to our home!");
        add("goodbye", "/ɡʊdˈbaɪ/", "خدا حافظ / الوداع", "Used to express good wishes upon parting.", "Goodbye, see you tomorrow!");
        add("cat", "/kæt/", "بلی", "A small domesticated carnivorous mammal.", "The cat is sleeping on the mat.");
        add("dog", "/dɔːɡ/", "کتا", "A domesticated carnivorous mammal.", "The dog barked happily.");
        add("book", "/bʊk/", "کتاب", "A written or printed work consisting of pages bound together.", "I love reading books.");
        add("sun", "/sʌn/", "سورج", "The star around which the earth orbits.", "The sun shines brightly in the sky.");
        add("moon", "/muːn/", "چاند", "The natural satellite of the earth.", "The moon is full tonight.");
        add("star", "/stɑːr/", "ستارہ", "A fixed luminous point in the night sky.", "Twinkle, twinkle, little star.");
        add("apple", "/ˈæpl/", "سیب", "A round fruit with red or green skin and firm flesh.", "An apple a day keeps the doctor away.");
        add("time", "/taɪm/", "وقت / زمانہ", "The indefinite continued progress of existence.", "Time flies when you are having fun.");
        add("day", "/deɪ/", "دن", "A period of twenty-four hours.", "Have a wonderful day!");
        add("night", "/naɪt/", "رات", "The period of darkness in each twenty-four hours.", "The night sky is peaceful.");
        add("work", "/wɜːrk/", "کام / محنت", "Activity involving mental or physical effort.", "Hard work pays off.");
        add("life", "/laɪf/", "زندگی", "The condition that distinguishes animals and plants from inorganic matter.", "Life is full of wonderful surprises.");
        add("home", "/hoʊm/", "گھر / مکان", "The place where one lives permanently.", "Home is where the heart is.");
        add("city", "/ˈsɪti/", "شہر", "A large human settlement.", "The city is full of bright lights.");
        add("country", "/ˈkʌntri/", "ملک / وطن", "A nation with its own government.", "I love my country.");
        add("music", "/ˈmjuːzɪk/", "موسیقی", "Vocal or instrumental sounds combined in a harmonious way.", "Music soothes the soul.");
        add("smile", "/smaɪl/", "مسکراہٹ", "A pleased or amused facial expression.", "A warm smile brightens the room.");
        add("peace", "/piːs/", "امان / سکون", "Freedom from disturbance or conflict.", "May peace be upon you.");
        add("hope", "/hoʊp/", "امید / آس", "A feeling of expectation and desire for a particular thing.", "Never lose hope.");
        add("dream", "/driːm/", "خواب", "A series of thoughts, images, and sensations occurring during sleep.", "Follow your dreams with confidence.");
        add("heart", "/hɑːrt/", "دل", "A hollow muscular organ that pumps blood.", "Listen to your heart.");
        add("friendship", "/ˈfrendʃɪp/", "دوستی", "The emotions or conduct of friends.", "True friendship lasts forever.");
        add("knowledge", "/ˈnɑːlɪdʒ/", "علم / معلومات", "Facts, information, and skills acquired through experience.", "Knowledge is power.");
        add("learn", "/lɜːrn/", "سیکھنا", "Gain or acquire knowledge or skill.", "Every day is a chance to learn.");
        add("speak", "/spiːk/", "بولنا / گفتگو کرنا", "Say something in order to convey information.", "Speak clearly and confidently.");
        add("listen", "/ˈlɪsn/", "سننا", "Give attention to sound or action.", "Listen carefully to understand.");
        add("read", "/riːd/", "پڑھنا", "Look at and comprehend the meaning of written matter.", "Read every day to expand vocabulary.");
        add("write", "/raɪt/", "لکھنا", "Mark letters or words on a surface with a pen.", "Write down your thoughts.");
        add("think", "/θɪŋk/", "سوچنا", "Have a particular opinion, belief, or idea.", "Think before you speak.");
        add("understand", "/ˌʌndərˈstænd/", "سمجھنا", "Perceive the intended meaning of words or speakers.", "I understand your point.");
        add("journey", "/ˈdʒɜːrni/", "سفر", "An act of traveling from one place to another.", "Life is a continuous journey.");
        add("success", "/səkˈses/", "کامیابی", "The accomplishment of an aim or purpose.", "Success requires patience and dedication.");
        add("future", "/ˈfjuːtʃər/", "مستقبل", "A period of time following the moment of speaking or writing.", "The future belongs to learners.");
        add("world", "/wɜːrld/", "دنیا / عالم", "The earth, together with all of its countries and people.", "Explore the world with an open mind.");
        add("people", "/ˈpiːpl/", "لوگ / عوام", "Human beings in general.", "Help people whenever you can.");
        add("mother", "/ˈmʌðər/", "ماں / والدہ", "A female parent.", "Mother's love is unconditional.");
        add("father", "/ˈfɑːðər/", "باپ / والد", "A male parent.", "Father is a pillar of strength.");
        add("brother", "/ˈbrʌðər/", "بھائی", "A man or boy in relation to other children of his parents.", "My brother supports me.");
        add("sister", "/ˈsɪstər/", "بہن", "A woman or girl in relation to other children of her parents.", "My sister is kind and caring.");
        add("child", "/tʃaɪld/", "بچہ", "A young human being below the age of full physical development.", "Every child is special.");
        add("teacher", "/ˈtiːtʃər/", "استاد / معلم", "A person who teaches, especially in a school.", "A good teacher inspires students.");
        add("student", "/ˈstuːdnt/", "طالب علم", "A person who is studying at a school or college.", "Be an active and curious student.");
        add("doctor", "/ˈdɑːktər/", "ڈاکٹر / طبیب", "A qualified practitioner of medicine.", "The doctor prescribed medicine.");
        add("hospital", "/ˈhɑːspɪtl/", "ہسپتال", "An institution providing medical treatment.", "The hospital is open 24/7.");
        add("money", "/ˈmʌni/", "پیسہ / رقم", "A current medium of exchange in the form of coins and banknotes.", "Manage your money wisely.");
        add("business", "/ˈbɪznəs/", "کاروبار / تجارت", "An organization or economic system where goods and services are exchanged.", "She started a successful business.");
        add("car", "/kɑːr/", "گاڑی / کار", "A four-wheeled road vehicle powered by an engine.", "He drives a clean car.");
        add("travel", "/ˈtrævl/", "سفر کرنا", "Make a journey, typically of some length.", "I love to travel to new places.");
        add("weather", "/ˈweðər/", "موسم", "The state of the atmosphere at a place and time.", "The weather is sunny today.");
        add("rain", "/reɪn/", "بارش", "Moisture condensed from the atmosphere that falls in drops.", "Rain refreshes the plants.");
        add("tree", "/triː/", "درخت", "A woody perennial plant with a single stem or trunk.", "Trees provide oxygen and shade.");
        add("flower", "/ˈflaʊər/", "پھول", "The seed-bearing part of a plant.", "The flower smells wonderful.");
        add("nature", "/ˈneɪtʃər/", "قدرت / فطرت", "The phenomena of the physical world collectively.", "Connect with nature to relax.");
        add("ocean", "/ˈoʊʃn/", "سمندر / بحر", "A very large expanse of sea.", "The ocean is vast and deep.");
        add("sky", "/skaɪ/", "آسمان", "The region of the atmosphere above the earth.", "Birds fly high in the sky.");
        add("earth", "/ɜːrθ/", "زمین", "The planet on which we live.", "Protect our planet earth.");
        add("fire", "/ˈfaɪər/", "آگ", "Combustion or burning in which substances combine chemically with oxygen.", "Keep away from open fire.");
        add("light", "/laɪt/", "روشنی / نور", "The natural agent that stimulates sight and makes things visible.", "Turn on the light.");
        add("darkness", "/ˈdɑːrknəs/", "اندھیرا / تاریکی", "The partial or total absence of light.", "Light drives away darkness.");
        add("color", "/ˈkʌlər/", "رنگ", "The property possessed by an object of producing different sensations on the eye.", "Red is a vibrant color.");
        add("red", "/red/", "سرخ / لال", "The color of blood, fire, or rubies.", "The red apple looks fresh.");
        add("blue", "/bluː/", "نیلا", "The color of the clear sky and deep sea.", "The blue sky is clear.");
        add("green", "/ɡriːn/", "سبز", "The color between blue and yellow in the spectrum.", "Grass is green and soft.");
        add("white", "/waɪt/", "سفید", "The color of milk or fresh snow.", "She wore a white dress.");
        add("black", "/blæk/", "سیاہ / کالا", "The darkest color, owing to the absence of light.", "The night sky is black and clear.");
        add("gold", "/ɡoʊld/", "سونا / سنہرا", "A yellow precious metal.", "Silence is gold.");
        add("truth", "/truːθ/", "سچائی / حقیقت", "The quality or state of being true.", "Always speak the truth.");
        add("freedom", "/ˈfriːdəm/", "آزادی / خودمختاری", "The power or right to act, speak, or think as one wants.", "Freedom is a fundamental right.");
        add("strength", "/streŋkθ/", "طاقت / قوت", "The quality or state of being physically or mentally strong.", "Inner strength overcomes challenges.");
        add("courage", "/ˈkɜːrɪdʒ/", "ہمت / حوصلہ", "The ability to do something that frightens one.", "Courage is facing fear with confidence.");
        add("wisdom", "/ˈwɪzdəm/", "حکمت / دانائی", "The quality of having experience, knowledge, and good judgment.", "Wisdom comes with experience.");
        add("confidence", "/ˈkɑːnfədəns/", "اعتماد / خود اعتمادی", "A feeling of self-assurance arising from one's appreciation of one's abilities.", "Speak with high confidence.");
        add("harmony", "/ˈhɑːrməni/", "ہم آہنگی", "The combination of simultaneously sounded musical notes to produce chords.", "Live in peace and harmony.");
        add("joy", "/dʒɔɪ/", "خوشی / مسرت", "A feeling of great pleasure and happiness.", "Children bring immense joy.");
        add("passion", "/ˈpæʃn/", "جذبہ / شوق", "Strong and barely controllable emotion.", "Pursue your passion with heart.");
        add("kindness", "/ˈkaɪndnəs/", "مہربانی / شفقت", "The quality of being friendly, generous, and considerate.", "In a world where you can be anything, be kind.");
        add("gentle", "/ˈdʒentl/", "نرم / شائستہ", "Having or showing a mild, kindly, or tender temper.", "Be gentle with others.");
        add("forever", "/fərˈevər/", "ہمیشہ / سدا", "For all future time; for always.", "True love lasts forever.");
        add("always", "/ˈɔːlweɪz/", "ہمیشہ", "At all times; on all occasions.", "Always do your best.");
        add("together", "/təˈɡeðər/", "باہم / اکٹھے", "With or in proximity to another person or people.", "We are stronger together.");
        add("everything", "/ˈevriθɪŋ/", "سب کچھ", "All things; all the things of a group or class.", "Everything is possible with hard work.");
        add("something", "/ˈsʌmθɪŋ/", "کچھ / کوئی چیز", "A thing that is unspecified or unknown.", "Learn something new today.");
        add("today", "/təˈdeɪ/", "آج", "On or in the course of the present day.", "Make today count.");
        add("tomorrow", "/təˈmɑːroʊ/", "کل / آنے والا کل", "On the day after today.", "Tomorrow brings new opportunities.");
    }

    private static void add(String w, String p, String u, String d, String e) {
        DATABASE.put(w.toLowerCase(Locale.ROOT), new DictionaryItem(w, p, u, d, e));
    }

    public static DictionaryItem searchWord(String query) {
        if (query == null || query.trim().isEmpty()) {
            return null;
        }
        String clean = query.trim().toLowerCase(Locale.ROOT);
        if (DATABASE.containsKey(clean)) {
            return DATABASE.get(clean);
        }

        // Check if query starts with or contains any key in database
        for (Map.Entry<String, DictionaryItem> entry : DATABASE.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(clean) || clean.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        // Fallback for unknown words (never crashes or fails)
        String formattedWord = query.trim().substring(0, 1).toUpperCase(Locale.ROOT) + query.trim().substring(1);
        return new DictionaryItem(
                formattedWord,
                "/" + clean + "/",
                "تلفظ / ترجمہ",
                "English word or phrase expression.",
                "Practice pronouncing '" + formattedWord + "' clearly."
        );
    }

    public static boolean isBookmarked(Context context, String word) {
        if (word == null) return false;
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> set = prefs.getStringSet(KEY_BOOKMARKS, new HashSet<>());
        return set.contains(word.toLowerCase(Locale.ROOT));
    }

    public static void toggleBookmark(Context context, String word) {
        if (word == null) return;
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> set = new HashSet<>(prefs.getStringSet(KEY_BOOKMARKS, new HashSet<>()));
        String lower = word.toLowerCase(Locale.ROOT);
        if (set.contains(lower)) {
            set.remove(lower);
        } else {
            set.add(lower);
        }
        prefs.edit().putStringSet(KEY_BOOKMARKS, set).apply();
    }

    public static int getSavedWordScore(Context context, String word) {
        if (word == null) return -1;
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_SCORE_PREFIX + word.toLowerCase(Locale.ROOT), -1);
    }

    public static void saveWordScore(Context context, String word, int score) {
        if (word == null) return;
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_SCORE_PREFIX + word.toLowerCase(Locale.ROOT), score).apply();
    }
}

// Updated for SpeakMate modular release
