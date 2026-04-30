package com.example.personalfinancetracker.backend.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "audit_logs")
public class AuditLog {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private String actionType;
    private long timestamp;

    public AuditLog(String actionType, long timestamp) {
        this.actionType = actionType;
        this.timestamp = timestamp;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}