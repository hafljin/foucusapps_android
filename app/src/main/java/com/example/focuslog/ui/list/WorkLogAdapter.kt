package com.example.focuslog.ui.list

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.focuslog.data.model.WorkLog
import com.example.focuslog.databinding.ItemWorkLogBinding
import com.example.focuslog.util.TimeUtils

/**
 * 作業ログ一覧のAdapter
 *
 * 【学習ポイント】
 * - ListAdapterを使ってDiffUtilを活用
 * - ViewBindingでViewを参照
 * - クリックリスナーをコンストラクタで受け取る
 */
class WorkLogAdapter(
    private val onItemClick: (WorkLog) -> Unit
) : ListAdapter<WorkLog, WorkLogAdapter.WorkLogViewHolder>(WorkLogDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkLogViewHolder {
        val binding = ItemWorkLogBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return WorkLogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WorkLogViewHolder, position: Int) {
        val workLog = getItem(position)
        holder.bind(workLog)
    }

    /**
     * ViewHolder
     * 各アイテムのViewを保持してバインドする
     */
    inner class WorkLogViewHolder(
        private val binding: ItemWorkLogBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            // アイテムクリック時の処理
            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(getItem(position))
                }
            }
        }

        /**
         * データをViewにバインドする
         */
        fun bind(workLog: WorkLog) {
            binding.apply {
                // 作業名
                textTaskName.text = workLog.taskName

                // 集中時間
                val focusMinutes = workLog.getFocusMinutes()
                textFocusTime.text = TimeUtils.formatMinutesToHoursAndMinutes(focusMinutes)

                // 時間帯
                val startTimeStr = TimeUtils.formatTime(workLog.startTime)
                val endTimeStr = if (workLog.endTime != null) {
                    TimeUtils.formatTime(workLog.endTime)
                } else {
                    "作業中"
                }
                textTimeRange.text = "$startTimeStr 〜 $endTimeStr"

                // メモ（あれば表示）
                if (workLog.memo.isNotBlank()) {
                    textMemo.text = workLog.memo
                    textMemo.visibility = View.VISIBLE
                } else {
                    textMemo.visibility = View.GONE
                }
            }
        }
    }

    /**
     * DiffUtil.ItemCallback
     * リストの差分を効率的に計算する
     */
    class WorkLogDiffCallback : DiffUtil.ItemCallback<WorkLog>() {
        override fun areItemsTheSame(oldItem: WorkLog, newItem: WorkLog): Boolean {
            // IDで同一アイテムかを判定
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: WorkLog, newItem: WorkLog): Boolean {
            // 内容が同じかを判定
            return oldItem == newItem
        }
    }
}
