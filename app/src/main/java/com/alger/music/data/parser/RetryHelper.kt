package com.alger.music.data.parser

import android.util.Log
import kotlinx.coroutines.delay

/**
 * 重试工具
 * 提供带重试机制的异步执行功能
 */
object RetryHelper {
    private const val TAG = "RetryHelper"
    
    // 默认最大重试次数
    private const val DEFAULT_MAX_RETRIES = 2
    
    // 默认初始延迟时间（毫秒）
    private const val DEFAULT_INITIAL_DELAY = 1000L
    
    // 延迟倍数（指数退避）
    private const val DELAY_MULTIPLIER = 2.0
    
    /**
     * 带重试的异步执行
     * @param fn 要执行的函数
     * @param maxRetries 最大重试次数
     * @param initialDelay 初始延迟时间（毫秒）
     * @param shouldRetry 判断是否应该重试的函数，默认所有异常都重试
     * @return 执行结果
     */
    suspend fun <T> withRetry(
        fn: suspend () -> T,
        maxRetries: Int = DEFAULT_MAX_RETRIES,
        initialDelay: Long = DEFAULT_INITIAL_DELAY,
        shouldRetry: (Exception) -> Boolean = { true }
    ): T {
        var lastError: Exception? = null
        var currentDelay = initialDelay
        
        for (attempt in 0..maxRetries) {
            try {
                return fn()
            } catch (error: Exception) {
                lastError = error
                
                // 判断是否应该重试
                if (!shouldRetry(error)) {
                    Log.w(TAG, "遇到不可重试的错误，停止重试: ${error.message}")
                    throw error
                }
                
                // 如果还有重试机会
                if (attempt < maxRetries) {
                    Log.d(TAG, "重试第 ${attempt + 1} 次，延迟 ${currentDelay}ms: ${error.message}")
                    delay(currentDelay)
                    currentDelay = (currentDelay * DELAY_MULTIPLIER).toLong() // 指数退避
                }
            }
        }
        
        // 所有重试都失败了，抛出最后的错误
        throw lastError ?: Exception("所有重试都失败了")
    }
    
    /**
     * 带重试的异步执行（带结果判断）
     * @param fn 要执行的函数
     * @param isValid 判断结果是否有效的函数
     * @param maxRetries 最大重试次数
     * @param initialDelay 初始延迟时间（毫秒）
     * @return 执行结果，如果所有重试都失败返回null
     */
    suspend fun <T> withRetryAndValidation(
        fn: suspend () -> T?,
        isValid: (T?) -> Boolean = { it != null },
        maxRetries: Int = DEFAULT_MAX_RETRIES,
        initialDelay: Long = DEFAULT_INITIAL_DELAY
    ): T? {
        var currentDelay = initialDelay
        
        for (attempt in 0..maxRetries) {
            try {
                val result = fn()
                if (isValid(result)) {
                    return result
                }
                
                // 结果无效，如果还有重试机会
                if (attempt < maxRetries) {
                    Log.d(TAG, "结果无效，重试第 ${attempt + 1} 次，延迟 ${currentDelay}ms")
                    delay(currentDelay)
                    currentDelay = (currentDelay * DELAY_MULTIPLIER).toLong()
                }
            } catch (error: Exception) {
                // 如果还有重试机会
                if (attempt < maxRetries) {
                    Log.d(TAG, "异常重试第 ${attempt + 1} 次，延迟 ${currentDelay}ms: ${error.message}")
                    delay(currentDelay)
                    currentDelay = (currentDelay * DELAY_MULTIPLIER).toLong()
                }
            }
        }
        
        return null
    }
    
    /**
     * 带指数退避的重试
     * @param fn 要执行的函数
     * @param maxRetries 最大重试次数
     * @param initialDelay 初始延迟时间（毫秒）
     * @param maxDelay 最大延迟时间（毫秒）
     * @param multiplier 延迟倍数
     * @return 执行结果
     */
    suspend fun <T> withExponentialBackoff(
        fn: suspend () -> T,
        maxRetries: Int = DEFAULT_MAX_RETRIES,
        initialDelay: Long = DEFAULT_INITIAL_DELAY,
        maxDelay: Long = 30000L,
        multiplier: Double = DELAY_MULTIPLIER
    ): T {
        var lastError: Exception? = null
        var currentDelay = initialDelay
        
        for (attempt in 0..maxRetries) {
            try {
                return fn()
            } catch (error: Exception) {
                lastError = error
                
                if (attempt < maxRetries) {
                    Log.d(TAG, "指数退避重试第 ${attempt + 1} 次，延迟 ${currentDelay}ms: ${error.message}")
                    delay(currentDelay)
                    currentDelay = minOf((currentDelay * multiplier).toLong(), maxDelay)
                }
            }
        }
        
        throw lastError ?: Exception("所有重试都失败了")
    }
    
    /**
     * 带固定延迟的重试
     * @param fn 要执行的函数
     * @param maxRetries 最大重试次数
     * @param delay 延迟时间（毫秒）
     * @return 执行结果
     */
    suspend fun <T> withFixedDelay(
        fn: suspend () -> T,
        maxRetries: Int = DEFAULT_MAX_RETRIES,
        delay: Long = DEFAULT_INITIAL_DELAY
    ): T {
        var lastError: Exception? = null
        
        for (attempt in 0..maxRetries) {
            try {
                return fn()
            } catch (error: Exception) {
                lastError = error
                
                if (attempt < maxRetries) {
                    Log.d(TAG, "固定延迟重试第 ${attempt + 1} 次，延迟 ${delay}ms: ${error.message}")
                    delay(delay)
                }
            }
        }
        
        throw lastError ?: Exception("所有重试都失败了")
    }
}