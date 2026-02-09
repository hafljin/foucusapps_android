package com.example.focuslog.ui.add

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.focuslog.databinding.FragmentAddWorkBinding
import com.example.focuslog.util.TimeUtils

/**
 * 作業追加画面のFragment
 *
 * 【学習ポイント】
 * - TextWatcherでリアルタイムに入力を監視
 * - ボタンの有効/無効を状態に応じて切り替え
 * - タイマー表示の更新
 */
class AddWorkFragment : Fragment() {

    private var _binding: FragmentAddWorkBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddWorkViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddWorkBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupTextInputs()
        setupClickListeners()
        observeViewModel()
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
     * テキスト入力の設定
     */
    private fun setupTextInputs() {
        // 作業名の入力監視
        binding.editTaskName.doAfterTextChanged { text ->
            viewModel.updateTaskName(text?.toString() ?: "")
        }

        // メモの入力監視
        binding.editMemo.doAfterTextChanged { text ->
            viewModel.updateMemo(text?.toString() ?: "")
        }
    }

    /**
     * クリックリスナーの設定
     */
    private fun setupClickListeners() {
        // 開始ボタン
        binding.buttonStart.setOnClickListener {
            viewModel.startWork()
        }

        // 終了ボタン
        binding.buttonEnd.setOnClickListener {
            viewModel.endWorkAndSave()
        }
    }

    /**
     * ViewModelの監視
     */
    private fun observeViewModel() {
        // 作業中かどうか
        viewModel.isWorking.observe(viewLifecycleOwner) { isWorking ->
            binding.buttonStart.isEnabled = !isWorking
            binding.buttonEnd.isEnabled = isWorking
            binding.textWorkingStatus.visibility = if (isWorking) View.VISIBLE else View.GONE

            // 作業中は作業名を編集不可にする
            binding.editTaskName.isEnabled = !isWorking
        }

        // 経過時間
        viewModel.elapsedSeconds.observe(viewLifecycleOwner) { seconds ->
            binding.textElapsedTime.text = TimeUtils.formatElapsedTime(seconds)
        }

        // 保存完了
        viewModel.isSaved.observe(viewLifecycleOwner) { isSaved ->
            if (isSaved) {
                Toast.makeText(requireContext(), "保存しました", Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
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
