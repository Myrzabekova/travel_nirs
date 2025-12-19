package com.example.kyrgyzstantravelguide.fragments;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.preference.PreferenceManager;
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
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;
import org.osmdroid.bonuspack.routing.OSRMRoadManager;
import org.osmdroid.bonuspack.routing.Road;
import org.osmdroid.bonuspack.routing.RoadManager;
import java.util.ArrayList;

public class MapFragment extends Fragment {

    private MapView map;
    private MyLocationNewOverlay myLocationOverlay;
    private TextView routeInfo;
    private RadioGroup routeTypeGroup;
    private Button btnMyLocation, btnClearRoute;

    private GeoPoint startPoint = null;
    private GeoPoint endPoint = null;
    private Marker startMarker = null;
    private Marker endMarker = null;
    private Polyline roadOverlay = null;

    private boolean isCarMode = true;
    private static final int LOCATION_PERMISSION_REQUEST = 1;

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

        setupMap();
        setupControls();

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Обработка Bundle из ToursAdapter (координаты тура)
        if (getArguments() != null) {
            double lat = getArguments().getDouble("latitude", 0.0);
            double lng = getArguments().getDouble("longitude", 0.0);
            String tourName = getArguments().getString("tour_name", "Точка тура");

            if (lat != 0.0 && lng != 0.0) {
                GeoPoint tourPoint = new GeoPoint(lat, lng);
                map.getController().setCenter(tourPoint);
                map.getController().setZoom(15.0);

                // Добавляем маркер с названием тура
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

        GeoPoint bishkek = new GeoPoint(42.8746, 74.5698);
        map.getController().setZoom(12.0);
        map.getController().setCenter(bishkek);

        setupMyLocation();

        GeoPoint[] points = {
                new GeoPoint(42.8746, 74.5698), // Бишкек
                new GeoPoint(42.6000, 74.5000), // Ала-Арча
                new GeoPoint(42.8983, 75.2553), // Бурана
                new GeoPoint(42.6525, 75.9875)  // Чон-Кемин
        };

        for (GeoPoint p : points) {
            Marker marker = new Marker(map);
            marker.setPosition(p);
            marker.setTitle("Точка");
            map.getOverlays().add(marker);
        }
        map.invalidate();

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
                    RoadManager roadManager = new OSRMRoadManager(requireContext(), "KyrgyzstanTravelGuide");

                    ArrayList<GeoPoint> waypoints = new ArrayList<>();
                    waypoints.add(startPoint);
                    waypoints.add(endPoint);

                    if (isCarMode) {
                        roadManager.addRequestOption("vehicle=car");
                    } else {
                        roadManager.addRequestOption("vehicle=foot");
                    }

                    return roadManager.getRoad(waypoints);
                } catch (Exception e) {
                    e.printStackTrace();
                    return null;
                }
            }

            @Override
            protected void onPostExecute(Road road) {
                if (road != null && road.mStatus == Road.STATUS_OK) {
                    if (roadOverlay != null) {
                        map.getOverlays().remove(roadOverlay);
                    }

                    roadOverlay = RoadManager.buildRoadOverlay(road);
                    roadOverlay.setColor(Color.BLUE);
                    roadOverlay.setWidth(12f);
                    map.getOverlays().add(roadOverlay);
                    map.invalidate();

                    double distanceKm = road.mLength;
                    double durationMin = road.mDuration / 60.0;
                    int durationHours = (int) (durationMin / 60);
                    int durationMinRem = (int) (durationMin % 60);

                    String timeStr = durationHours > 0 ? durationHours + " ч " + durationMinRem + " мин" : durationMinRem + " мин";

                    String info = String.format(
                            "✅ Маршрут построен!\n\n" +
                                    "📏 Расстояние: %.2f км\n" +
                                    "⏱️ Время: %s\n" +
                                    "%s",
                            distanceKm, timeStr,
                            isCarMode ? "🚗 На машине" : "🚶 Пешком");

                    routeInfo.setText(info);
                    Toast.makeText(getContext(), "✅ Маршрут построен!", Toast.LENGTH_LONG).show();

                } else {
                    routeInfo.setText("❌ OSRM не отвечает. Открываем Google Maps...");
                    String uri = "https://www.google.com/maps/dir/?api=1&origin=" + startPoint.getLatitude() + "," + startPoint.getLongitude() +
                            "&destination=" + endPoint.getLatitude() + "," + endPoint.getLongitude() +
                            "&travelmode=" + (isCarMode ? "driving" : "walking");
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uri)));
                    Toast.makeText(getContext(), "Открываем Google Maps", Toast.LENGTH_SHORT).show();
                }
            }
        }.execute();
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
}