package com.krelinnbios.neodblite.ui.i18n

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.krelinnbios.neodblite.ui.theme.AppTheme
import com.krelinnbios.neodblite.ui.theme.AppThemeMode
import com.krelinnbios.neodblite.data.model.Category
import com.krelinnbios.neodblite.data.model.ShelfType
import com.krelinnbios.neodblite.data.model.Visibility
import java.util.Locale

enum class AppLanguage(val label: String) {
    SYSTEM("跟随系统"),
    ZH_HANS("简体中文"),
    ZH_HANT("繁體中文"),
    EN("English");

    /**
     * 当前语言对应的 Accept-Language 请求头。NeoDB 服务端按此本地化
     * display_title、brief 等字段，与网页端行为一致。
     */
    val acceptLanguage: String
        get() = when (resolve(this)) {
            ZH_HANS -> "zh-Hans,zh;q=0.9"
            ZH_HANT -> "zh-Hant,zh;q=0.9"
            else -> "en"
        }

    companion object {
        val DEFAULT = SYSTEM

        fun fromName(name: String?): AppLanguage =
            entries.firstOrNull { it.name == name } ?: DEFAULT

        fun resolve(language: AppLanguage): AppLanguage {
            if (language != SYSTEM) return language
            val tag = Locale.getDefault().toLanguageTag().lowercase(Locale.ROOT)
            return when {
                tag.startsWith("zh-hant") || tag.contains("-tw") || tag.contains("-hk") || tag.contains("-mo") -> ZH_HANT
                tag.startsWith("zh") -> ZH_HANS
                else -> EN
            }
        }
    }
}

object AppLanguagePreference {
    private const val PREFS_NAME = "neodb_ui"
    private const val KEY_LANGUAGE = "app_language"

    /** 内存缓存，供 OkHttp 拦截器同步读取（拦截器不能挂起），load/save 时更新。 */
    @Volatile
    var current: AppLanguage = AppLanguage.DEFAULT
        private set

    fun load(context: Context): AppLanguage {
        val name = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
        return AppLanguage.fromName(name).also { current = it }
    }

    fun save(context: Context, language: AppLanguage) {
        current = language
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, language.name)
            .apply()
    }
}

data class AppStrings(
    val navSettings: String,
    val language: String,
    val themeAppearance: String,
    val themeColor: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val all: String,
    val searchScope: String,
    val searchPlaceholder: String,
    val search: String,
    val searchToStart: String,
    val noSearchResults: String,
    val recentSearches: String,
    val clearInput: String,
    val collections: String,
    val createdCollections: String,
    val likedCollections: String,
    val itemsCount: String,
    val noContent: String,
    val loading: String,
    val loadingMore: String,
    val previousPage: String,
    val nextPage: String,
    val selectPage: String,
    val retry: String,
    val noRating: String,
    val unnamedItem: String,
    val networkError: String,
    val myRating: String,
    val loginSubtitle: String,
    val instanceHost: String,
    val login: String,
    val loginHint: String,
    val detail: String,
    val back: String,
    val peopleCountSuffix: String,
    val mark: String,
    val editMark: String,
    val intro: String,
    val expand: String,
    val collapse: String,
    val sources: String,
    val externalLink: String,
    val openInBrowser: String,
    val status: String,
    val rating: String,
    val unrated: String,
    val visibility: String,
    val shortCommentOptional: String,
    val tagsOptional: String,
    val syncToFediverse: String,
    val saveMark: String,
    val deleteMark: String,
    val saved: String,
    val markDeleted: String,
    val communityContent: String,
    val comments: String,
    val reviews: String,
    val notes: String,
    val openCommunityInBrowser: String,
    val noCommunityContent: String,
    val communityLoadFailed: String,
    val homepage: String,
    val username: String,
    val displayName: String,
    val openHomepage: String,
    val shelfOverview: String,
    val totalMarks: String,
    val shelfSynced: String,
    val recentComplete: String,
    val noCompleteItems: String,
    val checkUpdate: String,
    val checking: String,
    val currentVersionPrefix: String,
    val alreadyLatest: String,
    val releasesPage: String,
    val releasesSubtitle: String,
    val appTagline: String,
    val logoutTitle: String,
    val logoutMessage: String,
    val logout: String,
    val cancel: String,
    val notLoggedIn: String,
    val newVersionPrefix: String,
    val downloadFailedPrefix: String,
    val unknownError: String,
    val downloading: String,
    val downloadAndInstall: String,
    val goReleases: String,
    val sourceLabelPrefix: String,
    val feedback: String,
    val supportProject: String,
    val supportMessage: String,
    val wechatAppreciationCode: String,
    val wechatScanInstruction: String,
    val saveImage: String,
    val saveImageFailed: String,
    val saveImagePermissionRequired: String,
    val supportOnAfdian: String,
    val supportAfdianSummary: String,
    val supportOnWeChat: String,
    val supportWeChatSummary: String,
    val hideWeChatCode: String,
    val starOnGitHub: String,
    val autoUpdateCheck: String,
    val autoUpdateCheckSubtitle: String,
    val preparingDownload: String,
    val downloadingAndVerifying: String,
    val sourcePrefix: String,
    val installerOpened: String,
    val updateFailed: String,
    val updateFailedHint: String,
    val targetVersionPrefix: String,
    val newVersionReleased: String,
    val manualDownload: String,
    val later: String,
    val retryAutoUpdate: String,
    val reopenInstaller: String,
    val checkUpdateFailed: String,
    val openDownloadPage: String,
    val openDownloadPageHint: String,
    val themeBlueBlack: String,
    val themeTeal: String,
    val themeGreen: String,
    val themeSakura: String,
    val themePurple: String,
    val themeMistBlue: String,
    val themeApricot: String,
    val themeWineRed: String,
    val themeLavender: String,
    val themeMilkTea: String,
    val themeGraphite: String,
    val close: String,
    val bio: String,
    val noBio: String,
    val specifyMarkDate: String,
    val markDate: String,
    val invalidMarkDate: String,
    val invalidTagInput: String,
    val featuredCollections: String,
    val originalPodcasts: String,
    val trendingNow: String,
    val forYou: String,
    val likeCollection: String,
    val unlikeCollection: String,
    val collectionLiked: String,
    val collectionUnliked: String,
    val setTarget: String,
    val unsetTarget: String,
    val targetAdded: String,
    val targetRemoved: String,
    val targets: String,
    val pagesSuffix: String,
    val episodesSuffix: String,
    val metaAuthor: String,
    val metaTranslator: String,
    val metaDirector: String,
    val metaPlaywright: String,
    val metaArtist: String,
    val metaDeveloper: String,
    val metaPublisher: String,
    val metaPubHouse: String,
    val metaCompany: String,
    val metaHost: String,
    val metaReleaseDate: String,
    val metaPubDate: String,
    val metaOpeningDate: String,
    val metaRegion: String,
    val metaDuration: String,
    val metaEpisodes: String,
    val metaPages: String,
    val metaBinding: String,
    val metaPlatform: String,
    val metaGenre: String
) {
    val uiLanguage: AppLanguage
        get() = when (this) {
            ZH_HANS -> AppLanguage.ZH_HANS
            ZH_HANT -> AppLanguage.ZH_HANT
            else -> AppLanguage.EN
        }

    fun categoryLabel(category: Category?): String {
        val c = category ?: return ""
        return when (this) {
            ZH_HANS -> c.zhHans
            ZH_HANT -> c.zhHant
            EN -> c.en
            else -> c.zhHans
        }
    }

    fun shelfLabel(shelf: ShelfType, category: Category?): String = when (this) {
        ZH_HANS -> shelfLabelZhHans(shelf, category)
        ZH_HANT -> shelfLabelZhHant(shelf, category)
        EN -> shelfLabelEn(shelf, category)
        else -> shelfLabelZhHans(shelf, category)
    }

    fun visibilityLabel(visibility: Visibility): String = when (this) {
        ZH_HANS -> visibility.zhHans
        ZH_HANT -> visibility.zhHant
        EN -> visibility.en
        else -> visibility.zhHans
    }

    fun languageLabel(language: AppLanguage): String = when (language) {
        AppLanguage.SYSTEM -> this.languageSystem
        AppLanguage.ZH_HANS -> "简体中文"
        AppLanguage.ZH_HANT -> "繁體中文"
        AppLanguage.EN -> "English"
    }

    fun themeLabel(theme: AppTheme): String = when (theme) {
        AppTheme.BLUE_BLACK -> themeBlueBlack
        AppTheme.TEAL -> themeTeal
        AppTheme.GREEN -> themeGreen
        AppTheme.SAKURA -> themeSakura
        AppTheme.MIDNIGHT_PURPLE -> themePurple
        AppTheme.MIST_BLUE -> themeMistBlue
        AppTheme.APRICOT -> themeApricot
        AppTheme.WINE_RED -> themeWineRed
        AppTheme.LAVENDER -> themeLavender
        AppTheme.MILK_TEA -> themeMilkTea
        AppTheme.GRAPHITE -> themeGraphite
    }

    fun themeModeLabel(mode: AppThemeMode): String = when (mode) {
        AppThemeMode.SYSTEM -> themeSystem
        AppThemeMode.LIGHT -> themeLight
        AppThemeMode.DARK -> themeDark
    }

    val languageSystem: String
        get() = when (this) {
            ZH_HANS -> "跟随系统"
            ZH_HANT -> "跟隨系統"
            EN -> "System"
            else -> "跟随系统"
        }

    private fun shelfLabelZhHans(shelf: ShelfType, category: Category?): String {
        val verbs = when (category) {
            Category.BOOK -> Triple("想读", "在读", "读过")
            Category.MOVIE, Category.TV, Category.PERFORMANCE -> Triple("想看", "在看", "看过")
            Category.MUSIC, Category.PODCAST -> Triple("想听", "在听", "听过")
            Category.GAME -> Triple("想玩", "在玩", "玩过")
            null -> Triple("想要", "进行中", "已完成")
        }
        return when (shelf) {
            ShelfType.WISHLIST -> verbs.first
            ShelfType.PROGRESS -> verbs.second
            ShelfType.COMPLETE -> verbs.third
            ShelfType.DROPPED -> "搁置"
        }
    }

    private fun shelfLabelZhHant(shelf: ShelfType, category: Category?): String {
        val verbs = when (category) {
            Category.BOOK -> Triple("想讀", "在讀", "讀過")
            Category.MOVIE, Category.TV, Category.PERFORMANCE -> Triple("想看", "在看", "看過")
            Category.MUSIC, Category.PODCAST -> Triple("想聽", "在聽", "聽過")
            Category.GAME -> Triple("想玩", "在玩", "玩過")
            null -> Triple("想要", "進行中", "已完成")
        }
        return when (shelf) {
            ShelfType.WISHLIST -> verbs.first
            ShelfType.PROGRESS -> verbs.second
            ShelfType.COMPLETE -> verbs.third
            ShelfType.DROPPED -> "擱置"
        }
    }

    // 英文措辞对齐 NeoDB 网页端：to read/to watch…、reading/watching…、completed/watched…。
    private fun shelfLabelEn(shelf: ShelfType, category: Category?): String = when (shelf) {
        ShelfType.WISHLIST -> when (category) {
            Category.BOOK -> "To read"
            Category.MUSIC, Category.PODCAST -> "To listen"
            Category.GAME -> "To play"
            else -> "To watch"
        }
        ShelfType.PROGRESS -> when (category) {
            Category.BOOK -> "Reading"
            Category.MUSIC, Category.PODCAST -> "Listening"
            Category.GAME -> "Playing"
            else -> "Watching"
        }
        ShelfType.COMPLETE -> when (category) {
            Category.BOOK -> "Completed"
            Category.MUSIC, Category.PODCAST -> "Listened"
            Category.GAME -> "Played"
            else -> "Watched"
        }
        ShelfType.DROPPED -> "Dropped"
    }
}

private val Category.zhHans: String get() = when (this) {
    Category.BOOK -> "图书"
    Category.MOVIE -> "电影"
    Category.TV -> "剧集"
    Category.MUSIC -> "音乐"
    Category.GAME -> "游戏"
    Category.PODCAST -> "播客"
    Category.PERFORMANCE -> "演出"
}

private val Category.zhHant: String get() = when (this) {
    Category.BOOK -> "圖書"
    Category.MOVIE -> "電影"
    Category.TV -> "劇集"
    Category.MUSIC -> "音樂"
    Category.GAME -> "遊戲"
    Category.PODCAST -> "播客"
    Category.PERFORMANCE -> "演出"
}

private val Category.en: String get() = when (this) {
    Category.BOOK -> "Books"
    Category.MOVIE -> "Movies"
    Category.TV -> "TV"
    Category.MUSIC -> "Music"
    Category.GAME -> "Games"
    Category.PODCAST -> "Podcasts"
    Category.PERFORMANCE -> "Performances"
}

private val Visibility.zhHans: String get() = when (this) {
    Visibility.PUBLIC -> "公开"
    Visibility.FOLLOWERS -> "仅关注者"
    Visibility.PRIVATE -> "仅自己"
}

private val Visibility.zhHant: String get() = when (this) {
    Visibility.PUBLIC -> "公開"
    Visibility.FOLLOWERS -> "僅關注者"
    Visibility.PRIVATE -> "僅自己"
}

private val Visibility.en: String get() = when (this) {
    Visibility.PUBLIC -> "Public"
    Visibility.FOLLOWERS -> "Followers only"
    Visibility.PRIVATE -> "Private"
}

val ZH_HANS = AppStrings(
    navSettings = "设置",
    language = "语言",
    themeAppearance = "外观",
    themeColor = "主题色",
    themeSystem = "跟随系统",
    themeLight = "浅色",
    themeDark = "深色",
    all = "全部",
    searchScope = "选择搜索范围",
    searchPlaceholder = "输入名字搜索",
    search = "搜索",
    searchToStart = "按搜索键开始搜索",
    noSearchResults = "没有找到相关条目",
    recentSearches = "最近搜索",
    clearInput = "清空",
    collections = "我的合集",
    createdCollections = "我创建的",
    likedCollections = "我收藏的",
    itemsCount = "条目",
    noContent = "暂无内容",
    loading = "加载中…",
    loadingMore = "加载中…",
    previousPage = "上一页",
    nextPage = "下一页",
    selectPage = "选择页码",
    retry = "重试",
    noRating = "暂无评分",
    unnamedItem = "未命名条目",
    networkError = "网络异常，请稍后重试",
    myRating = "我的评分",
    loginSubtitle = "登录你的 NeoDB 实例，开始标记书影音游",
    instanceHost = "实例域名",
    login = "登录",
    loginHint = "将在应用内打开实例授权页，授权后自动完成登录。NeoDB 是去中心化平台，默认实例为 neodb.social，也可填写其它兼容实例。",
    detail = "详情",
    back = "返回",
    peopleCountSuffix = " 人",
    mark = "标记",
    editMark = "修改标记",
    intro = "简介",
    expand = "展开",
    collapse = "收起",
    sources = "来源",
    externalLink = "外部链接",
    openInBrowser = "在浏览器中打开",
    status = "状态",
    rating = "评分",
    unrated = "未评分",
    visibility = "可见性",
    shortCommentOptional = "短评（可选）",
    tagsOptional = "标签（仅空格分隔）",
    syncToFediverse = "同步到联邦宇宙",
    saveMark = "保存标记",
    deleteMark = "删除标记",
    saved = "已保存",
    markDeleted = "已删除标记",
    communityContent = "社区内容",
    comments = "短评",
    reviews = "长评",
    notes = "笔记",
    openCommunityInBrowser = "打开网页端查看全部",
    noCommunityContent = "暂无公开内容",
    communityLoadFailed = "社区内容加载失败",
    homepage = "主页",
    username = "用户名",
    displayName = "显示名",
    openHomepage = "在浏览器中打开主页",
    shelfOverview = "书架概览",
    totalMarks = "累计标记",
    shelfSynced = "已同步当前账号书架数据",
    recentComplete = "最近完成",
    noCompleteItems = "还没有完成的条目",
    checkUpdate = "检查更新",
    checking = "检查中…",
    currentVersionPrefix = "当前版本 v",
    alreadyLatest = "已是最新版本",
    releasesPage = "Releases 页面",
    releasesSubtitle = "在浏览器中查看历史版本",
    appTagline = "NeoDB Lite · 非官方 NeoDB 客户端",
    logoutTitle = "退出登录",
    logoutMessage = "将清除本地保存的登录令牌，需要重新授权才能继续使用。",
    logout = "退出账号",
    cancel = "取消",
    notLoggedIn = "未登录",
    newVersionPrefix = "发现新版本 ",
    downloadFailedPrefix = "下载失败：",
    unknownError = "未知错误",
    downloading = "下载中…",
    downloadAndInstall = "下载并安装",
    goReleases = "前往 Releases",
    sourceLabelPrefix = "源",
    feedback = "问题反馈",
    supportProject = "支持项目",
    supportMessage = "感谢使用 NeoDB Lite，你的支持有助于项目持续维护。",
    wechatAppreciationCode = "微信赞赏码",
    wechatScanInstruction = "长按保存，用微信扫一扫识别。",
    supportOnAfdian = "爱发电",
    supportAfdianSummary = "金额自选",
    supportOnWeChat = "微信赞赏",
    supportWeChatSummary = "展开二维码，用微信扫一扫",
    hideWeChatCode = "收起二维码",
    saveImage = "保存图片",
    saveImageFailed = "图片保存失败",
    saveImagePermissionRequired = "保存图片需要存储权限",
    starOnGitHub = "去 GitHub 点 Star",
    autoUpdateCheck = "自动版本更新",
    autoUpdateCheckSubtitle = "软件启动时自动检查新版本",
    preparingDownload = "正在准备下载…",
    downloadingAndVerifying = "正在下载并校验 APK",
    sourcePrefix = "来源：",
    installerOpened = "系统安装器已打开。若安装失败，可返回此处选择手动下载。",
    updateFailed = "自动更新失败：",
    updateFailedHint = "请使用“手动下载”前往 GitHub Releases。",
    targetVersionPrefix = "目标版本：",
    newVersionReleased = "新版本已经发布。",
    manualDownload = "手动下载",
    later = "稍后",
    retryAutoUpdate = "重试自动更新",
    reopenInstaller = "重新打开安装器",
    checkUpdateFailed = "自动检查更新失败",
    openDownloadPage = "打开下载页",
    openDownloadPageHint = "可以前往 GitHub Releases 手动检查并下载最新版本。",
    themeBlueBlack = "靛蓝",
    themeTeal = "青绿",
    themeGreen = "森绿",
    themeSakura = "樱粉",
    themePurple = "暮紫",
    themeMistBlue = "雾蓝",
    themeApricot = "杏橙",
    themeWineRed = "酒红",
    themeLavender = "薰紫",
    themeMilkTea = "奶茶",
    themeGraphite = "石墨",
    close = "关闭",
    bio = "个人简介",
    noBio = "暂无简介",
    specifyMarkDate = "指定标记日期",
    markDate = "标记日期",
    invalidMarkDate = "请输入有效日期",
    invalidTagInput = "标签不能包含逗号、中文逗号或顿号",
    featuredCollections = "收藏单",
    originalPodcasts = "原创播客",
    trendingNow = "当前热门",
    forYou = "为你推荐",
    likeCollection = "收藏",
    unlikeCollection = "取消收藏",
    collectionLiked = "已收藏",
    collectionUnliked = "已取消收藏",
    setTarget = "设为目标",
    unsetTarget = "取消目标",
    targetAdded = "已设为目标",
    targetRemoved = "已取消目标",
    targets = "当前目标",
    pagesSuffix = "页",
    episodesSuffix = "集",
    metaAuthor = "作者",
    metaTranslator = "译者",
    metaDirector = "导演",
    metaPlaywright = "编剧",
    metaArtist = "艺术家",
    metaDeveloper = "开发者",
    metaPublisher = "出版发行",
    metaPubHouse = "出版社",
    metaCompany = "厂牌",
    metaHost = "主播",
    metaReleaseDate = "发布日期",
    metaPubDate = "发行时间",
    metaOpeningDate = "上演日期",
    metaRegion = "制片国家/地区",
    metaDuration = "时长",
    metaEpisodes = "集数",
    metaPages = "页数",
    metaBinding = "装帧",
    metaPlatform = "平台",
    metaGenre = "类型"
)

val ZH_HANT = ZH_HANS.copy(
    navSettings = "設定",
    language = "語言",
    themeAppearance = "外觀",
    themeColor = "主題色",
    themeSystem = "跟隨系統",
    themeLight = "淺色",
    themeDark = "深色",
    all = "全部",
    searchScope = "選擇搜尋範圍",
    searchPlaceholder = "輸入名稱搜尋",
    search = "搜尋",
    searchToStart = "按搜尋鍵開始搜尋",
    noSearchResults = "找不到相關條目",
    recentSearches = "最近搜尋",
    clearInput = "清空",
    collections = "我的合集",
    createdCollections = "我建立的",
    likedCollections = "我收藏的",
    itemsCount = "條目",
    noContent = "暫無內容",
    loading = "載入中…",
    loadingMore = "載入中…",
    previousPage = "上一頁",
    nextPage = "下一頁",
    selectPage = "選擇頁碼",
    retry = "重試",
    noRating = "暫無評分",
    unnamedItem = "未命名條目",
    networkError = "網路異常，請稍後再試",
    myRating = "我的評分",
    loginSubtitle = "登入你的 NeoDB 實例，開始標記書影音遊",
    instanceHost = "實例網域",
    login = "登入",
    loginHint = "將在應用內開啟實例授權頁，授權後自動完成登入。NeoDB 是去中心化平台，預設實例為 neodb.social，也可填寫其他相容實例。",
    detail = "詳情",
    back = "返回",
    peopleCountSuffix = " 人",
    mark = "標記",
    editMark = "修改標記",
    intro = "簡介",
    expand = "展開",
    collapse = "收起",
    sources = "來源",
    externalLink = "外部連結",
    openInBrowser = "在瀏覽器中開啟",
    status = "狀態",
    rating = "評分",
    unrated = "未評分",
    visibility = "可見性",
    shortCommentOptional = "短評（可選）",
    tagsOptional = "標籤（僅空格分隔）",
    syncToFediverse = "同步到聯邦宇宙",
    saveMark = "儲存標記",
    deleteMark = "刪除標記",
    saved = "已儲存",
    markDeleted = "已刪除標記",
    communityContent = "社群內容",
    comments = "短評",
    reviews = "長評",
    notes = "筆記",
    openCommunityInBrowser = "開啟網頁端查看全部",
    noCommunityContent = "暫無公開內容",
    communityLoadFailed = "社群內容載入失敗",
    homepage = "主頁",
    username = "使用者名稱",
    displayName = "顯示名稱",
    openHomepage = "在瀏覽器中開啟主頁",
    shelfOverview = "書架概覽",
    totalMarks = "累計標記",
    shelfSynced = "已同步目前帳號書架資料",
    recentComplete = "最近完成",
    noCompleteItems = "還沒有完成的條目",
    checkUpdate = "檢查更新",
    checking = "檢查中…",
    currentVersionPrefix = "目前版本 v",
    alreadyLatest = "已是最新版本",
    releasesSubtitle = "在瀏覽器中查看歷史版本",
    appTagline = "NeoDB Lite · 非官方 NeoDB 用戶端",
    logoutTitle = "登出",
    logoutMessage = "將清除本機儲存的登入令牌，需要重新授權才能繼續使用。",
    logout = "登出帳號",
    cancel = "取消",
    notLoggedIn = "未登入",
    newVersionPrefix = "發現新版本 ",
    downloadFailedPrefix = "下載失敗：",
    unknownError = "未知錯誤",
    downloading = "下載中…",
    downloadAndInstall = "下載並安裝",
    goReleases = "前往 Releases",
    sourceLabelPrefix = "來源",
    feedback = "問題回饋",
    supportProject = "支持專案",
    supportMessage = "感謝使用 NeoDB Lite，你的支持有助於專案持續維護。",
    wechatAppreciationCode = "微信讚賞碼",
    wechatScanInstruction = "長按儲存，用微信掃一掃辨識。",
    supportOnAfdian = "愛發電",
    supportAfdianSummary = "金額自選",
    supportOnWeChat = "微信贊賞",
    supportWeChatSummary = "展開二維碼，用微信掃一掃",
    hideWeChatCode = "收起二維碼",
    saveImage = "儲存圖片",
    saveImageFailed = "圖片儲存失敗",
    saveImagePermissionRequired = "儲存圖片需要儲存空間權限",
    starOnGitHub = "去 GitHub 點 Star",
    autoUpdateCheck = "自動版本更新",
    autoUpdateCheckSubtitle = "軟體啟動時自動檢查新版本",
    preparingDownload = "正在準備下載…",
    downloadingAndVerifying = "正在下載並校驗 APK",
    sourcePrefix = "來源：",
    installerOpened = "系統安裝器已打開。若安裝失敗，可返回此處選擇手動下載。",
    updateFailed = "自動更新失敗：",
    updateFailedHint = "請使用「手動下載」前往 GitHub Releases。",
    targetVersionPrefix = "目標版本：",
    newVersionReleased = "新版本已經發布。",
    manualDownload = "手動下載",
    later = "稍後",
    retryAutoUpdate = "重試自動更新",
    reopenInstaller = "重新打開安裝器",
    checkUpdateFailed = "自動檢查更新失敗",
    openDownloadPage = "打開下載頁",
    openDownloadPageHint = "可以前往 GitHub Releases 手動檢查並下載最新版本。",
    themeBlueBlack = "靛藍",
    themeTeal = "青綠",
    themeGreen = "森綠",
    themeSakura = "櫻粉",
    themePurple = "暮紫",
    themeMistBlue = "霧藍",
    themeApricot = "杏橙",
    themeWineRed = "酒紅",
    themeLavender = "薰紫",
    themeMilkTea = "奶茶",
    themeGraphite = "石墨",
    close = "關閉",
    bio = "個人簡介",
    noBio = "暫無簡介",
    specifyMarkDate = "指定標記日期",
    markDate = "標記日期",
    invalidMarkDate = "請輸入有效日期",
    invalidTagInput = "標籤不能包含逗號、中文逗號或頓號",
    featuredCollections = "收藏單",
    originalPodcasts = "原創播客",
    trendingNow = "當前熱門",
    forYou = "為你推薦",
    likeCollection = "收藏",
    unlikeCollection = "取消收藏",
    collectionLiked = "已收藏",
    collectionUnliked = "已取消收藏",
    setTarget = "設為目標",
    unsetTarget = "取消目標",
    targetAdded = "已設為目標",
    targetRemoved = "已取消目標",
    targets = "當前目標",
    pagesSuffix = "頁",
    episodesSuffix = "集",
    metaAuthor = "作者",
    metaTranslator = "譯者",
    metaDirector = "導演",
    metaPlaywright = "編劇",
    metaArtist = "藝術家",
    metaDeveloper = "開發者",
    metaPublisher = "出版發行",
    metaPubHouse = "出版社",
    metaCompany = "廠牌",
    metaHost = "主播",
    metaReleaseDate = "發布日期",
    metaPubDate = "發行時間",
    metaOpeningDate = "上演日期",
    metaRegion = "製片國家/地區",
    metaDuration = "時長",
    metaEpisodes = "集數",
    metaPages = "頁數",
    metaBinding = "裝幀",
    metaPlatform = "平臺",
    metaGenre = "類型"
)

val EN = ZH_HANS.copy(
    navSettings = "Settings",
    language = "Language",
    themeAppearance = "Appearance",
    themeColor = "Theme color",
    themeSystem = "Follow system",
    themeLight = "Light",
    themeDark = "Dark",
    all = "All",
    searchScope = "Choose search scope",
    searchPlaceholder = "Search by name",
    search = "Search",
    searchToStart = "Press search to begin",
    noSearchResults = "No matching items",
    recentSearches = "Recent searches",
    clearInput = "Clear",
    collections = "My collections",
    createdCollections = "Created by me",
    likedCollections = "Liked by me",
    itemsCount = "items",
    noContent = "No content yet",
    loading = "Loading…",
    loadingMore = "Loading…",
    previousPage = "Previous page",
    nextPage = "Next page",
    selectPage = "Select page",
    retry = "Retry",
    noRating = "No rating",
    unnamedItem = "Untitled item",
    networkError = "Network error. Please try again later.",
    myRating = "My rating",
    loginSubtitle = "Log in to your NeoDB instance and start tracking media",
    instanceHost = "Instance domain",
    login = "Log in",
    loginHint = "The authorization page opens inside the app and signs in after approval. NeoDB is decentralized; neodb.social is the default, but compatible instances also work.",
    detail = "Details",
    back = "Back",
    peopleCountSuffix = " people",
    mark = "Mark",
    editMark = "Edit mark",
    intro = "Overview",
    expand = "Expand",
    collapse = "Collapse",
    sources = "Sources",
    externalLink = "External link",
    openInBrowser = "Open in browser",
    status = "Status",
    rating = "Rating",
    unrated = "Unrated",
    visibility = "Visibility",
    shortCommentOptional = "Short comment (optional)",
    tagsOptional = "Tags (spaces only)",
    syncToFediverse = "Post to Fediverse",
    saveMark = "Save mark",
    deleteMark = "Delete mark",
    saved = "Saved",
    markDeleted = "Mark deleted",
    communityContent = "Community",
    comments = "Comments",
    reviews = "Reviews",
    notes = "Notes",
    openCommunityInBrowser = "Open web page for all activity",
    noCommunityContent = "No public content yet",
    communityLoadFailed = "Failed to load community content",
    homepage = "Home page",
    username = "Username",
    displayName = "Display name",
    openHomepage = "Open profile in browser",
    shelfOverview = "Shelf overview",
    totalMarks = "Total marks",
    shelfSynced = "Synced from the current account shelf",
    recentComplete = "Recently completed",
    noCompleteItems = "No completed items yet",
    checkUpdate = "Check for updates",
    checking = "Checking…",
    currentVersionPrefix = "Current version v",
    alreadyLatest = "Already up to date",
    releasesPage = "Releases page",
    releasesSubtitle = "View release history in the browser",
    appTagline = "NeoDB Lite · Unofficial NeoDB client",
    logoutTitle = "Log out",
    logoutMessage = "This clears the saved login token. You will need to authorize again before continuing.",
    logout = "Sign out",
    cancel = "Cancel",
    notLoggedIn = "Not logged in",
    newVersionPrefix = "New version ",
    downloadFailedPrefix = "Download failed: ",
    unknownError = "Unknown error",
    downloading = "Downloading…",
    downloadAndInstall = "Download and install",
    goReleases = "Open Releases",
    sourceLabelPrefix = "Source",
    feedback = "Report an issue",
    supportProject = "Support the project",
    supportMessage = "Thanks for using NeoDB Lite. Your support helps me maintain it.",
    wechatAppreciationCode = "WeChat tipping code",
    wechatScanInstruction = "Touch and hold to save, then scan from your album in WeChat.",
    supportOnAfdian = "Afdian",
    supportAfdianSummary = "Choose an amount",
    supportOnWeChat = "WeChat",
    supportWeChatSummary = "Show the QR code to scan in WeChat",
    hideWeChatCode = "Hide the QR code",
    saveImage = "Save image",
    saveImageFailed = "Couldn’t save the image",
    saveImagePermissionRequired = "Storage permission is required to save the image",
    starOnGitHub = "Star on GitHub",
    autoUpdateCheck = "Auto-update",
    autoUpdateCheckSubtitle = "Check for updates on app launch",
    preparingDownload = "Preparing download…",
    downloadingAndVerifying = "Downloading and verifying APK",
    sourcePrefix = "Source: ",
    installerOpened = "System installer opened. If installation fails, use manual download.",
    updateFailed = "Auto-update failed: ",
    updateFailedHint = "Use \"Manual download\" to open GitHub Releases.",
    targetVersionPrefix = "Target version: ",
    newVersionReleased = "A new version is available.",
    manualDownload = "Manual download",
    later = "Later",
    retryAutoUpdate = "Retry auto-update",
    reopenInstaller = "Reopen installer",
    checkUpdateFailed = "Auto check failed",
    openDownloadPage = "Open download page",
    openDownloadPageHint = "You can check and download the latest version manually on GitHub Releases.",
    themeBlueBlack = "Indigo",
    themeTeal = "Teal",
    themeGreen = "Forest Green",
    themeSakura = "Sakura Pink",
    themePurple = "Twilight Purple",
    themeMistBlue = "Mist Blue",
    themeApricot = "Apricot",
    themeWineRed = "Wine Red",
    themeLavender = "Lavender",
    themeMilkTea = "Milk Tea",
    themeGraphite = "Graphite",
    close = "Close",
    bio = "Bio",
    noBio = "No bio yet",
    specifyMarkDate = "Specify mark date",
    markDate = "Mark date",
    invalidMarkDate = "Enter a valid date",
    invalidTagInput = "Tags cannot contain commas or ideographic commas",
    featuredCollections = "Featured collections",
    originalPodcasts = "Fediverse originals",
    trendingNow = "Trending now",
    forYou = "For you",
    likeCollection = "Like collection",
    unlikeCollection = "Unlike collection",
    collectionLiked = "Added to liked collections",
    collectionUnliked = "Removed from liked collections",
    setTarget = "Set as target",
    unsetTarget = "Stop tracking",
    targetAdded = "Added to targets",
    targetRemoved = "Removed from targets",
    targets = "Current targets",
    pagesSuffix = "p",
    episodesSuffix = " eps",
    metaAuthor = "Author",
    metaTranslator = "Translator",
    metaDirector = "Director",
    metaPlaywright = "Playwright",
    metaArtist = "Artist",
    metaDeveloper = "Developer",
    metaPublisher = "Publisher",
    metaPubHouse = "Publishing house",
    metaCompany = "Label",
    metaHost = "Host",
    metaReleaseDate = "Release date",
    metaPubDate = "Publication date",
    metaOpeningDate = "Opening date",
    metaRegion = "Origin country",
    metaDuration = "Duration",
    metaEpisodes = "Episodes",
    metaPages = "Pages",
    metaBinding = "Binding",
    metaPlatform = "Platform",
    metaGenre = "Genre"
)

fun appStringsFor(language: AppLanguage): AppStrings = when (AppLanguage.resolve(language)) {
    AppLanguage.ZH_HANS -> ZH_HANS
    AppLanguage.ZH_HANT -> ZH_HANT
    AppLanguage.EN -> EN
    AppLanguage.SYSTEM -> ZH_HANS
}

val LocalAppStrings = staticCompositionLocalOf { ZH_HANS }
