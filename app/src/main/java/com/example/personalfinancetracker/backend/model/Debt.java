package com.example.personalfinancetracker.backend.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "debts")
public class Debt {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int accountId;
    private String personName;
    private double amount;
    private boolean isLent; // true if I lent money, false if I borrowed
    private long dueDate;
    private String description;
    private boolean isSettled;

    public Debt(int accountId, String personName, double amount, boolean isLent, long dueDate, String description, boolean isSettled) {
        this.accountId = accountId;
        this.personName = personName;
        this.amount = amount;
        this.isLent = isLent;
        this.dueDate = dueDate;
        this.description = description;
        this.isSettled = isSettled;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }
    public String getPersonName() { return personName; }
    public void setPersonName(String personName) { this.personName = personName; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public boolean isLent() { return isLent; }
    public void setLent(boolean lent) { isLent = lent; }
    public long getDueDate() { return dueDate; }
    public void setDueDate(long dueDate) { this.dueDate = dueDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isSettled() { return isSettled; }
    public void setSettled(boolean settled) { isSettled = settled; }
}
