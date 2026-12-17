package com.example.todolist.ui.report;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.todolist.R;

/**
 * Report tab: static weekly bar chart, PieChartView breakdown, and the 5
 * achievement badges. Extracted from the old reportPage block.
 */
public class ReportFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ((TextView) view.findViewById(R.id.badge1).findViewById(R.id.badgeTitle))
                .setText("🔥 7-Day Consistency");
        ((TextView) view.findViewById(R.id.badge2).findViewById(R.id.badgeTitle))
                .setText("✅ All Tasks Done in a Day");
        ((TextView) view.findViewById(R.id.badge3).findViewById(R.id.badgeTitle))
                .setText("🌅 Early Bird – Task before 8AM");
        ((TextView) view.findViewById(R.id.badge4).findViewById(R.id.badgeTitle))
                .setText("💪 Week Warrior – 50 tasks done");
        ((TextView) view.findViewById(R.id.badge5).findViewById(R.id.badgeTitle))
                .setText("🎯 Focus Mode – No overdue tasks");
    }
}
