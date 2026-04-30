package com.example.personalfinancetracker.backend.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.personalfinancetracker.backend.model.RecurringTransaction;
import java.util.List;

@Dao
public interface RecurringTransactionDao {
    @Query("SELECT * FROM recurring_transactions")
    LiveData<List<RecurringTransaction>> getAll();

    @Query("SELECT * FROM recurring_transactions")
    List<RecurringTransaction> getAllSync();

    @Insert
    void insert(RecurringTransaction rt);

    @Update
    void update(RecurringTransaction rt);

    @Delete
    void delete(RecurringTransaction rt);

    @Query("DELETE FROM recurring_transactions")
    void deleteAll();
}
