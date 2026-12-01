package com.krelinnbios.neodblite.util

import com.krelinnbios.neodblite.data.model.Category
import com.krelinnbios.neodblite.data.model.ItemBrief
import com.krelinnbios.neodblite.ui.i18n.AppLanguage
import com.krelinnbios.neodblite.ui.i18n.AppStrings
import com.krelinnbios.neodblite.ui.i18n.ZH_HANS

data class DetailMetaRow(
    val label: String,
    val value: String
)

object Format {

    /** 评分文本：NeoDB 评分为 0~10 一位小数；无评分显示占位。 */
    fun ratingText(rating: Double?): String =
        if (rating == null || rating <= 0.0) "暂无评分" else String.format("%.1f", rating)

    /** 若存在与展示标题不同的原名，返回原名用于详情页次级标题。 */
    fun originalTitle(item: ItemBrief): String? {
        val orig = item.origTitle?.trim()?.takeIf { it.isNotBlank() } ?: return null
        return orig.takeUnless { it.equals(item.bestTitle.trim(), ignoreCase = true) }
    }

    /** 标题后紧跟的年份（如 2026），对齐 NeoDB 官方详情页 `标题 (2026)`。 */
    fun titleYear(item: ItemBrief): String? {
        (item.year ?: item.pubYear ?: item.releaseYear)?.let { return it.toString() }
        val raw = item.releaseDate ?: item.openingDate ?: item.pubDate ?: return null
        val match = Regex("""\b(\d{4})\b""").find(raw)
        return match?.groupValues?.getOrNull(1)
    }

    /** 列表行单行副标题：聚合作者/导演编剧/日期/出版社或国家等可用信息。 */
    fun subtitle(item: ItemBrief, language: AppLanguage = AppLanguage.ZH_HANS): String {
        val parts = mutableListOf<String>()
        val creators = when {
            !item.author.isNullOrEmpty() -> item.author.take(2)
            !item.director.isNullOrEmpty() || !item.playwright.isNullOrEmpty() ->
                (item.director.orEmpty().take(2) + item.playwright.orEmpty().take(2))
                    .filter { it.isNotBlank() }
                    .distinct()
                    .take(3)
            !item.artist.isNullOrEmpty() -> item.artist.take(2)
            !item.developer.isNullOrEmpty() -> item.developer.take(2)
            !item.host.isNullOrEmpty() -> item.host.take(2)
            !item.hosts.isNullOrEmpty() -> item.hosts.take(2)
            else -> emptyList()
        }.filter { it.isNotBlank() }
        if (creators.isNotEmpty()) parts.add(creators.joinToString(" / "))

        dateText(item)?.let { parts.add(it) }

        val org = item.pubHouse?.takeIf { it.isNotBlank() }
            ?: item.publisher?.firstOrNull()?.takeIf { it.isNotBlank() && item.developer.isNullOrEmpty() }
            ?: item.company?.firstOrNull()?.takeIf { it.isNotBlank() }
        if (org != null) {
            parts.add(org)
        } else {
            val regions = (item.originCountry?.takeIf { it.isNotEmpty() } ?: item.area.orEmpty())
                .filter { it.isNotBlank() }
                .take(2)
                .map { NeoDBTaxonomy.countryLabel(it, language) }
            if (regions.isNotEmpty()) parts.add(regions.joinToString(" / "))
        }
        return parts.joinToString(" · ")
    }

    /**
     * 详情页作品信息：按类目严格对齐 NeoDB 官方详情模板的字段顺序。
     * - Game: 发布日期 → 平台 → 类型 → 开发者 → 出版发行
     * - Movie / TV: 导演 → 编剧 → 类型 → 制片国家/地区 → 集数 → 时长 → 发布日期
     * - Book: 作者 → 译者 → 出版社 → 发行时间 → 页数 → 装帧
     * - Music: 艺术家 → 厂牌 → 发布日期 → 时长 → 类型
     * - Podcast: 类型 → 主播 → 发布日期 → 时长
     * - Performance: 上演日期 → 类型 → 导演 → 编剧
     */
    fun detailRows(item: ItemBrief, strings: AppStrings = ZH_HANS): List<DetailMetaRow> {
        val lang = strings.uiLanguage
        val rows = mutableListOf<DetailMetaRow>()
        fun addText(label: String, value: String?) {
            val clean = value?.trim()?.takeIf { it.isNotBlank() } ?: return
            rows.add(DetailMetaRow(label, clean))
        }
        fun addList(label: String, values: List<String>?, limit: Int, transform: (String) -> String = { it }) {
            val clean = values.orEmpty()
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct()
                .take(limit)
                .map(transform)
            if (clean.isNotEmpty()) rows.add(DetailMetaRow(label, clean.joinToString(" / ")))
        }

        val regions = item.originCountry?.takeIf { it.isNotEmpty() } ?: item.area
        when (Category.fromApi(item.category ?: item.type)) {
            Category.GAME -> {
                addText(strings.metaReleaseDate, dateText(item))
                addList(strings.metaPlatform, item.platform, 8) { NeoDBTaxonomy.platformLabel(it, lang) }
                addList(strings.metaGenre, item.genre, 5) { NeoDBTaxonomy.genreLabel(it, lang) }
                addList(strings.metaDeveloper, item.developer, 3)
                addList(strings.metaPublisher, item.publisher, 3)
            }
            Category.MOVIE, Category.TV -> {
                addList(strings.metaDirector, item.director, 4)
                addList(strings.metaPlaywright, item.playwright, 4)
                addList(strings.metaGenre, item.genre, 6) { NeoDBTaxonomy.genreLabel(it, lang) }
                addList(strings.metaRegion, regions, 4) { NeoDBTaxonomy.countryLabel(it, lang) }
                item.episodeCount?.takeIf { it > 0 }?.let {
                    rows.add(DetailMetaRow(strings.metaEpisodes, "$it${strings.episodesSuffix}"))
                }
                addText(strings.metaDuration, durationText(item))
                addText(strings.metaReleaseDate, dateText(item))
            }
            Category.BOOK -> {
                addList(strings.metaAuthor, item.author, 4)
                addList(strings.metaTranslator, item.translator, 4)
                addText(strings.metaPubHouse, item.pubHouse)
                addText(strings.metaPubDate, dateText(item))
                item.pages?.trim()?.takeIf { it.isNotBlank() }?.let { p ->
                    val formatted = if (p.all(Char::isDigit)) "$p${strings.pagesSuffix}" else p
                    rows.add(DetailMetaRow(strings.metaPages, formatted))
                }
                addText(strings.metaBinding, item.binding)
            }
            Category.MUSIC -> {
                addList(strings.metaArtist, item.artist, 4)
                addList(strings.metaCompany, item.company, 3)
                addText(strings.metaReleaseDate, dateText(item))
                addText(strings.metaDuration, durationText(item))
                addList(strings.metaGenre, item.genre, 5) { NeoDBTaxonomy.genreLabel(it, lang) }
            }
            Category.PODCAST -> {
                addList(strings.metaGenre, item.genre, 5) { NeoDBTaxonomy.genreLabel(it, lang) }
                addList(strings.metaHost, item.host?.takeIf { it.isNotEmpty() } ?: item.hosts, 4)
                addText(strings.metaReleaseDate, dateText(item))
                addText(strings.metaDuration, durationText(item))
            }
            Category.PERFORMANCE -> {
                addText(strings.metaOpeningDate, dateText(item))
                addList(strings.metaGenre, item.genre, 5) { NeoDBTaxonomy.genreLabel(it, lang) }
                addList(strings.metaDirector, item.director, 4)
                addList(strings.metaPlaywright, item.playwright, 4)
            }
            null -> {
                addList(strings.metaAuthor, item.author, 3)
                addList(strings.metaDirector, item.director, 3)
                addList(strings.metaGenre, item.genre, 5) { NeoDBTaxonomy.genreLabel(it, lang) }
                addText(strings.metaReleaseDate, dateText(item))
            }
        }
        return rows
    }

    /** 优先展示完整日期（如 2026-04-30），其次年月（2026-04），最后年份。 */
    private fun dateText(item: ItemBrief): String? {
        item.releaseDate?.trim()?.takeIf { it.isNotBlank() }?.let { return it }
        item.openingDate?.trim()?.takeIf { it.isNotBlank() }?.let { open ->
            val close = item.closingDate?.trim()?.takeIf { it.isNotBlank() && it != open }
            return if (close != null) "$open ~ $close" else open
        }
        item.pubDate?.trim()?.takeIf { it.length >= 10 }?.let { return it.substring(0, 10) }
        val pubYear = item.pubYear
        if (pubYear != null) {
            val month = item.pubMonth?.takeIf { it in 1..12 }
            return if (month != null) "$pubYear-${month.toString().padStart(2, '0')}" else "$pubYear"
        }
        return (item.year ?: item.releaseYear)?.toString()
    }

    /** 影视/播客的 duration 为文本或秒，音乐专辑的 length 为毫秒。 */
    private fun durationText(item: ItemBrief): String? {
        val rawDuration = item.duration?.trim()?.takeIf { it.isNotBlank() }
        if (rawDuration != null && rawDuration.any { !it.isDigit() }) return rawDuration

        val numeric = item.length ?: rawDuration?.toLongOrNull() ?: return null
        if (numeric <= 0L) return null
        val isMusic = Category.fromApi(item.category ?: item.type) == Category.MUSIC ||
            item.type.equals("Album", ignoreCase = true)
        val totalSeconds = if (isMusic) numeric / 1000L else numeric
        if (totalSeconds <= 0L) return null
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        return when {
            hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
            hours > 0 -> "${hours}h"
            minutes > 0 -> "${minutes}m"
            else -> "${totalSeconds}s"
        }
    }

    /** 类目中文名。 */
    fun categoryLabel(item: ItemBrief): String =
        Category.fromApi(item.category ?: item.type)?.label ?: (item.category ?: "")
}
