package com.example.kyrgyzstantravelguide.adapters;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.kyrgyzstantravelguide.R;
import com.example.kyrgyzstantravelguide.fragments.MapFragment;
import com.example.kyrgyzstantravelguide.models.Tour;
import java.util.List;

public class ToursAdapter extends RecyclerView.Adapter<ToursAdapter.ViewHolder> {

    private List<Tour> toursList;
    private Context context;

    public ToursAdapter(List<Tour> toursList, Context context) {
        this.toursList = toursList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tour, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Tour tour = toursList.get(position);

        holder.name.setText(tour.getName());
        holder.description.setText(tour.getDescription());
        holder.location.setText(tour.getLocation());
        holder.difficulty.setText(tour.getDifficulty());
        holder.duration.setText(tour.getDuration());

        // Загружаем фото
        Glide.with(context)
                .load(tour.getImageUrl())
                .placeholder(R.drawable.placeholder_image)
                .into(holder.image);

        // Показываем иконку карты только если есть координаты
        if (tour.getLatitude() != 0.0 && tour.getLongitude() != 0.0) {
            holder.mapIcon.setVisibility(View.VISIBLE);

            // КЛИК НА ИКОНКУ КАРТЫ — открываем MapFragment
            holder.mapIcon.setOnClickListener(v -> {
                MapFragment mapFragment = new MapFragment();

                // Передаём координаты и название тура
                Bundle bundle = new Bundle();
                bundle.putDouble("latitude", tour.getLatitude());
                bundle.putDouble("longitude", tour.getLongitude());
                bundle.putString("tour_name", tour.getName());
                mapFragment.setArguments(bundle);

                // Открываем фрагмент в MainActivity
                FragmentManager fragmentManager = ((AppCompatActivity) context).getSupportFragmentManager();
                fragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, mapFragment)  // R.id.fragment_container — ID твоего контейнера в activity_main.xml
                        .addToBackStack(null)  // Добавляем в стек, чтобы можно было вернуться назад
                        .commit();
            });
        } else {
            holder.mapIcon.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return toursList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, description, location, difficulty, duration;
        ImageView image, mapIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tour_name);
            description = itemView.findViewById(R.id.tour_description);
            location = itemView.findViewById(R.id.tour_location);
            difficulty = itemView.findViewById(R.id.tour_difficulty);
            duration = itemView.findViewById(R.id.tour_duration);
            image = itemView.findViewById(R.id.tour_image);
            mapIcon = itemView.findViewById(R.id.map_icon);
        }
    }
}