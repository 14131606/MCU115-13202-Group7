package com.example.currencybudgetapp.database;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "expenses")
public class Expense {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String username;     // 綁定使用者帳號
    private double amount;       // 金額
    private String currency;     // 幣別 (如 JPY, USD, TWD)
    private String category;     // 分類 (如 餐飲, 交通, 購物, 住宿)
    private String date;         // 日期 (yyyy-MM-dd)
    private String note;         // 備註

    @Ignore
    public Expense(double amount, String currency, String category, String date, String note) {
        this.username = "";
        this.amount = amount;
        this.currency = currency;
        this.category = category;
        this.date = date;
        this.note = note;
    }

    @Ignore
    public Expense(int id, double amount, String currency, String category, String date, String note) {
        this.id = id;
        this.username = "";
        this.amount = amount;
        this.currency = currency;
        this.category = category;
        this.date = date;
        this.note = note;
    }

    // Room 資料庫讀取用建構子
    public Expense(int id, String username, double amount, String currency, String category, String date, String note) {
        this.id = id;
        this.username = username;
        this.amount = amount;
        this.currency = currency;
        this.category = category;
        this.date = date;
        this.note = note;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}