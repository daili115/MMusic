package com.alger.music.data.repository

import com.alger.music.data.model.DjCategory
import com.alger.music.data.model.DjUser
import com.alger.music.data.model.Program
import com.alger.music.data.model.Radio
import com.alger.music.data.model.Song
import com.alger.music.data.network.ApiService
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 播客数据仓库
 * 负责播客/电台相关数据的获取
 */
@Singleton
class PodcastRepository @Inject constructor(
    private val apiService: ApiService
) {
    /**
     * 获取推荐播客列表
     * @param categoryId 分类ID
     * @param limit 返回数量
     * @param offset 偏移量
     * @return 电台列表
     */
    suspend fun getPodcastList(
        categoryId: String? = null,
        limit: Int = 30,
        offset: Int = 0
    ): Result<List<Radio>> {
        return try {
            val response = apiService.getPodcastList(categoryId, limit, offset)
            if (response.isSuccess) {
                val radios = response.data?.djRadios?.map { it.toRadio() } ?: emptyList()
                Result.success(radios)
            } else {
                Result.failure(Exception(response.message ?: "获取播客列表失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取电台详情
     * @param radioId 电台ID
     * @return 电台详情
     */
    suspend fun getRadioDetail(radioId: Long): Result<Radio?> {
        return try {
            val response = apiService.getRadioDetail(radioId)
            if (response.isSuccess) {
                val radio = response.data?.data?.toRadio()
                Result.success(radio)
            } else {
                Result.failure(Exception(response.message ?: "获取电台详情失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 获取电台节目列表
     * @param radioId 电台ID
     * @param limit 返回数量
     * @param offset 偏移量
     * @param asc 排序方式 (true: 升序, false: 降序)
     * @return 节目列表
     */
    suspend fun getPrograms(
        radioId: Long,
        limit: Int = 30,
        offset: Int = 0,
        asc: Boolean = false
    ): Result<List<Program>> {
        return try {
            val response = apiService.getPrograms(radioId, limit, offset, asc)
            if (response.isSuccess) {
                val programs = response.data?.programs?.map { it.toProgram() } ?: emptyList()
                Result.success(programs)
            } else {
                Result.failure(Exception(response.message ?: "获取节目列表失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

/**
 * API DjRadio转换为应用Radio
 */
private fun com.alger.music.data.network.DjRadio.toRadio(): Radio {
    return Radio(
        id = this.id,
        name = this.name ?: "",
        picUrl = this.picUrl,
        desc = this.desc,
        subCount = this.subCount ?: 0,
        programCount = this.programCount ?: 0,
        createTime = this.createTime ?: 0,
        categoryId = this.categoryId ?: 0,
        category = this.category,
        radioFeeType = this.radioFeeType ?: 0,
        feeScope = this.feeScope ?: 0,
        subed = this.buyed ?: false
    )
}

/**
 * API Program转换为应用Program
 */
private fun com.alger.music.data.network.Program.toProgram(): Program {
    return Program(
        id = this.id,
        name = this.name ?: "",
        coverUrl = this.coverUrl,
        description = this.description,
        createTime = this.createTime ?: 0,
        listenerCount = this.listenerCount ?: 0,
        duration = this.duration ?: 0,
        mainSong = this.mainSong?.let {
            Song(
                id = it.id,
                name = it.name ?: "",
                duration = it.dt ?: 0
            )
        },
        radio = this.radio?.toRadio()
    )
}