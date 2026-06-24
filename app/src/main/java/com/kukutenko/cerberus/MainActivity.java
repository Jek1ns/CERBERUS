package com.kukutenko.cerberus;

import android.content.Intent;
import android.content.SharedPreferences;
import android.gesture.Gesture;
import android.gesture.GestureLibraries;
import android.gesture.GestureLibrary;
import android.gesture.GestureOverlayView;
import android.gesture.GestureStore;
import android.gesture.Prediction;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private static final String PREF_NAME = "AuthPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private GestureLibrary gLib;
    private ImageView gestureResultImage;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable hideImageRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!isUserLoggedIn()) {
            navigateToLogin();
            return;
        }

        setContentView(R.layout.activity_main);

        // Настройка обработчика кнопки "Назад" через OnBackPressedDispatcher
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showExitDialog();
            }
        });

        Button buttonChars = findViewById(R.id.buttonChars);
        buttonChars.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, CharactersActivity.class);
                startActivity(intent);
            }
        });

        Button buttonLogout = findViewById(R.id.buttonLogout);
        if (buttonLogout != null) {
            buttonLogout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    logout();
                }
            });
        }

        gestureResultImage = findViewById(R.id.gestureResultImage);

        gLib = GestureLibraries.fromRawResource(this, R.raw.gestures);
        if (!gLib.load()) {
            Toast.makeText(this, "Ошибка загрузки жестов", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        gLib.setSequenceType(GestureStore.ORIENTATION_INVARIANT);

        GestureOverlayView gesturesView = findViewById(R.id.gesturesView);
        gesturesView.addOnGesturePerformedListener(new GestureOverlayView.OnGesturePerformedListener() {
            @Override
            public void onGesturePerformed(GestureOverlayView overlay, Gesture gesture) {
                ArrayList<Prediction> predictions = gLib.recognize(gesture);

                if (!predictions.isEmpty()) {
                    Prediction prediction = predictions.get(0);

                    if (prediction.score > 0.5) {
                        if (prediction.name.equals("Fluorite Easter Egg")) {
                            showImageForThreeSeconds();
                        }
                    }
                }
            }
        });
    }

    private boolean isUserLoggedIn() {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void logout() {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.apply();
        navigateToLogin();
    }

    private void showImageForThreeSeconds() {
        if (hideImageRunnable != null) {
            handler.removeCallbacks(hideImageRunnable);
        }

        gestureResultImage.setImageResource(R.drawable.ic_fluorite_easter_egg);
        gestureResultImage.setVisibility(View.VISIBLE);

        hideImageRunnable = new Runnable() {
            @Override
            public void run() {
                gestureResultImage.setVisibility(View.GONE);
            }
        };

        handler.postDelayed(hideImageRunnable, 3000);
    }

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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (hideImageRunnable != null) {
            handler.removeCallbacks(hideImageRunnable);
        }
    }
}