package com.example.kursov.game;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kursov.R;
import com.example.kursov.main.StatsManager;

public class GameDifferencesActivity extends AppCompatActivity {

    private TextView tvRoundInfo, tvResult;
    private ImageView imgLeft, imgRight;
    private EditText etUserAnswer;
    private Button btnCheck, btnNextRound, btnRestart, btnBack;

    private int round = 1;
    private int score = 0;
    private final int TOTAL_ROUNDS = 5;

    private final int[] leftImages = {
            R.drawable.sm1, R.drawable.fairy1, R.drawable.trio1, R.drawable.tw1, R.drawable.girl1
    };
    private final int[] rightImages = {
            R.drawable.sm2, R.drawable.fairy2, R.drawable.trio2, R.drawable.tw2, R.drawable.girl2
    };

    private final int[] correctAnswers = {10, 7, 9, 17, 11};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_differences);

        tvRoundInfo = findViewById(R.id.tvRoundInfo);
        tvResult = findViewById(R.id.tvResult);
        imgLeft = findViewById(R.id.imgLeft);
        imgRight = findViewById(R.id.imgRight);
        etUserAnswer = findViewById(R.id.etUserAnswer);
        btnCheck = findViewById(R.id.btnCheck);
        btnNextRound = findViewById(R.id.btnNextRound);
        btnRestart = findViewById(R.id.btnRestart);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
        btnNextRound.setOnClickListener(v -> nextRound());
        btnRestart.setOnClickListener(v -> restartGame());
        btnCheck.setOnClickListener(v -> checkAnswer());

        showRound();
    }

    private void showRound() {
        tvRoundInfo.setText("Раунд " + round + " / " + TOTAL_ROUNDS);
        imgLeft.setImageResource(leftImages[round - 1]);
        imgRight.setImageResource(rightImages[round - 1]);
        etUserAnswer.setText("");
        tvResult.setText("");

        btnNextRound.setVisibility(View.GONE);
        btnRestart.setVisibility(View.GONE);
        btnCheck.setVisibility(View.VISIBLE);
        btnCheck.setEnabled(true);
    }

    private void checkAnswer() {
        String input = etUserAnswer.getText().toString().trim();
        if (input.isEmpty()) {
            tvResult.setText("Введите число!");
            return;
        }

        int userAnswer = Integer.parseInt(input);
        int correct = correctAnswers[round - 1];

        btnCheck.setEnabled(false);

        if (userAnswer == correct) {
            tvResult.setText("✅ Правильно!");
            score++;
            StatsManager.saveGameResult(this, true);

            // Показываем кнопку перехода только после правильного ответа
            btnNextRound.setVisibility(View.VISIBLE);
        } else {
            tvResult.setText("❌ Неправильно, попробуй снова.");
            StatsManager.saveGameResult(this, false);

            // Разблокируем кнопку проверки, чтобы пользователь мог повторить попытку
            btnCheck.setEnabled(true);
        }
    }

    private void nextRound() {
        round++;
        if (round > TOTAL_ROUNDS) {
            finishGame();
        } else {
            showRound();
        }
    }


    private void finishGame() {
        tvRoundInfo.setText("Игра завершена!");
        tvResult.setText("Правильных ответов: " + score + " из " + TOTAL_ROUNDS);

        btnCheck.setVisibility(View.GONE);
        btnNextRound.setVisibility(View.GONE);
        btnRestart.setVisibility(View.VISIBLE);

        double progressGain = (score / (double) TOTAL_ROUNDS) * 10;
        StatsManager.saveProgress(this, progressGain);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String email = prefs.getString("current_user_email", null);
        if (email != null) {
            int count = prefs.getInt("user_" + email + "_trainingCount", 0);
            prefs.edit().putInt("user_" + email + "_trainingCount", count + 1).apply();
        }

    }

    private void restartGame() {
        round = 1;
        score = 0;
        showRound();
    }
}
