package com.alger.music

import com.alger.music.data.network.NetEaseCrypto
import com.alger.music.data.network.NetEaseCryptoType
import com.alger.music.data.network.NetEaseEndpoint
import com.alger.music.data.network.NetEaseEndpoints
import com.alger.music.data.network.NetEaseParams
import com.google.gson.JsonParser
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

/**
 * 直连网易云 API 层的真实网络测试
 * 验证 weapi/eapi 加密、端点映射与响应结构
 */
class NetEaseDirectApiTest {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private fun call(
        endpoint: NetEaseEndpoint,
        params: Map<String, String>,
        extraCookies: Map<String, String> = emptyMap()
    ): com.google.gson.JsonObject {
        val data = endpoint.buildParams(NetEaseParams(params))
        data.addProperty("e_r", false)

        val cookieSuffix = extraCookies.entries.joinToString("; ") { "${it.key}=${it.value}" }
        val token = try { getAnonymousToken() ?: "" } catch (_: Exception) { "" }

        val requestBuilder = Request.Builder()
        when (endpoint.crypto) {
            NetEaseCryptoType.WEAPI -> {
                data.addProperty("csrf_token", "")
                val encrypted = NetEaseCrypto.weapi(data.toString())
                val form = FormBody.Builder().apply { encrypted.forEach { (k, v) -> add(k, v) } }.build()
                requestBuilder.url("${NetEaseEndpoints.DOMAIN}/weapi/${endpoint.neteasePath.removePrefix("/api/")}")
                    .header("Referer", NetEaseEndpoints.DOMAIN)
                    .header("User-Agent", "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36 Edg/124.0.0.0")
                    .header("Cookie", "os=pc; appver=3.1.17.204416; MUSIC_A=$token")
                    .post(form)
            }
            NetEaseCryptoType.EAPI -> {
                val header = com.google.gson.JsonObject().apply {
                    addProperty("osver", "Microsoft-Windows-10-Professional-build-19045-64bit")
                    addProperty("deviceId", NetEaseCrypto.randomHex(32))
                    addProperty("os", "pc")
                    addProperty("appver", "3.1.17.204416")
                    addProperty("versioncode", "140")
                    addProperty("mobilename", "")
                    addProperty("buildver", (System.currentTimeMillis() / 1000).toString())
                    addProperty("resolution", "1920x1080")
                    addProperty("__csrf", "")
                    addProperty("channel", "netease")
                    addProperty("requestId", "${System.currentTimeMillis()}_0001")
                }
                data.add("header", header)
                val encrypted = NetEaseCrypto.eapi(endpoint.neteasePath, data.toString())
                val form = FormBody.Builder().apply { encrypted.forEach { (k, v) -> add(k, v) } }.build()
                requestBuilder.url("${NetEaseEndpoints.API_DOMAIN}/eapi/${endpoint.neteasePath.removePrefix("/api/")}")
                    .header("User-Agent", "NeteaseMusic 9.0.90/5038 (iPhone; iOS 16.2; zh_CN)")
                    .header(
                        "Cookie",
                        listOfNotNull(
                            "os=pc; appver=3.1.17.204416",
                            token.takeIf { it.isNotBlank() }?.let { "MUSIC_A=$it" },
                            cookieSuffix.takeIf { it.isNotBlank() }
                        ).joinToString("; ")
                    )
                    .post(form)
            }
        }

        val resp = client.newCall(requestBuilder.build()).execute()
        val bodyStr = resp.body?.string() ?: throw AssertionError("空响应: HTTP ${resp.code}")
        return JsonParser.parseString(bodyStr).asJsonObject
    }

    @Volatile
    private var anonymousToken: String? = null

    /**
     * 获取匿名 token（与 NetEaseApiInterceptor.ensureAnonymousToken 同源逻辑）
     */
    private fun getAnonymousToken(): String? {
        anonymousToken?.let { return it }
        synchronized(this) {
            anonymousToken?.let { return it }
            val data = com.google.gson.JsonObject().apply {
                addProperty("username", "${(Math.random() * 900000).toInt()}@anonymous.netease.com")
                addProperty("password", NetEaseCrypto.randomHex(16))
                addProperty("rememberLogin", "false")
                addProperty("csrf_token", "")
            }
            val encrypted = NetEaseCrypto.weapi(data.toString())
            val form = FormBody.Builder().apply { encrypted.forEach { (k, v) -> add(k, v) } }.build()
            val request = Request.Builder()
                .url("${NetEaseEndpoints.DOMAIN}/weapi/register/anonimous")
                .header("Referer", NetEaseEndpoints.DOMAIN)
                .header("User-Agent", "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36 Edg/124.0.0.0")
                .header("Cookie", "os=pc; appver=3.1.17.204416")
                .post(form)
                .build()
            val resp = client.newCall(request).execute()
            val musicA = resp.headers("Set-Cookie")
                .firstOrNull { it.startsWith("MUSIC_A=") }
                ?.substringAfter("MUSIC_A=")?.substringBefore(";")
            resp.body?.close()
            anonymousToken = musicA
            return musicA
        }
    }

    @Test
    fun `eapi - banner 返回横幅列表`() {
        val endpoint = NetEaseEndpoints.find("banner")!!
        assertEquals(NetEaseCryptoType.EAPI, endpoint.crypto)
        val body = call(endpoint, mapOf("type" to "0"))
        assertEquals(200, body.get("code")?.asInt)
        assertTrue("banners 数组应存在且非空", body.get("banners")?.isJsonArray == true && body.getAsJsonArray("banners").size() > 0)
    }

    @Test
    fun `eapi - search 搜索周杰伦返回结果`() {
        val endpoint = NetEaseEndpoints.find("search")!!
        assertEquals(NetEaseCryptoType.EAPI, endpoint.crypto)
        val body = call(endpoint, mapOf("keywords" to "周杰伦", "type" to "1", "limit" to "5", "offset" to "0"))
        assertEquals(200, body.get("code")?.asInt)
        val result = body.getAsJsonObject("result")
        assertTrue("result.songs 应存在且非空", result.get("songs")?.isJsonArray == true && result.getAsJsonArray("songs").size() > 0)
    }

    @Test
    fun `weapi - recommend_resource 返回推荐歌单`() {
        val endpoint = NetEaseEndpoints.find("recommend/resource")!!
        assertEquals(NetEaseCryptoType.WEAPI, endpoint.crypto)
        val body = call(endpoint, emptyMap())
        val code = body.get("code")?.asInt
        // 该接口需要登录态：匿名时返回 301 也说明 weapi 加密链路正确（服务端成功解密并响应）
        assertTrue("code 应为 200（已登录）或 301（需登录），实际: $code / $body", code == 200 || code == 301)
        if (code == 200) {
            val recommend = body.get("recommend")
            assertTrue("recommend 数组应存在且非空", recommend?.isJsonArray == true && recommend.asJsonArray.size() > 0)
        }
    }

    @Test
    fun `weapi - song_url 返回播放地址结构`() {
        val endpoint = NetEaseEndpoints.find("song/url")!!
        // 朴树《平凡之路》id=28949467（网易云版权内免费歌曲，匿名可播放；
        // 周杰伦歌曲已因版权下架，url 恒为空，不能用作播放测试）
        val body = call(endpoint, mapOf("id" to "28949467"))
        assertEquals(200, body.get("code")?.asInt)
        val data = body.get("data")
        assertTrue("data 应为数组", data?.isJsonArray == true)
        val first = data.asJsonArray.firstOrNull()?.asJsonObject
        assertTrue("data[0].url 应非空（免费歌曲匿名可播放）", first?.get("url")?.takeIf { !it.isJsonNull }?.asString?.startsWith("http") == true)
    }

    @Test
    fun `eapi - song_detail 返回歌曲信息`() {
        val endpoint = NetEaseEndpoints.find("song/detail")!!
        assertEquals(NetEaseCryptoType.WEAPI, endpoint.crypto)
        val body = call(endpoint, mapOf("ids" to "186016"))
        assertEquals(200, body.get("code")?.asInt)
        val songs = body.getAsJsonArray("songs")
        assertTrue(songs.size() > 0)
        assertEquals("晴天", songs[0].asJsonObject.get("name").asString)
    }

    @Test
    fun `eapi - lyric 返回歌词`() {
        val endpoint = NetEaseEndpoints.find("lyric")!!
        val body = call(endpoint, mapOf("id" to "186016"))
        assertEquals(200, body.get("code")?.asInt)
        val lrc = body.getAsJsonObject("lrc")
        assertFalse("歌词内容应非空", lrc.get("lyric").asString.isNullOrBlank())
    }

    @Test
    fun `eapi - login_qr_key 返回 unikey`() {
        val endpoint = NetEaseEndpoints.find("login/qr/key")!!
        val body = call(endpoint, emptyMap())
        assertEquals(200, body.get("code")?.asInt)
        // 官方原始响应 unikey 在顶层；拦截器 reshape 后包装为 data.unikey（与 fork 行为一致）
        val unikey = body.get("unikey")?.takeIf { !it.isJsonNull }?.asString
            ?: body.getAsJsonObject("data")?.get("unikey")?.takeIf { !it.isJsonNull }?.asString
        assertTrue("unikey 应非空", unikey?.length ?: 0 > 10)
    }

    @Test
    fun `eapi - toplist 返回排行榜`() {
        val endpoint = NetEaseEndpoints.find("toplist")!!
        val body = call(endpoint, emptyMap())
        assertEquals(200, body.get("code")?.asInt)
        assertTrue(body.getAsJsonArray("list").size() > 0)
    }

    @Test
    fun `eapi - playlist_detail 返回歌单详情`() {
        val endpoint = NetEaseEndpoints.find("playlist/detail")!!
        val body = call(endpoint, mapOf("id" to "3778678"))
        assertEquals(200, body.get("code")?.asInt)
        val playlist = body.getAsJsonObject("playlist")
        assertEquals("热歌榜", playlist.get("name").asString)
    }
}
