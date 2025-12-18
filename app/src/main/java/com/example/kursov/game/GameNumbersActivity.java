package com.example.kursov.game;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kursov.R;
import com.example.kursov.main.StatsManager;

import java.util.Random;

public class GameNumbersActivity extends AppCompatActivity {

    private TextView tvInstruction, tvSequence, tvRound, tvResult;
    private EditText etAnswer;
    private Button btnSubmit, btnStart, btnBack;

    private String currentSequence = "";
    private int round = 1;
    private final int TOTAL_ROUNDS = 10;
    private int score = 0;
    private boolean gameActive = false;

    private final Random random = new Random();
    private final Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_numbers);

        tvInstruction = findViewById(R.id.tvInstruction);
        tvSequence = findViewById(R.id.tvSequence);
        tvRound = findViewById(R.id.tvRound);
        tvResult = findViewById(R.id.tvResult);
        etAnswer = findViewById(R.id.etAnswer);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnStart = findViewById(R.id.btnStart);
        btnBack = findViewById(R.id.btnBack);

        etAnswer.setInputType(InputType.TYPE_CLASS_NUMBER);

        btnStart.setOnClickListener(v -> startGame());
        btnSubmit.setOnClickListener(v -> checkAnswer());
        btnBack.setOnClickListener(v -> finish());

        updateUI(false);
    }

    private void startGame() {
        round = 1;
        score = 0;
        gameActive = true;
        tvResult.setText("");
        btnStart.setVisibility(View.GONE);

        nextRound();
    }

    private void nextRound() {
        if (round > TOTAL_ROUNDS) {
            endGame();
            return;
        }

        updateUI(true);

        tvRound.setText("Раунд " + round + " / " + TOTAL_ROUNDS);
        tvInstruction.setText("Запомни последовательность:");

        int length = 3 + ((round - 1) / 2);

        currentSequence = generateSequence(length);
        tvSequence.setText(currentSequence);

        handler.postDelayed(() -> {
            tvSequence.setText("???");
            tvInstruction.setText("Введи последовательность:");
            etAnswer.setText("");
            etAnswer.setEnabled(true);
            btnSubmit.setEnabled(true);
        }, 2000 + (length * 120));
    }

    private String generateSequence(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private void checkAnswer() {
        if (!gameActive) return;

        String answer = etAnswer.getText().toString().trim();
        etAnswer.setEnabled(false);
        btnSubmit.setEnabled(false);

        if (answer.equals(currentSequence)) {
            tvResult.setText("✅ Правильно!");
            score++;
            StatsManager.saveGameResult(this, true);
        } else {
            tvResult.setText("❌ Ошибка!");
            StatsManager.saveGameResult(this, false);
        }

        round++;
        handler.postDelayed(this::nextRound, 1500);
    }

    private void endGame() {
        gameActive = false;

        updateUI(false);

        tvRound.setText("Игра окончена!");
        tvResult.setText("Результат: " + score + " из " + TOTAL_ROUNDS);

        double progressGain = (score / (double) TOTAL_ROUNDS) * 10;
        StatsManager.saveProgress(this, progressGain);

        saveTrainingCount();

        btnStart.setVisibility(View.VISIBLE);
    }

    private void saveTrainingCount() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String email = prefs.getString("current_user_email", null);
        if (email == null) return;

        int count = prefs.getInt("user_" + email + "_trainingCount", 0);
        prefs.edit().putInt("user_" + email + "_trainingCount", count + 1).apply();
    }

    private void updateUI(boolean inGame) {
        etAnswer.setVisibility(inGame ? View.VISIBLE : View.INVISIBLE);
        btnSubmit.setVisibility(inGame ? View.VISIBLE : View.INVISIBLE);
        tvSequence.setVisibility(inGame ? View.VISIBLE : View.INVISIBLE);
        tvRound.setVisibility(inGame ? View.VISIBLE : View.INVISIBLE);
    }
}
