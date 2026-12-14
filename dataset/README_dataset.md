# SpeakMate Dataset Documentation

## Overview
The **SpeakMate Dataset** (`speakmate_dataset.csv`) is a curated collection of **321 realistic spoken English practice entries** designed for non-native English learners. It supports automated grammar assessment, fluency scoring, error classification, and automated feedback generation for the **SpeakMate Android Application** (com.example.speakmate).

---

## Dataset Specifications & Size

- **Total Samples:** 321 rows
- **Target Audience:** Non-native English learners (ESL/EFL)
- **Topics Covered:** IELTS Speaking, Voice Modulation, Speak Freely, Work & Career, Travel & Culture, Technology & AI, Food & Dining, Education & Learning, Hobbies & Fitness, Pronunciation & Grammar, AI Tutor Conversation, Study Sets.
- **Difficulty Levels:** Beginner, Intermediate, Advanced (107 entries per level)

---

## Schema & Column Definitions

| Column Name | Data Type | Description | Example Values |
| :--- | :--- | :--- | :--- |
| `id` | String | Unique sample identifier | `SM-0001`, `SM-0150`, `SM-0321` |
| `topic` | String | Subject area of the conversation prompt | `IELTS Speaking`, `Voice Modulation`, `Work & Career` |
| `level` | String | Learner proficiency target level | `Beginner`, `Intermediate`, `Advanced` |
| `prompt` | String | The speaking prompt given to the learner | *"Tell me about your hometown and what you like most about it."* |
| `user_response` | String | Spoken text transcript (with natural errors/fillers) | *"My hometown is small city. I living there since ten years..."* |
| `grammar_score` | Integer (0–100) | Metric evaluating grammatical correctness | `50`, `78`, `95` |
| `fluency_score` | Integer (0–100) | Metric evaluating speech flow and hesitation | `52`, `76`, `94` |
| `overall_score` | Float (0–100) | Weighted composite score ($0.5 \times \text{Grammar} + 0.5 \times \text{Fluency}$) | `51.0`, `77.0`, `94.5` |
| `proficiency_label` | String | Categorical performance classification | `Needs_Practice`, `Developing`, `Fluent` |
| `error_tag` | String | Primary linguistic error type identified | `tense_error`, `article_error`, `preposition_error`, `word_order`, `hesitation`, `vocabulary_choice`, `subject_verb_agreement`, `pronunciation_error`, `none` |
| `feedback_summary` | String | Actionable, constructive feedback for the learner | *"Missing articles ('a small city') and verb tense ('have lived')."* |

---

## Labeling Rules & Criteria

### 1. Proficiency Categorization (`proficiency_label`)
- **`Needs_Practice`**: Overall Score $< 60.0$. Significant grammatical errors, word-order confusion, or severe hesitations affecting communication clarity.
- **`Developing`**: Overall Score $60.0 \le \text{Score} < 80.0$. Good effort with minor grammatical slips, occasional prepositions/article errors, or pause fillers (`um`, `er`, `you know`).
- **`Fluent`**: Overall Score $\ge 80.0$. Clear, well-structured expression, natural flow, appropriate vocabulary, and minimal/no grammatical errors.

### 2. Error Taxonomy (`error_tag`)
- `tense_error`: Incorrect verb tenses (e.g., using present tense for past events).
- `subject_verb_agreement`: Singular/plural verb mismatch (e.g., *"He don't like..."*).
- `article_error`: Missing, incorrect, or extra articles (`a`, `an`, `the`).
- `preposition_error`: Misused spatial/temporal prepositions (e.g., *"interested on"*, *"arrived to"*).
- `word_order`: Unnatural syntactic placement of adverbs or modifiers.
- `hesitation`: Excessive pause fillers (*"um"*, *"er"*, *"ah"*, *"you know"*).
- `vocabulary_choice`: Unnatural word combinations (e.g., *"speak confidence"*).
- `pronunciation_error`: Phonetic substitution (e.g., dental stops for TH sounds).
- `none`: Flawless or highly competent response without notable errors.

---

## Recommended FYP Train / Validation / Test Split Plan

For machine learning model training, fine-tuning, or evaluation (e.g., scoring predictor or error classifier), the dataset should be partitioned as follows using stratified sampling based on `proficiency_label`:

```
   ┌────────────────────────────────────────────────────────┐
   │                  Total Dataset: 321                    │
   └────────────────────────────────────────────────────────┘
          │                   │                   │
    70% Train           15% Val             15% Test
   (225 samples)       (48 samples)        (48 samples)
```

1. **Training Set (70% — 225 samples):**
   - Used for training feature extractors, classifiers (e.g., predicting `proficiency_label` or `error_tag`), or fine-tuning scoring models.
2. **Validation Set (15% — 48 samples):**
   - Used during hyperparameter tuning and model selection to prevent overfitting.
3. **Test Set (15% — 48 samples):**
   - Held-out evaluation set for reporting benchmark metrics (Accuracy, Precision, Recall, F1-Score, MAE/RMSE for scores).
