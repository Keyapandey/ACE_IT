package com.example.todolist.data;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Single source of truth for tasks + groups persistence.
 * Replaces the save/load logic that used to live directly inside MainActivity
 * (saveeTasks/loaddTasks/saveCustomGroups/loadCustomGroups).
 *
 * Storage is still SharedPreferences+JSON for now (same as before) — swapping
 * this class's internals for Room later won't require touching any Fragment
 * or the ViewModel, since they only ever talk to this Repository.
 */
public class TaskRepository {

    private static final String PREFS_NAME = "TaskData";
    private static final String KEY_TASKS = "tasks_v2";
    private static final String KEY_GROUPS = "groups_v2";
    private static final String KEY_NEXT_ID = "next_task_id";

    private static TaskRepository instance;

    private final SharedPreferences prefs;

    private TaskRepository(Context appContext) {
        prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized TaskRepository getInstance(Context context) {
        if (instance == null) {
            instance = new TaskRepository(context.getApplicationContext());
        }
        return instance;
    }

    // ---------- Tasks ----------

    public List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();
        String data = prefs.getString(KEY_TASKS, null);
        if (data == null) return tasks;

        try {
            JSONArray arr = new JSONArray(data);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                int id = obj.getInt("id");
                String title = obj.getString("title");
                String group = obj.getString("group");
                boolean done = obj.optBoolean("done", false);
                Task t = new Task(id, title, group);
                t.setDone(done);
                tasks.add(t);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return tasks;
    }

    public void saveTasks(List<Task> tasks) {
        JSONArray arr = new JSONArray();
        try {
            for (Task t : tasks) {
                JSONObject obj = new JSONObject();
                obj.put("id", t.getId());
                obj.put("title", t.getTitle());
                obj.put("group", t.getGroup());
                obj.put("done", t.isDone());
                arr.put(obj);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        prefs.edit().putString(KEY_TASKS, arr.toString()).apply();
    }

    /** Generates a stable, never-reused id for a new Task. */
    public int nextTaskId() {
        int next = prefs.getInt(KEY_NEXT_ID, 1);
        prefs.edit().putInt(KEY_NEXT_ID, next + 1).apply();
        return next;
    }

    // ---------- Groups ----------

    public List<Group> loadGroups() {
        List<Group> groups = new ArrayList<>();
        String data = prefs.getString(KEY_GROUPS, null);

        if (data == null) {
            // first run: seed the five default groups
            for (String name : Group.defaultGroupNames()) {
                groups.add(new Group(name, true));
            }
            saveGroups(groups);
            return groups;
        }

        try {
            JSONArray arr = new JSONArray(data);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                String name = obj.getString("name");
                boolean isDefault = obj.optBoolean("isDefault", false);
                Group g = new Group(name, isDefault);
                g.setDeleted(obj.optBoolean("isDeleted", false));
                groups.add(g);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return groups;
    }

    public void saveGroups(List<Group> groups) {
        JSONArray arr = new JSONArray();
        try {
            for (Group g : groups) {
                JSONObject obj = new JSONObject();
                obj.put("name", g.getName());
                obj.put("isDefault", g.isDefault());
                obj.put("isDeleted", g.isDeleted());
                arr.put(obj);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        prefs.edit().putString(KEY_GROUPS, arr.toString()).apply();
    }

    // ---------- Misc settings ----------

    public boolean isLightMode() {
        return prefs.getBoolean("light_mode", false);
    }

    public void setLightMode(boolean isLight) {
        prefs.edit().putBoolean("light_mode", isLight).apply();
    }

    // ---------- Productivity Theme ----------

    public static final String THEME_FOCUS = "focus";
    public static final String THEME_CALM = "calm";
    public static final String THEME_PRODUCTIVE = "productive";

    private static final String KEY_PRODUCTIVITY_THEME = "productivity_theme";

    public String getProductivityTheme() {
        return prefs.getString(KEY_PRODUCTIVITY_THEME, THEME_FOCUS);
    }

    public void setProductivityTheme(String theme) {
        prefs.edit().putString(KEY_PRODUCTIVITY_THEME, theme).apply();
    }
}
