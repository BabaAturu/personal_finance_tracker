package com.example.personalfinancetracker.backend.network;

import com.google.gson.annotations.SerializedName;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface ExchangeRateApiService {
    @GET("v6/latest/{base}")
    Call<ExchangeRateResponse> getLatestRates(@Path("base") String base);

    class ExchangeRateResponse {
        @SerializedName("conversion_rates")
        public Map<String, Double> conversionRates;
    }
}