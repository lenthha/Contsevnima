package com.example.kursov.test;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kursov.R;
import com.example.kursov.main.StatsManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TestReactionActivity extends AppCompatActivity {

    private View screen;
    private TextView tvResult;
    private Button btnExit;

    private Handler handler = new Handler();
    private long startTime;
    private boolean waiting = false;
    private boolean blockTap = false;
    private boolean testFinished = false;

    private Random random = new Random();

    private static final int ROUNDS = 5;
    private int currentRound = 0;

    private List<Long> reactionTimes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_reaction);

        screen = findViewById(R.id.reactionScreen);
        tvResult = findViewById(R.id.tvResult);
        btnExit = findViewById(R.id.btnExit);

        screen.setOnClickListener(v -> onScreenTap());
        btnExit.setOnClickListener(v -> finish());

        startTest();
    }

    private void startTest() {
        if (currentRound >= ROUNDS) {
            finishTest();
            return;
        }

        boolean blueTrap = random.nextInt(10) == 0;

        waiting = true;
        blockTap = blueTrap;

        int startColor = Color.RED;
        int targetColor = blueTrap ? Color.BLUE : Color.GREEN;

        tvResult.setText("Раунд " + (currentRound + 1) + " из " + ROUNDS + "\nЖди...");

        handler.postDelayed(() -> animateColorChange(startColor, targetColor, blueTrap), 1000 + random.nextInt(2000));
    }

    private void animateColorChange(int startColor, int endColor, boolean blueTrap) {
        ValueAnimator colorAnim = ValueAnimator.ofObject(new ArgbEvaluator(), startColor, endColor);
        colorAnim.setDuration(700);

        colorAnim.addUpdateListener(animator ->
                screen.setBackgroundColor((int) animator.getAnimatedValue()));

        colorAnim.start();

        handler.postDelayed(() -> {
            if (blueTrap) {
                tvResult.setText("НЕ нажимай! Это ловушка!");
                waiting = false;
                blockTap = true;

                handler.postDelayed(() -> {
                    tvResult.setText("Ловушка прошла. Следующий раунд!");
                    currentRound++;
                    startTest();
                }, 2000);

            } else {
                tvResult.setText("ЖМИ!");
                startTime = System.currentTimeMillis();
                waiting = false;
                blockTap = false;
            }
        }, 700);
    }


    private void onScreenTap() {
        if (testFinished) return;

        if (waiting) {
            tvResult.setText("Слишком рано!");
            restartRound();
            return;
        }

        if (blockTap) {
            tvResult.setText("Ты нажал на СИНИЙ экран — ошибка!");
            restartRound();
            return;
        }

        long reaction = System.currentTimeMillis() - startTime;
        reactionTimes.add(reaction);

        tvResult.setText("Реакция: " + reaction + " мс");

        StatsManager.saveProgress(this, 5 - (reaction / 1000.0));

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        prefs.edit().putInt("testCount", prefs.getInt("testCount", 0) + 1).apply();

        currentRound++;

        handler.postDelayed(this::startTest, 1500);
    }

    private void restartRound() {
        handler.postDelayed(this::startTest, 1500);
    }

    private void finishTest() {
        testFinished = true;
        screen.setBackgroundColor(Color.GRAY);

        long sum = 0;
        long best = Long.MAX_VALUE;
        long worst = Long.MIN_VALUE;

        for (long t : reactionTimes) {
            sum += t;
            best = Math.min(best, t);
            worst = Math.max(worst, t);
        }

        long avg = sum / reactionTimes.size();

        tvResult.setText(
                "Тест завершён!\n\n" +
                        "Среднее: " + avg + " мс\n" +
                        "Лучшее: " + best + " мс\n" +
                        "Худшее: " + worst + " мс"
        );

        saveToHistory(avg);
    }

    private void saveToHistory(long avg) {
        SharedPreferences prefs = getSharedPreferences("HistoryPrefs", MODE_PRIVATE);
        String old = prefs.getString("reactionHistory", "");

        String newHistory = avg + " мс\n" + old;

        String[] rows = newHistory.split("\n");
        if (rows.length > 10) {
            StringBuilder trimmed = new StringBuilder();
            for (int i = 0; i < 10; i++) trimmed.append(rows[i]).append("\n");
            newHistory = trimmed.toString();
        }

        prefs.edit().putString("reactionHistory", newHistory).apply();
    }
}
