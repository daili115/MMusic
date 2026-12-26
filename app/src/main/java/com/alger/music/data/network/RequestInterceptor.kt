package com.alger.music.data.network

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 请求拦截器
 * 自动添加timestamp参数、Cookie/Token、日志拦截
 */
@Singleton
class RequestInterceptor @Inject constructor(
    private val cookieManager: CookieManager
) : Interceptor {
    
    companion object {
        private const val TAG = "RequestInterceptor"
        private const val HEADER_COOKIE = "Cookie"
        private const val HEADER_USER_AGENT = "User-Agent"
        private const val HEADER_REFERER = "Referer"
        private const val HEADER_CONTENT_TYPE = "Content-Type"
        
        // 默认User-Agent
        private const val DEFAULT_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
        
        // 默认Referer
        private const val DEFAULT_REFERER = "https://music.163.com/"
    }
    
    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val originalUrl = originalRequest.url
        
        // 添加timestamp参数防止缓存
        val timestamp = System.currentTimeMillis()
        val newUrl = originalUrl.newBuilder()
            .addQueryParameter("timestamp", timestamp.toString())
            .build()
        
        // 构建新请求
        val requestBuilder = originalRequest.newBuilder()
            .url(newUrl)
            .header(HEADER_USER_AGENT, DEFAULT_USER_AGENT)
            .header(HEADER_REFERER, DEFAULT_REFERER)
            .header(HEADER_CONTENT_TYPE, "application/json")
        
        // 添加Cookie
        val cookie = cookieManager.getCookie()
        if (cookie.isNotEmpty()) {
            requestBuilder.header(HEADER_COOKIE, cookie)
        }
        
        val request = requestBuilder.build()
        
        // 日志记录请求信息
        logRequest(request)
        
        // 执行请求
        val response = chain.proceed(request)
        
        // 日志记录响应信息
        logResponse(response)
        
        // 保存响应中的Cookie
        saveCookiesFromResponse(response)
        
        return response
    }
    
    /**
     * 记录请求日志
     */
    private fun logRequest(request: okhttp3.Request) {
        Log.d(TAG, "┌──────────────────────────────────────────────────────────────")
        Log.d(TAG, "│ ${request.method} ${request.url}")
        Log.d(TAG, "│ Headers: ${request.headers}")
        request.body?.let { body ->
            Log.d(TAG, "│ Body: $body")
        }
        Log.d(TAG, "└──────────────────────────────────────────────────────────────")
    }
    
    /**
     * 记录响应日志
     */
    private fun logResponse(response: Response) {
        Log.d(TAG, "┌──────────────────────────────────────────────────────────────")
        Log.d(TAG, "│ Response: ${response.code} ${response.message}")
        Log.d(TAG, "│ URL: ${response.request.url}")
        Log.d(TAG, "│ Headers: ${response.headers}")
        Log.d(TAG, "└──────────────────────────────────────────────────────────────")
    }
    
    /**
     * 从响应中保存Cookie
     */
    private fun saveCookiesFromResponse(response: Response) {
        val cookies = response.headers("Set-Cookie")
        if (cookies.isNotEmpty()) {
            cookieManager.saveCookies(cookies)
        }
    }
}

/**
 * Cookie管理器
 * 负责Cookie的存储和获取
 */
@Singleton
class CookieManager @Inject constructor() {

    // OkHttp 拦截器运行在多线程，需线程安全存储
    private val cookieStore = java.util.concurrent.ConcurrentHashMap<String, String>()
    
    /**
     * 获取Cookie字符串
     */
    fun getCookie(): String {
        return cookieStore.entries.joinToString("; ") { "${it.key}=${it.value}" }
    }
    
    /**
     * 保存Cookie
     */
    fun saveCookies(cookies: List<String>) {
        cookies.forEach { cookie ->
            val parts = cookie.split(";")
            parts.forEach { part ->
                val keyValue = part.trim().split("=", limit = 2)
                if (keyValue.size == 2) {
                    cookieStore[keyValue[0]] = keyValue[1]
                }
            }
        }
    }
    
    /**
     * 清除Cookie
     */
    fun clearCookie() {
        cookieStore.clear()
    }
    
    /**
     * 检查是否已登录（是否有有效的登录Cookie）
     */
    fun isLoggedIn(): Boolean {
        return cookieStore.containsKey("MUSIC_U") || cookieStore.containsKey("__csrf")
    }
}

/**
 * 日志拦截器
 * 用于详细的网络请求日志记录
 */
class LoggingInterceptor : Interceptor {
    
    companion object {
        private const val TAG = "NetworkLog"
    }
    
    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startTime = System.nanoTime()
        
        Log.d(TAG, "Sending request: ${request.url}")
        Log.d(TAG, "Request headers: ${request.headers}")
        
        val response = chain.proceed(request)
        val endTime = System.nanoTime()
        val duration = (endTime - startTime) / 1_000_000 // ms
        
        Log.d(TAG, "Received response for ${request.url} in ${duration}ms")
        Log.d(TAG, "Response code: ${response.code}")
        
        return response
    }
}