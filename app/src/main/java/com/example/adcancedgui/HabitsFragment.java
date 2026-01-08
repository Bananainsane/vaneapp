package com.example.adcancedgui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.fragment.app.Fragment;
import java.text.SimpleDateFormat;
import java.util.*;

// Fragment for habit tracker (Habits tab)
public class HabitsFragment extends Fragment {
    private Storage storage;
    private List<Habit> habits = new ArrayList<>();
    private LinearLayout habitList;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    // Called when fragment is created
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_habits, container, false);
        storage = new Storage(getContext());
        habitList = v.findViewById(R.id.habitList);
        Button addBtn = v.findViewById(R.id.addHabitBtn);
        addBtn.setOnClickListener(x -> showAddDialog());
        loadHabits();
        return v;
    }

    // Loads habits from storage
    private void loadHabits() {
        habits = storage.loadHabits();
        refresh();
    }

    // Shows dialog to add new habit
    private void showAddDialog() {
        AlertDialog.Builder b = new AlertDialog.Builder(getContext());
        b.setTitle("Ny vane");
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 16, 32, 16);
        // Name input
        EditText nameInput = new EditText(getContext());
        nameInput.setHint("Navn");
        layout.addView(nameInput);
        // Daily/weekly checkbox
        CheckBox dailyCheck = new CheckBox(getContext());
        dailyCheck.setText("Daglig (ellers ugentlig)");
        dailyCheck.setChecked(true);
        layout.addView(dailyCheck);
        // Goal input
        EditText goalInput = new EditText(getContext());
        goalInput.setHint("Mål (antal gange)");
        goalInput.setText("1");
        goalInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(goalInput);
        b.setView(layout);
        // Add button
        b.setPositiveButton("Tilføj", (d, w) -> {
            String name = nameInput.getText().toString().trim();
            int goal = 1;
            try { goal = Integer.parseInt(goalInput.getText().toString()); } catch (Exception e) {}
            if (!name.isEmpty()) {
                habits.add(new Habit(name, dailyCheck.isChecked(), goal));
                storage.saveHabits(habits);
                refresh();
            }
        });
        b.setNegativeButton("Annuller", null);
        b.show();
    }

    // Updates UI with all habits
    private void refresh() {
        habitList.removeAllViews();
        String today = dateFormat.format(new Date());
        for (int i = 0; i < habits.size(); i++) {
            Habit h = habits.get(i);
            int idx = i;
            boolean doneToday = h.completedDates.contains(today);
            int streak = calcStreak(h);
            // Create card for habit
            LinearLayout card = new LinearLayout(getContext());
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(24, 24, 24, 24);
            card.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);
            // Title
            TextView title = new TextView(getContext());
            title.setText(h.name + (h.daily ? " (daglig)" : " (ugentlig)"));
            title.setTextSize(18);
            card.addView(title);
            // Streak display
            TextView streakTv = new TextView(getContext());
            streakTv.setText("🔥 Streak: " + streak + " dage");
            card.addView(streakTv);
            // Goal and start date
            TextView goalTv = new TextView(getContext());
            goalTv.setText("🎯 Mål: " + h.goal + "x | 📅 Startet: " + dateFormat.format(new Date(h.startDate)));
            card.addView(goalTv);
            // Statistics (last 7 and 30 days)
            TextView statsTv = new TextView(getContext());
            statsTv.setText("📊 7 dage: " + countDays(h, 7) + " | 📈 30 dage: " + countDays(h, 30));
            card.addView(statsTv);
            // Buttons
            LinearLayout btns = new LinearLayout(getContext());
            btns.setOrientation(LinearLayout.HORIZONTAL);
            // Done checkbox
            CheckBox check = new CheckBox(getContext());
            check.setText(doneToday ? "✅ Udført i dag" : "Marker som udført");
            check.setChecked(doneToday);
            check.setOnCheckedChangeListener((btn, checked) -> {
                if (checked && !h.completedDates.contains(today)) {
                    h.completedDates.add(today);
                    // Give 2 kr reward
                    List<Transaction> trans = storage.loadTransactions();
                    trans.add(new Transaction(2, "Vane: " + h.name));
                    storage.saveTransactions(trans);
                    Toast.makeText(getContext(), "+2 kr!", Toast.LENGTH_SHORT).show();
                } else if (!checked) {
                    h.completedDates.remove(today);
                }
                storage.saveHabits(habits);
                refresh();
            });
            btns.addView(check);
            // Delete button
            Button delBtn = new Button(getContext());
            delBtn.setText("🗑");
            delBtn.setOnClickListener(x -> {
                habits.remove(idx);
                storage.saveHabits(habits);
                refresh();
            });
            btns.addView(delBtn);
            card.addView(btns);
            habitList.addView(card);
            // Space between cards
            View spacer = new View(getContext());
            spacer.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 16));
            habitList.addView(spacer);
        }
    }

    // Calculates streak (consecutive days)
    private int calcStreak(Habit h) {
        int streak = 0;
        Calendar cal = Calendar.getInstance();
        while (h.completedDates.contains(dateFormat.format(cal.getTime()))) {
            streak++;
            cal.add(Calendar.DAY_OF_YEAR, -1); // Go back one day
        }
        return streak;
    }

    // Counts days habit was done in last X days
    private int countDays(Habit h, int days) {
        int count = 0;
        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < days; i++) {
            if (h.completedDates.contains(dateFormat.format(cal.getTime()))) count++;
            cal.add(Calendar.DAY_OF_YEAR, -1);
        }
        return count;
    }
}
