package com.krelinnbios.neodblite.util

import com.krelinnbios.neodblite.data.model.ItemBrief
import com.krelinnbios.neodblite.ui.i18n.AppLanguage
import com.krelinnbios.neodblite.ui.i18n.EN
import com.krelinnbios.neodblite.ui.i18n.ZH_HANS
import com.krelinnbios.neodblite.ui.i18n.ZH_HANT
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatTest {

    @Test
    fun movieDetailRows_separateEachFieldCleanlyWithoutCast() {
        val item = ItemBrief(
            category = "movie",
            displayTitle = "给阿嬷的情书",
            origTitle = "给阿嬷的情书",
            director = listOf("蓝鸿春"),
            playwright = listOf("张某某"),
            releaseDate = "2026-04-30",
            year = 2026,
            originCountry = listOf("CN"),
            duration = "1h 58m",
            actor = listOf("李思潼", "王彦桐", "吴少卿"),
            genre = listOf("drama", "family")
        )
        assertNull(Format.originalTitle(item))
        assertEquals(
            listOf(
                DetailMetaRow("导演", "蓝鸿春"),
                DetailMetaRow("编剧", "张某某"),
                DetailMetaRow("类型", "剧情 / 家庭"),
                DetailMetaRow("制片国家/地区", "中国"),
                DetailMetaRow("时长", "1h 58m"),
                DetailMetaRow("发布日期", "2026-04-30")
            ),
            Format.detailRows(item, ZH_HANS)
        )
        assertEquals("類型" to "劇情 / 家庭", Format.detailRows(item, ZH_HANT)[2].let { it.label to it.value })
        assertEquals("Genre" to "Drama / Family", Format.detailRows(item, EN)[2].let { it.label to it.value })
    }

    @Test
    fun gameDetailRows_separateDeveloperDatePlatformAndGenre() {
        val item = ItemBrief(
            category = "game",
            displayTitle = "小马岛",
            developer = listOf("Daniel Mullins Games"),
            publisher = listOf("Daniel Mullins Games"),
            releaseDate = "2016-01-05",
            platform = listOf("windows", "mac", "linux"),
            genre = listOf("platformer", "visual-novel", "puzzle")
        )
        assertEquals(
            listOf(
                DetailMetaRow("发布日期", "2016-01-05"),
                DetailMetaRow("平台", "Windows / macOS / Linux"),
                DetailMetaRow("类型", "平台跳跃 / 视觉小说 / 益智"),
                DetailMetaRow("开发者", "Daniel Mullins Games"),
                DetailMetaRow("出版发行", "Daniel Mullins Games")
            ),
            Format.detailRows(item, ZH_HANS)
        )
    }

    @Test
    fun bookDetailRows_includeMonthPagesAndBindingSeparately() {
        val item = ItemBrief(
            category = "book",
            displayTitle = "唯红花绽放",
            origTitle = "Let Only Red Flowers Bloom",
            author = listOf("冯哲芸"),
            pubYear = 2026,
            pubMonth = 4,
            pubHouse = "卫城出版",
            pages = "336",
            binding = "平装",
            translator = listOf("Hong Huifang")
        )
        assertEquals("Let Only Red Flowers Bloom", Format.originalTitle(item))
        assertEquals(
            listOf(
                DetailMetaRow("作者", "冯哲芸"),
                DetailMetaRow("译者", "Hong Huifang"),
                DetailMetaRow("出版社", "卫城出版"),
                DetailMetaRow("发行时间", "2026-04"),
                DetailMetaRow("页数", "336页"),
                DetailMetaRow("装帧", "平装")
            ),
            Format.detailRows(item, ZH_HANS)
        )
    }

    @Test
    fun albumLengthInMillis_formatsMinutes() {
        val item = ItemBrief(
            category = "music",
            displayTitle = "POPSTAR",
            artist = listOf("Tinashe"),
            releaseDate = "2026-09-25",
            company = listOf("Atlantic"),
            length = 2_372_000L,
            genre = listOf("pop")
        )
        assertEquals("Tinashe · 2026-09-25 · Atlantic", Format.subtitle(item, AppLanguage.ZH_HANS))
        assertEquals(
            listOf(
                DetailMetaRow("艺术家", "Tinashe"),
                DetailMetaRow("厂牌", "Atlantic"),
                DetailMetaRow("发布日期", "2026-09-25"),
                DetailMetaRow("时长", "39m"),
                DetailMetaRow("类型", "流行")
            ),
            Format.detailRows(item, ZH_HANS)
        )
    }
}
