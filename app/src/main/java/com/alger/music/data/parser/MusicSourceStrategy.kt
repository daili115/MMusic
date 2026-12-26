package com.alger.music.data.parser

import com.alger.music.data.model.Song
import com.alger.music.data.model.Platform

/**
 * 音源解析策略接口
 * 定义了音源解析的统一接口，不同的音源可以实现此接口提供不同的解析逻辑
 */
interface MusicSourceStrategy {
    /**
     * 策略名称
     */
    val name: String

    /**
     * 策略优先级，数值越小优先级越高
     */
    val priority: Int

    /**
     * 判断当前策略是否可以处理指定的音源
     * @param sources 音源列表
     * @param enabledSources 已启用的音源列表
     * @param customApiEnabled 是否启用自定义API
     * @return 是否可以处理
     */
    fun canHandle(
        sources: List<Platform>,
        enabledSources: List<Platform> = emptyList(),
        customApiEnabled: Boolean = false
    ): Boolean

    /**
     * 解析音乐URL
     * @param id 歌曲ID
     * @param song 歌曲信息
     * @param quality 音质设置
     * @param sources 音源列表
     * @return 解析结果
     */
    suspend fun parse(
        id: Long,
        song: Song,
        quality: String = "higher",
        sources: List<Platform> = emptyList()
    ): MusicParseResult?
}