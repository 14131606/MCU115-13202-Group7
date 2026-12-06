package com.example.currencybudgetapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.example.currencybudgetapp.database.Expense
import com.example.currencybudgetapp.database.ExpenseRepository

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ExpenseRepository = ExpenseRepository(application)
    private val currentUsername: String = AuthManager(application).currentUser().ifEmpty { "default" }

    val allExpenses: LiveData<List<Expense>> = repository.getExpensesByUser(currentUsername)

    fun insert(expense: Expense) {
        expense.username = currentUsername
        repository.insert(expense)
    }

    fun update(expense: Expense) {
        expense.username = currentUsername
        repository.update(expense)
    }

    fun delete(expense: Expense) {
        repository.delete(expense)
    }
}