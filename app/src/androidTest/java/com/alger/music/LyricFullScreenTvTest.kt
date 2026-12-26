package com.alger.music

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.alger.music.data.model.Lyric
import com.alger.music.data.model.LyricText
import com.alger.music.data.model.WordData
import com.alger.music.ui.components.LyricViewStyle
import com.alger.music.ui.screens.LyricFullScreen
import com.alger.music.ui.theme.AlgerMusicTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalTestApi::class)
class LyricFullScreenTvTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleLyric = Lyric(
        lrcTimeArray = listOf(0L, 5000L, 12000L, 20000L),
        hasWordByWord = true,
        lrcArray = listOf(
            LyricText(
                text = "Oh Lord, I bear this weight",
                trText = "噢 主啊 我身负重担",
                startTime = 0L,
                duration = 5000L
            ),
            LyricText(
                text = "My mom and my daddy, upon me they've placed",
                trText = "父母的期望 压在我肩头",
                startTime = 5000L,
                duration = 7000L,
                hasWordByWord = true,
                words = listOf(
                    WordData("My ", 5000L, 1000L),
                    WordData("mom ", 6000L, 1000L),
                    WordData("and ", 7000L, 1000L),
                    WordData("my daddy, upon me they've placed", 8000L, 4000L)
                )
            ),
            LyricText(
                text = "I have no words to say",
                trText = "我无言以对",
                startTime = 12000L,
                duration = 8000L
            ),
            LyricText(
                text = "It's written there all over my face",
                trText = "情绪都写在脸上",
                startTime = 20000L,
                duration = 8000L
            )
        )
    )

    @Test
    fun tvLyricScreen_displaysCoverHeaderAndBilingualLyrics_withControlsHiddenInitially() {
        assumeTrue("TV flavor only", BuildConfig.IS_TV)

        composeTestRule.setContent {
            AlgerMusicTheme {
                LyricFullScreen(
                    lyric = sampleLyric,
                    currentPosition = 6500L,
                    songTitle = "Sins Of The Father",
                    artistName = "Daniel Caesar/Bon Iver",
                    style = LyricViewStyle.LEFT,
                    coverUrl = "https://example.com/cover.jpg",
                    isPlaying = true
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("专辑封面").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sins Of The Father").assertIsDisplayed()
        composeTestRule.onNodeWithText("Daniel Caesar/Bon Iver").assertIsDisplayed()
        composeTestRule.onNodeWithText("My mom and my daddy, upon me they've placed").assertIsDisplayed()
        composeTestRule.onNodeWithText("父母的期望 压在我肩头").assertIsDisplayed()
        composeTestRule.onNodeWithText("I have no words to say").assertIsDisplayed()
        composeTestRule.onNodeWithText("我无言以对").assertIsDisplayed()

        // TV 默认沉浸展示：底部控制栏与手机端顶栏均不显示
        composeTestRule.onNodeWithContentDescription("关闭").assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription("暂停").assertDoesNotExist()
        composeTestRule.onNodeWithText("双语").assertDoesNotExist()
    }

    @Test
    fun tvLyricScreen_dpadWakeRevealsControlsAndFocusesPlayButton_andCallbacksWork() {
        assumeTrue("TV flavor only", BuildConfig.IS_TV)
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)

        var playPauseCount = 0
        var nextCount = 0
        var prevCount = 0
        var favCount = 0
        var currentStyle by mutableStateOf(LyricViewStyle.LEFT)

        composeTestRule.setContent {
            AlgerMusicTheme {
                LyricFullScreen(
                    lyric = sampleLyric,
                    currentPosition = 6500L,
                    songTitle = "Sins Of The Father",
                    artistName = "Daniel Caesar/Bon Iver",
                    style = currentStyle,
                    coverUrl = null,
                    isFavorite = false,
                    isPlaying = false,
                    onPlayPause = { playPauseCount++ },
                    onNext = { nextCount++ },
                    onPrevious = { prevCount++ },
                    onFavoriteClick = { favCount++ },
                    onStyleChange = { currentStyle = it }
                )
            }
        }

        // 等待初始焦点绑定到根容器
        composeTestRule.waitForIdle()

        // Back 键不应错误唤起控制栏
        composeTestRule.onRoot().performKeyInput { pressKey(Key.Back) }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("播放").assertDoesNotExist()

        // D-pad Center 唤起控制栏，等待进入动画完成并自动聚焦播放按钮
        composeTestRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeTestRule.waitUntil(timeoutMillis = 3000) {
            composeTestRule
                .onAllNodes(hasContentDescription("播放") and isFocused())
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule.onNodeWithText("双语").assertIsDisplayed()
        composeTestRule.onNodeWithText("卡拉OK").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("播放").assertIsDisplayed().assertIsFocused()

        // 交互回调验证
        composeTestRule.onNodeWithContentDescription("播放").performClick()
        composeTestRule.onNodeWithContentDescription("下一首").performClick()
        composeTestRule.onNodeWithContentDescription("上一首").performClick()
        composeTestRule.onNodeWithContentDescription("收藏").performClick()
        composeTestRule.onNodeWithText("卡拉OK").performClick()

        assertEquals(1, playPauseCount)
        assertEquals(1, nextCount)
        assertEquals(1, prevCount)
        assertEquals(1, favCount)
        assertEquals(LyricViewStyle.KARAOKE, currentStyle)
    }

    @Test
    fun tvLyricScreen_emptyLyricAndMissingCover_rendersGracefully() {
        assumeTrue("TV flavor only", BuildConfig.IS_TV)

        composeTestRule.setContent {
            AlgerMusicTheme {
                LyricFullScreen(
                    lyric = null,
                    currentPosition = 0L,
                    songTitle = "纯音乐测试",
                    artistName = "测试歌手",
                    coverUrl = null
                )
            }
        }

        composeTestRule.onNodeWithText("纯音乐测试").assertIsDisplayed()
        composeTestRule.onNodeWithText("测试歌手").assertIsDisplayed()
        composeTestRule.onNodeWithText("暂无歌词").assertIsDisplayed()
        assertTrue(true)
    }
}
