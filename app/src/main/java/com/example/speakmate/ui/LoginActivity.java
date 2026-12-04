package com.example.speakmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.speakmate.MainActivity;
import com.example.speakmate.databinding.ActivityLoginBinding;
import com.example.speakmate.util.Resource;
import com.example.speakmate.viewmodel.AuthViewModel;

/**
 * Login and Sign-Up Activity providing authentication interface using Material Design 3 and ViewBinding.
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthViewModel authViewModel;
    private boolean isSignUpMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        setupObservers();
        setupListeners();
    }

    private void setupObservers() {
        // Observe current user session (redirect if already logged in)
        authViewModel.getCurrentUserLiveData().observe(this, firebaseUser -> {
            if (firebaseUser != null) {
                navigateToMain();
            }
        });

        // Observe auth operation state (Loading, Success, Error)
        authViewModel.getAuthResultLiveData().observe(this, resource -> {
            if (resource == null) return;

            switch (resource.status) {
                case LOADING:
                    showLoading(true);
                    break;
                case SUCCESS:
                    showLoading(false);
                    Toast.makeText(this, "Welcome " + (resource.data != null ? resource.data.getEmail() : ""), Toast.LENGTH_SHORT).show();
                    navigateToMain();
                    break;
                case ERROR:
                    showLoading(false);
                    String errorMsg = resource.message != null ? resource.message : "Authentication error.";
                    Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void setupListeners() {
        binding.btnSubmit.setOnClickListener(v -> handleSubmit());
        binding.btnToggleMode.setOnClickListener(v -> toggleAuthMode());
        binding.btnSkipGuest.setOnClickListener(v -> navigateToMain());
    }

    private void handleSubmit() {
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString().trim() : "";

        if (email.isEmpty()) {
            binding.tilEmail.setError("Email is required");
            return;
        }
        binding.tilEmail.setError(null);

        if (password.isEmpty() || password.length() < 6) {
            binding.tilPassword.setError("Password must be at least 6 characters");
            return;
        }
        binding.tilPassword.setError(null);

        if (isSignUpMode) {
            authViewModel.signUp(email, password);
        } else {
            authViewModel.login(email, password);
        }
    }

    private void toggleAuthMode() {
        isSignUpMode = !isSignUpMode;
        if (isSignUpMode) {
            binding.tvFormHeading.setText("Create Account");
            binding.btnSubmit.setText("Sign Up");
            binding.btnToggleMode.setText("Already have an account? Sign In");
        } else {
            binding.tvFormHeading.setText("Sign In");
            binding.btnSubmit.setText("Sign In");
            binding.btnToggleMode.setText("Don't have an account? Sign Up");
        }
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnSubmit.setEnabled(!isLoading);
        binding.btnToggleMode.setEnabled(!isLoading);
        binding.btnSkipGuest.setEnabled(!isLoading);
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
