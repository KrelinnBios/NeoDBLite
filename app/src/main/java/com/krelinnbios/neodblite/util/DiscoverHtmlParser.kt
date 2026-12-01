package com.krelinnbios.neodblite.util

import com.krelinnbios.neodblite.data.model.ItemBrief

/** 从站点 /discover/ 页面解析「Trending now（#spotlight）」条目列表。 */
object DiscoverHtmlParser {
    private val spotlightSectionRegex = Regex(
        """<section\b[^>]*\bid=["']spotlight["'][^>]*>([\s\S]*?)</section>""",
        RegexOption.IGNORE_CASE
    )
    private val spotItemRegex = Regex(
        """<li\b([^>]*\bclass=["'][^"']*\bdc-spot\b[^"']*["'][^>]*)>([\s\S]*?)</li>""",
        RegexOption.IGNORE_CASE
    )
    private val categoryAttrRegex = Regex("""\bdata-category=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private val hrefRegex = Regex("""<a\b[^>]*\bhref=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private val aTitleRegex = Regex("""<a\b[^>]*\btitle=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private val imgSrcRegex = Regex("""<img\b[^>]*\bsrc=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private val spotTitleRegex = Regex(
        """<span\b[^>]*\bclass=["'][^"']*\bdc-spot-title\b[^"']*["'][^>]*>([\s\S]*?)</span>""",
        RegexOption.IGNORE_CASE
    )
    private val spotRatingRegex = Regex(
        """<span\b[^>]*\bclass=["'][^"']*\bdc-spot-rating\b[^"']*["'][^>]*>([\s\S]*?)</span>""",
        RegexOption.IGNORE_CASE
    )
    private val starRatingRegex = Regex("""★\s*([0-9]+(?:\.[0-9]+)?)""")
    private val coverMarkRegex = Regex("""\bdata-cover-mark=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private val tagRegex = Regex("""<[^>]+>""")
    private val whitespaceRegex = Regex("""\s+""")

    fun parseSpotlight(html: String, host: String): List<ItemBrief> {
        if (html.isBlank()) return emptyList()
        val section = spotlightSectionRegex.find(html)?.groupValues?.getOrNull(1) ?: return emptyList()
        return spotItemRegex.findAll(section)
            .mapNotNull { match -> parseSpotItem(match.groupValues[1], match.groupValues[2], host) }
            .toList()
    }

    private fun parseSpotItem(attrs: String, body: String, host: String): ItemBrief? {
        val rawHref = hrefRegex.find(body)?.groupValues?.getOrNull(1)?.trim().orEmpty()
        if (rawHref.isBlank()) return null
        val path = normalizePath(rawHref)
        val rawTitle = spotTitleRegex.find(body)?.groupValues?.getOrNull(1)
            ?: aTitleRegex.find(body)?.groupValues?.getOrNull(1)
            ?: return null
        val title = cleanText(rawTitle)
        if (title.isBlank()) return null

        val category = categoryAttrRegex.find(attrs)?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() }
        val uuid = coverMarkRegex.find(body)?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() }
            ?: path.trimEnd('/').substringAfterLast('/').takeIf { it.isNotBlank() }
        val coverUrl = imgSrcRegex.find(body)?.groupValues?.getOrNull(1)?.trim()?.let { resolveUrl(it, host) }
        val rating = spotRatingRegex.find(body)?.groupValues?.getOrNull(1)
            ?.let { starRatingRegex.find(it)?.groupValues?.getOrNull(1)?.toDoubleOrNull() }

        return ItemBrief(
            id = if (host.isBlank()) null else "https://$host$path",
            uuid = uuid,
            url = path,
            apiUrl = "/api$path",
            category = category,
            displayTitle = title,
            title = title,
            coverImageUrl = coverUrl,
            rating = rating
        )
    }

    private fun normalizePath(href: String): String {
        val withoutOrigin = if (href.startsWith("http://", true) || href.startsWith("https://", true)) {
            val idx = href.indexOf('/', href.indexOf("://") + 3)
            if (idx >= 0) href.substring(idx) else "/"
        } else {
            href
        }
        return if (withoutOrigin.startsWith("/")) withoutOrigin else "/$withoutOrigin"
    }

    private fun resolveUrl(raw: String, host: String): String? {
        if (raw.isBlank()) return null
        return when {
            raw.startsWith("http://", true) || raw.startsWith("https://", true) -> raw
            raw.startsWith("//") -> "https:$raw"
            host.isBlank() -> raw
            raw.startsWith("/") -> "https://$host$raw"
            else -> "https://$host/$raw"
        }
    }

    private fun cleanText(value: String): String =
        decodeEntities(value.replace(tagRegex, " ")).replace(whitespaceRegex, " ").trim()

    private fun decodeEntities(value: String): String = value
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&#x27;", "'")
        .replace("&apos;", "'")
        .replace(Regex("""&#(\d+);""")) { match ->
            match.groupValues[1].toIntOrNull()?.let { code ->
                runCatching { String(Character.toChars(code)) }.getOrNull()
            } ?: match.value
        }
        .replace(Regex("""&#x([0-9a-fA-F]+);""")) { match ->
            match.groupValues[1].toIntOrNull(16)?.let { code ->
                runCatching { String(Character.toChars(code)) }.getOrNull()
            } ?: match.value
        }
}
