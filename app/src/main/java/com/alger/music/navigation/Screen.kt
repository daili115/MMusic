package com.alger.music.navigation

import kotlinx.serialization.Serializable

/**
 * 应用页面路由定义
 * 使用sealed class定义所有页面路由
 */
sealed class Screen {

    /**
     * 首页
     */
    @Serializable
    data object Home : Screen()

    /**
     * 搜索页
     */
    @Serializable
    data object Search : Screen()

    /**
     * 搜索结果页
     * @param keyword 搜索关键词
     */
    @Serializable
    data class SearchResult(val keyword: String) : Screen()

    /**
     * 歌单详情页
     * @param playlistId 歌单ID
     */
    @Serializable
    data class PlaylistDetail(val playlistId: String) : Screen()

    /**
     * 专辑详情页
     * @param albumId 专辑ID
     */
    @Serializable
    data class AlbumDetail(val albumId: String) : Screen()

    /**
     * 歌手详情页
     * @param artistId 歌手ID
     */
    @Serializable
    data class ArtistDetail(val artistId: String) : Screen()

    /**
     * 播放器页
     */
    @Serializable
    data object Player : Screen()

    /**
     * 歌词页
     */
    @Serializable
    data object Lyric : Screen()

    /**
     * 本地音乐页
     */
    @Serializable
    data object LocalMusic : Screen()

    /**
     * 下载管理页
     */
    @Serializable
    data object Download : Screen()

    /**
     * 最近播放页
     */
    @Serializable
    data object RecentPlay : Screen()

    /**
     * 我的收藏页
     */
    @Serializable
    data object Favorite : Screen()

    /**
     * 设置页
     */
    @Serializable
    data object Settings : Screen()

    /**
     * 播放设置页
     */
    @Serializable
    data object PlayerSettings : Screen()

    /**
     * 音质设置页
     */
    @Serializable
    data object QualitySettings : Screen()

    /**
     * 关于页
     */
    @Serializable
    data object About : Screen()

    /**
     * 用户详情页
     * @param userId 用户ID
     */
    @Serializable
    data class UserDetail(val userId: String) : Screen()

    /**
     * 登录页
     */
    @Serializable
    data object Login : Screen()

    /**
     * MV播放页
     * @param mvId MV ID
     */
    @Serializable
    data class MvPlayer(val mvId: String) : Screen()

    /**
     * 每日推荐页
     */
    @Serializable
    data object DailyRecommend : Screen()

    /**
     * 排行榜页
     */
    @Serializable
    data object TopList : Screen()

    /**
     * 电台详情页
     * @param radioId 电台ID
     */
    @Serializable
    data class RadioDetail(val radioId: String) : Screen()

    /**
     * 歌曲评论页
     * @param songId 歌曲ID
     */
    @Serializable
    data class Comments(val songId: String) : Screen()
}

/**
 * 底部导航页面
 */
sealed class BottomNavItem(
    val screen: Screen,
    val label: String,
    val iconRes: String
) {
    data object Home : BottomNavItem(
        screen = Screen.Home,
        label = "首页",
        iconRes = "home"
    )

    data object Search : BottomNavItem(
        screen = Screen.Search,
        label = "发现",
        iconRes = "search"
    )

    data object LocalMusic : BottomNavItem(
        screen = Screen.LocalMusic,
        label = "本地",
        iconRes = "folder"
    )

    data object Settings : BottomNavItem(
        screen = Screen.Settings,
        label = "我的",
        iconRes = "person"
    )
}

/**
 * 获取所有底部导航项
 */
fun getBottomNavItems(): List<BottomNavItem> = listOf(
    BottomNavItem.Home,
    BottomNavItem.Search,
    BottomNavItem.LocalMusic,
    BottomNavItem.Settings
)