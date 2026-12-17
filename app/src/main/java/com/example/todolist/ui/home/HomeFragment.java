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

        applyHomeTheme(view);


        // MENU
        btnMenu.setOnClickListener(v -> {

            if (getActivity() instanceof MainActivity) {

                ((MainActivity) getActivity())
                        .openDrawer();
            }
        });


        // FOCUS
        btnFocusDay.setOnClickListener(v -> {

            if (getActivity() instanceof MainActivity) {

                ((MainActivity) getActivity())
                        .changeProductivityTheme(
                                ThemeManager.FOCUS
                        );
            }
        });


        // CALM
        btnCalmDay.setOnClickListener(v -> {

            if (getActivity() instanceof MainActivity) {

                ((MainActivity) getActivity())
                        .changeProductivityTheme(
                                ThemeManager.CALM
                        );
            }
        });


        // PRODUCTIVE
        btnProductiveDay.setOnClickListener(v -> {

            if (getActivity() instanceof MainActivity) {

                ((MainActivity) getActivity())
                        .changeProductivityTheme(
                                ThemeManager.PRODUCTIVE
                        );
            }
        });
    }


    // ---------------------------------------------------------
    // Apply theme to Home screen
    // ---------------------------------------------------------


    private void applyHomeTheme(View view) {

        boolean isLight =
                TaskRepository.getInstance(requireContext()).isLightMode();

        String theme =
                ThemeManager.getCurrentTheme(requireContext());

        int accentColor;

        switch (theme) {

            case ThemeManager.CALM:

                accentColor = Color.rgb(67, 160, 71);

                break;

            case ThemeManager.PRODUCTIVE:

                accentColor = Color.rgb(30, 136, 229);

                break;

            case ThemeManager.FOCUS:

            default:

                accentColor = Color.rgb(229, 57, 53);

                break;
        }


        // ---------------------------------------------------------
        // LIGHT MODE
        // ---------------------------------------------------------

        if (isLight) {

            // Whole Home background
            view.setBackgroundColor(
                    getResources().getColor(R.color.bg)
            );


            // Greeting card
            View greetingCard =
                    view.findViewById(R.id.txtGreeting)
                            .getParent() instanceof View
                            ? (View) view.findViewById(R.id.txtGreeting)
                            .getParent()
                            : null;

            if (greetingCard != null) {

                greetingCard.setBackground(
                        createRoundedBackground(
                                Color.rgb(229, 217, 255),
                                20
                        )
                );
            }


            // Focus / Calm / Productive cards
            applyOptionBackground(
                    view.findViewById(R.id.btnFocusDay),
                    true
            );

            applyOptionBackground(
                    view.findViewById(R.id.btnCalmDay),
                    true
            );

            applyOptionBackground(
                    view.findViewById(R.id.btnProductiveDay),
                    true
            );


            // Response box
            TextView txtResponse =
                    view.findViewById(R.id.txtResponse);

            if (txtResponse != null) {

                txtResponse.setBackground(
                        createRoundedBackground(
                                Color.rgb(237, 229, 255),
                                16
                        )
                );

                txtResponse.setTextColor(
                        getResources().getColor(R.color.text)
                );
            }


            // Menu icon
            ImageView btnMenu =
                    view.findViewById(R.id.btnMenu);

            if (btnMenu != null) {

                btnMenu.setColorFilter(
                        getResources().getColor(R.color.text)
                );
            }

        }
        // ---------------------------------------------------------
        // DARK MODE
        // ---------------------------------------------------------

        else {

            // Whole Home background
            view.setBackgroundColor(Color.BLACK);


            // Greeting card
            View greetingCard =
                    view.findViewById(R.id.txtGreeting)
                            .getParent() instanceof View
                            ? (View) view.findViewById(R.id.txtGreeting)
                            .getParent()
                            : null;

            if (greetingCard != null) {

                greetingCard.setBackground(
                        createRoundedBackground(
                                accentColor,
                                20
                        )
                );
            }


            // Focus / Calm / Productive cards
            applyOptionBackground(
                    view.findViewById(R.id.btnFocusDay),
                    false
            );

            applyOptionBackground(
                    view.findViewById(R.id.btnCalmDay),
                    false
            );

            applyOptionBackground(
                    view.findViewById(R.id.btnProductiveDay),
                    false
            );


            // Response box
            TextView txtResponse =
                    view.findViewById(R.id.txtResponse);

            if (txtResponse != null) {

                txtResponse.setBackground(
                        createRoundedBackground(
                                Color.rgb(25, 25, 25),
                                16
                        )
                );

                txtResponse.setTextColor(Color.WHITE);
            }


            // Menu icon
            ImageView btnMenu =
                    view.findViewById(R.id.btnMenu);

            if (btnMenu != null) {

                btnMenu.setColorFilter(Color.WHITE);
            }
        }
    }


    private void applyOptionBackground(View view, boolean isLight) {

        if (view == null) {
            return;
        }

        int color;

        if (isLight) {

            color = Color.rgb(240, 237, 250);

        } else {

            color = Color.rgb(26, 26, 26);
        }

        view.setBackground(
                createRoundedBackground(
                        color,
                        12
                )
        );
    }


    private GradientDrawable createRoundedBackground(
            int color,
            float radiusDp
    ) {

        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(color);

        float density =
                getResources()
                        .getDisplayMetrics()
                        .density;

        drawable.setCornerRadius(
                radiusDp * density
        );

        return drawable;
    }
}