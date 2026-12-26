package com.alger.music.data.parser

import android.util.Log
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * GD 音乐台音源解析器
 *
 * 网易云官方接口对未登录/非 VIP 账号的付费歌曲只会返回 30~45 秒试听片段
 * （响应中带 freeTrialInfo，url 指向 jd-musicrep-ts 的短音频）。
 * 这里通过 GD 音乐台的公开接口按网易云歌曲 ID 换取完整音轨地址，
 * 供播放、批量取 URL 和下载三条链路共用。
 */
@Singleton
class GDStudioResolver @Inject constructor() {

    companion object {
        private const val TAG = "GDStudioResolver"
        private const val API_BASE = "https://music-api.gdstudio.xyz/api.php"
        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"

        private val CLIENT: OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    /**
     * 按音质请求完整播放地址，高音质失败时自动降级。
     * 服务端 5xx/429（如 GD 音乐台整体不可用）时立即终止，不再逐档重试。
     * @param songId 网易云歌曲 ID
     * @param quality standard / higher / exhigh / lossless ...
     */
    suspend fun resolve(songId: Long, quality: String = "exhigh"): GDStudioAudio? =
        withContext(Dispatchers.IO) {
            if (songId <= 0) return@withContext null

            val preferred = bitrateFor(quality)
            val candidates = listOf(preferred, 320, 128).distinct()

            for (br in candidates) {
                val result = requestUrl(songId, br)
                if (result.audio != null) {
                    Log.i(TAG, "完整音源解析成功: id=$songId, br=$br, size=${result.audio.size}")
                    return@withContext result.audio
                }
                if (result.serverUnavailable) {
                    // 服务端整体不可用（503/429/5xx），换码率重试无意义，快速失败
                    Log.w(TAG, "GD服务不可用(http=5xx/429)，快速终止解析: id=$songId")
                    return@withContext null
                }
            }

            Log.w(TAG, "完整音源解析失败: id=$songId")
            null
        }

    private data class GDRequestResult(
        val audio: GDStudioAudio? = null,
        val serverUnavailable: Boolean = false
    )

    private fun requestUrl(songId: Long, br: Int): GDRequestResult {
        val url = "$API_BASE?types=url&source=netease&id=$songId&br=$br"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
            .get()
            .build()

        return try {
            CLIENT.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.w(TAG, "GD接口 http=${response.code}, id=$songId, br=$br")
                    // 5xx 与 429：服务端问题，重试其他码率无意义
                    val serverDown = response.code >= 500 || response.code == 429
                    return GDRequestResult(serverUnavailable = serverDown)
                }
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) return GDRequestResult()

                val obj = JsonParser.parseString(body)
                    .takeIf { it.isJsonObject }?.asJsonObject ?: return GDRequestResult()
                val musicUrl = obj.get("url")
                    ?.takeIf { !it.isJsonNull }
                    ?.asString
                    ?.takeIf { it.isNotBlank() && it != "null" }
                    ?: return GDRequestResult()

                val actualBrKbps = obj.get("br")?.takeIf { !it.isJsonNull }?.asInt ?: br
                val size = obj.get("size")?.takeIf { !it.isJsonNull }?.asLong ?: 0L

                GDRequestResult(
                    audio = GDStudioAudio(
                        url = musicUrl,
                        br = actualBrKbps * 1000,
                        size = size,
                        quality = qualityName(actualBrKbps)
                    )
                )
            }
        } catch (error: Exception) {
            Log.w(TAG, "GD请求异常(id=$songId, br=$br): ${error.message}")
            GDRequestResult()
        }
    }

    fun bitrateFor(quality: String): Int = when (quality.lowercase()) {
        "standard" -> 128
        "higher" -> 192
        "exhigh", "hires" -> 320
        "lossless", "jymaster", "sky", "jyeffect" -> 999
        else -> 320
    }

    private fun qualityName(brKbps: Int): String = when {
        brKbps >= 999 -> "lossless"
        brKbps >= 320 -> "exhigh"
        brKbps >= 192 -> "higher"
        else -> "standard"
    }
}

/**
 * GD 音乐台返回的完整音源信息
 */
data class GDStudioAudio(
    val url: String,
    val br: Int,
    val size: Long,
    val quality: String
)
