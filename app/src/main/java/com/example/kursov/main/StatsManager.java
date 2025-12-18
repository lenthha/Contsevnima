package com.example.kursov.main;

import android.content.Context;
import android.content.SharedPreferences;

public class StatsManager {

    private static final String PREF_NAME = "StatsPrefs";
    private static final String KEY_TOTAL_GAMES = "total_games";
    private static final String KEY_SUCCESS_GAMES = "success_games";
    private static final String KEY_PROGRESS = "progress";

    public static void saveGameResult(Context context, boolean success) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        int totalGames = prefs.getInt(KEY_TOTAL_GAMES, 0) + 1;
        int successGames = prefs.getInt(KEY_SUCCESS_GAMES, 0);
        if (success) successGames++;

        double progress = (successGames * 100.0) / totalGames;

        prefs.edit()
                .putInt(KEY_TOTAL_GAMES, totalGames)
                .putInt(KEY_SUCCESS_GAMES, successGames)
                .putFloat(KEY_PROGRESS, (float) progress)
                .apply();
    }

    public static void saveProgress(Context context, double addPoints) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        float current = prefs.getFloat(KEY_PROGRESS, 0f);
        current += addPoints;
        if (current > 100f) current = 100f;

        prefs.edit().putFloat(KEY_PROGRESS, current).apply();
    }

    public static double getProgress(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getFloat(KEY_PROGRESS, 0f);
    }

    public static double getFocusLevel(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        int totalGames = prefs.getInt(KEY_TOTAL_GAMES, 0);
        int successGames = prefs.getInt(KEY_SUCCESS_GAMES, 0);

        if (totalGames == 0) return prefs.getFloat(KEY_PROGRESS, 0f);

        double accuracy = (successGames * 100.0) / totalGames;
        return Math.min(100, Math.pow(accuracy, 1.1));
    }

    public static void resetStats(Context context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply();
    }
}
