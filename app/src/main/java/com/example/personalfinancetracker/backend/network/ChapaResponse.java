package com.example.personalfinancetracker.backend.network;

import com.google.gson.annotations.SerializedName;

public class ChapaResponse {
    @SerializedName("status")
    private String status;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("data")
    private Data data;

    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public Data getData() { return data; }

    public static class Data {
        @SerializedName("checkout_url")
        private String checkoutUrl;

        public String getCheckoutUrl() { return checkoutUrl; }
    }
}