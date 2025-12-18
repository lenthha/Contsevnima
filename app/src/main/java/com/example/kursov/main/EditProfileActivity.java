package com.example.kursov.main;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kursov.R;

public class EditProfileActivity extends AppCompatActivity {

    private EditText editName, editEmail, editAge;
    private Button btnSave, btnChangeAvatar;
    private ImageView imgAvatar;

    private SharedPreferences prefs;

    private int[] av = {
            R.drawable.av1, R.drawable.av2, R.drawable.av3,
            R.drawable.av4, R.drawable.av5, R.drawable.av6
    };

    private int selectedAvatarIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        imgAvatar = findViewById(R.id.imgAvatar);
        btnChangeAvatar = findViewById(R.id.btnChangeAvatar);

        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editAge = findViewById(R.id.editAge);
        btnSave = findViewById(R.id.btnSave);

        String currentEmail = prefs.getString("current_user_email", null);
        if (currentEmail != null) {
            editName.setText(prefs.getString("user_" + currentEmail + "_name", ""));
            editEmail.setText(currentEmail); // email менять не рекомендуется
            editAge.setText(String.valueOf(prefs.getInt("user_" + currentEmail + "_age", 0)));
            selectedAvatarIndex = prefs.getInt("user_" + currentEmail + "_avatarIndex", 0);
        }

        imgAvatar.setImageResource(av[selectedAvatarIndex]);

        btnChangeAvatar.setOnClickListener(v -> showAvatarDialog());

        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {
        String currentEmail = prefs.getString("current_user_email", null);
        if (currentEmail == null) return;
        String name = editName.getText().toString().trim();
        if (name.isEmpty()) {
            editName.setError("Введите имя");
            return;
        }
        if (!name.matches("[А-Яа-яA-Za-z]+")) {
            editName.setError("Имя должно содержать только буквы без пробелов");
            return;
        }
        if (name.length() < 2) {
            editName.setError("Имя слишком короткое");
            return;
        }
        int age;
        try {
            age = Integer.parseInt(editAge.getText().toString().trim());
        } catch (NumberFormatException e) {
            editAge.setError("Введите корректный возраст");
            return;
        }
        if (age < 6 || age > 100) {
            editAge.setError("Возраст должен быть от 6 до 100");
            return;
        }
        prefs.edit()
                .putString("user_" + currentEmail + "_name", name)
                .putInt("user_" + currentEmail + "_age", age)
                .putInt("user_" + currentEmail + "_avatarIndex", selectedAvatarIndex)
                .apply();

        finish();
    }


    private void showAvatarDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.avatar_dialog, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        int[] ids = {
                R.id.av1, R.id.av2, R.id.av3,
                R.id.av4, R.id.av5, R.id.av6
        };

        for (int i = 0; i < ids.length; i++) {
            final int index = i;
            ImageView img = dialogView.findViewById(ids[i]);
            img.setImageResource(av[i]);

            img.setOnClickListener(v -> {
                selectedAvatarIndex = index;
                imgAvatar.setImageResource(av[selectedAvatarIndex]);

                String currentEmail = prefs.getString("current_user_email", null);
                if (currentEmail != null) {
                    prefs.edit()
                            .putInt("user_" + currentEmail + "_avatarIndex", selectedAvatarIndex)
                            .apply();
                }

                dialog.dismiss();
            });
        }

        dialog.show();
    }
}
