package com.example.todolist.data;

/**
 * Task model. Now carries a stable numeric id (assigned once, never reused)
 * instead of being identified by its text everywhere. This fixes the old bugs
 * where two tasks with the same title would collide on delete / checked-state.
 */
public class Task {
    private final int id;
    private String title;
    private String group;
    private boolean isDone;

    public Task(int id, String title, String group) {
        this.id = id;
        this.title = title;
        this.group = group;
        this.isDone = false;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public boolean isDone() {
        return isDone;
    }

    public void setDone(boolean done) {
        isDone = done;
    }
}
