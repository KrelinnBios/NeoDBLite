package com.krelinnbios.neodblite.util

import com.krelinnbios.neodblite.ui.i18n.AppLanguage
import java.util.Locale

/**
 * 将 NeoDB API 返回的规范化代码（类型 slug、ISO 国家代码、游戏平台 slug）
 * 按当前应用语言映射为与网页端一致的本地化名称；未命中的自定义值原样保留。
 */
object NeoDBTaxonomy {

    private data class LocalizedLabel(
        val zhHans: String,
        val zhHant: String,
        val en: String
    ) {
        fun pick(language: AppLanguage): String = when (AppLanguage.resolve(language)) {
            AppLanguage.ZH_HANS -> zhHans
            AppLanguage.ZH_HANT -> zhHant
            else -> en
        }
    }

    private val genres: Map<String, LocalizedLabel> = mapOf(
        "action" to LocalizedLabel("动作", "動作", "Action"),
        "adventure" to LocalizedLabel("冒险", "冒險", "Adventure"),
        "comedy" to LocalizedLabel("喜剧", "喜劇", "Comedy"),
        "drama" to LocalizedLabel("剧情", "劇情", "Drama"),
        "fantasy" to LocalizedLabel("奇幻", "奇幻", "Fantasy"),
        "horror" to LocalizedLabel("恐怖", "恐怖", "Horror"),
        "mystery" to LocalizedLabel("悬疑", "懸疑", "Mystery"),
        "romance" to LocalizedLabel("爱情", "愛情", "Romance"),
        "sci-fi" to LocalizedLabel("科幻", "科幻", "Sci-Fi"),
        "thriller" to LocalizedLabel("惊悚", "驚悚", "Thriller"),
        "animation" to LocalizedLabel("动画", "動畫", "Animation"),
        "documentary" to LocalizedLabel("纪录片", "紀錄片", "Documentary"),
        "family" to LocalizedLabel("家庭", "家庭", "Family"),
        "history" to LocalizedLabel("历史", "歷史", "History"),
        "biographical" to LocalizedLabel("传记", "傳記", "Biographical"),
        "war" to LocalizedLabel("战争", "戰爭", "War"),
        "western" to LocalizedLabel("西部", "西部", "Western"),
        "crime" to LocalizedLabel("犯罪", "犯罪", "Crime"),
        "sports" to LocalizedLabel("运动", "運動", "Sports"),
        "music" to LocalizedLabel("音乐", "音樂", "Music"),
        "film-noir" to LocalizedLabel("黑色电影", "黑色電影", "Film Noir"),
        "musical" to LocalizedLabel("音乐剧", "音樂劇", "Musical"),
        "reality" to LocalizedLabel("真人秀", "真人秀", "Reality"),
        "talk-show" to LocalizedLabel("脱口秀", "脫口秀", "Talk Show"),
        "news" to LocalizedLabel("新闻", "新聞", "News"),
        "game-show" to LocalizedLabel("游戏竞赛", "遊戲競賽", "Game Show"),
        "martial-arts" to LocalizedLabel("武侠", "武俠", "Martial Arts"),
        "period-drama" to LocalizedLabel("古装", "古裝", "Period Drama"),
        "superhero" to LocalizedLabel("超级英雄", "超級英雄", "Superhero"),
        "disaster" to LocalizedLabel("灾难", "災難", "Disaster"),
        "erotic" to LocalizedLabel("情色", "情色", "Erotic"),
        "short-film" to LocalizedLabel("短片", "短片", "Short Film"),
        "lgbtq" to LocalizedLabel("LGBTQ", "LGBTQ", "LGBTQ"),
        "tv-movie" to LocalizedLabel("电视电影", "電視電影", "TV Movie"),
        "rock" to LocalizedLabel("摇滚", "搖滾", "Rock"),
        "pop" to LocalizedLabel("流行", "流行", "Pop"),
        "hip-hop" to LocalizedLabel("嘻哈", "嘻哈", "Hip Hop"),
        "electronic" to LocalizedLabel("电子", "電子", "Electronic"),
        "jazz" to LocalizedLabel("爵士", "爵士", "Jazz"),
        "classical" to LocalizedLabel("古典", "古典", "Classical"),
        "blues" to LocalizedLabel("蓝调", "藍調", "Blues"),
        "country" to LocalizedLabel("乡村", "鄉村", "Country"),
        "folk" to LocalizedLabel("民谣", "民謠", "Folk"),
        "r-and-b" to LocalizedLabel("节奏布鲁斯", "節奏藍調", "R&B"),
        "metal" to LocalizedLabel("金属", "金屬", "Metal"),
        "punk" to LocalizedLabel("朋克", "龐克", "Punk"),
        "soul" to LocalizedLabel("灵魂乐", "靈魂樂", "Soul"),
        "reggae" to LocalizedLabel("雷鬼", "雷鬼", "Reggae"),
        "latin" to LocalizedLabel("拉丁", "拉丁", "Latin"),
        "world-music" to LocalizedLabel("世界音乐", "世界音樂", "World Music"),
        "ambient" to LocalizedLabel("氛围", "氛圍", "Ambient"),
        "new-age" to LocalizedLabel("新世纪", "新世紀", "New Age"),
        "indie" to LocalizedLabel("独立", "獨立", "Indie"),
        "alternative" to LocalizedLabel("另类", "另類", "Alternative"),
        "dance" to LocalizedLabel("舞曲", "舞曲", "Dance"),
        "funk" to LocalizedLabel("放克", "放克", "Funk"),
        "gospel" to LocalizedLabel("福音", "福音", "Gospel"),
        "soundtrack" to LocalizedLabel("原声", "原聲", "Soundtrack"),
        "k-pop" to LocalizedLabel("韩流", "韓流", "K-Pop"),
        "easy-listening" to LocalizedLabel("轻音乐", "輕音樂", "Easy Listening"),
        "rpg" to LocalizedLabel("角色扮演", "角色扮演", "RPG"),
        "strategy" to LocalizedLabel("策略", "策略", "Strategy"),
        "simulation" to LocalizedLabel("模拟", "模擬", "Simulation"),
        "racing" to LocalizedLabel("竞速", "競速", "Racing"),
        "puzzle" to LocalizedLabel("益智", "益智", "Puzzle"),
        "platformer" to LocalizedLabel("平台跳跃", "平臺跳躍", "Platformer"),
        "shooter" to LocalizedLabel("射击", "射擊", "Shooter"),
        "fighting" to LocalizedLabel("格斗", "格鬥", "Fighting"),
        "survival" to LocalizedLabel("生存", "生存", "Survival"),
        "sandbox" to LocalizedLabel("沙盒", "沙盒", "Sandbox"),
        "roguelike" to LocalizedLabel("Rogue 类", "Rogue 類", "Roguelike"),
        "visual-novel" to LocalizedLabel("视觉小说", "視覺小說", "Visual Novel"),
        "card-game" to LocalizedLabel("卡牌", "卡牌", "Card Game"),
        "board-game" to LocalizedLabel("桌游", "桌遊", "Board Game"),
        "arcade" to LocalizedLabel("街机", "街機", "Arcade"),
        "mmo" to LocalizedLabel("大型多人在线", "大型多人線上", "MMO"),
        "moba" to LocalizedLabel("多人在线竞技", "多人線上競技", "MOBA"),
        "pinball" to LocalizedLabel("弹球", "彈球", "Pinball"),
        "point-and-click" to LocalizedLabel("点击冒险", "點擊冒險", "Point-and-Click"),
        "casual" to LocalizedLabel("休闲", "休閒", "Casual"),
        "opera" to LocalizedLabel("歌剧", "歌劇", "Opera"),
        "ballet" to LocalizedLabel("芭蕾", "芭蕾", "Ballet"),
        "play" to LocalizedLabel("戏剧", "戲劇", "Play"),
        "huaju" to LocalizedLabel("话剧", "話劇", "Huaju"),
        "xiqu" to LocalizedLabel("戏曲", "戲曲", "Xiqu"),
        "true-crime" to LocalizedLabel("真实犯罪", "真實犯罪", "True Crime"),
        "self-help" to LocalizedLabel("自我提升", "自我提升", "Self-Help"),
        "business" to LocalizedLabel("商业", "商業", "Business"),
        "technology" to LocalizedLabel("科技", "科技", "Technology"),
        "education" to LocalizedLabel("教育", "教育", "Education"),
        "religion" to LocalizedLabel("宗教", "宗教", "Religion"),
        "leisure" to LocalizedLabel("生活休闲", "生活休閒", "Leisure"),
        "health" to LocalizedLabel("健康", "健康", "Health")
    )

    private val platforms: Map<String, LocalizedLabel> = mapOf(
        "windows" to LocalizedLabel("Windows", "Windows", "Windows"),
        "mac" to LocalizedLabel("macOS", "macOS", "macOS"),
        "linux" to LocalizedLabel("Linux", "Linux", "Linux"),
        "dos" to LocalizedLabel("DOS", "DOS", "DOS"),
        "amiga" to LocalizedLabel("Amiga", "Amiga", "Amiga"),
        "ios" to LocalizedLabel("iOS", "iOS", "iOS"),
        "android" to LocalizedLabel("Android", "Android", "Android"),
        "web" to LocalizedLabel("网页", "網頁", "Web"),
        "ps1" to LocalizedLabel("PlayStation", "PlayStation", "PlayStation"),
        "ps2" to LocalizedLabel("PlayStation 2", "PlayStation 2", "PlayStation 2"),
        "ps3" to LocalizedLabel("PlayStation 3", "PlayStation 3", "PlayStation 3"),
        "ps4" to LocalizedLabel("PlayStation 4", "PlayStation 4", "PlayStation 4"),
        "ps5" to LocalizedLabel("PlayStation 5", "PlayStation 5", "PlayStation 5"),
        "psp" to LocalizedLabel("PSP", "PSP", "PSP"),
        "psvita" to LocalizedLabel("PlayStation Vita", "PlayStation Vita", "PlayStation Vita"),
        "xbox" to LocalizedLabel("Xbox", "Xbox", "Xbox"),
        "xbox360" to LocalizedLabel("Xbox 360", "Xbox 360", "Xbox 360"),
        "xboxone" to LocalizedLabel("Xbox One", "Xbox One", "Xbox One"),
        "xbox-series" to LocalizedLabel("Xbox Series X|S", "Xbox Series X|S", "Xbox Series X|S"),
        "switch" to LocalizedLabel("Nintendo Switch", "Nintendo Switch", "Nintendo Switch"),
        "switch-2" to LocalizedLabel("Nintendo Switch 2", "Nintendo Switch 2", "Nintendo Switch 2"),
        "wii" to LocalizedLabel("Wii", "Wii", "Wii"),
        "wiiu" to LocalizedLabel("Wii U", "Wii U", "Wii U"),
        "n64" to LocalizedLabel("Nintendo 64", "Nintendo 64", "Nintendo 64"),
        "gamecube" to LocalizedLabel("GameCube", "GameCube", "GameCube"),
        "nes" to LocalizedLabel("NES", "NES", "NES"),
        "snes" to LocalizedLabel("SNES", "SNES", "SNES"),
        "gb" to LocalizedLabel("Game Boy", "Game Boy", "Game Boy"),
        "gbc" to LocalizedLabel("Game Boy Color", "Game Boy Color", "Game Boy Color"),
        "gba" to LocalizedLabel("Game Boy Advance", "Game Boy Advance", "Game Boy Advance"),
        "nds" to LocalizedLabel("Nintendo DS", "Nintendo DS", "Nintendo DS"),
        "3ds" to LocalizedLabel("Nintendo 3DS", "Nintendo 3DS", "Nintendo 3DS"),
        "dreamcast" to LocalizedLabel("Dreamcast", "Dreamcast", "Dreamcast"),
        "saturn" to LocalizedLabel("Sega Saturn", "Sega Saturn", "Sega Saturn"),
        "genesis" to LocalizedLabel("Genesis/Mega Drive", "Genesis/Mega Drive", "Genesis/Mega Drive"),
        "arcade" to LocalizedLabel("街机", "街機", "Arcade"),
        "boardgame" to LocalizedLabel("桌游", "桌遊", "Board Game")
    )

    fun genreLabel(raw: String, language: AppLanguage): String {
        val trimmed = raw.trim()
        return genres[trimmed.lowercase(Locale.ROOT)]?.pick(language) ?: trimmed
    }

    fun platformLabel(raw: String, language: AppLanguage): String {
        val trimmed = raw.trim()
        return platforms[trimmed.lowercase(Locale.ROOT)]?.pick(language) ?: trimmed
    }

    fun countryLabel(raw: String, language: AppLanguage): String {
        val trimmed = raw.trim()
        if (trimmed.length != 2 || !trimmed.all { it in 'A'..'Z' || it in 'a'..'z' }) return trimmed
        val code = trimmed.uppercase(Locale.ROOT)
        val locale = when (AppLanguage.resolve(language)) {
            AppLanguage.ZH_HANS -> Locale.SIMPLIFIED_CHINESE
            AppLanguage.ZH_HANT -> Locale.TRADITIONAL_CHINESE
            else -> Locale.ENGLISH
        }
        val name = Locale("", code).getDisplayCountry(locale).trim()
        return if (name.isNotBlank() && !name.equals(code, ignoreCase = true)) name else trimmed
    }
}
