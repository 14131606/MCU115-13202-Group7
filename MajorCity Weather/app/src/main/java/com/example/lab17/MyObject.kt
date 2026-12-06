package com.example.lab17

data class MyObject(
    val name: String,
    val main: MainInfo
)

data class MainInfo(
    val temp: Double,
    val humidity: Int
)