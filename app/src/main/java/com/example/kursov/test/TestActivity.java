package com.example.kursov.test;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kursov.R;

public class TestActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        findViewById(R.id.btnReactionTest).setOnClickListener(v ->
                startActivity(new Intent(this, TestReactionActivity.class)));

        findViewById(R.id.btnFocusTest).setOnClickListener(v ->
                startActivity(new Intent(this, TestFocusActivity.class)));

        findViewById(R.id.btnObservationTest).setOnClickListener(v ->
                startActivity(new Intent(this, TestObservationActivity.class)));

        findViewById(R.id.btnBackToMain).setOnClickListener(v -> finish());
    }
}
