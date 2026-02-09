package com.example.focuslog.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.focuslog.R
import com.example.focuslog.databinding.FragmentWorkDetailBinding
import com.example.focuslog.util.TimeUtils

/**
 * 作業詳細画面のFragment
 *
 * 【学習ポイント】
 * - Safe Argsで引数を受け取る
 * - nullableなデータの表示処理
 */
class WorkDetailFragment : Fragment() {

    private var _binding: FragmentWorkDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WorkDetailViewModel by viewModels()

    // Safe Argsで引数を受け取る
    private val args: WorkDetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWorkDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        observeViewModel()

        // 引数のIDでデータを読み込む
        viewModel.loadWorkLog(args.workLogId)
    }

    /**
     * ツールバーの設定
     */
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    /**
     * ViewModelの監視
     */
    private fun observeViewModel() {
        // 作業ログ
        viewModel.workLog.observe(viewLifecycleOwner) { workLog ->
            workLog?.let {
                // 作業名
                binding.textTaskName.text = it.taskName

                // 集中時間
                val focusMinutes = it.getFocusMinutes()
                binding.textFocusTime.text = TimeUtils.formatMinutesToHoursAndMinutes(focusMinutes)

                // 開始時刻
                binding.textStartTime.text = TimeUtils.formatDateTime(it.startTime)

                // 終了時刻
                binding.textEndTime.text = if (it.endTime != null) {
                    TimeUtils.formatDateTime(it.endTime)
                } else {
                    getString(R.string.not_ended)
                }

                // メモ
                if (it.memo.isNotBlank()) {
                    binding.cardMemo.visibility = View.VISIBLE
                    binding.textMemo.text = it.memo
                } else {
                    binding.cardMemo.visibility = View.GONE
                }
            }
        }

        // ローディング状態
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.scrollContent.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        // エラーメッセージ
        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearErrorMessage()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
