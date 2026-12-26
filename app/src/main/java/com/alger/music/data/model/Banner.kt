package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 轮播图模型
 */
@Parcelize
data class Banner(
    val id: Long = 0,
    val imageUrl: String? = null,
    val typeColor: String? = null,
    val title: String? = null,
    val url: String? = null,
    val targetType: Int = 0,
    val targetId: Long = 0,
    val encodeId: String? = null,
    val song: Song? = null,
    val program: Program? = null,
    val video: String? = null,
    val adDispatchJson: String? = null,
    val bannerDispatchJson: String? = null,
    val adLocation: String? = null,
    val adSource: String? = null
) : Parcelable