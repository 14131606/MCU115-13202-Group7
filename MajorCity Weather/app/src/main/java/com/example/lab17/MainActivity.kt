package com.example.lab17

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.gson.Gson
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException

class MainActivity : AppCompatActivity() {
    private lateinit var spinnerCity: Spinner
    private lateinit var btnQuery: Button

    // 1. 下拉選單顯示的 20 個台灣城市名稱（完全比照作業截圖順序）
    private val displayCities = listOf(
        "Taipei", "New Taipei", "Taoyuan", "Hsinchu", "Miaoli",
        "Taichung", "Changhua", "Nantou", "Yunlin", "Chiayi",
        "Tainan", "Kaohsiung", "Pingtung", "Yilan", "Hualien",
        "Taitung", "Keelung", "Penghu", "Kinmen", "Lianjiang"
    )

    // 2. 對應 OpenWeatherMap API 可正確查詢的城市參數（如雲林->斗六、澎湖->馬公、連江->南竿）
    private val apiQueryMap = mapOf(
        "Taipei" to "Taipei",
        "New Taipei" to "New Taipei",
        "Taoyuan" to "Taoyuan",
        "Hsinchu" to "Hsinchu",
        "Miaoli" to "Miaoli",
        "Taichung" to "Taichung",
        "Changhua" to "Changhua",
        "Nantou" to "Nantou",
        "Yunlin" to "Douliu",
        "Chiayi" to "Chiayi",
        "Tainan" to "Tainan",
        "Kaohsiung" to "Kaohsiung",
        "Pingtung" to "Pingtung",
        "Yilan" to "Yilan",
        "Hualien" to "Hualien",
        "Taitung" to "Taitung",
        "Keelung" to "Keelung",
        "Penghu" to "Magong",
        "Kinmen" to "Jincheng",
        "Lianjiang" to "Nangan"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 綁定 Spinner 與 Button
        spinnerCity = findViewById(R.id.spinnerCity)
        btnQuery = findViewById(R.id.btnQuery)

        // 設定 Spinner 下拉選單資料
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, displayCities)
        spinnerCity.adapter = adapter

        // 設定按鈕點擊事件
        btnQuery.setOnClickListener {
            btnQuery.isEnabled = false
            val selectedCity = spinnerCity.selectedItem.toString()
            setRequest(selectedCity)
        }
    }

    // 發送請求
    private fun setRequest(selectedCity: String) {
        val apiKey = "af725ca23a9b7df7b325650a82c14d31"
        val queryCity = apiQueryMap[selectedCity] ?: selectedCity
        val url = "https://api.openweathermap.org/data/2.5/weather?q=$queryCity,TW&units=metric&appid=$apiKey"

        val req = Request.Builder()
            .url(url)
            .build()

        OkHttpClient().newCall(req).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                val json = response.body?.string()
                if (response.isSuccessful && json != null) {
                    val myObject = Gson().fromJson(json, MyObject::class.java)
                    showDialog(selectedCity, myObject)
                } else {
                    runOnUiThread {
                        btnQuery.isEnabled = true
                        Toast.makeText(this@MainActivity, "查無資料 (${response.code})", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    btnQuery.isEnabled = true
                    Toast.makeText(this@MainActivity, "查詢失敗：$e", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    // 顯示結果（比照作業截圖格式：Current Weather + City / Temperature / Humidity + OK）
    private fun showDialog(cityName: String, myObject: MyObject) {
        val message = "City: $cityName\n" +
                "Temperature: ${myObject.main.temp}°C\n" +
                "Humidity: ${myObject.main.humidity}%"

        runOnUiThread {
            btnQuery.isEnabled = true
            AlertDialog.Builder(this@MainActivity)
                .setTitle("Current Weather")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show()
        }
    }
}