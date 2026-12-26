package com.alger.music.util

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * 权限工具类
 * 提供存储权限请求、通知权限请求等功能
 */
object PermissionUtils {

    /**
     * 权限类型
     */
    enum class PermissionType {
        STORAGE,          // 存储权限
        NOTIFICATION,     // 通知权限
        BLUETOOTH,        // 蓝牙权限
        CAMERA,           // 相机权限
        RECORD_AUDIO,     // 录音权限
        LOCATION,         // 位置权限
        PHONE_STATE       // 电话状态权限
    }

    /**
     * 权限请求结果
     */
    data class PermissionResult(
        val permissionType: PermissionType,
        val granted: Boolean,
        val shouldShowRationale: Boolean
    )

    /**
     * 存储权限列表
     */
    fun getStoragePermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ 使用新的媒体权限
            arrayOf(
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.READ_MEDIA_IMAGES
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ 使用MANAGE_EXTERNAL_STORAGE或READ_EXTERNAL_STORAGE
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        } else {
            // Android 10及以下
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        }
    }

    /**
     * 通知权限
     */
    fun getNotificationPermission(): String? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.POST_NOTIFICATIONS
        } else {
            null // Android 13以下不需要通知权限
        }
    }

    /**
     * 蓝牙权限列表
     */
    fun getBluetoothPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN
            )
        } else {
            arrayOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN
            )
        }
    }

    /**
     * 相机权限
     */
    fun getCameraPermission(): String {
        return Manifest.permission.CAMERA
    }

    /**
     * 录音权限
     */
    fun getRecordAudioPermission(): String {
        return Manifest.permission.RECORD_AUDIO
    }

    /**
     * 位置权限列表
     */
    fun getLocationPermissions(fine: Boolean = true): Array<String> {
        return if (fine) {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        } else {
            arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    /**
     * 电话状态权限
     */
    fun getPhoneStatePermission(): String {
        return Manifest.permission.READ_PHONE_STATE
    }

    /**
     * 检查权限是否已授予
     * @param context 上下文
     * @param permission 权限名称
     * @return 是否已授予
     */
    fun isPermissionGranted(context: Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * 检查多个权限是否都已授予
     * @param context 上下文
     * @param permissions 权限列表
     * @return 是否都已授予
     */
    fun arePermissionsGranted(context: Context, permissions: Array<String>): Boolean {
        return permissions.all { isPermissionGranted(context, it) }
    }

    /**
     * 检查存储权限是否已授予
     * @param context 上下文
     * @return 是否已授予
     */
    fun isStoragePermissionGranted(context: Context): Boolean {
        val permissions = getStoragePermissions()
        return arePermissionsGranted(context, permissions)
    }

    /**
     * 检查通知权限是否已授予
     * @param context 上下文
     * @return 是否已授予
     */
    fun isNotificationPermissionGranted(context: Context): Boolean {
        val permission = getNotificationPermission()
        return if (permission != null) {
            isPermissionGranted(context, permission)
        } else {
            true // Android 13以下默认已授予
        }
    }

    /**
     * 检查蓝牙权限是否已授予
     * @param context 上下文
     * @return 是否已授予
     */
    fun isBluetoothPermissionGranted(context: Context): Boolean {
        val permissions = getBluetoothPermissions()
        return arePermissionsGranted(context, permissions)
    }

    /**
     * 检查相机权限是否已授予
     * @param context 上下文
     * @return 是否已授予
     */
    fun isCameraPermissionGranted(context: Context): Boolean {
        return isPermissionGranted(context, getCameraPermission())
    }

    /**
     * 检查录音权限是否已授予
     * @param context 上下文
     * @return 是否已授予
     */
    fun isRecordAudioPermissionGranted(context: Context): Boolean {
        return isPermissionGranted(context, getRecordAudioPermission())
    }

    /**
     * 检查位置权限是否已授予
     * @param context 上下文
     * @param fine 是否需要精确位置
     * @return 是否已授予
     */
    fun isLocationPermissionGranted(context: Context, fine: Boolean = true): Boolean {
        val permissions = getLocationPermissions(fine)
        return arePermissionsGranted(context, permissions)
    }

    /**
     * 检查电话状态权限是否已授予
     * @param context 上下文
     * @return 是否已授予
     */
    fun isPhoneStatePermissionGranted(context: Context): Boolean {
        return isPermissionGranted(context, getPhoneStatePermission())
    }

    /**
     * 请求权限
     * @param activity Activity
     * @param permissions 权限列表
     * @param requestCode 请求码
     */
    fun requestPermissions(activity: Activity, permissions: Array<String>, requestCode: Int) {
        ActivityCompat.requestPermissions(activity, permissions, requestCode)
    }

    /**
     * 请求存储权限
     * @param activity Activity
     * @param requestCode 请求码
     */
    fun requestStoragePermission(activity: Activity, requestCode: Int = REQUEST_CODE_STORAGE) {
        val permissions = getStoragePermissions()
        requestPermissions(activity, permissions, requestCode)
    }

    /**
     * 请求通知权限
     * @param activity Activity
     * @param requestCode 请求码
     */
    fun requestNotificationPermission(activity: Activity, requestCode: Int = REQUEST_CODE_NOTIFICATION) {
        val permission = getNotificationPermission()
        if (permission != null) {
            requestPermissions(activity, arrayOf(permission), requestCode)
        }
    }

    /**
     * 请求蓝牙权限
     * @param activity Activity
     * @param requestCode 请求码
     */
    fun requestBluetoothPermission(activity: Activity, requestCode: Int = REQUEST_CODE_BLUETOOTH) {
        val permissions = getBluetoothPermissions()
        requestPermissions(activity, permissions, requestCode)
    }

    /**
     * 请求相机权限
     * @param activity Activity
     * @param requestCode 请求码
     */
    fun requestCameraPermission(activity: Activity, requestCode: Int = REQUEST_CODE_CAMERA) {
        requestPermissions(activity, arrayOf(getCameraPermission()), requestCode)
    }

    /**
     * 请求录音权限
     * @param activity Activity
     * @param requestCode 请求码
     */
    fun requestRecordAudioPermission(activity: Activity, requestCode: Int = REQUEST_CODE_RECORD_AUDIO) {
        requestPermissions(activity, arrayOf(getRecordAudioPermission()), requestCode)
    }

    /**
     * 请求位置权限
     * @param activity Activity
     * @param fine 是否需要精确位置
     * @param requestCode 请求码
     */
    fun requestLocationPermission(activity: Activity, fine: Boolean = true, requestCode: Int = REQUEST_CODE_LOCATION) {
        val permissions = getLocationPermissions(fine)
        requestPermissions(activity, permissions, requestCode)
    }

    /**
     * 请求电话状态权限
     * @param activity Activity
     * @param requestCode 请求码
     */
    fun requestPhoneStatePermission(activity: Activity, requestCode: Int = REQUEST_CODE_PHONE_STATE) {
        requestPermissions(activity, arrayOf(getPhoneStatePermission()), requestCode)
    }

    /**
     * 处理权限请求结果
     * @param requestCode 请求码
     * @param permissions 权限列表
     * @param grantResults 授权结果列表
     * @return 权限请求结果列表
     */
    fun handlePermissionResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ): List<PermissionResult> {
        val results = mutableListOf<PermissionResult>()
        
        for (i in permissions.indices) {
            val granted = grantResults[i] == PackageManager.PERMISSION_GRANTED
            val shouldShowRationale = if (!granted) {
                // 这里需要Activity来判断，暂时设为false
                false
            } else {
                false
            }
            
            val permissionType = getPermissionType(requestCode, permissions[i])
            results.add(PermissionResult(permissionType, granted, shouldShowRationale))
        }
        
        return results
    }

    /**
     * 根据请求码和权限名称获取权限类型
     * @param requestCode 请求码
     * @param permission 权限名称
     * @return 权限类型
     */
    private fun getPermissionType(requestCode: Int, permission: String): PermissionType {
        return when (requestCode) {
            REQUEST_CODE_STORAGE -> PermissionType.STORAGE
            REQUEST_CODE_NOTIFICATION -> PermissionType.NOTIFICATION
            REQUEST_CODE_BLUETOOTH -> PermissionType.BLUETOOTH
            REQUEST_CODE_CAMERA -> PermissionType.CAMERA
            REQUEST_CODE_RECORD_AUDIO -> PermissionType.RECORD_AUDIO
            REQUEST_CODE_LOCATION -> PermissionType.LOCATION
            REQUEST_CODE_PHONE_STATE -> PermissionType.PHONE_STATE
            else -> when (permission) {
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.READ_MEDIA_IMAGES -> PermissionType.STORAGE
                
                Manifest.permission.POST_NOTIFICATIONS -> PermissionType.NOTIFICATION
                
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN -> PermissionType.BLUETOOTH
                
                Manifest.permission.CAMERA -> PermissionType.CAMERA
                
                Manifest.permission.RECORD_AUDIO -> PermissionType.RECORD_AUDIO
                
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION -> PermissionType.LOCATION
                
                Manifest.permission.READ_PHONE_STATE -> PermissionType.PHONE_STATE
                
                else -> PermissionType.STORAGE
            }
        }
    }

    /**
     * 判断是否需要显示权限说明
     * @param activity Activity
     * @param permission 权限名称
     * @return 是否需要显示说明
     */
    fun shouldShowPermissionRationale(activity: Activity, permission: String): Boolean {
        return ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
    }

    /**
     * 获取权限名称（用于显示）
     * @param permissionType 权限类型
     * @return 权限名称
     */
    fun getPermissionDisplayName(permissionType: PermissionType): String {
        return when (permissionType) {
            PermissionType.STORAGE -> "存储权限"
            PermissionType.NOTIFICATION -> "通知权限"
            PermissionType.BLUETOOTH -> "蓝牙权限"
            PermissionType.CAMERA -> "相机权限"
            PermissionType.RECORD_AUDIO -> "录音权限"
            PermissionType.LOCATION -> "位置权限"
            PermissionType.PHONE_STATE -> "电话状态权限"
        }
    }

    /**
     * 获取权限说明（用于显示）
     * @param permissionType 权限类型
     * @return 权限说明
     */
    fun getPermissionDescription(permissionType: PermissionType): String {
        return when (permissionType) {
            PermissionType.STORAGE -> "用于读取和保存音乐文件"
            PermissionType.NOTIFICATION -> "用于显示播放控制和通知"
            PermissionType.BLUETOOTH -> "用于连接蓝牙设备播放音乐"
            PermissionType.CAMERA -> "用于扫描二维码登录"
            PermissionType.RECORD_AUDIO -> "用于录音功能"
            PermissionType.LOCATION -> "用于获取位置信息"
            PermissionType.PHONE_STATE -> "用于处理电话来电时暂停播放"
        }
    }

    /**
     * 获取缺失的权限列表
     * @param context 上下文
     * @param permissions 权限列表
     * @return 缺失的权限列表
     */
    fun getMissingPermissions(context: Context, permissions: Array<String>): Array<String> {
        return permissions.filter { !isPermissionGranted(context, it) }.toTypedArray()
    }

    /**
     * 检查是否有缺失的权限
     * @param context 上下文
     * @param permissions 权限列表
     * @return 是否有缺失的权限
     */
    fun hasMissingPermissions(context: Context, permissions: Array<String>): Boolean {
        return permissions.any { !isPermissionGranted(context, it) }
    }

    /**
     * 获取所有必需权限
     * @return 必需权限列表
     */
    fun getRequiredPermissions(): Array<String> {
        val permissions = mutableListOf<String>()
        
        // 存储权限
        permissions.addAll(getStoragePermissions())
        
        // 通知权限（Android 13+）
        getNotificationPermission()?.let { permissions.add(it) }
        
        // 蓝牙权限（Android 12+）
        permissions.addAll(getBluetoothPermissions())
        
        // 电话状态权限（用于处理来电）
        permissions.add(getPhoneStatePermission())
        
        return permissions.toTypedArray()
    }

    /**
     * 检查所有必需权限是否已授予
     * @param context 上下文
     * @return 是否都已授予
     */
    fun areRequiredPermissionsGranted(context: Context): Boolean {
        val permissions = getRequiredPermissions()
        return arePermissionsGranted(context, permissions)
    }

    /**
     * 请求所有必需权限
     * @param activity Activity
     * @param requestCode 请求码
     */
    fun requestRequiredPermissions(activity: Activity, requestCode: Int = REQUEST_CODE_ALL_REQUIRED) {
        val permissions = getRequiredPermissions()
        val missingPermissions = getMissingPermissions(activity, permissions)
        
        if (missingPermissions.isNotEmpty()) {
            requestPermissions(activity, missingPermissions, requestCode)
        }
    }

    /**
     * 获取未授予的必需权限列表
     * @param context 上下文
     * @return 未授予的权限列表
     */
    fun getMissingRequiredPermissions(context: Context): Array<String> {
        val permissions = getRequiredPermissions()
        return getMissingPermissions(context, permissions)
    }

    /**
     * 权限请求码常量
     */
    const val REQUEST_CODE_STORAGE = 1001
    const val REQUEST_CODE_NOTIFICATION = 1002
    const val REQUEST_CODE_BLUETOOTH = 1003
    const val REQUEST_CODE_CAMERA = 1004
    const val REQUEST_CODE_RECORD_AUDIO = 1005
    const val REQUEST_CODE_LOCATION = 1006
    const val REQUEST_CODE_PHONE_STATE = 1007
    const val REQUEST_CODE_ALL_REQUIRED = 1008

    /**
     * 判断权限请求是否成功
     * @param grantResults 授权结果列表
     * @return 是否全部成功
     */
    fun isPermissionRequestSuccessful(grantResults: IntArray): Boolean {
        return grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }
    }

    /**
     * 获取权限状态摘要
     * @param context 上下文
     * @return 权限状态摘要
     */
    fun getPermissionStatusSummary(context: Context): Map<PermissionType, Boolean> {
        return mapOf(
            PermissionType.STORAGE to isStoragePermissionGranted(context),
            PermissionType.NOTIFICATION to isNotificationPermissionGranted(context),
            PermissionType.BLUETOOTH to isBluetoothPermissionGranted(context),
            PermissionType.CAMERA to isCameraPermissionGranted(context),
            PermissionType.RECORD_AUDIO to isRecordAudioPermissionGranted(context),
            PermissionType.LOCATION to isLocationPermissionGranted(context),
            PermissionType.PHONE_STATE to isPhoneStatePermissionGranted(context)
        )
    }

    /**
     * 获取未授予的权限类型列表
     * @param context 上下文
     * @return 未授予的权限类型列表
     */
    fun getMissingPermissionTypes(context: Context): List<PermissionType> {
        val status = getPermissionStatusSummary(context)
        return status.filter { !it.value }.keys.toList()
    }

    /**
     * 判断是否需要请求权限
     * @param context 上下文
     * @param permissionType 权限类型
     * @return 是否需要请求
     */
    fun needsPermissionRequest(context: Context, permissionType: PermissionType): Boolean {
        return when (permissionType) {
            PermissionType.STORAGE -> !isStoragePermissionGranted(context)
            PermissionType.NOTIFICATION -> !isNotificationPermissionGranted(context)
            PermissionType.BLUETOOTH -> !isBluetoothPermissionGranted(context)
            PermissionType.CAMERA -> !isCameraPermissionGranted(context)
            PermissionType.RECORD_AUDIO -> !isRecordAudioPermissionGranted(context)
            PermissionType.LOCATION -> !isLocationPermissionGranted(context)
            PermissionType.PHONE_STATE -> !isPhoneStatePermissionGranted(context)
        }
    }

    /**
     * 批量检查权限状态
     * @param context 上下文
     * @param permissionTypes 权限类型列表
     * @return 权限状态映射
     */
    fun checkPermissions(context: Context, permissionTypes: List<PermissionType>): Map<PermissionType, Boolean> {
        return permissionTypes.associateWith { type ->
            when (type) {
                PermissionType.STORAGE -> isStoragePermissionGranted(context)
                PermissionType.NOTIFICATION -> isNotificationPermissionGranted(context)
                PermissionType.BLUETOOTH -> isBluetoothPermissionGranted(context)
                PermissionType.CAMERA -> isCameraPermissionGranted(context)
                PermissionType.RECORD_AUDIO -> isRecordAudioPermissionGranted(context)
                PermissionType.LOCATION -> isLocationPermissionGranted(context)
                PermissionType.PHONE_STATE -> isPhoneStatePermissionGranted(context)
            }
        }
    }

    /**
     * 获取权限请求建议（根据功能需求）
     * @param context 上下文
     * @return 建议请求的权限类型列表
     */
    fun getRecommendedPermissionRequests(context: Context): List<PermissionType> {
        val recommendations = mutableListOf<PermissionType>()
        
        // 存储权限是必需的
        if (!isStoragePermissionGranted(context)) {
            recommendations.add(PermissionType.STORAGE)
        }
        
        // 通知权限建议授予
        if (!isNotificationPermissionGranted(context)) {
            recommendations.add(PermissionType.NOTIFICATION)
        }
        
        // 蓝牙权限建议授予
        if (!isBluetoothPermissionGranted(context)) {
            recommendations.add(PermissionType.BLUETOOTH)
        }
        
        // 电话状态权限建议授予（用于处理来电）
        if (!isPhoneStatePermissionGranted(context)) {
            recommendations.add(PermissionType.PHONE_STATE)
        }
        
        return recommendations
    }

    /**
     * 权限重要性等级
     */
    enum class PermissionImportance {
        REQUIRED,    // 必需权限
        RECOMMENDED, // 建议权限
        OPTIONAL     // 可选权限
    }

    /**
     * 获取权限重要性
     * @param permissionType 权限类型
     * @return 重要性等级
     */
    fun getPermissionImportance(permissionType: PermissionType): PermissionImportance {
        return when (permissionType) {
            PermissionType.STORAGE -> PermissionImportance.REQUIRED
            PermissionType.NOTIFICATION -> PermissionImportance.RECOMMENDED
            PermissionType.BLUETOOTH -> PermissionImportance.RECOMMENDED
            PermissionType.CAMERA -> PermissionImportance.OPTIONAL
            PermissionType.RECORD_AUDIO -> PermissionImportance.OPTIONAL
            PermissionType.LOCATION -> PermissionImportance.OPTIONAL
            PermissionType.PHONE_STATE -> PermissionImportance.RECOMMENDED
        }
    }

    /**
     * 判断是否可以继续使用应用（即使某些权限未授予）
     * @param context 上下文
     * @return 是否可以继续使用
     */
    fun canContinueUsingApp(context: Context): Boolean {
        // 只有必需权限未授予时才不能继续使用
        val requiredPermissions = listOf(PermissionType.STORAGE)
        return requiredPermissions.all { 
            when (it) {
                PermissionType.STORAGE -> isStoragePermissionGranted(context)
                else -> true
            }
        }
    }

    /**
     * 获取权限拒绝后的提示信息
     * @param permissionType 权限类型
     * @return 提示信息
     */
    fun getPermissionDeniedMessage(permissionType: PermissionType): String {
        return when (permissionType) {
            PermissionType.STORAGE -> "存储权限被拒绝，无法读取和保存音乐文件"
            PermissionType.NOTIFICATION -> "通知权限被拒绝，无法显示播放控制通知"
            PermissionType.BLUETOOTH -> "蓝牙权限被拒绝，无法连接蓝牙设备"
            PermissionType.CAMERA -> "相机权限被拒绝，无法使用扫码功能"
            PermissionType.RECORD_AUDIO -> "录音权限被拒绝，无法使用录音功能"
            PermissionType.LOCATION -> "位置权限被拒绝，无法获取位置信息"
            PermissionType.PHONE_STATE -> "电话状态权限被拒绝，来电时可能无法自动暂停播放"
        }
    }

    /**
     * 获取权限永久拒绝后的提示信息
     * @param permissionType 权限类型
     * @return 提示信息
     */
    fun getPermissionPermanentlyDeniedMessage(permissionType: PermissionType): String {
        val baseMessage = getPermissionDeniedMessage(permissionType)
        return "$baseMessage。请在系统设置中手动授予权限。"
    }
}