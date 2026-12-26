package com.alger.music.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.alger.music.data.model.LyricConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// DataStore 扩展
private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

/**
 * LX Music 脚本配置
 */
@Serializable
data class LxMusicScript(
    val id: String,
    val name: String,
    val script: String,
    val source: String? = null
)

/**
 * 代理配置
 */
@Serializable
data class ProxyConfig(
    val enable: Boolean = false,
    val protocol: String = "http",
    val host: String = "",
    val port: Int = 0
)

/**
 * 应用设置数据类
 */
@Serializable
data class AppSettings(
    // 音乐解锁功能
    val enableMusicUnblock: Boolean = true,
    val enabledMusicSources: List<String> = listOf("gdmusic", "lxMusic", "migu", "kugou", "kuwo"),
    val musicQuality: String = "higher", // standard, higher, exhigh, lossless, hires
    
    // LX Music设置
    val activeLxMusicApiId: String? = null,
    val lxMusicScripts: List<LxMusicScript> = emptyList(),
    
    // 自定义API设置
    val customApiPlugin: String? = null,
    
    // 代理设置
    val proxyConfig: ProxyConfig? = null,
    val enableRealIP: Boolean = false,
    val realIP: String? = null,
    
    // 播放设置
    val autoPlay: Boolean = true,
    val playbackRate: Float = 1.0f,
    val volume: Float = 1.0f,
    
    // 歌词设置
    val lyricConfig: LyricConfig = LyricConfig(),
    
    // 主题设置
    val themeMode: Int = 0, // 0: 跟随系统, 1: 浅色, 2: 深色
    val dynamicColor: Boolean = true,
    val useSerifFont: Boolean = false, // 英文字符使用衬线字体（中文保持系统默认）
    
    // 其他设置
    val language: String = "zh-CN",
    val musicApiPort: Int = 3000
)

/**
 * 设置管理器
 * 使用 DataStore 管理应用设置
 */
class SettingsManager(private val context: Context) {

    // DataStore 的 Key 定义
    private object PreferencesKeys {
        val ENABLE_MUSIC_UNBLOCK = booleanPreferencesKey("enable_music_unblock")
        val ENABLED_MUSIC_SOURCES = stringPreferencesKey("enabled_music_sources")
        val MUSIC_QUALITY = stringPreferencesKey("music_quality")
        
        val ACTIVE_LX_MUSIC_API_ID = stringPreferencesKey("active_lx_music_api_id")
        val LX_MUSIC_SCRIPTS = stringPreferencesKey("lx_music_scripts")
        
        val CUSTOM_API_PLUGIN = stringPreferencesKey("custom_api_plugin")
        
        val PROXY_CONFIG = stringPreferencesKey("proxy_config")
        val ENABLE_REAL_IP = booleanPreferencesKey("enable_real_ip")
        val REAL_IP = stringPreferencesKey("real_ip")
        
        val AUTO_PLAY = booleanPreferencesKey("auto_play")
        val PLAYBACK_RATE = floatPreferencesKey("playback_rate")
        val VOLUME = floatPreferencesKey("volume")
        
        val LYRIC_CONFIG = stringPreferencesKey("lyric_config")
        
        val THEME_MODE = intPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val USE_SERIF_FONT = booleanPreferencesKey("use_serif_font")
        
        val LANGUAGE = stringPreferencesKey("language")
        val MUSIC_API_PORT = intPreferencesKey("music_api_port")
    }

    // JSON 序列化器
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    /**
     * 获取设置 Flow
     * 响应式监听设置变化
     */
    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { preferences ->
        AppSettings(
            // 音乐解锁功能
            enableMusicUnblock = preferences[PreferencesKeys.ENABLE_MUSIC_UNBLOCK] ?: true,
            enabledMusicSources = parseStringList(preferences[PreferencesKeys.ENABLED_MUSIC_SOURCES])
                ?: listOf("gdmusic", "lxMusic", "migu", "kugou", "kuwo"),
            musicQuality = preferences[PreferencesKeys.MUSIC_QUALITY] ?: "higher",
            
            // LX Music设置
            activeLxMusicApiId = preferences[PreferencesKeys.ACTIVE_LX_MUSIC_API_ID],
            lxMusicScripts = parseLxMusicScripts(preferences[PreferencesKeys.LX_MUSIC_SCRIPTS]),
            
            // 自定义API设置
            customApiPlugin = preferences[PreferencesKeys.CUSTOM_API_PLUGIN],
            
            // 代理设置
            proxyConfig = parseProxyConfig(preferences[PreferencesKeys.PROXY_CONFIG]),
            enableRealIP = preferences[PreferencesKeys.ENABLE_REAL_IP] ?: false,
            realIP = preferences[PreferencesKeys.REAL_IP],
            
            // 播放设置
            autoPlay = preferences[PreferencesKeys.AUTO_PLAY] ?: true,
            playbackRate = preferences[PreferencesKeys.PLAYBACK_RATE] ?: 1.0f,
            volume = preferences[PreferencesKeys.VOLUME] ?: 1.0f,
            
            // 歌词设置
            lyricConfig = parseLyricConfig(preferences[PreferencesKeys.LYRIC_CONFIG]),
            
            // 主题设置
            themeMode = preferences[PreferencesKeys.THEME_MODE] ?: 0,
            dynamicColor = preferences[PreferencesKeys.DYNAMIC_COLOR] ?: true,
            useSerifFont = preferences[PreferencesKeys.USE_SERIF_FONT] ?: false,
            
            // 其他设置
            language = preferences[PreferencesKeys.LANGUAGE] ?: "zh-CN",
            musicApiPort = preferences[PreferencesKeys.MUSIC_API_PORT] ?: 3000
        )
    }

    /**
     * 获取当前设置
     * 挂起函数，返回当前设置值
     */
    suspend fun getSettings(): AppSettings {
        return settingsFlow.first()
    }

    /**
     * 更新设置
     * @param settings 新的设置值
     */
    suspend fun updateSettings(settings: AppSettings) {
        context.settingsDataStore.edit { preferences ->
            // 音乐解锁功能
            preferences[PreferencesKeys.ENABLE_MUSIC_UNBLOCK] = settings.enableMusicUnblock
            preferences[PreferencesKeys.ENABLED_MUSIC_SOURCES] = 
                json.encodeToString(settings.enabledMusicSources)
            preferences[PreferencesKeys.MUSIC_QUALITY] = settings.musicQuality
            
            // LX Music设置
            settings.activeLxMusicApiId?.let {
                preferences[PreferencesKeys.ACTIVE_LX_MUSIC_API_ID] = it
            } ?: run {
                preferences.remove(PreferencesKeys.ACTIVE_LX_MUSIC_API_ID)
            }
            preferences[PreferencesKeys.LX_MUSIC_SCRIPTS] = 
                json.encodeToString(settings.lxMusicScripts)
            
            // 自定义API设置
            settings.customApiPlugin?.let {
                preferences[PreferencesKeys.CUSTOM_API_PLUGIN] = it
            } ?: run {
                preferences.remove(PreferencesKeys.CUSTOM_API_PLUGIN)
            }
            
            // 代理设置
            settings.proxyConfig?.let {
                preferences[PreferencesKeys.PROXY_CONFIG] = json.encodeToString(it)
            } ?: run {
                preferences.remove(PreferencesKeys.PROXY_CONFIG)
            }
            preferences[PreferencesKeys.ENABLE_REAL_IP] = settings.enableRealIP
            settings.realIP?.let {
                preferences[PreferencesKeys.REAL_IP] = it
            } ?: run {
                preferences.remove(PreferencesKeys.REAL_IP)
            }
            
            // 播放设置
            preferences[PreferencesKeys.AUTO_PLAY] = settings.autoPlay
            preferences[PreferencesKeys.PLAYBACK_RATE] = settings.playbackRate
            preferences[PreferencesKeys.VOLUME] = settings.volume
            
            // 歌词设置
            preferences[PreferencesKeys.LYRIC_CONFIG] = json.encodeToString(settings.lyricConfig)
            
            // 主题设置
            preferences[PreferencesKeys.THEME_MODE] = settings.themeMode
            preferences[PreferencesKeys.DYNAMIC_COLOR] = settings.dynamicColor
            preferences[PreferencesKeys.USE_SERIF_FONT] = settings.useSerifFont
            
            // 其他设置
            preferences[PreferencesKeys.LANGUAGE] = settings.language
            preferences[PreferencesKeys.MUSIC_API_PORT] = settings.musicApiPort
        }
    }

    /**
     * 更新单个设置项
     * @param update 修改函数
     */
    suspend fun updateSettings(update: (AppSettings) -> AppSettings) {
        val currentSettings = getSettings()
        val newSettings = update(currentSettings)
        updateSettings(newSettings)
    }

    /**
     * 重置为默认设置
     */
    suspend fun resetToDefault() {
        updateSettings(AppSettings())
    }

    /**
     * 清除所有设置
     */
    suspend fun clearAllSettings() {
        context.settingsDataStore.edit { preferences ->
            preferences.clear()
        }
    }

    // ==================== 单项设置快捷方法 ====================

    /**
     * 更新音乐解锁开关
     */
    suspend fun setEnableMusicUnblock(enable: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.ENABLE_MUSIC_UNBLOCK] = enable
        }
    }

    /**
     * 更新启用的音源列表
     */
    suspend fun setEnabledMusicSources(sources: List<String>) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.ENABLED_MUSIC_SOURCES] = json.encodeToString(sources)
        }
    }

    /**
     * 更新音质设置
     */
    suspend fun setMusicQuality(quality: String) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.MUSIC_QUALITY] = quality
        }
    }

    /**
     * 更新音量
     */
    suspend fun setVolume(volume: Float) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.VOLUME] = volume
        }
    }

    /**
     * 更新播放速率
     */
    suspend fun setPlaybackRate(rate: Float) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.PLAYBACK_RATE] = rate
        }
    }

    /**
     * 更新自动播放
     */
    suspend fun setAutoPlay(autoPlay: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_PLAY] = autoPlay
        }
    }

    /**
     * 更新主题模式
     */
    suspend fun setThemeMode(mode: Int) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = mode
        }
    }

    /**
     * 更新动态颜色开关
     */
    suspend fun setDynamicColor(enable: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.DYNAMIC_COLOR] = enable
        }
    }

    /**
     * 更新英文衬线字体开关
     */
    suspend fun setUseSerifFont(enable: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.USE_SERIF_FONT] = enable
        }
    }

    /**
     * 更新语言设置
     */
    suspend fun setLanguage(language: String) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.LANGUAGE] = language
        }
    }

    /**
     * 更新代理配置
     */
    suspend fun setProxyConfig(config: ProxyConfig?) {
        context.settingsDataStore.edit { preferences ->
            config?.let {
                preferences[PreferencesKeys.PROXY_CONFIG] = json.encodeToString(it)
            } ?: run {
                preferences.remove(PreferencesKeys.PROXY_CONFIG)
            }
        }
    }

    /**
     * 更新歌词配置
     */
    suspend fun setLyricConfig(config: LyricConfig) {
        context.settingsDataStore.edit { preferences ->
            preferences[PreferencesKeys.LYRIC_CONFIG] = json.encodeToString(config)
        }
    }

    // ==================== 辅助解析方法 ====================

    /**
     * 解析字符串列表
     */
    private fun parseStringList(jsonString: String?): List<String>? {
        return jsonString?.let {
            try {
                json.decodeFromString<List<String>>(it)
            } catch (e: Exception) {
                null
            }
        }
    }

    /**
     * 解析 LX Music 脚本列表
     */
    private fun parseLxMusicScripts(jsonString: String?): List<LxMusicScript> {
        return jsonString?.let {
            try {
                json.decodeFromString<List<LxMusicScript>>(it)
            } catch (e: Exception) {
                emptyList()
            }
        } ?: emptyList()
    }

    /**
     * 解析代理配置
     */
    private fun parseProxyConfig(jsonString: String?): ProxyConfig? {
        return jsonString?.let {
            try {
                json.decodeFromString<ProxyConfig>(it)
            } catch (e: Exception) {
                null
            }
        }
    }

    /**
     * 解析歌词配置
     */
    private fun parseLyricConfig(jsonString: String?): LyricConfig {
        return jsonString?.let {
            try {
                json.decodeFromString<LyricConfig>(it)
            } catch (e: Exception) {
                LyricConfig()
            }
        } ?: LyricConfig()
    }

    companion object {
        @Volatile
        private var INSTANCE: SettingsManager? = null

        /**
         * 获取单例实例
         */
        fun getInstance(context: Context): SettingsManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SettingsManager(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
}