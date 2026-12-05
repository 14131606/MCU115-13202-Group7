package com.example.currencybudgetapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.currencybudgetapp.databinding.FragmentFeedbackBinding

class FeedbackFragment : Fragment() {
    private var _binding: FragmentFeedbackBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFeedbackBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 點擊頂部返回按鈕：回到上一頁 (設定頁)
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnSend.setOnClickListener {
            val text = binding.etFeedback.text.toString().trim()
            if (text.isEmpty()) {
                binding.etFeedback.error = "請輸入回饋內容"
                return@setOnClickListener
            }

            val user = AuthManager(requireContext()).currentUser()
            // 紀錄使用日誌 (不跳轉至外部 Email/Gmail)
            UsageTracker(requireContext()).logEvent("送出意見回饋 (使用者:$user, 內容:$text)")

            binding.etFeedback.text?.clear()
            Toast.makeText(requireContext(), "意見回饋已成功送出，感謝您的建議！", Toast.LENGTH_SHORT).show()

            // 動畫:感謝訊息淡入
            binding.tvThanks.alpha = 0f
            binding.tvThanks.animate().alpha(1f).setDuration(600).start()
        }

        // 系統手勢 / 實體返回鍵：一律回到上一頁
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : androidx.activity.OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    findNavController().navigateUp()
                }
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}