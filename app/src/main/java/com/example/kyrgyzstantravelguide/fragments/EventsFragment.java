package com.example.kyrgyzstantravelguide.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.kyrgyzstantravelguide.R;
import com.example.kyrgyzstantravelguide.adapters.EventsAdapter;
import com.example.kyrgyzstantravelguide.models.Event;
import java.util.ArrayList;
import java.util.List;

public class EventsFragment extends Fragment {

    private RecyclerView recyclerView;
    private EventsAdapter adapter;
    private List<Event> eventsList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_events, container, false);

        recyclerView = view.findViewById(R.id.events_recycler_view);

        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            eventsList = getEventsList();
            adapter = new EventsAdapter(eventsList, getContext());
            recyclerView.setAdapter(adapter);
        } else {
            Toast.makeText(getContext(), "Ошибка загрузки", Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    private List<Event> getEventsList() {
        List<Event> events = new ArrayList<>();

        events.add(new Event(
                "Новогодняя ярмарка",
                "Традиционный новогодний базар с сувенирами.",
                "20-31 декабря 2025",
                "10:00 - 22:00",
                "Площадь Ала-Тоо",
                "Праздник"
        ));

        events.add(new Event(
                "Фестиваль национальной кухни",
                "Попробуйте традиционные блюда кыргызской кухни.",
                "15 декабря 2025",
                "12:00 - 20:00",
                "ТРЦ Вефа Центр",
                "Гастрономия"
        ));

        return events;
    }
}