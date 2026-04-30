package com.example.personalfinancetracker.backend.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.personalfinancetracker.backend.model.Category;
import java.util.List;

@Dao
public interface CategoryDao {
    @Query("SELECT * FROM categories")
    LiveData<List<Category>> getAllCategories();

    @Query("SELECT * FROM categories WHERE isIncome = :isIncome")
    LiveData<List<Category>> getCategoriesByType(boolean isIncome);

    @Query("SELECT * FROM categories WHERE name = :name LIMIT 1")
    Category getCategoryByNameSync(String name);

    @Insert
    void insert(Category category);

    @Update
    void update(Category category);

    @Delete
    void delete(Category category);

    @Query("DELETE FROM categories")
    void deleteAll();
}
