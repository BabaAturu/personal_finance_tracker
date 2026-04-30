package com.example.personalfinancetracker.backend.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "accounts")
public class Account {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int userId; // Linked to User Profile
    private String name;
    private String description;
    private String type; // CBE, telebirr, Cash, etc.
    private double balance;
    private double creditLimit;
    private double usedAmount;
    private boolean isCredit;
    private String color;
    private String currency; // ETB, USD, EUR
    private String paymentDate; // Payment due date
    private int iconRes; // Resource ID for the icon

    public Account(int userId, String name, String description, String type, double balance, double creditLimit, double usedAmount, boolean isCredit, String color, String currency, String paymentDate, int iconRes) {
        this.userId = userId;
        this.name = name;
        this.description = description;
        this.type = type;
        this.balance = balance;
        this.creditLimit = creditLimit;
        this.usedAmount = usedAmount;
        this.isCredit = isCredit;
        this.color = color;
        this.currency = currency;
        this.paymentDate = paymentDate;
        this.iconRes = iconRes;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getType() { return type; }
    public String getAccountType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public double getCreditLimit() { return creditLimit; }
    public void setCreditLimit(double creditLimit) { this.creditLimit = creditLimit; }
    public double getUsedAmount() { return usedAmount; }
    public void setUsedAmount(double usedAmount) { this.usedAmount = usedAmount; }
    public boolean isCredit() { return isCredit; }
    public void setCredit(boolean credit) { isCredit = credit; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getPaymentDate() { return paymentDate; }
    public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }
    public int getIconRes() { return iconRes; }
    public void setIconRes(int iconRes) { this.iconRes = iconRes; }
}
