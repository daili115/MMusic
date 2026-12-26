# MMusic（AlgerMusicPlayer Android）

基于网易云 API 的安卓第三方音乐播放器，采用 Jetpack Compose + Media3 全新实现，UI 参考 Apple Music 设计语言。

## 功能特性

- 🎵 在线搜索、推荐歌单、排行榜、私人 FM、每日推荐
- 🎨 Apple Music 风格界面：液态玻璃质感、简洁排版
- 📱 **横屏沉浸式播放页**：手机横屏时自动切换——浅色专辑取色背景、黑胶大封面、大字号歌词跟随滚动、悬浮播放胶囊
- 🎤 Apple Music 风格歌词页：逐字卡拉OK、翻译/罗马音双语显示、点击歌词行跳转进度
- 📺 Android TV 适配：遥控器焦点导航、自动隐藏控制条、大字号歌词
- 📥 歌曲下载、播放历史、我的收藏、最近播放
- ⏻ 后台播放（前台服务）、系统媒体通知栏控制、蓝牙控制
- 🌗 主题模式（跟随系统/浅色/深色）、英文衬线字体选项

## 截图

| 首页 | 播放页 |
|:---:|:---:|
| ![首页](screenshots/home.png) | ![播放页](screenshots/player.png) |

| 竖屏歌词页 | 横屏沉浸播放页 |
|:---:|:---:|
| ![竖屏歌词页](screenshots/lyric.png) | ![横屏沉浸播放页](screenshots/landscape.png) |

## 下载

前往 [Releases](https://github.com/daili115/MMusic/releases) 下载最新 APK，直接安装即可（需允许安装未知来源应用）。

支持机型：

- Android 7.0（API 24）及以上的**手机**
- Android TV 盒子 / 电视（`tv` flavor 版本）

## 构建

```bash
# 手机版
./gradlew :app:assemblePhoneRelease

# 电视版
./gradlew :app:assembleTvRelease
```

产物位于 `app/build/outputs/apk/{phone|tv}/release/`。

使用 Android Studio 打开项目根目录，直接 Run 亦可（需配置 Android SDK）。

## 项目结构

```
app/src/main/java/com/alger/music/
├── data/          # 数据层：网络、数据库(Room)、仓库、缓存
├── player/        # 播放：Media3 播放器、MediaSession、多音源解析
├── ui/
│   ├── screens/   # 页面：首页/搜索/播放/歌词/歌手/设置等
│   ├── components/# 组件：歌词视图、迷你播放器、列表项等
│   └── theme/     # 主题与字体
└── service/       # 前台播放服务、下载服务
```

## 免责声明

本项目仅供个人学习与技术研究，不提供任何音乐上传/下载存储服务，所有音源均来自公开网络接口。请支持正版音乐，于 24 小时内自觉删除试用内容。如侵害了您的权益，请提 Issue 联系删除。

## 致谢

- [AlgerMusicPlayer](https://github.com/AlgerMusicPlayer/AlgerMusicPlayer) —— 桌面端原版项目，本安卓版与其 API 体系同源
- [GD 音乐台](https://music.gdstudio.xyz) —— 音源解析兜底
- Jetpack Compose / Media3 / Coil / Room / Hilt / Kotlinx Serialization
