package com.alger.music.navigation

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.toRoute
import com.alger.music.BuildConfig
import com.alger.music.player.PlayerState
import com.alger.music.ui.components.ExpressiveNavigationBar
import com.alger.music.ui.components.MiniPlayer
import com.alger.music.ui.components.NavItemSpec
import com.alger.music.ui.screens.AboutScreen
import com.alger.music.ui.screens.AlbumDetailScreen
import com.alger.music.ui.screens.ArtistDetailScreen
import com.alger.music.ui.screens.CommentsScreen
import com.alger.music.ui.screens.DailyRecommendScreen
import com.alger.music.ui.screens.DownloadScreen
import com.alger.music.ui.screens.FavoriteScreen
import com.alger.music.ui.screens.HomeScreen
import com.alger.music.ui.screens.LocalMusicScreen
import com.alger.music.ui.screens.LoginScreen
import com.alger.music.ui.screens.LyricScreen
import com.alger.music.ui.screens.MvPlayerScreen
import com.alger.music.ui.screens.PlayerScreen
import com.alger.music.ui.screens.PlaylistDetailScreen
import com.alger.music.ui.screens.QualitySettingsScreen
import com.alger.music.ui.screens.RadioDetailScreen
import com.alger.music.ui.screens.PlayerSettingsScreen
import com.alger.music.ui.screens.RecentPlayScreen
import com.alger.music.ui.screens.SearchResultScreen
import com.alger.music.ui.screens.SearchScreen
import com.alger.music.ui.screens.SettingsScreen
import com.alger.music.ui.screens.TopListScreen
import com.alger.music.ui.screens.UserDetailScreen
import com.alger.music.ui.viewmodel.AlbumDetailViewModel
import com.alger.music.ui.viewmodel.ArtistDetailViewModel
import com.alger.music.ui.viewmodel.CommentsViewModel
import com.alger.music.ui.viewmodel.DailyRecommendViewModel
import com.alger.music.ui.viewmodel.DownloadViewModel
import com.alger.music.ui.viewmodel.FavoriteViewModel
import com.alger.music.ui.viewmodel.HomeViewModel
import com.alger.music.ui.viewmodel.LocalMusicViewModel
import com.alger.music.ui.viewmodel.LoginViewModel
import com.alger.music.ui.viewmodel.MvPlayerViewModel
import com.alger.music.ui.viewmodel.PlayerViewModel
import com.alger.music.ui.viewmodel.PlaylistDetailViewModel
import com.alger.music.ui.viewmodel.RadioDetailViewModel
import com.alger.music.ui.viewmodel.RecentPlayViewModel
import com.alger.music.ui.viewmodel.SearchResultViewModel
import com.alger.music.ui.viewmodel.SearchViewModel
import com.alger.music.ui.viewmodel.TopListViewModel
import com.alger.music.ui.viewmodel.UserDetailViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * 应用导航图定义
 * 包含所有页面路由配置
 */

/**
 * 底部导航项定义
 */
private data class TopLevelDestination(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelDestinations = listOf(
    TopLevelDestination(Screen.Home, "首页", Icons.Filled.Home, Icons.Outlined.Home),
    // 上游手机版此 tab 即搜索页；电视版四宫格已有"在线搜索"，label 用"搜索"避免与"发现"语义混淆
    TopLevelDestination(Screen.Search, if (BuildConfig.IS_TV) "搜索" else "发现", Icons.Filled.Search, Icons.Outlined.Search),
    TopLevelDestination(Screen.LocalMusic, "本地", Icons.Filled.LibraryMusic, Icons.Outlined.LibraryMusic),
    TopLevelDestination(Screen.Settings, "我的", Icons.Filled.Person, Icons.Outlined.Person)
)

/**
 * 主导航图（带底部导航与迷你播放栏）
 */
@Composable
fun MainNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = topLevelDestinations.any { it.screen::class.qualifiedName == currentRoute }
    val showPlayerUi = currentRoute != Screen.Player::class.qualifiedName &&
            currentRoute != Screen.Lyric::class.qualifiedName &&
            currentRoute != Screen.MvPlayer::class.qualifiedName

    val playerViewModel: PlayerViewModel = hiltViewModel()

    // 电视版：遥控器误触返回键在首页会直接退出应用（后台还在放歌，但界面消失，体验突兀）。
    // 顶级页面拦截 BACK，要求 2 秒内连按两次才退出；子页面（详情/播放页/歌词页）仍逐级返回。
    if (BuildConfig.IS_TV) {
        val context = LocalContext.current
        var lastBackAt by remember { mutableLongStateOf(0L) }
        BackHandler(enabled = isTopLevel) {
            val now = System.currentTimeMillis()
            if (now - lastBackAt < 2000L) {
                (context as? Activity)?.finish()
            } else {
                Toast.makeText(context, "再按一次返回键退出应用", Toast.LENGTH_SHORT).show()
                lastBackAt = now
            }
        }
    }


    // 播放进度每 100ms 更新一次。如果在 Scaffold 这一层订阅完整的 PlayerState，
    // 会让整个页面（包括正在滑动的列表）以 10Hz 反复重组，造成滑动卡顿。
    // 这里只订阅低频状态：进度字段清零后做 distinctUntilChanged，几乎不再发射。
    val miniPlayerState by remember(playerViewModel) {
        playerViewModel.playerState
            .map { it.copy(currentPosition = 0L, bufferedPosition = 0L) }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = PlayerState())

    Scaffold(
        modifier = modifier,
        bottomBar = {
            // 底部导航（仅顶级页面显示）— M3 Expressive 弹性药丸导航
            if (isTopLevel) {
                val selectedIndex = topLevelDestinations.indexOfFirst {
                    it.screen::class.qualifiedName == currentRoute
                }.coerceAtLeast(0)
                ExpressiveNavigationBar(
                    items = topLevelDestinations.map {
                        NavItemSpec(it.label, it.selectedIcon, it.unselectedIcon)
                    },
                    selectedIndex = selectedIndex,
                    onItemSelect = { index ->
                        navController.navigateToTopLevel(topLevelDestinations[index].screen)
                    }
                )
            }
        }
    ) { innerPadding ->
        // 悬浮胶囊底部留白：列表内容不被悬浮胶囊遮挡
        // 顶级页面 Box 已被导航栏 innerPadding 顶开；子页面需自行加上系统导航条高度
        val floatSpacerHeight = if (isTopLevel) {
            80.dp
        } else {
            80.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            MusicNavGraph(
                navController = navController,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (miniPlayerState.currentSong != null && showPlayerUi) {
                            Modifier.padding(bottom = floatSpacerHeight)
                        } else {
                            Modifier
                        }
                    )
            )

            // 悬浮迷你播放器：独立药丸悬浮在页面内容之上、底部导航上方
            if (miniPlayerState.currentSong != null && showPlayerUi) {
                MiniPlayer(
                    playerState = miniPlayerState,
                    onPlayPause = { playerViewModel.togglePlayPause() },
                    onNext = { playerViewModel.playNext() },
                    onExpand = { navController.navigateToPlayer() },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        // 顶级页面：Box 已被导航栏顶开；子页面：自行避开系统导航条
                        .then(
                            if (isTopLevel) Modifier else Modifier.navigationBarsPadding()
                        )
                        // 四周留出明显间隙，呈现"漂浮在屏幕上"的悬浮感
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                )
            }
        }
    }
}

/**
 * 切换顶级页面（复用已有栈，避免重复创建）
 */
private fun NavHostController.navigateToTopLevel(screen: Screen) {
    navigate(screen) {
        popUpTo(Screen.Home) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * 主导航图
 */
@Composable
fun MusicNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: Screen = Screen.Home
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        // MD3 Expressive 弹性转场：弹簧驱动的位移 + 淡入淡出
        enterTransition = {
            fadeIn(animationSpec = tween(240)) +
                    slideInHorizontally(
                        animationSpec = spring(
                            dampingRatio = 0.9f,
                            stiffness = 500f
                        )
                    ) { it / 7 }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(200))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(240))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(200)) +
                    slideOutHorizontally(
                        animationSpec = spring(
                            dampingRatio = 0.9f,
                            stiffness = 500f
                        )
                    ) { it / 7 }
        }
    ) {
        // ==================== 主要页面 ====================

        // 首页
        composable<Screen.Home> {
            val viewModel: HomeViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            HomeScreen(
                banners = uiState.banners,
                playlists = uiState.playlists,
                newSongs = uiState.newSongs,
                hotArtists = uiState.hotArtists,
                isLoading = uiState.isLoading,
                onBannerClick = { banner ->
                    banner.song?.let { song -> viewModel.playSong(song) }
                },
                onPlaylistClick = { playlist ->
                    navController.navigateToPlaylistDetail(playlist.id.toString())
                },
                onSongClick = { song -> viewModel.playSong(song) },
                onArtistClick = { artist ->
                    navController.navigateToArtistDetail(artist.id.toString())
                },
                onRefresh = { viewModel.load() },
                onNavigateToDailyRecommend = { navController.navigateToDailyRecommend() },
                onNavigateToTopList = { navController.navigateToTopList() },
                onNavigateToPersonalFm = { viewModel.playPersonalFM() },
                onNavigateToSearch = { navController.navigateToSearch() }
            )
        }

        // 搜索页
        composable<Screen.Search> {
            val viewModel: SearchViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            SearchScreen(
                hotSearches = uiState.hotSearches,
                searchHistory = uiState.searchHistory,
                isLoading = uiState.isLoading,
                onSearch = { keyword ->
                    if (keyword.isNotBlank()) {
                        navController.navigateToSearchResult(keyword)
                    }
                },
                onHotSearchClick = { hotSearch ->
                    navController.navigateToSearchResult(hotSearch.searchWord)
                },
                onHistoryClick = { keyword ->
                    navController.navigateToSearchResult(keyword)
                },
                onClearHistory = { viewModel.clearHistory() },
                onRemoveHistory = { keyword -> viewModel.removeHistory(keyword) }
            )
        }

        // 搜索结果页
        composable<Screen.SearchResult> { backStackEntry ->
            val route: Screen.SearchResult = backStackEntry.toRoute()
            val viewModel: SearchResultViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            SearchResultScreen(
                searchResult = uiState.searchResult,
                currentType = uiState.currentType,
                isLoading = uiState.isLoading,
                onTypeChange = { type -> viewModel.changeType(type) },
                onSongClick = { song -> viewModel.playSong(song) },
                onArtistClick = { artist ->
                    navController.navigateToArtistDetail(artist.id.toString())
                },
                onAlbumClick = { album ->
                    navController.navigateToAlbumDetail(album.id.toString())
                },
                onPlaylistClick = { playlist ->
                    navController.navigateToPlaylistDetail(playlist.id.toString())
                }
            )
        }

        // ==================== 歌单/专辑/歌手详情页 ====================

        // 歌单详情页
        composable<Screen.PlaylistDetail> { backStackEntry ->
            val route: Screen.PlaylistDetail = backStackEntry.toRoute()
            val viewModel: PlaylistDetailViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            PlaylistDetailScreen(
                playlist = uiState.playlist,
                isLoading = uiState.isLoading,
                onPlayAll = { viewModel.playAll() },
                onSongClick = { song -> viewModel.playSong(song) }
            )
        }

        // 专辑详情页
        composable<Screen.AlbumDetail> { backStackEntry ->
            val route: Screen.AlbumDetail = backStackEntry.toRoute()
            val viewModel: AlbumDetailViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            AlbumDetailScreen(
                album = uiState.album,
                isLoading = uiState.isLoading,
                onPlayAll = { viewModel.playAll() },
                onSongClick = { song -> viewModel.playSong(song) }
            )
        }

        // 歌手详情页
        composable<Screen.ArtistDetail> { backStackEntry ->
            val route: Screen.ArtistDetail = backStackEntry.toRoute()
            val viewModel: ArtistDetailViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            ArtistDetailScreen(
                artist = uiState.artist,
                topSongs = uiState.topSongs,
                albums = uiState.albums,
                isLoading = uiState.isLoading,
                onPlayAll = { viewModel.playAll() },
                onSongClick = { song -> viewModel.playSong(song) },
                onAlbumClick = { album ->
                    navController.navigateToAlbumDetail(album.id.toString())
                },
                onFollowClick = { viewModel.toggleFollow() }
            )
        }

        // ==================== 播放器相关页面 ====================

        // 播放器页
        composable<Screen.Player> {
            PlayerScreen(
                onNavigateBack = { navController.navigateBack() },
                onNavigateToLyric = { navController.navigateToLyric() },
                onNavigateToComments = { songId ->
                    navController.navigateToComments(songId.toString())
                },
                onNavigateToArtist = { artistId ->
                    navController.navigateToArtistDetail(artistId)
                }
            )
        }

        // 歌曲评论页
        composable<Screen.Comments> {
            CommentsScreen(
                onNavigateBack = { navController.navigateBack() }
            )
        }

        // 歌词页
        composable<Screen.Lyric> {
            LyricScreen(
                onNavigateBack = { navController.navigateBack() },
                onNavigateToArtist = { artistId ->
                    navController.navigateToArtistDetail(artistId)
                }
            )
        }

        // ==================== 本地音乐页 ====================

        // 本地音乐页
        composable<Screen.LocalMusic> {
            val viewModel: LocalMusicViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            LocalMusicScreen(
                localSongs = uiState.localSongs,
                isLoading = uiState.isLoading,
                onSongClick = { song -> viewModel.playSong(song) },
                onPlayAll = { viewModel.playAll() },
                onScan = { viewModel.scan() }
            )
        }

        // ==================== 下载管理页 ====================

        // 下载管理页
        composable<Screen.Download> {
            val viewModel: DownloadViewModel = hiltViewModel()
            val downloads by viewModel.downloads.collectAsStateWithLifecycle()
            DownloadScreen(
                downloads = downloads,
                onSongClick = { info -> viewModel.playSong(info) },
                onPause = { info -> viewModel.pause(info) },
                onResume = { info -> viewModel.resume(info) },
                onCancel = { info -> viewModel.cancel(info) },
                onRetry = { info -> viewModel.retry(info) },
                onClearCompleted = { viewModel.clearCompleted() }
            )
        }

        // ==================== 最近播放/收藏页 ====================

        // 最近播放页
        composable<Screen.RecentPlay> {
            val viewModel: RecentPlayViewModel = hiltViewModel()
            RecentPlayScreen(
                onNavigateBack = { navController.navigateBack() },
                onNavigateToPlayer = { navController.navigateToPlayer() },
                viewModel = viewModel
            )
        }

        // 我的收藏页
        composable<Screen.Favorite> {
            val viewModel: FavoriteViewModel = hiltViewModel()
            val favoriteSongs by viewModel.favoriteSongs.collectAsStateWithLifecycle()
            FavoriteScreen(
                favoriteSongs = favoriteSongs,
                onNavigateBack = { navController.navigateBack() },
                onSongClick = { song -> viewModel.playSong(song) },
                onPlayAll = { viewModel.playAll() },
                onRemoveFavorite = { song -> viewModel.removeFavorite(song) }
            )
        }

        // ==================== 设置相关页面 ====================

        // 设置页
        composable<Screen.Settings> {
            SettingsScreen(
                onAbout = { navController.navigateToAbout() },
                onNavigateToLogin = { navController.navigateToLogin() },
                onNavigateToPlayerSettings = { navController.navigateToPlayerSettings() },
                onNavigateToQualitySettings = { navController.navigateToQualitySettings() },
                onNavigateToRecentPlay = { navController.navigateToRecentPlay() },
                onNavigateToFavorite = { navController.navigateToFavorite() }
            )
        }

        // 播放设置页
        composable<Screen.PlayerSettings> {
            PlayerSettingsScreen(
                onNavigateBack = { navController.navigateBack() }
            )
        }

        // 音质设置页
        composable<Screen.QualitySettings> {
            QualitySettingsScreen(
                onNavigateBack = { navController.navigateBack() }
            )
        }

        // 关于页
        composable<Screen.About> {
            AboutScreen(
                onNavigateBack = { navController.navigateBack() }
            )
        }

        // ==================== 用户相关页面 ====================

        // 用户详情页
        composable<Screen.UserDetail> { backStackEntry ->
            val route: Screen.UserDetail = backStackEntry.toRoute()
            val viewModel: UserDetailViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            UserDetailScreen(
                userDetail = uiState.userDetail,
                playlists = uiState.playlists,
                isLoading = uiState.isLoading,
                onPlaylistClick = { playlist ->
                    navController.navigateToPlaylistDetail(playlist.id.toString())
                }
            )
        }

        // 登录页
        composable<Screen.Login> {
            val viewModel: LoginViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            // 登录成功后返回上一页
            androidx.compose.runtime.LaunchedEffect(uiState.loginSuccess) {
                if (uiState.loginSuccess) {
                    navController.navigateBack()
                }
            }

            LoginScreen(
                currentType = uiState.currentType,
                isLoading = uiState.isLoading,
                qrCodeData = uiState.qrCodeData,
                qrMessage = uiState.qrMessage,
                errorMessage = uiState.errorMessage,
                onTypeChange = { type -> viewModel.changeType(type) },
                onPhoneLogin = { phone, password -> viewModel.loginByPhone(phone, password) },
                onCookieLogin = { cookie -> viewModel.loginByCookie(cookie) },
                onRefreshQrCode = { viewModel.refreshQrCode() },
                onNavigateBack = { navController.navigateBack() }
            )
        }

        // ==================== MV播放页 ====================

        // MV播放页
        composable<Screen.MvPlayer> { backStackEntry ->
            val route: Screen.MvPlayer = backStackEntry.toRoute()
            MvPlayerScreen(
                mvId = route.mvId,
                onNavigateBack = { navController.navigateBack() }
            )
        }

        // ==================== 推荐相关页面 ====================

        // 每日推荐页
        composable<Screen.DailyRecommend> {
            DailyRecommendScreen(
                onNavigateBack = { navController.navigateBack() },
                onNavigateToPlayer = { navController.navigateToPlayer() }
            )
        }

        // 排行榜页
        composable<Screen.TopList> {
            val viewModel: TopListViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            TopListScreen(
                topLists = uiState.topLists,
                isLoading = uiState.isLoading,
                onTopListClick = { playlist ->
                    navController.navigateToPlaylistDetail(playlist.id.toString())
                }
            )
        }

        // 电台详情页
        composable<Screen.RadioDetail> { backStackEntry ->
            val route: Screen.RadioDetail = backStackEntry.toRoute()
            val viewModel: RadioDetailViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            RadioDetailScreen(
                radio = uiState.radio,
                programs = uiState.programs,
                isLoading = uiState.isLoading
            )
        }
    }
}
