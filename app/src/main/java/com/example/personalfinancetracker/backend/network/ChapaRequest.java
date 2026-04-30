package com.example.personalfinancetracker.backend.network;

import com.google.gson.annotations.SerializedName;

public class ChapaRequest {
    @SerializedName("amount")
    private String amount;
    
    @SerializedName("currency")
    private String currency;
    
    @SerializedName("email")
    private String email;
    
    @SerializedName("first_name")
    private String firstName;
    
    @SerializedName("last_name")
    private String lastName;
    
    @SerializedName("phone_number")
    private String phoneNumber;
    
    @SerializedName("tx_ref")
    private String txRef;
    
    @SerializedName("callback_url")
    private String callbackUrl;

    public ChapaRequest(String amount, String currency, String email, String firstName, String lastName, String phoneNumber, String txRef, String callbackUrl) {
        this.amount = amount;
        this.currency = currency;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.txRef = txRef;
        this.callbackUrl = callbackUrl;
    }
}