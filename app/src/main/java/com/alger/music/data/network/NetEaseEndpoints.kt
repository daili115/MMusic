package com.alger.music.data.network

import com.google.gson.JsonArray
import com.google.gson.JsonNull
import com.google.gson.JsonObject

/**
 * 网易云 API 端点注册表
 *
 * 将应用的接口路径映射为网易云官方接口调用（与 Windows 桌面版内置的
 * netease-cloud-music-api 本地服务行为一致），并按应用数据模型重塑响应。
 */
enum class NetEaseCryptoType { WEAPI, EAPI }

class NetEaseEndpoint(
    val path: String,
    val neteasePath: String,
    val crypto: NetEaseCryptoType,
    val buildParams: (NetEaseParams) -> JsonObject,
    val reshape: (JsonObject) -> JsonObject = { it }
)

class NetEaseParams(private val raw: Map<String, String>) {

    fun str(key: String, default: String = ""): String = raw[key] ?: default

    fun long(key: String, default: Long = 0): Long = raw[key]?.toLongOrNull() ?: default

    fun int(key: String, default: Int = 0): Int = raw[key]?.toIntOrNull() ?: default

    fun bool(key: String, default: Boolean = false): Boolean =
        raw[key]?.let { it == "true" || it == "1" } ?: default
}

object NetEaseEndpoints {

    // 网易云官方域名
    const val DOMAIN = "https://music.163.com"
    const val API_DOMAIN = "https://interface.music.163.com"

    // 桌面版 fork 的 checkToken（收藏歌单需要）
    private const val CHECK_TOKEN =
        "9ca17ae2e6ffcda170e2e6ee8af14fbabdb988f225b3868eb2c15a879b9a83d274a790ac8ff54a97b889d5d42af0feaec3b92af58cff99c470a7eafd88f75e839a9ea7c14e909da883e83fb692a3abdb6b92adee9e"

    private val endpoints = mutableListOf<NetEaseEndpoint>()

    private fun register(endpoint: NetEaseEndpoint) {
        endpoints.add(endpoint)
    }

    private fun obj(vararg pairs: Pair<String, Any?>): JsonObject {
        val o = JsonObject()
        pairs.forEach { (k, v) ->
            when (v) {
                null -> o.add(k, JsonNull.INSTANCE)
                is String -> o.addProperty(k, v)
                is Number -> o.addProperty(k, v)
                is Boolean -> o.addProperty(k, v)
                is com.google.gson.JsonElement -> o.add(k, v)
            }
        }
        return o
    }

    private fun array(vararg items: String): JsonArray {
        val a = JsonArray()
        items.forEach { a.add(it) }
        return a
    }

    /** 音质等级 -> 码率（与网易云 player/url 接口约定一致） */
    private fun brForLevel(level: String): Int = when (level) {
        "standard" -> 128000
        "higher" -> 192000
        "exhigh" -> 320000
        "lossless" -> 999000
        "hires" -> 999000
        "jyeffect", "sky", "jymaster" -> 999000
        else -> 320000
    }

    /** 把 data 数组中的第一个元素作为内层负载返回（拦截器会整体再包一层 data，应用模型期望 data={url,...}） */
    private fun promoteFirstData(body: JsonObject): JsonObject {
        val data = body.get("data")
        if (data != null && data.isJsonArray && data.asJsonArray.size() > 0) {
            val first = data.asJsonArray[0]
            if (first.isJsonObject) {
                val inner = first.asJsonObject
                if (!inner.has("code")) inner.addProperty("code", body.get("code")?.asInt ?: 200)
                return inner
            }
        }
        if (!body.has("code")) body.addProperty("code", 200)
        return body
    }

    /**
     * 登录响应包装：把 raw body 提升到 data 内，符合 ApiResponse<LoginData>
     */
    internal fun wrapLoginBody(body: JsonObject): JsonObject {
        // 拦截器会把本结果整体包进 data，这里返回内层负载
        return obj(
            "code" to (body.get("code")?.asInt ?: 200),
            "profile" to body.get("profile"),
            "account" to body.get("account"),
            "bindings" to body.get("bindings")
        )
    }

    fun find(path: String): NetEaseEndpoint? = endpoints.firstOrNull { it.path == path }

    fun all(): List<NetEaseEndpoint> = endpoints

    init {

        // ==================== 音乐相关 ====================

        // 桌面版 fork 的 /song/url 走 weapi /api/song/enhance/player/url（eapi 通道匿名请求会被风控 -460）
        register(NetEaseEndpoint(
            "song/url", "/api/song/enhance/player/url", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "ids" to array(p.str("id")).toString(),
                // 按应用侧传入的 level 选择码率，避免一律请求最高码率触发试听限制
                "br" to p.int("br", brForLevel(p.str("level", "exhigh")))
            ) },
            ::promoteFirstData
        ))

        register(NetEaseEndpoint(
            "song/url/v1", "/api/song/enhance/player/url/v1", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "ids" to array(p.str("id")).toString(),
                "level" to p.str("level", "exhigh"),
                "encodeType" to "flac"
            ) },
            ::promoteFirstData
        ))

        // 后备解析接口，与 song/url 行为一致
        register(NetEaseEndpoint(
            "music", "/api/song/enhance/player/url", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "ids" to array(p.str("id")).toString(),
                "br" to p.int("br", 999000)
            ) },
            ::promoteFirstData
        ))

        register(NetEaseEndpoint(
            "song/detail", "/api/v3/song/detail", NetEaseCryptoType.WEAPI,
            { p ->
                val ids = p.str("ids").split(",").filter { it.isNotBlank() }
                val c = "[" + ids.joinToString(",") { "{\"id\":$it}" } + "]"
                obj("c" to c)
            }
        ))

        register(NetEaseEndpoint(
            "lyric", "/api/song/lyric", NetEaseCryptoType.EAPI,
            { p -> obj(
                "id" to p.long("id"),
                "tv" to -1, "lv" to -1, "rv" to -1, "kv" to -1, "_nmclfl" to 1
            ) }
        ))

        register(NetEaseEndpoint(
            "lyric/new", "/api/song/lyric/v1", NetEaseCryptoType.EAPI,
            { p -> obj(
                "id" to p.long("id"),
                "cp" to false, "tv" to 0, "lv" to 0, "rv" to 0,
                "kv" to 0, "yv" to 0, "ytv" to 0, "yrv" to 0
            ) }
        ))

        register(NetEaseEndpoint(
            "song/music/detail", "/api/song/music/detail/get", NetEaseCryptoType.EAPI,
            { p -> obj("songId" to p.long("id")) },
            ::promoteFirstData
        ))

        register(NetEaseEndpoint(
            "like", "/api/radio/like", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "alg" to "itembased",
                "trackId" to p.long("id"),
                "like" to p.bool("like", true),
                "time" to "3"
            ) }
        ))

        register(NetEaseEndpoint(
            "likelist", "/api/song/like/get", NetEaseCryptoType.EAPI,
            { p -> obj("uid" to p.str("uid")) }
        ))

        register(NetEaseEndpoint(
            "song/download/url/v1", "/api/song/enhance/download/url/v1", NetEaseCryptoType.EAPI,
            { p -> obj(
                "id" to p.long("id"),
                "immerseType" to "c51",
                "level" to p.str("level", "exhigh")
            ) },
            ::promoteFirstData
        ))

        register(NetEaseEndpoint(
            "song/download/url", "/api/song/enhance/download/url", NetEaseCryptoType.EAPI,
            { p -> obj("id" to p.long("id"), "br" to p.int("br", 999000)) },
            ::promoteFirstData
        ))

        register(NetEaseEndpoint(
            "fm_trash", "/api/radio/trash/add", NetEaseCryptoType.WEAPI,
            { p -> obj("songId" to p.long("id"), "alg" to "RT", "time" to 25) }
        ))

        register(NetEaseEndpoint(
            "recommend/songs/dislike", "/api/v2/discovery/recommend/dislike", NetEaseCryptoType.WEAPI,
            { p -> obj("resId" to p.long("id"), "resType" to 4, "sceneType" to 1) }
        ))

        register(NetEaseEndpoint(
            "check/music", "/api/song/enhance/player/url", NetEaseCryptoType.EAPI,
            { p -> obj("ids" to array(p.str("id")).toString(), "br" to 999000) },
            { body ->
                var playable = false
                try {
                    val data = body.getAsJsonArray("data")
                    if (body.get("code")?.asInt == 200 && data != null && data.size() > 0) {
                        playable = data[0].asJsonObject.get("code")?.asInt == 200
                    }
                } catch (_: Exception) {
                }
                obj("code" to 200, "success" to playable, "message" to if (playable) "ok" else "亲爱的,暂无版权")
            }
        ))

        // ==================== 登录相关 ====================

        register(NetEaseEndpoint(
            "login/qr/key", "/api/login/qrcode/unikey", NetEaseCryptoType.EAPI,
            { _ -> obj("type" to 3) },
            { body ->
                // 官方返回 {"code":200,"unikey":...}，应用模型 QrKeyData={unikey}
                obj("unikey" to (body.get("unikey") ?: JsonNull.INSTANCE))
            }
        ))

        // 真实二维码创建（桌面版 fork 此接口返回占位图片，这里直连官方接口返回可用二维码）
        // 注意：eapi 通道无此接口（404 接口未找到），必须走 weapi
        register(NetEaseEndpoint(
            "login/qr/create", "/api/login/qrcode/create", NetEaseCryptoType.WEAPI,
            { p -> obj("key" to p.str("key"), "qrimg" to p.bool("qrimg", true)) },
            { body ->
                // weapi 返回 {"code":200,"data":{"qrimg":...}}
                val data = if (body.get("data")?.isJsonObject == true) body.getAsJsonObject("data") else body
                obj(
                    "qrimg" to (data.get("qrimg") ?: JsonNull.INSTANCE),
                    "qrurl" to (data.get("qrurl") ?: JsonNull.INSTANCE)
                )
            }
        ))

        register(NetEaseEndpoint(
            "login/qr/check", "/api/login/qrcode/client/login", NetEaseCryptoType.EAPI,
            { p -> obj("key" to p.str("key"), "type" to 3) },
            { body ->
                if (!body.has("code")) body.addProperty("code", 800)
                body
            }
        ))

        register(NetEaseEndpoint(
            "login/cellphone", "/api/w/login/cellphone", NetEaseCryptoType.WEAPI,
            { p ->
                val captcha = p.str("captcha")
                obj(
                    "type" to "1",
                    "https" to "true",
                    "phone" to p.str("phone"),
                    "countrycode" to p.str("countrycode", "86"),
                    "remember" to "true",
                    "captcha" to captcha,
                    "password" to if (captcha.isNotBlank()) "" else NetEaseCrypto.md5Hex(p.str("password"))
                )
            },
            ::wrapLoginBody
        ))

        // 验证码登录（与手机密码登录同端点）
        register(NetEaseEndpoint(
            "login/captcha", "/api/w/login/cellphone", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "type" to "1",
                "https" to "true",
                "phone" to p.str("phone"),
                "countrycode" to p.str("countrycode", "86"),
                "captcha" to p.str("captcha"),
                "remember" to "true"
            ) },
            ::wrapLoginBody
        ))

        register(NetEaseEndpoint(
            "captcha/sent", "/api/sms/captcha/sent", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "ctcode" to p.str("ctcode", "86"),
                "cellphone" to p.str("phone"),
                "secrete" to "music_middleuser_pclogin"
            ) }
        ))

        register(NetEaseEndpoint(
            "logout", "/api/logout", NetEaseCryptoType.EAPI,
            { _ -> obj() }
        ))

        register(NetEaseEndpoint(
            "login/status", "/api/w/nuser/account/get", NetEaseCryptoType.WEAPI,
            { _ -> obj() },
            { body ->
                val account = body.get("account")
                val profile = body.get("profile")
                if (account != null || profile != null) {
                    // 拦截器会把本结果整体包进 data，这里返回内层负载
                    obj(
                        "code" to 200,
                        "account" to account,
                        "profile" to profile
                    )
                } else {
                    body
                }
            }
        ))

        // ==================== 搜索相关 ====================

        register(NetEaseEndpoint(
            "search", "/api/cloudsearch/pc", NetEaseCryptoType.EAPI,
            { p -> obj(
                "s" to p.str("keywords"),
                "type" to p.int("type", 1),
                "limit" to p.int("limit", 30),
                "offset" to p.int("offset", 0),
                "total" to true
            ) },
            { body ->
                // cloudsearch 已返回新格式（ar/al/dt），al.picUrl 直接可用；
                // 旧 /api/search/get 的 album 不含 picUrl，导致搜索结果与播放页封面缺失
                body
            }
        ))

        // 统一走 web 建议（返回 songs/albums/artists/playlists/order，符合应用模型）
        register(NetEaseEndpoint(
            "search/suggest", "/api/search/suggest/web", NetEaseCryptoType.WEAPI,
            { p -> obj("s" to p.str("keywords")) }
        ))

        register(NetEaseEndpoint(
            "search/hot/detail", "/api/hotsearchlist/get", NetEaseCryptoType.WEAPI,
            { _ -> obj() }
        ))

        register(NetEaseEndpoint(
            "search/default", "/api/search/defaultkeyword/get", NetEaseCryptoType.EAPI,
            { _ -> obj() }
        ))

        // ==================== 首页相关 ====================

        register(NetEaseEndpoint(
            "banner", "/api/v2/banner/get", NetEaseCryptoType.EAPI,
            { p -> obj("clientType" to when (p.int("type", 0)) {
                1 -> "android"; 2 -> "iphone"; 3 -> "ipad"; else -> "pc"
            }) },
            { body ->
                if (!body.has("code")) body.addProperty("code", 200)
                body
            }
        ))

        register(NetEaseEndpoint(
            "recommend/songs", "/api/v3/discovery/recommend/songs", NetEaseCryptoType.WEAPI,
            { p -> obj("limit" to p.int("limit", 20)) },
            { body ->
                val data = body.get("data")
                val songs = when {
                    data != null && data.isJsonObject && data.asJsonObject.get("dailySongs")?.isJsonArray == true ->
                        data.asJsonObject.get("dailySongs").asJsonArray
                    data != null && data.isJsonArray -> data.asJsonArray
                    else -> null
                }
                // 应用模型 RecommendSongsData={data: List}，拦截器会把本结果整体包进 data
                obj("data" to (songs ?: JsonNull.INSTANCE))
            }
        ))

        // 推荐歌单（匿名可用，桌面版首页同源）
        register(NetEaseEndpoint(
            "personalized", "/api/personalized/playlist", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "limit" to p.int("limit", 30),
                "total" to true,
                "n" to 1000
            ) }
        ))

        register(NetEaseEndpoint(
            "recommend/resource", "/api/v1/discovery/recommend/resource", NetEaseCryptoType.WEAPI,
            { _ -> obj() }
        ))

        register(NetEaseEndpoint(
            "personal_fm", "/api/v1/radio/get", NetEaseCryptoType.WEAPI,
            { _ -> obj() }
        ))

        register(NetEaseEndpoint(
            "personalized/privatecontent", "/api/personalized/privatecontent", NetEaseCryptoType.WEAPI,
            { _ -> obj() },
            { body ->
                val data = body.get("data")
                if (!body.has("result") && data != null && data.isJsonObject && data.asJsonObject.has("result")) {
                    body.add("result", data.asJsonObject.get("result"))
                }
                if (!body.has("code")) body.addProperty("code", 200)
                body
            }
        ))

        register(NetEaseEndpoint(
            "personalized/mv", "/api/personalized/mv", NetEaseCryptoType.WEAPI,
            { _ -> obj() }
        ))

        register(NetEaseEndpoint(
            "personalized/djprogram", "/api/personalized/djprogram", NetEaseCryptoType.WEAPI,
            { _ -> obj() }
        ))

        register(NetEaseEndpoint(
            "top/album", "/api/discovery/new/albums/area", NetEaseCryptoType.WEAPI,
            { p ->
                val now = java.time.LocalDate.now()
                obj(
                    "area" to p.str("area", "ALL"),
                    "limit" to p.int("limit", 30),
                    "offset" to p.int("offset", 0),
                    "type" to p.str("type", "new"),
                    "year" to now.year.toString(),
                    "month" to now.monthValue.toString(),
                    "total" to false,
                    "rcmd" to true
                )
            }
        ))

        register(NetEaseEndpoint(
            "album/newest", "/api/discovery/newAlbum", NetEaseCryptoType.WEAPI,
            { _ -> obj() }
        ))

        // ==================== 用户相关 ====================

        register(NetEaseEndpoint(
            "user/detail", "/api/v1/user/detail/{uid}", NetEaseCryptoType.WEAPI,
            { _ -> obj() }
        ))

        register(NetEaseEndpoint(
            "user/follows", "/api/user/getfollows/{uid}", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "offset" to p.int("offset", 0),
                "limit" to p.int("limit", 30),
                "order" to true
            ) }
        ))

        register(NetEaseEndpoint(
            "user/followeds", "/api/user/getfolloweds/{uid}", NetEaseCryptoType.EAPI,
            { p -> obj(
                "userId" to p.long("uid"),
                "time" to "0",
                "limit" to p.int("limit", 30),
                "offset" to p.int("offset", 0),
                "getcounts" to "true"
            ) }
        ))

        register(NetEaseEndpoint(
            "user/playlist", "/api/user/playlist", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "uid" to p.long("uid"),
                "limit" to p.int("limit", 30),
                "offset" to p.int("offset", 0),
                "includeVideo" to true
            ) }
        ))

        // ==================== 歌单相关 ====================

        register(NetEaseEndpoint(
            "playlist/detail", "/api/v6/playlist/detail", NetEaseCryptoType.EAPI,
            { p -> obj("id" to p.long("id"), "n" to 100000, "s" to 8) }
        ))

        // 歌单全部歌曲（复合接口：拦截器先取 trackIds 再取歌曲详情）
        register(NetEaseEndpoint(
            "playlist/track/all", "/api/v6/playlist/detail", NetEaseCryptoType.EAPI,
            { p -> obj("id" to p.long("id"), "n" to 100000, "s" to 8) }
        ))

        register(NetEaseEndpoint(
            "playlist/catlist", "/api/playlist/catalogue", NetEaseCryptoType.EAPI,
            { _ -> obj() },
            { body ->
                // categories 是 Map<String, List>，应用模型为 Map<String, String>，替换为空对象避免解析失败
                if (body.has("categories")) body.add("categories", JsonObject())
                if (!body.has("code")) body.addProperty("code", 200)
                body
            }
        ))

        register(NetEaseEndpoint(
            "toplist", "/api/toplist", NetEaseCryptoType.EAPI,
            { _ -> obj() }
        ))

        register(NetEaseEndpoint(
            "playlist/create", "/api/playlist/create", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "name" to p.str("name"),
                "privacy" to p.int("privacy", 0).toString(),
                "type" to "NORMAL"
            ) }
        ))

        register(NetEaseEndpoint(
            "playlist/tracks", "/api/playlist/manipulate/tracks", NetEaseCryptoType.EAPI,
            { p ->
                val tracks = p.str("tracks").split(",").filter { it.isNotBlank() }
                obj(
                    "op" to p.str("op"),
                    "pid" to p.long("pid"),
                    "trackIds" to array(*tracks.toTypedArray()).toString(),
                    "imme" to "true"
                )
            }
        ))

        register(NetEaseEndpoint(
            "playlist/subscribe", "/api/playlist/subscribe", NetEaseCryptoType.EAPI,
            { p -> obj(
                "checkToken" to CHECK_TOKEN,
                "id" to p.long("id")
            ) }
        ))

        register(NetEaseEndpoint(
            "playlist/unsubscribe", "/api/playlist/unsubscribe", NetEaseCryptoType.EAPI,
            { p -> obj("id" to p.long("id")) }
        ))

        register(NetEaseEndpoint(
            "playlist/delete", "/api/playlist/remove", NetEaseCryptoType.WEAPI,
            { p -> obj("ids" to array(p.str("id")).toString()) }
        ))

        register(NetEaseEndpoint(
            "playlist/update", "/api/batch", NetEaseCryptoType.EAPI,
            { p ->
                val id = p.long("id")
                val name = p.str("name").replace("\"", "\\\"")
                val desc = p.str("desc").replace("\"", "\\\"")
                val tags = p.str("tags").replace("\"", "\\\"")
                obj(
                    "/api/playlist/desc/update" to "{\"id\":$id,\"desc\":\"$desc\"}",
                    "/api/playlist/tags/update" to "{\"id\":$id,\"tags\":\"$tags\"}",
                    "/api/playlist/update/name" to "{\"id\":$id,\"name\":\"$name\"}"
                )
            }
        ))

        register(NetEaseEndpoint(
            "top/playlist/highquality", "/api/playlist/highquality/list", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "cat" to p.str("cat", "全部"),
                "limit" to p.int("limit", 50),
                "lasttime" to p.long("before", 0),
                "total" to true
            ) }
        ))

        register(NetEaseEndpoint(
            "top/playlist", "/api/playlist/list", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "cat" to p.str("cat", "全部"),
                "order" to p.str("order", "hot"),
                "limit" to p.int("limit", 50),
                "offset" to p.int("offset", 0),
                "total" to true
            ) }
        ))

        // ==================== 歌手相关 ====================

        // 歌手详情：走完整的 artist 接口，返回 artist + hotSongs（含简介所需资料）。
        // 旧实现用的 /api/artist/head/info/get 只返回头部资料，导致页面没有热门歌曲与简介。
        register(NetEaseEndpoint(
            "artist/detail", "/api/v1/artist/{id}", NetEaseCryptoType.WEAPI,
            { p -> obj("id" to p.long("id")) }
        ))

        // 兜底：仅歌手头部资料（返回体中的 data.artist），用于主接口失败时补全名称/封面等
        register(NetEaseEndpoint(
            "artist/head", "/api/artist/head/info/get", NetEaseCryptoType.EAPI,
            { p -> obj("id" to p.long("id")) },
            { body ->
                val data = body.get("data")
                if (data != null && data.isJsonObject) data.asJsonObject else body
            }
        ))

        register(NetEaseEndpoint(
            "artist/sub", "/api/artist/sub", NetEaseCryptoType.WEAPI,
            { p -> obj("artistId" to p.long("id"), "t" to p.int("t", 1)) }
        ))

        register(NetEaseEndpoint(
            "artist/unsub", "/api/artist/unsub", NetEaseCryptoType.WEAPI,
            { p -> obj("artistId" to p.long("id")) }
        ))

        register(NetEaseEndpoint(
            "artist/songs", "/api/v1/artist/songs", NetEaseCryptoType.EAPI,
            { p -> obj(
                "id" to p.long("id"),
                "private_cloud" to "true",
                "work_type" to 1,
                "order" to p.str("order", "hot"),
                "offset" to p.int("offset", 0),
                "limit" to p.int("limit", 50)
            ) }
        ))

        register(NetEaseEndpoint(
            "top/artists", "/api/artist/top", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "limit" to p.int("limit", 30),
                "offset" to p.int("offset", 0),
                "total" to true
            ) }
        ))

        register(NetEaseEndpoint(
            "artist/album", "/api/artist/albums/{id}", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "limit" to p.int("limit", 30),
                "offset" to p.int("offset", 0),
                "total" to true
            ) }
        ))

        register(NetEaseEndpoint(
            "artist/mv", "/api/artist/mvs", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "artistId" to p.long("id"),
                "limit" to p.int("limit", 20),
                "offset" to p.int("offset", 0),
                "total" to true
            ) }
        ))

        register(NetEaseEndpoint(
            "artist/desc", "/api/artist/introduction", NetEaseCryptoType.WEAPI,
            { p -> obj("id" to p.long("id")) }
        ))

        // ==================== 专辑相关 ====================

        register(NetEaseEndpoint(
            "album", "/api/v1/album/{id}", NetEaseCryptoType.WEAPI,
            { _ -> obj() },
            { body ->
                // 官方返回的歌曲列表可能嵌在 album.songs 内，
                // 统一提升到顶层 songs，避免专辑详情页出现"暂无音乐"
                val topSongs = body.get("songs")
                if (topSongs == null || topSongs.isJsonNull || !topSongs.isJsonArray || topSongs.asJsonArray.size() == 0) {
                    val album = body.get("album")
                    if (album != null && album.isJsonObject) {
                        val albumSongs = album.asJsonObject.get("songs")
                        if (albumSongs != null && albumSongs.isJsonArray && albumSongs.asJsonArray.size() > 0) {
                            body.add("songs", albumSongs)
                        }
                    }
                }
                if (!body.has("code")) body.addProperty("code", 200)
                body
            }
        ))

        register(NetEaseEndpoint(
            "album/new", "/api/album/new", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "limit" to p.int("limit", 30),
                "offset" to p.int("offset", 0),
                "total" to true,
                "area" to p.str("area", "ALL")
            ) }
        ))

        register(NetEaseEndpoint(
            "album/sub", "/api/album/sub", NetEaseCryptoType.WEAPI,
            { p -> obj("id" to p.long("id")) }
        ))

        register(NetEaseEndpoint(
            "album/unsub", "/api/album/unsub", NetEaseCryptoType.WEAPI,
            { p -> obj("id" to p.long("id")) }
        ))

        register(NetEaseEndpoint(
            "digitalAlbum/detail", "/api/vipmall/albumproduct/detail", NetEaseCryptoType.WEAPI,
            { p -> obj("id" to p.long("id")) },
            { body ->
                val data = body.get("data")
                if (!body.has("data") && body.has("products")) {
                    val products = body.get("products")
                    body.remove("products")
                    body.add("data", obj("products" to products))
                } else if (data != null && data.isJsonObject && data.asJsonObject.has("product")) {
                    val products = JsonArray()
                    products.add(data.asJsonObject.get("product"))
                    data.asJsonObject.add("products", products)
                }
                if (!body.has("code")) body.addProperty("code", 200)
                body
            }
        ))

        // ==================== 播客相关 ====================

        register(NetEaseEndpoint(
            "dj/recommend", "/api/djradio/recommend/v1", NetEaseCryptoType.WEAPI,
            { p -> obj("cateId" to p.str("cateId"), "limit" to p.int("limit", 30), "offset" to p.int("offset", 0)) },
            { body ->
                if (!body.has("djRadios")) {
                    val data = body.get("data")
                    if (data != null && data.isJsonObject && data.asJsonObject.has("djRadios")) {
                        body.add("djRadios", data.asJsonObject.get("djRadios"))
                    }
                }
                if (!body.has("code")) body.addProperty("code", 200)
                body
            }
        ))

        register(NetEaseEndpoint(
            "dj/detail", "/api/djradio/v2/get", NetEaseCryptoType.WEAPI,
            { p -> obj("id" to p.long("rid")) }
        ))

        register(NetEaseEndpoint(
            "dj/program", "/api/dj/program/byradio", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "radioId" to p.long("rid"),
                "limit" to p.int("limit", 30),
                "offset" to p.int("offset", 0),
                "asc" to p.bool("asc", false)
            ) }
        ))

        // ==================== MV相关 ====================

        register(NetEaseEndpoint(
            "mv/detail", "/api/v1/mv/detail", NetEaseCryptoType.WEAPI,
            { p -> obj("id" to p.long("mvid")) }
        ))

        register(NetEaseEndpoint(
            "mv/url", "/api/song/enhance/play/mv/url", NetEaseCryptoType.WEAPI,
            { p -> obj("id" to p.long("id"), "r" to p.int("r", 1080)) }
        ))

        // ==================== 心动模式 ====================

        register(NetEaseEndpoint(
            "playmode/intelligence/list", "/api/playmode/intelligence/list", NetEaseCryptoType.EAPI,
            { p -> obj(
                "songId" to p.long("id"),
                "type" to "fromPlayOne",
                "playlistId" to p.long("pid"),
                "startMusicId" to p.str("sid", p.str("id")),
                "count" to 1
            ) }
        ))

        // ==================== 历史日推 ====================

        register(NetEaseEndpoint(
            "history/recommend/songs", "/api/discovery/recommend/songs/history/recent", NetEaseCryptoType.WEAPI,
            { _ -> obj() },
            { body ->
                val data = body.get("data")
                val dates = if (data != null && data.isJsonObject && data.asJsonObject.has("dates")) {
                    data.asJsonObject.get("dates")
                } else data
                // 拦截器会把本结果整体包进 data，这里返回内层负载
                obj("data" to (dates ?: JsonNull.INSTANCE))
            }
        ))

        register(NetEaseEndpoint(
            "history/recommend/songs/detail", "/api/discovery/recommend/songs/history/detail", NetEaseCryptoType.WEAPI,
            { p -> obj("date" to p.str("date")) },
            { body ->
                val data = body.get("data")
                val songs = if (data != null && data.isJsonObject) {
                    data.asJsonObject.get("songs")
                } else null
                // 拦截器会把本结果整体包进 data，这里返回内层负载
                obj("data" to (songs ?: JsonNull.INSTANCE))
            }
        ))

        // ==================== 评论相关 ====================

        register(NetEaseEndpoint(
            "comment/music", "/api/v1/resource/comments/R_SO_4_{id}", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "rid" to p.long("id"),
                "limit" to p.int("limit", 20),
                "offset" to p.int("offset", 0),
                "beforeTime" to 0
            ) }
        ))

        register(NetEaseEndpoint(
            "comment/hot", "/api/v1/resource/hotcomments/R_SO_4_{id}", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "rid" to p.long("id"),
                "limit" to p.int("limit", 20),
                "offset" to p.int("offset", 0),
                "beforeTime" to 0
            ) }
        ))

        register(NetEaseEndpoint(
            "comment/like", "/api/v1/comment/like", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "threadId" to "R_SO_4_${p.long("id")}",
                "commentId" to p.long("cid")
            ) }
        ))

        register(NetEaseEndpoint(
            "comment/unlike", "/api/v1/comment/unlike", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "threadId" to "R_SO_4_${p.long("id")}",
                "commentId" to p.long("cid")
            ) }
        ))

        register(NetEaseEndpoint(
            "comment", "/api/resource/comments/add", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "threadId" to "R_SO_4_${p.long("id")}",
                "content" to p.str("content")
            ) }
        ))

        // ==================== 相似内容 ====================

        register(NetEaseEndpoint(
            "simi/song", "/api/v1/discovery/simiSong", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "songid" to p.long("id"),
                "limit" to 50,
                "offset" to 0
            ) }
        ))

        register(NetEaseEndpoint(
            "simi/playlist", "/api/discovery/simiPlaylist", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "playlistid" to p.long("id"),
                "limit" to 50,
                "offset" to 0
            ) }
        ))

        register(NetEaseEndpoint(
            "simi/artist", "/api/discovery/simiArtist", NetEaseCryptoType.WEAPI,
            { p -> obj("artistid" to p.long("id")) }
        ))

        // ==================== 视频相关 ====================

        register(NetEaseEndpoint(
            "video/group/list", "/api/cloudvideo/group/list", NetEaseCryptoType.WEAPI,
            { _ -> obj() }
        ))

        register(NetEaseEndpoint(
            "video/category/list", "/api/cloudvideo/category/list", NetEaseCryptoType.WEAPI,
            { p -> obj(
                "offset" to p.int("offset", 0),
                "total" to "true",
                "limit" to 99
            ) }
        ))

        register(NetEaseEndpoint(
            "video/url", "/api/cloudvideo/playurl", NetEaseCryptoType.WEAPI,
            { p -> obj("ids" to "[\"${p.str("id")}\"]", "resolution" to 1080) }
        ))

        register(NetEaseEndpoint(
            "video/detail", "/api/cloudvideo/v1/video/detail", NetEaseCryptoType.WEAPI,
            { p -> obj("id" to p.str("id")) }
        ))

        // ==================== VIP相关 ====================

        register(NetEaseEndpoint(
            "vip/songs", "/api/song/enhance/privilege/get", NetEaseCryptoType.EAPI,
            { p -> obj("ids" to array(*p.str("songIds").split(",").toTypedArray()).toString()) },
            { body ->
                val privileges = body.get("privileges")
                val data = JsonArray()
                if (privileges != null && privileges.isJsonArray) {
                    privileges.asJsonArray.forEach { item ->
                        if (item.isJsonObject) {
                            val o = item.asJsonObject
                            data.add(obj(
                                "songId" to (o.get("id") ?: JsonNull.INSTANCE),
                                "fee" to (o.get("fee") ?: JsonNull.INSTANCE),
                                "vip" to (o.get("vip") ?: JsonNull.INSTANCE),
                                "rights" to (o.get("st") ?: JsonNull.INSTANCE)
                            ))
                        }
                    }
                }
                // 拦截器会把本结果整体包进 data，这里返回内层负载
                obj("data" to data)
            }
        ))
    }
}
