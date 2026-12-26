package com.alger.music.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.alger.music.ui.theme.*

/**
 * 二维码扫描组件
 *
 * @param onQrCodeScanned 二维码扫描回调
 * @param onCancel 取消回调
 */
@Composable
fun QrCodeScanner(
    modifier: Modifier = Modifier,
    onQrCodeScanned: (String) -> Unit = {},
    onCancel: () -> Unit = {}
) {
    // 注意：实际二维码扫描需要使用 CameraX 或 ML Kit
    // 这里提供组件框架，实际实现需要添加相机权限和扫描逻辑

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 扫描框占位
            Surface(
                modifier = Modifier
                    .size(200.dp)
                    .padding(16.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "扫描框",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "将二维码放入框内扫描",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 取消按钮
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                Text("取消扫描")
            }
        }
    }
}

/**
 * 二维码显示组件
 *
 * @param qrCodeData 二维码数据
 * @param size 二维码大小
 */
@Composable
fun QrCodeDisplay(
    qrCodeData: String,
    modifier: Modifier = Modifier,
    size: Int = 200,
    title: String? = null
) {
    // 支持 data:image/png;base64,... 格式，解码为位图显示
    val imageBitmap = remember(qrCodeData) {
        val base64 = qrCodeData.substringAfter("base64,", "")
        if (base64.isNotEmpty()) {
            runCatching {
                val bytes = android.util.Base64.decode(base64, android.util.Base64.DEFAULT)
                android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
        } else null
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 标题
        if (!title.isNullOrBlank()) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        Surface(
            modifier = Modifier.size(size.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = "登录二维码",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = "二维码",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * 二维码扫描对话框组件
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrCodeScannerDialog(
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    onQrCodeScanned: (String) -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    if (isVisible) {
        AlertDialog(
            onDismissRequest = onDismiss,
            modifier = modifier
        ) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "扫描二维码登录",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    QrCodeScanner(
                        onQrCodeScanned = onQrCodeScanned,
                        onCancel = onDismiss
                    )
                }
            }
        }
    }
}

/**
 * 二维码预览
 */
@Composable
fun QrCodeScannerPreview() {
    AlgerMusicTheme {
        QrCodeScanner(
            onQrCodeScanned = {},
            onCancel = {}
        )
    }
}