package com.example.todolist.ui.calendar;
import androidx.core.content.ContextCompat;

import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.todolist.R;

/**
 * Calendar tab: month calendar, a static "week streak" strip, and a simple
 * monthly-goals checklist. Extracted from the old calendarPage block.
 *
 * Note: goal rows here are still purely in-memory UI state (same as the
 * original) — they're not persisted yet. That's a good next addition once
 * you're on Room, since goals could then be tied to a real date.
 */
public class CalendarFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_calendar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        CalendarView calendarView = view.findViewById(R.id.calendarView);
        LinearLayout layoutWeekStreak = view.findViewById(R.id.layoutWeekStreak);
        LinearLayout layoutMonthGoals = view.findViewById(R.id.layoutMonthGoals);
        TextView btnAddGoal = view.findViewById(R.id.btnAddGoal);

        String[] days = {"M", "T", "W", "T", "F", "S", "S"};
        for (String d : days) {
            TextView day = new TextView(requireContext());
            day.setText(d);
            day.setTextColor(Color.BLACK);
            day.setGravity(Gravity.CENTER);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, 70, 1);
            params.setMargins(4, 0, 4, 0);
            day.setLayoutParams(params);
            day.setBackgroundResource(R.drawable.circle_bg_yellow);

            layoutWeekStreak.addView(day);
        }

        final String[] selectedDate = {""};
        calendarView.setOnDateChangeListener((v, year, month, dayOfMonth) ->
                selectedDate[0] = dayOfMonth + "/" + (month + 1) + "/" + year);

        btnAddGoal.setOnClickListener(v -> {
            EditText input = new EditText(requireContext());

            new AlertDialog.Builder(requireContext())
                    .setTitle("Add Goal")
                    .setView(input)
                    .setPositiveButton("Add", (d, which) -> {
                        String text = input.getText().toString();
                        if (!text.isEmpty()) {
                            addGoalRow(layoutMonthGoals, text);
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void addGoalRow(LinearLayout layoutMonthGoals, String text) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(12, 6, 12, 6);

        row.setOnLongClickListener(v -> {
            layoutMonthGoals.removeView(row);
            return true;
        });

        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowParams.setMargins(0, 8, 0, 8);
        row.setLayoutParams(rowParams);

        TextView taskText = new TextView(requireContext());
        taskText.setText(text);
        taskText.setTextColor(ContextCompat.getColor(requireContext(), R.color.text));
        taskText.setTextSize(16);

        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        textParams.setMargins(16, 0, 16, 0);
        taskText.setLayoutParams(textParams);

        CheckBox cb = new CheckBox(requireContext());
        cb.setPadding(16, 0, 16, 0);
        cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                taskText.setPaintFlags(taskText.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                taskText.setPaintFlags(taskText.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            }
        });

        row.addView(taskText);
        row.addView(cb);
        layoutMonthGoals.addView(row);

        View divider = new View(requireContext());
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1);
        dividerParams.setMargins(0, 6, 0, 6);
        divider.setLayoutParams(dividerParams);
        divider.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.divider));
        layoutMonthGoals.addView(divider);
    }
}
