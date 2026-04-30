package com.example.personalfinancetracker.backend.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "settings")
public class AppSettings {
    @PrimaryKey
    private int id = 1; // Persistent single row

    private String userName;
    private String currencyType; // e.g., "ETB", "USD", "EUR"
    private String securityPin;
    private boolean darkModeEnabled;
    private String languageCode; // "am" or "en"
    private double monthlyBudget;
    
    // API Keys for Crypto Exchanges
    private String binanceApiKey;
    private String binanceApiSecret;
    private String bybitApiKey;
    private String bybitApiSecret;
    private String bitgetApiKey;
    private String bitgetApiSecret;
    private String bitgetPassphrase;

    public AppSettings() {
        // Default values
        this.userName = "User";
        this.currencyType = "USD";
        this.darkModeEnabled = true;
        this.languageCode = "en";
        this.monthlyBudget = 5000.0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getCurrencyType() { return currencyType; }
    public void setCurrencyType(String currencyType) { this.currencyType = currencyType; }

    public String getSecurityPin() { return securityPin; }
    public void setSecurityPin(String securityPin) { this.securityPin = securityPin; }

    public boolean isDarkModeEnabled() { return darkModeEnabled; }
    public void setDarkModeEnabled(boolean darkModeEnabled) { this.darkModeEnabled = darkModeEnabled; }

    public String getLanguageCode() { return languageCode; }
    public void setLanguageCode(String languageCode) { this.languageCode = languageCode; }

    public double getMonthlyBudget() { return monthlyBudget; }
    public void setMonthlyBudget(double monthlyBudget) { this.monthlyBudget = monthlyBudget; }

    public String getBinanceApiKey() { return binanceApiKey; }
    public void setBinanceApiKey(String binanceApiKey) { this.binanceApiKey = binanceApiKey; }

    public String getBinanceApiSecret() { return binanceApiSecret; }
    public void setBinanceApiSecret(String binanceApiSecret) { this.binanceApiSecret = binanceApiSecret; }

    public String getBybitApiKey() { return bybitApiKey; }
    public void setBybitApiKey(String bybitApiKey) { this.bybitApiKey = bybitApiKey; }

    public String getBybitApiSecret() { return bybitApiSecret; }
    public void setBybitApiSecret(String bybitApiSecret) { this.bybitApiSecret = bybitApiSecret; }

    public String getBitgetApiKey() { return bitgetApiKey; }
    public void setBitgetApiKey(String bitgetApiKey) { this.bitgetApiKey = bitgetApiKey; }

    public String getBitgetApiSecret() { return bitgetApiSecret; }
    public void setBitgetApiSecret(String bitgetApiSecret) { this.bitgetApiSecret = bitgetApiSecret; }

    public String getBitgetPassphrase() { return bitgetPassphrase; }
    public void setBitgetPassphrase(String bitgetPassphrase) { this.bitgetPassphrase = bitgetPassphrase; }
}