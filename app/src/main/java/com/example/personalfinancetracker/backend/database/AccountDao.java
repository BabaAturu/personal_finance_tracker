package com.example.personalfinancetracker.backend.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.personalfinancetracker.backend.model.Account;
import java.util.List;

@Dao
public interface AccountDao {
    @Query("SELECT * FROM accounts")
    LiveData<List<Account>> getAllAccounts();

    @Query("SELECT * FROM accounts")
    List<Account> getAllAccountsSync();

    @Query("SELECT * FROM accounts WHERE name = :name LIMIT 1")
    Account getAccountByNameSync(String name);

    @Query("SELECT * FROM accounts WHERE id = :id LIMIT 1")
    Account getAccountByIdSync(int id);

    @Query("SELECT * FROM accounts WHERE type = 'Current Account' OR name = 'Main' LIMIT 1")
    Account getMainAccountSync();

    @Insert
    void insert(Account account);

    @Update
    void update(Account account);

    @Query("UPDATE accounts SET balance = balance + :amount WHERE id = :accountId")
    void updateBalance(int accountId, double amount);

    @Delete
    void delete(Account account);

    @Query("DELETE FROM accounts")
    void deleteAll();
}
