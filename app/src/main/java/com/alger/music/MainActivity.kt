package com.alger.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.navigation.compose.rememberNavController
import com.alger.music.navigation.MainNavGraph
import com.alger.music.ui.theme.AlgerMusicTheme
import com.alger.music.ui.tv.TvFocusIndication
import com.alger.music.util.AppSettings
import com.alger.music.util.SettingsManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 应用主Activity
 * 使用Hilt注入，配置Compose内容和导航
 */
@AndroidEntryPoint
@UnstableApi
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsManager: SettingsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 启用边到边显示
        enableEdgeToEdge()

        // 设置内容
        setContent {
            // 读取主题模式设置（跟随系统/浅色/深色），设置页切换后即时生效
            val settings by settingsManager.settingsFlow
                .collectAsStateWithLifecycle(initialValue = AppSettings())

            AlgerMusicTheme(
                themeMode = settings.themeMode,
                serifEnglish = settings.useSerifFont
            ) {
                val content: @Composable () -> Unit = {
                    // 主界面
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        MainContent()
                    }
                }

                if (BuildConfig.IS_TV) {
                    // 电视版：用描边焦点高亮替换默认水波纹，方便遥控器操作
                    val tvAccent = MaterialTheme.colorScheme.primary
                    val focusIndication = remember(tvAccent) {
                        TvFocusIndication(tvAccent)
                    }
                    CompositionLocalProvider(
                        LocalIndication provides focusIndication,
                        content = content
                    )
                } else {
                    content()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // 恢复播放器由播放控制中枢管理，此处不强制恢复
    }
}

/**
 * 主内容组件
 * 包含导航、底部导航栏与迷你播放栏
 */
@Composable
@UnstableApi
private fun MainContent() {
    val navController = rememberNavController()
    val context = LocalContext.current

    // 处理系统返回键
    BackHandler {
        if (navController.previousBackStackEntry != null) {
            navController.popBackStack()
        } else {
            // 如果在首页，最小化应用而不是退出
            (context as? ComponentActivity)?.moveTaskToBack(true)
        }
    }

    // 主导航图（内含底部导航栏与迷你播放栏）
    MainNavGraph(
        navController = navController,
        modifier = Modifier.fillMaxSize()
    )
}
