package com.example.todolist.data;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents one task group (e.g. "Academics" or a custom group the user made).
 * Default groups (Academics/Fitness/Chores/Fun/Hobbies) are marked isDefault=true
 * and are never removed from storage — only hidden via isDeleted, so re-creating
 * them later is possible. Custom groups are fully removable.
 */
public class Group {
    private String name;
    private final boolean isDefault;
    private boolean isDeleted;

    public Group(String name, boolean isDefault) {
        this.name = name;
        this.isDefault = isDefault;
        this.isDeleted = false;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }

    public static List<String> defaultGroupNames() {
        List<String> names = new ArrayList<>();
        names.add("Academics");
        names.add("Fitness");
        names.add("Chores");
        names.add("Fun");
        names.add("Hobbies");
        return names;
    }
}
