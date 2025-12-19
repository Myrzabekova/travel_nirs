package com.example.kyrgyzstantravelguide.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.example.kyrgyzstantravelguide.R;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Загружаем картинку баннера
        ImageView bannerImage = view.findViewById(R.id.banner_image);

        // 🖼️ ЗАМЕНИТЕ URL НА ВАШУ КАРТИНКУ КЫРГЫЗСТАНА ⬇️
        // Например: горы, Иссык-Куль, природа Кыргызстана
        String bannerUrl = "https://eurasia.travel/wp-content/uploads/2024/09/summer-in-Kyrgyzstan-1024x682.jpg";

        Glide.with(this)
                .load(bannerUrl)
                .centerCrop()
                .into(bannerImage);
    }
}