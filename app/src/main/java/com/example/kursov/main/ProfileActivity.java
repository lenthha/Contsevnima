package com.example.kursov.main;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kursov.R;

public class ProfileActivity extends AppCompatActivity {

    private ImageView profileImage;
    private TextView profileName, profileEmail, profileAge, trainingStats, testStats;
    private Button btnEditProfile, btnLogout, btnBack;
    private SharedPreferences prefs;

    private int[] av = {
            R.drawable.av1, R.drawable.av2, R.drawable.av3, R.drawable.av4,
            R.drawable.av5, R.drawable.av6
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        profileImage = findViewById(R.id.profileImage);
        profileName = findViewById(R.id.profileName);
        profileEmail = findViewById(R.id.profileEmail);
        profileAge = findViewById(R.id.profileAge);

        trainingStats = findViewById(R.id.trainingStats);
        testStats = findViewById(R.id.testStats);

        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);
        btnBack = findViewById(R.id.btnBack);

        loadProfileData();

        btnEditProfile.setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, EditProfileActivity.class)));

        btnBack.setOnClickListener(v -> finish());

        btnLogout.setOnClickListener(v -> {
            prefs.edit().remove("current_user_email").apply();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void loadProfileData() {
        String email = prefs.getString("current_user_email", null);
        if (email == null) return;

        String name = prefs.getString("user_" + email + "_name", "Гость");
        int age = prefs.getInt("user_" + email + "_age", 0);
        int avatarIndex = prefs.getInt("user_" + email + "_avatarIndex", 0);
        if (avatarIndex < 0 || avatarIndex >= av.length) avatarIndex = 0;

        profileImage.setImageResource(av[avatarIndex]);
        profileName.setText(name);
        profileEmail.setText(email);
        profileAge.setText("Возраст: " + age);

        int trainingCount = prefs.getInt("user_" + email + "_trainingCount", 0);
        int testCount = prefs.getInt("user_" + email + "_testCount", 0);
        String concentrationLevel = prefs.getString("user_" + email + "_concentrationLevel", "—");

        trainingStats.setText(
                "Всего тренировок: " + trainingCount
        );

        testStats.setText(
                "Пройдено тестов: " + testCount
                        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfileData();
    }
}
