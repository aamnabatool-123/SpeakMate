import csv
import json
import os
import sys

# Step 1: Environment & Package Audit
print("=== Step 1: Environment & ML Package Audit ===")
print("Python Executable:", sys.executable)
print("Python Version:", sys.version.replace("\n", " "))

missing_packages = []
for pkg in ["numpy", "pandas", "sklearn", "tensorflow"]:
    try:
        mod = __import__(pkg)
        ver = getattr(mod, "__version__", "installed")
        print(f"  [OK] {pkg}: {ver}")
    except ImportError:
        print(f"  [MISSING] {pkg}")
        missing_packages.append(pkg)

if missing_packages:
    print(f"ERROR: The following required ML packages are missing in this environment: {', '.join(missing_packages)}")
    print("Please install them or run with an environment containing these dependencies.")
    sys.exit(1)

import numpy as np
import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics import mean_absolute_error, mean_squared_error, accuracy_score, f1_score
from sklearn.model_selection import train_test_split
import tensorflow as tf
from tensorflow import keras

print("\n=== Step 2: Dataset Loading & Preprocessing ===")
dataset_path = os.path.join(os.path.dirname(__file__), "..", "dataset", "speakmate_dataset.csv")
if not os.path.exists(dataset_path):
    dataset_path = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "assets", "speakmate_dataset.csv")

if not os.path.exists(dataset_path):
    print(f"ERROR: Dataset file not found at {dataset_path}")
    sys.exit(1)

df = pd.read_csv(dataset_path)
print(f"Loaded dataset from: {dataset_path}")
print(f"Total rows: {len(df)}")
print("Columns:", list(df.columns))

# Preprocess Text Features
df['prompt'] = df['prompt'].fillna('')
df['user_response'] = df['user_response'].fillna('')
df['combined_text'] = df['prompt'] + " " + df['user_response']

# Define Labels and Error Tags Enums
proficiency_labels = ["Needs_Practice", "Developing", "Fluent"]
error_tags = ["tense_error", "subject_verb_agreement", "article_error", "preposition_error", "word_order", "hesitation", "vocabulary_choice", "pronunciation_error", "none"]

label2id = {label: i for i, label in enumerate(proficiency_labels)}
tag2id = {tag: i for i, tag in enumerate(error_tags)}

df['label_id'] = df['proficiency_label'].map(lambda x: label2id.get(str(x).strip(), 0))
df['tag_id'] = df['error_tag'].map(lambda x: tag2id.get(str(x).strip(), tag2id['none']))

# Feature Engineering: Top 100 TF-IDF + 8 Linguistic Features = 108 Features
vocabulary_size = 100
vectorizer = TfidfVectorizer(max_features=vocabulary_size, stop_words='english')
tfidf_matrix = vectorizer.fit_transform(df['combined_text']).toarray()
vocab = vectorizer.get_feature_names_out().tolist()

fillers_list = ["um", "er", "uh", "ah", "like", "you know"]
connectives_list = ["because", "although", "however", "furthermore", "therefore", "moreover"]

def extract_linguistic_features(prompt, response):
    p_lower = prompt.lower()
    r_lower = response.lower()
    words = [w for w in r_lower.split() if w]
    word_count = len(words)
    char_count = len(r_lower)

    filler_count = sum(r_lower.count(f) for f in fillers_list)
    conn_count = sum(r_lower.count(c) for c in connectives_list)

    rep_count = 0
    for i in range(len(words) - 1):
        if words[i] == words[i+1] and len(words[i]) > 2:
            rep_count += 1

    avg_word_len = sum(len(w) for w in words) / max(1, word_count)

    p_words = set(w for w in p_lower.split() if len(w) > 3)
    overlap_count = sum(1 for w in words if w in p_words)

    return [
        float(word_count),
        float(char_count),
        float(filler_count),
        float(conn_count),
        float(rep_count),
        float(avg_word_len),
        float(overlap_count),
        float(len(p_words))
    ]

ling_features = []
for _, row in df.iterrows():
    ling_features.append(extract_linguistic_features(row['prompt'], row['user_response']))
ling_features = np.array(ling_features, dtype=np.float32)

X = np.hstack([tfidf_matrix.astype(np.float32), ling_features])
print(f"Extracted feature matrix shape: {X.shape} (100 TF-IDF + 8 Linguistic)")

y_grammar = df['grammar_score'].values.astype(np.float32)
y_fluency = df['fluency_score'].values.astype(np.float32)
y_label = df['label_id'].values.astype(np.int32)
y_tag = df['tag_id'].values.astype(np.int32)

# Train / Validation Split (80 / 20)
indices = np.arange(len(df))
train_idx, val_idx = train_test_split(indices, test_size=0.2, random_state=42, stratify=y_label)

X_train, X_val = X[train_idx], X[val_idx]
y_g_train, y_g_val = y_grammar[train_idx], y_grammar[val_idx]
y_f_train, y_f_val = y_fluency[train_idx], y_fluency[val_idx]
y_l_train, y_l_val = y_label[train_idx], y_label[val_idx]
y_t_train, y_t_val = y_tag[train_idx], y_tag[val_idx]

print(f"Training samples: {len(train_idx)}, Validation samples: {len(val_idx)}")

print("\n=== Step 3: Neural Network Model Architecture & Training ===")
inputs = keras.Input(shape=(X.shape[1],), name="input_features", dtype="float32")
h = keras.layers.Dense(64, activation="relu")(inputs)
h = keras.layers.Dropout(0.15)(h)
h = keras.layers.Dense(32, activation="relu")(h)

out_grammar = keras.layers.Dense(1, activation="linear", name="grammar_score")(h)
out_fluency = keras.layers.Dense(1, activation="linear", name="fluency_score")(h)
out_label = keras.layers.Dense(len(proficiency_labels), activation="softmax", name="proficiency_label")(h)
out_tag = keras.layers.Dense(len(error_tags), activation="softmax", name="error_tag")(h)

model = keras.Model(
    inputs=inputs,
    outputs=[out_grammar, out_fluency, out_label, out_tag]
)

model.compile(
    optimizer=keras.optimizers.Adam(learning_rate=0.003),
    loss={
        "grammar_score": "mse",
        "fluency_score": "mse",
        "proficiency_label": "sparse_categorical_crossentropy",
        "error_tag": "sparse_categorical_crossentropy"
    },
    loss_weights={
        "grammar_score": 0.05,
        "fluency_score": 0.05,
        "proficiency_label": 1.0,
        "error_tag": 1.0
    },
    metrics={
        "grammar_score": "mae",
        "fluency_score": "mae",
        "proficiency_label": "accuracy",
        "error_tag": "accuracy"
    }
)

history = model.fit(
    X_train,
    {
        "grammar_score": y_g_train,
        "fluency_score": y_f_train,
        "proficiency_label": y_l_train,
        "error_tag": y_t_train
    },
    validation_data=(
        X_val,
        {
            "grammar_score": y_g_val,
            "fluency_score": y_f_val,
            "proficiency_label": y_l_val,
            "error_tag": y_t_val
        }
    ),
    epochs=100,
    batch_size=16,
    verbose=0
)

print("Model training completed.")

print("\n=== Step 4: Model Validation & Evaluation Metrics ===")
val_preds = model.predict(X_val, verbose=0)
pred_g = np.clip(val_preds[0].flatten(), 0.0, 100.0)
pred_f = np.clip(val_preds[1].flatten(), 0.0, 100.0)
pred_o = np.round((pred_g + pred_f) / 2.0, 1)

pred_l = np.argmax(val_preds[2], axis=1)
pred_t = np.argmax(val_preds[3], axis=1)

actual_o = np.round((y_g_val + y_f_val) / 2.0, 1)

mae_g = mean_absolute_error(y_g_val, pred_g)
rmse_g = np.sqrt(mean_squared_error(y_g_val, pred_g))
mae_f = mean_absolute_error(y_f_val, pred_f)
rmse_f = np.sqrt(mean_squared_error(y_f_val, pred_f))
mae_o = mean_absolute_error(actual_o, pred_o)
rmse_o = np.sqrt(mean_squared_error(actual_o, pred_o))

acc_l = accuracy_score(y_l_val, pred_l)
f1_l = f1_score(y_l_val, pred_l, average="weighted")
acc_t = accuracy_score(y_t_val, pred_t)
f1_t = f1_score(y_t_val, pred_t, average="weighted")

print(f"Grammar Score MAE:  {mae_g:.2f} | RMSE: {rmse_g:.2f}")
print(f"Fluency Score MAE:  {mae_f:.2f} | RMSE: {rmse_f:.2f}")
print(f"Overall Score MAE:  {mae_o:.2f} | RMSE: {rmse_o:.2f}")
print(f"Proficiency Label Accuracy: {acc_l * 100:.1f}% | Weighted F1: {f1_l:.3f}")
print(f"Error Tag Accuracy:         {acc_t * 100:.1f}% | Weighted F1: {f1_t:.3f}")

print("\n=== Step 5: TFLite Model Export & Metadata Generation ===")
assets_dir = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "assets")
os.makedirs(assets_dir, exist_ok=True)

tflite_path = os.path.join(assets_dir, "speakmate_model.tflite")
meta_path = os.path.join(assets_dir, "speakmate_model_meta.json")

converter = tf.lite.TFLiteConverter.from_keras_model(model)
tflite_model_bytes = converter.convert()

with open(tflite_path, "wb") as f:
    f.write(tflite_model_bytes)

print(f"Exported TFLite model to: {tflite_path} ({len(tflite_model_bytes)} bytes)")

metadata = {
    "version": "1.0.0",
    "num_features": X.shape[1],
    "vocabulary_size": len(vocab),
    "vocabulary": vocab,
    "fillers": fillers_list,
    "connectives": connectives_list,
    "proficiency_labels": proficiency_labels,
    "error_tags": error_tags,
    "scoring_rules": {
        "min_score": 0.0,
        "max_score": 100.0,
        "formula": "overall_score = round((grammar_score + fluency_score) / 2.0, 1)"
    },
    "validation_metrics": {
        "grammar_mae": round(float(mae_g), 2),
        "fluency_mae": round(float(mae_f), 2),
        "overall_mae": round(float(mae_o), 2),
        "proficiency_accuracy": round(float(acc_l), 3),
        "error_tag_accuracy": round(float(acc_t), 3)
    }
}

with open(meta_path, "w", encoding="utf-8") as f:
    json.dump(metadata, f, indent=2)

print(f"Exported Model Metadata to: {meta_path}")

print("\n=== Training & Export Finished Successfully ===")
