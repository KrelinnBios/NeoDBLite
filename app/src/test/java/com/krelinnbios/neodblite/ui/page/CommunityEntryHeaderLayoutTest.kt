package com.krelinnbios.neodblite.ui.page

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CommunityEntryHeaderLayoutTest {
    @Test
    fun keepsFullAuthorWhenSpaceIsSufficient() {
        val result = resolveCommunityHeaderAuthorWidth(
            maxWidth = 600,
            typeWidth = 60,
            actionWidth = 50,
            ratingWidth = 160,
            dateWidth = 50,
            separatorWidth = 24,
            authorIntrinsicWidth = 120,
            minTruncatedAuthorWidth = 72,
            gapDefault = 16,
            gapRating = 12
        )

        // fixed = 60 + (16 + 50) + (12 + 160) + (16 + 50) = 364, overhead = 24 -> available = 212
        assertEquals(212, result)
    }

    @Test
    fun truncatesLongAuthorWhileReservingStatusRatingAndDate() {
        val gapDefault = 16
        val gapRating = 12
        val typeWidth = 60
        val actionWidth = 50
        val ratingWidth = 160
        val dateWidth = 50
        val separatorWidth = 24
        val maxWidth = 500

        val authorWidth = resolveCommunityHeaderAuthorWidth(
            maxWidth = maxWidth,
            typeWidth = typeWidth,
            actionWidth = actionWidth,
            ratingWidth = ratingWidth,
            dateWidth = dateWidth,
            separatorWidth = separatorWidth,
            authorIntrinsicWidth = 280,
            minTruncatedAuthorWidth = 72,
            gapDefault = gapDefault,
            gapRating = gapRating
        )

        assertEquals(112, authorWidth)
        val totalUsed = typeWidth +
            gapDefault + authorWidth!! +
            separatorWidth + actionWidth +
            gapRating + ratingWidth +
            gapDefault + dateWidth
        assertEquals(maxWidth, totalUsed)
    }

    @Test
    fun hidesAuthorWhenRemainingWidthIsBelowMinimumThreshold() {
        val result = resolveCommunityHeaderAuthorWidth(
            maxWidth = 420,
            typeWidth = 60,
            actionWidth = 50,
            ratingWidth = 160,
            dateWidth = 50,
            separatorWidth = 24,
            authorIntrinsicWidth = 180,
            minTruncatedAuthorWidth = 72,
            gapDefault = 16,
            gapRating = 12
        )

        // available = 420 - 364 - 24 = 32 (< 72 and < 180)
        assertNull(result)
    }

    @Test
    fun keepsShortAuthorThatFitsEvenBelowMinimumThreshold() {
        val result = resolveCommunityHeaderAuthorWidth(
            maxWidth = 420,
            typeWidth = 60,
            actionWidth = 50,
            ratingWidth = 160,
            dateWidth = 50,
            separatorWidth = 24,
            authorIntrinsicWidth = 28,
            minTruncatedAuthorWidth = 72,
            gapDefault = 16,
            gapRating = 12
        )

        assertEquals(32, result)
    }

    @Test
    fun usesDefaultGapOverheadWhenActionIsAbsent() {
        val result = resolveCommunityHeaderAuthorWidth(
            maxWidth = 400,
            typeWidth = 60,
            actionWidth = 0,
            ratingWidth = 160,
            dateWidth = 50,
            separatorWidth = 24,
            authorIntrinsicWidth = 120,
            minTruncatedAuthorWidth = 72,
            gapDefault = 16,
            gapRating = 12
        )

        // fixed = 60 + (12 + 160) + (16 + 50) = 298, overhead = gapDefault (16) -> available = 86
        assertEquals(86, result)
    }

    @Test
    fun returnsNullWhenAuthorIsEmptyOrNoSpaceLeft() {
        assertNull(
            resolveCommunityHeaderAuthorWidth(
                maxWidth = 600,
                typeWidth = 60,
                actionWidth = 50,
                ratingWidth = 160,
                dateWidth = 50,
                separatorWidth = 24,
                authorIntrinsicWidth = 0,
                minTruncatedAuthorWidth = 72,
                gapDefault = 16,
                gapRating = 12
            )
        )
        assertNull(
            resolveCommunityHeaderAuthorWidth(
                maxWidth = 380,
                typeWidth = 60,
                actionWidth = 50,
                ratingWidth = 160,
                dateWidth = 50,
                separatorWidth = 24,
                authorIntrinsicWidth = 20,
                minTruncatedAuthorWidth = 72,
                gapDefault = 16,
                gapRating = 12
            )
        )
    }
}
