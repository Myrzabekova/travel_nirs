package com.example.kyrgyzstantravelguide.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.kyrgyzstantravelguide.R;
import com.example.kyrgyzstantravelguide.models.Restaurant;
import java.util.List;

public class RestaurantsAdapter extends RecyclerView.Adapter<RestaurantsAdapter.ViewHolder> {

    private List<Restaurant> restaurantsList;
    private Context context;

    public RestaurantsAdapter(List<Restaurant> restaurantsList, Context context) {
        this.restaurantsList = restaurantsList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_restaurant, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Restaurant restaurant = restaurantsList.get(position);

        holder.name.setText(restaurant.getName());
        holder.description.setText(restaurant.getDescription());
        holder.address.setText("📍 " + restaurant.getAddress());
        holder.cuisine.setText(restaurant.getCuisine());
        holder.rating.setText(restaurant.getRating());
        holder.priceRange.setText(restaurant.getPriceRange());

        Glide.with(context)
                .load(restaurant.getImageUrl())
                .placeholder(R.drawable.placeholder_image)
                .into(holder.image);

        // Клик на Instagram-иконку
        holder.instagram.setOnClickListener(v -> {
            String uri = restaurant.getInstagramUrl();
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uri)));
        });
    }

    @Override
    public int getItemCount() {
        return restaurantsList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, description, address, cuisine, rating, priceRange;
        ImageView image, instagram;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.restaurant_name);
            description = itemView.findViewById(R.id.restaurant_description);
            address = itemView.findViewById(R.id.restaurant_address);
            cuisine = itemView.findViewById(R.id.restaurant_cuisine);
            rating = itemView.findViewById(R.id.restaurant_rating);
            priceRange = itemView.findViewById(R.id.restaurant_price);
            image = itemView.findViewById(R.id.restaurant_image);
            instagram = itemView.findViewById(R.id.restaurant_instagram);
        }
    }
}