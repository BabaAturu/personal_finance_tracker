package com.example.personalfinancetracker.frontend.ui.activity;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StrikethroughSpan;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.network.ChapaRequest;
import com.example.personalfinancetracker.backend.network.ChapaResponse;
import com.example.personalfinancetracker.backend.network.RetrofitClient;
import com.example.personalfinancetracker.backend.utils.PreferenceManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import java.util.UUID;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PremiumActivity extends AppCompatActivity {

    private static final int METHOD_TELEBIRR = 1;
    private static final int METHOD_MPESA = 2;
    private static final int METHOD_CBE = 3;
    private static final int METHOD_CARD = 4;
    
    private PreferenceManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_premium);
        
        prefManager = new PreferenceManager(this);

        if (findViewById(R.id.btnClosePremium) != null) {
            findViewById(R.id.btnClosePremium).setOnClickListener(v -> finish());
        }
        
        MaterialButton btnBuy = findViewById(R.id.btnBuyPremium);
        if (btnBuy != null) {
            setupBuyButtonText(btnBuy);
            btnBuy.setOnClickListener(v -> {
                if (prefManager.isPremium()) {
                    Toast.makeText(this, "You are already a VIP member!", Toast.LENGTH_SHORT).show();
                } else {
                    showPaymentMethodDialog();
                }
            });
        }
    }

    private void setupBuyButtonText(MaterialButton button) {
        String originalText = "ACTIVATE VIP - $9.99 2.5$ (150 ETB)";
        SpannableString spannable = new SpannableString(originalText);
        
        // Find position of $9.99 to strike it through and color it red
        int start = originalText.indexOf("$9.99");
        int end = start + "$9.99".length();
        
        if (start != -1) {
            spannable.setSpan(new StrikethroughSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            spannable.setSpan(new ForegroundColorSpan(Color.RED), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        
        button.setText(spannable);
    }

    private void showPaymentMethodDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_payment_method, null);
        
        View.OnClickListener listener = v -> {
            dialog.dismiss();
            int method = METHOD_TELEBIRR;
            if (v.getId() == R.id.btnMpesa) method = METHOD_MPESA;
            if (v.getId() == R.id.btnCBE) method = METHOD_CBE;
            if (v.getId() == R.id.btnCard) method = METHOD_CARD;
            showPaymentInputDialog(method);
        };

        view.findViewById(R.id.btnTelebirr).setOnClickListener(listener);
        view.findViewById(R.id.btnMpesa).setOnClickListener(listener);
        view.findViewById(R.id.btnCBE).setOnClickListener(listener);
        view.findViewById(R.id.btnCard).setOnClickListener(listener);

        dialog.setContentView(view);
        dialog.show();
    }

    private void showPaymentInputDialog(int methodType) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_payment_input, null);

        ImageView ivLogo = view.findViewById(R.id.ivSelectedMethodLogo);
        TextView tvTitle = view.findViewById(R.id.tvPaymentTitle);
        View layoutPhone = view.findViewById(R.id.layoutPhoneInput);
        View layoutCard = view.findViewById(R.id.layoutCardInput);
        EditText etPhone = view.findViewById(R.id.etPhoneNumber);

        switch (methodType) {
            case METHOD_TELEBIRR:
                tvTitle.setText("Telebirr Payment");
                ivLogo.setImageResource(R.drawable.telebirr_logo);
                break;
            case METHOD_MPESA:
                tvTitle.setText("M-Pesa Payment");
                ivLogo.setImageResource(R.drawable.mpesa_logo);
                break;
            case METHOD_CBE:
                tvTitle.setText("CBE Birr Payment");
                ivLogo.setImageResource(R.drawable.abay_logo);
                break;
            case METHOD_CARD:
                tvTitle.setText("Card Payment");
                ivLogo.setImageResource(R.drawable.mastercard_logo);
                layoutPhone.setVisibility(View.GONE);
                layoutCard.setVisibility(View.VISIBLE);
                break;
        }

        view.findViewById(R.id.btnConfirmPayment).setOnClickListener(v -> {
            String phone = etPhone.getText().toString().trim();
            if (methodType != METHOD_CARD && phone.isEmpty()) {
                etPhone.setError("Phone number required");
                return;
            }
            dialog.dismiss();
            startChapaPayment(phone);
        });

        dialog.setContentView(view);
        dialog.show();
    }

    private void startChapaPayment(String phone) {
        Toast.makeText(this, "Initializing Chapa Payment...", Toast.LENGTH_SHORT).show();
        
        String fullPhone = phone.isEmpty() ? "" : "+251" + phone;
        String txRef = "TX-" + UUID.randomUUID().toString().substring(0, 8);
        
        ChapaRequest request = new ChapaRequest(
                "150.00",
                "ETB",
                "user@example.com",
                "Guest",
                "User",
                fullPhone,
                txRef,
                "https://chapa.co"
        );

        RetrofitClient.getApiService().initializeChapaPayment(request).enqueue(new Callback<ChapaResponse>() {
            @Override
            public void onResponse(@NonNull Call<ChapaResponse> call, @NonNull Response<ChapaResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String checkoutUrl = response.body().getData().getCheckoutUrl();
                    openChapaWebView(checkoutUrl);
                } else {
                    Toast.makeText(PremiumActivity.this, "Demo Mode: API Key missing or invalid", Toast.LENGTH_SHORT).show();
                    openChapaWebView("https://chapa.co"); 
                }
            }

            @Override
            public void onFailure(@NonNull Call<ChapaResponse> call, @NonNull Throwable t) {
                Toast.makeText(PremiumActivity.this, "Network Error. Check Connection.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void openChapaWebView(String url) {
        BottomSheetDialog webDialog = new BottomSheetDialog(this, R.style.FullScreenBottomSheetDialog);
        View view = getLayoutInflater().inflate(R.layout.layout_chapa_webview, null);
        
        WebView webView = view.findViewById(R.id.chapaWebView);
        ProgressBar progressBar = view.findViewById(R.id.webProgress);
        
        webView.getSettings().setJavaScriptEnabled(true);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
                if (url.contains("success") || url.contains("checkout/complete")) {
                    prefManager.setPremium(true);
                    Toast.makeText(PremiumActivity.this, "Payment Successful! VIP Activated.", Toast.LENGTH_LONG).show();
                    webDialog.dismiss();
                    finish();
                }
            }
        });

        webView.loadUrl(url);
        view.findViewById(R.id.btnCloseWeb).setOnClickListener(v -> webDialog.dismiss());
        
        webDialog.setContentView(view);
        webDialog.show();
    }
}