package com.alger.music.player

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.media3.common.*
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionToken
import com.alger.music.player.model.Song
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.concurrent.CopyOnWriteArrayList

/**
 * 音乐播放器核心类（单例）
 * 使用Media3 ExoPlayer实现
 */
@UnstableApi
class MusicPlayer private constructor(
    private val context: Context,
    private val exoPlayer: ExoPlayer
) {

    companion object {
        @Volatile
        private var instance: MusicPlayer? = null

        @UnstableApi
        fun getInstance(context: Context, exoPlayer: ExoPlayer? = null): MusicPlayer {
            return instance ?: synchronized(this) {
                instance ?: MusicPlayer(
                    context.applicationContext,
                    exoPlayer ?: ExoPlayer.Builder(context.applicationContext).build()
                ).also { instance = it }
            }
        }

        // 播放速度范围
        const val MIN_PLAYBACK_RATE = 0.5f
        const val MAX_PLAYBACK_RATE = 2.0f
        
        // 重试次数
        private const val MAX_RETRY_COUNT = 3
        private const val RETRY_DELAY_MS = 1000L
    }

    // 数据源工厂
    private val dataSourceFactory: DataSource.Factory by lazy {
        DefaultDataSource.Factory(context)
    }

    // MediaSession管理器
    private val mediaSessionManager: MediaSessionManager by lazy {
        MediaSessionManager(context, exoPlayer)
    }

    // 音频焦点管理器
    private val audioFocusManager: AudioFocusManager by lazy {
        AudioFocusManager(context)
    }

    // 播放状态流
    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    // 播放列表
    private var playList: MutableList<Song> = mutableListOf()
    
    // 随机播放列表（用于随机模式）
    private var shuffledIndices: MutableList<Int> = mutableListOf()
    
    // 当前播放索引
    private var currentIndex: Int = -1
    
    // 播放模式
    private var playMode: PlayMode = PlayMode.SEQUENCE
    
    // 监听器列表
    private val listeners: CopyOnWriteArrayList<PlayerListener> = CopyOnWriteArrayList()
    
    // 协程作用域
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    // 位置更新任务
    private var positionUpdateJob: Job? = null
    
    // 重试计数
    private var retryCount = 0
    
    // 是否预加载下一首
    private var isPreloadingNext = false
    
    // 当前歌曲的封面图
    private var currentArtwork: Bitmap? = null

    // 睡眠定时器
    private var sleepTimerJob: Job? = null

    // 播放链接解析器（由外层注入，用于按需解析无 url 的歌曲）
    var urlResolver: (suspend (Song) -> String?)? = null

    // 播放器事件监听器
    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_READY -> {
                    updateState { it.copy(isLoading = false) }
                    notifyLoadingChanged(false)
                    retryCount = 0
                }
                Player.STATE_BUFFERING -> {
                    updateState { it.copy(isLoading = true) }
                    notifyLoadingChanged(true)
                }
                Player.STATE_ENDED -> {
                    onPlaybackCompleted()
                }
                Player.STATE_IDLE -> {
                    // 播放器空闲
                }
            }
            mediaSessionManager.updatePlaybackState()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            updateState { it.copy(isPlaying = isPlaying) }
            notifyPlayStateChanged(isPlaying)
            mediaSessionManager.updatePlaybackState()
            
            if (isPlaying) {
                startPositionUpdates()
            } else {
                stopPositionUpdates()
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            handleError(error)
        }

        override fun onPositionDiscontinuity(
            oldPosition: Player.PositionInfo,
            newPosition: Player.PositionInfo,
            reason: Int
        ) {
            if (reason == Player.DISCONTINUITY_REASON_SEEK) {
                notifyPositionChanged(newPosition.positionMs, getDuration())
            }
        }

        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
            updateState { it.copy(playbackRate = playbackParameters.speed) }
            notifyPlaybackRateChanged(playbackParameters.speed)
        }
    }

    // 音频焦点监听器
    private val audioFocusListener = object : AudioFocusManager.AudioFocusChangeListener {
        override fun onAudioFocusGain() {
            // 恢复播放
            if (_playerState.value.isPlaying) {
                exoPlayer.volume = _playerState.value.volume
            }
        }

        override fun onAudioFocusLoss(type: AudioFocusManager.FocusLossType) {
            when (type) {
                AudioFocusManager.FocusLossType.TRANSIENT_CAN_DUCK -> {
                    // 降低音量
                    exoPlayer.volume = _playerState.value.volume * 0.3f
                }
                AudioFocusManager.FocusLossType.TRANSIENT -> {
                    // 暂停播放
                    pause()
                }
                AudioFocusManager.FocusLossType.PERMANENT -> {
                    // 停止播放
                    pause()
                }
                AudioFocusManager.FocusLossType.NONE -> {
                    // 无操作
                }
            }
        }
    }

    // MediaSession回调
    private val mediaControlCallback = object : MediaSessionManager.MediaControlCallback {
        override fun onPlay() {
            resume()
        }

        override fun onPause() {
            pause()
        }

        override fun onSkipToNext() {
            playNext()
        }

        override fun onSkipToPrevious() {
            playPrevious()
        }

        override fun onStop() {
            stop()
        }

        override fun onSeekTo(position: Long) {
            seekTo(position)
        }

        override fun onSetRepeatMode(repeatMode: Int) {
            when (repeatMode) {
                Player.REPEAT_MODE_OFF -> setPlayMode(PlayMode.SEQUENCE)
                Player.REPEAT_MODE_ONE -> setPlayMode(PlayMode.SINGLE_LOOP)
                Player.REPEAT_MODE_ALL -> setPlayMode(PlayMode.LIST_LOOP)
            }
        }

        override fun onSetShuffleMode(enabled: Boolean) {
            setPlayMode(if (enabled) PlayMode.RANDOM else PlayMode.SEQUENCE)
        }
    }

    init {
        // 添加播放器监听器
        exoPlayer.addListener(playerListener)
        
        // 初始化音频焦点监听
        audioFocusManager.onAudioFocusChangeListener = audioFocusListener
        
        // 初始化MediaSession
        mediaSessionManager.mediaControlCallback = mediaControlCallback
        mediaSessionManager.initialize()
    }

    /**
     * 播放指定歌曲
     * @param song 要播放的歌曲
     * @param playList 播放列表（可选）
     * @param index 歌曲在列表中的索引（可选）
     */
    fun play(song: Song, playList: List<Song>? = null, index: Int = 0) {
        scope.launch {
            if (playList != null && playList.isNotEmpty()) {
                this@MusicPlayer.playList = playList.toMutableList()
                this@MusicPlayer.currentIndex = index
                generateShuffledIndices()
                notifyQueueChanged()
            }
            
            playInternal(song, index)
        }
    }

    /**
     * 播放指定索引的歌曲
     * @param index 歌曲在播放列表中的索引
     */
    fun playAtIndex(index: Int) {
        if (index < 0 || index >= playList.size) {
            notifyError("Invalid index: $index", null)
            return
        }

        // 队列 UI 始终按原始顺序展示，点击哪一项就播放哪一项；
        // 随机模式只影响自动切歌顺序，不能在点击时做索引映射，否则会播错歌。
        val actualIndex = index

        currentIndex = actualIndex
        playInternal(playList[actualIndex], actualIndex)
    }

    /**
     * 内部播放方法
     */
    private fun playInternal(song: Song, index: Int) {
        android.util.Log.i("MusicPlayer", "playInternal song=${song.title} index=$index")
        if (song.url.isNullOrBlank() && song.localPath.isNullOrBlank() && urlResolver == null) {
            notifyError("Song URL or local path is empty", song)
            return
        }

        // 请求音频焦点
        if (!audioFocusManager.hasAudioFocus()) {
            if (!audioFocusManager.requestAudioFocus()) {
                notifyError("Failed to get audio focus", song)
                return
            }
        }

        scope.launch {
            try {
                updateState { 
                    it.copy(isLoading = true, currentSong = song, currentIndex = index) 
                }
                notifyLoadingChanged(true)

                // 按需解析播放链接
                var playableSong = song
                if (playableSong.url.isNullOrBlank() && playableSong.localPath.isNullOrBlank()) {
                    val resolved = urlResolver?.invoke(playableSong)
                    if (resolved.isNullOrBlank()) {
                        notifyError("无法获取播放链接", song)
                        updateState { it.copy(isLoading = false) }
                        notifyLoadingChanged(false)
                        return@launch
                    }
                    playableSong = playableSong.copy(url = resolved)
                }

                // 准备媒体源
                val mediaSource = createMediaSource(playableSong)

                android.util.Log.i("MusicPlayer", "prepare url=${playableSong.url?.take(80)} local=${playableSong.localPath != null}")
                exoPlayer.setMediaSource(mediaSource)
                exoPlayer.prepare()
                exoPlayer.playWhenReady = true

                // 更新播放状态中的当前歌曲（携带解析后的链接）
                updateState { it.copy(currentSong = playableSong) }

                // 通知监听者歌曲已切换（播放历史、外部 UI 依赖此回调）
                notifySongChanged(playableSong, index)

                // 更新MediaSession
                mediaSessionManager.updateMetadata(playableSong, currentArtwork)

                // 预加载下一首
                preloadNext()

            } catch (e: Exception) {
                android.util.Log.e("MusicPlayer", "playInternal异常", e)
                notifyError("Failed to play song: ${e.message}", song)
            }
        }
    }

    /**
     * 创建媒体源
     */
    private fun createMediaSource(song: Song): MediaSource {
        val uri = if (!song.localPath.isNullOrBlank()) {
            Uri.parse(song.localPath)
        } else {
            Uri.parse(song.url)
        }

        return ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(MediaItem.fromUri(uri))
    }

    /**
     * 暂停播放
     */
    fun pause() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
            mediaSessionManager.updatePlaybackState()
        }
    }

    /**
     * 恢复播放
     */
    fun resume() {
        if (!exoPlayer.isPlaying && exoPlayer.playbackState != Player.STATE_ENDED) {
            if (!audioFocusManager.hasAudioFocus()) {
                if (!audioFocusManager.requestAudioFocus()) {
                    notifyError("Failed to get audio focus", null)
                    return
                }
            }
            exoPlayer.play()
            mediaSessionManager.updatePlaybackState()
        }
    }

    /**
     * 停止播放
     */
    fun stop() {
        exoPlayer.stop()
        audioFocusManager.abandonAudioFocus()
        mediaSessionManager.hideNotification()
        updateState { 
            it.copy(
                isPlaying = false,
                currentPosition = 0L,
                currentSong = null
            )
        }
    }

    /**
     * 播放下一首
     */
    fun playNext() {
        if (playList.isEmpty()) {
            notifyError("Play list is empty", null)
            return
        }

        val nextIndex = getNextIndex()
        if (nextIndex >= 0) {
            currentIndex = nextIndex
            playInternal(playList[nextIndex], nextIndex)
        } else {
            notifyQueueCompleted()
        }
    }

    /**
     * 播放上一首
     */
    fun playPrevious() {
        if (playList.isEmpty()) {
            notifyError("Play list is empty", null)
            return
        }

        // 如果播放超过3秒，重新播放当前歌曲
        if (exoPlayer.currentPosition > 3000) {
            seekTo(0)
            return
        }

        val prevIndex = getPreviousIndex()
        if (prevIndex >= 0) {
            currentIndex = prevIndex
            playInternal(playList[prevIndex], prevIndex)
        } else {
            notifyQueueCompleted()
        }
    }

    /**
     * 跳转到指定位置
     * @param position 目标位置（毫秒）
     */
    fun seekTo(position: Long) {
        exoPlayer.seekTo(position)
        updateState { it.copy(currentPosition = position) }
        notifyPositionChanged(position, getDuration())
    }

    /**
     * 设置音量
     * @param volume 音量（0.0 - 1.0）
     */
    fun setVolume(volume: Float) {
        val normalizedVolume = volume.coerceIn(0f, 1f)
        exoPlayer.volume = normalizedVolume
        updateState { it.copy(volume = normalizedVolume) }
        notifyVolumeChanged(normalizedVolume)
    }

    /**
     * 更新指定歌曲的收藏状态（当前歌曲与播放队列同步），红心即时反馈
     * @param songId 播放器歌曲ID（即 data 层歌曲ID字符串）
     * @param isFavorite 是否已收藏
     */
    fun updateFavoriteState(songId: String, isFavorite: Boolean) {
        updateState { state ->
            val currentSong = state.currentSong?.let {
                if (it.id == songId) it.copy(isFavorite = isFavorite) else it
            }
            val playList = state.playList.map { song ->
                if (song.id == songId) song.copy(isFavorite = isFavorite) else song
            }
            state.copy(currentSong = currentSong, playList = playList)
        }
    }

    /**
     * 设置睡眠定时器，到时自动暂停
     * @param minutes 分钟数，<=0 表示关闭定时器
     */
    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        if (minutes <= 0) return
        sleepTimerJob = scope.launch {
            delay(minutes * 60_000L)
            pause()
            updateState { it.copy(isPlaying = false) }
            sleepTimerJob = null
        }
    }

    /** 取消睡眠定时器 */
    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
    }

    /** 是否已设置睡眠定时器 */
    fun hasSleepTimer(): Boolean = sleepTimerJob?.isActive == true

    /**
     * 设置播放速度
     * @param rate 播放速度（0.5x - 2.0x）
     */
    fun setPlaybackRate(rate: Float) {
        val normalizedRate = rate.coerceIn(MIN_PLAYBACK_RATE, MAX_PLAYBACK_RATE)
        exoPlayer.setPlaybackSpeed(normalizedRate)
    }

    /**
     * 设置播放模式
     * @param mode 播放模式
     */
    fun setPlayMode(mode: PlayMode) {
        playMode = mode
        updateState { it.copy(playMode = mode) }
        notifyModeChanged(mode)
        
        if (mode == PlayMode.RANDOM) {
            generateShuffledIndices()
        }
    }

    /**
     * 设置播放列表
     * @param list 播放列表
     * @param startIndex 开始播放的索引
     */
    fun setPlayList(list: List<Song>, startIndex: Int = 0) {
        playList = list.toMutableList()
        currentIndex = startIndex
        generateShuffledIndices()
        notifyQueueChanged()
        
        if (list.isNotEmpty() && startIndex >= 0 && startIndex < list.size) {
            playInternal(list[startIndex], startIndex)
        }
    }

    /**
     * 添加歌曲到播放列表
     * @param song 要添加的歌曲
     */
    fun addToPlayList(song: Song) {
        playList.add(song)
        if (playMode == PlayMode.RANDOM) {
            generateShuffledIndices()
        }
        notifyQueueChanged()
    }

    /**
     * 将歌曲插入为"下一首播放"（插在当前歌曲之后，不打断当前播放）
     * @param song 要插入的歌曲
     */
    fun insertAsPlayNext(song: Song) {
        val insertIndex = if (currentIndex in playList.indices) currentIndex + 1 else playList.size
        playList.add(insertIndex, song)
        if (playMode == PlayMode.RANDOM) {
            generateShuffledIndices()
        }
        notifyQueueChanged()
    }

    /**
     * 从播放列表移除歌曲
     * @param index 要移除的歌曲索引
     */
    fun removeFromPlayList(index: Int) {
        if (index < 0 || index >= playList.size) return
        
        playList.removeAt(index)
        if (playMode == PlayMode.RANDOM) {
            generateShuffledIndices()
        }
        
        if (index == currentIndex) {
            if (playList.isNotEmpty()) {
                val newIndex = minOf(index, playList.size - 1)
                currentIndex = newIndex
                playInternal(playList[newIndex], newIndex)
            } else {
                stop()
            }
        } else if (index < currentIndex) {
            currentIndex--
        }
        
        notifyQueueChanged()
    }

    /**
     * 清空播放列表
     */
    fun clearPlayList() {
        stop()
        playList.clear()
        shuffledIndices.clear()
        currentIndex = -1
        notifyQueueChanged()
    }

    /**
     * 添加监听器
     */
    fun addListener(listener: PlayerListener) {
        listeners.add(listener)
    }

    /**
     * 移除监听器
     */
    fun removeListener(listener: PlayerListener) {
        listeners.remove(listener)
    }

    /**
     * 获取当前播放位置
     */
    fun getCurrentPosition(): Long = exoPlayer.currentPosition

    /**
     * 获取总时长
     *
     * ExoPlayer 在媒体未就绪（缓冲中）时 duration 返回 C.TIME_UNSET（负值），
     * 这里统一归一为 0，避免 UI 出现负数时长。
     */
    fun getDuration(): Long = exoPlayer.duration.takeIf { it > 0 } ?: 0L

    /**
     * 获取缓冲位置
     */
    fun getBufferedPosition(): Long = exoPlayer.bufferedPosition

    /**
     * 是否正在播放
     */
    fun isPlaying(): Boolean = exoPlayer.isPlaying

    /**
     * 是否正在缓冲
     */
    fun isBuffering(): Boolean = exoPlayer.playbackState == Player.STATE_BUFFERING

    /**
     * 设置封面图
     */
    fun setArtwork(bitmap: Bitmap?) {
        currentArtwork = bitmap
        mediaSessionManager.updateMetadata(_playerState.value.currentSong, bitmap)
    }

    /**
     * 释放资源
     */
    fun release() {
        stopPositionUpdates()
        scope.cancel()
        exoPlayer.removeListener(playerListener)
        exoPlayer.release()
        mediaSessionManager.release()
        audioFocusManager.abandonAudioFocus()
        listeners.clear()
        instance = null
    }

    // ==================== 私有方法 ====================

    /**
     * 更新状态
     */
    private inline fun updateState(update: (PlayerState) -> PlayerState) {
        _playerState.update { currentState ->
            update(currentState).copy(
                currentPosition = exoPlayer.currentPosition,
                duration = getDuration(),
                bufferedPosition = exoPlayer.bufferedPosition
            )
        }
    }

    /**
     * 获取下一首索引
     */
    private fun getNextIndex(): Int {
        return when (playMode) {
            PlayMode.SEQUENCE -> {
                if (currentIndex < playList.size - 1) currentIndex + 1 else -1
            }
            PlayMode.SINGLE_LOOP -> currentIndex
            PlayMode.LIST_LOOP -> (currentIndex + 1) % playList.size
            PlayMode.RANDOM -> {
                if (shuffledIndices.isNotEmpty()) {
                    val currentShuffleIndex = shuffledIndices.indexOf(currentIndex)
                    val nextShuffleIndex = (currentShuffleIndex + 1) % shuffledIndices.size
                    shuffledIndices[nextShuffleIndex]
                } else {
                    (0 until playList.size).random()
                }
            }
            PlayMode.INTELLIGENCE -> {
                // 心动模式：智能推荐下一首
                // 这里可以集成推荐算法
                (0 until playList.size).random()
            }
        }
    }

    /**
     * 获取上一首索引
     */
    private fun getPreviousIndex(): Int {
        return when (playMode) {
            PlayMode.SEQUENCE -> {
                if (currentIndex > 0) currentIndex - 1 else -1
            }
            PlayMode.SINGLE_LOOP -> currentIndex
            PlayMode.LIST_LOOP -> {
                if (currentIndex > 0) currentIndex - 1 else playList.size - 1
            }
            PlayMode.RANDOM -> {
                if (shuffledIndices.isNotEmpty()) {
                    val currentShuffleIndex = shuffledIndices.indexOf(currentIndex)
                    val prevShuffleIndex = if (currentShuffleIndex > 0) currentShuffleIndex - 1 else shuffledIndices.size - 1
                    shuffledIndices[prevShuffleIndex]
                } else {
                    (0 until playList.size).random()
                }
            }
            PlayMode.INTELLIGENCE -> {
                (0 until playList.size).random()
            }
        }
    }

    /**
     * 生成随机索引列表
     */
    private fun generateShuffledIndices() {
        shuffledIndices = (0 until playList.size).toMutableList().apply {
            shuffle()
        }
    }

    /**
     * 预加载下一首
     *
     * 提前在后台解析下一首的播放链接并写入 URL 缓存，
     * 用户切歌（下一首/上一首/自动连播）时可直接命中缓存，秒开。
     */
    private fun preloadNext() {
        if (isPreloadingNext) return

        scope.launch {
            isPreloadingNext = true
            try {
                val nextIndex = getNextIndex()
                if (nextIndex >= 0 && nextIndex < playList.size && nextIndex != currentIndex) {
                    val nextSong = playList[nextIndex]
                    if (nextSong.url.isNullOrBlank() && nextSong.localPath.isNullOrBlank()) {
                        android.util.Log.i("MusicPlayer", "preloadNext 预解析: ${nextSong.title}")
                        urlResolver?.invoke(nextSong)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("MusicPlayer", "preloadNext 失败: ${e.message}")
            } finally {
                isPreloadingNext = false
            }
        }
    }

    /**
     * 播放完成处理
     */
    private fun onPlaybackCompleted() {
        notifyPlaybackCompleted()
        
        when (playMode) {
            PlayMode.SINGLE_LOOP -> {
                seekTo(0)
                exoPlayer.play()
            }
            PlayMode.SEQUENCE -> {
                if (currentIndex < playList.size - 1) {
                    playNext()
                } else {
                    notifyQueueCompleted()
                }
            }
            PlayMode.LIST_LOOP, PlayMode.RANDOM, PlayMode.INTELLIGENCE -> {
                playNext()
            }
        }
    }

    /**
     * 错误处理
     */
    private fun handleError(error: PlaybackException) {
        val song = _playerState.value.currentSong
        
        if (retryCount < MAX_RETRY_COUNT) {
            retryCount++
            scope.launch {
                delay(RETRY_DELAY_MS)
                song?.let {
                    // 重试时必须重新解析播放链接：网易/CDN 链接会过期，
                    // 直接复用旧 URL 会一直失败。
                    val retrySong = if (it.localPath.isNullOrBlank()) {
                        it.copy(url = null)
                    } else {
                        it
                    }
                    playInternal(retrySong, currentIndex)
                }
            }
        } else {
            notifyError("Playback error: ${error.message}", song)
            retryCount = 0
            
            // 尝试播放下一首
            if (playMode != PlayMode.SINGLE_LOOP) {
                scope.launch {
                    delay(500)
                    playNext()
                }
            }
        }
    }

    /**
     * 开始位置更新
     */
    private fun startPositionUpdates() {
        positionUpdateJob?.cancel()
        positionUpdateJob = scope.launch {
            while (isActive) {
                val position = exoPlayer.currentPosition
                val duration = getDuration()
                val bufferedPosition = exoPlayer.bufferedPosition
                
                updateState { 
                    it.copy(
                        currentPosition = position,
                        duration = duration,
                        bufferedPosition = bufferedPosition
                    )
                }
                
                notifyPositionChanged(position, duration)
                notifyBufferingChanged(bufferedPosition)
                
                delay(100)
            }
        }
    }

    /**
     * 停止位置更新
     */
    private fun stopPositionUpdates() {
        positionUpdateJob?.cancel()
        positionUpdateJob = null
    }

    // ==================== 通知方法 ====================

    private fun notifyPlayStateChanged(isPlaying: Boolean) {
        listeners.forEach { it.onPlayStateChanged(isPlaying) }
    }

    private fun notifySongChanged(song: Song?, index: Int) {
        listeners.forEach { it.onSongChanged(song, index) }
    }

    private fun notifyPositionChanged(position: Long, duration: Long) {
        listeners.forEach { it.onPositionChanged(position, duration) }
    }

    private fun notifyError(error: String, song: Song?) {
        updateState { it.copy(error = error, isLoading = false) }
        listeners.forEach { it.onError(error, song) }
    }

    private fun notifyModeChanged(mode: PlayMode) {
        listeners.forEach { it.onModeChanged(mode) }
    }

    private fun notifyQueueChanged() {
        // 同步播放队列与当前索引到 UI 状态：
        // 此前队列只通过监听器通知、从未写入 PlayerState，导致
        // 队列抽屉永远显示为空，且 hasNext=false 使“下一首”按钮被禁用（切歌无响应）
        updateState { it.copy(playList = playList.toList(), currentIndex = currentIndex) }
        listeners.forEach { it.onQueueChanged(playList.toList(), currentIndex) }
    }

    private fun notifyLoadingChanged(isLoading: Boolean) {
        listeners.forEach { it.onLoadingChanged(isLoading) }
    }

    private fun notifyBufferingChanged(bufferedPosition: Long) {
        listeners.forEach { it.onBufferingChanged(bufferedPosition) }
    }

    private fun notifyPlaybackRateChanged(rate: Float) {
        listeners.forEach { it.onPlaybackRateChanged(rate) }
    }

    private fun notifyVolumeChanged(volume: Float) {
        listeners.forEach { it.onVolumeChanged(volume) }
    }

    private fun notifyPlaybackCompleted() {
        listeners.forEach { it.onPlaybackCompleted() }
    }

    private fun notifyQueueCompleted() {
        listeners.forEach { it.onQueueCompleted() }
    }
}