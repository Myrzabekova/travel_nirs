package com.example.kyrgyzstantravelguide;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.kyrgyzstantravelguide.fragments.HomeFragment;
import com.example.kyrgyzstantravelguide.fragments.ToursFragment;
import com.example.kyrgyzstantravelguide.fragments.HotelsFragment;
import com.example.kyrgyzstantravelguide.fragments.RestaurantsFragment;
import com.example.kyrgyzstantravelguide.fragments.EventsFragment;
import com.example.kyrgyzstantravelguide.fragments.MapFragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_home) selectedFragment = new HomeFragment();
            else if (id == R.id.nav_tours) selectedFragment = new ToursFragment();
            else if (id == R.id.nav_hotels) selectedFragment = new HotelsFragment();
            else if (id == R.id.nav_restaurants) selectedFragment = new RestaurantsFragment();  // Добавлено
            else if (id == R.id.nav_events) selectedFragment = new EventsFragment();
            else if (id == R.id.nav_map) selectedFragment = new MapFragment();

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
                return true;
            }
            return false;
        });
    }
}