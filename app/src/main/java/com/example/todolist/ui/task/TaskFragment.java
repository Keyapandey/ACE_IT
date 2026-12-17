package com.example.todolist.ui.task;
import androidx.core.content.ContextCompat;

import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.todolist.R;
import com.example.todolist.data.Task;
import com.example.todolist.viewmodel.TaskViewModel;

/**
 * Focus Mode: pick a task, run a 25-min timer against it.
 *
 * The old MainActivity used a raw Handler.postDelayed(this, 1000) loop that
 * was never cancelled on reset/skip/destroy, which meant multiple ticking
 * Runnables could stack up. CountDownTimer is used here instead — it's
 * inherently single-shot per start() call, and it's explicitly cancel()'d in
 * onDestroyView so it can't outlive the Fragment's view.
 */
public class TaskFragment extends Fragment {

    private static final long FOCUS_MILLIS = 25 * 60 * 1000L;
    private static final long BREAK_MILLIS = 5 * 60 * 1000L;

    private TaskViewModel viewModel;
    private CountDownTimer countDownTimer;
    private long millisRemaining = FOCUS_MILLIS;
    private boolean isRunning = false;

    private TextView txtTimer;
    private ImageButton btnPause;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_task, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

        txtTimer = view.findViewById(R.id.txtTimer);
        btnPause = view.findViewById(R.id.btnPause);
        ImageButton btnReset = view.findViewById(R.id.btnReset);
        ImageButton btnSkip = view.findViewById(R.id.btnSkip);

        LinearLayout layoutTaskDropdown = view.findViewById(R.id.layoutTaskDropdown);
        TextView txtSelectedTask = view.findViewById(R.id.txtSelectedTask);
        TextView txtGroupName = view.findViewById(R.id.txtGroupName);
        ImageView btnDropdown = view.findViewById(R.id.btnDropdown);

        updateTimerText();

        btnDropdown.setOnClickListener(v -> {
            if (layoutTaskDropdown.getVisibility() == View.GONE) {
                loadFocusTaskOptions(layoutTaskDropdown, txtSelectedTask, txtGroupName);
                layoutTaskDropdown.setVisibility(View.VISIBLE);
            } else {
                layoutTaskDropdown.setVisibility(View.GONE);
            }
        });

        btnPause.setOnClickListener(v -> {
            if (isRunning) {
                pauseTimer();
            } else {
                startTimer();
            }
        });

        btnReset.setOnClickListener(v -> {
            pauseTimer();
            millisRemaining = FOCUS_MILLIS;
            updateTimerText();
        });

        btnSkip.setOnClickListener(v -> {
            pauseTimer();
            millisRemaining = BREAK_MILLIS;
            updateTimerText();
        });
    }

    private void loadFocusTaskOptions(LinearLayout dropdown, TextView selectedTask, TextView txtGroupName) {
        dropdown.removeAllViews();
        for (Task t : viewModel.getTasks().getValue() != null ? viewModel.getTasks().getValue() : new java.util.ArrayList<Task>()) {
            TextView row = new TextView(requireContext());
            row.setText(t.getTitle());
            row.setTextColor(ContextCompat.getColor(requireContext(), R.color.text));
            row.setTextSize(18);
            row.setPadding(10, 10, 10, 10);

            row.setOnClickListener(v -> {
                selectedTask.setText(t.getTitle());
                txtGroupName.setText(t.getGroup());
                dropdown.setVisibility(View.GONE);
            });

            dropdown.addView(row);
        }
    }

    private void startTimer() {
        isRunning = true;
        btnPause.setImageResource(android.R.drawable.ic_media_pause);

        countDownTimer = new CountDownTimer(millisRemaining, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                millisRemaining = millisUntilFinished;
                updateTimerText();
            }

            @Override
            public void onFinish() {
                millisRemaining = 0;
                updateTimerText();
                isRunning = false;
                btnPause.setImageResource(android.R.drawable.ic_media_play);
            }
        }.start();
    }

    private void pauseTimer() {
        isRunning = false;
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
        btnPause.setImageResource(android.R.drawable.ic_media_play);
    }

    private void updateTimerText() {
        int totalSeconds = (int) (millisRemaining / 1000);
        int mins = totalSeconds / 60;
        int secs = totalSeconds % 60;
        txtTimer.setText(String.format("%02d:%02d", mins, secs));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Critical: stop the ticking countdown so it can't fire after the view is gone.
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }
}
