package com.example.personalfinancetracker.backend.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_profile")
public class User {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private String fullName;
    private String email;
    private String password;
    private String profileImagePath;
    private long joinDate; // Join_Date: Stored as timestamp
    private double totalBalance; // Total_Balance

    public User(String fullName, String email, String password, String profileImagePath, long joinDate, double totalBalance) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.profileImagePath = profileImagePath;
        this.joinDate = joinDate;
        this.totalBalance = totalBalance;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getProfileImagePath() { return profileImagePath; }
    public void setProfileImagePath(String profileImagePath) { this.profileImagePath = profileImagePath; }

    public long getJoinDate() { return joinDate; }
    public void setJoinDate(long joinDate) { this.joinDate = joinDate; }

    public double getTotalBalance() { return totalBalance; }
    public void setTotalBalance(double totalBalance) { this.totalBalance = totalBalance; }
}