package com.example.todolist;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.todolist.data.TaskRepository;

public class ThemeManager {

    // ---------------------------------------------------------
    // Theme names
    // ---------------------------------------------------------

    public static final String FOCUS = TaskRepository.THEME_FOCUS;
    public static final String CALM = TaskRepository.THEME_CALM;
    public static final String PRODUCTIVE = TaskRepository.THEME_PRODUCTIVE;


    // ---------------------------------------------------------
    // Current theme
    // ---------------------------------------------------------

    public static String getCurrentTheme(Context context) {
        return TaskRepository
                .getInstance(context)
                .getProductivityTheme();
    }


    public static void setTheme(Context context, String theme) {
        TaskRepository
                .getInstance(context)
                .setProductivityTheme(theme);
    }


    // ---------------------------------------------------------
    // Main colors
    // ---------------------------------------------------------

    public static int getBackgroundColor(Context context) {
        return Color.BLACK;
    }


    public static int getSurfaceColor(Context context) {
        return Color.rgb(17, 17, 17);
    }


    public static int getAccentColor(Context context) {

        String theme = getCurrentTheme(context);

        switch (theme) {

            case CALM:
                return Color.rgb(67, 160, 71);       // Green

            case PRODUCTIVE:
                return Color.rgb(30, 136, 229);      // Blue

            case FOCUS:
            default:
                return Color.rgb(229, 57, 53);       // Red
        }
    }


    public static int getPrimaryTextColor(Context context) {
        return Color.WHITE;
    }


    public static int getSecondaryTextColor(Context context) {
        return Color.rgb(190, 190, 190);
    }


    // ---------------------------------------------------------
    // Apply theme to an entire view tree
    // ---------------------------------------------------------

    public static void applyTheme(Context context, View root) {

        if (root == null) {
            return;
        }

        int backgroundColor = getBackgroundColor(context);
        int surfaceColor = getSurfaceColor(context);
        int accentColor = getAccentColor(context);
        int primaryTextColor = getPrimaryTextColor(context);
        int secondaryTextColor = getSecondaryTextColor(context);


        // -----------------------------------------------------
        // Root / normal backgrounds
        // -----------------------------------------------------

        if (root.getBackground() == null) {
            root.setBackgroundColor(backgroundColor);
        }


        // -----------------------------------------------------
        // Text
        // -----------------------------------------------------

        if (root instanceof TextView) {

            TextView textView = (TextView) root;

            textView.setTextColor(primaryTextColor);
        }


        // -----------------------------------------------------
        // Image buttons
        // -----------------------------------------------------

        if (root instanceof ImageButton) {

            ImageButton button = (ImageButton) root;

            button.setImageTintList(
                    ColorStateList.valueOf(primaryTextColor)
            );
        }


        // -----------------------------------------------------
        // Image views
        // -----------------------------------------------------

        if (root instanceof ImageView) {

            ImageView imageView = (ImageView) root;

            imageView.setImageTintList(
                    ColorStateList.valueOf(primaryTextColor)
            );
        }


        // -----------------------------------------------------
        // Child views
        // -----------------------------------------------------

        if (root instanceof ViewGroup) {

            ViewGroup group = (ViewGroup) root;

            for (int i = 0; i < group.getChildCount(); i++) {

                View child = group.getChildAt(i);

                applyTheme(context, child);
            }
        }
    }


    // ---------------------------------------------------------
    // Create an accent background
    // ---------------------------------------------------------

    public static GradientDrawable createAccentBackground(
            Context context,
            float radius
    ) {

        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(getAccentColor(context));

        drawable.setCornerRadius(radius);

        return drawable;
    }


    // ---------------------------------------------------------
    // Apply accent to a view background
    // ---------------------------------------------------------

    public static void applyAccentBackground(
            Context context,
            View view,
            float radius
    ) {

        if (view == null) {
            return;
        }

        view.setBackground(
                createAccentBackground(context, radius)
        );
    }
}