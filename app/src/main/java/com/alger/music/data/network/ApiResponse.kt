package com.alger.music.data.network

import com.google.gson.annotations.SerializedName

/**
 * API响应包装类
 * 统一处理API返回的数据格式
 */
data class ApiResponse<T>(
    @SerializedName("code")
    val code: Int = 0,
    
    @SerializedName("message")
    val message: String? = null,
    
    @SerializedName("msg")
    val msg: String? = null,
    
    @SerializedName("data")
    val data: T? = null
) {
    /**
     * 判断请求是否成功
     * 网易云音乐API成功状态码为200
     */
    val isSuccess: Boolean
        get() = code == 200
    
    /**
     * 获取错误信息
     */
    val errorMessage: String
        get() = message ?: msg ?: "未知错误"
    
    /**
     * 获取数据，如果为空则抛出异常
     */
    fun getDataOrThrow(): T {
        if (!isSuccess) {
            throw ApiException(code, errorMessage)
        }
        return data ?: throw ApiException(-1, "数据为空")
    }
    
    /**
     * 获取数据，如果失败返回默认值
     */
    fun getDataOrDefault(defaultValue: T): T {
        return if (isSuccess && data != null) data else defaultValue
    }
}

/**
 * API异常类
 */
class ApiException(
    val code: Int,
    override val message: String
) : Exception(message) {
    override fun toString(): String {
        return "ApiException(code=$code, message=$message)"
    }
}

/**
 * 分页数据响应
 */
data class PageResponse<T>(
    @SerializedName("code")
    val code: Int = 0,
    
    @SerializedName("message")
    val message: String? = null,
    
    @SerializedName("data")
    val data: PageData<T>? = null
) {
    val isSuccess: Boolean
        get() = code == 200
}

/**
 * 分页数据结构
 */
data class PageData<T>(
    @SerializedName("songs")
    val songs: List<T>? = null,
    
    @SerializedName("list")
    val list: List<T>? = null,
    
    @SerializedName("total")
    val total: Int = 0,
    
    @SerializedName("more")
    val hasMore: Boolean = false,
    
    @SerializedName("offset")
    val offset: Int = 0,
    
    @SerializedName("limit")
    val limit: Int = 20
) {
    val items: List<T>
        get() = songs ?: list ?: emptyList()
}

/**
 * 空响应（仅返回状态码）
 */
data class EmptyResponse(
    @SerializedName("code")
    val code: Int = 0,
    
    @SerializedName("message")
    val message: String? = null
) {
    val isSuccess: Boolean
        get() = code == 200
}