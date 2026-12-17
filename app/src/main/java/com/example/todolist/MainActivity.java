package com.example.todolist;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.todolist.data.TaskRepository;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavController navController;

    private ImageButton btnHome, btnTask, btnCalendar, btnReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        applySavedTheme();

        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawerLayout);
        btnHome = findViewById(R.id.btnHome);
        btnTask = findViewById(R.id.btnTask);
        btnCalendar = findViewById(R.id.btnCalendar);
        btnReport = findViewById(R.id.btnReport);

        ImageButton btnAddCenter = findViewById(R.id.btnAddCenter);
        Switch switchTheme = findViewById(R.id.switchTheme);

        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.navHostFragment);

        navController = navHostFragment.getNavController();

        // Keep bottom-bar highlight in sync with navigation
        navController.addOnDestinationChangedListener(
                (controller, destination, args) -> {

                    int id = destination.getId();

                    if (id == R.id.homeFragment) {
                        selectButton(btnHome);

                    } else if (id == R.id.taskFragment) {
                        selectButton(btnTask);

                    } else if (id == R.id.calendarFragment) {
                        selectButton(btnCalendar);

                    } else if (id == R.id.reportFragment) {
                        selectButton(btnReport);

                    } else {
                        resetSelection();
                    }

                    // Apply the selected productivity theme
                    applyCurrentProductivityTheme();
                }
        );

        btnHome.setOnClickListener(
                v -> navController.navigate(R.id.homeFragment)
        );

        btnTask.setOnClickListener(
                v -> navController.navigate(R.id.taskFragment)
        );

        btnCalendar.setOnClickListener(
                v -> navController.navigate(R.id.calendarFragment)
        );

        btnReport.setOnClickListener(
                v -> navController.navigate(R.id.reportFragment)
        );

        btnAddCenter.setOnClickListener(
                v -> navController.navigate(R.id.addFragment)
        );

        // Existing light/dark switch
        boolean isLight =
                TaskRepository.getInstance(this).isLightMode();

        switchTheme.setChecked(isLight);

        switchTheme.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    TaskRepository.getInstance(this)
                            .setLightMode(isChecked);

                    AppCompatDelegate.setDefaultNightMode(
                            isChecked
                                    ? AppCompatDelegate.MODE_NIGHT_NO
                                    : AppCompatDelegate.MODE_NIGHT_YES
                    );

                    recreate();
                }
        );

        // Apply theme when the activity first opens
        applyCurrentProductivityTheme();
    }

    // ---------------------------------------------------------
    // Saved light/dark mode
    // ---------------------------------------------------------

    private void applySavedTheme() {

        boolean isLight =
                TaskRepository.getInstance(this).isLightMode();

        AppCompatDelegate.setDefaultNightMode(
                isLight
                        ? AppCompatDelegate.MODE_NIGHT_NO
                        : AppCompatDelegate.MODE_NIGHT_YES
        );
    }

    // ---------------------------------------------------------
    // Drawer
    // ---------------------------------------------------------

    public void openDrawer() {
        drawerLayout.openDrawer(Gravity.LEFT);
    }

    // ---------------------------------------------------------
    // Bottom navigation
    // ---------------------------------------------------------

    private void selectButton(ImageButton selected) {

        resetSelection();

        selected.setBackgroundResource(
                R.drawable.nav_selected_bg
        );
    }

    private void resetSelection() {

        btnHome.setBackgroundColor(Color.TRANSPARENT);
        btnTask.setBackgroundColor(Color.TRANSPARENT);
        btnCalendar.setBackgroundColor(Color.TRANSPARENT);
        btnReport.setBackgroundColor(Color.TRANSPARENT);
    }

    // ---------------------------------------------------------
    // Productivity Theme
    // ---------------------------------------------------------

    public void changeProductivityTheme(String theme) {

        ThemeManager.setTheme(this, theme);

        // Black system bars for all three themes
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        // Recreate so every Fragment gets the new theme
        recreate();
    }

    // ---------------------------------------------------------
    // Apply current productivity theme
    // ---------------------------------------------------------

    private void applyCurrentProductivityTheme() {

        boolean isLight =
                TaskRepository.getInstance(this).isLightMode();

        int accentColor;
        int backgroundColor;
        int primaryTextColor;
        int secondaryTextColor;

        if (isLight) {

            // Light Mode
            accentColor = getColor(R.color.accent);
            backgroundColor = getColor(R.color.bg);
            primaryTextColor = getColor(R.color.text);
            secondaryTextColor = getColor(R.color.text_secondary);

        } else {

            // Dark Mode
            accentColor =
                    ThemeManager.getAccentColor(this);

            backgroundColor =
                    ThemeManager.getBackgroundColor(this);

            primaryTextColor =
                    ThemeManager.getPrimaryTextColor(this);

            secondaryTextColor =
                    ThemeManager.getSecondaryTextColor(this);
        }

        // System bars
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        // Main Activity background
        View root =
                findViewById(android.R.id.content);

        if (root != null) {
            root.setBackgroundColor(backgroundColor);
        }

        // Theme activity views
        if (drawerLayout != null) {

            applyThemeToView(
                    drawerLayout,
                    accentColor,
                    backgroundColor,
                    primaryTextColor,
                    secondaryTextColor
            );
        }
    }
    // ---------------------------------------------------------
    // Apply colors recursively
    // ---------------------------------------------------------

    private void applyThemeToView(
            View view,
            int accentColor,
            int backgroundColor,
            int primaryTextColor,
            int secondaryTextColor
    ) {

        if (view == null) {
            return;
        }

        // Text
        if (view instanceof TextView) {

            TextView textView = (TextView) view;

            boolean isLight =
                    TaskRepository.getInstance(this).isLightMode();

            if (isLight) {
                textView.setTextColor(
                        getColor(R.color.text)
                );
            } else {
                textView.setTextColor(primaryTextColor);
            }

            // Buttons use the accent color
            if (view instanceof android.widget.Button) {

                textView.setBackgroundTintList(
                        ColorStateList.valueOf(accentColor)
                );
            }
        }

        // Image buttons/icons
        if (view instanceof ImageButton) {

            ImageButton imageButton =
                    (ImageButton) view;

            imageButton.setImageTintList(
                    ColorStateList.valueOf(primaryTextColor)
            );
        }

        // Switch
        if (view instanceof Switch) {

            Switch switchView =
                    (Switch) view;

            switchView.setThumbTintList(
                    ColorStateList.valueOf(accentColor)
            );

            switchView.setTrackTintList(
                    ColorStateList.valueOf(
                            secondaryTextColor
                    )
            );
        }

        // Recursively theme child views
        if (view instanceof ViewGroup) {

            ViewGroup group =
                    (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {

                applyThemeToView(
                        group.getChildAt(i),
                        accentColor,
                        backgroundColor,
                        primaryTextColor,
                        secondaryTextColor
                );
            }
        }
    }
}