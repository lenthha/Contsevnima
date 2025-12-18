package com.example.kursov.main;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kursov.R;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        TextView text = findViewById(R.id.tvAbout);

        text.setText(
                "Приложение для тренировки концентрации\n\n" +
                        "Разработчик: Татьяна\n" +
                        "Версия: 1.0\n\n" +
                        "Описание:\n" +
                        "Это приложение создано для развития внимания и концентрации " +
                        "через простые, но эффективные тренировки."
        );
    }
}
