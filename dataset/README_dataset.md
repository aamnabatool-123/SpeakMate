# SpeakMate Dataset Documentation

## Overview
The **SpeakMate Dataset** (`speakmate_dataset.csv`) is a curated collection of **320 realistic spoken English practice entries** designed for non-native English learners. It supports automated grammar assessment, fluency scoring, error classification, and automated feedback generation for the **SpeakMate Android Application** (Final Year Project).

---

## Dataset Specifications & Size

- **Total Samples:** 320 rows
- **Target Audience:** Non-native English learners (ESL/EFL)
- **Topics Covered:** Daily Routine, Work & Career, Travel & Culture, Hobbies & Leisure, Education & Learning, Technology & AI, Social & General.
- **Difficulty Levels:** Beginner, Intermediate, Advanced

---

## Schema & Column Definitions

| Column Name | Data Type | Description | Example Values |
| :--- | :--- | :--- | :--- |
| `id` | String | Unique sample identifier | `SM-0001`, `SM-0150` |
| `topic` | String | Subject area of the conversation prompt | `Daily Routine`, `Work & Career` |
| `level` | String | Learner proficiency target level | `Beginner`, `Intermediate`, `Advanced` |
| `prompt` | String | The speaking prompt given to the learner | *"Describe your typical morning routine."* |
| `user_response` | String | Spoken text transcript (with natural errors/fillers) | *"Yesterday I go to market with my friend..."* |
| `grammar_score` | Integer (0–100) | Metric evaluating grammatical correctness | `46`, `78`, `95` |
| `fluency_score` | Integer (0–100) | Metric evaluating speech flow and hesitation | `51`, `82`, `94` |
| `overall_score` | Float (0–100) | Weighted composite score ($0.5 \times \text{Grammar} + 0.5 \times \text{Fluency}$) | `48.5`, `75.0`, `94.5` |
| `proficiency_label` | String | Categorical performance classification | `Needs_Practice`, `Developing`, `Fluent` |
| `error_tag` | String | Primary linguistic error type identified | `tense_error`, `article_error`, `preposition_error`, `word_order`, `hesitation`, `vocabulary_choice`, `subject_verb_agreement`, `none` |
| `feedback_summary` | String | Actionable, constructive feedback for the learner | *"Incorrect past tense verbs used ('go' instead of 'went')."* |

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
- `vocabulary_choice`: Unnatural word combinations (e.g., *"make knowledge"*).
- `none`: Flawless or highly competent response without notable errors.

---

## Recommended FYP Train / Validation / Test Split Plan

For machine learning model training, fine-tuning, or evaluation (e.g., scoring predictor or error classifier), the dataset should be partitioned as follows using stratified sampling based on `proficiency_label`:

```
   ┌────────────────────────────────────────────────────────┐
   │                  Total Dataset: 320                    │
   └────────────────────────────────────────────────────────┘
          │                   │                   │
    70% Train           15% Val             15% Test
   (224 samples)       (48 samples)        (48 samples)
```

1. **Training Set (70% — 224 samples):**
   - Used for training feature extractors, classifiers (e.g., predicting `proficiency_label` or `error_tag`), or fine-tuning scoring models.
2. **Validation Set (15% — 48 samples):**
   - Used during hyperparameter tuning and model selection to prevent overfitting.
3. **Test Set (15% — 48 samples):**
   - Held-out evaluation set for reporting final FYP benchmark metrics (Accuracy, Precision, Recall, F1-Score, MAE/RMSE for scores).
