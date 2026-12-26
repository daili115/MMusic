package com.alger.music.data.repository

import com.alger.music.data.model.Mv
import com.alger.music.data.network.ApiService
import javax.inject.Inject
import javax.inject.Singleton

/**
 * MV数据仓库
 * 负责MV相关数据的获取
 */
@Singleton
class MvRepository @Inject constructor(
    private val apiService: ApiService
) {
    /**
     * 获取MV详情
     * @param mvId MV ID
     * @return MV详情
     */
    suspend fun getMvDetail(mvId: Long): Result<Mv?> {
        return try {
            val response = apiService.getMvDetail(mvId)
            if (response.isSuccess) {
                val mv = response.data?.data?.toMv()
                Result.success(mv)
            } else {
                Result.failure(Exception(response.message ?: "获取MV详情失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取MV播放地址
     * @param mvId MV ID
     * @param resolution 分辨率 (1080, 720, 480, 240)
     * @return MV播放URL
     */
    suspend fun getMvUrl(mvId: Long, resolution: Int = 1080): Result<String?> {
        return try {
            val response = apiService.getMvUrl(mvId, resolution)
            if (response.isSuccess) {
                val url = response.data?.url
                Result.success(url)
            } else {
                Result.failure(Exception(response.message ?: "获取MV地址失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取MV所有分辨率地址
     * @param mvId MV ID
     * @return 分辨率与URL映射表
     */
    suspend fun getMvUrls(mvId: Long): Result<Map<Int, String>> {
        return try {
            val response = apiService.getMvDetail(mvId)
            if (response.isSuccess) {
                val brs = response.data?.data?.brs
                val urlMap = brs?.mapKeys { it.key.toIntOrNull() ?: 0 }
                    ?.filter { it.value.isNotBlank() }
                    ?: emptyMap()
                
                // 如果brs中没有URL，则尝试获取指定分辨率的URL
                if (urlMap.isEmpty()) {
                    val urlResponse = apiService.getMvUrl(mvId, 1080)
                    if (urlResponse.isSuccess && urlResponse.data?.url != null) {
                        return Result.success(mapOf(1080 to urlResponse.data.url!!))
                    }
                }
                
                Result.success(urlMap)
            } else {
                Result.failure(Exception(response.message ?: "获取MV地址失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * API MvDetail转换为应用Mv
 */
private fun com.alger.music.data.network.MvDetail.toMv(): Mv {
    return Mv(
        id = this.id,
        name = this.name ?: "",
        cover = this.cover,
        artistName = this.artistName,
        artistId = this.artistId ?: 0,
        playCount = this.playCount ?: 0,
        duration = this.duration ?: 0,
        desc = this.desc,
        subed = this.subed ?: false
    )
}