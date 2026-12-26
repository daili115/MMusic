package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 播客/电台节目
 */
@Parcelize
data class Program(
    val id: Long = 0,
    val name: String = "",
    val coverUrl: String? = null,
    val description: String? = null,
    val createTime: Long = 0,
    val listenerCount: Long = 0,
    val commentCount: Int = 0,
    val liked: Boolean = false,
    val likedCount: Int = 0,
    val duration: Long = 0,
    val mainSong: Song? = null,
    val radio: Radio? = null
) : Parcelable

/**
 * 电台
 */
@Parcelize
data class Radio(
    val id: Long = 0,
    val name: String = "",
    val picUrl: String? = null,
    val desc: String? = null,
    val subCount: Long = 0,
    val programCount: Int = 0,
    val createTime: Long = 0,
    val categoryId: Int = 0,
    val category: String? = null,
    val radioFeeType: Int = 0,
    val feeScope: Int = 0,
    val dj: DjUser? = null,
    val subed: Boolean = false,
    val rcmdText: String? = null,
    val playCount: Long = 0
) : Parcelable

/**
 * 电台主播信息
 */
@Parcelize
data class DjUser(
    val userId: Long = 0,
    val nickname: String = "",
    val avatarUrl: String? = null,
    val signature: String? = null,
    val followed: Boolean = false,
    val vipType: Int = 0,
    val userType: Int = 0
) : Parcelable

/**
 * 电台分类
 */
@Parcelize
data class DjCategory(
    val id: Int = 0,
    val name: String = "",
    val pic56x56Url: String? = null,
    val pic84x84Url: String? = null
) : Parcelable