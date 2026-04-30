package com.example.personalfinancetracker.backend.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.personalfinancetracker.backend.model.Goal;
import java.util.List;

@Dao
public interface GoalDao {
    @Query("SELECT * FROM goals")
    LiveData<List<Goal>> getAllGoals();

    @Insert
    void insert(Goal goal);

    @Update
    void update(Goal goal);

    @Delete
    void delete(Goal goal);

    @Query("DELETE FROM goals")
    void deleteAll();
}
