package com.alger.music.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.alger.music.data.model.Platform
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * DataStore工具类
 * 使用DataStore替代SharedPreferences，提供播放状态保存、用户设置保存等功能
 */

// 扩展属性：创建DataStore实例
val Context.musicDataStore: DataStore<Preferences> by preferencesDataStore(name = "music_preferences")

/**
 * DataStore偏好设置工具类
 */
object SharedPreferencesUtils {

    // ==================== 播放状态相关 ====================

    /**
     * 播放状态偏好设置Key
     */
    object PlayerKeys {
        val CURRENT_SONG_ID = longPreferencesKey("current_song_id")
        val CURRENT_PLAY_POSITION = longPreferencesKey("current_play_position")
        val PLAY_MODE = intPreferencesKey("play_mode")
        val PLAY_VOLUME = floatPreferencesKey("play_volume")
        val IS_PLAYING = booleanPreferencesKey("is_playing")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val SHUFFLE_ENABLED = booleanPreferencesKey("shuffle_enabled")
        val REPEAT_ENABLED = booleanPreferencesKey("repeat_enabled")
        val REPEAT_ONE_ENABLED = booleanPreferencesKey("repeat_one_enabled")
        val CURRENT_PLAYLIST_ID = longPreferencesKey("current_playlist_id")
        val CURRENT_PLAYLIST_NAME = stringPreferencesKey("current_playlist_name")
        val QUEUE_POSITIONS = stringPreferencesKey("queue_positions") // JSON格式的队列位置
        val LAST_PLAY_TIME = longPreferencesKey("last_play_time")
        val SLEEP_TIMER_MINUTES = intPreferencesKey("sleep_timer_minutes")
        val SLEEP_TIMER_ENABLED = booleanPreferencesKey("sleep_timer_enabled")
    }

    /**
     * 保存当前播放歌曲ID
     * @param context 上下文
     * @param songId 歌曲ID
     */
    suspend fun saveCurrentSongId(context: Context, songId: Long) {
        context.musicDataStore.edit { preferences ->
            preferences[PlayerKeys.CURRENT_SONG_ID] = songId
        }
    }

    /**
     * 获取当前播放歌曲ID
     * @param context 上下文
     * @return 歌曲ID，默认返回-1
     */
    fun getCurrentSongId(context: Context): Flow<Long> {
        return context.musicDataStore.data.map { preferences ->
            preferences[PlayerKeys.CURRENT_SONG_ID] ?: -1L
        }
    }

    /**
     * 保存当前播放位置
     * @param context 上下文
     * @param position 播放位置（毫秒）
     */
    suspend fun saveCurrentPlayPosition(context: Context, position: Long) {
        context.musicDataStore.edit { preferences ->
            preferences[PlayerKeys.CURRENT_PLAY_POSITION] = position
        }
    }

    /**
     * 获取当前播放位置
     * @param context 上下文
     * @return 播放位置（毫秒），默认返回0
     */
    fun getCurrentPlayPosition(context: Context): Flow<Long> {
        return context.musicDataStore.data.map { preferences ->
            preferences[PlayerKeys.CURRENT_PLAY_POSITION] ?: 0L
        }
    }

    /**
     * 保存播放模式
     * @param context 上下文
     * @param playMode 播放模式 (0:顺序播放, 1:随机播放, 2:单曲循环)
     */
    suspend fun savePlayMode(context: Context, playMode: Int) {
        context.musicDataStore.edit { preferences ->
            preferences[PlayerKeys.PLAY_MODE] = playMode
        }
    }

    /**
     * 获取播放模式
     * @param context 上下文
     * @return 播放模式，默认返回0（顺序播放）
     */
    fun getPlayMode(context: Context): Flow<Int> {
        return context.musicDataStore.data.map { preferences ->
            preferences[PlayerKeys.PLAY_MODE] ?: 0
        }
    }

    /**
     * 保存播放音量
     * @param context 上下文
     * @param volume 音量 (0-1)
     */
    suspend fun savePlayVolume(context: Context, volume: Float) {
        context.musicDataStore.edit { preferences ->
            preferences[PlayerKeys.PLAY_VOLUME] = volume
        }
    }

    /**
     * 获取播放音量
     * @param context 上下文
     * @return 音量，默认返回1.0
     */
    fun getPlayVolume(context: Context): Flow<Float> {
        return context.musicDataStore.data.map { preferences ->
            preferences[PlayerKeys.PLAY_VOLUME] ?: 1.0f
        }
    }

    /**
     * 保存播放状态
     * @param context 上下文
     * @param isPlaying 是否正在播放
     */
    suspend fun saveIsPlaying(context: Context, isPlaying: Boolean) {
        context.musicDataStore.edit { preferences ->
            preferences[PlayerKeys.IS_PLAYING] = isPlaying
        }
    }

    /**
     * 获取播放状态
     * @param context 上下文
     * @return 是否正在播放，默认返回false
     */
    fun getIsPlaying(context: Context): Flow<Boolean> {
        return context.musicDataStore.data.map { preferences ->
            preferences[PlayerKeys.IS_PLAYING] ?: false
        }
    }

    /**
     * 保存播放速度
     * @param context 上下文
     * @param speed 播放速度 (0.5-2.0)
     */
    suspend fun savePlaybackSpeed(context: Context, speed: Float) {
        context.musicDataStore.edit { preferences ->
            preferences[PlayerKeys.PLAYBACK_SPEED] = speed
        }
    }

    /**
     * 获取播放速度
     * @param context 上下文
     * @return 播放速度，默认返回1.0
     */
    fun getPlaybackSpeed(context: Context): Flow<Float> {
        return context.musicDataStore.data.map { preferences ->
            preferences[PlayerKeys.PLAYBACK_SPEED] ?: 1.0f
        }
    }

    /**
     * 保存睡眠定时器设置
     * @param context 上下文
     * @param minutes 分钟数
     * @param enabled 是否启用
     */
    suspend fun saveSleepTimerSettings(context: Context, minutes: Int, enabled: Boolean) {
        context.musicDataStore.edit { preferences ->
            preferences[PlayerKeys.SLEEP_TIMER_MINUTES] = minutes
            preferences[PlayerKeys.SLEEP_TIMER_ENABLED] = enabled
        }
    }

    /**
     * 获取睡眠定时器分钟数
     * @param context 上下文
     * @return 分钟数，默认返回0
     */
    fun getSleepTimerMinutes(context: Context): Flow<Int> {
        return context.musicDataStore.data.map { preferences ->
            preferences[PlayerKeys.SLEEP_TIMER_MINUTES] ?: 0
        }
    }

    /**
     * 获取睡眠定时器启用状态
     * @param context 上下文
     * @return 是否启用，默认返回false
     */
    fun getSleepTimerEnabled(context: Context): Flow<Boolean> {
        return context.musicDataStore.data.map { preferences ->
            preferences[PlayerKeys.SLEEP_TIMER_ENABLED] ?: false
        }
    }

    // ==================== 用户设置相关 ====================

    /**
     * 用户设置偏好设置Key
     */
    object SettingsKeys {
        val THEME_MODE = intPreferencesKey("theme_mode") // 0:跟随系统, 1:浅色, 2:深色
        val LYRIC_TRANSLATION_ENGINE = stringPreferencesKey("lyric_translation_engine") // none, opencc
        val LYRIC_FONT_SIZE = floatPreferencesKey("lyric_font_size")
        val LYRIC_HIGHLIGHT_COLOR = stringPreferencesKey("lyric_highlight_color")
        val SHOW_LYRIC_TRANSLATION = booleanPreferencesKey("show_lyric_translation")
        val AUTO_PLAY_ON_START = booleanPreferencesKey("auto_play_on_start")
        val SAVE_PLAY_STATE = booleanPreferencesKey("save_play_state")
        val DOWNLOAD_QUALITY = intPreferencesKey("download_quality") // 0:标准, 1:高品质, 2:无损
        val DOWNLOAD_ONLY_WIFI = booleanPreferencesKey("download_only_wifi")
        val SHOW_NOTIFICATION = booleanPreferencesKey("show_notification")
        val SHOW_LOCK_SCREEN = booleanPreferencesKey("show_lock_screen")
        val CACHE_SIZE_LIMIT = longPreferencesKey("cache_size_limit") // MB
        val AUTO_CLEAR_CACHE = booleanPreferencesKey("auto_clear_cache")
        val PLAY_HISTORY_LIMIT = intPreferencesKey("play_history_limit")
        val SEARCH_HISTORY_LIMIT = intPreferencesKey("search_history_limit")
        val ENABLE_EQUALIZER = booleanPreferencesKey("enable_equalizer")
        val EQUALIZER_PRESET = intPreferencesKey("equalizer_preset")
        val ENABLE_AUDIO_FOCUS = booleanPreferencesKey("enable_audio_focus")
        val ENABLE_BLUETOOTH = booleanPreferencesKey("enable_bluetooth")
        val DEFAULT_MUSIC_SOURCE = stringPreferencesKey("default_music_source")
        val ENABLE_AUTO_SOURCE_SWITCH = booleanPreferencesKey("enable_auto_source_switch")
        val SHOW_LOCAL_MUSIC = booleanPreferencesKey("show_local_music")
        val LOCAL_MUSIC_PATHS = stringPreferencesKey("local_music_paths") // JSON格式
        val LANGUAGE = stringPreferencesKey("language")
        val FIRST_LAUNCH = booleanPreferencesKey("first_launch")
        val LAST_VERSION = stringPreferencesKey("last_version")
        val USER_ID = longPreferencesKey("user_id")
        val USER_TOKEN = stringPreferencesKey("user_token")
        val USER_COOKIE = stringPreferencesKey("user_cookie")
        val LOGIN_EXPIRED_AT = longPreferencesKey("login_expired_at")
    }

    /**
     * 保存主题模式
     * @param context 上下文
     * @param themeMode 主题模式
     */
    suspend fun saveThemeMode(context: Context, themeMode: Int) {
        context.musicDataStore.edit { preferences ->
            preferences[SettingsKeys.THEME_MODE] = themeMode
        }
    }

    /**
     * 获取主题模式
     * @param context 上下文
     * @return 主题模式，默认返回0（跟随系统）
     */
    fun getThemeMode(context: Context): Flow<Int> {
        return context.musicDataStore.data.map { preferences ->
            preferences[SettingsKeys.THEME_MODE] ?: 0
        }
    }

    /**
     * 保存歌词翻译引擎
     * @param context 上下文
     * @param engine 翻译引擎
     */
    suspend fun saveLyricTranslationEngine(context: Context, engine: String) {
        context.musicDataStore.edit { preferences ->
            preferences[SettingsKeys.LYRIC_TRANSLATION_ENGINE] = engine
        }
    }

    /**
     * 获取歌词翻译引擎
     * @param context 上下文
     * @return 翻译引擎，默认返回"none"
     */
    fun getLyricTranslationEngine(context: Context): Flow<String> {
        return context.musicDataStore.data.map { preferences ->
            preferences[SettingsKeys.LYRIC_TRANSLATION_ENGINE] ?: "none"
        }
    }

    /**
     * 保存歌词字体大小
     * @param context 上下文
     * @param fontSize 字体大小
     */
    suspend fun saveLyricFontSize(context: Context, fontSize: Float) {
        context.musicDataStore.edit { preferences ->
            preferences[SettingsKeys.LYRIC_FONT_SIZE] = fontSize
        }
    }

    /**
     * 获取歌词字体大小
     * @param context 上下文
     * @return 字体大小，默认返回16.0
     */
    fun getLyricFontSize(context: Context): Flow<Float> {
        return context.musicDataStore.data.map { preferences ->
            preferences[SettingsKeys.LYRIC_FONT_SIZE] ?: 16.0f
        }
    }

    /**
     * 保存歌词高亮颜色
     * @param context 上下文
     * @param color 颜色值（十六进制字符串）
     */
    suspend fun saveLyricHighlightColor(context: Context, color: String) {
        context.musicDataStore.edit { preferences ->
            preferences[SettingsKeys.LYRIC_HIGHLIGHT_COLOR] = color
        }
    }

    /**
     * 获取歌词高亮颜色
     * @param context 上下文
     * @return 颜色值，默认返回"#1db954"
     */
    fun getLyricHighlightColor(context: Context): Flow<String> {
        return context.musicDataStore.data.map { preferences ->
            preferences[SettingsKeys.LYRIC_HIGHLIGHT_COLOR] ?: "#1db954"
        }
    }

    /**
     * 保存是否显示歌词翻译
     * @param context 上下文
     * @param show 是否显示
     */
    suspend fun saveShowLyricTranslation(context: Context, show: Boolean) {
        context.musicDataStore.edit { preferences ->
            preferences[SettingsKeys.SHOW_LYRIC_TRANSLATION] = show
        }
    }

    /**
     * 获取是否显示歌词翻译
     * @param context 上下文
     * @return 是否显示，默认返回true
     */
    fun getShowLyricTranslation(context: Context): Flow<Boolean> {
        return context.musicDataStore.data.map { preferences ->
            preferences[SettingsKeys.SHOW_LYRIC_TRANSLATION] ?: true
        }
    }

    /**
     * 保存自动播放设置
     * @param context 上下文
     * @param autoPlay 是否自动播放
     */
    suspend fun saveAutoPlayOnStart(context: Context, autoPlay: Boolean) {
        context.musicDataStore.edit { preferences ->
            preferences[SettingsKeys.AUTO_PLAY_ON_START] = autoPlay
        }
    }

    /**
     * 获取自动播放设置
     * @param context 上下文
     * @return 是否自动播放，默认返回false
     */
    fun getAutoPlayOnStart(context: Context): Flow<Boolean> {
        return context.musicDataStore.data.map { preferences ->
            preferences[SettingsKeys.AUTO_PLAY_ON_START] ?: false
        }
    }

    /**
     * 保存下载质量
     * @param context 上下文
     * @param quality 下载质量
     */
    suspend fun saveDownloadQuality(context: Context, quality: Int) {
        context.musicDataStore.edit { preferences ->
            preferences[SettingsKeys.DOWNLOAD_QUALITY] = quality
        }
    }

    /**
     * 获取下载质量
     * @param context 上下文
     * @return 下载质量，默认返回1（高品质）
     */
    fun getDownloadQuality(context: Context): Flow<Int> {
        return context.musicDataStore.data.map { preferences ->
            preferences[SettingsKeys.DOWNLOAD_QUALITY] ?: 1
        }
    }

    /**
     * 保存仅WiFi下载设置
     * @param context 上下文
     * @param onlyWifi 仅WiFi下载
     */
    suspend fun saveDownloadOnlyWifi(context: Context, onlyWifi: Boolean) {
        context.musicDataStore.edit { preferences ->
            preferences[SettingsKeys.DOWNLOAD_ONLY_WIFI] = onlyWifi
        }
    }

    /**
     * 获取仅WiFi下载设置
     * @param context 上下文
     * @return 仅WiFi下载，默认返回true
     */
    fun getDownloadOnlyWifi(context: Context): Flow<Boolean> {
        return context.musicDataStore.data.map { preferences ->
            preferences[SettingsKeys.DOWNLOAD_ONLY_WIFI] ?: true
        }
    }

    /**
     * 保存默认音源
     * @param context 上下文
     * @param source 音源
     */
    suspend fun saveDefaultMusicSource(context: Context, source: Platform) {
        context.musicDataStore.edit { preferences ->
            preferences[SettingsKeys.DEFAULT_MUSIC_SOURCE] = source.name
        }
    }

    /**
     * 获取默认音源
     * @param context 上下文
     * @return 音源，默认返回NETEASE
     */
    fun getDefaultMusicSource(context: Context): Flow<Platform> {
        return context.musicDataStore.data.map { preferences ->
            val sourceName = preferences[SettingsKeys.DEFAULT_MUSIC_SOURCE] ?: "NETEASE"
            Platform.fromString(sourceName)
        }
    }

    /**
     * 保存是否启用自动音源切换
     * @param context 上下文
     * @param enabled 是否启用
     */
    suspend fun saveEnableAutoSourceSwitch(context: Context, enabled: Boolean) {
        context.musicDataStore.edit { preferences ->
            preferences[SettingsKeys.ENABLE_AUTO_SOURCE_SWITCH] = enabled
        }
    }

    /**
     * 获取是否启用自动音源切换
     * @param context 上下文
     * @return 是否启用，默认返回true
     */
    fun getEnableAutoSourceSwitch(context: Context): Flow<Boolean> {
        return context.musicDataStore.data.map { preferences ->
            preferences[SettingsKeys.ENABLE_AUTO_SOURCE_SWITCH] ?: true
        }
    }

    /**
     * 保存首次启动标记
     * @param context 上下文
     * @param isFirstLaunch 是否首次启动
     */
    suspend fun saveFirstLaunch(context: Context, isFirstLaunch: Boolean) {
        context.musicDataStore.edit { preferences ->
            preferences[SettingsKeys.FIRST_LAUNCH] = isFirstLaunch
        }
    }

    /**
     * 获取是否首次启动
     * @param context 上下文
     * @return 是否首次启动，默认返回true
     */
    fun isFirstLaunch(context: Context): Flow<Boolean> {
        return context.musicDataStore.data.map { preferences ->
            preferences[SettingsKeys.FIRST_LAUNCH] ?: true
        }
    }

    /**
     * 保存用户ID
     * @param context 上下文
     * @param userId 用户ID
     */
    suspend fun saveUserId(context: Context, userId: Long) {
        context.musicDataStore.edit { preferences ->
            preferences[SettingsKeys.USER_ID] = userId
        }
    }

    /**
     * 获取用户ID
     * @param context 上下文
     * @return 用户ID，默认返回-1
     */
    fun getUserId(context: Context): Flow<Long> {
        return context.musicDataStore.data.map { preferences ->
            preferences[SettingsKeys.USER_ID] ?: -1L
        }
    }

    /**
     * 保存用户Token
     * @param context 上下文
     * @param token Token
     */
    suspend fun saveUserToken(context: Context, token: String) {
        context.musicDataStore.edit { preferences ->
            preferences[SettingsKeys.USER_TOKEN] = token
        }
    }

    /**
     * 获取用户Token
     * @param context 上下文
     * @return Token，默认返回空字符串
     */
    fun getUserToken(context: Context): Flow<String> {
        return context.musicDataStore.data.map { preferences ->
            preferences[SettingsKeys.USER_TOKEN] ?: ""
        }
    }

    /**
     * 保存用户Cookie
     * @param context 上下文
     * @param cookie Cookie
     */
    suspend fun saveUserCookie(context: Context, cookie: String) {
        context.musicDataStore.edit { preferences ->
            preferences[SettingsKeys.USER_COOKIE] = cookie
        }
    }

    /**
     * 获取用户Cookie
     * @param context 上下文
     * @return Cookie，默认返回空字符串
     */
    fun getUserCookie(context: Context): Flow<String> {
        return context.musicDataStore.data.map { preferences ->
            preferences[SettingsKeys.USER_COOKIE] ?: ""
        }
    }

    /**
     * 清除用户登录信息
     * @param context 上下文
     */
    suspend fun clearUserLoginInfo(context: Context) {
        context.musicDataStore.edit { preferences ->
            preferences.remove(SettingsKeys.USER_ID)
            preferences.remove(SettingsKeys.USER_TOKEN)
            preferences.remove(SettingsKeys.USER_COOKIE)
            preferences.remove(SettingsKeys.LOGIN_EXPIRED_AT)
        }
    }

    /**
     * 检查用户是否已登录
     * @param context 上下文
     * @return 是否已登录
     */
    fun isUserLoggedIn(context: Context): Flow<Boolean> {
        return context.musicDataStore.data.map { preferences ->
            val userId = preferences[SettingsKeys.USER_ID] ?: -1L
            val token = preferences[SettingsKeys.USER_TOKEN] ?: ""
            val expiredAt = preferences[SettingsKeys.LOGIN_EXPIRED_AT] ?: 0L
            
            userId > 0 && token.isNotEmpty() && expiredAt > System.currentTimeMillis()
        }
    }

    // ==================== 通用方法 ====================

    /**
     * 保存字符串值
     * @param context 上下文
     * @param key Key
     * @param value 值
     */
    suspend fun saveString(context: Context, key: Preferences.Key<String>, value: String) {
        context.musicDataStore.edit { preferences ->
            preferences[key] = value
        }
    }

    /**
     * 获取字符串值
     * @param context 上下文
     * @param key Key
     * @param defaultValue 默认值
     * @return 字符串值
     */
    fun getString(context: Context, key: Preferences.Key<String>, defaultValue: String = ""): Flow<String> {
        return context.musicDataStore.data.map { preferences ->
            preferences[key] ?: defaultValue
        }
    }

    /**
     * 保存整数值
     * @param context 上下文
     * @param key Key
     * @param value 值
     */
    suspend fun saveInt(context: Context, key: Preferences.Key<Int>, value: Int) {
        context.musicDataStore.edit { preferences ->
            preferences[key] = value
        }
    }

    /**
     * 获取整数值
     * @param context 上下文
     * @param key Key
     * @param defaultValue 默认值
     * @return 整数值
     */
    fun getInt(context: Context, key: Preferences.Key<Int>, defaultValue: Int = 0): Flow<Int> {
        return context.musicDataStore.data.map { preferences ->
            preferences[key] ?: defaultValue
        }
    }

    /**
     * 保存长整数值
     * @param context 上下文
     * @param key Key
     * @param value 值
     */
    suspend fun saveLong(context: Context, key: Preferences.Key<Long>, value: Long) {
        context.musicDataStore.edit { preferences ->
            preferences[key] = value
        }
    }

    /**
     * 获取长整数值
     * @param context 上下文
     * @param key Key
     * @param defaultValue 默认值
     * @return 长整数值
     */
    fun getLong(context: Context, key: Preferences.Key<Long>, defaultValue: Long = 0L): Flow<Long> {
        return context.musicDataStore.data.map { preferences ->
            preferences[key] ?: defaultValue
        }
    }

    /**
     * 保存浮点数值
     * @param context 上下文
     * @param key Key
     * @param value 值
     */
    suspend fun saveFloat(context: Context, key: Preferences.Key<Float>, value: Float) {
        context.musicDataStore.edit { preferences ->
            preferences[key] = value
        }
    }

    /**
     * 获取浮点数值
     * @param context 上下文
     * @param key Key
     * @param defaultValue 默认值
     * @return 浮点数值
     */
    fun getFloat(context: Context, key: Preferences.Key<Float>, defaultValue: Float = 0f): Flow<Float> {
        return context.musicDataStore.data.map { preferences ->
            preferences[key] ?: defaultValue
        }
    }

    /**
     * 保存布尔值
     * @param context 上下文
     * @param key Key
     * @param value 值
     */
    suspend fun saveBoolean(context: Context, key: Preferences.Key<Boolean>, value: Boolean) {
        context.musicDataStore.edit { preferences ->
            preferences[key] = value
        }
    }

    /**
     * 获取布尔值
     * @param context 上下文
     * @param key Key
     * @param defaultValue 默认值
     * @return 布尔值
     */
    fun getBoolean(context: Context, key: Preferences.Key<Boolean>, defaultValue: Boolean = false): Flow<Boolean> {
        return context.musicDataStore.data.map { preferences ->
            preferences[key] ?: defaultValue
        }
    }

    /**
     * 删除指定Key的值
     * @param context 上下文
     * @param key Key
     */
    suspend fun remove(context: Context, key: Preferences.Key<*>) {
        context.musicDataStore.edit { preferences ->
            preferences.remove(key)
        }
    }

    /**
     * 清空所有偏好设置
     * @param context 上下文
     */
    suspend fun clearAll(context: Context) {
        context.musicDataStore.edit { preferences ->
            preferences.clear()
        }
    }

    /**
     * 获取值（一次性，阻塞）
     * @param context 上下文
     * @param key Key
     * @param defaultValue 默认值
     * @return 值
     */
    suspend fun getStringOnce(context: Context, key: Preferences.Key<String>, defaultValue: String = ""): String {
        return getString(context, key, defaultValue).first()
    }

    /**
     * 获取值（一次性，阻塞）
     * @param context 上下文
     * @param key Key
     * @param defaultValue 默认值
     * @return 值
     */
    suspend fun getIntOnce(context: Context, key: Preferences.Key<Int>, defaultValue: Int = 0): Int {
        return getInt(context, key, defaultValue).first()
    }

    /**
     * 获取值（一次性，阻塞）
     * @param context 上下文
     * @param key Key
     * @param defaultValue 默认值
     * @return 值
     */
    suspend fun getLongOnce(context: Context, key: Preferences.Key<Long>, defaultValue: Long = 0L): Long {
        return getLong(context, key, defaultValue).first()
    }

    /**
     * 获取值（一次性，阻塞）
     * @param context 上下文
     * @param key Key
     * @param defaultValue 默认值
     * @return 值
     */
    suspend fun getFloatOnce(context: Context, key: Preferences.Key<Float>, defaultValue: Float = 0f): Float {
        return getFloat(context, key, defaultValue).first()
    }

    /**
     * 获取值（一次性，阻塞）
     * @param context 上下文
     * @param key Key
     * @param defaultValue 默认值
     * @return 值
     */
    suspend fun getBooleanOnce(context: Context, key: Preferences.Key<Boolean>, defaultValue: Boolean = false): Boolean {
        return getBoolean(context, key, defaultValue).first()
    }
}