package com.example.focuslog.ui.add

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.focuslog.data.model.WorkLog
import com.example.focuslog.data.repository.WorkLogRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime

/**
 * 作業追加画面のViewModel
 *
 * 【学習ポイント】
 * - 作業の開始・終了状態を管理
 * - タイマー機能でCoroutineのキャンセルを学ぶ
 * - 入力バリデーションの実装
 */
class AddWorkViewModel : ViewModel() {

    private val repository = WorkLogRepository()

    // 作業名
    private val _taskName = MutableLiveData<String>("")
    val taskName: LiveData<String> = _taskName

    // メモ
    private val _memo = MutableLiveData<String>("")
    val memo: LiveData<String> = _memo

    // 作業中かどうか
    private val _isWorking = MutableLiveData<Boolean>(false)
    val isWorking: LiveData<Boolean> = _isWorking

    // 開始時刻
    private val _startTime = MutableLiveData<LocalDateTime?>()
    val startTime: LiveData<LocalDateTime?> = _startTime

    // 経過秒数
    private val _elapsedSeconds = MutableLiveData<Long>(0L)
    val elapsedSeconds: LiveData<Long> = _elapsedSeconds

    // 保存完了フラグ
    private val _isSaved = MutableLiveData<Boolean>(false)
    val isSaved: LiveData<Boolean> = _isSaved

    // エラーメッセージ
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    // タイマー用のJob
    private var timerJob: Job? = null

    /**
     * 作業名を更新する
     */
    fun updateTaskName(name: String) {
        _taskName.value = name
    }

    /**
     * メモを更新する
     */
    fun updateMemo(memo: String) {
        _memo.value = memo
    }

    /**
     * 作業を開始する
     */
    fun startWork() {
        // バリデーション
        if (_taskName.value.isNullOrBlank()) {
            _errorMessage.value = "作業名を入力してください"
            return
        }

        _startTime.value = LocalDateTime.now()
        _isWorking.value = true
        _elapsedSeconds.value = 0L

        // タイマーを開始
        startTimer()
    }

    /**
     * 作業を終了して保存する
     */
    fun endWorkAndSave() {
        viewModelScope.launch {
            // タイマーを停止
            timerJob?.cancel()

            val start = _startTime.value
            if (start == null) {
                _errorMessage.value = "作業を開始してください"
                return@launch
            }

            val workLog = WorkLog(
                taskName = _taskName.value ?: "",
                startTime = start,
                endTime = LocalDateTime.now(),
                memo = _memo.value ?: ""
            )

            try {
                repository.addWorkLog(workLog)
                _isSaved.value = true
            } catch (e: Exception) {
                _errorMessage.value = "保存に失敗しました"
            }
        }
    }

    /**
     * タイマーを開始する（1秒ごとに経過時間を更新）
     */
    private fun startTimer() {
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _elapsedSeconds.value = (_elapsedSeconds.value ?: 0) + 1
            }
        }
    }

    /**
     * エラーメッセージをクリアする
     */
    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        // ViewModelが破棄されるときにタイマーを停止
        timerJob?.cancel()
    }
}
