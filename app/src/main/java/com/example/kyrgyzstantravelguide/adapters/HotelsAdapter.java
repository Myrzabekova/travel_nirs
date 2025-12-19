package com.example.kyrgyzstantravelguide.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.kyrgyzstantravelguide.R;
import com.example.kyrgyzstantravelguide.models.Hotel;
import java.util.List;

public class HotelsAdapter extends RecyclerView.Adapter<HotelsAdapter.HotelViewHolder> {

    private List<Hotel> hotelsList;
    private Context context;

    public HotelsAdapter(List<Hotel> hotelsList, Context context) {
        this.hotelsList = hotelsList;
        this.context = context;
    }

    @NonNull
    @Override
    public HotelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hotel, parent, false);
        return new HotelViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HotelViewHolder holder, int position) {
        Hotel hotel = hotelsList.get(position);

        holder.hotelName.setText(hotel.getName());
        holder.hotelDescription.setText(hotel.getDescription());
        holder.hotelLocation.setText("📍 " + hotel.getLocation());
        holder.hotelRating.setText(hotel.getRating());
        holder.hotelPrice.setText("💰 " + hotel.getPriceRange());

        // Загружаем картинку
        Glide.with(context)
                .load(hotel.getImageUrl())
                .placeholder(R.color.background_light)
                .centerCrop()
                .into(holder.hotelImage);

        // Кнопка Instagram
        holder.btnInstagram.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(hotel.getInstagramUrl()));
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return hotelsList.size();
    }

    static class HotelViewHolder extends RecyclerView.ViewHolder {
        ImageView hotelImage;
        TextView hotelName;
        TextView hotelDescription;
        TextView hotelLocation;
        TextView hotelRating;
        TextView hotelPrice;
        Button btnInstagram;

        public HotelViewHolder(@NonNull View itemView) {
            super(itemView);
            hotelImage = itemView.findViewById(R.id.hotel_image);
            hotelName = itemView.findViewById(R.id.hotel_name);
            hotelDescription = itemView.findViewById(R.id.hotel_description);
            hotelLocation = itemView.findViewById(R.id.hotel_location);
            hotelRating = itemView.findViewById(R.id.hotel_rating);
            hotelPrice = itemView.findViewById(R.id.hotel_price);
            btnInstagram = itemView.findViewById(R.id.btn_instagram);
        }
    }
}