package com.example.focuslog.util

import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * 時間関連のユーティリティ関数
 *
 * 【学習ポイント】
 * - 時間計算ロジックを関数として切り出している
 * - ViewModelから呼び出して使用する
 * - テストしやすい構造になっている
 */
object TimeUtils {

    // 時刻表示用のフォーマッター
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm")

    /**
     * 2つの時刻の差分を分で計算する
     *
     * @param start 開始時刻
     * @param end 終了時刻
     * @return 差分（分）
     */
    fun calculateDurationMinutes(start: LocalDateTime, end: LocalDateTime): Long {
        return Duration.between(start, end).toMinutes()
    }

    /**
     * 分を「○時間○分」形式の文字列に変換する
     *
     * @param minutes 分
     * @return フォーマットされた文字列
     */
    fun formatMinutesToHoursAndMinutes(minutes: Long): String {
        val hours = minutes / 60
        val mins = minutes % 60
        return if (hours > 0) {
            "${hours}時間${mins}分"
        } else {
            "${mins}分"
        }
    }

    /**
     * LocalDateTimeを時刻文字列（HH:mm）に変換する
     *
     * @param dateTime 変換する日時
     * @return フォーマットされた時刻文字列
     */
    fun formatTime(dateTime: LocalDateTime): String {
        return dateTime.format(timeFormatter)
    }

    /**
     * LocalDateTimeを日時文字列（yyyy/MM/dd HH:mm）に変換する
     *
     * @param dateTime 変換する日時
     * @return フォーマットされた日時文字列
     */
    fun formatDateTime(dateTime: LocalDateTime): String {
        return dateTime.format(dateTimeFormatter)
    }

    /**
     * 経過秒数を「MM:SS」形式に変換する
     *
     * @param seconds 秒数
     * @return フォーマットされた文字列
     */
    fun formatElapsedTime(seconds: Long): String {
        val minutes = seconds / 60
        val secs = seconds % 60
        return String.format("%02d:%02d", minutes, secs)
    }
}
