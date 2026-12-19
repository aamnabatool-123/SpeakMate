package com.example.speakmate.ui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.speakmate.databinding.ActivityProfileEditBinding;
import com.example.speakmate.model.UserSession;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class ProfileEditActivity extends AppCompatActivity {

    private ActivityProfileEditBinding binding;
    private UserSession userSession;
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileEditBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userSession = new UserSession(this);

        setupLaunchers();
        setupUI();
    }

    private void setupLaunchers() {
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            saveImageToInternalStorage(uri);
                        }
                    }
                }
        );

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bundle extras = result.getData().getExtras();
                        if (extras != null && extras.get("data") instanceof Bitmap) {
                            Bitmap bitmap = (Bitmap) extras.get("data");
                            saveBitmapToInternalStorage(bitmap);
                        }
                    }
                }
        );
    }

    private void setupUI() {
        binding.btnBack.setOnClickListener(v -> finish());

        updateProfileView();

        binding.ivProfileAvatar.setOnClickListener(v -> showPhotoPickerBottomSheet());
        binding.btnChangePhoto.setOnClickListener(v -> showPhotoPickerBottomSheet());

        binding.btnEditName.setOnClickListener(v -> showEditNameDialog());

        binding.rowSettingsLink.setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
        });
    }

    private void updateProfileView() {
        binding.tvUserNameVal.setText(userSession.getUserName());
        if (userSession.getUserPhoto() != null && !userSession.getUserPhoto().isEmpty()) {
            File file = new File(userSession.getUserPhoto());
            if (file.exists()) {
                binding.ivProfileAvatar.setImageURI(Uri.fromFile(file));
            }
        }
    }

    private void showPhotoPickerBottomSheet() {
        String[] options = {"Camera", "Photo library", "Cancel"};
        new AlertDialog.Builder(this)
                .setTitle("Select Profile Photo")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cameraLauncher.launch(intent);
                    } else if (which == 1) {
                        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                        intent.setType("image/*");
                        galleryLauncher.launch(intent);
                    } else {
                        dialog.dismiss();
                    }
                })
                .show();
    }

    private void saveImageToInternalStorage(Uri uri) {
        try {
            InputStream is = getContentResolver().openInputStream(uri);
            if (is != null) {
                File file = new File(getFilesDir(), "profile_avatar_" + System.currentTimeMillis() + ".jpg");
                FileOutputStream fos = new FileOutputStream(file);
                byte[] buf = new byte[1024];
                int len;
                while ((len = is.read(buf)) > 0) {
                    fos.write(buf, 0, len);
                }
                fos.close();
                is.close();

                userSession.setUserPhoto(file.getAbsolutePath());
                userSession.save();
                updateProfileView();
                Toast.makeText(this, "Profile photo updated", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveBitmapToInternalStorage(Bitmap bitmap) {
        try {
            File file = new File(getFilesDir(), "profile_avatar_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.close();

            userSession.setUserPhoto(file.getAbsolutePath());
            userSession.save();
            updateProfileView();
            Toast.makeText(this, "Profile photo updated", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to save photo", Toast.LENGTH_SHORT).show();
        }
    }

    private void showEditNameDialog() {
        EditText input = new EditText(this);
        input.setText(userSession.getUserName());
        input.setTextColor(getResources().getColor(android.R.color.white));
        input.setPadding(32, 32, 32, 32);

        new AlertDialog.Builder(this)
                .setTitle("Edit User Name")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty()) {
                        userSession.setUserName(name);
                        userSession.setGuest(false);
                        userSession.save();
                        updateProfileView();
                        Toast.makeText(this, "Name updated", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

// Integrated for SpeakMate release v1.0
