package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 用户关注
 */
@Parcelize
data class UserFollow(
    val userId: Long = 0,
    val nickname: String = "",
    val avatarUrl: String? = null,
    val followed: Boolean = false,
    val follows: Boolean = false,
    val gender: Int = 0,
    val signature: String? = null,
    val backgroundUrl: String? = null,
    val vipType: Int = 0,
    val userType: Int = 0,
    val accountType: Int = 0
) : Parcelable