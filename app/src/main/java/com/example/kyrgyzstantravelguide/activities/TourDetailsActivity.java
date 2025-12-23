package com.example.kyrgyzstantravelguide.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.kyrgyzstantravelguide.MainActivity;
import com.example.kyrgyzstantravelguide.R;
import com.example.kyrgyzstantravelguide.models.Tour;
import com.squareup.picasso.Picasso;

/**
 * Детальная информация о туре с интеграцией карты
 */
public class TourDetailsActivity extends AppCompatActivity {

    private Tour tour;

    private ImageView tourImage;
    private TextView tourName, tourDescription, tourLocation, tourDifficulty, tourDuration;
    private TextView transportInfo, whatToTake, howToGetThere;
    private Button btnShowOnMap, btnNavigate, btnShareTour;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tour_details);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Получаем данные тура
        Intent intent = getIntent();
        String name = intent.getStringExtra("name");
        String description = intent.getStringExtra("description");
        String location = intent.getStringExtra("location");
        double latitude = intent.getDoubleExtra("latitude", 0);
        double longitude = intent.getDoubleExtra("longitude", 0);
        String difficulty = intent.getStringExtra("difficulty");
        String duration = intent.getStringExtra("duration");
        String imageUrl = intent.getStringExtra("imageUrl");
        String transportInfo = intent.getStringExtra("transportInfo");
        String whatToTake = intent.getStringExtra("whatToTake");
        String howToGetThere = intent.getStringExtra("howToGetThere");

        tour = new Tour(name, description, location, latitude, longitude,
                difficulty, duration, imageUrl, transportInfo, whatToTake, howToGetThere);

        // Инициализация views
        initViews();

        // Заполнение данных
        fillData();

        // Настройка кнопок
        setupButtons();
    }

    private void initViews() {
        tourImage = findViewById(R.id.tour_image_detail);
        tourName = findViewById(R.id.tour_name_detail);
        tourDescription = findViewById(R.id.tour_description_detail);
        tourLocation = findViewById(R.id.tour_location_detail);
        tourDifficulty = findViewById(R.id.tour_difficulty_detail);
        tourDuration = findViewById(R.id.tour_duration_detail);
        transportInfo = findViewById(R.id.tour_transport_info);
        whatToTake = findViewById(R.id.tour_what_to_take);
        howToGetThere = findViewById(R.id.tour_how_to_get);

        btnShowOnMap = findViewById(R.id.btn_show_on_map);
        btnNavigate = findViewById(R.id.btn_navigate);
        btnShareTour = findViewById(R.id.btn_share_tour);
    }

    private void fillData() {
        tourName.setText(tour.getName());
        tourDescription.setText(tour.getDescription());
        tourLocation.setText("📍 " + tour.getLocation());
        tourDifficulty.setText("💪 Сложность: " + tour.getDifficulty());
        tourDuration.setText("⏱️ Продолжительность: " + tour.getDuration());

        if (tour.getTransportInfo() != null && !tour.getTransportInfo().isEmpty()) {
            transportInfo.setText("🚗 Транспорт: " + tour.getTransportInfo());
        }

        if (tour.getWhatToTake() != null && !tour.getWhatToTake().isEmpty()) {
            whatToTake.setText("🎒 Что взять: " + tour.getWhatToTake());
        }

        if (tour.getHowToGetThere() != null && !tour.getHowToGetThere().isEmpty()) {
            howToGetThere.setText("🗺️ Как добраться: " + tour.getHowToGetThere());
        }

        // Загрузка изображения
        if (tour.getImageUrl() != null && !tour.getImageUrl().isEmpty()) {
            Picasso.get()
                    .load(tour.getImageUrl())
                    .placeholder(R.drawable.placeholder_tour)
                    .error(R.drawable.placeholder_tour)
                    .into(tourImage);
        }
    }

    private void setupButtons() {
        // Кнопка "Показать на карте" - открывает MapFragment
        btnShowOnMap.setOnClickListener(v -> {
            // Вариант 1: Открыть карту в вашем приложении
            openInAppMap();

            // Вариант 2: Открыть в Google Maps (закомментировано)
            // openInGoogleMaps(false);
        });

        // Кнопка "Навигация" - открывает навигацию в Google Maps
        btnNavigate.setOnClickListener(v -> {
            openInGoogleMaps(true);
        });

        // Кнопка "Поделиться" - делится информацией о туре
        btnShareTour.setOnClickListener(v -> {
            shareTour();
        });
    }

    /**
     * Открыть MapFragment в вашем приложении
     */
    private void openInAppMap() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("open_fragment", "map");
        intent.putExtra("tour_name", tour.getName());
        intent.putExtra("latitude", tour.getLatitude());
        intent.putExtra("longitude", tour.getLongitude());
        startActivity(intent);
        Toast.makeText(this, "Открываем карту...", Toast.LENGTH_SHORT).show();
    }

    /**
     * Открыть в Google Maps
     * @param navigation true для навигации, false для просмотра
     */
    private void openInGoogleMaps(boolean navigation) {
        try {
            String uri;

            if (navigation) {
                // Навигация
                uri = String.format(
                        "google.navigation:q=%f,%f&mode=d",
                        tour.getLatitude(),
                        tour.getLongitude()
                );
            } else {
                // Просмотр места
                uri = String.format(
                        "geo:%f,%f?q=%f,%f(%s)",
                        tour.getLatitude(),
                        tour.getLongitude(),
                        tour.getLatitude(),
                        tour.getLongitude(),
                        Uri.encode(tour.getName())
                );
            }

            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            intent.setPackage("com.google.android.apps.maps");

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
                Toast.makeText(this,
                        navigation ? "🧭 Запуск навигации..." : "🗺️ Открываем Google Maps...",
                        Toast.LENGTH_SHORT).show();
            } else {
                // Google Maps не установлен - открываем в браузере
                openInBrowser(navigation);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "❌ Ошибка открытия карт", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Открыть в браузере (если Google Maps не установлен)
     */
    private void openInBrowser(boolean navigation) {
        String webUri = String.format(
                "https://www.google.com/maps/dir/?api=1&destination=%f,%f&travelmode=driving",
                tour.getLatitude(),
                tour.getLongitude()
        );

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(webUri));
        startActivity(intent);
        Toast.makeText(this, "🌐 Открываем в браузере...", Toast.LENGTH_SHORT).show();
    }

    /**
     * Поделиться информацией о туре
     */
    private void shareTour() {
        String shareText = String.format(
                "🏔️ %s\n\n" +
                        "📍 %s\n" +
                        "💪 %s\n" +
                        "⏱️ %s\n\n" +
                        "%s\n\n" +
                        "🗺️ Локация: https://maps.google.com/?q=%f,%f\n\n" +
                        "Приложение: Kyrgyzstan Travel Guide",
                tour.getName(),
                tour.getLocation(),
                tour.getDifficulty(),
                tour.getDuration(),
                tour.getDescription(),
                tour.getLatitude(),
                tour.getLongitude()
        );

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Тур: " + tour.getName());
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

        startActivity(Intent.createChooser(shareIntent, "Поделиться туром"));
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}