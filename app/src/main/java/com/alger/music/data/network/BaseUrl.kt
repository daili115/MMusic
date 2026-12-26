package com.alger.music.data.network

/**
 * API基础URL配置
 * 网易云音乐API地址配置
 */
object BaseUrl {
    
    /**
     * 默认 API 地址（由 NetEaseApiInterceptor 直连网易云，此值仅作为 Retrofit 占位）
     */
    const val NETEASE_API = "https://music.163.com/"
    
    /**
     * 备用API地址列表
     */
    val BACKUP_API_LIST = listOf(
        "https://music.163.com/",
        "https://interface.music.163.com/"
    )
    
    /**
     * 当前使用的API地址
     * 可动态切换
     */
    var currentBaseUrl: String = NETEASE_API
    
    /**
     * 切换到备用API
     * @param index 备用API索引
     */
    fun switchToBackup(index: Int = 0) {
        if (index in BACKUP_API_LIST.indices) {
            currentBaseUrl = BACKUP_API_LIST[index]
        }
    }
    
    /**
     * 设置自定义API地址
     * @param url 自定义API地址
     */
    fun setCustomBaseUrl(url: String) {
        if (url.isNotBlank()) {
            currentBaseUrl = url.trimEnd('/')
        }
    }
}