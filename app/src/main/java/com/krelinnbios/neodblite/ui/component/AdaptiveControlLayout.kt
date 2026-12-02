package com.krelinnbios.neodblite.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val compactMenuPadding = 12.dp

/** Fit the actual localized text and decorations, without the default menu minimum width. */
@Composable
internal fun contentMenuWidth(
    labels: List<String>,
    style: TextStyle,
    leadingWidth: Dp = 0.dp
): Dp {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val screenLimit = (LocalConfiguration.current.screenWidthDp.dp - 32.dp).coerceAtLeast(48.dp)
    val widest = labels.maxOfOrNull {
        measurer.measure(it, style = style, maxLines = 1, softWrap = false).size.width
    } ?: 0
    return (with(density) { widest.toDp() } + compactMenuPadding * 2 + leadingWidth)
        .coerceIn(48.dp, screenLimit)
}

/** Preserve typography's line height and center its leading rather than offsetting glyphs. */
internal fun TextStyle.centeredControlLabel(): TextStyle = copy(
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None
    )
)
