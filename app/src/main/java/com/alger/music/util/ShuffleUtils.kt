package com.alger.music.util

import com.alger.music.data.model.Song
import com.alger.music.player.model.Song as PlayerSong

/**
 * 随机播放工具类
 * 提供洗牌算法、保持当前歌曲在第一位等功能
 */
object ShuffleUtils {

    /**
     * Fisher-Yates 洗牌算法
     * @param list 歌曲列表
     * @param currentSong 当前歌曲（会被放在第一位）
     * @return 洗牌后的歌曲列表
     */
    fun <T> performShuffle(list: List<T>, currentSong: T? = null): List<T> {
        if (list.size <= 1) return list.toList()

        val result = mutableListOf<T>()
        val remainingSongs = list.toMutableList()

        // 如果指定了当前歌曲，先把它放在第一位
        if (currentSong != null) {
            val currentSongIndex = remainingSongs.indexOf(currentSong)
            if (currentSongIndex != -1) {
                result.add(remainingSongs.removeAt(currentSongIndex))
            }
        }

        // Fisher-Yates 洗牌算法
        for (i in remainingSongs.size - 1 downTo 1) {
            val j = (Math.random() * (i + 1)).toInt()
            remainingSongs[i] = remainingSongs[j].also { remainingSongs[j] = remainingSongs[i] }
        }

        // 把洗牌后的歌曲添加到结果中
        result.addAll(remainingSongs)

        return result
    }

    /**
     * Fisher-Yates 洗牌算法（基于Song的ID匹配）
     * @param list 歌曲列表
     * @param currentSongId 当前歌曲ID
     * @return 洗牌后的歌曲列表
     */
    fun shuffleSongsById(list: List<Song>, currentSongId: Long?): List<Song> {
        if (list.size <= 1) return list.toList()

        val result = mutableListOf<Song>()
        val remainingSongs = list.toMutableList()

        // 如果指定了当前歌曲ID，先把它放在第一位
        if (currentSongId != null && currentSongId > 0) {
            val currentSongIndex = remainingSongs.indexOfFirst { it.id == currentSongId }
            if (currentSongIndex != -1) {
                result.add(remainingSongs.removeAt(currentSongIndex))
            }
        }

        // Fisher-Yates 洗牌算法
        for (i in remainingSongs.size - 1 downTo 1) {
            val j = (Math.random() * (i + 1)).toInt()
            remainingSongs[i] = remainingSongs[j].also { remainingSongs[j] = remainingSongs[i] }
        }

        result.addAll(remainingSongs)

        return result
    }

    /**
     * Fisher-Yates 洗牌算法（基于PlayerSong的ID匹配）
     * @param list 歌曲列表
     * @param currentSongId 当前歌曲ID
     * @return 洗牌后的歌曲列表
     */
    fun shufflePlayerSongsById(list: List<PlayerSong>, currentSongId: Long?): List<PlayerSong> {
        if (list.size <= 1) return list.toList()

        val result = mutableListOf<PlayerSong>()
        val remainingSongs = list.toMutableList()

        // 如果指定了当前歌曲ID，先把它放在第一位
        if (currentSongId != null && currentSongId > 0) {
            val currentSongIndex = remainingSongs.indexOfFirst { it.id == currentSongId.toString() }
            if (currentSongIndex != -1) {
                result.add(remainingSongs.removeAt(currentSongIndex))
            }
        }

        // Fisher-Yates 洗牌算法
        for (i in remainingSongs.size - 1 downTo 1) {
            val j = (Math.random() * (i + 1)).toInt()
            remainingSongs[i] = remainingSongs[j].also { remainingSongs[j] = remainingSongs[i] }
        }

        result.addAll(remainingSongs)

        return result
    }

    /**
     * 智能洗牌算法（考虑歌曲相似度）
     * @param list 歌曲列表
     * @param currentSong 当前歌曲
     * @return 洗牌后的歌曲列表
     */
    fun smartShuffle(list: List<Song>, currentSong: Song? = null): List<Song> {
        if (list.size <= 1) return list.toList()

        val result = mutableListOf<Song>()
        val remainingSongs = list.toMutableList()

        // 如果指定了当前歌曲，先把它放在第一位
        if (currentSong != null) {
            val currentSongIndex = remainingSongs.indexOf(currentSong)
            if (currentSongIndex != -1) {
                result.add(remainingSongs.removeAt(currentSongIndex))
            }
        }

        // 按相似度分组洗牌（同歌手、同专辑的歌曲尽量分散）
        val groupedSongs = groupSongsByArtist(remainingSongs)
        
        // 从各组中交替选取歌曲
        val groupIterators = groupedSongs.map { it.iterator() }.toMutableList()
        var groupIndex = 0
        
        while (groupIterators.isNotEmpty()) {
            val iterator = groupIterators[groupIndex]
            if (iterator.hasNext()) {
                result.add(iterator.next())
            } else {
                groupIterators.removeAt(groupIndex)
                if (groupIterators.isEmpty()) break
            }
            groupIndex = (groupIndex + 1) % groupIterators.size
        }

        return result
    }

    /**
     * 按歌手分组歌曲
     * @param songs 歌曲列表
     * @return 分组后的歌曲列表
     */
    private fun groupSongsByArtist(songs: List<Song>): List<List<Song>> {
        val artistGroups = mutableMapOf<String, MutableList<Song>>()
        
        for (song in songs) {
            val artistName = song.getArtistName()
            if (!artistGroups.containsKey(artistName)) {
                artistGroups[artistName] = mutableListOf()
            }
            artistGroups[artistName]!!.add(song)
        }
        
        // 对每个分组内部进行随机洗牌
        return artistGroups.values.map { group ->
            performShuffle(group)
        }
    }

    /**
     * 按专辑分组歌曲
     * @param songs 歌曲列表
     * @return 分组后的歌曲列表
     */
    private fun groupSongsByAlbum(songs: List<Song>): List<List<Song>> {
        val albumGroups = mutableMapOf<String, MutableList<Song>>()
        
        for (song in songs) {
            val albumName = song.getAlbumName()
            if (!albumGroups.containsKey(albumName)) {
                albumGroups[albumName] = mutableListOf()
            }
            albumGroups[albumName]!!.add(song)
        }
        
        // 对每个分组内部进行随机洗牌
        return albumGroups.values.map { group ->
            performShuffle(group)
        }
    }

    /**
     * 生成随机播放队列索引
     * @param size 队列大小
     * @param currentIndex 当前索引（会被放在第一位）
     * @return 随机索引列表
     */
    fun generateShuffleIndices(size: Int, currentIndex: Int = -1): List<Int> {
        if (size <= 1) return listOf(0)

        val indices = mutableListOf<Int>()
        val remainingIndices = (0 until size).toMutableList()

        // 如果指定了当前索引，先把它放在第一位
        if (currentIndex >= 0 && currentIndex < size) {
            indices.add(remainingIndices.removeAt(currentIndex))
        }

        // Fisher-Yates 洗牌算法
        for (i in remainingIndices.size - 1 downTo 1) {
            val j = (Math.random() * (i + 1)).toInt()
            remainingIndices[i] = remainingIndices[j].also { remainingIndices[j] = remainingIndices[i] }
        }

        indices.addAll(remainingIndices)

        return indices
    }

    /**
     * 重置洗牌队列
     * @param originalList 原始列表
     * @return 原始列表的副本
     */
    fun <T> resetShuffle(originalList: List<T>): List<T> {
        return originalList.toList()
    }

    /**
     * 从洗牌队列中获取下一首歌曲
     * @param shuffledList 洗牌后的列表
     * @param currentIndex 当前索引
     * @return 下一首歌曲，不存在返回null
     */
    fun <T> getNextShuffledSong(shuffledList: List<T>, currentIndex: Int): T? {
        if (shuffledList.isEmpty()) return null
        
        val nextIndex = (currentIndex + 1) % shuffledList.size
        return shuffledList[nextIndex]
    }

    /**
     * 从洗牌队列中获取上一首歌曲
     * @param shuffledList 洗牌后的列表
     * @param currentIndex 当前索引
     * @return 上一首歌曲，不存在返回null
     */
    fun <T> getPreviousShuffledSong(shuffledList: List<T>, currentIndex: Int): T? {
        if (shuffledList.isEmpty()) return null
        
        val previousIndex = if (currentIndex == 0) shuffledList.size - 1 else currentIndex - 1
        return shuffledList[previousIndex]
    }

    /**
     * 在洗牌队列中查找歌曲索引
     * @param shuffledList 洗牌后的列表
     * @param song 要查找的歌曲
     * @return 索引，不存在返回-1
     */
    fun <T> findSongIndexInShuffledList(shuffledList: List<T>, song: T): Int {
        return shuffledList.indexOf(song)
    }

    /**
     * 在洗牌队列中查找歌曲索引（基于ID）
     * @param shuffledList 洗牌后的列表
     * @param songId 歌曲ID
     * @return 索引，不存在返回-1
     */
    fun findSongIndexByIdInShuffledList(shuffledList: List<Song>, songId: Long): Int {
        return shuffledList.indexOfFirst { it.id == songId }
    }

    /**
     * 从洗牌队列中移除歌曲
     * @param shuffledList 洗牌后的列表
     * @param song 要移除的歌曲
     * @return 移除后的列表
     */
    fun <T> removeSongFromShuffledList(shuffledList: List<T>, song: T): List<T> {
        val result = shuffledList.toMutableList()
        result.remove(song)
        return result
    }

    /**
     * 从洗牌队列中移除歌曲（基于ID）
     * @param shuffledList 洗牌后的列表
     * @param songId 歌曲ID
     * @return 移除后的列表
     */
    fun removeSongByIdFromShuffledList(shuffledList: List<Song>, songId: Long): List<Song> {
        return shuffledList.filter { it.id != songId }
    }

    /**
     * 向洗牌队列中添加歌曲（随机位置）
     * @param shuffledList 洗牌后的列表
     * @param song 要添加的歌曲
     * @return 添加后的列表
     */
    fun <T> addSongToShuffledList(shuffledList: List<T>, song: T): List<T> {
        val result = shuffledList.toMutableList()
        
        // 随机插入位置（不包括第一位，因为第一位是当前播放歌曲）
        val insertPosition = if (result.isEmpty()) 0 else (1 + (Math.random() * (result.size - 1)).toInt())
        result.add(insertPosition, song)
        
        return result
    }

    /**
     * 向洗牌队列中添加歌曲（指定位置）
     * @param shuffledList 洗牌后的列表
     * @param song 要添加的歌曲
     * @param position 插入位置
     * @return 添加后的列表
     */
    fun <T> addSongToShuffledListAtPosition(shuffledList: List<T>, song: T, position: Int): List<T> {
        val result = shuffledList.toMutableList()
        val safePosition = position.coerceIn(0, result.size)
        result.add(safePosition, song)
        return result
    }

    /**
     * 判断是否需要重新洗牌
     * @param shuffledList 洗牌后的列表
     * @param originalList 原始列表
     * @return 是否需要重新洗牌
     */
    fun <T> needsReshuffle(shuffledList: List<T>, originalList: List<T>): Boolean {
        // 如果列表大小不一致，需要重新洗牌
        if (shuffledList.size != originalList.size) return true
        
        // 如果列表内容不一致，需要重新洗牌
        val shuffledSet = shuffledList.toSet()
        val originalSet = originalList.toSet()
        return shuffledSet != originalSet
    }

    /**
     * 重新洗牌（保持当前歌曲在第一位）
     * @param shuffledList 当前洗牌列表
     * @param originalList 原始列表
     * @param currentSong 当前歌曲
     * @return 重新洗牌后的列表
     */
    fun <T> reshuffle(shuffledList: List<T>, originalList: List<T>, currentSong: T?): List<T> {
        // 使用原始列表进行洗牌
        return performShuffle(originalList, currentSong)
    }

    /**
     * 获取洗牌队列统计信息
     * @param shuffledList 洗牌后的列表
     * @param originalList 原始列表
     * @return 统计信息
     */
    fun <T> getShuffleStats(shuffledList: List<T>, originalList: List<T>): ShuffleStats {
        val shuffledPositions = mutableMapOf<Int, Int>()
        
        for ((shuffledIndex, item) in shuffledList.withIndex()) {
            val originalIndex = originalList.indexOf(item)
            if (originalIndex != -1) {
                shuffledPositions[originalIndex] = shuffledIndex
            }
        }
        
        val averagePositionChange = if (shuffledPositions.isNotEmpty()) {
            shuffledPositions.values.map { Math.abs(it - shuffledPositions.keys.toList().average().toInt()) }.average()
        } else {
            0.0
        }
        
        return ShuffleStats(
            totalSongs = shuffledList.size,
            shuffledPositions = shuffledPositions,
            averagePositionChange = averagePositionChange
        )
    }

    /**
     * 洗牌统计信息
     */
    data class ShuffleStats(
        val totalSongs: Int,
        val shuffledPositions: Map<Int, Int>, // 原始索引 -> 洗牌后索引
        val averagePositionChange: Double
    )

    /**
     * 判断洗牌是否足够随机
     * @param stats 洗牌统计信息
     * @param threshold 随机性阈值（位置变化平均值）
     * @return 是否足够随机
     */
    fun isShuffleRandomEnough(stats: ShuffleStats, threshold: Double = 2.0): Boolean {
        return stats.averagePositionChange >= threshold
    }

    /**
     * 部分洗牌（只洗牌指定范围内的歌曲）
     * @param list 歌曲列表
     * @param startIndex 开始索引
     * @param endIndex 结束索引
     * @return 部分洗牌后的列表
     */
    fun <T> partialShuffle(list: List<T>, startIndex: Int, endIndex: Int): List<T> {
        if (list.isEmpty() || startIndex >= endIndex || startIndex < 0 || endIndex > list.size) {
            return list.toList()
        }
        
        val result = list.toMutableList()
        val subList = result.subList(startIndex, endIndex)
        
        // Fisher-Yates 洗牌算法
        for (i in subList.size - 1 downTo 1) {
            val j = (Math.random() * (i + 1)).toInt()
            subList[i] = subList[j].also { subList[j] = subList[i] }
        }
        
        return result
    }

    /**
     * 交替洗牌（将列表分成两部分交替排列）
     * @param list 歌曲列表
     * @return 交替洗牌后的列表
     */
    fun <T> alternateShuffle(list: List<T>): List<T> {
        if (list.size <= 2) return list.toList()
        
        val halfSize = list.size / 2
        val firstHalf = list.subList(0, halfSize)
        val secondHalf = list.subList(halfSize, list.size)
        
        val result = mutableListOf<T>()
        val maxLength = maxOf(firstHalf.size, secondHalf.size)
        
        for (i in 0 until maxLength) {
            if (i < firstHalf.size) result.add(firstHalf[i])
            if (i < secondHalf.size) result.add(secondHalf[i])
        }
        
        return result
    }

    /**
     * 反向洗牌（将列表反向排列）
     * @param list 歌曲列表
     * @return 反向排列的列表
     */
    fun <T> reverseShuffle(list: List<T>): List<T> {
        return list.reversed()
    }

    /**
     * 随机选择一首歌曲
     * @param list 歌曲列表
     * @param excludeSong 要排除的歌曲
     * @return 随机选择的歌曲，不存在返回null
     */
    fun <T> randomSelect(list: List<T>, excludeSong: T? = null): T? {
        if (list.isEmpty()) return null
        
        val candidates = if (excludeSong != null) {
            list.filter { it != excludeSong }
        } else {
            list
        }
        
        if (candidates.isEmpty()) return null
        
        val randomIndex = (Math.random() * candidates.size).toInt()
        return candidates[randomIndex]
    }

    /**
     * 随机选择多首歌曲
     * @param list 歌曲列表
     * @param count 选择数量
     * @param excludeSongs 要排除的歌曲列表
     * @return 随机选择的歌曲列表
     */
    fun <T> randomSelectMultiple(list: List<T>, count: Int, excludeSongs: List<T> = emptyList()): List<T> {
        if (list.isEmpty() || count <= 0) return emptyList()
        
        val candidates = list.filter { !excludeSongs.contains(it) }
        if (candidates.isEmpty()) return emptyList()
        
        val actualCount = minOf(count, candidates.size)
        val selected = mutableListOf<T>()
        val remaining = candidates.toMutableList()
        
        for (i in 0 until actualCount) {
            val randomIndex = (Math.random() * remaining.size).toInt()
            selected.add(remaining.removeAt(randomIndex))
        }
        
        return selected
    }

    /**
     * 获取洗牌预览（不实际洗牌，只返回可能的排列）
     * @param list 歌曲列表
     * @param previewCount 预览数量
     * @return 预览排列列表
     */
    fun <T> getShufflePreview(list: List<T>, previewCount: Int = 3): List<List<T>> {
        if (list.size <= 1) return listOf(list.toList())
        
        val previews = mutableListOf<List<T>>()
        
        for (i in 0 until previewCount) {
            previews.add(performShuffle(list))
        }
        
        return previews
    }
}