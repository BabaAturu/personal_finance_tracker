package com.example.personalfinancetracker.backend.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.personalfinancetracker.backend.model.CategorySum;
import com.example.personalfinancetracker.backend.model.Transaction;
import java.util.List;

@Dao
public interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    LiveData<List<Transaction>> getAllTransactions();

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    List<Transaction> getAllTransactionsSync();

    @Query("SELECT * FROM transactions WHERE isIncome = 1 ORDER BY date DESC")
    LiveData<List<Transaction>> getIncomeTransactions();

    @Query("SELECT * FROM transactions WHERE isIncome = 0 ORDER BY date DESC")
    LiveData<List<Transaction>> getExpenseTransactions();

    // 5.1 Grouping Logic: Sum of expenses by category
    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE isIncome = 0 GROUP BY category")
    LiveData<List<CategorySum>> getExpenseSumByCategory();

    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE isIncome = 1 GROUP BY category")
    LiveData<List<CategorySum>> getIncomeSumByCategory();

    // 5.2 Date Filtering Logic: Get transactions between two timestamps
    @Query("SELECT * FROM transactions WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    LiveData<List<Transaction>> getTransactionsByDateRange(long startDate, long endDate);

    @Insert
    void insert(Transaction transaction);

    @Update
    void update(Transaction transaction);

    @Delete
    void delete(Transaction transaction);

    @Query("DELETE FROM transactions")
    void deleteAll();
}
