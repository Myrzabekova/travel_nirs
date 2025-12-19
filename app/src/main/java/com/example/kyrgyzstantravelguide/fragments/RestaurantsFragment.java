package com.example.kyrgyzstantravelguide.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.kyrgyzstantravelguide.R;
import com.example.kyrgyzstantravelguide.adapters.RestaurantsAdapter;
import com.example.kyrgyzstantravelguide.models.Restaurant;
import java.util.ArrayList;
import java.util.List;

public class RestaurantsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_restaurants, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.restaurants_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        List<Restaurant> restaurantsList = getRestaurantsList();
        RestaurantsAdapter adapter = new RestaurantsAdapter(restaurantsList, getContext());
        recyclerView.setAdapter(adapter);

        return view;
    }

    private List<Restaurant> getRestaurantsList() {
        List<Restaurant> restaurants = new ArrayList<>();

        restaurants.add(new Restaurant(
                "Faiza",
                "Бешбармак, лагман.",
                "Тоголок Молдо 54, Бишкек",
                "Кыргызская",
                "4.7 ⭐",
                "500–1500 сом",
                "https://images.unsplash.com/photo-1555396273-367ea4eb4db5",
                "https://instagram.com/faiza_restaurant",
                42.8765, 74.6070
        ));

        restaurants.add(new Restaurant(
                "Navat",
                "Плов, шашлык.",
                "Киевская 121, Бишкек",
                "Центральноазиатская",
                "4.6 ⭐",
                "600–1800 сом",
                "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4",
                "https://instagram.com/navat_restaurant",
                42.8760, 74.6050
        ));

        restaurants.add(new Restaurant(
                "Tubeteika",
                "Домашняя кухня.",
                "Московская 189, Бишкек",
                "Кыргызская",
                "4.5 ⭐",
                "400–1200 сом",
                "https://images.unsplash.com/photo-1414235077428-338989a2e8c0",
                "https://instagram.com/tubeteika_cafe",
                42.8750, 74.6100
        ));

        restaurants.add(new Restaurant(
                "Adriano Pizza",
                "Итальянская.",
                "Абдрахманова 176, Бишкек",
                "Итальянская",
                "4.5 ⭐",
                "700–2000 сом",
                "https://images.unsplash.com/photo-1513104890138-7c749659a591",
                "https://instagram.com/adriano_kg",
                42.8800, 74.6000
        ));

        return restaurants;
    }
}