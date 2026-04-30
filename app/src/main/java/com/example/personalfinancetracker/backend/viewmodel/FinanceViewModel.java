package com.example.personalfinancetracker.backend.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.personalfinancetracker.backend.model.Account;
import com.example.personalfinancetracker.backend.model.AppSettings;
import com.example.personalfinancetracker.backend.model.AuditLog;
import com.example.personalfinancetracker.backend.model.Budget;
import com.example.personalfinancetracker.backend.model.Category;
import com.example.personalfinancetracker.backend.model.CategorySum;
import com.example.personalfinancetracker.backend.model.Debt;
import com.example.personalfinancetracker.backend.model.Goal;
import com.example.personalfinancetracker.backend.model.Group;
import com.example.personalfinancetracker.backend.model.RecurringTransaction;
import com.example.personalfinancetracker.backend.model.Transaction;
import com.example.personalfinancetracker.backend.model.User;
import com.example.personalfinancetracker.backend.repository.FinanceRepository;
import java.util.List;

public class FinanceViewModel extends AndroidViewModel {
    private FinanceRepository repository;

    public FinanceViewModel(@NonNull Application application) {
        super(application);
        repository = FinanceRepository.getInstance(application);
    }

    // Transaction Methods
    public LiveData<List<Transaction>> getAllTransactions() {
        return repository.getAllTransactions();
    }

    public LiveData<List<CategorySum>> getExpenseSumByCategory() {
        return repository.getExpenseSumByCategory();
    }

    public LiveData<List<CategorySum>> getIncomeSumByCategory() {
        return repository.getIncomeSumByCategory();
    }

    public void insertTransaction(Transaction transaction) {
        repository.insertTransaction(transaction);
    }

    public void updateTransaction(Transaction oldT, Transaction newT) {
        repository.updateTransaction(oldT, newT);
    }

    public void deleteTransaction(Transaction transaction) {
        repository.deleteTransaction(transaction);
    }

    public void deleteAllTransactions() {
        repository.deleteAllTransactions();
    }

    public void clearAllData() {
        repository.clearAllData();
    }

    // Account Methods
    public LiveData<List<Account>> getAllAccounts() {
        return repository.getAllAccounts();
    }

    public Account getAccountByNameSync(String name) {
        return repository.getAccountByNameSync(name);
    }

    public void insertAccount(Account account) {
        repository.insertAccount(account);
    }

    public void updateAccount(Account account) {
        repository.updateAccount(account);
    }

    public void deleteAccount(Account account) {
        repository.deleteAccount(account);
    }

    // Category Methods
    public LiveData<List<Category>> getAllCategories() {
        return repository.getAllCategories();
    }

    public LiveData<List<Category>> getCategoriesByType(boolean isIncome) {
        return repository.getCategoriesByType(isIncome);
    }

    public void insertCategory(Category category) {
        repository.insertCategory(category);
    }

    public void updateCategory(Category category) {
        repository.updateCategory(category);
    }

    public void deleteCategory(Category category) {
        repository.deleteCategory(category);
    }

    // Goal Methods
    public LiveData<List<Goal>> getAllGoals() {
        return repository.getAllGoals();
    }

    public void insertGoal(Goal goal) {
        repository.insertGoal(goal);
    }

    public void updateGoal(Goal goal) {
        repository.updateGoal(goal);
    }

    public void deleteGoal(Goal goal) {
        repository.deleteGoal(goal);
    }

    // Debt Methods
    public LiveData<List<Debt>> getAllDebts() {
        return repository.getAllDebts();
    }

    public void insertDebt(Debt debt) {
        repository.insertDebt(debt);
    }

    public void updateDebt(Debt debt) {
        repository.updateDebt(debt);
    }

    public void deleteDebt(Debt debt) {
        repository.deleteDebt(debt);
    }

    // Budget Methods
    public LiveData<List<Budget>> getAllBudgets() {
        return repository.getAllBudgets();
    }

    public void insertBudget(Budget budget) {
        repository.insertBudget(budget);
    }

    // User Profile Methods
    public LiveData<User> getUserProfile() {
        return repository.getUserProfile();
    }

    public void setUserProfile(User user) {
        repository.setUserProfile(user);
    }

    // App Settings Methods
    public LiveData<AppSettings> getSettings() {
        return repository.getSettings();
    }

    public void updateSettings(AppSettings settings) {
        repository.updateSettings(settings);
    }

    // Group Methods
    public LiveData<List<Group>> getAllGroups() {
        return repository.getAllGroups();
    }

    public void insertGroup(Group group) {
        repository.insertGroup(group);
    }

    // Audit Log Methods
    public LiveData<List<AuditLog>> getAllLogs() {
        return repository.getAllLogs();
    }

    public void insertLog(AuditLog log) {
        repository.insertLog(log);
    }

    // Recurring Transaction Methods
    public LiveData<List<RecurringTransaction>> getAllRecurring() {
        return repository.getAllRecurring();
    }

    public void insertRecurring(RecurringTransaction rt) {
        repository.insertRecurring(rt);
    }

    public void deleteRecurring(RecurringTransaction rt) {
        repository.deleteRecurring(rt);
    }
}
