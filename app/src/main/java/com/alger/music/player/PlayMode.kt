package com.alger.music.player

/**
 * 播放模式枚举
 * 
 * @property SEQUENCE 顺序播放 - 按照播放列表顺序依次播放，播放完最后一首后停止
 * @property SINGLE_LOOP 单曲循环 - 当前歌曲循环播放
 * @property LIST_LOOP 列表循环 - 播放列表循环播放，播放完最后一首后回到第一首
 * @property RANDOM 随机播放 - 随机选择播放列表中的歌曲
 * @property INTELLIGENCE 心动模式 - 基于用户喜好智能推荐播放
 */
enum class PlayMode(val displayName: String, val value: Int) {
    SEQUENCE("顺序播放", 0),
    SINGLE_LOOP("单曲循环", 1),
    LIST_LOOP("列表循环", 2),
    RANDOM("随机播放", 3),
    INTELLIGENCE("心动模式", 4);

    companion object {
        fun fromValue(value: Int): PlayMode {
            return entries.find { it.value == value } ?: SEQUENCE
        }
    }
}