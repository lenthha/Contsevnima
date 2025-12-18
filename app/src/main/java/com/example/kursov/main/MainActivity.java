package com.example.kursov.main;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kursov.R;
import com.example.kursov.game.TrainingActivity;
import com.example.kursov.test.TestActivity;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private TextView tvStats, tvMotivation;
    private ProgressBar progressConcentration;
    private Button btnTraining, btnTest, btnProfile, btnSettings;

    private final String[] motivationPhrases = {
            "Сегодня ты станешь лучше!",
            "Каждый шаг — это прогресс!",
            "Ты справишься, просто начни!",
            "Лучшее время — сейчас!",
            "Ты сильнее, чем думаешь!",
            "Улыбнись — и в бой!",
            "Действие рождает успех!",
            "Сегодня отличный день для побед!",
            "Твоя концентрация растёт!",
            "Ты на верном пути!"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStats = findViewById(R.id.tvStats);
        tvMotivation = findViewById(R.id.tvMotivation);
        progressConcentration = findViewById(R.id.progressConcentration);
        btnTraining = findViewById(R.id.btnTraining);
        btnTest = findViewById(R.id.btnTest);
        btnProfile = findViewById(R.id.btnProfile);
        btnSettings = findViewById(R.id.btnSettings);

        btnTraining.setOnClickListener(v -> startActivity(new Intent(this, TrainingActivity.class)));
        btnTest.setOnClickListener(v -> startActivity(new Intent(this, TestActivity.class)));
        btnProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
        btnSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();

        double progress = StatsManager.getProgress(this);
        double focus = StatsManager.getFocusLevel(this);

        tvStats.setText("Прогресс: " + (int) progress + "%\nУровень концентрации: " + (int) focus + "%");
        progressConcentration.setProgress((int) progress);

        Random random = new Random();
        int index = random.nextInt(motivationPhrases.length);
        tvMotivation.setText(motivationPhrases[index]);
    }
}
