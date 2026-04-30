package com.example.personalfinancetracker.backend.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;

import com.example.personalfinancetracker.backend.model.Account;
import com.example.personalfinancetracker.backend.model.Transaction;
import com.example.personalfinancetracker.backend.repository.FinanceRepository;
import com.example.personalfinancetracker.frontend.util.NotificationHelper;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SmsReceiver extends BroadcastReceiver {

    private static final String TAG = "SmsReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!"android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) return;

        Bundle bundle = intent.getExtras();
        if (bundle == null) return;

        Object[] pdus = (Object[]) bundle.get("pdus");
        if (pdus == null) return;

        for (Object pdu : pdus) {
            SmsMessage message = SmsMessage.createFromPdu((byte[]) pdu);
            String sender = message.getOriginatingAddress();
            String body = message.getMessageBody();

            Log.d(TAG, "SMS received from: " + sender + " Body: " + body);

            if (isFinancialSms(sender, body)) {
                parseAndSaveTransaction(context, body, sender);
            }
        }
    }

    private boolean isFinancialSms(String sender, String body) {
        if (sender == null) return false;
        String s = sender.toUpperCase();
        String b = body.toLowerCase();
        
        // Check for common bank names or shortcodes
        boolean isBank = s.contains("CBE") || s.contains("BOA") || s.contains("ABYSSINIA") || 
                         s.contains("AWASH") || s.contains("DASHEN") || s.contains("TELEBIRR") || 
                         s.contains("M-PESA") || s.contains("SAFARICOM") || s.equals("127") || s.equals("8897");
        
        // Also check if body contains "telebirr" as sometimes the sender is a number
        return isBank || b.contains("telebirr");
    }

    private void parseAndSaveTransaction(Context context, String body, String source) {
        new Thread(() -> {
            try {
                // Regex to capture ETB amount (e.g., ETB 100.00 or ETB100.00)
                Pattern amountPattern = Pattern.compile("(?:ETB|BIRR|Br|Amt:|Amount:)\\s*([\\d,]+\\.\\d{2})", Pattern.CASE_INSENSITIVE);
                Matcher matcher = amountPattern.matcher(body);
                
                double amount = 0;
                if (matcher.find()) {
                    String amountStr = matcher.group(1);
                    amount = Double.parseDouble(amountStr.replace(",", ""));
                }

                if (amount <= 0) return;

                boolean isIncome = false;
                String lowerBody = body.toLowerCase();
                
                // Detection logic for telebirr and CBE
                if (lowerBody.contains("received") || lowerBody.contains("credited") || 
                    lowerBody.contains("deposit") || lowerBody.contains("inward")) {
                    isIncome = true;
                } else if (lowerBody.contains("transferred") || lowerBody.contains("debited") || 
                         lowerBody.contains("withdrawn") || lowerBody.contains("paid") || 
                         lowerBody.contains("payment to")) {
                    isIncome = false;
                } else {
                    return;
                }

                FinanceRepository repository = FinanceRepository.getInstance(context);
                
                // Identify correct account
                String accountType = "Cash";
                if (source.contains("127") || lowerBody.contains("telebirr")) {
                    accountType = "telebirr";
                } else if (source.toUpperCase().contains("CBE") || source.contains("8897")) {
                    accountType = "CBE";
                } else if (source.toUpperCase().contains("M-PESA") || source.toUpperCase().contains("SAFARICOM")) {
                    accountType = "M-PESA";
                }
                
                Account targetAccount = repository.getAccountByNameSync(accountType);
                int accountId = (targetAccount != null) ? targetAccount.getId() : 1;

                String transactionType = isIncome ? "Income" : "Expense";
                String title = transactionType + " via " + accountType;
                String category = isIncome ? "Salary" : "Others";

                Transaction transaction = new Transaction(1, accountId, title, System.currentTimeMillis(), amount, category, isIncome);
                repository.insertTransaction(transaction);

                // Notification to user
                String finalAmount = amount + " ETB";
                String notificationMsg = (isIncome ? "አዲስ የገቢ ሂሳብ ተመዝግቧል: " : "አዲስ የወጪ ሂሳብ ተመዝግቧል: ") + finalAmount + " (" + accountType + ")";
                NotificationHelper.showBudgetAlert(context, "የፋይናንስ መዝገብ", notificationMsg);
                
                Log.d(TAG, "Successfully auto-logged " + accountType + " transaction: " + amount);

            } catch (Exception e) {
                Log.e(TAG, "Error parsing financial SMS", e);
            }
        }).start();
    }
}
