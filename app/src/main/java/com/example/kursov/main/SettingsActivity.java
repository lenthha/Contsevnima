package com.example.kursov.main;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kursov.R;

import android.view.MenuItem;

public class SettingsActivity extends AppCompatActivity {

    private Switch switchNotifications;
    private Switch switchAutosave;
    private Button btnResetStats;
    private Button btnAbout;
    private Button btnBackToMain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Настройки");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        switchNotifications = findViewById(R.id.switchNotifications);
        switchAutosave = findViewById(R.id.switchAutosave);
        btnResetStats = findViewById(R.id.btnResetStats);
        btnAbout = findViewById(R.id.btnAbout);
        btnBackToMain = findViewById(R.id.btnBackToMain);

        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);

        switchNotifications.setChecked(prefs.getBoolean("notifications", true));
        switchAutosave.setChecked(prefs.getBoolean("autosave", true));

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefs.edit().putBoolean("notifications", isChecked).apply()
        );

        switchAutosave.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("autosave", isChecked).apply();
            Toast.makeText(this,
                    isChecked ? "Автосохранение включено" : "Автосохранение выключено",
                    Toast.LENGTH_SHORT).show();
        });

        btnResetStats.setOnClickListener(v -> showResetDialog());

        btnAbout.setOnClickListener(v -> showAboutDialog());

        btnBackToMain.setOnClickListener(v -> finish());
    }

    private void showResetDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Сброс статистики")
                .setMessage("Вы уверены, что хотите удалить весь прогресс?")
                .setPositiveButton("Да", (dialog, which) -> {
                    StatsManager.resetStats(this);
                    Toast.makeText(this, "Статистика сброшена!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("О приложении")
                .setMessage("Приложение для тренировки концентрации.\n\n" +
                        "Автор: Ангелина\n" +
                        "Версия: 1.0\n" +
                        "GitHub: github.com/lenthha \n")
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
