package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 用户资料
 */
@Parcelize
data class Profile(
    val userId: Long = 0,
    val nickname: String = "",
    val avatarUrl: String? = null,
    val signature: String? = null,
    val follows: Int = 0,
    val followeds: Int = 0,
    val playlistCount: Int = 0,
    val backgroundUrl: String? = null,
    val birthday: Long = 0,
    val gender: Int = 0,
    val city: Int = 0,
    val province: Int = 0,
    val description: String? = null,
    val detailDescription: String? = null,
    val vipType: Int = 0,
    val userType: Int = 0,
    val createTime: Long = 0,
    val defaultAvatar: Boolean = false,
    val mutual: Boolean = false,
    val followed: Boolean = false,
    val authStatus: Int = 0,
    val authority: Int = 0,
    val blacklist: Boolean = false,
    val eventCount: Int = 0,
    val allSubscribedCount: Int = 0,
    val playlistBeSubscribedCount: Int = 0,
    val djStatus: Int = 0,
    val accountStatus: Int = 0
) : Parcelable