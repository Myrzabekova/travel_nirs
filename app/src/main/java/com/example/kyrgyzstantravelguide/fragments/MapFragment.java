package com.example.kyrgyzstantravelguide.fragments;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import com.example.kyrgyzstantravelguide.R;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polygon;
import org.osmdroid.views.overlay.Polyline;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;
import org.osmdroid.bonuspack.routing.OSRMRoadManager;
import org.osmdroid.bonuspack.routing.Road;
import org.osmdroid.bonuspack.routing.RoadManager;
import java.util.ArrayList;
import java.util.List;

/**
 * САМАЯ ПРОСТАЯ РАБОЧАЯ ВЕРСИЯ MapFragment
 * Использует стандартный OSRM без кастомных серверов
 */
public class MapFragment extends Fragment {

    private static final String TAG = "MapFragment";
    private MapView map;
    private MyLocationNewOverlay myLocationOverlay;
    private TextView routeInfo;
    private RadioGroup routeTypeGroup;
    private Button btnMyLocation, btnClearRoute, btnShowKyrgyzstan, btnToggleLandmarks;

    private GeoPoint startPoint = null;
    private GeoPoint endPoint = null;
    private Marker startMarker = null;
    private Marker endMarker = null;
    private Polyline roadOverlay = null;
    private Polygon kyrgyzstanBorder = null;

    private boolean isCarMode = true;
    private boolean showLandmarks = true;
    private static final int LOCATION_PERMISSION_REQUEST = 1;

    // Граница Кыргызстана
    private static final BoundingBox KYRGYZSTAN_BOUNDS = new BoundingBox(
            43.238293, 80.283165,
            39.172832, 69.276611
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        Configuration.getInstance().load(requireContext(),
                PreferenceManager.getDefaultSharedPreferences(requireContext()));

        View view = inflater.inflate(R.layout.fragment_map, container, false);

        map = view.findViewById(R.id.map);
        routeInfo = view.findViewById(R.id.route_info);
        routeTypeGroup = view.findViewById(R.id.route_type_group);
        btnMyLocation = view.findViewById(R.id.btn_my_location);
        btnClearRoute = view.findViewById(R.id.btn_clear_route);
        btnShowKyrgyzstan = view.findViewById(R.id.btn_show_kyrgyzstan);
        btnToggleLandmarks = view.findViewById(R.id.btn_toggle_landmarks);

        setupMap();
        setupControls();
        addKyrgyzstanLandmarks();
        drawKyrgyzstanBorder();

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            double lat = getArguments().getDouble("latitude", 0.0);
            double lng = getArguments().getDouble("longitude", 0.0);
            String tourName = getArguments().getString("tour_name", "Точка тура");

            if (lat != 0.0 && lng != 0.0) {
                GeoPoint tourPoint = new GeoPoint(lat, lng);
                map.getController().setCenter(tourPoint);
                map.getController().setZoom(15.0);

                Marker tourMarker = new Marker(map);
                tourMarker.setPosition(tourPoint);
                tourMarker.setTitle(tourName);
                tourMarker.setSnippet("Точка из тура");
                tourMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                map.getOverlays().add(tourMarker);
                map.invalidate();

                Toast.makeText(getContext(), "Карта открыта для: " + tourName, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void setupMap() {
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);
        map.setBuiltInZoomControls(false);

        GeoPoint centerKyrgyzstan = new GeoPoint(41.20438, 74.76610);
        map.getController().setZoom(7.0);
        map.getController().setCenter(centerKyrgyzstan);

        map.setScrollableAreaLimitDouble(KYRGYZSTAN_BOUNDS);
        map.setMinZoomLevel(6.0);
        map.setMaxZoomLevel(18.0);

        setupMyLocation();

        map.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                GeoPoint geoPoint = (GeoPoint) map.getProjection().fromPixels((int) event.getX(), (int) event.getY());
                selectPoint(geoPoint);
            }
            return false;
        });
    }

    private void setupControls() {
        routeTypeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            isCarMode = checkedId == R.id.route_car;
            Toast.makeText(getContext(), isCarMode ? "🚗 Машина" : "🚶 Пешком", Toast.LENGTH_SHORT).show();
        });

        btnMyLocation.setOnClickListener(v -> {
            if (myLocationOverlay != null && myLocationOverlay.getMyLocation() != null) {
                GeoPoint myLoc = myLocationOverlay.getMyLocation();
                map.getController().animateTo(myLoc);
                map.getController().setZoom(15.0);

                if (startPoint == null) {
                    selectPoint(myLoc);
                    Toast.makeText(getContext(), "📍 Начальная точка на вашем местоположении", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getContext(), "❌ Геолокация недоступна. Включите GPS.", Toast.LENGTH_SHORT).show();
            }
        });

        btnClearRoute.setOnClickListener(v -> clearRoute());

        btnShowKyrgyzstan.setOnClickListener(v -> {
            map.getController().setCenter(new GeoPoint(41.20438, 74.76610));
            map.getController().setZoom(7.0);
            map.zoomToBoundingBox(KYRGYZSTAN_BOUNDS, true, 100);
            Toast.makeText(getContext(), "🏔️ Весь Кыргызстан", Toast.LENGTH_SHORT).show();
        });

        btnToggleLandmarks.setOnClickListener(v -> {
            showLandmarks = !showLandmarks;
            if (showLandmarks) {
                addKyrgyzstanLandmarks();
                btnToggleLandmarks.setText("🏛️ Скрыть места");
                Toast.makeText(getContext(), "✅ Достопримечательности показаны", Toast.LENGTH_SHORT).show();
            } else {
                clearLandmarks();
                btnToggleLandmarks.setText("🏛️ Показать места");
                Toast.makeText(getContext(), "❌ Достопримечательности скрыты", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupMyLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

            myLocationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(requireContext()), map);
            myLocationOverlay.enableMyLocation();
            myLocationOverlay.enableFollowLocation();
            map.getOverlays().add(myLocationOverlay);

            Toast.makeText(getContext(), "✅ Геолокация включена", Toast.LENGTH_SHORT).show();

        } else {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
        }
    }

    private void drawKyrgyzstanBorder() {
        List<GeoPoint> borderPoints = new ArrayList<>();
        borderPoints.add(new GeoPoint(43.238, 69.276));
        borderPoints.add(new GeoPoint(43.238, 80.283));
        borderPoints.add(new GeoPoint(39.172, 80.283));
        borderPoints.add(new GeoPoint(39.172, 74.000));
        borderPoints.add(new GeoPoint(39.172, 69.276));
        borderPoints.add(new GeoPoint(43.238, 69.276));

        kyrgyzstanBorder = new Polygon(map);
        kyrgyzstanBorder.setPoints(borderPoints);
        kyrgyzstanBorder.setStrokeColor(Color.parseColor("#C62828"));
        kyrgyzstanBorder.setStrokeWidth(5f);
        kyrgyzstanBorder.setFillColor(Color.parseColor("#1A1976D2"));
        kyrgyzstanBorder.setTitle("Кыргызская Республика 🇰🇬");

        map.getOverlays().add(0, kyrgyzstanBorder);
        map.invalidate();
    }

    private void addKyrgyzstanLandmarks() {
        Landmark[] landmarks = {
                new Landmark("Бишкек", 42.8746, 74.5698, "🏛️", "Столица Кыргызстана"),
                new Landmark("Иссык-Куль", 42.4167, 77.1667, "🌊", "Жемчужина Кыргызстана"),
                new Landmark("Ош", 40.5283, 72.7985, "🕌", "Южная столица"),
                new Landmark("Каракол", 42.4908, 78.3939, "🏔️", "Ворота в горы"),
                new Landmark("Ала-Арча", 42.6000, 74.5000, "🌲", "Национальный парк"),
                new Landmark("Башня Бурана", 42.8983, 75.2553, "🗼", "Древний минарет"),
                new Landmark("Сон-Куль", 41.8333, 75.1333, "🐎", "Высокогорное озеро"),
                new Landmark("Джалал-Абад", 40.9333, 73.0000, "🌳", "Город у гор"),
                new Landmark("Нарын", 41.4286, 76.0000, "🏞️", "Центр приключений"),
                new Landmark("Чолпон-Ата", 42.6481, 77.0814, "🏖️", "Курорт на Иссык-Куле"),
                new Landmark("Таш-Рабат", 40.3166, 75.3166, "🏰", "Караван-сарай XV века"),
                new Landmark("Арсланбоб", 41.3333, 72.9500, "🌰", "Ореховый лес"),
                new Landmark("Пик Победы", 42.0333, 80.1333, "⛰️", "7439 м"),
                new Landmark("Сулайман-Тоо", 40.5333, 72.7833, "⛰️", "UNESCO")
        };

        for (Landmark landmark : landmarks) {
            Marker marker = new Marker(map);
            marker.setPosition(new GeoPoint(landmark.lat, landmark.lng));
            marker.setTitle(landmark.emoji + " " + landmark.name);
            marker.setSnippet(landmark.description);
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);

            map.getOverlays().add(marker);
        }
        map.invalidate();
    }

    private void clearLandmarks() {
        List<Marker> toRemove = new ArrayList<>();
        for (int i = 0; i < map.getOverlays().size(); i++) {
            if (map.getOverlays().get(i) instanceof Marker) {
                Marker m = (Marker) map.getOverlays().get(i);
                if (m != startMarker && m != endMarker &&
                        (m.getTitle() == null || !m.getTitle().contains("Точка из тура"))) {
                    toRemove.add(m);
                }
            }
        }
        for (Marker m : toRemove) {
            map.getOverlays().remove(m);
        }
        map.invalidate();
    }

    private void selectPoint(GeoPoint point) {
        if (startPoint == null) {
            startPoint = point;
            startMarker = new Marker(map);
            startMarker.setPosition(startPoint);
            startMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            startMarker.setTitle("🅰️ Начало");
            startMarker.setSnippet("Точка отправления");
            map.getOverlays().add(startMarker);
            map.invalidate();

            routeInfo.setText("✅ Точка А выбрана. Теперь выберите точку Б на карте.");
            Toast.makeText(getContext(), "✅ Начальная точка установлена", Toast.LENGTH_SHORT).show();

        } else if (endPoint == null) {
            endPoint = point;
            endMarker = new Marker(map);
            endMarker.setPosition(endPoint);
            endMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            endMarker.setTitle("🅱️ Конец");
            endMarker.setSnippet("Точка назначения");
            map.getOverlays().add(endMarker);
            map.invalidate();

            routeInfo.setText("⏳ Строим маршрут...");

            buildRoute();
        } else {
            Toast.makeText(getContext(), "❌ Маршрут уже построен. Нажмите 'Очистить'.", Toast.LENGTH_SHORT).show();
        }
    }

    private void buildRoute() {
        new AsyncTask<Void, Void, Road>() {
            @Override
            protected Road doInBackground(Void... params) {
                try {
                    Log.d(TAG, "=== НАЧАЛО ПОСТРОЕНИЯ МАРШРУТА ===");
                    Log.d(TAG, "От: " + startPoint);
                    Log.d(TAG, "До: " + endPoint);
                    Log.d(TAG, "Режим: " + (isCarMode ? "CAR" : "FOOT"));

                    // ПРОСТАЯ ВЕРСИЯ: используем стандартный RoadManager БЕЗ кастомизации
                    RoadManager roadManager = new OSRMRoadManager(requireContext(), "Mozilla/5.0");

                    ArrayList<GeoPoint> waypoints = new ArrayList<>();
                    waypoints.add(startPoint);
                    waypoints.add(endPoint);

                    Log.d(TAG, "Отправляем запрос в OSRM...");
                    Road road = roadManager.getRoad(waypoints);

                    if (road != null) {
                        Log.d(TAG, "Ответ получен!");
                        Log.d(TAG, "Статус: " + road.mStatus);

                        if (road.mStatus == Road.STATUS_OK) {
                            Log.d(TAG, "✅ УСПЕХ!");
                            Log.d(TAG, "Длина: " + road.mLength + " км");
                            Log.d(TAG, "Время: " + road.mDuration + " сек");
                        } else {
                            Log.w(TAG, "⚠️ Статус не OK: " + road.mStatus);
                        }
                    } else {
                        Log.e(TAG, "❌ Road = null!");
                    }

                    return road;
                } catch (Exception e) {
                    Log.e(TAG, "❌ ОШИБКА: " + e.getMessage(), e);
                    return null;
                }
            }

            @Override
            protected void onPostExecute(Road road) {
                if (road != null && road.mStatus == Road.STATUS_OK) {
                    // УСПЕХ - рисуем маршрут
                    if (roadOverlay != null) {
                        map.getOverlays().remove(roadOverlay);
                    }

                    roadOverlay = RoadManager.buildRoadOverlay(road);
                    roadOverlay.setColor(Color.parseColor("#2196F3"));
                    roadOverlay.setWidth(14f);
                    map.getOverlays().add(roadOverlay);
                    map.invalidate();

                    double distanceKm = road.mLength;
                    double durationMin = road.mDuration / 60.0;
                    int durationHours = (int) (durationMin / 60);
                    int durationMinRem = (int) (durationMin % 60);

                    String timeStr = durationHours > 0 ?
                            durationHours + " ч " + durationMinRem + " мин" :
                            durationMinRem + " мин";

                    double fuelCost = 0;
                    if (isCarMode) {
                        fuelCost = (distanceKm / 100) * 10 * 55;
                    }

                    String info = String.format(
                            "✅ Маршрут построен!\n\n" +
                                    "📏 Расстояние: %.2f км\n" +
                                    "⏱️ Время: %s\n" +
                                    "%s\n" +
                                    (isCarMode ? "⛽ Топливо: ~%.0f сом" : "🚶 Пешая прогулка"),
                            distanceKm, timeStr,
                            isCarMode ? "🚗 На машине" : "🚶 Пешком",
                            fuelCost);

                    routeInfo.setText(info);
                    Toast.makeText(getContext(), "✅ Маршрут построен!", Toast.LENGTH_LONG).show();

                } else {
                    // ОШИБКА - открываем Google Maps
                    Log.w(TAG, "OSRM не сработал, открываем Google Maps");
                    openGoogleMaps();
                }
            }
        }.execute();
    }

    private void openGoogleMaps() {
        routeInfo.setText("🗺️ Открываем Google Maps для навигации...");

        try {
            // Формат для приложения Google Maps
            String uri = String.format(
                    "google.navigation:q=%f,%f&mode=%s",
                    endPoint.getLatitude(),
                    endPoint.getLongitude(),
                    isCarMode ? "d" : "w"
            );

            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            intent.setPackage("com.google.android.apps.maps");

            if (intent.resolveActivity(requireContext().getPackageManager()) != null) {
                // Google Maps установлен
                startActivity(intent);
                Toast.makeText(getContext(), "📱 Открыт Google Maps", Toast.LENGTH_SHORT).show();
            } else {
                // Google Maps не установлен - используем веб версию
                String webUri = String.format(
                        "https://www.google.com/maps/dir/?api=1&origin=%f,%f&destination=%f,%f&travelmode=%s",
                        startPoint.getLatitude(), startPoint.getLongitude(),
                        endPoint.getLatitude(), endPoint.getLongitude(),
                        isCarMode ? "driving" : "walking"
                );

                Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(webUri));
                startActivity(webIntent);
                Toast.makeText(getContext(), "🌐 Открыт в браузере", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Ошибка открытия Google Maps", e);
            Toast.makeText(getContext(), "❌ Не удалось открыть карты", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearRoute() {
        startPoint = null;
        endPoint = null;

        if (startMarker != null) {
            map.getOverlays().remove(startMarker);
            startMarker = null;
        }

        if (endMarker != null) {
            map.getOverlays().remove(endMarker);
            endMarker = null;
        }

        if (roadOverlay != null) {
            map.getOverlays().remove(roadOverlay);
            roadOverlay = null;
        }

        map.invalidate();
        routeInfo.setText("👆 Нажмите на карте 2 точки для построения маршрута");
        Toast.makeText(getContext(), "🗑️ Маршрут очищен", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (map != null) map.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (map != null) map.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (map != null) map.onDetach();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                setupMyLocation();
            } else {
                Toast.makeText(getContext(), "Разрешение на геолокацию отклонено", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private static class Landmark {
        String name, emoji, description;
        double lat, lng;

        Landmark(String name, double lat, double lng, String emoji, String description) {
            this.name = name;
            this.lat = lat;
            this.lng = lng;
            this.emoji = emoji;
            this.description = description;
        }
    }
}