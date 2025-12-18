package com.example.kursov.game;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kursov.main.MainActivity;
import com.example.kursov.R;

public class TrainingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_training);

        Button btnBack = findViewById(R.id.btnBackToMain);
        btnBack.setOnClickListener(v ->
                startActivity(new Intent(TrainingActivity.this, MainActivity.class))
        );

        Button btnDifferences = findViewById(R.id.btnGameDifferences);
        Button btnColors = findViewById(R.id.btnGameColors);
        Button btnNumbers = findViewById(R.id.btnGameNumbers);

        btnDifferences.setOnClickListener(v ->
                startActivity(new Intent(TrainingActivity.this, GameDifferencesActivity.class))
        );

        btnColors.setOnClickListener(v ->
                startActivity(new Intent(TrainingActivity.this, GameColorsActivity.class))
        );

        btnNumbers.setOnClickListener(v ->
                startActivity(new Intent(TrainingActivity.this, GameNumbersActivity.class))
        );
    }
}
