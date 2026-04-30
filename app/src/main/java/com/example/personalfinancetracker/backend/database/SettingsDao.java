package com.example.personalfinancetracker.backend.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.example.personalfinancetracker.backend.model.AppSettings;

@Dao
public interface SettingsDao {
    @Query("SELECT * FROM settings WHERE id = 1")
    LiveData<AppSettings> getSettings();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(AppSettings settings);

    @Update
    void update(AppSettings settings);
}