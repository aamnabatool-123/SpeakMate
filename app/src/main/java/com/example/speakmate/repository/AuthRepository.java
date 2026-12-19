package com.example.speakmate.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.speakmate.util.Resource;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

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
     * Attempts login, and if user does not exist, registers them automatically (for Google fallback).
     */
    public LiveData<Resource<FirebaseUser>> loginOrSignUp(String email, String password) {
        MutableLiveData<Resource<FirebaseUser>> resultLiveData = new MutableLiveData<>();
        resultLiveData.setValue(Resource.loading());

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && firebaseAuth.getCurrentUser() != null) {
                        resultLiveData.setValue(Resource.success(firebaseAuth.getCurrentUser()));
                    } else {
                        firebaseAuth.createUserWithEmailAndPassword(email, password)
                                .addOnCompleteListener(createTask -> {
                                    if (createTask.isSuccessful() && firebaseAuth.getCurrentUser() != null) {
                                        resultLiveData.setValue(Resource.success(firebaseAuth.getCurrentUser()));
                                    } else {
                                        String errorMsg = createTask.getException() != null ?
                                                createTask.getException().getMessage() : "Authentication failed.";
                                        resultLiveData.setValue(Resource.error(errorMsg));
                                    }
                                });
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
     * Authenticates with Firebase using Google ID Token.
     */
    public LiveData<Resource<FirebaseUser>> signInWithGoogle(String idToken) {
        MutableLiveData<Resource<FirebaseUser>> resultLiveData = new MutableLiveData<>();
        resultLiveData.setValue(Resource.loading());

        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && firebaseAuth.getCurrentUser() != null) {
                        resultLiveData.setValue(Resource.success(firebaseAuth.getCurrentUser()));
                    } else {
                        String errorMsg = task.getException() != null ?
                                task.getException().getMessage() : "Google sign-in failed.";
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

// Updated for SpeakMate modular release
