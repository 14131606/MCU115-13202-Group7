package com.example.currencybudgetapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.currencybudgetapp.databinding.ActivityUsageStatsBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UsageStatsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUsageStatsBinding
    private lateinit var tracker: UsageTracker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUsageStatsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            view.setPadding(view.paddingLeft, statusBarHeight, view.paddingRight, view.paddingBottom)
            insets
        }

        tracker = UsageTracker(this)

        // 返回按鈕
        binding.btnBack.setOnClickListener {
            finish() // 關閉此頁面，回到設定頁
        }

        displayData()

        // 清除操作軌跡按鈕
        binding.btnClear.setOnClickListener {
            tracker.clearEvents()
            Toast.makeText(this, "操作軌跡已清除", Toast.LENGTH_SHORT).show()
            displayData()
        }

        // 清除全部紀錄按鈕
        binding.btnClearAll.setOnClickListener {
            tracker.clearAll()
            Toast.makeText(this, "所有使用紀錄已清除", Toast.LENGTH_SHORT).show()
            displayData()
        }
    }

    private fun displayData() {
        binding.tvOpenCount.text = "App 開啟次數:${tracker.getOpenCount()} 次"

        val last = tracker.getLastOpenTime()
        val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.getDefault())
        binding.tvLastOpen.text =
            "最後開啟:" + if (last == 0L) "尚無紀錄" else sdf.format(Date(last))

        val prevClose = tracker.getPrevCloseTime()
        binding.tvLastClose.text =
            "上次結束:" + if (prevClose == 0L) "尚無紀錄" else sdf.format(Date(prevClose))

        val pages = tracker.getAllPageTimes()
        binding.tvPageTimes.text =
            if (pages.isEmpty()) "尚無紀錄"
            else pages.entries.sortedByDescending { it.value }
                .joinToString("\n") { "${it.key}:${formatTime(it.value)}" }

        val events = tracker.getEvents()
        binding.tvEvents.text =
            if (events.isEmpty()) "尚無紀錄" else events.reversed().joinToString("\n")
    }

    override fun onStop() {
        super.onStop()
        UsageTracker(this).recordAppClose()
    }

    // 毫秒轉成「X 分 Y 秒」
    private fun formatTime(ms: Long): String {
        val totalSec = ms / 1000
        return "${totalSec / 60} 分 ${totalSec % 60} 秒"
    }
}