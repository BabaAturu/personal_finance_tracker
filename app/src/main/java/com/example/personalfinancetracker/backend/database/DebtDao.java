package com.example.personalfinancetracker.backend.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.personalfinancetracker.backend.model.Debt;
import java.util.List;

@Dao
public interface DebtDao {
    @Query("SELECT * FROM debts")
    LiveData<List<Debt>> getAllDebts();

    @Insert
    void insert(Debt debt);

    @Update
    void update(Debt debt);

    @Delete
    void delete(Debt debt);

    @Query("DELETE FROM debts")
    void deleteAll();
}
