package com.example.personalfinancetracker.backend.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "transactions",
    foreignKeys = {
        @ForeignKey(
            entity = User.class,
            parentColumns = "id",
            childColumns = "userId",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = Account.class,
            parentColumns = "id",
            childColumns = "accountId",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {@Index("userId"), @Index("accountId")}
)
public class Transaction {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private int userId; // Foreign Key linking to User Profile
    private int accountId; // Foreign Key linking to Account
    private String title;
    private long date; // Storing as timestamp (INTEGER in SQLite)
    private double amount; // Storing as double (REAL in SQLite)
    private String category;
    private boolean isIncome; // Type: Income vs Expense

    public Transaction(int userId, int accountId, String title, long date, double amount, String category, boolean isIncome) {
        this.userId = userId;
        this.accountId = accountId;
        this.title = title;
        this.date = date;
        this.amount = amount;
        this.category = category;
        this.isIncome = isIncome;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public boolean isIncome() { return isIncome; }
    public void setIncome(boolean income) { isIncome = income; }
}