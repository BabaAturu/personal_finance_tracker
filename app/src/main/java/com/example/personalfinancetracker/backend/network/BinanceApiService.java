package com.example.personalfinancetracker.backend.network;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;

public interface BinanceApiService {
    @GET("/api/v3/account")
    Call<BinanceAccountResponse> getAccountInfo(
            @Header("X-MBX-APIKEY") String apiKey,
            @Query("timestamp") String timestamp,
            @Query("signature") String signature
    );

    class BinanceAccountResponse {
        @SerializedName("balances") public List<BinanceBalance> balances;
    }

    class BinanceBalance {
        @SerializedName("asset") public String asset;
        @SerializedName("free") public String free;
        @SerializedName("locked") public String locked;
    }
}
