package com.example.personalfinancetracker.backend.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.personalfinancetracker.backend.model.AuditLog;
import java.util.List;

@Dao
public interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    LiveData<List<AuditLog>> getAllLogs();

    @Insert
    void insert(AuditLog log);

    @Query("DELETE FROM audit_logs")
    void deleteAll();
}