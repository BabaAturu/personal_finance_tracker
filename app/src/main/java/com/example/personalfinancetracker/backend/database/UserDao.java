package com.example.personalfinancetracker.backend.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.example.personalfinancetracker.backend.model.User;

@Dao
public interface UserDao {
    @Query("SELECT * FROM user_profile LIMIT 1")
    LiveData<User> getUserProfile();

    @Query("SELECT * FROM user_profile LIMIT 1")
    User getUserProfileSync();

    @Query("SELECT * FROM user_profile WHERE email = :email AND password = :password LIMIT 1")
    User login(String email, String password);

    @Query("SELECT * FROM user_profile WHERE email = :email LIMIT 1")
    User getUserByEmail(String email);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long setUserProfile(User user);

    @Update
    void update(User user);

    @Query("DELETE FROM user_profile")
    void deleteAll();
}