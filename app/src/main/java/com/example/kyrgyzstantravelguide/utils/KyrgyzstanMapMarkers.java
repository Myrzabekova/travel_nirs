package com.example.kyrgyzstantravelguide.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import androidx.core.content.ContextCompat;

/**
 * Утилита для создания красивых кастомных маркеров для карты Кыргызстана
 */
public class KyrgyzstanMapMarkers {

    public enum MarkerType {
        CITY,           // 🏛️ Города
        LAKE,           // 🌊 Озера
        MOUNTAIN,       // 🏔️ Горы
        HISTORICAL,     // 🏰 Исторические места
        NATURE,         // 🌲 Природа
        RESORT,         // 🏖️ Курорты
        ATTRACTION,     // ⭐ Достопримечательности
        FOOD,           // 🍽️ Рестораны/кафе
        START_POINT,    // 🅰️ Начальная точка маршрута
        END_POINT       // 🅱️ Конечная точка маршрута
    }

    /**
     * Создает кастомный маркер с эмодзи и цветным фоном
     */
    public static Drawable createCustomMarker(Context context, String emoji, MarkerType type) {
        int size = 120;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // Цвет фона в зависимости от типа
        int backgroundColor = getColorForType(type);

        // Рисуем круг с тенью
        Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadowPaint.setColor(Color.argb(60, 0, 0, 0));
        shadowPaint.setShadowLayer(10f, 0f, 5f, Color.argb(80, 0, 0, 0));
        canvas.drawCircle(size / 2f, size / 2f - 5, size / 2.5f, shadowPaint);

        // Основной круг
        Paint circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        circlePaint.setColor(backgroundColor);
        canvas.drawCircle(size / 2f, size / 2f - 5, size / 2.5f, circlePaint);

        // Белая обводка
        Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setColor(Color.WHITE);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(6f);
        canvas.drawCircle(size / 2f, size / 2f - 5, size / 2.5f, strokePaint);

        // Рисуем эмодзи
        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextSize(50f);
        textPaint.setTextAlign(Paint.Align.CENTER);

        Rect textBounds = new Rect();
        textPaint.getTextBounds(emoji, 0, emoji.length(), textBounds);

        float x = size / 2f;
        float y = size / 2f - 5 + (textBounds.height() / 2f);
        canvas.drawText(emoji, x, y, textPaint);

        // Маленький треугольник внизу (хвостик маркера)
        Paint trianglePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        trianglePaint.setColor(backgroundColor);
        trianglePaint.setStyle(Paint.Style.FILL);

        float triangleTop = size - 30;
        float triangleBottom = size;
        canvas.drawCircle(size / 2f, triangleTop, 8f, trianglePaint);

        return new BitmapDrawable(context.getResources(), bitmap);
    }

    /**
     * Получает цвет для типа маркера
     */
    private static int getColorForType(MarkerType type) {
        switch (type) {
            case CITY:
                return Color.parseColor("#1976D2"); // Синий
            case LAKE:
                return Color.parseColor("#0288D1"); // Голубой
            case MOUNTAIN:
                return Color.parseColor("#795548"); // Коричневый
            case HISTORICAL:
                return Color.parseColor("#D32F2F"); // Красный
            case NATURE:
                return Color.parseColor("#388E3C"); // Зеленый
            case RESORT:
                return Color.parseColor("#FFA726"); // Оранжевый
            case ATTRACTION:
                return Color.parseColor("#FDD835"); // Желтый
            case FOOD:
                return Color.parseColor("#E91E63"); // Розовый
            case START_POINT:
                return Color.parseColor("#4CAF50"); // Зеленый
            case END_POINT:
                return Color.parseColor("#F44336"); // Красный
            default:
                return Color.parseColor("#9E9E9E"); // Серый
        }
    }

    /**
     * Создает простой цветной маркер без эмодзи
     */
    public static Drawable createSimpleMarker(Context context, MarkerType type) {
        int size = 80;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        int color = getColorForType(type);

        // Тень
        Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadowPaint.setColor(Color.argb(80, 0, 0, 0));
        canvas.drawCircle(size / 2f, size / 2f + 3, size / 3f, shadowPaint);

        // Основной круг
        Paint circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        circlePaint.setColor(color);
        canvas.drawCircle(size / 2f, size / 2f, size / 3f, circlePaint);

        // Обводка
        Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setColor(Color.WHITE);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(4f);
        canvas.drawCircle(size / 2f, size / 2f, size / 3f, strokePaint);

        return new BitmapDrawable(context.getResources(), bitmap);
    }

    /**
     * Создает пульсирующий маркер для текущего местоположения
     */
    public static Drawable createPulsingMarker(Context context) {
        int size = 100;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // Внешний круг (пульсация)
        Paint outerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        outerPaint.setColor(Color.argb(60, 33, 150, 243));
        canvas.drawCircle(size / 2f, size / 2f, size / 2.2f, outerPaint);

        // Средний круг
        Paint middlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        middlePaint.setColor(Color.argb(120, 33, 150, 243));
        canvas.drawCircle(size / 2f, size / 2f, size / 3f, middlePaint);

        // Внутренний круг
        Paint innerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        innerPaint.setColor(Color.parseColor("#2196F3"));
        canvas.drawCircle(size / 2f, size / 2f, size / 4.5f, innerPaint);

        // Белая точка в центре
        Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dotPaint.setColor(Color.WHITE);
        canvas.drawCircle(size / 2f, size / 2f, size / 8f, dotPaint);

        return new BitmapDrawable(context.getResources(), bitmap);
    }

    /**
     * Получает тип маркера по эмодзи
     */
    public static MarkerType getTypeByEmoji(String emoji) {
        switch (emoji) {
            case "🏛️":
            case "🕌":
                return MarkerType.CITY;
            case "🌊":
            case "🏖️":
                return MarkerType.LAKE;
            case "🏔️":
            case "⛰️":
                return MarkerType.MOUNTAIN;
            case "🗼":
            case "🏰":
                return MarkerType.HISTORICAL;
            case "🌲":
            case "🌳":
            case "🌰":
            case "🏞️":
                return MarkerType.NATURE;
            case "🐎":
                return MarkerType.ATTRACTION;
            case "🍽️":
                return MarkerType.FOOD;
            default:
                return MarkerType.ATTRACTION;
        }
    }
}