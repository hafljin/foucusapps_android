package com.example.focuslog.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.focuslog.data.model.WorkLog
import com.example.focuslog.data.repository.WorkLogRepository
import kotlinx.coroutines.launch

/**
 * 作業詳細画面のViewModel
 *
 * 【学習ポイント】
 * - IDを受け取ってデータを取得するパターン
 * - nullableな状態の扱い方
 */
class WorkDetailViewModel : ViewModel() {

    private val repository = WorkLogRepository()

    // 作業ログ
    private val _workLog = MutableLiveData<WorkLog?>()
    val workLog: LiveData<WorkLog?> = _workLog

    // ローディング状態
    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // エラーメッセージ
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    /**
     * 作業ログを読み込む
     *
     * @param workLogId 作業ログのID
     */
    fun loadWorkLog(workLogId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val log = repository.getWorkLogById(workLogId)
                _workLog.value = log
                if (log == null) {
                    _errorMessage.value = "作業ログが見つかりませんでした"
                }
            } catch (e: Exception) {
                _errorMessage.value = "データの読み込みに失敗しました"
            } finally {
                _isLoading.value = false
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
