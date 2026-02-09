package com.example.focuslog.data.model

import java.time.LocalDateTime
import java.util.UUID

/**
 * 作業ログを表すデータクラス
 *
 * @param id 一意のID（UUID）
 * @param taskName 作業名
 * @param startTime 開始時刻
 * @param endTime 終了時刻（作業中はnull）
 * @param memo メモ
 */
data class WorkLog(
    val id: String = UUID.randomUUID().toString(),
    val taskName: String,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime? = null,
    val memo: String = ""
) {
    /**
     * 作業が完了しているかどうか
     */
    val isCompleted: Boolean
        get() = endTime != null

    /**
     * 集中時間（分）を計算する
     * 終了していない場合は0を返す
     */
    fun getFocusMinutes(): Long {
        return if (endTime != null) {
            java.time.Duration.between(startTime, endTime).toMinutes()
        } else {
            0L
        }
    }
}
