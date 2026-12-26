package com.alger.music.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiManager
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 网络工具类
 * 提供网络状态检测、WiFi检测、网络类型判断等功能
 */
object NetworkUtils {

    // 网络状态状态流
    private val _networkState = MutableStateFlow(NetworkState())
    val networkState: StateFlow<NetworkState> = _networkState.asStateFlow()

    /**
     * 网络状态数据类
     */
    data class NetworkState(
        val isConnected: Boolean = false,
        val isWifi: Boolean = false,
        val isMobile: Boolean = false,
        val isEthernet: Boolean = false,
        val networkType: NetworkType = NetworkType.NONE
    )

    /**
     * 网络类型枚举
     */
    enum class NetworkType {
        NONE,       // 无网络
        WIFI,       // WiFi
        MOBILE_2G,  // 2G
        MOBILE_3G,  // 3G
        MOBILE_4G,  // 4G
        MOBILE_5G,  // 5G
        ETHERNET,   // 以太网
        UNKNOWN     // 未知
    }

    // 网络回调
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    /**
     * 注册网络状态监听
     * @param context 上下文
     */
    fun registerNetworkCallback(context: Context) {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        
        networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                updateNetworkState(connectivityManager)
            }
            
            override fun onLost(network: Network) {
                updateNetworkState(connectivityManager)
            }
            
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                updateNetworkState(connectivityManager)
            }
        }
        
        connectivityManager.registerNetworkCallback(networkRequest, networkCallback!!)
        
        // 初始化当前状态
        updateNetworkState(connectivityManager)
    }

    /**
     * 取消网络状态监听
     * @param context 上下文
     */
    fun unregisterNetworkCallback(context: Context) {
        if (networkCallback != null) {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            connectivityManager.unregisterNetworkCallback(networkCallback!!)
            networkCallback = null
        }
    }

    /**
     * 更新网络状态
     * @param connectivityManager 连接管理器
     */
    private fun updateNetworkState(connectivityManager: ConnectivityManager) {
        val state = getNetworkState(connectivityManager)
        _networkState.value = state
    }

    /**
     * 获取网络状态
     * @param connectivityManager 连接管理器
     * @return 网络状态
     */
    private fun getNetworkState(connectivityManager: ConnectivityManager): NetworkState {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            
            if (capabilities == null) {
                return NetworkState(isConnected = false, networkType = NetworkType.NONE)
            }
            
            val isWifi = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
            val isMobile = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
            val isEthernet = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            
            val networkType = when {
                isWifi -> NetworkType.WIFI
                isEthernet -> NetworkType.ETHERNET
                isMobile -> getMobileNetworkType(capabilities)
                else -> NetworkType.UNKNOWN
            }
            
            return NetworkState(
                isConnected = true,
                isWifi = isWifi,
                isMobile = isMobile,
                isEthernet = isEthernet,
                networkType = networkType
            )
        } else {
            // 旧版本API
            val networkInfo = connectivityManager.activeNetworkInfo
            if (networkInfo == null || !networkInfo.isConnected) {
                return NetworkState(isConnected = false, networkType = NetworkType.NONE)
            }
            
            val type = networkInfo.type
            val isWifi = type == ConnectivityManager.TYPE_WIFI
            val isMobile = type == ConnectivityManager.TYPE_MOBILE
            val isEthernet = type == ConnectivityManager.TYPE_ETHERNET
            
            val networkType = when {
                isWifi -> NetworkType.WIFI
                isEthernet -> NetworkType.ETHERNET
                isMobile -> getMobileNetworkTypeLegacy(networkInfo.subtype)
                else -> NetworkType.UNKNOWN
            }
            
            return NetworkState(
                isConnected = true,
                isWifi = isWifi,
                isMobile = isMobile,
                isEthernet = isEthernet,
                networkType = networkType
            )
        }
    }

    /**
     * 获取移动网络类型（新API）
     * @param capabilities 网络能力
     * @return 移动网络类型
     */
    private fun getMobileNetworkType(capabilities: NetworkCapabilities): NetworkType {
        return when {
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_MMS) -> NetworkType.MOBILE_3G
            else -> NetworkType.MOBILE_4G // 默认假设为4G
        }
    }

    /**
     * 获取移动网络类型（旧API）
     * @param subtype 子类型
     * @return 移动网络类型
     */
    private fun getMobileNetworkTypeLegacy(subtype: Int): NetworkType {
        return when (subtype) {
            // 2G网络
            1, 2, 4, 7, 11 -> NetworkType.MOBILE_2G
            // 3G网络
            3, 5, 6, 8, 9, 10, 12, 14, 15 -> NetworkType.MOBILE_3G
            // 4G网络
            13 -> NetworkType.MOBILE_4G
            // 5G网络
            20 -> NetworkType.MOBILE_5G
            else -> NetworkType.UNKNOWN
        }
    }

    /**
     * 检查是否有网络连接
     * @param context 上下文
     * @return 是否有网络连接
     */
    fun isNetworkConnected(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            return capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } else {
            val networkInfo = connectivityManager.activeNetworkInfo
            return networkInfo != null && networkInfo.isConnected
        }
    }

    /**
     * 检查是否为WiFi连接
     * @param context 上下文
     * @return 是否为WiFi连接
     */
    fun isWifiConnected(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            return capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        } else {
            val networkInfo = connectivityManager.activeNetworkInfo
            return networkInfo != null && networkInfo.type == ConnectivityManager.TYPE_WIFI && networkInfo.isConnected
        }
    }

    /**
     * 检查是否为移动网络连接
     * @param context 上下文
     * @return 是否为移动网络连接
     */
    fun isMobileConnected(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            return capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        } else {
            val networkInfo = connectivityManager.activeNetworkInfo
            return networkInfo != null && networkInfo.type == ConnectivityManager.TYPE_MOBILE && networkInfo.isConnected
        }
    }

    /**
     * 检查是否为以太网连接
     * @param context 上下文
     * @return 是否为以太网连接
     */
    fun isEthernetConnected(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            return capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        } else {
            val networkInfo = connectivityManager.activeNetworkInfo
            return networkInfo != null && networkInfo.type == ConnectivityManager.TYPE_ETHERNET && networkInfo.isConnected
        }
    }

    /**
     * 获取网络类型
     * @param context 上下文
     * @return 网络类型
     */
    fun getNetworkType(context: Context): NetworkType {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val state = getNetworkState(connectivityManager)
        return state.networkType
    }

    /**
     * 获取网络类型名称
     * @param context 上下文
     * @return 网络类型名称
     */
    fun getNetworkTypeName(context: Context): String {
        val networkType = getNetworkType(context)
        return getNetworkTypeName(networkType)
    }

    /**
     * 获取网络类型名称
     * @param networkType 网络类型
     * @return 网络类型名称
     */
    fun getNetworkTypeName(networkType: NetworkType): String {
        return when (networkType) {
            NetworkType.NONE -> "无网络"
            NetworkType.WIFI -> "WiFi"
            NetworkType.MOBILE_2G -> "2G"
            NetworkType.MOBILE_3G -> "3G"
            NetworkType.MOBILE_4G -> "4G"
            NetworkType.MOBILE_5G -> "5G"
            NetworkType.ETHERNET -> "以太网"
            NetworkType.UNKNOWN -> "未知"
        }
    }

    /**
     * 检查网络是否可用（验证实际连接）
     * @param context 上下文
     * @return 网络是否可用
     */
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            
            return capabilities != null &&
                   capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                   capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } else {
            return isNetworkConnected(context)
        }
    }

    /**
     * 获取WiFi信号强度
     * @param context 上下文
     * @return WiFi信号强度（0-4），非WiFi返回-1
     */
    fun getWifiSignalStrength(context: Context): Int {
        if (!isWifiConnected(context)) return -1
        
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val wifiInfo = wifiManager.connectionInfo
        val rssi = wifiInfo.rssi
        
        // 将RSSI转换为信号等级（0-4）
        return when {
            rssi >= -50 -> 4 // 优秀
            rssi >= -60 -> 3 // 良好
            rssi >= -70 -> 2 // 一般
            rssi >= -80 -> 1 // 较差
            else -> 0 // 极差
        }
    }

    /**
     * 获取WiFi信号强度描述
     * @param context 上下文
     * @return WiFi信号强度描述
     */
    fun getWifiSignalStrengthDescription(context: Context): String {
        val strength = getWifiSignalStrength(context)
        
        return when (strength) {
            -1 -> "非WiFi连接"
            4 -> "信号优秀"
            3 -> "信号良好"
            2 -> "信号一般"
            1 -> "信号较差"
            0 -> "信号极差"
            else -> "未知"
        }
    }

    /**
     * 获取WiFi SSID
     * @param context 上下文
     * @return WiFi SSID，非WiFi返回null
     */
    fun getWifiSSID(context: Context): String? {
        if (!isWifiConnected(context)) return null
        
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val wifiInfo = wifiManager.connectionInfo
        
        val ssid = wifiInfo.ssid
        // 移除引号
        return if (ssid.startsWith("\"") && ssid.endsWith("\"")) {
            ssid.substring(1, ssid.length - 1)
        } else {
            ssid
        }
    }

    /**
     * 获取WiFi BSSID（MAC地址）
     * @param context 上下文
     * @return WiFi BSSID，非WiFi返回null
     */
    fun getWifiBSSID(context: Context): String? {
        if (!isWifiConnected(context)) return null
        
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val wifiInfo = wifiManager.connectionInfo
        
        return wifiInfo.bssid
    }

    /**
     * 获取WiFi链接速度
     * @param context 上下文
     * @return WiFi链接速度（Mbps），非WiFi返回-1
     */
    fun getWifiLinkSpeed(context: Context): Int {
        if (!isWifiConnected(context)) return -1
        
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val wifiInfo = wifiManager.connectionInfo
        
        return wifiInfo.linkSpeed // 单位是Mbps
    }

    /**
     * 判断是否为高速网络
     * @param context 上下文
     * @return 是否为高速网络
     */
    fun isHighSpeedNetwork(context: Context): Boolean {
        val networkType = getNetworkType(context)
        
        return when (networkType) {
            NetworkType.WIFI -> true
            NetworkType.ETHERNET -> true
            NetworkType.MOBILE_4G -> true
            NetworkType.MOBILE_5G -> true
            else -> false
        }
    }

    /**
     * 判断是否为低速网络
     * @param context 上下文
     * @return 是否为低速网络
     */
    fun isLowSpeedNetwork(context: Context): Boolean {
        val networkType = getNetworkType(context)
        
        return when (networkType) {
            NetworkType.MOBILE_2G -> true
            NetworkType.MOBILE_3G -> true
            else -> false
        }
    }

    /**
     * 判断是否需要流量提醒
     * @param context 上下文
     * @return 是否需要流量提醒
     */
    fun shouldShowDataWarning(context: Context): Boolean {
        return isMobileConnected(context) && !isHighSpeedNetwork(context)
    }

    /**
     * 判断是否可以下载大文件
     * @param context 上下文
     * @param fileSize 文件大小（字节）
     * @param threshold 阈值（字节），默认10MB
     * @return 是否可以下载
     */
    fun canDownloadLargeFile(context: Context, fileSize: Long, threshold: Long = 10 * 1024 * 1024): Boolean {
        // 没有网络，不能下载
        if (!isNetworkConnected(context)) return false
        
        // WiFi或以太网，可以下载
        if (isWifiConnected(context) || isEthernetConnected(context)) return true
        
        // 移动网络，根据文件大小判断
        return fileSize <= threshold
    }

    /**
     * 判断是否应该使用低质量图片
     * @param context 上下文
     * @return 是否应该使用低质量图片
     */
    fun shouldUseLowQualityImage(context: Context): Boolean {
        return isLowSpeedNetwork(context)
    }

    /**
     * 判断是否应该预加载歌曲
     * @param context 上下文
     * @return 是否应该预加载
     */
    fun shouldPreloadSong(context: Context): Boolean {
        return isHighSpeedNetwork(context)
    }

    /**
     * 判断是否应该缓存歌词
     * @param context 上下文
     * @return 是否应该缓存歌词
     */
    fun shouldCacheLyrics(context: Context): Boolean {
        return isNetworkConnected(context)
    }

    /**
     * 网络状态摘要
     * @param context 上下文
     * @return 网络状态摘要字符串
     */
    fun getNetworkSummary(context: Context): String {
        if (!isNetworkConnected(context)) {
            return "无网络连接"
        }
        
        val typeName = getNetworkTypeName(context)
        
        if (isWifiConnected(context)) {
            val ssid = getWifiSSID(context) ?: "未知WiFi"
            val strength = getWifiSignalStrengthDescription(context)
            return "$typeName ($ssid) - $strength"
        }
        
        return typeName
    }

    /**
     * 网络质量评估
     * @param context 上下文
     * @return 网络质量等级 (1-5)
     */
    fun getNetworkQuality(context: Context): Int {
        if (!isNetworkConnected(context)) return 0
        
        val networkType = getNetworkType(context)
        
        return when (networkType) {
            NetworkType.WIFI -> {
                val strength = getWifiSignalStrength(context)
                strength + 1 // WiFi信号强度0-4，质量1-5
            }
            NetworkType.ETHERNET -> 5 // 以太网质量最高
            NetworkType.MOBILE_5G -> 4
            NetworkType.MOBILE_4G -> 3
            NetworkType.MOBILE_3G -> 2
            NetworkType.MOBILE_2G -> 1
            else -> 2 // 未知网络假设为中等质量
        }
    }

    /**
     * 网络质量描述
     * @param context 上下文
     * @return 网络质量描述
     */
    fun getNetworkQualityDescription(context: Context): String {
        val quality = getNetworkQuality(context)
        
        return when (quality) {
            0 -> "无网络"
            1 -> "网络质量较差"
            2 -> "网络质量一般"
            3 -> "网络质量良好"
            4 -> "网络质量优秀"
            5 -> "网络质量极佳"
            else -> "未知"
        }
    }
}