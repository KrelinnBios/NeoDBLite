package com.krelinnbios.neodblite.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DiscoverHtmlParserTest {

    @Test
    fun parseSpotlight_extractsItemsInOrder() {
        val html = """
            <html><body>
            <section class="entity-sort dc-mod" id="spotlight" data-title="Trending now">
              <ul class="dc-spots">
                <li class="dc-spot" data-category="tv">
                  <a href="/tv/season/4KBHgorHnQjKkvmKNwLLey" title="Blade Runner 2099">
                    <span class="dc-cover tall">
                      <img src="/m/item/poster1.jpg" alt="Blade Runner 2099" loading="lazy">
                    </span>
                    <span class="dc-spot-body">
                      <span class="dc-eyebrow">TV</span>
                      <span class="dc-spot-title">Blade Runner 2099 &amp; More</span>
                      <span class="dc-spot-rating">
                        <span class="solo-hidden">Marked by 12 people recently</span>
                      </span>
                    </span>
                  </a>
                  <span class="dc-mark-box tall">
                    <a href="#" class="dc-mark" data-cover-mark="4KBHgorHnQjKkvmKNwLLey"></a>
                  </span>
                </li>
                <li class="dc-spot" data-category="game">
                  <a href="/game/4axuRKcqJaLOrAQrI0oasO" title="Grand Theft Auto VI">
                    <span class="dc-cover tall">
                      <img src="https://cdn.example.com/gta6.jpg" alt="GTA VI">
                    </span>
                    <span class="dc-spot-body">
                      <span class="dc-spot-title">Grand Theft Auto VI</span>
                      <span class="dc-spot-rating">
                        <b class="solo-hidden">★ 8.4</b>
                      </span>
                    </span>
                  </a>
                </li>
              </ul>
            </section>
            </body></html>
        """.trimIndent()

        val items = DiscoverHtmlParser.parseSpotlight(html, "neodb.social")
        assertEquals(2, items.size)

        val first = items[0]
        assertEquals("4KBHgorHnQjKkvmKNwLLey", first.uuid)
        assertEquals("/tv/season/4KBHgorHnQjKkvmKNwLLey", first.url)
        assertEquals("/api/tv/season/4KBHgorHnQjKkvmKNwLLey", first.apiUrl)
        assertEquals("tv", first.category)
        assertEquals("Blade Runner 2099 & More", first.bestTitle)
        assertEquals("https://neodb.social/m/item/poster1.jpg", first.coverImageUrl)
        assertNull(first.rating)

        val second = items[1]
        assertEquals("4axuRKcqJaLOrAQrI0oasO", second.uuid)
        assertEquals("/api/game/4axuRKcqJaLOrAQrI0oasO", second.apiUrl)
        assertEquals("game", second.category)
        assertEquals("https://cdn.example.com/gta6.jpg", second.coverImageUrl)
        assertEquals(8.4, second.rating!!, 0.001)
    }

    @Test
    fun parseSpotlight_emptyWhenNoSpotlightSection() {
        assertTrue(DiscoverHtmlParser.parseSpotlight("<html></html>", "neodb.social").isEmpty())
    }
}
