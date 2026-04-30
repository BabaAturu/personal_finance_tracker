package com.example.personalfinancetracker.backend.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "categories")
public class Category {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private int iconRes;
    private boolean isIncome;
    private String color; // Hex color string

    public Category(String name, int iconRes, boolean isIncome, String color) {
        this.name = name;
        this.iconRes = iconRes;
        this.isIncome = isIncome;
        this.color = color;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getIconRes() { return iconRes; }
    public void setIconRes(int iconRes) { this.iconRes = iconRes; }
    public boolean isIncome() { return isIncome; }
    public void setIncome(boolean income) { isIncome = income; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
}
