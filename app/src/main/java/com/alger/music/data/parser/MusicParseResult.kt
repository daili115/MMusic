package com.alger.music.data.parser

/**
 * 音乐解析结果数据类
 */
data class MusicParseResult(
    val code: Int,
    val message: String,
    val data: MusicParseData? = null
) {
    companion object {
        /**
         * 创建成功结果
         */
        fun success(data: MusicParseData): MusicParseResult {
            return MusicParseResult(
                code = 200,
                message = "success",
                data = data
            )
        }

        /**
         * 创建失败结果
         */
        fun error(code: Int, message: String): MusicParseResult {
            return MusicParseResult(
                code = code,
                message = message,
                data = null
            )
        }

        /**
         * 创建404结果
         */
        fun notFound(message: String = "未找到音乐资源"): MusicParseResult {
            return MusicParseResult(
                code = 404,
                message = message,
                data = null
            )
        }

        /**
         * 创建500结果
         */
        fun serverError(message: String = "解析失败"): MusicParseResult {
            return MusicParseResult(
                code = 500,
                message = message,
                data = null
            )
        }
    }

    /**
     * 判断是否成功
     */
    fun isSuccess(): Boolean {
        return code == 200 && data != null && data.url.isNotEmpty()
    }

    /**
     * 获取音乐URL
     */
    fun getUrl(): String? {
        return data?.url?.takeIf { it.isNotEmpty() }
    }
}

/**
 * 音乐解析数据
 */
data class MusicParseData(
    val url: String,
    val br: Int = 320000,
    val size: Long = 0,
    val md5: String = "",
    val platform: String = "",
    val gain: Float = 0f,
    val source: String? = null,
    val quality: String? = null
) {
    /**
     * 获取比特率字符串
     */
    fun getBitrateString(): String {
        return when {
            br >= 320000 -> "320kbps"
            br >= 192000 -> "192kbps"
            br >= 128000 -> "128kbps"
            else -> "${br / 1000}kbps"
        }
    }

    /**
     * 获取文件大小字符串
     */
    fun getSizeString(): String {
        if (size <= 0) return "未知"
        
        val mb = size / (1024.0 * 1024.0)
        return when {
            mb >= 1024 -> String.format("%.2f GB", mb / 1024)
            mb >= 1 -> String.format("%.2f MB", mb)
            else -> String.format("%.2f KB", size / 1024.0)
        }
    }
}