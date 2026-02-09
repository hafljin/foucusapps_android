package com.example.focuslog.ui.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.focuslog.data.model.WorkLog
import com.example.focuslog.data.repository.WorkLogRepository
import kotlinx.coroutines.launch

/**
 * 作業一覧画面のViewModel
 *
 * 【学習ポイント】
 * - LiveDataを使ってUIにデータを公開
 * - MutableLiveDataはprivateにして外部からの変更を防ぐ
 * - viewModelScopeでCoroutineを起動
 */
class WorkListViewModel : ViewModel() {

    // リポジトリのインスタンス
    // 【注意】実務ではDIで注入するのがベター
    private val repository = WorkLogRepository()

    // 今日の作業ログ一覧
    private val _workLogs = MutableLiveData<List<WorkLog>>(emptyList())
    val workLogs: LiveData<List<WorkLog>> = _workLogs

    // 合計集中時間（分）
    private val _totalFocusMinutes = MutableLiveData<Long>(0L)
    val totalFocusMinutes: LiveData<Long> = _totalFocusMinutes

    // ローディング状態
    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // エラーメッセージ
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    /**
     * 今日の作業ログを読み込む
     */
    fun loadTodayWorkLogs() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val logs = repository.getTodayWorkLogs()
                _workLogs.value = logs
                
                // 合計集中時間を計算
                val total = logs.sumOf { it.getFocusMinutes() }
                _totalFocusMinutes.value = total
            } catch (e: Exception) {
                _errorMessage.value = "データの読み込みに失敗しました"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 作業ログを削除する
     *
     * @param workLogId 削除する作業ログのID
     */
    fun deleteWorkLog(workLogId: String) {
        viewModelScope.launch {
            try {
                repository.deleteWorkLog(workLogId)
                // 削除後に再読み込み
                loadTodayWorkLogs()
            } catch (e: Exception) {
                _errorMessage.value = "削除に失敗しました"
            }
        }
    }

    /**
     * エラーメッセージをクリアする
     */
    fun clearErrorMessage() {
        _errorMessage.value = null
    }
}
