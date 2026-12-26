package com.alger.music.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.alger.music.ui.components.*
import com.alger.music.ui.theme.*
import com.alger.music.ui.tv.tvVerticalDpadFocusIfTv

/**
 * 登录方式类型
 */
enum class LoginType {
    QR_CODE,      // 二维码登录
    PHONE,        // 手机号登录
    COOKIE        // Cookie登录
}

/**
 * 登录页组件
 *
 * @param currentType 当前登录方式
 * @param isLoading 是否加载中
 * @param qrCodeData 二维码数据
 * @param qrMessage 二维码状态提示（等待扫码/已扫码/已过期等）
 * @param errorMessage 登录错误信息
 * @param onTypeChange 登录方式切换回调
 * @param onPhoneLogin 手机号登录回调
 * @param onCookieLogin Cookie登录回调
 * @param onRefreshQrCode 刷新二维码回调
 * @param onNavigateBack 返回回调
 */
@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    currentType: LoginType = LoginType.QR_CODE,
    isLoading: Boolean = false,
    qrCodeData: String? = null,
    qrMessage: String? = null,
    errorMessage: String? = null,
    onTypeChange: (LoginType) -> Unit = {},
    onPhoneLogin: (String, String) -> Unit = { _, _ -> },
    onCookieLogin: (String) -> Unit = {},
    onRefreshQrCode: () -> Unit = {},
    onNavigateBack: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // 顶部标题栏：返回 + 标题
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "登录网易云音乐账号",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 错误提示
        if (errorMessage != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 登录方式选择器
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LoginType.entries.forEach { type ->
                FilterChip(
                    selected = type == currentType,
                    onClick = { onTypeChange(type) },
                    label = {
                        Text(
                            text = type.displayName,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 登录内容
        when (currentType) {
            LoginType.QR_CODE -> {
                QrCodeLoginContent(
                    qrCodeData = qrCodeData,
                    isLoading = isLoading,
                    qrMessage = qrMessage,
                    onRefresh = onRefreshQrCode
                )
            }
            LoginType.PHONE -> {
                PhoneLoginContent(
                    isLoading = isLoading,
                    onLogin = onPhoneLogin
                )
            }
            LoginType.COOKIE -> {
                CookieLoginContent(
                    isLoading = isLoading,
                    onLogin = onCookieLogin
                )
            }
        }
    }
}

/**
 * 扩展 LoginType 显示名称
 */
private val LoginType.displayName: String
    get() = when (this) {
        LoginType.QR_CODE -> "二维码"
        LoginType.PHONE -> "手机号"
        LoginType.COOKIE -> "Cookie"
    }

/**
 * 二维码登录内容组件
 */
@Composable
private fun QrCodeLoginContent(
    qrCodeData: String?,
    isLoading: Boolean,
    qrMessage: String?,
    modifier: Modifier = Modifier,
    onRefresh: () -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isLoading) {
            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (qrCodeData != null) {
            QrCodeDisplay(
                qrCodeData = qrCodeData,
                size = 200,
                title = "扫码登录"
            )
        } else {
            EmptyState(
                type = EmptyStateType.CUSTOM,
                title = "获取二维码失败",
                message = "请点击刷新重新获取",
                icon = Icons.Outlined.QrCode,
                actionText = "刷新",
                onAction = onRefresh
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 扫码状态提示（等待扫码 / 已扫码 / 已过期）
        if (!qrMessage.isNullOrBlank()) {
            val expired = qrMessage.contains("过期")
            Text(
                text = qrMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = if (expired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (expired || qrCodeData == null) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onRefresh) {
                    Text("刷新二维码")
                }
            }
        } else if (qrCodeData != null) {
            Text(
                text = "使用网易云音乐App扫描二维码登录",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 手机号登录内容组件
 */
@Composable
private fun PhoneLoginContent(
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    onLogin: (String, String) -> Unit = { _, _ -> }
) {
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 手机号输入
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("手机号") },
            modifier = Modifier.fillMaxWidth().tvVerticalDpadFocusIfTv(),
            singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone
            ),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Phone,
                    contentDescription = "手机号"
                )
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 密码输入（支持明文切换）
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("密码") },
            modifier = Modifier.fillMaxWidth().tvVerticalDpadFocusIfTv(),
            singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    Icon(
                        imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (showPassword) "隐藏密码" else "显示密码"
                    )
                }
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = "密码"
                )
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 登录按钮
        Button(
            onClick = { onLogin(phone.trim(), password) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading && phone.isNotBlank() && password.isNotBlank(),
            shape = RoundedCornerShape(24.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("登录中...")
            } else {
                Text("登录")
            }
        }
    }
}

/**
 * Cookie登录内容组件
 */
@Composable
private fun CookieLoginContent(
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    onLogin: (String) -> Unit = {}
) {
    var cookie by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cookie输入
        OutlinedTextField(
            value = cookie,
            onValueChange = { cookie = it },
            label = { Text("Cookie") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = false,
            maxLines = 5,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Cookie,
                    contentDescription = "Cookie"
                )
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "从网易云音乐网页版获取Cookie",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 登录按钮
        Button(
            onClick = { onLogin(cookie.trim()) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading && cookie.isNotBlank(),
            shape = RoundedCornerShape(24.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("登录中...")
            } else {
                Text("登录")
            }
        }
    }
}

/**
 * 登录页预览
 */
@Composable
fun LoginScreenPreview() {
    AlgerMusicTheme {
        LoginScreen(
            currentType = LoginType.QR_CODE,
            qrCodeData = "sample_qr_code_data"
        )
    }
}
