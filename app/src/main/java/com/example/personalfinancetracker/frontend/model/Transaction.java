package com.example.personalfinancetracker.frontend.model;

public class Transaction {
    private int id;
    private String title;
    private String date;
    private String amount;
    private String category;
    private boolean isIncome;

    public Transaction(int id, String title, String date, String amount, String category, boolean isIncome) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.amount = amount;
        this.category = category;
        this.isIncome = isIncome;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getAmount() { return amount; }
    public String getCategory() { return category; }
    public boolean isIncome() { return isIncome; }
}