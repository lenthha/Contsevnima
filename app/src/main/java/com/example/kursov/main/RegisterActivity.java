package com.example.kursov.main;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kursov.R;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword, etAge;
    private Button btnRegister, btnBack;
    private SharedPreferences prefs;
    private int selectedAvatarIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etAge = findViewById(R.id.etAge);
        btnRegister = findViewById(R.id.btnRegister);
        btnBack = findViewById(R.id.btnBack);

        btnRegister.setOnClickListener(v -> registerUser());
        btnBack.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) ||
                TextUtils.isEmpty(password) || TextUtils.isEmpty(ageStr)) {
            Toast.makeText(this, "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        if (name.contains(" ")) {
            Toast.makeText(this, "Имя не должно содержать пробелов", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!email.contains("@")) {
            Toast.makeText(this, "Email должен содержать символ @", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.matches("^(?=.*[A-Za-z])(?=.*\\d).+$")) {
            Toast.makeText(this, "Пароль должен содержать буквы и цифры", Toast.LENGTH_SHORT).show();
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
            if (age < 6 || age > 100) {
                Toast.makeText(this, "Возраст должен быть от 6 до 100", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Введите корректный возраст", Toast.LENGTH_SHORT).show();
            return;
        }

        if (prefs.contains("user_" + email + "_password")) {
            Toast.makeText(this, "Пользователь с этим email уже зарегистрирован", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("user_" + email + "_name", name);
        editor.putString("user_" + email + "_password", password);
        editor.putInt("user_" + email + "_age", age);
        editor.putInt("user_" + email + "_avatarIndex", selectedAvatarIndex);
        editor.putString("current_user_email", email); // автологин после регистрации
        editor.apply();

        Toast.makeText(this, "Регистрация успешна!", Toast.LENGTH_SHORT).show();

        startActivity(new Intent(RegisterActivity.this, MainActivity.class));
        finish();
    }
}
