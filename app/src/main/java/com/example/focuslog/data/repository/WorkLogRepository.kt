package com.example.focuslog.data.repository

import com.example.focuslog.data.model.WorkLog
import kotlinx.coroutines.delay
import java.time.LocalDate

/**
 * 作業ログのリポジトリ
 * InMemoryで保存する簡易実装
 *
 * 【学習ポイント】
 * - 実務ではRoomやDataStoreを使うことが多い
 * - ここではシンプルにMutableListで管理
 * - delayで疑似的な通信遅延を再現
 */
class WorkLogRepository {

    // InMemoryでデータを保持
    // 実務ではprivateにしてカプセル化するのがベター
    private val workLogs = mutableListOf<WorkLog>()

    /**
     * 全ての作業ログを取得する
     * @return 作業ログのリスト
     */
    suspend fun getAllWorkLogs(): List<WorkLog> {
        // 疑似的な通信遅延
        delay(300)
        return workLogs.toList()
    }

    /**
     * 今日の作業ログを取得する
     * @return 今日の作業ログのリスト
     */
    suspend fun getTodayWorkLogs(): List<WorkLog> {
        delay(300)
        val today = LocalDate.now()
        return workLogs.filter { log ->
            log.startTime.toLocalDate() == today
        }
    }

    /**
     * IDで作業ログを取得する
     * @param id 作業ログのID
     * @return 作業ログ（見つからない場合はnull）
     */
    suspend fun getWorkLogById(id: String): WorkLog? {
        delay(100)
        return workLogs.find { it.id == id }
    }

    /**
     * 作業ログを追加する
     * @param workLog 追加する作業ログ
     */
    suspend fun addWorkLog(workLog: WorkLog) {
        delay(200)
        workLogs.add(workLog)
    }

    /**
     * 作業ログを更新する
     * @param workLog 更新する作業ログ
     */
    suspend fun updateWorkLog(workLog: WorkLog) {
        delay(200)
        val index = workLogs.indexOfFirst { it.id == workLog.id }
        if (index != -1) {
            workLogs[index] = workLog
        }
    }

    /**
     * 作業ログを削除する
     * @param id 削除する作業ログのID
     */
    suspend fun deleteWorkLog(id: String) {
        delay(200)
        workLogs.removeAll { it.id == id }
    }
}
