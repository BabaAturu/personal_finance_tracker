package com.example.personalfinancetracker.backend.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static final String CHAPA_BASE_URL = "https://api.chapa.co/";
    private static final String BITGET_BASE_URL = "https://api.bitget.com/";
    private static final String EXCHANGE_RATE_BASE_URL = "https://v6.exchangerate-api.com/v6/6f0b4b8b6a4a7a8a9a0a1a2a/";
    
    private static Retrofit chapaRetrofit = null;
    private static Retrofit bitgetRetrofit = null;
    private static Retrofit exchangeRateRetrofit = null;

    public static ApiService getApiService() {
        if (chapaRetrofit == null) {
            chapaRetrofit = new Retrofit.Builder()
                    .baseUrl(CHAPA_BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return chapaRetrofit.create(ApiService.class);
    }

    public static Retrofit getBitgetClient() {
        if (bitgetRetrofit == null) {
            bitgetRetrofit = new Retrofit.Builder()
                    .baseUrl(BITGET_BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return bitgetRetrofit;
    }

    public static Retrofit getExchangeRateClient() {
        if (exchangeRateRetrofit == null) {
            exchangeRateRetrofit = new Retrofit.Builder()
                    .baseUrl(EXCHANGE_RATE_BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return exchangeRateRetrofit;
    }
}