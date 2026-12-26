package com.alger.music.data.network

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.lang.reflect.Type
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * 宽容的 Long 反序列化：兼容 "84561.0" 等浮点/字符串形式的整数
 */
internal object SafeLongDeserializer : JsonDeserializer<Long> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): Long? {
        if (json.isJsonNull || json.isJsonArray || json.isJsonObject) return null
        val p = json.asJsonPrimitive
        return if (p.isNumber) p.asDouble.toLong()
        else p.asString?.trim()?.toDoubleOrNull()?.toLong()
    }
}

/**
 * 宽容的 Int 反序列化：兼容 "1.0" 等浮点/字符串形式的整数
 */
internal object SafeIntDeserializer : JsonDeserializer<Int> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext
    ): Int? {
        if (json.isJsonNull || json.isJsonArray || json.isJsonObject) return null
        val p = json.asJsonPrimitive
        return if (p.isNumber) p.asDouble.toInt()
        else p.asString?.trim()?.toDoubleOrNull()?.toInt()
    }
}

/**
 * Hilt网络模块
 * 提供Retrofit、OkHttpClient、ApiService等网络相关依赖
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    
    // 缓存大小 50MB
    private const val CACHE_SIZE = 50 * 1024 * 1024L
    
    // 连接超时时间
    private const val CONNECT_TIMEOUT = 30L
    
    // 读取超时时间
    private const val READ_TIMEOUT = 30L
    
    // 写入超时时间
    private const val WRITE_TIMEOUT = 30L
    
    /**
     * 提供Gson实例
     *
     * 网易云接口大量数值字段（如 playCount）在不同接口下可能返回浮点形式
     * （84561.0），默认 Gson 解析进 Long/Int 字段会抛 JsonSyntaxException，
     * 这里注册宽容的数字反序列化器统一兜底。
     */
    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .setDateFormat("yyyy-MM-dd HH:mm:ss")
            .serializeNulls()
            .registerTypeAdapter(java.lang.Long::class.javaObjectType, SafeLongDeserializer)
            .registerTypeAdapter(java.lang.Long::class.javaPrimitiveType!!, SafeLongDeserializer)
            .registerTypeAdapter(Int::class.javaObjectType, SafeIntDeserializer)
            .registerTypeAdapter(Int::class.javaPrimitiveType!!, SafeIntDeserializer)
            .create()
    }
    
    /**
     * 提供OkHttp缓存
     */
    @Provides
    @Singleton
    fun provideCache(@ApplicationContext context: Context): Cache {
        val cacheDir = File(context.cacheDir, "http_cache")
        return Cache(cacheDir, CACHE_SIZE)
    }
    
    /**
     * 提供Cookie管理器
     */
    @Provides
    @Singleton
    fun provideCookieManager(): CookieManager {
        return CookieManager()
    }
    
    /**
     * 提供请求拦截器
     */
    @Provides
    @Singleton
    fun provideRequestInterceptor(cookieManager: CookieManager): RequestInterceptor {
        return RequestInterceptor(cookieManager)
    }
    
    /**
     * 提供日志拦截器
     */
    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        // OkHttp 默认 logger 走 java.util.logging，在 Android logcat 中不可见，改用 android.util.Log
        return HttpLoggingInterceptor { message -> android.util.Log.i("OkHttp", message) }.apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }
    
    /**
     * 提供OkHttpClient实例
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(
        cache: Cache,
        requestInterceptor: RequestInterceptor,
        loggingInterceptor: HttpLoggingInterceptor,
        netEaseApiInterceptor: NetEaseApiInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .cache(cache)
            // 网易云直连拦截器（与 Windows 桌面版内置 API 服务同源），必须放在最外层
            .addInterceptor(netEaseApiInterceptor)
            .addInterceptor(requestInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }
    
    /**
     * 提供Retrofit实例
     */
    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BaseUrl.currentBaseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }
    
    /**
     * 提供ApiService实例
     */
    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }
}

/**
 * 网络配置
 */
object NetworkConfig {
    
    /**
     * 是否启用网络日志
     */
    var isNetworkLogEnabled: Boolean = true
    
    /**
     * 是否启用缓存
     */
    var isCacheEnabled: Boolean = true
    
    /**
     * 连接超时时间（秒）
     */
    var connectTimeout: Long = 30L
    
    /**
     * 读取超时时间（秒）
     */
    var readTimeout: Long = 30L
    
    /**
     * 写入超时时间（秒）
     */
    var writeTimeout: Long = 30L
}

/**
 * 网络状态
 */
sealed class NetworkState {
    object Available : NetworkState()
    object Unavailable : NetworkState()
    object Lost : NetworkState()
    object Losing : NetworkState()
}

/**
 * 网络异常
 */
class NetworkException(
    override val message: String,
    val errorCode: Int = -1
) : Exception(message) {
    
    companion object {
        const val ERROR_TIMEOUT = -1
        const val ERROR_CONNECTION = -2
        const val ERROR_UNKNOWN = -3
        const val ERROR_PARSE = -4
        const val ERROR_CANCELLED = -5
    }
    
    override fun toString(): String {
        return "NetworkException(message=$message, errorCode=$errorCode)"
    }
}

/**
 * 网络工具类
 */
object NetworkUtils {
    
    /**
     * 判断是否为网络错误
     */
    fun isNetworkError(throwable: Throwable): Boolean {
        return when (throwable) {
            is java.net.UnknownHostException,
            is java.net.ConnectException,
            is java.net.SocketTimeoutException,
            is java.io.IOException -> true
            else -> false
        }
    }
    
    /**
     * 获取错误信息
     */
    fun getErrorMessage(throwable: Throwable): String {
        return when (throwable) {
            is java.net.UnknownHostException -> "网络连接失败，请检查网络设置"
            is java.net.ConnectException -> "无法连接到服务器"
            is java.net.SocketTimeoutException -> "网络请求超时"
            is java.io.IOException -> "网络请求失败：${throwable.message}"
            is ApiException -> throwable.message
            is NetworkException -> throwable.message
            else -> "未知错误：${throwable.message}"
        }
    }
}