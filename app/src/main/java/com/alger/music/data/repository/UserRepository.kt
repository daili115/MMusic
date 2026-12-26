package com.alger.music.data.repository

import com.alger.music.data.database.daos.UserDao
import com.alger.music.data.database.entities.UserEntity
import com.alger.music.data.model.Profile
import com.alger.music.data.model.UserDetail
import com.alger.music.data.model.UserFollow
import com.alger.music.data.network.ApiService
import com.alger.music.data.network.CookieManager
import com.alger.music.data.network.LoginData
import com.alger.music.data.network.QrCheckResponse
import com.alger.music.data.network.QrKeyData
import com.alger.music.data.network.QrImageData
import com.alger.music.data.network.SessionStore
import com.alger.music.data.network.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 用户数据仓库
 * 负责用户登录、信息获取和管理
 */
@Singleton
class UserRepository @Inject constructor(
    private val apiService: ApiService,
    private val userDao: UserDao,
    private val cookieManager: CookieManager,
    private val sessionStore: SessionStore
) {
    /**
     * 获取二维码登录Key
     * @return 二维码Key
     */
    suspend fun getQrKey(): Result<String?> {
        return try {
            val response = apiService.getQrKey()
            if (response.isSuccess) {
                Result.success(response.data?.unikey)
            } else {
                Result.failure(Exception(response.message ?: "获取二维码Key失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 创建二维码
     * @param key 二维码Key
     * @return 二维码图片Base64
     */
    suspend fun createQr(key: String): Result<String?> {
        return try {
            val response = apiService.createQr(key, true)
            if (response.isSuccess) {
                android.util.Log.i("UserRepository", "createQr success qrimgLen=${response.data?.qrimg?.length} dataNull=${response.data == null}")
                Result.success(response.data?.qrimg)
            } else {
                android.util.Log.w("UserRepository", "createQr code=${response.code} msg=${response.message}")
                Result.failure(Exception(response.message ?: "创建二维码失败"))
            }
        } catch (e: Exception) {
            android.util.Log.w("UserRepository", "createQr失败", e)
            Result.failure(e)
        }
    }

    /**
     * 检查二维码状态
     * @param key 二维码Key
     * @return 二维码状态响应
     */
    suspend fun checkQr(key: String): Result<QrCheckResponse> {
        return try {
            val response = apiService.checkQr(key)
            // 拦截器统一包装为 {code, data:{code,message,cookie}}，取 data 作为状态响应
            val check = response.data ?: QrCheckResponse(response.code, null, null)
            Result.success(check)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 手机号登录
     * @param phone 手机号
     * @param password 密码
     * @param countryCode 国家代码
     * @return 登录结果
     */
    suspend fun loginByPhone(
        phone: String,
        password: String,
        countryCode: String = "86"
    ): Result<Profile?> {
        return try {
            val response = apiService.loginByCellphone(phone, password, countryCode)
            if (response.isSuccess) {
                val profile = response.data?.profile?.toProfile()
                // 保存用户信息到数据库
                profile?.let {
                    saveUser(it, response.data?.account?.token)
                    sessionStore.uid = it.userId
                }
                Result.success(profile)
            } else {
                Result.failure(Exception(response.message ?: "登录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * UID登录
     * @param uid 用户ID
     * @return 登录结果
     */
    suspend fun loginByUid(uid: Long): Result<Profile?> {
        return try {
            val response = apiService.loginByUid(uid)
            if (response.isSuccess) {
                val profile = response.data?.profile?.toProfile()
                profile?.let {
                    saveUser(it, response.data?.account?.token)
                    sessionStore.uid = it.userId
                }
                Result.success(profile)
            } else {
                Result.failure(Exception(response.message ?: "UID登录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Cookie登录（保存Cookie后自动登录）
     * @param cookie Cookie字符串
     * @return 登录结果
     */
    suspend fun loginByCookie(cookie: String): Result<Profile?> {
        return try {
            // 先将 Cookie 写入 CookieManager，后续请求才会携带登录态
            cookieManager.clearCookie()
            cookieManager.saveCookies(
                cookie.split(";").map { it.trim() }.filter { it.contains("=") }
            )

            val response = apiService.getLoginStatus()
            if (response.isSuccess && response.data?.profile != null) {
                val profile = response.data.profile.toProfile()
                saveUser(profile, response.data.account?.token, cookie)
                sessionStore.uid = profile.userId
                Result.success(profile)
            } else {
                // Cookie 无效，清除刚写入的 Cookie
                cookieManager.clearCookie()
                Result.failure(Exception("Cookie登录失败"))
            }
        } catch (e: Exception) {
            cookieManager.clearCookie()
            Result.failure(e)
        }
    }

    /**
     * 获取登录状态
     * @return 当前登录用户信息
     */
    suspend fun getLoginStatus(): Result<Profile?> {
        return try {
            val response = apiService.getLoginStatus()
            if (response.isSuccess && response.data?.profile != null) {
                Result.success(response.data.profile.toProfile())
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 退出登录
     * @return 操作结果
     */
    suspend fun logout(): Result<Boolean> {
        return try {
            val response = apiService.logout()
            if (response.isSuccess) {
                // 清除本地用户数据与登录态
                userDao.deleteAll()
                cookieManager.clearCookie()
                sessionStore.uid = null
                Result.success(true)
            } else {
                Result.failure(Exception(response.message ?: "退出登录失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取用户详情
     * @param uid 用户ID
     * @return 用户详情
     */
    suspend fun getUserDetail(uid: Long): Result<UserDetail?> {
        return try {
            val response = apiService.getUserDetail(uid)
            if (response.isSuccess) {
                val userDetail = response.data?.let { data ->
                    UserDetail(
                        level = data.level ?: 0,
                        listenSongs = data.listenSongs ?: 0,
                        profile = data.profile?.toProfile()
                    )
                }
                Result.success(userDetail)
            } else {
                Result.failure(Exception(response.message ?: "获取用户详情失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取用户关注列表
     * @param uid 用户ID
     * @param limit 返回数量
     * @param offset 偏移量
     * @return 关注列表
     */
    suspend fun getUserFollows(
        uid: Long,
        limit: Int = 30,
        offset: Int = 0
    ): Result<List<UserFollow>> {
        return try {
            val response = apiService.getUserFollows(uid, limit, offset)
            if (response.isSuccess) {
                val follows = response.data?.follow?.map { profile ->
                    UserFollow(
                        userId = profile.userId,
                        nickname = profile.nickname ?: "",
                        avatarUrl = profile.avatarUrl,
                        followed = true,
                        gender = profile.gender ?: 0,
                        signature = profile.signature,
                        backgroundUrl = profile.backgroundUrl
                    )
                } ?: emptyList()
                Result.success(follows)
            } else {
                Result.failure(Exception(response.message ?: "获取关注列表失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取用户粉丝列表
     * @param uid 用户ID
     * @param limit 返回数量
     * @param offset 偏移量
     * @return 粉丝列表
     */
    suspend fun getUserFollowers(
        uid: Long,
        limit: Int = 30,
        offset: Int = 0
    ): Result<List<UserFollow>> {
        return try {
            val response = apiService.getUserFollowers(uid, limit, offset)
            if (response.isSuccess) {
                val followers = response.data?.followeds?.map { profile ->
                    UserFollow(
                        userId = profile.userId,
                        nickname = profile.nickname ?: "",
                        avatarUrl = profile.avatarUrl,
                        followed = false,
                        gender = profile.gender ?: 0,
                        signature = profile.signature,
                        backgroundUrl = profile.backgroundUrl
                    )
                } ?: emptyList()
                Result.success(followers)
            } else {
                Result.failure(Exception(response.message ?: "获取粉丝列表失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取用户歌单
     * @param uid 用户ID
     * @param limit 返回数量
     * @param offset 偏移量
     * @return 歌单列表
     */
    suspend fun getUserPlaylists(
        uid: Long,
        limit: Int = 30,
        offset: Int = 0
    ): Result<List<com.alger.music.data.model.Playlist>> {
        return try {
            val response = apiService.getUserPlaylists(uid, limit, offset)
            if (response.isSuccess) {
                val playlists = response.data?.playlist?.map { it.toPlaylist() } ?: emptyList()
                Result.success(playlists)
            } else {
                Result.failure(Exception(response.message ?: "获取用户歌单失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取当前登录用户（从本地数据库）
     * @return 用户信息Flow
     */
    fun getCurrentUser(): Flow<Profile?> {
        return userDao.getCurrentFlow().map { entity ->
            entity?.toProfile()
        }
    }

    /**
     * 获取当前登录用户（一次性）
     * @return 用户信息
     */
    suspend fun getCurrentUserOnce(): Profile? {
        val entity = userDao.getCurrent()
        return entity?.toProfile()
    }

    /**
     * 保存用户到数据库
     */
    private suspend fun saveUser(profile: Profile, token: String? = null, cookie: String? = null) {
        val entity = UserEntity(
            userId = profile.userId.toString(),
            nickname = profile.nickname,
            avatarUrl = profile.avatarUrl,
            cookie = cookie,
            token = token,
            loginTime = System.currentTimeMillis()
        )
        userDao.insert(entity)
    }

    /**
     * 检查是否已登录
     */
    suspend fun isLoggedIn(): Boolean {
        return userDao.getCurrent() != null
    }
}

/**
 * API UserProfile转换为应用Profile
 */
private fun UserProfile.toProfile(): Profile {
    return Profile(
        userId = this.userId,
        nickname = this.nickname ?: "",
        avatarUrl = this.avatarUrl,
        signature = this.signature,
        follows = this.follows ?: 0,
        followeds = this.followeds ?: 0,
        playlistCount = this.playlistCount ?: 0,
        backgroundUrl = this.backgroundUrl,
        birthday = this.birthday ?: 0,
        gender = this.gender ?: 0,
        city = this.city ?: 0,
        province = this.province ?: 0,
        description = this.description
    )
}

/**
 * API Playlist转换为应用Playlist
 */
private fun com.alger.music.data.network.Playlist.toPlaylist(): com.alger.music.data.model.Playlist {
    return com.alger.music.data.model.Playlist(
        id = this.id,
        name = this.name ?: "",
        coverImgUrl = this.coverImgUrl,
        description = this.description,
        playCount = this.playCount ?: 0,
        trackCount = this.trackCount ?: 0,
        creator = this.creator?.toProfile(),
        createTime = this.createTime ?: 0,
        updateTime = this.updateTime ?: 0,
        subscribedCount = this.subscribedCount ?: 0,
        tags = this.tags ?: emptyList(),
        subscribed = this.subscribed ?: false
    )
}

/**
 * 数据库Entity转换为Profile
 */
private fun UserEntity.toProfile(): Profile {
    return Profile(
        userId = this.userId.toLongOrNull() ?: 0,
        nickname = this.nickname ?: "",
        avatarUrl = this.avatarUrl,
        createTime = this.loginTime
    )
}