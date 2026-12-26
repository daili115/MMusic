package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 音源平台枚举
 */
enum class Platform {
    QQ,
    MIGU,
    KUGOU,
    KUWO,
    PYNCMD,
    JOOX,
    GDMUSIC,
    LX_MUSIC,
    CUSTOM,
    NETEASE;

    companion object {
        fun fromString(value: String): Platform {
            return when (value.lowercase()) {
                "qq" -> QQ
                "migu" -> MIGU
                "kugou" -> KUGOU
                "kuwo" -> KUWO
                "pyncmd" -> PYNCMD
                "joox" -> JOOX
                "gdmusic" -> GDMUSIC
                "lxmusic", "lx_music" -> LX_MUSIC
                "custom" -> CUSTOM
                "netease" -> NETEASE
                else -> NETEASE
            }
        }
    }
}