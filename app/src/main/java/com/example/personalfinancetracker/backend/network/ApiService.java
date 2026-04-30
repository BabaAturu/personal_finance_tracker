package com.example.personalfinancetracker.backend.network;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface ApiService {
    
    @POST("v1/transaction/initialize")
    @Headers("Authorization: Bearer CHAPA_SECRET_KEY") // Replace with actual key
    Call<ChapaResponse> initializeChapaPayment(@Body ChapaRequest request);
}