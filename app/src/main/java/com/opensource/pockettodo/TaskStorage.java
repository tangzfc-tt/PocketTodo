package com.opensource.pockettodo;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

final class TaskStorage {
    private static final String PREFS_NAME = "pockettodo";
    private static final String TASKS_KEY = "tasks";

    private TaskStorage() {
    }

    static List<Task> load(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String rawTasks = preferences.getString(TASKS_KEY, "[]");
        List<Task> tasks = new ArrayList<>();

        try {
            JSONArray array = new JSONArray(rawTasks);
            for (int index = 0; index < array.length(); index++) {
                tasks.add(Task.fromJson(array.getJSONObject(index)));
            }
        } catch (JSONException ignored) {
            return new ArrayList<>();
        }

        return tasks;
    }

    static void save(Context context, List<Task> tasks) {
        JSONArray array = new JSONArray();

        for (Task task : tasks) {
            try {
                array.put(task.toJson());
            } catch (JSONException ignored) {
                // Skip malformed task payloads instead of dropping the whole list.
            }
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(TASKS_KEY, array.toString())
            .apply();
    }
}
