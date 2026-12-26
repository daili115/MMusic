package com.alger.music.data.parser

import android.util.Log
import com.alger.music.data.model.Platform
import com.alger.music.data.model.Song

/**
 * GD音乐台解析策略
 *
 * 网易云官方接口在未登录/VIP 受限时，对部分歌曲只返回 30~45 秒的试听片段
 * （响应中的 freeTrialInfo 字段）。这里通过 GD 音乐台按歌曲 ID 换取完整音源地址，
 * 作为内置的完整播放兜底。
 */
class GDMusicStrategy(
    private val cacheManager: CacheManager,
    private val resolver: GDStudioResolver
) : MusicSourceStrategy {

    companion object {
        private const val TAG = "GDMusicStrategy"
    }

    override val name: String = "gdmusic"
    override val priority: Int = 3

    /**
     * GD 音乐台是内置的完整播放兜底，不依赖用户在设置里勾选音源，
     * 否则用户只勾选了酷狗/咪咕等未实现的音源时会退回网易云试听片段。
     */
    override fun canHandle(
        sources: List<Platform>,
        enabledSources: List<Platform>,
        customApiEnabled: Boolean
    ): Boolean = true

    override suspend fun parse(
        id: Long,
        song: Song,
        quality: String,
        sources: List<Platform>
    ): MusicParseResult? {
        if (cacheManager.isInFailedCache(id, name)) {
            return null
        }

        return try {
            Log.d(TAG, "尝试使用GD音乐台解析: id=$id, quality=$quality")
            val audio = RetryHelper.withRetryAndValidation(
                fn = { resolver.resolve(id, quality) },
                isValid = { it != null },
                maxRetries = 1
            )

            if (audio != null) {
                Log.d(TAG, "GD音乐台解析成功: ${audio.url.take(80)}")
                return MusicParseResult.success(
                    MusicParseData(
                        url = audio.url,
                        br = audio.br,
                        size = audio.size,
                        platform = "gdmusic",
                        source = "netease",
                        quality = audio.quality
                    )
                )
            }

            cacheManager.addFailedCache(id, name)
            null
        } catch (error: Exception) {
            Log.e(TAG, "GD音乐台解析失败: ${error.message}")
            cacheManager.addFailedCache(id, name)
            null
        }
    }
}
