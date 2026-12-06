package com.example.currencybudgetapp.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface ExpenseDao {
    @Insert
    void insert(Expense expense);

    @Update
    void update(Expense expense);

    @Delete
    void delete(Expense expense);

    @Query("SELECT * FROM expenses WHERE username = :username ORDER BY date DESC")
    LiveData<List<Expense>> getExpensesByUser(String username);

    @Query("SELECT * FROM expenses WHERE username = :username AND category = :category ORDER BY date DESC")
    LiveData<List<Expense>> getExpensesByUserAndCategory(String username, String category);

    @Query("SELECT SUM(amount) FROM expenses WHERE username = :username AND currency = :currency")
    LiveData<Double> getTotalByUserAndCurrency(String username, String currency);
}