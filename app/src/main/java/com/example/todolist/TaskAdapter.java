package com.example.todolist;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.data.Task;

import java.util.List;

/**
 * RecyclerView adapter for a single group's task list. Used by AddFragment,
 * one instance per group, to render that group's checkbox-style task rows.
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {

    private final List<Task> taskList;
    private final OnTaskActionListener listener;

    public interface OnTaskActionListener {
        void onToggleDone(Task task, boolean isDone);
        void onLongPress(Task task);
    }

    public TaskAdapter(List<Task> taskList, OnTaskActionListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;

        public ViewHolder(View view) {
            super(view);
            checkBox = view.findViewById(R.id.checkBox);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Task task = taskList.get(position);

        holder.checkBox.setText(task.getTitle());
        holder.checkBox.setOnCheckedChangeListener(null); // avoid firing during rebind
        holder.checkBox.setChecked(task.isDone());

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) listener.onToggleDone(task, isChecked);
        });

        holder.checkBox.setOnLongClickListener(v -> {
            if (listener != null) listener.onLongPress(task);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }
}
