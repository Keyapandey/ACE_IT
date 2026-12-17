package com.example.todolist.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.todolist.data.Group;
import com.example.todolist.data.Task;
import com.example.todolist.data.TaskRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared across all Fragments via:
 *   new ViewModelProvider(requireActivity()).get(TaskViewModel.class)
 *
 * This is what makes it safe to navigate Home -> Add -> Task -> back without
 * losing state: the data lives here (backed by TaskRepository), not inside
 * any one Fragment.
 */
public class TaskViewModel extends AndroidViewModel {

    private final TaskRepository repository;

    private final MutableLiveData<List<Task>> tasks = new MutableLiveData<>();
    private final MutableLiveData<List<Group>> groups = new MutableLiveData<>();

    // Simple in-memory "currently selected for edit/delete" state,
    // shared between AddFragment's task list and its action bar.
    private Task selectedTask = null;
    private Group selectedGroup = null;

    public TaskViewModel(@NonNull Application application) {
        super(application);
        repository = TaskRepository.getInstance(application);
        tasks.setValue(repository.loadTasks());
        groups.setValue(repository.loadGroups());
    }

    public LiveData<List<Task>> getTasks() {
        return tasks;
    }

    public LiveData<List<Group>> getGroups() {
        return groups;
    }

    private List<Task> currentTasks() {
        List<Task> list = tasks.getValue();
        return list != null ? list : new ArrayList<>();
    }

    private List<Group> currentGroups() {
        List<Group> list = groups.getValue();
        return list != null ? list : new ArrayList<>();
    }

    public List<Task> tasksForGroup(String groupName) {
        List<Task> result = new ArrayList<>();
        for (Task t : currentTasks()) {
            if (t.getGroup().equals(groupName)) result.add(t);
        }
        return result;
    }

    // ---------- Task CRUD ----------

    public void addTask(String title, String groupName) {
        List<Task> list = new ArrayList<>(currentTasks());
        list.add(new Task(repository.nextTaskId(), title, groupName));
        tasks.setValue(list);
        repository.saveTasks(list);
    }

    public void editTaskTitle(Task task, String newTitle) {
        List<Task> list = new ArrayList<>(currentTasks());
        for (Task t : list) {
            if (t.getId() == task.getId()) {
                t.setTitle(newTitle);
                break;
            }
        }
        tasks.setValue(list);
        repository.saveTasks(list);
    }

    public void setTaskDone(Task task, boolean done) {
        List<Task> list = new ArrayList<>(currentTasks());
        for (Task t : list) {
            if (t.getId() == task.getId()) {
                t.setDone(done);
                break;
            }
        }
        tasks.setValue(list);
        repository.saveTasks(list);
    }

    public void deleteTask(Task task) {
        List<Task> list = new ArrayList<>(currentTasks());
        list.removeIf(t -> t.getId() == task.getId());
        tasks.setValue(list);
        repository.saveTasks(list);
    }

    // ---------- Group CRUD ----------

    public void addGroup(String name) {
        List<Group> list = new ArrayList<>(currentGroups());
        list.add(new Group(name, false));
        groups.setValue(list);
        repository.saveGroups(list);
    }

    public void renameGroup(Group group, String newName) {
        List<Group> list = new ArrayList<>(currentGroups());
        String oldName = group.getName();
        for (Group g : list) {
            if (g == group || g.getName().equals(oldName)) {
                g.setName(newName);
                break;
            }
        }
        groups.setValue(list);
        repository.saveGroups(list);

        // Keep tasks pointed at the renamed group
        List<Task> taskList = new ArrayList<>(currentTasks());
        for (Task t : taskList) {
            if (t.getGroup().equals(oldName)) t.setGroup(newName);
        }
        tasks.setValue(taskList);
        repository.saveTasks(taskList);
    }

    /** Default groups are soft-hidden (isDeleted=true); custom groups are removed outright. */
    public void deleteGroup(Group group) {
        List<Group> list = new ArrayList<>(currentGroups());
        if (group.isDefault()) {
            for (Group g : list) {
                if (g.getName().equals(group.getName())) g.setDeleted(true);
            }
        } else {
            list.removeIf(g -> g.getName().equals(group.getName()));
            // also drop that group's tasks
            List<Task> taskList = new ArrayList<>(currentTasks());
            taskList.removeIf(t -> t.getGroup().equals(group.getName()));
            tasks.setValue(taskList);
            repository.saveTasks(taskList);
        }
        groups.setValue(list);
        repository.saveGroups(list);
    }

    // ---------- Selection state (for the edit/delete action bar) ----------

    public void selectTask(Task task) {
        selectedTask = task;
        selectedGroup = null;
    }

    public void selectGroup(Group group) {
        selectedGroup = group;
        selectedTask = null;
    }

    public void clearSelection() {
        selectedTask = null;
        selectedGroup = null;
    }

    public Task getSelectedTask() {
        return selectedTask;
    }

    public Group getSelectedGroup() {
        return selectedGroup;
    }
}
