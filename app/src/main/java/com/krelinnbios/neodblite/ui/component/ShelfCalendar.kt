package com.krelinnbios.neodblite.ui.component

import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.krelinnbios.neodblite.data.model.MarkSchema
import java.util.Calendar

/**
 * 书架标记热力图（月历）。基于 [marks] 的 created_time 统计每天的标记数，
 * 有标记的日子按数量深浅高亮；点某天回调 [onSelectDay]（再点同一天取消，返回 null）。
 */
@Composable
fun ShelfCalendar(
    marks: List<MarkSchema>,
    selectedDay: String?,
    onSelectDay: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val counts = remember(marks) {
        marks.mapNotNull { it.createdTime?.takeIf { t -> t.length >= 10 }?.substring(0, 10) }
            .groupingBy { it }
            .eachCount()
    }
    // 仅保留有已加载标记的月份，月份导航和选择器都只在这些月份间移动。
    val monthsWithData = remember(counts) {
        counts.keys.map { it.substring(0, 7) }.distinct().sorted()
    }
    val initialYm = remember(monthsWithData) {
        monthsWithData.lastOrNull() ?: currentYm()
    }
    var ymOverride by remember { mutableStateOf<String?>(null) }
    // 切换书架/类目后，旧月份可能不再有数据，此时自动回到当前数据的最新月份。
    val ym = ymOverride?.takeIf { it in monthsWithData } ?: initialYm
    val monthIndex = monthsWithData.indexOf(ym)
    val previousYm = monthsWithData.getOrNull(monthIndex - 1)
    val nextYm = monthsWithData.getOrNull(monthIndex + 1)

    val year = ym.substring(0, 4).toIntOrNull() ?: 2026
    val month0 = (ym.substring(5, 7).toIntOrNull() ?: 1) - 1

    val cal = remember(ym) {
        Calendar.getInstance().apply { clear(); set(year, month0, 1) }
    }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val lead = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7 // 周一为一周起点
    val cells: List<Int?> = buildList {
        repeat(lead) { add(null) }
        for (d in 1..daysInMonth) add(d)
        while (size % 7 != 0) add(null)
    }
    val maxCount = counts.filterKeys { it.startsWith(ym) }.values.maxOrNull() ?: 0
    val colors = MaterialTheme.colorScheme
    val primary = colors.primary
    val corner = MaterialTheme.shapes.small
    val calendarOutline = colors.outline.copy(alpha = 0.35f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .border(
                width = 1.dp,
                color = calendarOutline,
                shape = corner
            )
            .padding(4.dp)
    ) {
        var showPicker by remember { mutableStateOf(false) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                enabled = previousYm != null,
                onClick = {
                    ymOverride = previousYm
                    if (selectedDay != null) onSelectDay(null)
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
            }
            BoxWithConstraints(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    text = ym,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (monthsWithData.isNotEmpty()) colors.onSurface else colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(enabled = monthsWithData.isNotEmpty()) { showPicker = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
                val yearsWithData = remember(monthsWithData) {
                    monthsWithData.map { it.substring(0, 4).toInt() }.distinct()
                }
                // 选择器只浏览有标记的年份。打开弹窗时重置为当前月份所在年份。
                var pickYear by remember(showPicker) { mutableStateOf(year) }
                // 锚点与弹窗等宽，使月份选择器在年月标题下方居中展开。
                val markedMonths = monthsWithData.filter { it.startsWith("%04d-".format(pickYear)) }
                val measurer = rememberTextMeasurer()
                val density = LocalDensity.current
                val monthStyle = MaterialTheme.typography.labelLarge
                val yearStyle = MaterialTheme.typography.titleMedium
                val monthWidth = with(density) {
                    (1..12).maxOf { measurer.measure("%02d".format(it), style = monthStyle).size.width }.toDp()
                }
                val yearWidth = with(density) {
                    (yearsWithData.ifEmpty { listOf(year) }).maxOf {
                        measurer.measure(it.toString(), style = yearStyle).size.width
                    }.toDp()
                }
                val screenLimit = (LocalConfiguration.current.screenWidthDp.dp - 32.dp).coerceAtLeast(48.dp)
                val cellWidth = maxOf(40.dp, monthWidth + 16.dp)
                val columns = (minOf(4, markedMonths.size.coerceAtLeast(1)) downTo 1)
                    .firstOrNull { cellWidth * it + 6.dp * (it - 1) + 24.dp <= screenLimit } ?: 1
                val pickerWidth = maxOf(cellWidth * columns + 6.dp * (columns - 1) + 24.dp, yearWidth + 128.dp)
                    .coerceAtMost(screenLimit)
                val anchorWidth = minOf(pickerWidth, maxWidth)
                Box(modifier = Modifier.width(anchorWidth).height(1.dp)) {
                    DropdownMenu(
                        expanded = showPicker,
                        onDismissRequest = { showPicker = false },
                        modifier = Modifier.width(pickerWidth),
                        offset = DpOffset((anchorWidth - pickerWidth) / 2, 10.dp)
                    ) {
                        Column(
                            modifier = Modifier.width(pickerWidth).padding(start = 12.dp, end = 12.dp, bottom = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().layout { measurable, constraints ->
                                    // DropdownMenu supplies 8 dp top padding; reduce the header inset to 6 dp.
                                    val adjustment = 2.dp.roundToPx()
                                    val placeable = measurable.measure(constraints)
                                    layout(placeable.width, (placeable.height - adjustment).coerceAtLeast(constraints.minHeight)) {
                                        placeable.placeRelative(0, -adjustment)
                                    }
                                },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val pickYearIndex = yearsWithData.indexOf(pickYear)
                                val previousYear = yearsWithData.getOrNull(pickYearIndex - 1)
                                val nextYear = yearsWithData.getOrNull(pickYearIndex + 1)
                                IconButton(
                                    modifier = Modifier.height(36.dp),
                                    enabled = previousYear != null,
                                    onClick = { previousYear?.let { pickYear = it } }
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                                }
                                Text(
                                    text = pickYear.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                IconButton(
                                    modifier = Modifier.height(36.dp),
                                    enabled = nextYear != null,
                                    onClick = { nextYear?.let { pickYear = it } }
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                markedMonths.chunked(columns).forEachIndexed { rowIndex, rowMonths ->
                                    key(pickYear, rowIndex) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            rowMonths.forEach { month ->
                                                val isSelected = ym == month
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 38.dp)
                                                        .clip(corner)
                                                        .background(if (isSelected) primary else colors.surfaceVariant)
                                                        .semantics { selected = isSelected }
                                                        .clickable {
                                                            ymOverride = month
                                                            if (selectedDay != null) onSelectDay(null)
                                                            showPicker = false
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = month.takeLast(2),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
                                                        modifier = Modifier.padding(vertical = 4.dp)
                                                    )
                                                }
                                            }
                                            repeat(columns - rowMonths.size) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            IconButton(
                enabled = nextYm != null,
                onClick = {
                    ymOverride = nextYm
                    if (selectedDay != null) onSelectDay(null)
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("一", "二", "三", "四", "五", "六", "日").forEach { w ->
                Text(
                    text = w,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(4.dp))

        cells.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    if (day == null) {
                        Box(modifier = Modifier.weight(1f).height(40.dp))
                    } else {
                        val key = "%04d-%02d-%02d".format(year, month0 + 1, day)
                        val cnt = counts[key] ?: 0
                        val intensity = if (cnt == 0) 0f
                        else (0.3f + 0.7f * cnt.toFloat() / maxCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val selected = key == selectedDay
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .padding(2.dp)
                                .clip(corner)
                                .background(if (cnt == 0) Color.Transparent else primary.copy(alpha = intensity))
                                .then(
                                    if (selected) Modifier.border(2.dp, primary, corner)
                                    else Modifier
                                )
                                .clickable(enabled = cnt > 0) {
                                    onSelectDay(if (selected) null else key)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (intensity > 0.55f) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun currentYm(): String {
    val c = Calendar.getInstance()
    return "%04d-%02d".format(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1)
}
