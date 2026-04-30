package com.example.personalfinancetracker.frontend.ui.fragment;

import android.app.DatePickerDialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.personalfinancetracker.R;
import com.example.personalfinancetracker.backend.model.Account;
import com.example.personalfinancetracker.backend.model.AppSettings;
import com.example.personalfinancetracker.backend.network.BitgetApiService;
import com.example.personalfinancetracker.backend.network.RetrofitClient;
import com.example.personalfinancetracker.backend.viewmodel.FinanceViewModel;
import com.example.personalfinancetracker.backend.utils.AppUtils;
import com.example.personalfinancetracker.frontend.util.CurrencyManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BalanceFragment extends Fragment {

    private FinanceViewModel viewModel;
    private RecyclerView rvAccounts;
    private AccountAdapter adapter;
    private TextView tvTotalBalance;
    private View emptyState;
    private boolean isKeyVisible = false, isSecretVisible = false, isPassVisible = false;
    
    private String selectedAccountType = "Cash";
    private String selectedCurrency = "ETB";
    private String selectedPaymentDate = "None";
    private int selectedIconRes = android.R.drawable.ic_menu_gallery;
    private boolean isCredit = false;
    private int currentUserId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_balance, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(FinanceViewModel.class);

        rvAccounts = view.findViewById(R.id.rvAccounts);
        tvTotalBalance = view.findViewById(R.id.tvTotalBalance);
        emptyState = view.findViewById(R.id.llEmptyState);

        view.findViewById(R.id.btnAddAccount).setOnClickListener(v -> showAddAccountDialog());
        view.findViewById(R.id.tvTapToCreate).setOnClickListener(v -> showAddAccountDialog());
        
        view.findViewById(R.id.btnSyncBinance).setOnClickListener(v -> checkAndSyncExchange("Binance"));
        view.findViewById(R.id.btnSyncBybit).setOnClickListener(v -> checkAndSyncExchange("Bybit"));
        view.findViewById(R.id.btnSyncBitget).setOnClickListener(v -> checkAndSyncExchange("Bitget"));

        view.findViewById(R.id.btnClearHistoryBalance).setOnClickListener(v -> showClearHistoryConfirmation());

        setupRecyclerView();
        observeData();
    }

    private void showClearHistoryConfirmation() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Clear History")
                .setMessage("Are you sure you want to delete ALL transactions and accounts? This cannot be undone.")
                .setPositiveButton("Clear All", (dialog, which) -> {
                    viewModel.clearAllData();
                    Toast.makeText(getContext(), "History cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupRecyclerView() {
        rvAccounts.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AccountAdapter(requireContext(), account -> showDeleteConfirmation(account));
        rvAccounts.setAdapter(adapter);
    }

    private void showDeleteConfirmation(Account account) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to delete this account?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    viewModel.deleteAccount(account);
                    Toast.makeText(getContext(), "Account deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void observeData() {
        viewModel.getUserProfile().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                currentUserId = user.getId();
            }
        });

        viewModel.getAllAccounts().observe(getViewLifecycleOwner(), accounts -> {
            if (accounts == null || accounts.isEmpty()) {
                emptyState.setVisibility(View.VISIBLE);
                rvAccounts.setVisibility(View.GONE);
                tvTotalBalance.setText(CurrencyManager.formatAmount(requireContext(), 0.0));
            } else {
                emptyState.setVisibility(View.GONE);
                rvAccounts.setVisibility(View.VISIBLE);
                double totalETB = 0;
                for (Account acc : accounts) {
                    totalETB += CurrencyManager.convertToETB(requireContext(), acc.getBalance(), acc.getCurrency());
                }
                tvTotalBalance.setText(CurrencyManager.formatAmount(requireContext(), totalETB));
                adapter.setList(accounts);
            }
        });
    }

    private void syncBitget(AppSettings settings) {
        if (settings.getBitgetApiKey() == null || settings.getBitgetApiKey().isEmpty()) {
            Toast.makeText(getContext(), "Bitget API keys not configured", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(getContext(), "Connecting to Bitget...", Toast.LENGTH_SHORT).show();
        
        String apiKey = settings.getBitgetApiKey();
        String apiSecret = settings.getBitgetApiSecret();
        String passphrase = settings.getBitgetPassphrase();
        String timestamp = String.valueOf(System.currentTimeMillis());
        String method = "GET";
        String requestPath = "/api/v2/spot/account/assets";
        
        String signature = AppUtils.generateBitgetSignature(timestamp, method, requestPath, null, apiSecret);

        BitgetApiService api = RetrofitClient.getBitgetClient().create(BitgetApiService.class);
        api.getAssets(apiKey, signature, passphrase, timestamp).enqueue(new retrofit2.Callback<BitgetApiService.BitgetAssetResponse>() {
            @Override
            public void onResponse(retrofit2.Call<BitgetApiService.BitgetAssetResponse> call, retrofit2.Response<BitgetApiService.BitgetAssetResponse> response) {
                if (response.isSuccessful() && response.body() != null && "00000".equals(response.body().code)) {
                    double totalUsd = 0;
                    if (response.body().data != null) {
                        for (BitgetApiService.AssetData asset : response.body().data) {
                            try {
                                if (asset.available != null) {
                                    totalUsd += Double.parseDouble(asset.available);
                                }
                            } catch (Exception e) {}
                        }
                    }
                    
                    final double finalBalance = totalUsd;
                    new Thread(() -> {
                        Account existing = viewModel.getAccountByNameSync("Bitget Wallet");
                        if (existing != null) {
                            existing.setBalance(finalBalance);
                            viewModel.updateAccount(existing);
                        } else {
                            if (currentUserId == -1 && viewModel.getUserProfile().getValue() != null) {
                                currentUserId = viewModel.getUserProfile().getValue().getId();
                            }
                            if (currentUserId != -1) {
                                viewModel.insertAccount(new Account(currentUserId, "Bitget Wallet", "Bitget Spot Balance", "Cryptocurrency", finalBalance, 0, 0, false, "#00F0FF", "USD", "None", android.R.drawable.ic_dialog_info));
                            }
                        }
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Bitget Sync Successful!", Toast.LENGTH_SHORT).show());
                        }
                    }).start();
                } else {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Sync Failed. Check API keys.", Toast.LENGTH_SHORT).show());
                    }
                }
            }

            @Override
            public void onFailure(retrofit2.Call<BitgetApiService.BitgetAssetResponse> call, Throwable t) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }
        });
    }

    private void checkAndSyncExchange(String exchange) {
        viewModel.getSettings().observe(getViewLifecycleOwner(), settings -> {
            AppSettings s = (settings != null) ? settings : new AppSettings();
            showApiKeySetupDialog(exchange, s);
        });
    }

    private void showApiKeySetupDialog(String exchange, AppSettings settings) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View v = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_account, null);
        dialog.setContentView(v);

        ((TextView) v.findViewById(R.id.tvAccountDialogTitle)).setText("Edit " + exchange + " API");
        v.findViewById(R.id.llTabContainer).setVisibility(View.GONE);
        v.findViewById(R.id.tvAccountType).setVisibility(View.GONE);
        v.findViewById(R.id.etCreditLimit).setVisibility(View.GONE);
        v.findViewById(R.id.tvPaymentDate).setVisibility(View.GONE);
        v.findViewById(R.id.tvChooseIcon).setVisibility(View.GONE);

        EditText etKey = v.findViewById(R.id.etAccountName);
        EditText etSecret = v.findViewById(R.id.etAmountAccount);
        EditText etPass = v.findViewById(R.id.etPassphrase);
        View passCont = v.findViewById(R.id.llPassphraseContainer);

        if (exchange.equals("Bitget")) {
            etKey.setText(settings.getBitgetApiKey());
            etSecret.setText(settings.getBitgetApiSecret());
            etPass.setText(settings.getBitgetPassphrase());
            passCont.setVisibility(View.VISIBLE);
        } else if (exchange.equals("Binance")) {
            etKey.setText(settings.getBinanceApiKey());
            etSecret.setText(settings.getBinanceApiSecret());
        } else if (exchange.equals("Bybit")) {
            etKey.setText(settings.getBybitApiKey());
            etSecret.setText(settings.getBybitApiSecret());
        }

        etKey.setHint(exchange + " API Key");
        etKey.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etSecret.setHint(exchange + " API Secret");
        etSecret.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        v.findViewById(R.id.btnPasteKey).setOnClickListener(view -> paste(etKey));
        v.findViewById(R.id.btnPasteSecret).setOnClickListener(view -> paste(etSecret));
        v.findViewById(R.id.btnPastePass).setOnClickListener(view -> paste(etPass));

        v.findViewById(R.id.btnToggleKey).setOnClickListener(view -> {
            isKeyVisible = !isKeyVisible;
            toggle(etKey, (ImageButton) view, isKeyVisible);
        });
        v.findViewById(R.id.btnToggleSecret).setOnClickListener(view -> {
            isSecretVisible = !isSecretVisible;
            toggle(etSecret, (ImageButton) view, isSecretVisible);
        });
        v.findViewById(R.id.btnTogglePass).setOnClickListener(view -> {
            isPassVisible = !isPassVisible;
            toggle(etPass, (ImageButton) view, isPassVisible);
        });

        v.findViewById(R.id.btnToggleKey).setVisibility(View.VISIBLE);
        v.findViewById(R.id.btnPasteKey).setVisibility(View.VISIBLE);
        v.findViewById(R.id.btnToggleSecret).setVisibility(View.VISIBLE);
        v.findViewById(R.id.btnPasteSecret).setVisibility(View.VISIBLE);

        Button btnAction = v.findViewById(R.id.btnAddAccountFinal);
        btnAction.setText("Update & Sync");
        btnAction.setOnClickListener(view -> {
            String k = etKey.getText().toString();
            String s = etSecret.getText().toString();
            String p = etPass.getText().toString();
            
            if (!k.isEmpty() && !s.isEmpty()) {
                if (exchange.equals("Bitget")) {
                    settings.setBitgetApiKey(k);
                    settings.setBitgetApiSecret(s);
                    settings.setBitgetPassphrase(p);
                } else if (exchange.equals("Binance")) {
                    settings.setBinanceApiKey(k);
                    settings.setBinanceApiSecret(s);
                } else if (exchange.equals("Bybit")) {
                    settings.setBybitApiKey(k);
                    settings.setBybitApiSecret(s);
                }
                viewModel.updateSettings(settings);
                dialog.dismiss();
                syncBitget(settings);
            } else {
                Toast.makeText(getContext(), "Fill required fields", Toast.LENGTH_SHORT).show();
            }
        });
        dialog.show();
    }

    private void paste(EditText et) {
        ClipboardManager cb = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        if (cb != null && cb.hasPrimaryClip()) {
            et.setText(cb.getPrimaryClip().getItemAt(0).getText());
        }
    }

    private void toggle(EditText et, ImageButton btn, boolean visible) {
        et.setInputType(visible ? InputType.TYPE_CLASS_TEXT : (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD));
        btn.setImageResource(visible ? android.R.drawable.ic_menu_close_clear_cancel : android.R.drawable.ic_menu_view);
        et.setSelection(et.getText().length());
    }

    public void showAddAccountDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View v = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_account, null);
        dialog.setContentView(v);
        viewHideShow(v);
        
        TextView tvAccountType = v.findViewById(R.id.tvAccountType);
        TextView tvCurrency = v.findViewById(R.id.tvCurrency);
        TextView tvPaymentDate = v.findViewById(R.id.tvPaymentDate);
        TextView tvChooseIcon = v.findViewById(R.id.tvChooseIcon);
        TextView tabCredit = v.findViewById(R.id.tabCredit);
        TextView tabBalance = v.findViewById(R.id.tabBalance);
        EditText etCreditLimit = v.findViewById(R.id.etCreditLimit);
        
        selectedAccountType = "Cash";
        selectedCurrency = "ETB";
        selectedPaymentDate = "None";
        selectedIconRes = android.R.drawable.ic_menu_gallery;
        isCredit = false;

        etCreditLimit.setVisibility(View.GONE);
        
        tvAccountType.setText(String.format(getString(R.string.account_type_label), selectedAccountType));
        tvCurrency.setText(selectedCurrency + " ▼");
        tvPaymentDate.setText(String.format(getString(R.string.payment_date_label), selectedPaymentDate));
        tvChooseIcon.setText(getString(R.string.choose_an_icon));

        tabCredit.setOnClickListener(view -> {
            isCredit = true;
            tabCredit.setBackgroundResource(R.drawable.bg_tab_active);
            tabCredit.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            tabBalance.setBackgroundResource(0);
            tabBalance.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            etCreditLimit.setVisibility(View.VISIBLE);
        });

        tabBalance.setOnClickListener(view -> {
            isCredit = false;
            tabBalance.setBackgroundResource(R.drawable.bg_tab_active);
            tabBalance.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            tabCredit.setBackgroundResource(0);
            tabCredit.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            etCreditLimit.setVisibility(View.GONE);
        });

        tvCurrency.setOnClickListener(view -> {
            String[] currencies = {"ETB", "USD", "EUR", "GBP"};
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.select_currency)
                    .setItems(currencies, (d, which) -> {
                        selectedCurrency = currencies[which];
                        tvCurrency.setText(selectedCurrency + " ▼");
                    }).show();
        });

        tvPaymentDate.setOnClickListener(view -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(requireContext(), (view1, year, month, dayOfMonth) -> {
                selectedPaymentDate = dayOfMonth + "/" + (month + 1) + "/" + year;
                tvPaymentDate.setText(String.format(getString(R.string.payment_date_label), selectedPaymentDate));
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        tvAccountType.setOnClickListener(view -> {
            List<AccountTypeItem> typeItems = getAccountTypeItems();
            
            ArrayAdapter<AccountTypeItem> typeAdapter = new ArrayAdapter<AccountTypeItem>(requireContext(), R.layout.item_account_type, typeItems) {
                @NonNull
                @Override
                public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                    if (convertView == null) {
                        convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_account_type, parent, false);
                    }
                    AccountTypeItem item = getItem(position);
                    ImageView icon = convertView.findViewById(R.id.ivAccountTypeIcon);
                    TextView name = convertView.findViewById(R.id.tvAccountTypeName);
                    if (item != null) {
                        icon.setImageResource(item.icon);
                        name.setText(item.name);
                    }
                    return convertView;
                }
            };

            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.select_account_type)
                    .setAdapter(typeAdapter, (d, which) -> {
                        AccountTypeItem selected = typeItems.get(which);
                        selectedAccountType = selected.name;
                        selectedIconRes = selected.icon;
                        tvAccountType.setText(String.format(getString(R.string.account_type_label), selectedAccountType));
                        tvChooseIcon.setText("Icon: " + selectedAccountType);
                    }).show();
        });

        v.findViewById(R.id.btnAddAccountFinal).setOnClickListener(view -> {
            String name = ((EditText)v.findViewById(R.id.etAccountName)).getText().toString().trim();
            String amountStr = ((EditText)v.findViewById(R.id.etAmountAccount)).getText().toString().trim();

            if (currentUserId == -1 && viewModel.getUserProfile().getValue() != null) {
                currentUserId = viewModel.getUserProfile().getValue().getId();
            }

            if (!name.isEmpty() && !amountStr.isEmpty()) {
                if (currentUserId != -1) {
                    try {
                        double amount = Double.parseDouble(amountStr);
                        viewModel.insertAccount(new Account(currentUserId, name, "Main Account", selectedAccountType, amount, 0, 0, isCredit, "#00BCD4", selectedCurrency, selectedPaymentDate, selectedIconRes));
                        dialog.dismiss();
                        Toast.makeText(getContext(), "Account Added!", Toast.LENGTH_SHORT).show();
                    } catch (NumberFormatException e) {
                        Toast.makeText(getContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getContext(), "User session not found. Please log in again.", Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(getContext(), R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
            }
        });
        
        v.findViewById(R.id.btnCancelAccount).setOnClickListener(view -> dialog.dismiss());
        v.findViewById(R.id.btnBackAccount).setOnClickListener(view -> dialog.dismiss());

        dialog.show();
    }

    private List<AccountTypeItem> getAccountTypeItems() {
        List<AccountTypeItem> items = new ArrayList<>();
        items.add(new AccountTypeItem("Cash", android.R.drawable.ic_menu_gallery));
        items.add(new AccountTypeItem("CBE", R.drawable.cbe_logo));
        items.add(new AccountTypeItem("telebirr", R.drawable.telebirr_logo));
        items.add(new AccountTypeItem("M-PESA (Safaricom)", R.drawable.mpesa_logo));
        items.add(new AccountTypeItem("Awash Bank", R.drawable.awash_logo));
        items.add(new AccountTypeItem("Dashen Bank", R.drawable.dashen_logo));
        items.add(new AccountTypeItem("Abyssinia", R.drawable.abyssinia_logo));
        items.add(new AccountTypeItem("Wegagen", R.drawable.wegagen_logo));
        items.add(new AccountTypeItem("Hibret Bank", R.drawable.hibret_logo));
        items.add(new AccountTypeItem("Nib Bank", R.drawable.nib_logo));
        items.add(new AccountTypeItem("Abay Bank", R.drawable.abay_logo));
        items.add(new AccountTypeItem("Master Card", R.drawable.mastercard_logo));
        items.add(new AccountTypeItem("Visa", R.drawable.ic_visa));
        items.add(new AccountTypeItem("Cryptocurrency", R.drawable.ic_crypto));
        return items;
    }

    private static class AccountTypeItem {
        String name;
        int icon;
        AccountTypeItem(String name, int icon) { this.name = name; this.icon = icon; }
    }
    
    private void viewHideShow(View v) {
        v.findViewById(R.id.btnToggleKey).setVisibility(View.GONE);
        v.findViewById(R.id.btnPasteKey).setVisibility(View.GONE);
        v.findViewById(R.id.btnToggleSecret).setVisibility(View.GONE);
        v.findViewById(R.id.btnPasteSecret).setVisibility(View.GONE);
        v.findViewById(R.id.llPassphraseContainer).setVisibility(View.GONE);
    }

    private static class AccountAdapter extends RecyclerView.Adapter<AccountAdapter.VH> {
        private List<Account> list = new ArrayList<>();
        private final OnAccountLongClickListener listener;
        private final Context context;

        public interface OnAccountLongClickListener {
            void onLongClick(Account account);
        }

        AccountAdapter(Context context, OnAccountLongClickListener listener) {
            this.context = context;
            this.listener = listener;
        }

        void setList(List<Account> list) { this.list = list; notifyDataSetChanged(); }

        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_account_card, parent, false));
        }

        @Override public void onBindViewHolder(@NonNull VH holder, int position) {
            Account acc = list.get(position);
            holder.name.setText(acc.getName());
            holder.desc.setText(acc.getAccountType());
            
            // Use CurrencyManager to format account balance
            double balanceETB = CurrencyManager.convertToETB(context, acc.getBalance(), acc.getCurrency());
            holder.balance.setText(CurrencyManager.formatAmount(context, balanceETB));
            
            if (acc.getIconRes() != 0) {
                holder.icon.setImageResource(acc.getIconRes());
                holder.icon.setImageTintList(null);
            }

            holder.itemView.setOnLongClickListener(v -> {
                if (listener != null) listener.onLongClick(acc);
                return true;
            });
        }
        @Override public int getItemCount() { return list.size(); }
        static class VH extends RecyclerView.ViewHolder {
            TextView name, desc, balance;
            ImageView icon;
            VH(View v) { super(v);
                name = v.findViewById(R.id.tvAccountName);
                desc = v.findViewById(R.id.tvAccountDesc);
                balance = v.findViewById(R.id.tvAccountBalance);
                icon = v.findViewById(R.id.ivAccountIcon);
            }
        }
    }
}
