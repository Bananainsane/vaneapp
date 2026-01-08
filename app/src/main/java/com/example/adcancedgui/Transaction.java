package com.example.adcancedgui;

// Class for storing a transaction
public class Transaction {
    public long date;          // When transaction occurred
    public int amount;         // Amount: positive = income, negative = expense
    public String description; // Transaction description

    // Constructor - creates new transaction
    public Transaction(int amount, String description) {
        this.date = System.currentTimeMillis(); // Current time
        this.amount = amount;
        this.description = description;
    }
}
