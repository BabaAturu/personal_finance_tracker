package com.example.personalfinancetracker.backend.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import androidx.lifecycle.LiveData;
import com.example.personalfinancetracker.backend.database.*;
import com.example.personalfinancetracker.backend.model.*;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FinanceRepository {
    private static FinanceRepository instance;
    private final Context context;
    private TransactionDao transactionDao;
    private BudgetDao budgetDao;
    private UserDao userDao;
    private SettingsDao settingsDao;
    private GroupDao groupDao;
    private AuditLogDao auditLogDao;
    private RecurringTransactionDao recurringTransactionDao;
    private AccountDao accountDao;
    private CategoryDao categoryDao;
    private GoalDao goalDao;
    private DebtDao debtDao;
    private ExecutorService executorService;

    private FinanceRepository(Context context) {
        this.context = context.getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(context);
        transactionDao = db.transactionDao();
        budgetDao = db.budgetDao();
        userDao = db.userDao();
        settingsDao = db.settingsDao();
        groupDao = db.groupDao();
        auditLogDao = db.auditLogDao();
        recurringTransactionDao = db.recurringTransactionDao();
        accountDao = db.accountDao();
        categoryDao = db.categoryDao();
        goalDao = db.goalDao();
        debtDao = db.debtDao();
        executorService = Executors.newSingleThreadExecutor();
    }

    public static synchronized FinanceRepository getInstance(Context context) {
        if (instance == null) instance = new FinanceRepository(context);
        return instance;
    }

    // --- TRANSACTION METHODS ---
    public void insertTransaction(Transaction t) {
        executorService.execute(() -> {
            User user = userDao.getUserProfileSync();
            if (user != null) t.setUserId(user.getId());
            Account account = accountDao.getAccountByIdSync(t.getAccountId());
            if (account != null) {
                if (!t.isIncome() && !account.isCredit() && t.getAmount() > account.getBalance()) {
                    showToast("Insufficient Balance!");
                    return;
                }
                transactionDao.insert(t);
                double newBalance = t.isIncome() ? account.getBalance() + t.getAmount() : account.getBalance() - t.getAmount();
                account.setBalance(newBalance);
                accountDao.update(account);
                updateBudgetIfExpense(t);
            }
        });
    }

    public void updateTransaction(Transaction oldT, Transaction newT) {
        executorService.execute(() -> {
            deleteTransactionInternal(oldT);
            insertTransactionInternal(newT);
        });
    }

    private void deleteTransactionInternal(Transaction t) {
        Account acc = accountDao.getAccountByIdSync(t.getAccountId());
        if (acc != null) {
            acc.setBalance(t.isIncome() ? acc.getBalance() - t.getAmount() : acc.getBalance() + t.getAmount());
            accountDao.update(acc);
            if (!t.isIncome()) {
                Budget b = budgetDao.getBudgetByCategorySync(t.getCategory());
                if (b != null) { b.setSpent(Math.max(0, b.getSpent() - t.getAmount())); budgetDao.update(b); }
            }
        }
        transactionDao.delete(t);
    }

    private void insertTransactionInternal(Transaction t) {
        Account acc = accountDao.getAccountByIdSync(t.getAccountId());
        if (acc != null) {
            if (t.getUserId() <= 0) {
                t.setUserId(acc.getUserId());
            }
            transactionDao.insert(t);
            acc.setBalance(t.isIncome() ? acc.getBalance() + t.getAmount() : acc.getBalance() - t.getAmount());
            accountDao.update(acc);
            updateBudgetIfExpense(t);
        }
    }

    public void deleteTransaction(Transaction t) { executorService.execute(() -> deleteTransactionInternal(t)); }
    public void deleteAllTransactions() { executorService.execute(() -> transactionDao.deleteAll()); }
    public LiveData<List<Transaction>> getAllTransactions() { return transactionDao.getAllTransactions(); }
    public List<Transaction> getAllTransactionsSync() { return transactionDao.getAllTransactionsSync(); }
    public LiveData<List<CategorySum>> getExpenseSumByCategory() { return transactionDao.getExpenseSumByCategory(); }
    public LiveData<List<CategorySum>> getIncomeSumByCategory() { return transactionDao.getIncomeSumByCategory(); }

    private void updateBudgetIfExpense(Transaction t) {
        if (!t.isIncome()) {
            Budget b = budgetDao.getBudgetByCategorySync(t.getCategory());
            if (b != null) { b.setSpent(b.getSpent() + t.getAmount()); budgetDao.update(b); }
        }
    }

    // --- ACCOUNT METHODS ---
    public LiveData<List<Account>> getAllAccounts() { return accountDao.getAllAccounts(); }
    public Account getAccountByNameSync(String name) { return accountDao.getAccountByNameSync(name); }
    public void insertAccount(Account a) { executorService.execute(() -> accountDao.insert(a)); }
    public void updateAccount(Account a) { executorService.execute(() -> accountDao.update(a)); }
    public void deleteAccount(Account a) { executorService.execute(() -> accountDao.delete(a)); }

    // --- CATEGORY METHODS ---
    public LiveData<List<Category>> getAllCategories() { return categoryDao.getAllCategories(); }
    public LiveData<List<Category>> getCategoriesByType(boolean inc) { return categoryDao.getCategoriesByType(inc); }
    public void insertCategory(Category c) { executorService.execute(() -> categoryDao.insert(c)); }
    public void updateCategory(Category c) { executorService.execute(() -> categoryDao.update(c)); }
    public void deleteCategory(Category c) { executorService.execute(() -> categoryDao.delete(c)); }

    // --- GOAL, DEBT, BUDGET ---
    public LiveData<List<Goal>> getAllGoals() { return goalDao.getAllGoals(); }
    public void insertGoal(Goal g) { executorService.execute(() -> goalDao.insert(g)); }
    public void updateGoal(Goal g) { executorService.execute(() -> goalDao.update(g)); }
    public void deleteGoal(Goal g) { executorService.execute(() -> goalDao.delete(g)); }
    public LiveData<List<Debt>> getAllDebts() { return debtDao.getAllDebts(); }
    public void insertDebt(Debt d) {
        executorService.execute(() -> {
            debtDao.insert(d);
            Transaction t = new Transaction(0, d.getAccountId(), (d.isLent() ? "Lent to " : "Borrowed from ") + d.getPersonName(), System.currentTimeMillis(), d.getAmount(), d.isLent() ? "Lent" : "Borrowed", !d.isLent());
            insertTransactionInternal(t);
        });
    }
    public void updateDebt(Debt d) { executorService.execute(() -> debtDao.update(d)); }
    public void deleteDebt(Debt d) { executorService.execute(() -> debtDao.delete(d)); }
    public LiveData<List<Budget>> getAllBudgets() { return budgetDao.getAllBudgets(); }
    public void insertBudget(Budget b) { executorService.execute(() -> budgetDao.insert(b)); }

    // --- USER, SETTINGS, LOGS, GROUPS ---
    public LiveData<User> getUserProfile() { return userDao.getUserProfile(); }
    public void setUserProfile(User u) { executorService.execute(() -> userDao.setUserProfile(u)); }
    public LiveData<AppSettings> getSettings() { return settingsDao.getSettings(); }
    public void updateSettings(AppSettings s) { executorService.execute(() -> settingsDao.insertOrUpdate(s)); }
    public LiveData<List<Group>> getAllGroups() { return groupDao.getAllGroups(); }
    public void insertGroup(Group g) { executorService.execute(() -> groupDao.insert(g)); }
    public LiveData<List<AuditLog>> getAllLogs() { return auditLogDao.getAllLogs(); }
    public void insertLog(AuditLog l) { executorService.execute(() -> auditLogDao.insert(l)); }

    // --- RECURRING ---
    public LiveData<List<RecurringTransaction>> getAllRecurring() { return recurringTransactionDao.getAll(); }
    public void insertRecurring(RecurringTransaction rt) { executorService.execute(() -> { recurringTransactionDao.insert(rt); checkAndApplyRecurringTransactionsInternal(); }); }
    public void deleteRecurring(RecurringTransaction rt) { executorService.execute(() -> recurringTransactionDao.delete(rt)); }
    public void checkAndApplyRecurringTransactions() { executorService.execute(this::checkAndApplyRecurringTransactionsInternal); }

    private void checkAndApplyRecurringTransactionsInternal() {
        List<RecurringTransaction> list = recurringTransactionDao.getAllSync();
        long now = System.currentTimeMillis();
        Calendar cal = Calendar.getInstance();
        for (RecurringTransaction rt : list) {
            boolean apply = false;
            long last = rt.getLastAppliedTimestamp();
            if ("Daily".equalsIgnoreCase(rt.getFrequency())) { if (now - last > 23 * 60 * 60 * 1000) apply = true; }
            else if ("Weekly".equalsIgnoreCase(rt.getFrequency())) { if (cal.get(Calendar.DAY_OF_WEEK) == rt.getDayOfMonth() && now - last > 6 * 24 * 60 * 60 * 1000) apply = true; }
            else if ("Monthly".equalsIgnoreCase(rt.getFrequency())) { if (cal.get(Calendar.DAY_OF_MONTH) >= rt.getDayOfMonth()) { if (last == 0) apply = true; else { Calendar lCal = Calendar.getInstance(); lCal.setTimeInMillis(last); if (lCal.get(Calendar.MONTH) != cal.get(Calendar.MONTH)) apply = true; } } }
            if (apply) applyRecurringTransactionSync(rt, now);
        }
    }

    private void applyRecurringTransactionSync(RecurringTransaction rt, long ts) {
        Account acc = accountDao.getAccountByIdSync(rt.getAccountId());
        if (acc == null) return;
        Transaction t = new Transaction(acc.getUserId(), rt.getAccountId(), rt.getTitle(), ts, rt.getAmount(), rt.getCategory(), rt.isIncome());
        transactionDao.insert(t);
        acc.setBalance(rt.isIncome() ? acc.getBalance() + rt.getAmount() : acc.getBalance() - rt.getAmount());
        accountDao.update(acc);
        updateBudgetIfExpense(t);
        rt.setLastAppliedTimestamp(ts);
        recurringTransactionDao.update(rt);
    }

    public void checkAndEnsureDefaultCategories() {
        executorService.execute(() -> {
            String[] exp = {"Food", "Transport", "Shopping"}, inc = {"Salary", "Gift"};
            for (String s : exp) if (categoryDao.getCategoryByNameSync(s) == null) categoryDao.insert(new Category(s, 0, false, "#F44336"));
            for (String s : inc) if (categoryDao.getCategoryByNameSync(s) == null) categoryDao.insert(new Category(s, 0, true, "#4CAF50"));
        });
    }

    private void showToast(String m) { new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context, m, Toast.LENGTH_LONG).show()); }
    public void clearAllData() { executorService.execute(() -> { transactionDao.deleteAll(); accountDao.deleteAll(); categoryDao.deleteAll(); budgetDao.deleteAll(); recurringTransactionDao.deleteAll(); }); }
}
