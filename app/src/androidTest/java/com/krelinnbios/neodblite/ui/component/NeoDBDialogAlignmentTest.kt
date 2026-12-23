package com.krelinnbios.neodblite.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.math.abs

class NeoDBDialogAlignmentTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun dialogTitleBodyAndCloseAlignToTheSameContentEdges() {
        var closed = 0
        compose.setContent {
            MaterialTheme {
                NeoDBAlertDialog(
                    onDismissRequest = { closed++ },
                    modifier = Modifier.testTag("shared-dialog"),
                    title = { Text("标题") },
                    text = { Text("正文说明") },
                    confirmButton = {
                        NeoDBDialogTextButton(onClick = { closed++ }) { Text("关闭") }
                    }
                )
            }
        }
        val dialog = compose.onNodeWithTag("shared-dialog").getUnclippedBoundsInRoot()
        val title = compose.onNodeWithText("标题", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val body = compose.onNodeWithText("正文说明", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val close = compose.onNodeWithText("关闭", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(abs((title.left - body.left).value) <= 1f)
        assertTrue(abs((title.left - dialog.left - 24.dp).value) <= 2f)
        assertTrue(abs((dialog.right - close.right - 24.dp).value) <= 2f)
        compose.onNodeWithText("关闭").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, closed) }
    }
}
