package com.example.personalfinancetracker.frontend.util;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.personalfinancetracker.backend.network.ExchangeRateApiService;
import com.example.personalfinancetracker.backend.network.RetrofitClient;
import com.example.personalfinancetracker.backend.utils.PreferenceManager;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CurrencyManager {
    // Shared with PreferenceManager
    private static final String PREF_NAME = "finance_settings_prefs";
    private static final String KEY_CURRENCY = "currency";
    private static final String KEY_RATE_USD_ETB = "rate_usd_etb";
    private static final String DEFAULT_CURRENCY = "$";

    private static double usdToEtbRate = 120.0;

    public static String getCurrency(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_CURRENCY, DEFAULT_CURRENCY);
    }

    public static void updateRatesFromServer(Context context) {
        ExchangeRateApiService api = RetrofitClient.getExchangeRateClient().create(ExchangeRateApiService.class);
        api.getLatestRates("USD").enqueue(new Callback<ExchangeRateApiService.ExchangeRateResponse>() {
            @Override
            public void onResponse(Call<ExchangeRateApiService.ExchangeRateResponse> call, Response<ExchangeRateApiService.ExchangeRateResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Double> rates = response.body().conversionRates;
                    if (rates != null && rates.containsKey("ETB")) {
                        usdToEtbRate = rates.get("ETB");
                        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
                        prefs.edit().putFloat(KEY_RATE_USD_ETB, (float) usdToEtbRate).apply();
                    }
                }
            }

            @Override
            public void onFailure(Call<ExchangeRateApiService.ExchangeRateResponse> call, Throwable t) {}
        });
    }

    public static double convertToETB(Context context, double amount, String fromCurrency) {
        if ("USD".equalsIgnoreCase(fromCurrency) || "$".equalsIgnoreCase(fromCurrency)) {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            double rate = prefs.getFloat(KEY_RATE_USD_ETB, (float) usdToEtbRate);
            return amount * rate;
        }
        return amount;
    }

    public static double convertFromETB(Context context, double amountETB, String toCurrency) {
        if ("USD".equalsIgnoreCase(toCurrency) || "$".equalsIgnoreCase(toCurrency)) {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            double rate = prefs.getFloat(KEY_RATE_USD_ETB, (float) usdToEtbRate);
            return amountETB / rate;
        }
        return amountETB;
    }

    public static String formatAmount(Context context, double amountETB) {
        PreferenceManager pm = new PreferenceManager(context);
        if (pm.isBalanceHidden()) {
            return "***";
        }

        String symbol = getCurrency(context);
        double convertedAmount = convertFromETB(context, amountETB, symbol);
        
        String formattedValue = String.format(java.util.Locale.US, "%.2f", convertedAmount);

        if (symbol.equals("ETB")) {
            return formattedValue + " ETB";
        } else {
            return symbol + " " + formattedValue;
        }
    }

    public static String formatAmount(Context context, String amountStr) {
        try {
            double amount = Double.parseDouble(amountStr.replace("$", "").replace("ETB", "").replace("€", "").trim());
            return formatAmount(context, amount);
        } catch (Exception e) {
            return amountStr;
        }
    }
}
