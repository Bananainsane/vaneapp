package com.example.adcancedgui;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.fragment.app.Fragment;
import java.text.SimpleDateFormat;
import java.util.*;

// Fragment for task list (Tasks tab)
public class TasksFragment extends Fragment {
    private Storage storage;
    private List<Task> activeTasks = new ArrayList<>();  // Active tasks
    private List<Task> doneTasks = new ArrayList<>();    // Completed tasks
    private LinearLayout activeList, doneList;
    private EditText input;

    // Called when fragment is created
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_tasks, container, false);
        storage = new Storage(getContext());
        // Find UI elements from layout
        input = v.findViewById(R.id.taskInput);
        activeList = v.findViewById(R.id.activeList);
        doneList = v.findViewById(R.id.doneList);
        Button addBtn = v.findViewById(R.id.addTaskBtn);
        addBtn.setOnClickListener(x -> addTask()); // Click handler
        loadTasks();
        return v;
    }

    // Loads tasks from storage and sorts them
    private void loadTasks() {
        activeTasks.clear();
        doneTasks.clear();
        for (Task t : storage.loadTasks()) {
            if (t.done) doneTasks.add(t);
            else activeTasks.add(t);
        }
        refresh();
    }

    // Saves all tasks to storage
    private void saveTasks() {
        List<Task> all = new ArrayList<>();
        all.addAll(activeTasks);
        all.addAll(doneTasks);
        storage.saveTasks(all);
    }

    // Adds new task from input field
    private void addTask() {
        String title = input.getText().toString().trim();
        if (!title.isEmpty()) {
            activeTasks.add(new Task(title));
            input.setText("");
            saveTasks();
            refresh();
        }
    }

    // Updates UI with all tasks
    private void refresh() {
        activeList.removeAllViews();
        doneList.removeAllViews();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM", Locale.getDefault());
        // Show active tasks
        for (int i = 0; i < activeTasks.size(); i++) {
            activeList.addView(makeRow(activeTasks.get(i), sdf, false, i));
        }
        // Show completed tasks
        for (int i = 0; i < doneTasks.size(); i++) {
            doneList.addView(makeRow(doneTasks.get(i), sdf, true, i));
        }
    }

    // Creates a row for a task
    private View makeRow(Task t, SimpleDateFormat sdf, boolean isDone, int idx) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(16, 16, 16, 16);
        // Title with date
        TextView tv = new TextView(getContext());
        tv.setText((isDone ? "✅ " : "⭕ ") + t.title + " (" + sdf.format(new Date(t.createdDate)) + ")");
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        row.addView(tv);
        // Done button (only for active tasks)
        if (!isDone) {
            Button doneBtn = new Button(getContext());
            doneBtn.setText("✓");
            doneBtn.setOnClickListener(x -> {
                t.done = true;
                activeTasks.remove(idx);
                doneTasks.add(t);
                // Give 10 kr reward
                List<Transaction> trans = storage.loadTransactions();
                trans.add(new Transaction(10, "Opgave: " + t.title));
                storage.saveTransactions(trans);
                saveTasks();
                refresh();
                Toast.makeText(getContext(), "+10 kr!", Toast.LENGTH_SHORT).show();
            });
            row.addView(doneBtn);
        }
        // Delete button
        Button delBtn = new Button(getContext());
        delBtn.setText("🗑");
        delBtn.setOnClickListener(x -> {
            if (isDone) doneTasks.remove(idx);
            else activeTasks.remove(idx);
            saveTasks();
            refresh();
        });
        row.addView(delBtn);
        return row;
    }
}
