package com.example.kursov.test;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.Layout;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.BackgroundColorSpan;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kursov.R;
import com.example.kursov.main.StatsManager;

import java.util.Random;

public class TestObservationActivity extends AppCompatActivity {

    private TextView tvSymbols, tvResult, tvTimer;
    private Button btnExit;

    private final Random random = new Random();
    private int correctPos = -1;

    private int symbolCount = 150;
    private final int MAX_SYMBOLS = 400;

    private int currentRound = 1;
    private final int MAX_ROUNDS = 10;

    private final Handler handler = new Handler();
    private int timeLeft = 5;
    private Runnable timerRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_observation);

        tvSymbols = findViewById(R.id.tvSymbols);
        tvResult = findViewById(R.id.tvResult);
        tvTimer = findViewById(R.id.tvTimer);
        btnExit = findViewById(R.id.btnExit);

        btnExit.setVisibility(Button.INVISIBLE);

        generateSymbols();
        startTimer();

        tvSymbols.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                int offset = getCharOffsetForTouch(tvSymbols, event);
                handleUserClick(offset);
            }
            return true;
        });

        btnExit.setOnClickListener(v -> {
            stopTimer();
            finish();
        });
    }

    private int getCharOffsetForTouch(TextView tv, MotionEvent ev) {
        Layout layout = tv.getLayout();
        if (layout == null) return -1;

        int x = (int) ev.getX() + tv.getScrollX() - tv.getTotalPaddingLeft();
        int y = (int) ev.getY() + tv.getScrollY() - tv.getTotalPaddingTop();

        int line = layout.getLineForVertical(y);
        int offset = layout.getOffsetForHorizontal(line, x);

        String txt = tv.getText().toString();
        if (offset < 0) return -1;
        if (offset >= txt.length()) return txt.length() - 1;
        return offset;
    }

    private void handleUserClick(int clickedOffset) {
        if (currentRound > MAX_ROUNDS) return;

        String text = tvSymbols.getText().toString();
        boolean correct = (clickedOffset == correctPos);
        if (clickedOffset < 0 || clickedOffset >= text.length()) correct = false;

        if (correct) {
            showSpansSingle(correctPos, true);
            tvResult.setText("✔ Правильно!");
            StatsManager.saveProgress(this, 3);

            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            String email = prefs.getString("current_user_email", null);

            if (email != null) {
                int count = prefs.getInt("user_" + email + "_testCount", 0);
                prefs.edit().putInt("user_" + email + "_testCount", count + 1).apply();

                int sum = prefs.getInt("user_" + email + "_testSum", 0);
                prefs.edit().putInt("user_" + email + "_testSum", sum + 1).apply();
            }

            increaseDifficulty();
        } else {
            if (clickedOffset >= 0 && clickedOffset < text.length()) {
                showSpansDouble(clickedOffset, correctPos);
            } else {
                showSpansSingle(correctPos, true);
            }
            tvResult.setText("✘ Неправильно!");
        }

        handler.postDelayed(this::nextRound, 600);
    }

    private void showSpansSingle(int index, boolean correct) {
        String s = tvSymbols.getText().toString();
        if (index < 0 || index >= s.length()) return;
        SpannableString ss = new SpannableString(s);
        int color = correct ? 0xFF88E27A : 0xFFFF8A80;
        ss.setSpan(new BackgroundColorSpan(color), index, index + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        tvSymbols.setText(ss);
    }

    private void showSpansDouble(int wrongIndex, int rightIndex) {
        String s = tvSymbols.getText().toString();
        if (wrongIndex < 0 || wrongIndex >= s.length()) wrongIndex = -1;
        if (rightIndex < 0 || rightIndex >= s.length()) rightIndex = -1;
        SpannableString ss = new SpannableString(s);
        if (wrongIndex != -1) {
            ss.setSpan(new BackgroundColorSpan(0xFFFF8A80), wrongIndex, wrongIndex + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if (rightIndex != -1) {
            ss.setSpan(new BackgroundColorSpan(0xFF88E27A), rightIndex, rightIndex + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        tvSymbols.setText(ss);
    }

    private void generateSymbols() {
        char base = '#';
        char diff = '=';
        correctPos = random.nextInt(symbolCount);
        StringBuilder sb = new StringBuilder(symbolCount);
        for (int i = 0; i < symbolCount; i++) sb.append(i == correctPos ? diff : base);
        tvSymbols.setText(sb.toString());
        tvResult.setText("Раунд " + currentRound + " из " + MAX_ROUNDS);
    }

    private void nextRound() {
        stopTimer();

        if (currentRound >= MAX_ROUNDS) {
            tvSymbols.setText("");
            if (tvTimer != null) tvTimer.setText("");
            tvResult.setText("Тест завершён!\nВы прошли все " + MAX_ROUNDS + " раундов 🎉");
            btnExit.setVisibility(Button.VISIBLE);
            return;
        }

        currentRound++;
        generateSymbols();
        startTimer();
    }

    private void increaseDifficulty() {
        if (symbolCount < MAX_SYMBOLS) symbolCount += 15;
    }

    private void startTimer() {
        stopTimer();
        timeLeft = 5;
        if (tvTimer != null) tvTimer.setText("Время: " + timeLeft);

        timerRunnable = new Runnable() {
            @Override
            public void run() {
                timeLeft--;
                if (tvTimer != null) tvTimer.setText("Время: " + timeLeft);

                if (timeLeft <= 0) {
                    tvResult.setText("⏱ Время вышло!");
                    showSpansSingle(correctPos, true);
                    handler.postDelayed(TestObservationActivity.this::nextRound, 600);
                } else {
                    handler.postDelayed(this, 1000);
                }
            }
        };
        handler.postDelayed(timerRunnable, 1000);
    }

    private void stopTimer() {
        if (timerRunnable != null) {
            handler.removeCallbacks(timerRunnable);
            timerRunnable = null;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopTimer();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
    }
}
