package com.example.focuslog.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.focuslog.R
import com.example.focuslog.databinding.FragmentWorkListBinding
import com.example.focuslog.util.TimeUtils

/**
 * 作業一覧画面のFragment
 *
 * 【学習ポイント】
 * - ViewBindingでViewを参照
 * - ViewModelからLiveDataを監視
 * - Navigation Componentで画面遷移
 */
class WorkListFragment : Fragment() {

    // ViewBinding
    // _bindingはnullableで、onDestroyViewでnullにする
    private var _binding: FragmentWorkListBinding? = null
    private val binding get() = _binding!!

    // ViewModel
    // viewModels()デリゲートで取得
    private val viewModel: WorkListViewModel by viewModels()

    // RecyclerViewのAdapter
    private lateinit var adapter: WorkLogAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWorkListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        // データを読み込む
        viewModel.loadTodayWorkLogs()
    }

    /**
     * RecyclerViewの設定
     */
    private fun setupRecyclerView() {
        adapter = WorkLogAdapter { workLog ->
            // アイテムクリック時に詳細画面へ遷移
            val action = WorkListFragmentDirections
                .actionWorkListFragmentToWorkDetailFragment(workLog.id)
            findNavController().navigate(action)
        }
        binding.recyclerWorkLogs.adapter = adapter
    }

    /**
     * クリックリスナーの設定
     */
    private fun setupClickListeners() {
        // FABクリックで作業追加画面へ
        binding.fabAddWork.setOnClickListener {
            findNavController().navigate(R.id.action_workListFragment_to_addWorkFragment)
        }
    }

    /**
     * ViewModelの監視
     */
    private fun observeViewModel() {
        // 作業ログ一覧
        viewModel.workLogs.observe(viewLifecycleOwner) { workLogs ->
            adapter.submitList(workLogs)

            // 空状態の表示切り替え
            if (workLogs.isEmpty()) {
                binding.textEmpty.visibility = View.VISIBLE
                binding.recyclerWorkLogs.visibility = View.GONE
            } else {
                binding.textEmpty.visibility = View.GONE
                binding.recyclerWorkLogs.visibility = View.VISIBLE
            }
        }

        // 合計集中時間
        viewModel.totalFocusMinutes.observe(viewLifecycleOwner) { minutes ->
            binding.textTotalTime.text = TimeUtils.formatMinutesToHoursAndMinutes(minutes)
        }

        // ローディング状態
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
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
        // メモリリークを防ぐためにnullにする
        _binding = null
    }
}
