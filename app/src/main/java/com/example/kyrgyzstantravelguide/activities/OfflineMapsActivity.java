package com.example.kyrgyzstantravelguide.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.kyrgyzstantravelguide.R;
import com.example.kyrgyzstantravelguide.utils.KyrgyzstanOfflineMapManager;
import java.util.ArrayList;
import java.util.List;

/**
 * Активити для управления офлайн картами Кыргызстана
 */
public class OfflineMapsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RegionAdapter adapter;
    private TextView tvCacheSize;
    private Button btnClearCache;
    private KyrgyzstanOfflineMapManager offlineManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offline_maps);

        // Инициализация
        recyclerView = findViewById(R.id.recycler_regions);
        tvCacheSize = findViewById(R.id.tv_cache_size);
        btnClearCache = findViewById(R.id.btn_clear_cache);

        // Настройка RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<RegionItem> regions = createRegionList();
        adapter = new RegionAdapter(regions);
        recyclerView.setAdapter(adapter);

        // Обновляем размер кэша
        updateCacheSize();

        // Очистка кэша
        btnClearCache.setOnClickListener(v -> {
            if (offlineManager != null) {
                offlineManager.clearCache();
                updateCacheSize();
            }
        });
    }

    private List<RegionItem> createRegionList() {
        List<RegionItem> regions = new ArrayList<>();

        regions.add(new RegionItem(
                KyrgyzstanOfflineMapManager.Region.BISHKEK,
                "🏛️ Бишкек",
                "Столица, ~50 MB",
                "Центр города, проспекты, парки"
        ));

        regions.add(new RegionItem(
                KyrgyzstanOfflineMapManager.Region.ISSYK_KUL,
                "🌊 Иссык-Куль",
                "Весь регион, ~200 MB",
                "Озеро, пляжи, горы вокруг"
        ));

        regions.add(new RegionItem(
                KyrgyzstanOfflineMapManager.Region.OSH,
                "🕌 Ош",
                "Южная столица, ~40 MB",
                "Город, Сулайман-Тоо"
        ));

        regions.add(new RegionItem(
                KyrgyzstanOfflineMapManager.Region.KARAKOL,
                "🏔️ Каракол",
                "Горный город, ~30 MB",
                "Город, горные маршруты"
        ));

        regions.add(new RegionItem(
                KyrgyzstanOfflineMapManager.Region.ALA_ARCHA,
                "🌲 Ала-Арча",
                "Нац. парк, ~20 MB",
                "Ущелье, тропы, водопады"
        ));

        regions.add(new RegionItem(
                KyrgyzstanOfflineMapManager.Region.CHOLPON_ATA,
                "🏖️ Чолпон-Ата",
                "Курорт, ~25 MB",
                "Пляжи, набережная"
        ));

        regions.add(new RegionItem(
                KyrgyzstanOfflineMapManager.Region.SONG_KUL,
                "🐎 Сон-Куль",
                "Высокогорье, ~15 MB",
                "Озеро, юрточные лагеря"
        ));

        regions.add(new RegionItem(
                KyrgyzstanOfflineMapManager.Region.NARYN,
                "🏞️ Нарын",
                "Центр, ~30 MB",
                "Город, долины"
        ));

        regions.add(new RegionItem(
                KyrgyzstanOfflineMapManager.Region.JALALABAD,
                "🌳 Джалал-Абад",
                "Город, ~35 MB",
                "Город, окрестности"
        ));

        regions.add(new RegionItem(
                KyrgyzstanOfflineMapManager.Region.FULL_KYRGYZSTAN,
                "🇰🇬 Весь Кыргызстан",
                "Страна, ~1.5 GB",
                "Полная карта республики"
        ));

        return regions;
    }

    private void updateCacheSize() {
        if (offlineManager != null) {
            long size = offlineManager.getCacheSize();
            String formatted = KyrgyzstanOfflineMapManager.formatSize(size);
            tvCacheSize.setText("Занято: " + formatted);
        }
    }

    // Адаптер для списка регионов
    class RegionAdapter extends RecyclerView.Adapter<RegionAdapter.RegionViewHolder> {

        private List<RegionItem> regions;

        RegionAdapter(List<RegionItem> regions) {
            this.regions = regions;
        }

        @NonNull
        @Override
        public RegionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_offline_region, parent, false);
            return new RegionViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RegionViewHolder holder, int position) {
            RegionItem item = regions.get(position);

            holder.tvName.setText(item.name);
            holder.tvSize.setText(item.size);
            holder.tvDescription.setText(item.description);
            holder.progressBar.setVisibility(View.GONE);

            holder.btnDownload.setOnClickListener(v -> {
                holder.progressBar.setVisibility(View.VISIBLE);
                holder.btnDownload.setEnabled(false);
                holder.btnDownload.setText("⏳ Скачивание...");

                offlineManager.downloadRegion(
                        item.region,
                        KyrgyzstanOfflineMapManager.DownloadPresets.STANDARD_MIN_ZOOM,
                        KyrgyzstanOfflineMapManager.DownloadPresets.STANDARD_MAX_ZOOM,
                        new KyrgyzstanOfflineMapManager.DownloadListener() {
                            @Override
                            public void onStart(int totalTiles) {
                                runOnUiThread(() -> {
                                    holder.progressBar.setMax(totalTiles);
                                    holder.tvSize.setText("0 / " + totalTiles + " тайлов");
                                });
                            }

                            @Override
                            public void onProgress(int downloaded, int zoomLevel) {
                                runOnUiThread(() -> {
                                    holder.progressBar.setProgress(downloaded);
                                    holder.tvSize.setText(downloaded + " / " + holder.progressBar.getMax() + " тайлов");
                                });
                            }

                            @Override
                            public void onComplete() {
                                runOnUiThread(() -> {
                                    holder.progressBar.setVisibility(View.GONE);
                                    holder.btnDownload.setEnabled(true);
                                    holder.btnDownload.setText("✅ Скачано");
                                    holder.tvSize.setText(item.size + " ✓");
                                    updateCacheSize();
                                });
                            }

                            @Override
                            public void onError(int errorCount) {
                                runOnUiThread(() -> {
                                    holder.progressBar.setVisibility(View.GONE);
                                    holder.btnDownload.setEnabled(true);
                                    holder.btnDownload.setText("🔄 Повторить");
                                    holder.tvSize.setText("Ошибка: " + errorCount);
                                });
                            }

                            @Override
                            public void onDownloadStarted() {
                                runOnUiThread(() -> {
                                    holder.btnDownload.setText("⏳ Загрузка...");
                                });
                            }
                        });
            });
        }

        @Override
        public int getItemCount() {
            return regions.size();
        }

        class RegionViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvSize, tvDescription;
            Button btnDownload;
            ProgressBar progressBar;

            RegionViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tv_region_name);
                tvSize = itemView.findViewById(R.id.tv_region_size);
                tvDescription = itemView.findViewById(R.id.tv_region_description);
                btnDownload = itemView.findViewById(R.id.btn_download_region);
                progressBar = itemView.findViewById(R.id.progress_download);
            }
        }
    }

    // Класс для хранения информации о регионе
    static class RegionItem {
        KyrgyzstanOfflineMapManager.Region region;
        String name;
        String size;
        String description;

        RegionItem(KyrgyzstanOfflineMapManager.Region region, String name, String size, String description) {
            this.region = region;
            this.name = name;
            this.size = size;
            this.description = description;
        }
    }
}