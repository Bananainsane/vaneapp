package com.example.adcancedgui;

import java.util.HashSet;
import java.util.Set;

// Class for storing a habit
public class Habit {
    public String name;              // Habit name
    public boolean daily;            // true = daily, false = weekly
    public long startDate;           // When habit started
    public int goal = 1;             // Goal: times per day/week
    public Set<String> completedDates; // Dates when habit was done (format: "yyyy-MM-dd")

    // Constructor - creates new habit
    public Habit(String name, boolean daily, int goal) {
        this.name = name;
        this.daily = daily;
        this.startDate = System.currentTimeMillis();
        this.goal = goal;
        this.completedDates = new HashSet<>(); // Empty set to start
    }
}
