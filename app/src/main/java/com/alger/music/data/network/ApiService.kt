package com.alger.music.data.network

import com.alger.music.data.model.*
import com.google.gson.annotations.SerializedName
import retrofit2.http.*

/**
 * 主API服务接口
 * 包含网易云音乐所有接口定义
 */
interface ApiService {
    
    // ==================== 音乐相关 ====================
    
    /**
     * 获取音乐URL
     * @param id 音乐ID
     * @param level 音质等级 (standard, higher, exhigh, lossless, hires, jyeffect, sky, jymaster)
     */
    @GET("/song/url")
    suspend fun getMusicUrl(
        @Query("id") id: Long,
        @Query("level") level: String = "exhigh"
    ): ApiResponse<MusicUrlData>
    
    /**
     * 获取音乐URL V1（带音质参数）
     * @param id 音乐ID
     * @param level 音质等级 (standard, higher, exhigh, lossless, hires, jyeffect, sky, jymaster)
     */
    @GET("/song/url/v1")
    suspend fun getMusicUrlV1(
        @Query("id") id: Long,
        @Query("level") level: String = "exhigh"
    ): ApiResponse<MusicUrlData>
    
    /**
     * 获取音乐详情
     * @param ids 音乐ID列表，逗号分隔
     */
    @GET("/song/detail")
    suspend fun getMusicDetail(
        @Query("ids") ids: String
    ): ApiResponse<SongDetailData>
    
    /**
     * 获取歌词
     * @param id 音乐ID
     */
    @GET("/lyric")
    suspend fun getMusicLrc(
        @Query("id") id: Long
    ): ApiResponse<LyricData>
    
    /**
     * 获取歌词（新版）
     * @param id 音乐ID
     */
    @GET("/lyric/new")
    suspend fun getMusicLrcNew(
        @Query("id") id: Long
    ): ApiResponse<LyricData>
    
    /**
     * 获取歌曲音质详情
     * @param id 音乐ID
     */
    @GET("/song/music/detail")
    suspend fun getMusicQualityDetail(
        @Query("id") id: Long
    ): ApiResponse<MusicQualityData>
    
    /**
     * 后备音乐解析接口
     * @param id 音乐ID
     */
    @GET("/music")
    suspend fun getMusicBackup(
        @Query("id") id: Long
    ): ApiResponse<MusicUrlData>
    
    /**
     * 喜欢音乐
     * @param id 音乐ID
     * @param like true为喜欢，false为取消喜欢
     */
    @GET("/like")
    suspend fun likeSong(
        @Query("id") id: Long,
        @Query("like") like: Boolean = true
    ): ApiResponse<EmptyData>
    
    /**
     * 获取喜欢列表
     */
    @GET("/likelist")
    suspend fun getLikelist(): ApiResponse<LikelistData>
    
    /**
     * 获取歌曲下载URL（VIP）
     * @param id 音乐ID
     * @param level 音质等级
     */
    @GET("/song/download/url/v1")
    suspend fun getSongDownloadUrlV1(
        @Query("id") id: Long,
        @Query("level") level: String = "exhigh"
    ): ApiResponse<SongDownloadUrlData>
    
    /**
     * FM垃圾桶（不喜欢）
     * @param id 歌曲 ID
     * @param alg 算法
     */
    @GET("/fm_trash")
    suspend fun fmTrash(
        @Query("id") id: Long,
        @Query("alg") alg: String? = null
    ): ApiResponse<EmptyData>
    
    /**
     * 不喜欢推荐歌曲
     * @param id 歌曲 ID
     * @param alg 算法
     */
    @GET("/recommend/songs/dislike")
    suspend fun dislikeRecommendSong(
        @Query("id") id: Long,
        @Query("alg") alg: String? = null
    ): ApiResponse<EmptyData>
    
    // ==================== 登录相关 ====================
    
    /**
     * 获取二维码Key
     */
    @GET("/login/qr/key")
    suspend fun getQrKey(): ApiResponse<QrKeyData>
    
    /**
     * 创建二维码
     * @param key 二维码key
     * @param qrimg 是否返回base64二维码图片
     */
    @GET("/login/qr/create")
    suspend fun createQr(
        @Query("key") key: String,
        @Query("qrimg") qrimg: Boolean = true
    ): ApiResponse<QrImageData>
    
    /**
     * 检查二维码状态
     * @param key 二维码key
     */
    @GET("/login/qr/check")
    suspend fun checkQr(
        @Query("key") key: String
    ): ApiResponse<QrCheckResponse>
    
    /**
     * 手机号登录
     * @param phone 手机号
     * @param password 密码
     * @param countrycode 国家代码
     */
    @POST("/login/cellphone")
    @FormUrlEncoded
    suspend fun loginByCellphone(
        @Field("phone") phone: String,
        @Field("password") password: String,
        @Field("countrycode") countrycode: String = "86"
    ): ApiResponse<LoginData>
    
    /**
     * UID登录
     * @param uid 用户ID
     */
    @GET("/login/uid")
    suspend fun loginByUid(
        @Query("uid") uid: Long
    ): ApiResponse<LoginData>
    
    /**
     * 退出登录
     */
    @GET("/logout")
    suspend fun logout(): ApiResponse<EmptyData>
    
    /**
     * 获取登录状态
     */
    @GET("/login/status")
    suspend fun getLoginStatus(): ApiResponse<LoginStatusData>
    
    // ==================== 搜索相关 ====================
    
    /**
     * 搜索
     * @param keywords 搜索关键词
     * @param type 搜索类型 (1: 单曲, 10: 专辑, 100: 歌手, 1000: 歌单, 1002: 用户, 1004: MV, 1006: 歌词, 1009: 电台, 1014: 视频)
     * @param limit 返回数量
     * @param offset 偏移量
     */
    @GET("/search")
    suspend fun search(
        @Query("keywords") keywords: String,
        @Query("type") type: Int = 1,
        @Query("limit") limit: Int = 30,
        @Query("offset") offset: Int = 0
    ): ApiResponse<SearchResultData>
    
    /**
     * 获取搜索建议
     * @param keywords 搜索关键词
     * @param type 返回类型 (mobile: 返回移动端格式)
     */
    @GET("/search/suggest")
    suspend fun getSearchSuggestions(
        @Query("keywords") keywords: String,
        @Query("type") type: String = "mobile"
    ): ApiResponse<SearchSuggestData>
    
    /**
     * 获取热门搜索
     */
    @GET("/search/hot/detail")
    suspend fun getHotSearch(): ApiResponse<HotSearchData>
    
    /**
     * 获取默认搜索词
     */
    @GET("/search/default")
    suspend fun getDefaultSearchKeyword(): ApiResponse<DefaultSearchKeywordData>
    
    // ==================== 首页相关 ====================
    
    /**
     * 获取Banner
     * @param type 类型 (0: pc, 1: android, 2: iphone, 3: ipad)
     */
    @GET("/banner")
    suspend fun getBanners(
        @Query("type") type: Int = 0
    ): ApiResponse<BannerData>
    
    /**
     * 获取推荐歌曲（需登录）
     * @param limit 返回数量
     */
    @GET("/recommend/songs")
    suspend fun getRecommendSongs(
        @Query("limit") limit: Int = 20
    ): ApiResponse<RecommendSongsData>
    
    /**
     * 获取每日推荐歌曲（需登录）
     */
    @GET("/recommend/songs")
    suspend fun getDailyRecommend(): ApiResponse<DailyRecommendData>
    
    /**
     * 获取推荐歌单（匿名可用，与桌面版 /personalized 同源）
     * @param limit 返回数量
     */
    @GET("/personalized")
    suspend fun getPersonalizedPlaylist(
        @Query("limit") limit: Int = 20
    ): ApiResponse<PersonalizedPlaylistData>
    
    /**
     * 获取私人FM
     */
    @GET("/personal_fm")
    suspend fun getPersonalFM(): ApiResponse<PersonalFMData>
    
    /**
     * 获取独家放送
     */
    @GET("/personalized/privatecontent")
    suspend fun getPrivateContent(): ApiResponse<PrivateContentData>
    
    /**
     * 获取推荐MV
     */
    @GET("/personalized/mv")
    suspend fun getPersonalizedMv(): ApiResponse<PersonalizedMvData>
    
    /**
     * 获取推荐电台
     */
    @GET("/personalized/djprogram")
    suspend fun getPersonalizedDjProgram(): ApiResponse<PersonalizedDjProgramData>
    
    /**
     * 获取新碟上架
     * @param limit 返回数量
     * @param offset 偏移量
     * @param area 地区 (ALL: 全部, ZH: 华语, EA: 欧美, KR: 韩国, JP: 日本)
     * @param type 类型 (new: 新碟, hot: 热门)
     */
    @GET("/top/album")
    suspend fun getTopAlbum(
        @Query("limit") limit: Int = 30,
        @Query("offset") offset: Int = 0,
        @Query("area") area: String = "ALL",
        @Query("type") type: String = "new"
    ): ApiResponse<TopAlbumData>
    
    /**
     * 获取最新专辑
     */
    @GET("/album/newest")
    suspend fun getAlbumNewest(): ApiResponse<AlbumNewestData>
    
    // ==================== 用户相关 ====================
    
    /**
     * 获取用户详情
     * @param uid 用户ID
     */
    @GET("/user/detail")
    suspend fun getUserDetail(
        @Query("uid") uid: Long
    ): ApiResponse<UserDetailData>
    
    /**
     * 获取用户关注列表
     * @param uid 用户ID
     * @param limit 返回数量
     * @param offset 偏移量
     */
    @GET("/user/follows")
    suspend fun getUserFollows(
        @Query("uid") uid: Long,
        @Query("limit") limit: Int = 30,
        @Query("offset") offset: Int = 0
    ): ApiResponse<UserFollowsData>
    
    /**
     * 获取用户粉丝列表
     * @param uid 用户ID
     * @param limit 返回数量
     * @param offset 偏移量
     */
    @GET("/user/followeds")
    suspend fun getUserFollowers(
        @Query("uid") uid: Long,
        @Query("limit") limit: Int = 30,
        @Query("offset") offset: Int = 0
    ): ApiResponse<UserFollowersData>
    
    // ==================== 歌单相关 ====================
    
    /**
     * 获取歌单详情
     * @param id 歌单ID
     * @param s 歌单最近的收藏者
     */
    @GET("/playlist/detail")
    suspend fun getPlaylistDetail(
        @Query("id") id: Long,
        @Query("s") s: String? = null
    ): ApiResponse<PlaylistDetailData>

    /**
     * 获取歌单全部歌曲
     * @param id 歌单ID
     * @param limit 返回数量
     * @param offset 偏移量
     */
    @GET("/playlist/track/all")
    suspend fun getPlaylistTracks(
        @Query("id") id: Long,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0
    ): ApiResponse<SongDetailData>
    
    /**
     * 获取歌单分类
     */
    @GET("/playlist/catlist")
    suspend fun getPlaylistCategory(): ApiResponse<PlaylistCategoryData>
    
    /**
     * 获取排行榜
     */
    @GET("/toplist")
    suspend fun getTopList(): ApiResponse<TopListData>
    
    /**
     * 创建歌单
     * @param name 歌单名称
     * @param privacy 是否隐私 (0: 公开, 10: 隐私)
     */
    @GET("/playlist/create")
    suspend fun createPlaylist(
        @Query("name") name: String,
        @Query("privacy") privacy: Int = 0
    ): ApiResponse<CreatePlaylistData>
    
    /**
     * 更新歌单歌曲
     * @param op 操作类型 (add: 添加, del: 删除)
     * @param pid 歌单ID
     * @param tracks 歌曲ID
     */
    @GET("/playlist/tracks")
    suspend fun updatePlaylistTracks(
        @Query("op") op: String,
        @Query("pid") pid: Long,
        @Query("tracks") tracks: String
    ): ApiResponse<EmptyData>
    
    // ==================== 歌手相关 ====================
    
    /**
     * 获取歌手详情
     * @param id 歌手ID
     */
    @GET("/artist/detail")
    suspend fun getArtistDetail(
        @Query("id") id: Long
    ): ApiResponse<ArtistDetailData>

    /**
     * 歌手头部资料（兜底接口，仅含头部信息）
     * @param id 歌手ID
     */
    @GET("/artist/head")
    suspend fun getArtistHead(
        @Query("id") id: Long
    ): ApiResponse<ArtistDetailData>

    /**
     * 关注歌手
     * @param id 歌手ID
     * @param t 1 关注
     */
    @GET("/artist/sub")
    suspend fun subscribeArtist(
        @Query("id") id: Long,
        @Query("t") t: Int = 1
    ): ApiResponse<EmptyData>

    /**
     * 取消关注歌手
     * @param id 歌手ID
     */
    @GET("/artist/unsub")
    suspend fun unsubscribeArtist(
        @Query("id") id: Long
    ): ApiResponse<EmptyData>
    
    /**
     * 获取歌手歌曲
     * @param id 歌手ID
     * @param limit 返回数量
     * @param offset 偏移量
     * @param order 排序方式 (hot: 热门, time: 时间)
     */
    @GET("/artist/songs")
    suspend fun getArtistSongs(
        @Query("id") id: Long,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
        @Query("order") order: String = "hot"
    ): ApiResponse<ArtistSongsData>
    
    /**
     * 获取热门歌手
     * @param limit 返回数量
     * @param offset 偏移量
     */
    @GET("/top/artists")
    suspend fun getHotSingers(
        @Query("limit") limit: Int = 30,
        @Query("offset") offset: Int = 0
    ): ApiResponse<HotSingersData>
    
    // ==================== 专辑相关 ====================
    
    /**
     * 获取专辑详情
     * @param id 专辑ID
     */
    @GET("/album")
    suspend fun getAlbumDetail(
        @Query("id") id: Long
    ): ApiResponse<AlbumDetailData>
    
    /**
     * 获取新专辑
     * @param limit 返回数量
     * @param offset 偏移量
     * @param area 地区 (ALL: 全部, ZH: 华语, EA: 欧美, KR: 韩国, JP: 日本)
     */
    @GET("/album/new")
    suspend fun getNewAlbums(
        @Query("limit") limit: Int = 30,
        @Query("offset") offset: Int = 0,
        @Query("area") area: String = "ALL"
    ): ApiResponse<NewAlbumsData>
    
    /**
     * 收藏/取消收藏专辑
     * @param t 操作类型 (1: 收藏, 0: 取消收藏)
     * @param id 专辑 ID
     */
    @GET("/album/sub")
    suspend fun subscribeAlbum(
        @Query("t") t: Int,
        @Query("id") id: Long
    ): ApiResponse<EmptyData>
    
    // ==================== 播客相关 ====================
    
    /**
     * 获取播客列表
     * @param cateId 分类ID
     * @param limit 返回数量
     * @param offset 偏移量
     */
    @GET("/dj/recommend")
    suspend fun getPodcastList(
        @Query("cateId") cateId: String? = null,
        @Query("limit") limit: Int = 30,
        @Query("offset") offset: Int = 0
    ): ApiResponse<PodcastListData>
    
    /**
     * 获取电台详情
     * @param rid 电台ID
     */
    @GET("/dj/detail")
    suspend fun getRadioDetail(
        @Query("rid") rid: Long
    ): ApiResponse<RadioDetailData>
    
    /**
     * 获取电台节目
     * @param rid 电台ID
     * @param limit 返回数量
     * @param offset 偏移量
     * @param asc 排序方式 (true: 升序, false: 降序)
     */
    @GET("/dj/program")
    suspend fun getPrograms(
        @Query("rid") rid: Long,
        @Query("limit") limit: Int = 30,
        @Query("offset") offset: Int = 0,
        @Query("asc") asc: Boolean = false
    ): ApiResponse<ProgramsData>
    
    // ==================== MV相关 ====================
    
    /**
     * 获取MV详情
     * @param mvid MV ID
     */
    @GET("/mv/detail")
    suspend fun getMvDetail(
        @Query("mvid") mvid: Long
    ): ApiResponse<MvDetailData>
    
    /**
     * 获取MV URL
     * @param id MV ID
     * @param r 分辨率 (1080, 720, 480, 240)
     */
    @GET("/mv/url")
    suspend fun getMvUrl(
        @Query("id") id: Long,
        @Query("r") r: Int = 1080
    ): ApiResponse<MvUrlData>
    
    // ==================== 心动模式 ====================
    
    /**
     * 获取心动模式歌曲列表
     * @param id 歌曲 ID
     * @param pid 歌单 ID
     * @param sid 要排除的歌曲 ID
     */
    @GET("/playmode/intelligence/list")
    suspend fun getIntelligenceList(
        @Query("id") id: Long,
        @Query("pid") pid: Long,
        @Query("sid") sid: String? = null
    ): ApiResponse<IntelligenceListData>
    
    // ==================== 历史相关 ====================
    
    /**
     * 获取历史日推日期列表
     */
    @GET("/history/recommend/songs")
    suspend fun getHistoryRecommendSongs(): ApiResponse<HistoryRecommendSongsData>
    
    /**
     * 获取历史日推详情
     * @param date 日期 (YYYY-MM-DD)
     */
    @GET("/history/recommend/songs/detail")
    suspend fun getHistoryRecommendSongsDetail(
        @Query("date") date: String
    ): ApiResponse<HistoryRecommendSongsDetailData>
    
    // ==================== 其他常用接口 ====================
    
    /**
     * 获取歌曲评论
     * @param id 歌曲 ID
     * @param limit 返回数量
     * @param offset 偏移量
     */
    @GET("/comment/music")
    suspend fun getMusicComments(
        @Query("id") id: Long,
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): ApiResponse<CommentData>
    
    /**
     * 获取歌手专辑
     * @param id 歌手 ID
     * @param limit 返回数量
     * @param offset 偏移量
     */
    @GET("/artist/album")
    suspend fun getArtistAlbums(
        @Query("id") id: Long,
        @Query("limit") limit: Int = 30,
        @Query("offset") offset: Int = 0
    ): ApiResponse<ArtistAlbumsData>
    
    /**
     * 获取歌手MV
     * @param id 歌手 ID
     * @param limit 返回数量
     * @param offset 偏移量
     */
    @GET("/artist/mv")
    suspend fun getArtistMvs(
        @Query("id") id: Long,
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): ApiResponse<ArtistMvsData>
    
    /**
     * 获取歌手描述
     * @param id 歌手 ID
     */
    @GET("/artist/desc")
    suspend fun getArtistDesc(
        @Query("id") id: Long
    ): ApiResponse<ArtistDescData>
    
    /**
     * 获取用户歌单
     * @param uid 用户 ID
     * @param limit 返回数量
     * @param offset 偏移量
     */
    @GET("/user/playlist")
    suspend fun getUserPlaylists(
        @Query("uid") uid: Long,
        @Query("limit") limit: Int = 30,
        @Query("offset") offset: Int = 0
    ): ApiResponse<UserPlaylistsData>
    
    /**
     * 收藏/取消收藏歌单
     * @param t 操作类型 (1: 收藏, 2: 取消收藏)
     * @param id 歌单 ID
     */
    @GET("/playlist/subscribe")
    suspend fun subscribePlaylist(
        @Query("t") t: Int,
        @Query("id") id: Long
    ): ApiResponse<EmptyData>
    
    /**
     * 删除歌单
     * @param id 歌单 ID
     */
    @GET("/playlist/delete")
    suspend fun deletePlaylist(
        @Query("id") id: Long
    ): ApiResponse<EmptyData>
    
    /**
     * 更新歌单信息
     * @param id 歌单 ID
     * @param name 歌单名称
     * @param desc 歌单描述
     * @param tags 歌单标签
     */
    @GET("/playlist/update")
    suspend fun updatePlaylistInfo(
        @Query("id") id: Long,
        @Query("name") name: String? = null,
        @Query("desc") desc: String? = null,
        @Query("tags") tags: String? = null
    ): ApiResponse<EmptyData>
    
    /**
     * 获取精品歌单
     * @param cat 分类
     * @param limit 返回数量
     * @param before 分页参数，取上一页最后一个歌单的 updateTime
     */
    @GET("/top/playlist/highquality")
    suspend fun getHighQualityPlaylists(
        @Query("cat") cat: String = "全部",
        @Query("limit") limit: Int = 50,
        @Query("before") before: Long? = null
    ): ApiResponse<HighQualityPlaylistsData>
    
    /**
     * 获取歌单（网友精选碟）
     * @param cat 分类
     * @param order 排序方式 (hot: 热门, new: 最新)
     * @param limit 返回数量
     * @param offset 偏移量
     */
    @GET("/top/playlist")
    suspend fun getTopPlaylists(
        @Query("cat") cat: String = "全部",
        @Query("order") order: String = "hot",
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0
    ): ApiResponse<TopPlaylistsData>
    
    /**
     * 获取相似歌曲
     * @param id 歌曲 ID
     */
    @GET("/simi/song")
    suspend fun getSimilarSongs(
        @Query("id") id: Long
    ): ApiResponse<SimilarSongsData>
    
    /**
     * 获取相似歌单
     * @param id 歌单 ID
     */
    @GET("/simi/playlist")
    suspend fun getSimilarPlaylists(
        @Query("id") id: Long
    ): ApiResponse<SimilarPlaylistsData>
    
    /**
     * 获取相似歌手
     * @param id 歌手 ID
     */
    @GET("/simi/artist")
    suspend fun getSimilarArtists(
        @Query("id") id: Long
    ): ApiResponse<SimilarArtistsData>
    
    /**
     * 获取歌曲热评
     * @param id 歌曲 ID
     * @param limit 返回数量
     * @param offset 偏移量
     */
    @GET("/comment/hot")
    suspend fun getHotComments(
        @Query("id") id: Long,
        @Query("type") type: Int = 0,
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): ApiResponse<HotCommentData>
    
    /**
     * 点赞评论
     * @param id 资源 ID
     * @param cid 评论 ID
     * @param t 操作类型 (1: 点赞, 0: 取消点赞)
     * @param type 资源类型 (0: 歌曲, 1: MV, 2: 歌单, 3: 专辑, 4: 电台, 5: 视频, 6: 动态)
     */
    @GET("/comment/like")
    suspend fun likeComment(
        @Query("id") id: Long,
        @Query("cid") cid: Long,
        @Query("t") t: Int,
        @Query("type") type: Int = 0
    ): ApiResponse<EmptyData>
    
    /**
     * 发送评论
     * @param t 操作类型 (1: 发送, 2: 回复)
     * @param type 资源类型
     * @param id 资源 ID
     * @param content 评论内容
     * @param commentId 回复的评论 ID
     */
    @GET("/comment")
    suspend fun sendComment(
        @Query("t") t: Int,
        @Query("type") type: Int,
        @Query("id") id: Long,
        @Query("content") content: String,
        @Query("commentId") commentId: Long? = null
    ): ApiResponse<EmptyData>
    
    /**
     * 获取视频标签列表
     */
    @GET("/video/group/list")
    suspend fun getVideoGroupList(): ApiResponse<VideoGroupListData>
    
    /**
     * 获取视频分类列表
     */
    @GET("/video/category/list")
    suspend fun getVideoCategoryList(): ApiResponse<VideoCategoryListData>
    
    /**
     * 获取视频URL
     * @param id 视频 ID
     */
    @GET("/video/url")
    suspend fun getVideoUrl(
        @Query("id") id: Long
    ): ApiResponse<VideoUrlData>
    
    /**
     * 获取视频详情
     * @param id 视频 ID
     */
    @GET("/video/detail")
    suspend fun getVideoDetail(
        @Query("id") id: Long
    ): ApiResponse<VideoDetailData>
    
    /**
     * 获取音乐是否可用
     * @param id 歌曲 ID
     */
    @GET("/check/music")
    suspend fun checkMusicAvailable(
        @Query("id") id: Long
    ): ApiResponse<CheckMusicData>
    
    /**
     * 获取音乐VIP信息
     * @param songIds 歌曲 ID 列表，逗号分隔
     */
    @GET("/vip/songs")
    suspend fun getVipSongs(
        @Query("songIds") songIds: String
    ): ApiResponse<VipSongsData>
    
    /**
     * 获取数字专辑详情
     * @param id 专辑 ID
     */
    @GET("/digitalAlbum/detail")
    suspend fun getDigitalAlbumDetail(
        @Query("id") id: Long
    ): ApiResponse<DigitalAlbumDetailData>
    
    /**
     * 获取音乐下载URL
     * @param id 歌曲 ID
     * @param br 码率
     */
    @GET("/song/download/url")
    suspend fun getSongDownloadUrl(
        @Query("id") id: Long,
        @Query("br") br: Int = 999000
    ): ApiResponse<SongDownloadUrlData>
}

// ==================== 数据模型 ====================

/**
 * 空数据
 */
data class EmptyData(
    val code: Int = 200
)

/**
 * 音乐URL数据
 */
data class MusicUrlData(
    val url: String?,
    val size: Long?,
    val level: String?,
    val type: String?,
    // 存在该字段表示返回的是 30~45 秒试听片段
    val freeTrialInfo: Any? = null
)

/**
 * 歌曲详情数据
 */
data class SongDetailData(
    val songs: List<Song>?,
    val privileges: List<Privilege>?
)

/**
 * 歌曲信息
 */
data class Song(
    val id: Long,
    val name: String,
    val ar: List<Artist>?,
    val al: Album?,
    val dt: Long?,
    val mv: Long?,
    val fee: Int?,
    val vip: Boolean?,
    val publishTime: Long?,
    val no: Int?,
    val alia: List<String>?
)

/**
 * 歌手信息
 */
data class Artist(
    val id: Long,
    val name: String,
    val picUrl: String?,
    val alias: List<String>?,
    val briefDesc: String?,
    val albumSize: Int?,
    val musicSize: Int?,
    val mvSize: Int?,
    val followed: Boolean? = null
)

/**
 * 专辑信息
 */
data class Album(
    val id: Long,
    val name: String,
    val picUrl: String?,
    val pic: Long?,
    val publishTime: Long?,
    val size: Int?,
    val description: String?,
    val artist: Artist?
)

/**
 * 权限信息
 */
data class Privilege(
    val id: Long,
    val fee: Int?,
    val payed: Int?,
    val st: Int?,
    val pl: Int?,
    val dl: Int?,
    val sp: Int?,
    val cp: Int?,
    val subp: Int?,
    val cs: Boolean?,
    val maxbr: Int?,
    val fl: Int?,
    val toast: Boolean?
)

/**
 * 歌词数据
 */
data class LyricData(
    val lrc: LyricContent?,
    /** 旧接口 /lyric 返回的逐字歌词（YRC 内容） */
    val klyric: LyricContent?,
    val tlyric: LyricContent?,
    val romalrc: LyricContent?,
    /** 新接口 /lyric/new 返回的逐字歌词 */
    val yrc: LyricContent? = null,
    /** 新接口的逐字翻译 */
    val ytlrc: LyricContent? = null,
    /** 新接口的逐字罗马音 */
    val yromalrc: LyricContent? = null
)

/**
 * 歌词内容
 */
data class LyricContent(
    val lyric: String?,
    val version: Int?
)

/**
 * 喜欢列表数据
 */
data class LikelistData(
    val ids: List<Long>?
)

/**
 * 二维码Key数据
 */
data class QrKeyData(
    val unikey: String?
)

/**
 * 二维码图片数据
 */
data class QrImageData(
    val qrurl: String?,
    val qrimg: String?
)

/**
 * 二维码检查响应
 */
data class QrCheckResponse(
    val code: Int,
    val message: String?,
    val cookie: String?
)

/**
 * 登录数据
 */
data class LoginData(
    val profile: UserProfile?,
    val account: UserAccount?,
    val bindings: List<UserBinding>?
)

/**
 * 用户资料
 */
data class UserProfile(
    val userId: Long,
    val nickname: String?,
    val avatarUrl: String?,
    val backgroundUrl: String?,
    val gender: Int?,
    val birthday: Long?,
    val province: Int?,
    val city: Int?,
    val signature: String?,
    val description: String?,
    val detailDescription: String?,
    val followeds: Int?,
    val follows: Int?,
    val playlistCount: Int?,
    val playlistBeSubscribedCount: Int?
)

/**
 * 用户账号
 */
data class UserAccount(
    val id: Long,
    val userName: String?,
    val type: Int?,
    val status: Int?,
    val vipType: Int?,
    val createTime: Long?,
    val token: String?
)

/**
 * 用户绑定
 */
data class UserBinding(
    val userId: Long,
    val url: String?,
    val expired: Boolean?,
    val bindingTime: Long?
)

/**
 * 登录状态数据
 */
data class LoginStatusData(
    val profile: UserProfile?,
    val account: UserAccount?
)

/**
 * 搜索结果数据
 */
data class SearchResultData(
    val result: SearchResult?
)

/**
 * 搜索结果
 */
data class SearchResult(
    val songs: List<Song>?,
    val albums: List<Album>?,
    val artists: List<Artist>?,
    val playlists: List<Playlist>?,
    val mvs: List<Mv>?,
    val userprofiles: List<UserProfile>?,
    val songCount: Int?,
    val albumCount: Int?,
    val artistCount: Int?,
    val playlistCount: Int?,
    val mvCount: Int?,
    val userprofileCount: Int?
)

/**
 * 歌单信息
 */
data class Playlist(
    val id: Long,
    val name: String?,
    val coverImgUrl: String?,
    // /personalized 等接口返回 picUrl 而非 coverImgUrl
    val picUrl: String?,
    val creator: UserProfile?,
    val description: String?,
    val tags: List<String>?,
    val playCount: Long?,
    val subscribedCount: Long?,
    val trackCount: Int?,
    val createTime: Long?,
    val updateTime: Long?,
    val subscribed: Boolean?
)

/**
 * MV信息
 */
data class Mv(
    val id: Long,
    val name: String?,
    val cover: String?,
    val artistName: String?,
    val artistId: Long?,
    val playCount: Long?,
    val publishTime: Long?,
    val duration: Long?
)

/**
 * 搜索建议数据
 */
data class SearchSuggestData(
    val result: SearchSuggest?
)

/**
 * 搜索建议
 */
data class SearchSuggest(
    val songs: List<Song>?,
    val albums: List<Album>?,
    val artists: List<Artist>?,
    val playlists: List<Playlist>?,
    val order: List<String>?
)

/**
 * 热门搜索数据
 */
data class HotSearchData(
    val data: List<HotSearchItem>?
)

/**
 * 热门搜索项
 */
data class HotSearchItem(
    val searchWord: String?,
    val score: Int?,
    val content: String?,
    val iconType: Int?,
    val iconUrl: String?,
    val url: String?
)

/**
 * Banner数据
 */
data class BannerData(
    val banners: List<Banner>?
)

/**
 * Banner信息
 */
data class Banner(
    @SerializedName("pic")
    val imageUrl: String?,
    val targetId: Long?,
    val targetType: Int?,
    val titleColor: String?,
    val typeTitle: String?,
    val url: String?,
    val ad: Boolean?,
    val song: Song?,
    val video: Video?
)

/**
 * 视频信息
 */
data class Video(
    val id: Long,
    val name: String?,
    val coverUrl: String?,
    val playTime: Long?,
    val duration: Long?,
    val creator: UserProfile?
)

/**
 * 推荐歌曲数据
 */
data class RecommendSongsData(
    val data: List<DailySong>?
)

/**
 * 每日推荐歌曲数据
 */
data class DailyRecommendData(
    val data: List<DailySong>?
)

/**
 * 每日推荐歌曲
 */
data class DailySong(
    val id: Long,
    val name: String?,
    val ar: List<Artist>?,
    val al: Album?,
    val dt: Long?,
    val reason: String?
)

/**
 * 推荐歌单数据
 */
data class PersonalizedPlaylistData(
    @SerializedName("result")
    val recommend: List<Playlist>?
)

/**
 * 私人FM数据
 */
data class PersonalFMData(
    val data: List<FMSong>?
)

/**
 * FM歌曲
 */
data class FMSong(
    val id: Long,
    val name: String?,
    val artists: List<Artist>?,
    val album: Album?,
    val duration: Long?
)

/**
 * 独家放送数据
 */
data class PrivateContentData(
    val result: List<PrivateContent>?
)

/**
 * 独家放送内容
 */
data class PrivateContent(
    val id: Long,
    val name: String?,
    val picUrl: String?,
    val url: String?,
    val type: Int?
)

/**
 * 用户详情数据
 */
data class UserDetailData(
    val profile: UserProfile?,
    val level: Int?,
    val listenSongs: Int?,
    val createTime: Long?
)

/**
 * 用户关注数据
 */
data class UserFollowsData(
    val follow: List<UserProfile>?,
    val more: Boolean?,
    val count: Int?
)

/**
 * 用户粉丝数据
 */
data class UserFollowersData(
    val followeds: List<UserProfile>?,
    val more: Boolean?,
    val count: Int?
)

/**
 * 歌单详情数据
 */
data class PlaylistDetailData(
    val playlist: PlaylistDetail?
)

/**
 * 歌单详情
 */
data class PlaylistDetail(
    val id: Long,
    val name: String?,
    val coverImgUrl: String?,
    val creator: UserProfile?,
    val description: String?,
    val tags: List<String>?,
    val playCount: Long?,
    val subscribedCount: Long?,
    val shareCount: Long?,
    val commentCount: Long?,
    val trackCount: Int?,
    val tracks: List<Song>?,
    val trackIds: List<TrackId>?,
    val createTime: Long?,
    val updateTime: Long?,
    val subscribed: Boolean?
)

/**
 * 歌曲ID
 */
data class TrackId(
    val id: Long,
    val v: Int?
)

/**
 * 歌单分类数据
 */
data class PlaylistCategoryData(
    val all: PlaylistCategory?,
    val sub: List<PlaylistCategory>?,
    val categories: Map<String, String>?
)

/**
 * 歌单分类
 */
data class PlaylistCategory(
    val name: String?,
    val category: String?,
    val hot: Boolean?,
    val activity: Boolean?
)

/**
 * 排行榜数据
 */
data class TopListData(
    val list: List<TopListItem>?
)

/**
 * 排行榜项
 */
data class TopListItem(
    val id: Long,
    val name: String?,
    val coverImgUrl: String?,
    val description: String?,
    val playCount: Long?,
    val updateTime: Long?,
    val tracks: List<Song>?
)

/**
 * 创建歌单数据
 */
data class CreatePlaylistData(
    val id: Long,
    val name: String?
)

/**
 * 歌手详情数据
 */
data class ArtistDetailData(
    val artist: Artist?,
    val hotSongs: List<Song>?
)

/**
 * 歌手歌曲数据
 */
data class ArtistSongsData(
    val songs: List<Song>?,
    val total: Int?,
    val more: Boolean?
)

/**
 * 热门歌手数据
 */
data class HotSingersData(
    val artists: List<Artist>?,
    val more: Boolean?
)

/**
 * 专辑详情数据
 */
data class AlbumDetailData(
    val album: Album?,
    val songs: List<Song>?
)

/**
 * 新专辑数据
 */
data class NewAlbumsData(
    val albums: List<Album>?,
    val total: Int?,
    val more: Boolean?
)

/**
 * 播客列表数据
 */
data class PodcastListData(
    val djRadios: List<DjRadio>?
)

/**
 * 电台信息
 */
data class DjRadio(
    val id: Long,
    val name: String?,
    val picUrl: String?,
    val desc: String?,
    val subCount: Long?,
    val programCount: Int?,
    val createTime: Long?,
    val categoryId: Int?,
    val category: String?,
    val radioFeeType: Int?,
    val feeScope: Int?,
    val buyed: Boolean?
)

/**
 * 电台详情数据
 */
data class RadioDetailData(
    val data: DjRadio?
)

/**
 * 节目数据
 */
data class ProgramsData(
    val programs: List<Program>?,
    val count: Int?,
    val more: Boolean?
)

/**
 * 节目信息
 */
data class Program(
    val id: Long,
    val name: String?,
    val coverUrl: String?,
    val description: String?,
    val createTime: Long?,
    val duration: Long?,
    val listenerCount: Long?,
    val serialNum: Int?,
    val radio: DjRadio?,
    val mainSong: Song?
)

/**
 * MV详情数据
 */
data class MvDetailData(
    val data: MvDetail?
)

/**
 * MV详情
 */
data class MvDetail(
    val id: Long,
    val name: String?,
    val artistName: String?,
    val artistId: Long?,
    val cover: String?,
    val publishTime: String?,
    val desc: String?,
    val playCount: Long?,
    val duration: Long?,
    val brs: Map<String, String>?,
    val subed: Boolean?
)

/**
 * MV URL数据
 */
data class MvUrlData(
    val url: String?,
    val size: Long?,
    val r: Int?
)

/**
 * 心动模式列表数据
 */
data class IntelligenceListData(
    val data: List<IntelligenceSong>?
)

/**
 * 心动模式歌曲
 */
data class IntelligenceSong(
    val id: Long,
    val name: String?,
    val ar: List<Artist>?,
    val al: Album?,
    val dt: Long?,
    val songInfo: Song?
)

/**
 * 评论数据
 */
data class CommentData(
    val comments: List<Comment>?,
    val hotComments: List<Comment>?,
    val topComments: List<Comment>?,
    val total: Int?,
    val more: Boolean?
)

/**
 * 评论信息
 */
data class Comment(
    val user: UserProfile?,
    val commentId: Long?,
    val content: String?,
    val time: Long?,
    val likedCount: Int?,
    val liked: Boolean?,
    val beReplied: List<ReplyComment>?
)

/**
 * 回复评论
 */
data class ReplyComment(
    val user: UserProfile?,
    val content: String?,
    val commentId: Long?
)

/**
 * 歌手专辑数据
 */
data class ArtistAlbumsData(
    val hotAlbums: List<Album>?,
    val more: Boolean?
)

/**
 * 歌手MV数据
 */
data class ArtistMvsData(
    val mvs: List<Mv>?,
    val more: Boolean?
)

/**
 * 歌手描述数据
 */
data class ArtistDescData(
    val briefDesc: String?,
    val introduction: List<ArtistIntro>?
)

/**
 * 歌手简介
 */
data class ArtistIntro(
    val ti: String?,
    val txt: String?
)

/**
 * 用户歌单数据
 */
data class UserPlaylistsData(
    val playlist: List<Playlist>?,
    val more: Boolean?
)

/**
 * 精品歌单数据
 */
data class HighQualityPlaylistsData(
    val playlists: List<Playlist>?,
    val lasttime: Long?,
    val total: Int?,
    val more: Boolean?
)

/**
 * 热门歌单数据
 */
data class TopPlaylistsData(
    val playlists: List<Playlist>?,
    val total: Int?,
    val more: Boolean?
)

/**
 * 相似歌曲数据
 */
data class SimilarSongsData(
    val songs: List<Song>?
)

/**
 * 相似歌单数据
 */
data class SimilarPlaylistsData(
    val playlists: List<Playlist>?
)

/**
 * 相似歌手数据
 */
data class SimilarArtistsData(
    val artists: List<Artist>?
)

/**
 * 热门评论数据
 */
data class HotCommentData(
    val hotComments: List<Comment>?,
    val total: Int?,
    val more: Boolean?
)

/**
 * 视频分组列表数据
 */
data class VideoGroupListData(
    val data: List<VideoGroup>?
)

/**
 * 视频分组
 */
data class VideoGroup(
    val id: Long,
    val name: String?
)

/**
 * 视频分类列表数据
 */
data class VideoCategoryListData(
    val data: List<VideoCategory>?
)

/**
 * 视频分类
 */
data class VideoCategory(
    val id: Long,
    val name: String?
)

/**
 * 视频URL数据
 */
data class VideoUrlData(
    val urls: List<VideoUrl>?
)

/**
 * 视频URL
 */
data class VideoUrl(
    val id: Long,
    val url: String?,
    val size: Long?,
    val validityTime: Int?
)

/**
 * 视频详情数据
 */
data class VideoDetailData(
    val data: VideoDetail?
)

/**
 * 视频详情
 */
data class VideoDetail(
    val vid: String?,
    val title: String?,
    val coverUrl: String?,
    val playTime: Long?,
    val duration: Long?,
    val creator: UserProfile?,
    val description: String?
)

/**
 * 检查音乐数据
 */
data class CheckMusicData(
    val success: Boolean?,
    val message: String?
)

/**
 * VIP歌曲数据
 */
data class VipSongsData(
    val data: List<VipSong>?
)

/**
 * VIP歌曲
 */
data class VipSong(
    val songId: Long,
    val fee: Int?,
    val vip: Boolean?,
    val rights: Int?
)

/**
 * 数字专辑详情数据
 */
data class DigitalAlbumDetailData(
    val products: List<DigitalAlbum>?
)

/**
 * 数字专辑
 */
data class DigitalAlbum(
    val id: Long,
    val name: String?,
    val coverUrl: String?,
    val artistName: String?,
    val publishTime: Long?,
    val description: String?
)

/**
 * 歌曲下载URL数据
 */
data class SongDownloadUrlData(
    val url: String?,
    val size: Long?,
    val br: Int?,
    val type: String?
)

/**
 * 歌曲音质详情数据
 */
data class MusicQualityData(
    val id: Long?,
    val url: String?,
    val br: Int?,
    val size: Long?,
    val level: String?,
    val type: String?
)

/**
 * 默认搜索词数据
 */
data class DefaultSearchKeywordData(
    val showKeyword: String?,
    val realkeyword: String?,
    val searchType: Int?
)

/**
 * 推荐MV数据
 */
data class PersonalizedMvData(
    val result: List<PersonalizedMv>?
)

/**
 * 推荐MV
 */
data class PersonalizedMv(
    val id: Long,
    val name: String?,
    val cover: String?,
    val picUrl: String?,
    val playCount: Long?,
    val artistName: String?,
    val artistId: Long?,
    val duration: Long?
)

/**
 * 推荐电台数据
 */
data class PersonalizedDjProgramData(
    val result: List<PersonalizedDjProgram>?
)

/**
 * 推荐电台
 */
data class PersonalizedDjProgram(
    val id: Long,
    val name: String?,
    val picUrl: String?,
    val program: Program?,
    val radio: DjRadio?
)

/**
 * 新碟上架数据
 */
data class TopAlbumData(
    val albums: List<Album>?,
    val total: Int?,
    val more: Boolean?
)

/**
 * 最新专辑数据
 */
data class AlbumNewestData(
    val albums: List<Album>?
)

/**
 * 历史日推日期列表数据
 */
data class HistoryRecommendSongsData(
    val data: List<HistoryRecommendDate>?
)

/**
 * 历史日推日期
 */
data class HistoryRecommendDate(
    val date: String?,
    val recommendReason: String?
)

/**
 * 历史日推详情数据
 */
data class HistoryRecommendSongsDetailData(
    val data: DailyRecommendData?
)