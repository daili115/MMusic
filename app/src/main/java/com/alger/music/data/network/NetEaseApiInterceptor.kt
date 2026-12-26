package com.alger.music.data.network

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.FormBody
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import java.util.concurrent.TimeUnit

/**
 * 会话存储
 * 保存当前登录用户 uid（Cookie 由 CookieManager 保存）
 */
@javax.inject.Singleton
class SessionStore @javax.inject.Inject constructor() {
    @Volatile
    var uid: Long? = null
}

/**
 * 网易云 API 直连拦截器
 *
 * 拦截应用对 ApiService 的所有请求，转换为网易云官方接口的 weapi/eapi 调用。
 * 与 Windows 桌面版内置的 netease-cloud-music-api 本地服务行为一致，
 * 不再依赖任何公共 API 部署。
 */
@javax.inject.Singleton
class NetEaseApiInterceptor @javax.inject.Inject constructor(
    private val cookieManager: CookieManager,
    private val sessionStore: SessionStore
) : Interceptor {

    companion object {
        private const val TAG = "NetEaseApi"
        private val CALL_CLIENT = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
        private val JSON = "application/json; charset=utf-8".toMediaTypeOrNull()
        private val ALLOWED_CODES = setOf(301, 302, 400, 501, 502, 512, 800, 801, 802, 803)
    }

    private val gson = Gson()
    private val anonymousLock = Any()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val appPath = request.url.encodedPath.trim('/').substringBefore('?')
        val endpoint = NetEaseEndpoints.find(appPath) ?: return chain.proceed(request)

        // 收集请求参数（query + form body）
        val rawParams = mutableMapOf<String, String>()
        request.url.queryParameterNames.forEach { name ->
            request.url.queryParameter(name)?.let { rawParams[name] = it }
        }
        (request.body as? FormBody)?.let { form ->
            for (i in 0 until form.size) {
                rawParams[form.encodedName(i)] = form.encodedValue(i)
            }
        }
        val params = NetEaseParams(rawParams)

        return try {
            when (appPath) {
                // 复合接口：歌单全部歌曲
                "playlist/track/all" -> handlePlaylistTracks(request, params)
                // 二维码创建：netease-cloud-music-api 的 login/qr/create 本身就是本地生成图片
                // （网易官方无此接口，eapi/weapi 均 404），用 unikey 本地渲染二维码
                "login/qr/create" -> handleQrCreate(request, params)
                else -> {
                    // likelist 需要当前登录用户 uid
                    if (appPath == "likelist" && params.str("uid").isBlank()) {
                        resolveUid()?.let { rawParams["uid"] = it.toString() }
                    }
                    val call = buildCall(endpoint, NetEaseParams(rawParams))
                    Log.i(TAG, "call $appPath -> ${call.url}")
                    val resp = CALL_CLIENT.newCall(call).execute()
                    Log.i(TAG, "resp $appPath http=${resp.code}")
                    finishWithBody(request, resp, endpoint.reshape)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "NetEase call failed: $appPath", e)
            errorResponse(request, 502, e.message ?: "网络请求失败")
        }
    }

    /**
     * 本地生成登录二维码（与 netease-cloud-music-api 的 login/qr/create 行为一致）
     * 二维码内容为 https://music.163.com/login?codekey=<unikey>
     */
    private fun handleQrCreate(request: Request, params: NetEaseParams): Response {
        val key = params.str("key")
        val body = JsonObject().apply {
            addProperty("code", 200)
            add("data", JsonObject().apply {
                addProperty(
                    "qrimg",
                    "data:image/png;base64," + android.util.Base64.encodeToString(
                        qrPng("https://music.163.com/login?codekey=$key"),
                        android.util.Base64.NO_WRAP
                    )
                )
            })
        }
        return jsonResponse(request, body.toString())
    }

    private fun qrPng(content: String): ByteArray {
        val size = 420
        val matrix = com.google.zxing.qrcode.QRCodeWriter()
            .encode(content, com.google.zxing.BarcodeFormat.QR_CODE, size, size)
        val pixels = IntArray(size * size)
        for (y in 0 until size) {
            for (x in 0 until size) {
                pixels[y * size + x] = if (matrix.get(x, y)) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
            }
        }
        val bitmap = android.graphics.Bitmap.createBitmap(pixels, size, size, android.graphics.Bitmap.Config.ARGB_8888)
        val out = java.io.ByteArrayOutputStream()
        bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        bitmap.recycle()
        return out.toByteArray()
    }

    /**
     * 解析当前登录用户 uid（优先内存缓存，否则请求账户接口）
     */
    private fun resolveUid(): Long? {
        sessionStore.uid?.let { return it }
        return try {
            val loginStatus = NetEaseEndpoints.find("login/status")!!
            val resp = CALL_CLIENT.newCall(buildCall(loginStatus, NetEaseParams(emptyMap()))).execute()
            val body = parseBody(resp) ?: return null
            val dataObj = body.get("data")
            if (dataObj == null || !dataObj.isJsonObject) return null
            val account = dataObj.asJsonObject.get("account")
            if (account == null || !account.isJsonObject) return null
            val id = account.asJsonObject.get("id")
            if (id == null || !id.isJsonPrimitive) return null
            val uid = id.asJsonPrimitive.asLong
            sessionStore.uid = uid
            uid
        } catch (_: Exception) {
            null
        }
    }

    /**
     * 歌单全部歌曲：先取歌单详情得到 trackIds，再批量取歌曲详情
     */
    private fun handlePlaylistTracks(request: Request, params: NetEaseParams): Response {
        val limit = params.int("limit", 1000).takeIf { it > 0 } ?: 1000
        val offset = params.int("offset", 0)

        val detailEndpoint = NetEaseEndpoints.find("playlist/track/all")!!
        val detailResp = CALL_CLIENT.newCall(buildCall(detailEndpoint, params)).execute()
        val detailBody = parseBody(detailResp) ?: return errorResponse(request, 502, "获取歌单详情失败")

        val trackIds = mutableListOf<String>()
        try {
            val playlist = detailBody.getAsJsonObject("playlist")
            val ids = playlist?.getAsJsonArray("trackIds")
            ids?.forEach { item ->
                (item as? JsonObject)?.get("id")?.asJsonPrimitive?.asString?.let { trackIds.add(it) }
            }
        } catch (_: Exception) {
        }

        if (trackIds.isEmpty()) {
            detailBody.addProperty("code", 200)
            return jsonResponse(request, detailBody.toString())
        }

        val pageIds = trackIds.drop(offset).take(limit)
        val c = "[" + pageIds.joinToString(",") { "{\"id\":$it}" } + "]"
        val songDetailEndpoint = NetEaseEndpoint(
            "v3/song/detail", "/api/v3/song/detail", NetEaseCryptoType.WEAPI,
            { _ -> JsonObject().apply { addProperty("c", c) } }
        )
        val songResp = CALL_CLIENT.newCall(buildCall(songDetailEndpoint, NetEaseParams(emptyMap()))).execute()
        val songBody = parseBody(songResp) ?: JsonObject().apply { addProperty("code", 200) }
        return jsonResponse(request, JsonObject().apply {
            addProperty("code", 200)
            add("data", songBody)
        }.toString())
    }

    /**
     * 获取匿名 token（与桌面版 fork 的 anonymous 逻辑一致）
     * 无 MUSIC_U 且无 MUSIC_A 时，调用 /register/anonimous 获取 MUSIC_A，
     * 避免匿名请求 song/url 等接口被风控拦截（code -460）
     */
    private fun ensureAnonymousToken(cookieObj: MutableMap<String, String>) {
        if (cookieObj["MUSIC_U"]?.isNotBlank() == true) return
        if (cookieObj["MUSIC_A"]?.isNotBlank() == true) return
        synchronized(anonymousLock) {
            // 双检：并发场景下其他线程可能已写入 cookie
            cookieManager.getCookie().takeIf { it.contains("MUSIC_A=") }?.let { raw ->
                raw.split(";").forEach { part ->
                    val kv = part.trim().split("=", limit = 2)
                    if (kv.size == 2 && kv[0] == "MUSIC_A" && kv[1].isNotBlank()) {
                        cookieObj["MUSIC_A"] = kv[1]
                    }
                }
            }
            if (cookieObj["MUSIC_A"]?.isNotBlank() == true) return

            try {
                val data = JsonObject().apply {
                    addProperty(
                        "username",
                        "${(Math.random() * 900000).toInt()}@anonymous.netease.com"
                    )
                    addProperty("password", NetEaseCrypto.randomHex(16))
                    addProperty("rememberLogin", "false")
                    addProperty("csrf_token", "")
                }
                val encrypted = NetEaseCrypto.weapi(data.toString())
                val form = FormBody.Builder().apply {
                    encrypted.forEach { (k, v) -> add(k, v) }
                }.build()
                val request = Request.Builder()
                    .url("${NetEaseEndpoints.DOMAIN}/weapi/register/anonimous")
                    .header("Referer", NetEaseEndpoints.DOMAIN)
                    .header(
                        "User-Agent",
                        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36 Edg/124.0.0.0"
                    )
                    .header("Cookie", "os=pc; appver=3.1.17.204416")
                    .post(form)
                    .build()
                val resp = CALL_CLIENT.newCall(request).execute()
                val musicA = resp.headers("Set-Cookie")
                    .firstOrNull { it.startsWith("MUSIC_A=") }
                    ?.substringAfter("MUSIC_A=")?.substringBefore(";")
                resp.body?.close()
                if (!musicA.isNullOrBlank()) {
                    cookieManager.saveCookies(listOf("MUSIC_A=$musicA"))
                    cookieObj["MUSIC_A"] = musicA
                    Log.i(TAG, "获取匿名 MUSIC_A 成功")
                }
            } catch (e: Exception) {
                Log.w(TAG, "获取匿名 token 失败", e)
            }
        }
    }

    /**
     * 构造网易接口请求（neteasePath 支持 {uid}/{id} 占位符）
     */
    private fun buildCall(endpoint: NetEaseEndpoint, params: NetEaseParams): Request {
        val cookieObj = buildCookieObject()
        ensureAnonymousToken(cookieObj)
        val csrfToken = cookieObj["__csrf"] ?: ""

        // 解析路径占位符（{uid}/{id}）
        val neteasePath = endpoint.neteasePath
            .replace("{uid}", params.str("uid"))
            .replace("{id}", params.str("id"))

        val data = endpoint.buildParams(params)
        if (data.get("e_r") == null) data.addProperty("e_r", false)

        val requestBuilder = Request.Builder()

        when (endpoint.crypto) {
            NetEaseCryptoType.WEAPI -> {
                data.addProperty("csrf_token", csrfToken)
                val encrypted = NetEaseCrypto.weapi(gson.toJson(data))
                val form = FormBody.Builder().apply {
                    encrypted.forEach { (k, v) -> add(k, v) }
                }.build()
                val url = "${NetEaseEndpoints.DOMAIN}/weapi/${neteasePath.removePrefix("/api/")}"
                requestBuilder.url(url)
                    .header("Referer", NetEaseEndpoints.DOMAIN)
                    .header(
                        "User-Agent",
                        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36 Edg/124.0.0.0"
                    )
                    .post(form)
                    .header(
                        "Cookie",
                        cookieObj.entries.joinToString("; ") { (k, v) ->
                            java.net.URLEncoder.encode(k, "UTF-8") + "=" +
                                java.net.URLEncoder.encode(v, "UTF-8")
                        }
                    )
            }

            NetEaseCryptoType.EAPI -> {
                val requestId =
                    "${System.currentTimeMillis()}_${"%04d".format(java.util.Random().nextInt(10000))}"
                val header = JsonObject().apply {
                    addProperty(
                        "osver",
                        cookieObj["osver"] ?: "Microsoft-Windows-10-Professional-build-19045-64bit"
                    )
                    addProperty("deviceId", cookieObj["deviceId"] ?: NetEaseCrypto.randomHex(32))
                    addProperty("os", cookieObj["os"] ?: "pc")
                    addProperty("appver", cookieObj["appver"] ?: "3.1.17.204416")
                    addProperty("versioncode", "140")
                    addProperty("mobilename", "")
                    addProperty("buildver", (System.currentTimeMillis() / 1000).toString())
                    addProperty("resolution", "1920x1080")
                    addProperty("__csrf", csrfToken)
                    addProperty("channel", "netease")
                    addProperty("requestId", requestId)
                    cookieObj["MUSIC_U"]?.takeIf { it.isNotBlank() }?.let { addProperty("MUSIC_U", it) }
                }
                data.add("header", header)
                val encrypted = NetEaseCrypto.eapi(neteasePath, gson.toJson(data))
                val form = FormBody.Builder().apply {
                    encrypted.forEach { (k, v) -> add(k, v) }
                }.build()
                val url = "${NetEaseEndpoints.API_DOMAIN}/eapi/${neteasePath.removePrefix("/api/")}"
                val cookieEntries = mutableListOf<String>()
                cookieEntries.add("osver=${header.get("osver").asString}")
                cookieEntries.add("deviceId=${header.get("deviceId").asString}")
                cookieEntries.add("os=${header.get("os").asString}")
                cookieEntries.add("appver=${header.get("appver").asString}")
                cookieEntries.add("versioncode=140")
                cookieEntries.add("buildver=${header.get("buildver").asString}")
                cookieEntries.add("resolution=1920x1080")
                cookieEntries.add("__csrf=$csrfToken")
                cookieEntries.add("channel=netease")
                cookieEntries.add("requestId=$requestId")
                cookieObj["MUSIC_U"]?.takeIf { it.isNotBlank() }?.let { cookieEntries.add("MUSIC_U=$it") }
                cookieObj["MUSIC_A"]?.takeIf { it.isNotBlank() }?.let { cookieEntries.add("MUSIC_A=$it") }
                requestBuilder.url(url)
                    .header("User-Agent", "NeteaseMusic 9.0.90/5038 (iPhone; iOS 16.2; zh_CN)")
                    .post(form)
                    .header("Cookie", cookieEntries.joinToString("; "))
            }
        }

        return requestBuilder.build()
    }

    /**
     * 构造请求 Cookie（与桌面版 fork 的 processCookieObject 一致）
     */
    private fun buildCookieObject(): MutableMap<String, String> {
        val cookieObj = mutableMapOf<String, String>()
        cookieManager.getCookie().takeIf { it.isNotBlank() }?.let { raw ->
            raw.split(";").forEach { part ->
                val kv = part.trim().split("=", limit = 2)
                if (kv.size == 2) cookieObj[kv[0]] = kv[1]
            }
        }

        val nuid = cookieObj["_ntes_nuid"] ?: NetEaseCrypto.randomHex(32)
        cookieObj["__remember_me"] = "true"
        cookieObj["ntes_kaola_ad"] = "1"
        cookieObj["_ntes_nuid"] = nuid
        cookieObj["_ntes_nnid"] = cookieObj["_ntes_nnid"] ?: "$nuid,${System.currentTimeMillis()}"
        cookieObj["WEVNSM"] = cookieObj["WEVNSM"] ?: "1.0.0"
        cookieObj["osver"] =
            cookieObj["osver"] ?: "Microsoft-Windows-10-Professional-build-19045-64bit"
        cookieObj["deviceId"] = cookieObj["deviceId"] ?: NetEaseCrypto.randomHex(32)
        cookieObj["os"] = cookieObj["os"] ?: "pc"
        cookieObj["channel"] = cookieObj["channel"] ?: "netease"
        cookieObj["appver"] = cookieObj["appver"] ?: "3.1.17.204416"
        if (cookieObj["MUSIC_U"].isNullOrBlank()) {
            cookieObj["MUSIC_A"] = cookieObj["MUSIC_A"] ?: ""
        }
        return cookieObj
    }

    /**
     * 解析网易响应体
     */
    private fun parseBody(resp: Response): JsonObject? {
        val bodyStr = resp.body?.string() ?: return null
        if (!bodyStr.trimStart().startsWith("{") && !bodyStr.trimStart().startsWith("[")) {
            Log.w(TAG, "非JSON响应 http=${resp.code} body片段=${bodyStr.take(200)}")
        }
        return try {
            val element = JsonParser.parseString(bodyStr)
            if (element.isJsonObject) element.asJsonObject else null
        } catch (_: Exception) {
            null
        }
    }

    /**
     * 完成响应：保存 Cookie + 重塑响应体
     */
    private fun finishWithBody(
        request: Request,
        resp: Response,
        reshape: (JsonObject) -> JsonObject
    ): Response {
        // 保存响应 Cookie
        val setCookies = resp.headers("Set-Cookie")
        if (setCookies.isNotEmpty()) {
            cookieManager.saveCookies(setCookies.map { it.substringBefore(";") })
        }

        val bodyObj = parseBody(resp)
            ?: return errorResponse(request, resp.code, "响应解析失败")

        val code = bodyObj.get("code")?.takeIf { !it.isJsonNull }?.asInt ?: resp.code
        if (code != 200 && !ALLOWED_CODES.contains(code)) {
            Log.w(TAG, "NetEase error code=$code body=${bodyObj}")
        }

        val reshaped = reshape(bodyObj)
        Log.d(TAG, "resp body $request ${reshaped.toString().take(400)}")
        // 应用模型统一为 ApiResponse<T>{code, data: T}，把原始响应体包进 data
        // （与桌面版 fork 的 login_status 等模块返回 {code, data:{...}} 的行为一致）
        val wrapped = JsonObject().apply {
            addProperty("code", code)
            add("data", reshaped)
        }
        return jsonResponse(request, wrapped.toString())
    }

    private fun jsonResponse(request: Request, body: String): Response = Response.Builder()
        .request(request)
        .protocol(okhttp3.Protocol.HTTP_1_1)
        .code(200)
        .message("OK")
        .body(body.toResponseBody(JSON))
        .build()

    private fun errorResponse(request: Request, code: Int, message: String): Response {
        val body = JsonObject().apply {
            addProperty("code", code)
            addProperty("message", message)
            addProperty("msg", message)
        }
        return Response.Builder()
            .request(request)
            .protocol(okhttp3.Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(body.toString().toResponseBody(JSON))
            .build()
    }
}
