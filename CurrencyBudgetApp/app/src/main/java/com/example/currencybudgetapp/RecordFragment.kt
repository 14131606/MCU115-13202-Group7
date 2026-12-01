package com.example.currencybudgetapp

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.currencybudgetapp.database.Expense
import com.example.currencybudgetapp.databinding.FragmentRecordBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class RecordFragment : Fragment() {

    private var _binding: FragmentRecordBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExpenseViewModel by viewModels()
    private lateinit var adapter: ExpenseAdapter

    private val categories = listOf("餐飲", "交通", "購物", "住宿", "娛樂", "其他")
    private val filterCategories = listOf("全部", "餐飲", "交通", "購物", "住宿", "娛樂", "其他")
    private val currencies = listOf("JPY", "USD", "TWD", "EUR", "KRW", "CNY", "HKD")

    private var fullExpenseList: List<Expense> = emptyList()
    private var selectedFilterCategory: String = "全部"
    private var currentKeyword: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupFilterAndSearch()
        observeViewModel()

        binding.fabAddExpense.setOnClickListener {
            UsageTracker(requireContext()).logEvent("按下了新增記帳按鈕")
            showExpenseDialog(null)
        }
    }

    private fun setupRecyclerView() {
        adapter = ExpenseAdapter(
            onEditClick = { expense ->
                UsageTracker(requireContext()).logEvent("編輯記帳: id=${expense.id}")
                showExpenseDialog(expense)
            },
            onDeleteClick = { expense ->
                confirmDelete(expense)
            }
        )
        binding.rvExpenses.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@RecordFragment.adapter
        }
    }

    private fun setupFilterAndSearch() {
        val filterAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            filterCategories
        )
        binding.spinnerFilterCategory.adapter = filterAdapter
        binding.spinnerFilterCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedFilterCategory = filterCategories[position]
                applyFilterAndSearch()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.etSearchKeyword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentKeyword = s?.toString()?.trim().orEmpty()
                applyFilterAndSearch()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun observeViewModel() {
        viewModel.allExpenses.observe(viewLifecycleOwner) { expenses ->
            fullExpenseList = expenses ?: emptyList()
            applyFilterAndSearch()
        }
    }

    private fun applyFilterAndSearch() {
        val filteredList = fullExpenseList.filter { expense ->
            val matchCategory = (selectedFilterCategory == "全部") ||
                    (expense.category == selectedFilterCategory)

            val matchKeyword = if (currentKeyword.isEmpty()) {
                true
            } else {
                val kw = currentKeyword.lowercase(Locale.getDefault())
                (expense.note?.lowercase(Locale.getDefault())?.contains(kw) == true) ||
                        expense.currency.lowercase(Locale.getDefault()).contains(kw) ||
                        expense.date.contains(kw) ||
                        expense.category.contains(kw)
            }
            matchCategory && matchKeyword
        }

        adapter.submitList(filteredList)
        updateSummaryAndEmptyState(filteredList)
    }

    private fun updateSummaryAndEmptyState(filteredList: List<Expense>) {
        val count = filteredList.size
        val scopeLabel = if (selectedFilterCategory == "全部" && currentKeyword.isEmpty()) {
            "目前共 $count 筆消費紀錄"
        } else {
            "篩選結果：共 $count 筆（總計 ${fullExpenseList.size} 筆）"
        }
        binding.tvHeaderSubtitle.text = scopeLabel

        if (filteredList.isEmpty()) {
            binding.llEmptyState.visibility = View.VISIBLE
            binding.rvExpenses.visibility = View.GONE
            if (fullExpenseList.isEmpty()) {
                binding.tvEmptyTitle.text = "尚無記帳紀錄"
                binding.tvEmptyDesc.text = "點擊右下角按鈕新增第一筆支出紀錄！"
            } else {
                binding.tvEmptyTitle.text = "找不到符合條件的紀錄"
                binding.tvEmptyDesc.text = "請嘗試切換其他類別或清除搜尋關鍵字"
            }
        } else {
            binding.llEmptyState.visibility = View.GONE
            binding.rvExpenses.visibility = View.VISIBLE
        }
    }

    private fun showExpenseDialog(expense: Expense?) {
        val context = requireContext()
        val builder = AlertDialog.Builder(context)
        builder.setTitle(if (expense == null) "新增記帳" else "編輯記帳")

        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_expense, null, false)
        val spinnerCategory = dialogView.findViewById<Spinner>(R.id.spinnerCategory)
        val spinnerCurrency = dialogView.findViewById<Spinner>(R.id.spinnerCurrency)
        val etAmount = dialogView.findViewById<EditText>(R.id.etAmount)
        val etDate = dialogView.findViewById<EditText>(R.id.etDate)
        val etNote = dialogView.findViewById<EditText>(R.id.etNote)

        val categoryAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, categories)
        spinnerCategory.adapter = categoryAdapter

        val currencyAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, currencies)
        spinnerCurrency.adapter = currencyAdapter

        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        etDate.setText(expense?.date ?: todayStr)

        etDate.setOnClickListener {
            val cal = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    val selectedCal = Calendar.getInstance().apply {
                        set(year, month, dayOfMonth)
                    }
                    etDate.setText(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selectedCal.time))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.show()
        }

        if (expense != null) {
            val catIdx = categories.indexOf(expense.category)
            if (catIdx >= 0) spinnerCategory.setSelection(catIdx)

            val curIdx = currencies.indexOf(expense.currency)
            if (curIdx >= 0) spinnerCurrency.setSelection(curIdx)

            etAmount.setText(expense.amount.toString())
            etNote.setText(expense.note ?: "")
        }

        builder.setView(dialogView)
        builder.setPositiveButton("儲存") { dialog, _ ->
            val amountText = etAmount.text.toString().trim()
            val amount = amountText.toDoubleOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(context, "請輸入有效的金額", Toast.LENGTH_SHORT).show()
                return@setPositiveButton
            }

            val category = spinnerCategory.selectedItem.toString()
            val currency = spinnerCurrency.selectedItem.toString()
            val date = etDate.text.toString().trim().ifEmpty { todayStr }
            val note = etNote.text.toString().trim()

            if (expense == null) {
                val newExpense = Expense(amount, currency, category, date, note)
                viewModel.insert(newExpense)
                Toast.makeText(context, "已成功新增記帳", Toast.LENGTH_SHORT).show()
                UsageTracker(context).logEvent("新增記帳: $amount $currency ($category)")
            } else {
                val updatedExpense = Expense(expense.id, amount, currency, category, date, note)
                viewModel.update(updatedExpense)
                Toast.makeText(context, "已更新記帳資料", Toast.LENGTH_SHORT).show()
                UsageTracker(context).logEvent("更新記帳: id=${expense.id}")
            }
            dialog.dismiss()
        }
        builder.setNegativeButton("取消") { dialog, _ ->
            dialog.dismiss()
        }
        builder.show()
    }

    private fun confirmDelete(expense: Expense) {
        val notePreview = if (!expense.note.isNullOrBlank()) "\n備註：${expense.note}" else ""
        AlertDialog.Builder(requireContext())
            .setTitle("刪除確認")
            .setMessage("確定要刪除這筆「${expense.category}」支出嗎？\n金額：${expense.amount} ${expense.currency}$notePreview")
            .setPositiveButton("刪除") { dialog, _ ->
                viewModel.delete(expense)
                Toast.makeText(requireContext(), "已刪除該筆記帳", Toast.LENGTH_SHORT).show()
                UsageTracker(requireContext()).logEvent("刪除記帳: id=${expense.id}")
                dialog.dismiss()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}