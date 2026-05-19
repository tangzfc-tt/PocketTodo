package com.opensource.pockettodo;

import org.json.JSONException;
import org.json.JSONObject;

final class Task {
    final String id;
    String title;
    boolean completed;
    final long createdAt;
    long updatedAt;

    Task(String id, String title, boolean completed, long createdAt, long updatedAt) {
        this.id = id;
        this.title = title;
        this.completed = completed;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    static Task create(String title) {
        long now = System.currentTimeMillis();
        return new Task(String.valueOf(now) + "-" + Math.abs(title.hashCode()), title, false, now, now);
    }

    static Task fromJson(JSONObject json) throws JSONException {
        return new Task(
            json.getString("id"),
            json.getString("title"),
            json.optBoolean("completed", false),
            json.optLong("createdAt", System.currentTimeMillis()),
            json.optLong("updatedAt", System.currentTimeMillis())
        );
    }

    JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("title", title);
        json.put("completed", completed);
        json.put("createdAt", createdAt);
        json.put("updatedAt", updatedAt);
        return json;
    }
}
