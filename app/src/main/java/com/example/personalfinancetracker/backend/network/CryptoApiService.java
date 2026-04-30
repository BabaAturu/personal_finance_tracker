package com.example.personalfinancetracker.backend.network;

import java.util.Map;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface CryptoApiService {
    @GET("api/v3/simple/price")
    Call<Map<String, Map<String, Double>>> getPrice(
            @Query("ids") String ids,
            @Query("vs_currencies") String currencies
    );
}