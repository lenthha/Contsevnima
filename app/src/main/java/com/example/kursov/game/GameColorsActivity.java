package com.example.kursov.game;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kursov.R;
import com.example.kursov.main.StatsManager;

import java.util.Random;

public class GameColorsActivity extends AppCompatActivity {

    private TextView tvResult, tvRound, tvWord;
    private Button btnRed, btnBlue, btnGreen, btnYellow, btnPurple, btnStart, btnRestart, btnBack;

    private final String[] colorNames = {"Красный", "Синий", "Зелёный", "Жёлтый", "Фиолетовый"};
    private final int[] colorValues = {
            0xFFE53935, 0xFF1E88E5, 0xFF43A047, 0xFFFDD835, 0xFF8E24AA
    };

    private Random random;
    private int correctColorIndex;
    private int round = 1;
    private final int TOTAL_ROUNDS = 15;
    private int score = 0;
    private boolean gameActive = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_colors);

        tvResult = findViewById(R.id.tvResult);
        tvRound = findViewById(R.id.tvRound);
        tvWord = findViewById(R.id.tvWord);

        btnRed = findViewById(R.id.btnRed);
        btnBlue = findViewById(R.id.btnBlue);
        btnGreen = findViewById(R.id.btnGreen);
        btnYellow = findViewById(R.id.btnYellow);
        btnPurple = findViewById(R.id.btnPurple);
        btnStart = findViewById(R.id.btnStart);
        btnRestart = findViewById(R.id.btnRestart);
        btnBack = findViewById(R.id.btnBackToTraining);

        random = new Random();

        btnStart.setOnClickListener(v -> startGame());
        btnRestart.setOnClickListener(v -> restartGame());
        btnBack.setOnClickListener(v -> finish());

        btnRed.setOnClickListener(v -> checkAnswer(0));
        btnBlue.setOnClickListener(v -> checkAnswer(1));
        btnGreen.setOnClickListener(v -> checkAnswer(2));
        btnYellow.setOnClickListener(v -> checkAnswer(3));
        btnPurple.setOnClickListener(v -> checkAnswer(4));

        updateUI(false);
    }

    private void startGame() {
        gameActive = true;
        round = 1;
        score = 0;
        tvResult.setText("");
        btnStart.setVisibility(View.GONE);
        btnRestart.setVisibility(View.GONE);
        nextRound();
    }

    private void restartGame() {
        startGame();
    }

    private void nextRound() {
        if (round > TOTAL_ROUNDS) {
            endGame();
            return;
        }

        updateUI(true);
        tvRound.setText("Раунд " + round + " / " + TOTAL_ROUNDS);

        int wordIndex = random.nextInt(colorNames.length);
        correctColorIndex = random.nextInt(colorValues.length);

        tvWord.setText(colorNames[wordIndex]);
        tvWord.setTextColor(colorValues[correctColorIndex]);
    }

    private void checkAnswer(int chosenColorIndex) {
        if (!gameActive) return;

        if (chosenColorIndex == correctColorIndex) {
            score++;
            tvResult.setText("✅ Правильно!");
            StatsManager.saveGameResult(this, true);
        } else {
            tvResult.setText("❌ Неправильно!");
            StatsManager.saveGameResult(this, false);
        }

        round++;
        if (round <= TOTAL_ROUNDS) {
            nextRound();
        } else {
            endGame();
        }
    }

    private void endGame() {
        gameActive = false;
        updateUI(false);
        tvRound.setText("Игра окончена!");
        tvResult.setText("Результат: " + score + " из " + TOTAL_ROUNDS);
        btnRestart.setVisibility(View.VISIBLE);

        double progressGain = (score / (double) TOTAL_ROUNDS) * 10;
        StatsManager.saveProgress(this, progressGain);

        saveTrainingCount();
    }

    private void saveTrainingCount() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String email = prefs.getString("current_user_email", null);
        if (email == null) return;

        int count = prefs.getInt("user_" + email + "_trainingCount", 0);
        prefs.edit().putInt("user_" + email + "_trainingCount", count + 1).apply();
    }

    private void updateUI(boolean inGame) {
        int visibility = inGame ? View.VISIBLE : View.GONE;

        btnRed.setVisibility(visibility);
        btnBlue.setVisibility(visibility);
        btnGreen.setVisibility(visibility);
        btnYellow.setVisibility(visibility);
        btnPurple.setVisibility(visibility);

        if (!inGame) {
            btnStart.setVisibility(View.VISIBLE);
        }
    }
}
