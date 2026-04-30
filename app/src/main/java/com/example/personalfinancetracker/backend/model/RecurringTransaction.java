package com.example.personalfinancetracker.backend.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "recurring_transactions")
public class RecurringTransaction {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;
    private double amount;
    private String category;
    private boolean isIncome;
    private String frequency; // "Weekly" or "Monthly"
    private int dayOfMonth; // 1-28 for Monthly, 1-7 for Weekly (1=Sun)
    private long lastAppliedTimestamp;
    private int accountId; // Added to fix Foreign Key constraint issues

    public RecurringTransaction(String title, double amount, String category, boolean isIncome, String frequency, int dayOfMonth, int accountId) {
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.isIncome = isIncome;
        this.frequency = frequency;
        this.dayOfMonth = dayOfMonth;
        this.lastAppliedTimestamp = 0;
        this.accountId = accountId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public boolean isIncome() { return isIncome; }
    public void setIncome(boolean income) { isIncome = income; }

    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }

    public int getDayOfMonth() { return dayOfMonth; }
    public void setDayOfMonth(int dayOfMonth) { this.dayOfMonth = dayOfMonth; }

    public long getLastAppliedTimestamp() { return lastAppliedTimestamp; }
    public void setLastAppliedTimestamp(long lastAppliedTimestamp) { this.lastAppliedTimestamp = lastAppliedTimestamp; }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }
}
