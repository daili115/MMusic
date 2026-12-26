package com.alger.music.data.repository

import com.alger.music.data.database.daos.SettingsDao
import com.alger.music.data.database.entities.SettingsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 设置数据仓库
 * 负责应用设置的存储和读取
 */
@Singleton
class SettingsRepository @Inject constructor(
    private val settingsDao: SettingsDao
) {
    // 设置键常量
    object SettingsKeys {
        const val PLAY_MODE = "play_mode"              // 播放模式
        const val PLAY_QUALITY = "play_quality"        // 播放音质
        const val AUTO_PLAY = "auto_play"              // 自动播放
        const val DOWNLOAD_QUALITY = "download_quality" // 下载音质
        const val DOWNLOAD_PATH = "download_path"      // 下载路径
        const val SHOW_LYRIC = "show_lyric"            // 显示歌词
        const val LYRIC_TRANSLATION = "lyric_translation" // 歌词翻译
        const val LYRIC_ROMANIZATION = "lyric_romanization" // 歌词罗马音
        const val SLEEP_TIMER = "sleep_timer"          // 睡眠定时
        const val VOLUME = "volume"                    // 音量
        const val PLAYBACK_SPEED = "playback_speed"    // 播放速度
        const val THEME_MODE = "theme_mode"            // 主题模式
        const val LANGUAGE = "language"                // 语言
        const val NOTIFICATION_ENABLED = "notification_enabled" // 通知开关
        const val CACHE_SIZE = "cache_size"            // 缓存大小
        const val LAST_PLAY_SONG = "last_play_song"    // 最后播放歌曲
        const val LAST_PLAY_POSITION = "last_play_position" // 最后播放位置
        const val USER_COOKIE = "user_cookie"          // 用户Cookie
    }

    /**
     * 保存设置
     * @param key 设置键
     * @param value 设置值
     */
    suspend fun saveSetting(key: String, value: String) {
        val entity = SettingsEntity(key = key, value = value)
        settingsDao.insert(entity)
    }

    /**
     * 保存设置（Boolean类型）
     * @param key 设置键
     * @param value Boolean值
     */
    suspend fun saveSetting(key: String, value: Boolean) {
        saveSetting(key, value.toString())
    }

    /**
     * 保存设置（Int类型）
     * @param key 设置键
     * @param value Int值
     */
    suspend fun saveSetting(key: String, value: Int) {
        saveSetting(key, value.toString())
    }

    /**
     * 保存设置（Long类型）
     * @param key 设置键
     * @param value Long值
     */
    suspend fun saveSetting(key: String, value: Long) {
        saveSetting(key, value.toString())
    }

    /**
     * 保存设置（Float类型）
     * @param key 设置键
     * @param value Float值
     */
    suspend fun saveSetting(key: String, value: Float) {
        saveSetting(key, value.toString())
    }

    /**
     * 获取设置
     * @param key 设置键
     * @param defaultValue 默认值
     * @return 设置值
     */
    suspend fun getSetting(key: String, defaultValue: String = ""): String {
        val entity = settingsDao.getByKey(key)
        return entity?.value ?: defaultValue
    }

    /**
     * 获取设置（Boolean类型）
     * @param key 设置键
     * @param defaultValue 默认值
     * @return Boolean值
     */
    suspend fun getSetting(key: String, defaultValue: Boolean = false): Boolean {
        val value = getSetting(key, defaultValue.toString())
        return value.toBooleanStrictOrNull() ?: defaultValue
    }

    /**
     * 获取设置（Int类型）
     * @param key 设置键
     * @param defaultValue 默认值
     * @return Int值
     */
    suspend fun getSetting(key: String, defaultValue: Int = 0): Int {
        val value = getSetting(key, defaultValue.toString())
        return value.toIntOrNull() ?: defaultValue
    }

    /**
     * 获取设置（Long类型）
     * @param key 设置键
     * @param defaultValue 默认值
     * @return Long值
     */
    suspend fun getSetting(key: String, defaultValue: Long = 0L): Long {
        val value = getSetting(key, defaultValue.toString())
        return value.toLongOrNull() ?: defaultValue
    }

    /**
     * 获取设置（Float类型）
     * @param key 设置键
     * @param defaultValue 默认值
     * @return Float值
     */
    suspend fun getSetting(key: String, defaultValue: Float = 0f): Float {
        val value = getSetting(key, defaultValue.toString())
        return value.toFloatOrNull() ?: defaultValue
    }

    /**
     * 获取设置Flow
     * @param key 设置键
     * @param defaultValue 默认值
     * @return 设置值Flow
     */
    fun getSettingFlow(key: String, defaultValue: String = ""): Flow<String> {
        return settingsDao.getValueByKeyFlow(key).map { it ?: defaultValue }
    }

    /**
     * 获取设置Flow（Boolean类型）
     * @param key 设置键
     * @param defaultValue 默认值
     * @return Boolean值Flow
     */
    fun getSettingFlow(key: String, defaultValue: Boolean = false): Flow<Boolean> {
        return getSettingFlow(key, defaultValue.toString()).map { 
            it.toBooleanStrictOrNull() ?: defaultValue 
        }
    }

    /**
     * 获取设置Flow（Int类型）
     * @param key 设置键
     * @param defaultValue 默认值
     * @return Int值Flow
     */
    fun getSettingFlow(key: String, defaultValue: Int = 0): Flow<Int> {
        return getSettingFlow(key, defaultValue.toString()).map { 
            it.toIntOrNull() ?: defaultValue 
        }
    }

    /**
     * 获取设置Flow（Long类型）
     * @param key 设置键
     * @param defaultValue 默认值
     * @return Long值Flow
     */
    fun getSettingFlow(key: String, defaultValue: Long = 0L): Flow<Long> {
        return getSettingFlow(key, defaultValue.toString()).map { 
            it.toLongOrNull() ?: defaultValue 
        }
    }

    /**
     * 获取设置Flow（Float类型）
     * @param key 设置键
     * @param defaultValue 默认值
     * @return Float值Flow
     */
    fun getSettingFlow(key: String, defaultValue: Float = 0f): Flow<Float> {
        return getSettingFlow(key, defaultValue.toString()).map { 
            it.toFloatOrNull() ?: defaultValue 
        }
    }

    /**
     * 删除设置
     * @param key 设置键
     */
    suspend fun deleteSetting(key: String) {
        settingsDao.deleteByKey(key)
    }

    /**
     * 清除所有设置
     */
    suspend fun clearAllSettings() {
        settingsDao.deleteAll()
    }

    /**
     * 获取所有设置
     * @return 设置Map
     */
    suspend fun getAllSettings(): Map<String, String> {
        val entities = settingsDao.getAllOnce()
        return entities.associate { it.key to it.value }
    }

    /**
     * 批量保存设置
     * @param settings 设置Map
     */
    suspend fun saveSettings(settings: Map<String, String>) {
        val entities = settings.map { (key, value) ->
            SettingsEntity(key = key, value = value)
        }
        settingsDao.insertAll(entities)
    }

    // ==================== 常用设置快捷方法 ====================

    /**
     * 获取播放模式
     */
    suspend fun getPlayMode(): Int {
        return getSetting(SettingsKeys.PLAY_MODE, 0) // 0: 顺序播放, 1: 随机播放, 2: 单曲循环
    }

    /**
     * 保存播放模式
     */
    suspend fun savePlayMode(mode: Int) {
        saveSetting(SettingsKeys.PLAY_MODE, mode)
    }

    /**
     * 获取播放音质
     */
    suspend fun getPlayQuality(): String {
        return getSetting(SettingsKeys.PLAY_QUALITY, "exhigh")
    }

    /**
     * 保存播放音质
     */
    suspend fun savePlayQuality(quality: String) {
        saveSetting(SettingsKeys.PLAY_QUALITY, quality)
    }

    /**
     * 获取音量
     */
    suspend fun getVolume(): Float {
        return getSetting(SettingsKeys.VOLUME, 1.0f)
    }

    /**
     * 保存音量
     */
    suspend fun saveVolume(volume: Float) {
        saveSetting(SettingsKeys.VOLUME, volume)
    }

    /**
     * 获取播放速度
     */
    suspend fun getPlaybackSpeed(): Float {
        return getSetting(SettingsKeys.PLAYBACK_SPEED, 1.0f)
    }

    /**
     * 保存播放速度
     */
    suspend fun savePlaybackSpeed(speed: Float) {
        saveSetting(SettingsKeys.PLAYBACK_SPEED, speed)
    }

    /**
     * 是否显示歌词
     */
    suspend fun isShowLyric(): Boolean {
        return getSetting(SettingsKeys.SHOW_LYRIC, true)
    }

    /**
     * 保存歌词显示设置
     */
    suspend fun saveShowLyric(show: Boolean) {
        saveSetting(SettingsKeys.SHOW_LYRIC, show)
    }

    /**
     * 获取最后播放歌曲ID
     */
    suspend fun getLastPlaySongId(): Long {
        return getSetting(SettingsKeys.LAST_PLAY_SONG, 0L)
    }

    /**
     * 保存最后播放歌曲ID
     */
    suspend fun saveLastPlaySongId(songId: Long) {
        saveSetting(SettingsKeys.LAST_PLAY_SONG, songId)
    }

    /**
     * 获取最后播放位置
     */
    suspend fun getLastPlayPosition(): Long {
        return getSetting(SettingsKeys.LAST_PLAY_POSITION, 0L)
    }

    /**
     * 保存最后播放位置
     */
    suspend fun saveLastPlayPosition(position: Long) {
        saveSetting(SettingsKeys.LAST_PLAY_POSITION, position)
    }
}