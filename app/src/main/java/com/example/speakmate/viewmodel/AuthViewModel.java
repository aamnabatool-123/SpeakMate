package com.example.speakmate.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.speakmate.repository.AuthRepository;
import com.example.speakmate.util.Resource;
import com.google.firebase.auth.FirebaseUser;

/**
 * ViewModel managing Authentication states and user session logic.
 */
public class AuthViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final MutableLiveData<Resource<FirebaseUser>> authResultLiveData;
    private final MutableLiveData<FirebaseUser> currentUserLiveData;

    public AuthViewModel() {
        this(new AuthRepository());
    }

    public AuthViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
        this.authResultLiveData = new MutableLiveData<>();
        this.currentUserLiveData = new MutableLiveData<>();
        checkCurrentUser();
    }

    public LiveData<Resource<FirebaseUser>> getAuthResultLiveData() {
        return authResultLiveData;
    }

    public LiveData<FirebaseUser> getCurrentUserLiveData() {
        return currentUserLiveData;
    }

    public void checkCurrentUser() {
        FirebaseUser user = authRepository.getCurrentUser();
        currentUserLiveData.setValue(user);
    }

    public void login(String email, String password) {
        LiveData<Resource<FirebaseUser>> source = authRepository.login(email, password);
        source.observeForever(resource -> {
            authResultLiveData.setValue(resource);
            if (resource != null && resource.status == Resource.Status.SUCCESS) {
                currentUserLiveData.setValue(resource.data);
            }
        });
    }

    public void loginOrSignUp(String email, String password) {
        LiveData<Resource<FirebaseUser>> source = authRepository.loginOrSignUp(email, password);
        source.observeForever(resource -> {
            authResultLiveData.setValue(resource);
            if (resource != null && resource.status == Resource.Status.SUCCESS) {
                currentUserLiveData.setValue(resource.data);
            }
        });
    }

    public void signUp(String email, String password) {
        LiveData<Resource<FirebaseUser>> source = authRepository.signUp(email, password);
        source.observeForever(resource -> {
            authResultLiveData.setValue(resource);
            if (resource != null && resource.status == Resource.Status.SUCCESS) {
                currentUserLiveData.setValue(resource.data);
            }
        });
    }

    public void signInWithGoogle(String idToken) {
        LiveData<Resource<FirebaseUser>> source = authRepository.signInWithGoogle(idToken);
        source.observeForever(resource -> {
            authResultLiveData.setValue(resource);
            if (resource != null && resource.status == Resource.Status.SUCCESS) {
                currentUserLiveData.setValue(resource.data);
            }
        });
    }

    public void signOut() {
        authRepository.signOut();
        currentUserLiveData.setValue(null);
    }

    public FirebaseUser getCurrentUser() {
        return authRepository.getCurrentUser();
    }
}
