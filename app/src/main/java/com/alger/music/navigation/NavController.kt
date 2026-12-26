package com.alger.music.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

/**
 * 导航控制器扩展
 * 提供便捷的导航方法
 */

/**
 * 导航到首页
 */
fun NavHostController.navigateToHome() {
    navigate(Screen.Home) {
        popUpTo(Screen.Home) {
            inclusive = true
        }
        launchSingleTop = true
    }
}

/**
 * 导航到搜索页
 */
fun NavHostController.navigateToSearch() {
    navigate(Screen.Search) {
        launchSingleTop = true
    }
}

/**
 * 导航到搜索结果页
 * @param keyword 搜索关键词
 */
fun NavHostController.navigateToSearchResult(keyword: String) {
    navigate(Screen.SearchResult(keyword)) {
        launchSingleTop = true
    }
}

/**
 * 导航到歌单详情页
 * @param playlistId 歌单ID
 */
fun NavHostController.navigateToPlaylistDetail(playlistId: String) {
    navigate(Screen.PlaylistDetail(playlistId)) {
        launchSingleTop = true
    }
}

/**
 * 导航到专辑详情页
 * @param albumId 专辑ID
 */
fun NavHostController.navigateToAlbumDetail(albumId: String) {
    navigate(Screen.AlbumDetail(albumId)) {
        launchSingleTop = true
    }
}

/**
 * 导航到歌手详情页
 * @param artistId 歌手ID
 */
fun NavHostController.navigateToArtistDetail(artistId: String) {
    navigate(Screen.ArtistDetail(artistId)) {
        launchSingleTop = true
    }
}

/**
 * 导航到播放器页
 */
fun NavHostController.navigateToPlayer() {
    navigate(Screen.Player) {
        launchSingleTop = true
    }
}

/**
 * 导航到歌词页
 */
fun NavHostController.navigateToLyric() {
    navigate(Screen.Lyric) {
        launchSingleTop = true
    }
}

/**
 * 导航到本地音乐页
 */
fun NavHostController.navigateToLocalMusic() {
    navigate(Screen.LocalMusic) {
        launchSingleTop = true
    }
}

/**
 * 导航到下载管理页
 */
fun NavHostController.navigateToDownload() {
    navigate(Screen.Download) {
        launchSingleTop = true
    }
}

/**
 * 导航到最近播放页
 */
fun NavHostController.navigateToRecentPlay() {
    navigate(Screen.RecentPlay) {
        launchSingleTop = true
    }
}

/**
 * 导航到我的收藏页
 */
fun NavHostController.navigateToFavorite() {
    navigate(Screen.Favorite) {
        launchSingleTop = true
    }
}

/**
 * 导航到设置页
 */
fun NavHostController.navigateToSettings() {
    navigate(Screen.Settings) {
        launchSingleTop = true
    }
}

/**
 * 导航到播放设置页
 */
fun NavHostController.navigateToPlayerSettings() {
    navigate(Screen.PlayerSettings) {
        launchSingleTop = true
    }
}

/**
 * 导航到音质设置页
 */
fun NavHostController.navigateToQualitySettings() {
    navigate(Screen.QualitySettings) {
        launchSingleTop = true
    }
}

/**
 * 导航到关于页
 */
fun NavHostController.navigateToAbout() {
    navigate(Screen.About) {
        launchSingleTop = true
    }
}

/**
 * 导航到用户详情页
 * @param userId 用户ID
 */
fun NavHostController.navigateToUserDetail(userId: String) {
    navigate(Screen.UserDetail(userId)) {
        launchSingleTop = true
    }
}

/**
 * 导航到登录页
 */
fun NavHostController.navigateToLogin() {
    navigate(Screen.Login) {
        launchSingleTop = true
    }
}

/**
 * 导航到MV播放页
 * @param mvId MV ID
 */
fun NavHostController.navigateToMvPlayer(mvId: String) {
    navigate(Screen.MvPlayer(mvId)) {
        launchSingleTop = true
    }
}

/**
 * 导航到每日推荐页
 */
fun NavHostController.navigateToDailyRecommend() {
    navigate(Screen.DailyRecommend) {
        launchSingleTop = true
    }
}

/**
 * 导航到排行榜页
 */
fun NavHostController.navigateToTopList() {
    navigate(Screen.TopList) {
        launchSingleTop = true
    }
}

/**
 * 导航到电台详情页
 * @param radioId 电台ID
 */
fun NavHostController.navigateToRadioDetail(radioId: String) {
    navigate(Screen.RadioDetail(radioId)) {
        launchSingleTop = true
    }
}

/**
 * 导航到歌曲评论页
 * @param songId 歌曲ID
 */
fun NavHostController.navigateToComments(songId: String) {
    navigate(Screen.Comments(songId)) {
        launchSingleTop = true
    }
}

/**
 * 返回上一页
 */
fun NavHostController.navigateBack(): Boolean {
    return if (previousBackStackEntry != null) {
        popBackStack()
        true
    } else {
        false
    }
}

/**
 * 返回到首页
 */
fun NavHostController.popToHome() {
    popBackStack(Screen.Home, inclusive = false)
}

/**
 * 清空导航栈并返回首页
 */
fun NavHostController.clearAndNavigateHome() {
    navigate(Screen.Home) {
        popUpTo(0) {
            inclusive = true
        }
        launchSingleTop = true
    }
}

/**
 * 判断当前是否在首页
 */
fun NavHostController.isAtHome(): Boolean {
    return currentBackStackEntry?.destination?.route == Screen.Home::class.qualifiedName
}

/**
 * 获取当前页面路由
 */
fun NavHostController.getCurrentRoute(): String? {
    return currentBackStackEntry?.destination?.route
}

/**
 * 记住导航控制器
 */
@Composable
fun rememberMusicNavController(): MusicNavController {
    val navController = rememberNavController()
    return remember(navController) {
        MusicNavController(navController)
    }
}

/**
 * 导航控制器包装类
 * 提供类型安全的导航方法
 */
class MusicNavController(
    val navController: NavHostController
) {
    /**
     * 导航到指定页面
     */
    fun navigateTo(screen: Screen) {
        navController.navigate(screen) {
            launchSingleTop = true
        }
    }

    /**
     * 导航到指定页面并清除返回栈
     */
    fun navigateAndClearBackStack(screen: Screen) {
        navController.navigate(screen) {
            popUpTo(0) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    /**
     * 导航到指定页面并弹出到指定页面
     */
    fun navigateAndPopUpTo(screen: Screen, popUpTo: Screen, inclusive: Boolean = false) {
        navController.navigate(screen) {
            popUpTo(popUpTo) {
                this.inclusive = inclusive
            }
            launchSingleTop = true
        }
    }

    /**
     * 返回上一页
     */
    fun navigateBack(): Boolean {
        return navController.navigateBack()
    }

    /**
     * 返回到首页
     */
    fun popToHome() {
        navController.popToHome()
    }

    /**
     * 清空导航栈并返回首页
     */
    fun clearAndNavigateHome() {
        navController.clearAndNavigateHome()
    }

    /**
     * 判断当前是否在首页
     */
    fun isAtHome(): Boolean {
        return navController.isAtHome()
    }

    /**
     * 获取当前页面路由
     */
    fun getCurrentRoute(): String? {
        return navController.getCurrentRoute()
    }
}