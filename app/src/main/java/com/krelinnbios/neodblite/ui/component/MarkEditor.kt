package com.krelinnbios.neodblite.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.krelinnbios.neodblite.data.model.Category
import com.krelinnbios.neodblite.data.model.ShelfType
import com.krelinnbios.neodblite.data.model.Tag
import com.krelinnbios.neodblite.data.model.Visibility
import com.krelinnbios.neodblite.global.App
import com.krelinnbios.neodblite.ui.i18n.AppLanguage
import com.krelinnbios.neodblite.ui.i18n.LocalAppStrings
import kotlinx.coroutines.launch
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

data class MarkDraft(
    val shelf: ShelfType,
    val grade: Int,
    val comment: String,
    val visibility: Visibility,
    val tags: List<String>,
    val shareToFediverse: Boolean,
    val createdTime: String? = null
)

private val markTagSeparators = Regex(" +")

fun parseMarkTags(text: String): List<String> =
    text.split(markTagSeparators)
        .map { it.trim().removePrefix("#") }
        .filter { it.isNotBlank() }
        .distinct()

private fun markTagRange(value: TextFieldValue): TextRange {
    var start = value.selection.min
    var end = value.selection.max
    while (start > 0 && !markTagSeparators.matches(value.text[start - 1].toString())) start--
    while (end < value.text.length && !markTagSeparators.matches(value.text[end].toString())) end++
    return TextRange(start, end)
}

internal fun markTagQuery(value: TextFieldValue): String {
    val range = markTagRange(value)
    return value.text.substring(range.start, range.end).removePrefix("#")
}

internal fun completeMarkTag(value: TextFieldValue, tag: String): TextFieldValue {
    val range = markTagRange(value)
    val tags = parseMarkTags(value.text.replaceRange(range.start, range.end, tag))
    val text = tags.joinToString(" ", postfix = " ")
    return TextFieldValue(text, selection = TextRange(text.length))
}

internal fun hasInvalidMarkTagInput(text: String): Boolean = text.any { it == ',' || it == '，' || it == '、' }

internal fun currentMarkDate(now: Date = Date()): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(now)

internal fun initialSpecifyMarkDate(existing: MarkDraft?): Boolean =
    existing?.createdTime?.length?.let { it >= 10 } == true

internal fun initialMarkDateInput(existing: MarkDraft?): TextFieldValue {
    val date = existing?.createdTime?.takeIf { it.length >= 10 }?.take(10) ?: currentMarkDate()
    return TextFieldValue(date.replace("-", ""))
}

internal fun formatMarkDateInput(digits: String): String = buildString {
    digits.forEachIndexed { index, digit ->
        append(digit)
        if (index == 3 || index == 5) append('-')
    }
}

internal fun updateMarkDateInput(previous: TextFieldValue, value: TextFieldValue): TextFieldValue {
    if (value.text.any { it !in '0'..'9' && it != '-' && !it.isWhitespace() }) return previous
    val digits = value.text.filter { it in '0'..'9' }

    fun digitOffset(offset: Int) = value.text.take(offset).count { it in '0'..'9' }
    fun digitRange(range: TextRange) = TextRange(digitOffset(range.start), digitOffset(range.end))

    return value.copy(
        text = digits,
        selection = digitRange(value.selection),
        composition = value.composition?.let(::digitRange)
    )
}

// 分隔符只参与显示，光标移动和退格仍按数字处理。
internal val markDateVisualTransformation = VisualTransformation { text ->
    TransformedText(
        AnnotatedString(formatMarkDateInput(text.text)),
        object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                offset + (if (offset >= 4) 1 else 0) + (if (offset >= 6) 1 else 0)

            override fun transformedToOriginal(offset: Int): Int = when {
                offset <= 4 -> offset
                offset <= 7 -> offset - 1
                else -> offset - 2
            }
        }
    )
}

internal fun markDateToCreatedTime(text: String): String? {
    val date = text.trim()
    if (!Regex("""[0-9]{4}-[0-9]{2}-[0-9]{2}""").matches(date)) return null
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val position = ParsePosition(0)
    if (format.parse(date, position) == null || position.index != date.length) return null
    // 与书架及日历直接读取 created_time 日期部分的口径保持一致。
    return "${date}T00:00:00Z"
}

internal fun markDateInputHasWarning(digits: String, today: String = currentMarkDate()): Boolean {
    if (digits.length > 8) return true
    if (digits.length < 8) return false
    val date = formatMarkDateInput(digits)
    return markDateToCreatedTime(date) == null || date > today
}

internal fun sliderValueToGrade(value: Float): Int =
    value.roundToInt().coerceIn(0, 10)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MarkEditor(
    category: Category?,
    existing: MarkDraft?,
    hasExisting: Boolean,
    onSave: (MarkDraft) -> Unit,
    onDelete: () -> Unit,
    saving: Boolean = false
) {
    val strings = LocalAppStrings.current
    val repo = App.container.repository
    val scope = rememberCoroutineScope()

    var shelf by remember(existing) { mutableStateOf(existing?.shelf ?: ShelfType.WISHLIST) }
    var grade by remember(existing) { mutableIntStateOf(existing?.grade ?: 0) }
    var comment by remember(existing) { mutableStateOf(existing?.comment ?: "") }
    var visibility by remember(existing) { mutableStateOf(existing?.visibility ?: Visibility.PUBLIC) }
    var tagsTextValue by remember(existing) {
        mutableStateOf(TextFieldValue(existing?.tags?.joinToString(" ") ?: ""))
    }
    var shareToFediverse by remember(existing) { mutableStateOf(existing?.shareToFediverse ?: false) }
    // 已有标记日期时默认展开并回填原日期；未指定时省略 created_time，由服务端保留原时间或记录状态变更时间。
    var specifyDate by remember(existing) { mutableStateOf(initialSpecifyMarkDate(existing)) }
    var selectedDate by remember(existing) { mutableStateOf(initialMarkDateInput(existing)) }
    var dateError by remember(existing) { mutableStateOf(false) }
    var tagError by remember(existing) { mutableStateOf(false) }
    var tagFieldFocused by remember { mutableStateOf(false) }

    var allTags by remember { mutableStateOf<List<Tag>>(emptyList()) }

    // 加载用户的所有标签（加载多页）
    LaunchedEffect(Unit) {
        scope.launch {
            val loadedTags = mutableListOf<Tag>()
            var page = 1
            var hasMore = true

            while (hasMore && page <= 10) { // 最多加载10页
                repo.myTags(page).onSuccess { pagedTags ->
                    loadedTags.addAll(pagedTags.data)
                    hasMore = page < pagedTags.pages
                    page++
                }.onFailure {
                    hasMore = false
                }
            }

            allTags = loadedTags.sortedBy { it.bestTitle.lowercase() }
        }
    }

    val filteredTags = remember(allTags, tagsTextValue) {
        val query = markTagQuery(tagsTextValue)
        allTags.filter {
            it.bestTitle.isNotBlank() && it.bestTitle.contains(query, ignoreCase = true)
        }
    }

    val maxSheetHeight = (LocalConfiguration.current.screenHeightDp * 0.76f).dp
    val imeDensity = LocalDensity.current
    val imeInsets = WindowInsets.ime
    // 软键盘顶起弹层时隐藏底部按钮，避免按钮贴在键盘上方并裁切表单；按底部 inset > 0 判断以兼容悬浮键盘。
    val isImeVisible by remember(imeDensity, imeInsets) {
        derivedStateOf { imeInsets.getBottom(imeDensity) > 0 }
    }
    val moduleSpacing = 14.dp
    // Material 3 为浮动标签和触控区域预留了空间，模块间距按控件可见边缘计算。
    val fieldTopInset = with(LocalDensity.current) { 8.sp.toDp() }
    val fieldSpacing = (moduleSpacing - fieldTopInset).coerceAtLeast(0.dp)
    val switchRowHeight = 42.dp
    val switchInset = (switchRowHeight - 32.dp) / 2
    val buttonInset = ((LocalMinimumInteractiveComponentSize.current - ButtonDefaults.MinHeight) / 2)
        .coerceAtLeast(0.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = maxSheetHeight)
            .padding(start = 20.dp, end = 20.dp, bottom = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
        ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val groupSpacing = 8.dp
            val textMeasurer = rememberTextMeasurer()
            val labelStyle = segmentLabelStyle()
            val density = LocalDensity.current
            fun naturalGroupWidth(labels: List<String>): Int = with(density) {
                labels.sumOf { label ->
                    textMeasurer.measure(
                        text = AnnotatedString(label),
                        style = labelStyle,
                        maxLines = 1,
                        softWrap = false
                    ).size.width + 2 * segmentItemPadding.roundToPx()
                } + 2 * segmentContainerPadding.roundToPx()
            }
            val shelfWidth = naturalGroupWidth(ShelfType.entries.map { strings.shelfLabel(it, category) })
            val visibilityWidth = naturalGroupWidth(Visibility.entries.map { strings.visibilityLabel(it) })
            val availableWidth = with(density) {
                (maxWidth.roundToPx() - groupSpacing.roundToPx()).coerceAtLeast(0)
            }
            val stackGroups = strings.uiLanguage == AppLanguage.EN ||
                shelfWidth + visibilityWidth > availableWidth

            val shelfControl: @Composable (Modifier) -> Unit = { modifier ->
                SegmentedSlider(
                    options = ShelfType.entries,
                    selected = shelf,
                    label = { strings.shelfLabel(it, category) },
                    onSelect = { shelf = it },
                    modifier = modifier
                )
            }
            val visibilityControl: @Composable (Modifier) -> Unit = { modifier ->
                SegmentedSlider(
                    options = Visibility.entries,
                    selected = visibility,
                    label = { strings.visibilityLabel(it) },
                    onSelect = { visibility = it },
                    modifier = modifier
                )
            }

            if (stackGroups) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(moduleSpacing)
                ) {
                    shelfControl(Modifier.fillMaxWidth())
                    visibilityControl(Modifier.fillMaxWidth())
                }
            } else {
                val widths = distributeSegmentWidths(
                    naturalWidths = listOf(shelfWidth, visibilityWidth),
                    minWidth = availableWidth,
                    maxWidth = availableWidth
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(groupSpacing),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    shelfControl(Modifier.weight(widths[0].toFloat()))
                    visibilityControl(Modifier.weight(widths[1].toFloat()))
                }
            }
        }

        Spacer(Modifier.height(moduleSpacing))
        val scoreMeasurer = rememberTextMeasurer()
        val scoreDensity = LocalDensity.current
        val scoreStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
        val unratedStyle = MaterialTheme.typography.bodySmall
        val scoreWidth = with(scoreDensity) {
            maxOf(
                (1..10).maxOf { scoreMeasurer.measure("$it/10", style = scoreStyle).size.width },
                scoreMeasurer.measure(strings.unrated, style = unratedStyle).size.width
            ).toDp() + 8.dp
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Slider(
                value = grade.toFloat(),
                onValueChange = { grade = sliderValueToGrade(it) },
                valueRange = 0f..10f,
                steps = 9,
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
            )
            Text(
                text = if (grade > 0) "$grade/10" else strings.unrated,
                style = if (grade > 0) {
                    scoreStyle
                } else {
                    unratedStyle
                },
                color = if (grade > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier.width(scoreWidth)
            )
        }

        Spacer(Modifier.height(fieldSpacing))
        OutlinedTextField(
            value = comment,
            onValueChange = { comment = it },
            label = { Text(strings.shortCommentOptional) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 3
        )

        Spacer(Modifier.height(fieldSpacing))
        val hasTagWarning = hasInvalidMarkTagInput(tagsTextValue.text)
        OutlinedTextField(
            value = tagsTextValue,
            onValueChange = {
                tagsTextValue = it
                tagError = false
            },
            label = { Text(strings.tagsOptional) },
            isError = hasTagWarning,
            supportingText = if (hasTagWarning) {
                { Text(strings.invalidTagInput) }
            } else null,
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { tagFieldFocused = it.isFocused }
        )

        if (tagFieldFocused && filteredTags.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 120.dp),
                shape = MaterialTheme.shapes.extraSmall,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                color = Color.Transparent
            ) {
                Box(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filteredTags.forEach { tag ->
                            FilterChip(
                                selected = false,
                                shape = CircleShape,
                                onClick = {
                                    tagsTextValue = completeMarkTag(tagsTextValue, tag.bestTitle)
                                },
                                label = { Text(tag.bestTitle) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(moduleSpacing - switchInset))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = switchRowHeight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                strings.specifyMarkDate,
                modifier = Modifier.weight(1f).padding(end = 12.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Switch(checked = specifyDate, onCheckedChange = {
                // 每次开启都取设备当地当天，避免沿用已有标记的旧日期。
                if (it) selectedDate = TextFieldValue(currentMarkDate().replace("-", ""))
                specifyDate = it
                dateError = false
            })
        }

        if (specifyDate) {
            Spacer(Modifier.height((fieldSpacing - switchInset).coerceAtLeast(0.dp)))
            val hasDateWarning = markDateInputHasWarning(selectedDate.text)
            OutlinedTextField(
                value = selectedDate,
                onValueChange = {
                    selectedDate = updateMarkDateInput(selectedDate, it)
                    dateError = false
                },
                label = { Text("${strings.markDate} (YYYY-MM-DD)") },
                visualTransformation = markDateVisualTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                isError = hasDateWarning,
                supportingText = if (hasDateWarning) ({ Text(strings.invalidMarkDate) }) else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        val dateSectionBottomInset = if (specifyDate) 0.dp else switchInset
        Spacer(Modifier.height(moduleSpacing - dateSectionBottomInset - switchInset))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = switchRowHeight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                strings.syncToFediverse,
                modifier = Modifier.weight(1f).padding(end = 12.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Switch(checked = shareToFediverse, onCheckedChange = { shareToFediverse = it })
        }
        }

        if (!isImeVisible) {
            Spacer(Modifier.height((moduleSpacing - switchInset - buttonInset).coerceAtLeast(0.dp)))
            val submitSave: () -> Unit = {
                val createdTime = if (specifyDate) markDateToCreatedTime(formatMarkDateInput(selectedDate.text)) else null
                if (specifyDate && (createdTime == null || markDateInputHasWarning(selectedDate.text))) {
                    dateError = true
                } else if (hasInvalidMarkTagInput(tagsTextValue.text)) {
                    tagError = true
                } else {
                    onSave(
                        MarkDraft(
                            shelf = shelf,
                            grade = grade,
                            comment = comment,
                            visibility = visibility,
                            tags = parseMarkTags(tagsTextValue.text),
                            shareToFediverse = shareToFediverse,
                            createdTime = createdTime
                        )
                    )
                }
            }
            if (hasExisting) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(moduleSpacing)
                ) {
                    OutlinedButton(
                        onClick = onDelete,
                        enabled = !saving,
                        modifier = Modifier.weight(1f),
                        shape = CircleShape
                    ) {
                        Text(strings.deleteMark)
                    }
                    Button(
                        enabled = !saving,
                        shape = CircleShape,
                        onClick = submitSave,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(strings.saveMark)
                    }
                }
            } else {
                Button(
                    enabled = !saving,
                    shape = CircleShape,
                    onClick = submitSave,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.saveMark)
                }
            }
        }
    }
}

internal fun distributeSegmentWidths(
    naturalWidths: List<Int>,
    minWidth: Int,
    maxWidth: Int
): List<Int> {
    if (naturalWidths.isEmpty()) return emptyList()
    val count = naturalWidths.size
    val naturalTotal = naturalWidths.sum()
    if (maxWidth in 0 until naturalTotal) {
        if (maxWidth == 0) return List(count) { 0 }
        val scaled = naturalWidths.map { (it.toLong() * maxWidth / naturalTotal).toInt() }
        val remainder = maxWidth - scaled.sum()
        return scaled.mapIndexed { index, w -> w + if (index < remainder) 1 else 0 }
    }
    val targetTotal = maxOf(naturalTotal, minWidth)
    val extra = (targetTotal - naturalTotal).coerceAtLeast(0)
    val baseExtra = extra / count
    val remainder = extra % count
    return naturalWidths.mapIndexed { index, w ->
        w + baseExtra + if (index < remainder) 1 else 0
    }
}

private val segmentItemPadding = 4.dp
private val segmentContainerPadding = 3.dp

@Composable
private fun segmentLabelStyle() = MaterialTheme.typography.labelMedium.centeredControlLabel()

/** 紧凑滑动分段控件：点击或横向滑动均可切换选项，滑块平滑过渡到目标段。 */
@Composable
private fun <T> SegmentedSlider(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    if (options.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    val labelStyle = segmentLabelStyle()
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val segmentHeight = with(density) {
        options.maxOf { measurer.measure(label(it), style = labelStyle, maxLines = 1, softWrap = false).size.height }.toDp() + segmentContainerPadding * 2 + 4.dp
    }.coerceAtLeast(36.dp)
    val selectedIndex = options.indexOf(selected).coerceAtLeast(0)
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        label = "segmentedSliderIndex"
    )
    val currentOnSelect by rememberUpdatedState(onSelect)
    val segmentBounds = remember(options) { ArrayList<IntRange>(options.size) }

    Box(
        modifier = modifier
            .height(segmentHeight)
            .clip(CircleShape)
            .background(colors.surfaceContainerHigh)
            .padding(segmentContainerPadding),
        propagateMinConstraints = true
    ) {
        Layout(
            modifier = Modifier.pointerInput(options) {
                fun selectAt(x: Float) {
                    val lastEnd = segmentBounds.lastOrNull()?.last ?: return
                    val pos = x.roundToInt().coerceIn(0, lastEnd)
                    val idx = segmentBounds.indexOfFirst { pos in it }
                    if (idx in options.indices) currentOnSelect(options[idx])
                }
                detectHorizontalDragGestures(
                    onDragStart = { offset -> selectAt(offset.x) },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        selectAt(change.position.x)
                    }
                )
            },
            content = {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.primary)
                )
                options.forEach { option ->
                    val isSelected = option == selected
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { currentOnSelect(option) }
                            .padding(horizontal = segmentItemPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label(option),
                            style = labelStyle,
                            color = if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        ) { measurables, constraints ->
            val height = (if (constraints.hasBoundedHeight) constraints.maxHeight else constraints.minHeight)
                .coerceAtLeast(0)
            val thumbMeasurable = measurables[0]
            val itemMeasurables = measurables.drop(1)
            val naturalWidths = itemMeasurables.map { it.maxIntrinsicWidth(height) }
            val boundedMaxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else Int.MAX_VALUE
            val finalWidths = distributeSegmentWidths(naturalWidths, constraints.minWidth, boundedMaxWidth)
            val itemPlaceables = itemMeasurables.mapIndexed { index, measurable ->
                measurable.measure(Constraints.fixed(finalWidths[index].coerceAtLeast(0), height))
            }
            val xs = ArrayList<Int>(itemPlaceables.size)
            segmentBounds.clear()
            var cursor = 0
            finalWidths.forEach { w ->
                xs.add(cursor)
                segmentBounds.add(cursor until (cursor + w))
                cursor += w
            }

            val clampedIndex = animatedIndex.coerceIn(0f, (itemPlaceables.size - 1).coerceAtLeast(0).toFloat())
            val low = clampedIndex.toInt()
            val high = (low + 1).coerceAtMost(itemPlaceables.lastIndex)
            val fraction = clampedIndex - low
            val thumbX = (xs[low] + (xs[high] - xs[low]) * fraction).roundToInt()
            val thumbWidth = (finalWidths[low] + (finalWidths[high] - finalWidths[low]) * fraction).roundToInt()
            val thumbPlaceable = thumbMeasurable.measure(Constraints.fixed(thumbWidth.coerceAtLeast(0), height))

            layout(cursor, height) {
                thumbPlaceable.placeRelative(thumbX, 0)
                itemPlaceables.forEachIndexed { index, placeable ->
                    placeable.placeRelative(xs[index], 0)
                }
            }
        }
    }
}
