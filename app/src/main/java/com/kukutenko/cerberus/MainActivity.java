package com.kukutenko.cerberus;

import android.gesture.Gesture;
import android.gesture.GestureLibraries;
import android.gesture.GestureLibrary;
import android.gesture.GestureOverlayView;
import android.gesture.Prediction;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private GestureLibrary gLib;
    private ImageView gestureResultImage;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable hideImageRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализирует ImageView для показа картинки
        gestureResultImage = findViewById(R.id.gestureResultImage);

        // Загрузка библиотеки жестов из res/raw/gestures
        gLib = GestureLibraries.fromRawResource(this, R.raw.gestures);
        if (!gLib.load()) {
            // Если не удалось загрузить, закрытие приложения
            Toast.makeText(this, "Ошибка загрузки жестов", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        gLib.setSequenceType(android.gesture.GestureStore.ORIENTATION_INVARIANT); // Корректное распознавание направления жеста
        // Нахождение GestureOverlayView и привязка слушателя
        GestureOverlayView gesturesView = findViewById(R.id.gesturesView);
        gesturesView.addOnGesturePerformedListener(new GestureOverlayView.OnGesturePerformedListener() {
            @Override
            public void onGesturePerformed(GestureOverlayView overlay, Gesture gesture) {
                // Получение списка совпадений
                ArrayList<Prediction> predictions = gLib.recognize(gesture);

                if (!predictions.isEmpty()) {
                    Prediction prediction = predictions.get(0);

                    // Проверка точности совпадения
                    if (prediction.score > 0.5) {

                        // Показ картинки при правильном жесте
                        if (prediction.name.equals("Fluorite Easter Egg")) {
                            showImageForThreeSeconds();
                        }
                    }
                }
            }
        });
    }

    private void showImageForThreeSeconds() {
        // Удаление таймеров, если жест был выполнен повторно до истечения 3 секунд
        if (hideImageRunnable != null) {
            handler.removeCallbacks(hideImageRunnable);
        }

        // Показ
        gestureResultImage.setImageResource(R.drawable.ic_fluorite_easter_egg);
        gestureResultImage.setVisibility(View.VISIBLE);

        // Задача на скрытие после 3 секунд
        hideImageRunnable = new Runnable() {
            @Override
            public void run() {
                gestureResultImage.setVisibility(View.GONE);
            }
        };

        handler.postDelayed(hideImageRunnable, 3000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Защита от утечек памяти при закрытии Activity
        if (hideImageRunnable != null) {
            handler.removeCallbacks(hideImageRunnable);
        }
    }
}