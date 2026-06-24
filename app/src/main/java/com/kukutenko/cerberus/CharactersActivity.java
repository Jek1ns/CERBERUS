package com.kukutenko.cerberus;

import static com.kukutenko.cerberus.MainActivity.KEY_IS_LOGGED_IN;
import static com.kukutenko.cerberus.MainActivity.PREF_NAME;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class CharactersActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_characters);

        // Настройка расширяемых карточек
        setupExpandableCards();

        // Кнопка "На главную"
        Button buttonHome = findViewById(R.id.buttonHome);
        buttonHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CharactersActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });

        // Обработчик кнопки "Назад"
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showExitDialog();
            }
        });

        // Кнопка "Выйти"
        Button buttonLogout = findViewById(R.id.buttonLogout);
        if (buttonLogout != null) {
            buttonLogout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    logout();
                }
            });
        }
    }

    /**
     * Настройка расширяемых карточек персонажей
     */
    private void setupExpandableCards() {
        for (int i = 1; i <= 8; i++) {
            final int index = i;
            CardView card = findCardView(index);
            TextView description = findDescription(index);
            TextView expandHint = findExpandHint(index);

            if (card != null && description != null && expandHint != null) {
                card.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        toggleDescription(description, expandHint);
                    }
                });
            }
        }
    }

    /**
     * Поиск CardView по индексу
     */
    private CardView findCardView(int index) {
        int id = getResources().getIdentifier("card" + index, "id", getPackageName());
        return findViewById(id);
    }

    /**
     * Поиск TextView с описанием по индексу
     */
    private TextView findDescription(int index) {
        int id = getResources().getIdentifier("charDescription" + index, "id", getPackageName());
        return findViewById(id);
    }

    /**
     * Поиск TextView с подсказкой по индексу
     */
    private TextView findExpandHint(int index) {
        int id = getResources().getIdentifier("tvExpandHint" + index, "id", getPackageName());
        return findViewById(id);
    }

    /**
     * Переключение состояния описания (свернуто/развернуто)
     */
    private void toggleDescription(TextView description, TextView expandHint) {
        if (description.getMaxLines() == 3) {
            // Развернуть
            description.setMaxLines(Integer.MAX_VALUE);
            description.setEllipsize(null);
            expandHint.setText("▲ Свернуть");
        } else {
            // Свернуть
            description.setMaxLines(3);
            description.setEllipsize(android.text.TextUtils.TruncateAt.END);
            expandHint.setText("▼ Нажмите для подробностей");
        }
    }

    /**
     * Выход из аккаунта
     */
    private void logout() {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.apply();
        navigateToLogin();
    }

    /**
     * Переход на экран входа
     */
    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Отображение диалога выхода из приложения
     */
    private void showExitDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Выход")
                .setMessage("Вы уверены, что хотите выйти из приложения?")
                .setPositiveButton("Да", (dialog, which) -> {
                    finishAffinity();
                    System.exit(0);
                })
                .setNegativeButton("Нет", null)
                .show();
    }
}