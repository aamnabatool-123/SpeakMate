package com.example.speakmate;

import com.example.speakmate.model.SpeakingEvaluationResult;
import com.example.speakmate.util.LocalSpeechEvaluator;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit test for fast local speech evaluation scoring logic.
 */
public class LocalSpeechEvaluatorTest {

    @Test
    public void testFluentResponseScoring() {
        String prompt = "Describe your typical morning routine and what you usually do after waking up.";
        String response = "Every morning I wake up at 7 AM, brew fresh coffee, and go for a 20-minute jog in the park because it gives me energy for the day. Afterwards, I eat a healthy breakfast and check my work schedule.";

        SpeakingEvaluationResult result = LocalSpeechEvaluator.evaluate(prompt, response);

        assertNotNull(result);
        assertTrue("Overall score should be high for clear, detailed response", result.getOverallScore() >= 75);
        assertTrue("Fluency score should be high", result.getFluencyScore() >= 75);
        assertTrue("Grammar score should be high", result.getGrammarScore() >= 75);
        assertEquals("Fluent", result.getProficiencyLevel());
        assertNotNull(result.getFeedbackNotes());
    }

    @Test
    public void testResponseWithFillersScoring() {
        String prompt = "What is your favorite hobby?";
        String response = "Um, like, my favorite hobby is, er, playing guitar, you know.";

        SpeakingEvaluationResult result = LocalSpeechEvaluator.evaluate(prompt, response);

        assertNotNull(result);
        assertTrue("Fluency score should be penalized for pause fillers", result.getFluencyScore() < 75);
        assertNotNull(result.getFeedbackNotes());
        assertTrue("Feedback should contain pacing tip for fillers", result.getFeedbackNotes().contains("Pacing Tip") || result.getFeedbackNotes().contains("Expansion Tip"));
    }

    @Test
    public void testEmptyResponseHandling() {
        String prompt = "Describe a challenge you faced.";
        SpeakingEvaluationResult result = LocalSpeechEvaluator.evaluate(prompt, "");

        assertNotNull(result);
        assertEquals(0, result.getOverallScore());
        assertEquals("Needs_Practice", result.getProficiencyLevel());
    }
}
