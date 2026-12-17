package com.example.todolist.ui.add;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolist.R;
import com.example.todolist.TaskAdapter;
import com.example.todolist.data.Group;
import com.example.todolist.data.Task;
import com.example.todolist.viewmodel.TaskViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manage screen: create/rename/delete groups, add/edit/delete tasks within
 * each group. This replaces the five near-duplicate btnAddAcademics/
 * btnAddFitness/... listeners from the old MainActivity with one method that
 * works for any group (default or custom), and replaces the manual
 * "CheckBox added to a LinearLayout" rendering with the TaskAdapter wired to
 * a real RecyclerView per group.
 */
public class AddFragment extends Fragment {

    /** Per-group UI state: the RecyclerView's backing list, its adapter, and its add-task input. */
    private static class GroupEntry {
        final List<Task> backingList;
        final TaskAdapter adapter;
        final EditText input;

        GroupEntry(List<Task> backingList, TaskAdapter adapter, EditText input) {
            this.backingList = backingList;
            this.adapter = adapter;
            this.input = input;
        }
    }

    /** LinearLayoutManager that never scrolls itself — the outer ScrollView owns scrolling. */
    private static class NonScrollingLayoutManager extends LinearLayoutManager {
        NonScrollingLayoutManager(android.content.Context context) {
            super(context);
        }

        @Override
        public boolean canScrollVertically() {
            return false;
        }
    }

    private TaskViewModel viewModel;
    private LinearLayout groupsContainer;
    private Button btnCreateGroup;
    private LinearLayout taskActionBar;

    private final Map<String, GroupEntry> groupEntries = new HashMap<>();
    private Task editingTask = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

        groupsContainer = view.findViewById(R.id.groupsContainer);
        btnCreateGroup = view.findViewById(R.id.btnCreateGroup);
        taskActionBar = view.findViewById(R.id.taskActionBar);
        ImageButton btnEditTask = view.findViewById(R.id.btnEditTask);
        ImageButton btnDeleteTask = view.findViewById(R.id.btnDeleteTask);

        // Detach it now so rebuildGroupCards() can freely removeAllViews() and re-add it last.
        groupsContainer.removeView(btnCreateGroup);

        btnCreateGroup.setOnClickListener(v -> {
            EditText input = new EditText(requireContext());
            input.setHint("Enter group name");

            new AlertDialog.Builder(requireContext())
                    .setTitle("Create New Group")
                    .setView(input)
                    .setPositiveButton("Create", (dialog, which) -> {
                        String groupName = input.getText().toString().trim();
                        if (!groupName.isEmpty()) viewModel.addGroup(groupName);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        btnEditTask.setOnClickListener(v -> onEditClicked());
        btnDeleteTask.setOnClickListener(v -> onDeleteClicked());

        viewModel.getGroups().observe(getViewLifecycleOwner(), this::rebuildGroupCards);
        viewModel.getTasks().observe(getViewLifecycleOwner(), tasks -> refreshTaskLists());
    }

    private void rebuildGroupCards(List<Group> groups) {
        groupsContainer.removeAllViews();
        groupEntries.clear();

        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (Group group : groups) {
            if (group.isDeleted()) continue;

            View card = inflater.inflate(R.layout.item_group, groupsContainer, false);
            TextView txtGroupName = card.findViewById(R.id.txtGroupName);
            Button btnAddDynamic = card.findViewById(R.id.btnAddDynamic);
            EditText input = card.findViewById(R.id.inputDynamic);
            RecyclerView recyclerTasks = card.findViewById(R.id.recyclerTasks);

            txtGroupName.setText(group.getName());

            List<Task> backingList = new ArrayList<>(viewModel.tasksForGroup(group.getName()));
            TaskAdapter adapter = new TaskAdapter(backingList, new TaskAdapter.OnTaskActionListener() {
                @Override
                public void onToggleDone(Task task, boolean isDone) {
                    viewModel.setTaskDone(task, isDone);
                }

                @Override
                public void onLongPress(Task task) {
                    viewModel.selectTask(task);
                    taskActionBar.setVisibility(View.VISIBLE);
                }
            });
            recyclerTasks.setLayoutManager(new NonScrollingLayoutManager(requireContext()));
            recyclerTasks.setNestedScrollingEnabled(false);
            recyclerTasks.setAdapter(adapter);

            groupEntries.put(group.getName(), new GroupEntry(backingList, adapter, input));

            card.setOnLongClickListener(v -> {
                viewModel.selectGroup(group);
                taskActionBar.setVisibility(View.VISIBLE);
                return true;
            });

            btnAddDynamic.setOnClickListener(v -> {
                if (input.getVisibility() == View.GONE) {
                    hideAllInputs();
                    input.setVisibility(View.VISIBLE);
                    input.requestFocus();
                    return;
                }
                String text = input.getText().toString().trim();
                if (!text.isEmpty()) {
                    if (editingTask != null) {
                        viewModel.editTaskTitle(editingTask, text);
                        editingTask = null;
                    } else {
                        viewModel.addTask(text, group.getName());
                    }
                    input.setText("");
                }
            });

            groupsContainer.addView(card);
        }

        groupsContainer.addView(btnCreateGroup);
    }

    private void refreshTaskLists() {
        for (Map.Entry<String, GroupEntry> entry : groupEntries.entrySet()) {
            GroupEntry ge = entry.getValue();
            ge.backingList.clear();
            ge.backingList.addAll(viewModel.tasksForGroup(entry.getKey()));
            ge.adapter.notifyDataSetChanged();
        }
    }

    private void hideAllInputs() {
        for (GroupEntry entry : groupEntries.values()) {
            entry.input.setVisibility(View.GONE);
        }
    }

    private void onEditClicked() {
        Task selectedTask = viewModel.getSelectedTask();
        Group selectedGroup = viewModel.getSelectedGroup();

        if (selectedTask != null) {
            GroupEntry entry = groupEntries.get(selectedTask.getGroup());
            if (entry != null) {
                editingTask = selectedTask;
                entry.input.setVisibility(View.VISIBLE);
                entry.input.setText(selectedTask.getTitle());
                entry.input.requestFocus();
                entry.input.setSelection(entry.input.getText().length());
            }
        } else if (selectedGroup != null) {
            EditText edit = new EditText(requireContext());
            edit.setText(selectedGroup.getName());

            new AlertDialog.Builder(requireContext())
                    .setTitle("Rename Group")
                    .setView(edit)
                    .setPositiveButton("Save", (d, which) ->
                            viewModel.renameGroup(selectedGroup, edit.getText().toString().trim()))
                    .setNegativeButton("Cancel", null)
                    .show();
        }

        viewModel.clearSelection();
        taskActionBar.setVisibility(View.GONE);
    }

    private void onDeleteClicked() {
        Task selectedTask = viewModel.getSelectedTask();
        Group selectedGroup = viewModel.getSelectedGroup();

        if (selectedTask != null) {
            viewModel.deleteTask(selectedTask);
        } else if (selectedGroup != null) {
            viewModel.deleteGroup(selectedGroup);
        }

        viewModel.clearSelection();
        taskActionBar.setVisibility(View.GONE);
    }
}
