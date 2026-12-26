package com.alger.music.util

import android.util.Log
import com.alger.music.data.database.daos.UserDao
import com.alger.music.data.network.CookieManager
import com.alger.music.data.network.SessionStore
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 认证状态初始化器
 * 应用启动时从数据库恢复登录 Cookie 到 CookieManager（修复重启后登录丢失的问题）
 */
@Singleton
class AuthInitializer @Inject constructor(
    private val userDao: UserDao,
    private val cookieManager: CookieManager,
    private val sessionStore: SessionStore
) {

    companion object {
        private const val TAG = "AuthInitializer"
    }

    /**
     * 恢复登录状态
     */
    suspend fun restore() {
        try {
            val user = userDao.getCurrent() ?: return

            // 恢复 Cookie
            val cookieParts = mutableListOf<String>()
            user.cookie?.takeIf { it.isNotBlank() }?.let { cookieParts.add(it) }
            user.token?.takeIf { it.isNotBlank() }?.let {
                // token 可能为 MUSIC_U 值
                if (cookieParts.none { part -> part.contains("MUSIC_U") }) {
                    cookieParts.add("MUSIC_U=$it")
                }
            }
            if (cookieParts.isNotEmpty()) {
                cookieManager.saveCookies(cookieParts.toList())
                Log.d(TAG, "已恢复登录Cookie, userId=${user.userId}")
            }

            // 恢复 uid
            sessionStore.uid = user.userId.toLongOrNull()
        } catch (e: Exception) {
            Log.e(TAG, "恢复登录状态失败", e)
        }
    }
}
