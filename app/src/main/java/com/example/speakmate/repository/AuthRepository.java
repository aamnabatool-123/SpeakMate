package com.example.speakmate.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.speakmate.util.Resource;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Repository responsible for user authentication handling via Firebase Auth.
 */
public class AuthRepository {

    private final FirebaseAuth firebaseAuth;

    public AuthRepository() {
        this.firebaseAuth = FirebaseAuth.getInstance();
    }

    public AuthRepository(FirebaseAuth firebaseAuth) {
        this.firebaseAuth = firebaseAuth;
    }

    /**
     * Attempts user login with email and password.
     */
    public LiveData<Resource<FirebaseUser>> login(String email, String password) {
        MutableLiveData<Resource<FirebaseUser>> resultLiveData = new MutableLiveData<>();
        resultLiveData.setValue(Resource.loading());

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && firebaseAuth.getCurrentUser() != null) {
                        resultLiveData.setValue(Resource.success(firebaseAuth.getCurrentUser()));
                    } else {
                        String errorMsg = task.getException() != null ?
                                task.getException().getMessage() : "Authentication failed.";
                        resultLiveData.setValue(Resource.error(errorMsg));
                    }
                });

        return resultLiveData;
    }

    /**
     * Registers a new user account with email and password.
     */
    public LiveData<Resource<FirebaseUser>> signUp(String email, String password) {
        MutableLiveData<Resource<FirebaseUser>> resultLiveData = new MutableLiveData<>();
        resultLiveData.setValue(Resource.loading());

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && firebaseAuth.getCurrentUser() != null) {
                        resultLiveData.setValue(Resource.success(firebaseAuth.getCurrentUser()));
                    } else {
                        String errorMsg = task.getException() != null ?
                                task.getException().getMessage() : "Registration failed.";
                        resultLiveData.setValue(Resource.error(errorMsg));
                    }
                });

        return resultLiveData;
    }

    /**
     * Gets currently authenticated user, or null if signed out.
     */
    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }

    /**
     * Signs out the current user session.
     */
    public void signOut() {
        firebaseAuth.signOut();
    }
}
