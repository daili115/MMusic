package com.alger.music.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 音频设备
 */
@Parcelize
data class AudioDevice(
    val deviceId: String = "",
    val label: String = "",
    val isDefault: Boolean = false,
    val kind: String = "audiooutput"
) : Parcelable