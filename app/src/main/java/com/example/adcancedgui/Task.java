package com.example.adcancedgui;

// Class for storing a task
public class Task {
    public String title;        // Task title
    public long createdDate;    // When task was created
    public boolean done;        // Whether task is completed

    // Constructor - creates new task
    public Task(String title) {
        this.title = title;
        this.createdDate = System.currentTimeMillis(); // Current time
        this.done = false; // Starts as not done
    }
}
