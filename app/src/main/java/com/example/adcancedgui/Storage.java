package com.example.adcancedgui;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;

// Class for saving and loading data from phone
public class Storage {
    private SharedPreferences prefs; // Android's local storage

    // Constructor - connects to storage
    public Storage(Context ctx) {
        prefs = ctx.getSharedPreferences("appdata", Context.MODE_PRIVATE);
    }

    // === TASKS ===

    // Saves all tasks as JSON
    public void saveTasks(List<Task> tasks) {
        try {
            JSONArray arr = new JSONArray();
            for (Task t : tasks) {
                JSONObject obj = new JSONObject();
                obj.put("title", t.title);
                obj.put("createdDate", t.createdDate);
                obj.put("done", t.done);
                arr.put(obj);
            }
            prefs.edit().putString("tasks", arr.toString()).apply();
        } catch (Exception e) {}
    }

    // Loads all tasks from storage
    public List<Task> loadTasks() {
        List<Task> tasks = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString("tasks", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Task t = new Task(obj.getString("title"));
                t.createdDate = obj.getLong("createdDate");
                t.done = obj.getBoolean("done");
                tasks.add(t);
            }
        } catch (Exception e) {}
        return tasks;
    }

    // === HABITS ===

    // Saves all habits as JSON
    public void saveHabits(List<Habit> habits) {
        try {
            JSONArray arr = new JSONArray();
            for (Habit h : habits) {
                JSONObject obj = new JSONObject();
                obj.put("name", h.name);
                obj.put("daily", h.daily);
                obj.put("goal", h.goal);
                obj.put("startDate", h.startDate);
                obj.put("completedDates", new JSONArray(h.completedDates));
                arr.put(obj);
            }
            prefs.edit().putString("habits", arr.toString()).apply();
        } catch (Exception e) {}
    }

    // Loads all habits from storage
    public List<Habit> loadHabits() {
        List<Habit> habits = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString("habits", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                int goal = obj.optInt("goal", 1);
                Habit h = new Habit(obj.getString("name"), obj.getBoolean("daily"), goal);
                h.startDate = obj.optLong("startDate", System.currentTimeMillis());
                JSONArray dates = obj.getJSONArray("completedDates");
                for (int j = 0; j < dates.length(); j++) {
                    h.completedDates.add(dates.getString(j));
                }
                habits.add(h);
            }
        } catch (Exception e) {}
        return habits;
    }

    // === TRANSACTIONS ===

    // Saves all transactions as JSON
    public void saveTransactions(List<Transaction> trans) {
        try {
            JSONArray arr = new JSONArray();
            for (Transaction t : trans) {
                JSONObject obj = new JSONObject();
                obj.put("date", t.date);
                obj.put("amount", t.amount);
                obj.put("description", t.description);
                arr.put(obj);
            }
            prefs.edit().putString("transactions", arr.toString()).apply();
        } catch (Exception e) {}
    }

    // Loads all transactions from storage
    public List<Transaction> loadTransactions() {
        List<Transaction> trans = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString("transactions", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Transaction t = new Transaction(obj.getInt("amount"), obj.getString("description"));
                t.date = obj.getLong("date");
                trans.add(t);
            }
        } catch (Exception e) {}
        return trans;
    }

    // Calculates total balance (sum of all transactions)
    public int getBalance() {
        int sum = 0;
        for (Transaction t : loadTransactions()) sum += t.amount;
        return sum;
    }
}
