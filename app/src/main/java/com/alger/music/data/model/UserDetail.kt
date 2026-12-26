package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 用户详情
 */
@Parcelize
data class UserDetail(
    val level: Int = 0,
    val listenSongs: Int = 0,
    val profile: Profile? = null,
    val mobileSign: Boolean = false,
    val pcSign: Boolean = false,
    val peopleCanSeeMyPlayRecord: Boolean = true,
    val adValid: Boolean = false,
    val code: Int = 0,
    val createTime: Long = 0,
    val createDays: Int = 0
) : Parcelable