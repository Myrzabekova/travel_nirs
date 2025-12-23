package com.example.kyrgyzstantravelguide.utils;

import android.content.Context;
import android.os.Environment;
import android.widget.Toast;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.cachemanager.CacheManager;
import org.osmdroid.tileprovider.modules.SqliteArchiveTileWriter;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Менеджер офлайн карт для Кыргызстана
 * Позволяет скачивать карты для использования без интернета
 */
public class KyrgyzstanOfflineMapManager {

    private Context context;
    private MapView mapView;
    private CacheManager cacheManager;

    // Популярные регионы Кыргызстана для офлайн скачивания
    public enum Region {
        BISHKEK("Бишкек", new BoundingBox(42.917, 74.667, 42.817, 74.467)),
        ISSYK_KUL("Иссык-Куль", new BoundingBox(42.667, 78.000, 42.167, 76.333)),
        OSH("Ош", new BoundingBox(40.583, 72.900, 40.483, 72.700)),
        KARAKOL("Каракол", new BoundingBox(42.540, 78.440, 42.440, 78.340)),
        NARYN("Нарын", new BoundingBox(41.478, 76.050, 41.378, 75.950)),
        ALA_ARCHA("Ала-Арча", new BoundingBox(42.667, 74.567, 42.533, 74.433)),
        JALALABAD("Джалал-Абад", new BoundingBox(40.983, 73.050, 40.883, 72.950)),
        CHOLPON_ATA("Чолпон-Ата", new BoundingBox(42.698, 77.131, 42.598, 77.031)),
        SONG_KUL("Сон-Куль", new BoundingBox(41.883, 75.183, 41.783, 75.083)),
        FULL_KYRGYZSTAN("Весь Кыргызстан", new BoundingBox(43.238, 80.283, 39.172, 69.276));

        private final String name;
        private final BoundingBox boundingBox;

        Region(String name, BoundingBox boundingBox) {
            this.name = name;
            this.boundingBox = boundingBox;
        }

        public String getName() {
            return name;
        }

        public BoundingBox getBoundingBox() {
            return boundingBox;
        }
    }

    public KyrgyzstanOfflineMapManager(Context context, MapView mapView) {
        this.context = context;
        this.mapView = mapView;
        this.cacheManager = new CacheManager(mapView);
        setupOfflineCache();
    }

    /**
     * Настройка кэша для офлайн карт
     */
    private void setupOfflineCache() {
        // Путь для хранения офлайн карт
        File basePath = new File(context.getExternalFilesDir(null), "osmdroid");
        if (!basePath.exists()) {
            basePath.mkdirs();
        }

        Configuration.getInstance().setOsmdroidBasePath(basePath);

        File cacheFile = new File(basePath, "tiles");
        if (!cacheFile.exists()) {
            cacheFile.mkdirs();
        }
        Configuration.getInstance().setOsmdroidTileCache(cacheFile);
    }

    /**
     * Скачивает карту для указанного региона
     *
     * @param region Регион для скачивания
     * @param minZoom Минимальный уровень зума
     * @param maxZoom Максимальный уровень зума
     * @param listener Слушатель прогресса скачивания
     */
    public void downloadRegion(Region region, int minZoom, int maxZoom, DownloadListener listener) {
        if (!isExternalStorageWritable()) {
            Toast.makeText(context, "❌ Хранилище недоступно", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(context, "⏳ Начинаем скачивание: " + region.getName(), Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            try {
                BoundingBox bb = region.getBoundingBox();

                // Оценка количества тайлов
                int tileCount = cacheManager.possibleTilesInArea(bb, minZoom, maxZoom);

                if (listener != null) {
                    listener.onStart(tileCount);
                }

                // Скачивание
                cacheManager.downloadAreaAsync(context, bb, minZoom, maxZoom,
                        new CacheManager.CacheManagerCallback() {
                            @Override
                            public void onTaskComplete() {
                                if (listener != null) {
                                    listener.onComplete();
                                }
                                Toast.makeText(context, "✅ " + region.getName() + " скачан!", Toast.LENGTH_LONG).show();
                            }

                            @Override
                            public void onTaskFailed(int errors) {
                                if (listener != null) {
                                    listener.onError(errors);
                                }
                                Toast.makeText(context, "❌ Ошибка скачивания: " + errors + " тайлов", Toast.LENGTH_LONG).show();
                            }

                            @Override
                            public void updateProgress(int progress, int currentZoomLevel, int zoomMin, int zoomMax) {
                                if (listener != null) {
                                    listener.onProgress(progress, currentZoomLevel);
                                }
                            }

                            @Override
                            public void downloadStarted() {
                                if (listener != null) {
                                    listener.onDownloadStarted();
                                }
                            }

                            @Override
                            public void setPossibleTilesInArea(int total) {
                                if (listener != null) {
                                    listener.onStart(total);
                                }
                            }
                        });

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(context, "❌ Ошибка: " + e.getMessage(), Toast.LENGTH_LONG).show();
                if (listener != null) {
                    listener.onError(-1);
                }
            }
        }).start();
    }

    /**
     * Быстрое скачивание популярных мест Кыргызстана
     */
    public void downloadPopularPlaces(DownloadListener listener) {
        List<Region> popularRegions = new ArrayList<>();
        popularRegions.add(Region.BISHKEK);
        popularRegions.add(Region.ISSYK_KUL);
        popularRegions.add(Region.OSH);
        popularRegions.add(Region.KARAKOL);

        downloadMultipleRegions(popularRegions, 10, 15, listener);
    }

    /**
     * Скачивает несколько регионов последовательно
     */
    private void downloadMultipleRegions(List<Region> regions, int minZoom, int maxZoom, DownloadListener listener) {
        new Thread(() -> {
            for (Region region : regions) {
                downloadRegion(region, minZoom, maxZoom, new DownloadListener() {
                    @Override
                    public void onStart(int totalTiles) {
                        if (listener != null) listener.onStart(totalTiles);
                    }

                    @Override
                    public void onProgress(int downloaded, int zoomLevel) {
                        if (listener != null) listener.onProgress(downloaded, zoomLevel);
                    }

                    @Override
                    public void onComplete() {
                        if (listener != null) listener.onComplete();
                    }

                    @Override
                    public void onError(int errorCount) {
                        if (listener != null) listener.onError(errorCount);
                    }

                    @Override
                    public void onDownloadStarted() {
                        if (listener != null) listener.onDownloadStarted();
                    }
                });

                // Пауза между скачиваниями
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    /**
     * Получает размер кэша офлайн карт
     */
    public long getCacheSize() {
        File cacheDir = Configuration.getInstance().getOsmdroidTileCache();
        return getFolderSize(cacheDir);
    }

    /**
     * Очищает кэш офлайн карт
     */
    public void clearCache() {
        try {
            File cacheDir = Configuration.getInstance().getOsmdroidTileCache();
            deleteDirectory(cacheDir);
            cacheDir.mkdirs();
            Toast.makeText(context, "🗑️ Кэш очищен", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "❌ Ошибка очистки кэша", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Проверяет доступность внешнего хранилища
     */
    private boolean isExternalStorageWritable() {
        String state = Environment.getExternalStorageState();
        return Environment.MEDIA_MOUNTED.equals(state);
    }

    /**
     * Вычисляет размер папки
     */
    private long getFolderSize(File directory) {
        long length = 0;
        if (directory != null && directory.exists()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile()) {
                        length += file.length();
                    } else {
                        length += getFolderSize(file);
                    }
                }
            }
        }
        return length;
    }

    /**
     * Удаляет директорию рекурсивно
     */
    private void deleteDirectory(File directory) {
        if (directory != null && directory.exists()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteDirectory(file);
                    } else {
                        file.delete();
                    }
                }
            }
        }
    }

    /**
     * Форматирует размер в читаемый вид
     */
    public static String formatSize(long size) {
        if (size < 1024) return size + " B";
        int z = (63 - Long.numberOfLeadingZeros(size)) / 10;
        return String.format("%.1f %sB", (double) size / (1L << (z * 10)), " KMGTPE".charAt(z));
    }

    /**
     * Интерфейс для отслеживания прогресса скачивания
     */
    public interface DownloadListener {
        void onStart(int totalTiles);
        void onProgress(int downloaded, int zoomLevel);
        void onComplete();
        void onError(int errorCount);
        void onDownloadStarted();
    }

    /**
     * Рекомендуемые настройки скачивания для разных сценариев
     */
    public static class DownloadPresets {
        // Быстрое скачивание (только основные дороги)
        public static final int QUICK_MIN_ZOOM = 10;
        public static final int QUICK_MAX_ZOOM = 13;

        // Стандартное скачивание (навигация по городу)
        public static final int STANDARD_MIN_ZOOM = 10;
        public static final int STANDARD_MAX_ZOOM = 16;

        // Детальное скачивание (пешие прогулки)
        public static final int DETAILED_MIN_ZOOM = 10;
        public static final int DETAILED_MAX_ZOOM = 18;

        // Региональное скачивание (весь регион)
        public static final int REGIONAL_MIN_ZOOM = 7;
        public static final int REGIONAL_MAX_ZOOM = 14;
    }
}