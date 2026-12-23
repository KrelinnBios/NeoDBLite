package com.krelinnbios.neodblite.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Shared dialog layout: equal content edges, a theme-aware container, and a balanced
 * action row. Buttons retain their minimum touch targets; text is visually aligned.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun NeoDBAlertDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    properties: DialogProperties = DialogProperties()
) {
    val scheme = MaterialTheme.colorScheme
    val container = if (scheme.background.luminance() < 0.5f) scheme.surfaceContainerHigh else scheme.surface
    val border = if (scheme.background == Color.Black && scheme.surfaceContainerHigh == Color.Black) {
        BorderStroke(1.dp, scheme.outlineVariant)
    } else null

    Dialog(onDismissRequest = onDismissRequest, properties = properties) {
        Surface(
            modifier = modifier.widthIn(min = 280.dp, max = 560.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = container,
            contentColor = scheme.onSurface,
            tonalElevation = 0.dp,
            border = border
        ) {
            // Compensate the action buttons' own vertical padding to balance visible top/bottom edges.
            Column(Modifier.padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 12.dp)) {
                CompositionLocalProvider(LocalContentColor provides scheme.primary) {
                    Box(Modifier.padding(bottom = 16.dp)) {
                        ProvideTextStyle(
                            MaterialTheme.typography.titleLarge.copy(
                                fontSize = 18.sp,
                                lineHeight = 24.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            title
                        )
                    }
                }
                Box(Modifier.weight(1f, fill = false).padding(bottom = 12.dp)) {
                    ProvideTextStyle(MaterialTheme.typography.bodyMedium, text)
                }
                FlowRow(
                    modifier = Modifier.align(Alignment.End),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    dismissButton?.invoke()
                    confirmButton()
                }
            }
        }
    }
}

/** Align the rightmost text label to the body edge while keeping the button touch target. */
@Composable
internal fun NeoDBDialogTextButton(
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.widthIn(min = 48.dp),
        shape = CircleShape,
        contentPadding = PaddingValues(start = 12.dp, end = 0.dp, top = 8.dp, bottom = 8.dp)
    ) {
        Row(
            modifier = Modifier.widthIn(min = 36.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}
