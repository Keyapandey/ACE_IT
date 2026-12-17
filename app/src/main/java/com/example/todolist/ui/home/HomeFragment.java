package com.example.todolist.ui.home;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.todolist.MainActivity;
import com.example.todolist.R;
import com.example.todolist.ThemeManager;
import com.example.todolist.data.TaskRepository;

public class HomeFragment extends Fragment {

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(
                R.layout.fragment_home,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {

        super.onViewCreated(view, savedInstanceState);

        ImageView btnMenu =
                view.findViewById(R.id.btnMenu);

        LinearLayout btnFocusDay =
                view.findViewById(R.id.btnFocusDay);

        LinearLayout btnCalmDay =
                view.findViewById(R.id.btnCalmDay);

        LinearLayout btnProductiveDay =
                view.findViewById(R.id.btnProductiveDay);

        TextView txtResponse =
                view.findViewById(R.id.txtResponse);

        /*
         * IMPORTANT:
         * Do NOT call ThemeManager.applyTheme(view) here.
         * It was creating black rectangles behind TextViews.
         */


        // MENU
        btnMenu.setOnClickListener(v -> {

            if (getActivity() instanceof MainActivity) {

                ((MainActivity) getActivity())
                        .openDrawer();
            }
        });


        // MOOD BOXES
        btnFocusDay.setOnClickListener(v ->
                ((MainActivity) requireActivity())
                        .playMoodTransition(v, ThemeManager.FOCUS));

        btnCalmDay.setOnClickListener(v ->
                ((MainActivity) requireActivity())
                        .playMoodTransition(v, ThemeManager.CALM));

        btnProductiveDay.setOnClickListener(v ->
                ((MainActivity) requireActivity())
                        .playMoodTransition(v, ThemeManager.PRODUCTIVE));

        // Tap outside the mood boxes: back to purple
        view.findViewById(R.id.homeContent).setOnClickListener(v -> {

            if (!ThemeManager.getCurrentTheme(requireContext()).equals("default")
                    && getActivity() instanceof MainActivity) {

                ((MainActivity) getActivity())
                        .changeProductivityTheme("default");
            }
        });
    }

}



