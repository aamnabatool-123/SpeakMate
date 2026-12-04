package com.example.speakmate.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.example.speakmate.model.SpeakingEvaluationResult;
import com.example.speakmate.repository.SpeakingRepository;
import com.example.speakmate.util.Resource;

import java.util.List;

/**
 * ViewModel managing speech practice evaluation state and user history.
 */
public class SpeakingViewModel extends ViewModel {

    private final SpeakingRepository repository;
    private final MediatorLiveData<Resource<SpeakingEvaluationResult>> evaluationLiveData;
    private final MediatorLiveData<Resource<List<SpeakingEvaluationResult>>> historyLiveData;

    public SpeakingViewModel() {
        this(new SpeakingRepository());
    }

    public SpeakingViewModel(SpeakingRepository repository) {
        this.repository = repository;
        this.evaluationLiveData = new MediatorLiveData<>();
        this.historyLiveData = new MediatorLiveData<>();
    }

    public LiveData<Resource<SpeakingEvaluationResult>> getEvaluationLiveData() {
        return evaluationLiveData;
    }

    public LiveData<Resource<List<SpeakingEvaluationResult>>> getHistoryLiveData() {
        return historyLiveData;
    }

    /**
     * Triggers speech evaluation for the given prompt and response.
     */
    public void evaluateSpeech(String prompt, String userResponse) {
        LiveData<Resource<SpeakingEvaluationResult>> source = repository.evaluateSpeech(prompt, userResponse);
        evaluationLiveData.addSource(source, resource -> evaluationLiveData.setValue(resource));
    }

    /**
     * Loads the history of evaluation results.
     */
    public void fetchHistory() {
        LiveData<Resource<List<SpeakingEvaluationResult>>> source = repository.getEvaluationHistory();
        historyLiveData.addSource(source, resource -> historyLiveData.setValue(resource));
    }
}
