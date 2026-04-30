package com.example.personalfinancetracker.backend.network;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;

public interface BitgetApiService {
    @GET("/api/v2/spot/account/assets")
    Call<BitgetAssetResponse> getAssets(
            @Header("ACCESS-KEY") String apiKey,
            @Header("ACCESS-SIGN") String signature,
            @Header("ACCESS-PASSPHRASE") String passphrase,
            @Header("ACCESS-TIMESTAMP") String timestamp
    );

    class BitgetAssetResponse {
        @SerializedName("code") public String code;
        @SerializedName("data") public List<AssetData> data;
    }

    class AssetData {
        @SerializedName("coin") public String coin;
        @SerializedName("available") public String available;
    }
}
