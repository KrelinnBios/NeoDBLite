package com.krelinnbios.neodblite.ui.page

import com.krelinnbios.neodblite.ui.component.centeredControlLabel
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.krelinnbios.neodblite.data.model.Category
import com.krelinnbios.neodblite.data.model.CommunityEntry
import com.krelinnbios.neodblite.data.model.CommunityEntryType
import com.krelinnbios.neodblite.data.model.ItemBrief
import com.krelinnbios.neodblite.data.model.MarkInRequest
import com.krelinnbios.neodblite.data.model.MarkSchema
import com.krelinnbios.neodblite.data.model.ShelfType
import com.krelinnbios.neodblite.data.model.Visibility
import com.krelinnbios.neodblite.global.App
import com.krelinnbios.neodblite.ui.UiState
import com.krelinnbios.neodblite.ui.component.AppToast
import com.krelinnbios.neodblite.ui.component.CoverImage
import com.krelinnbios.neodblite.ui.component.ErrorBox
import com.krelinnbios.neodblite.ui.component.LoadingBox
import com.krelinnbios.neodblite.ui.component.MarkDraft
import com.krelinnbios.neodblite.ui.component.MarkEditor
import com.krelinnbios.neodblite.ui.component.RatingStars
import com.krelinnbios.neodblite.ui.i18n.AppLanguage
import com.krelinnbios.neodblite.ui.i18n.LocalAppStrings
import com.krelinnbios.neodblite.ui.vm.DetailViewModel
import com.krelinnbios.neodblite.util.Browser
import com.krelinnbios.neodblite.util.Format

/** 从外部链接 URL 识别常见来源站点名，未命中时回退域名。 */
private fun sourceLabel(url: String): String {
    val host = url.removePrefix("https://").removePrefix("http://").substringBefore('/').lowercase()
    return when {
        "douban" in host -> "豆瓣"
        "imdb" in host -> "IMDb"
        "themoviedb" in host || host == "tmdb.org" -> "TMDB"
        "bgm.tv" in host || "bangumi" in host -> "Bangumi"
        "goodreads" in host -> "Goodreads"
        "spotify" in host -> "Spotify"
        "music.apple" in host -> "Apple Music"
        "bandcamp" in host -> "Bandcamp"
        "igdb" in host -> "IGDB"
        "steam" in host -> "Steam"
        "google" in host && "books" in url -> "Google Books"
        else -> host.removePrefix("www.").ifBlank { "External link" }
    }
}

/** 条目在网页端的完整地址：优先用绝对的 id，否则用当前实例 host 拼相对 url。 */
private fun itemWebUrl(item: ItemBrief): String? {
    item.id?.takeIf { it.startsWith("http", ignoreCase = true) }?.let { return it }
    val relative = item.url?.takeIf { it.isNotBlank() } ?: return null
    val host = App.container.authStore.cachedHost
    return "https://$host/" + relative.removePrefix("/")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailPage(
    path: String,
    detailVM: DetailViewModel,
    onBack: () -> Unit,
    onSearchTag: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val itemState by detailVM.item.collectAsState()
    val mark by detailVM.mark.collectAsState()
    val community by detailVM.community.collectAsState()
    val toast by detailVM.toast.collectAsState()

    var showSheet by remember { mutableStateOf(false) }

    LaunchedEffect(path) { detailVM.loadOnce(path) }
    LaunchedEffect(toast) {
        toast?.let {
            AppToast.show(it)
            detailVM.consumeToast()
        }
    }

    val loadedItem = (itemState as? UiState.Success)?.data

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                title = { Text(strings.detail, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                    }
                },
                actions = {
                    if (loadedItem != null) {
                        IconButton(onClick = { showSheet = true }) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = if (mark == null) strings.mark else strings.editMark,
                                tint = if (mark != null) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val s = itemState) {
                is UiState.Loading -> LoadingBox()
                is UiState.Error -> ErrorBox(s.message, onRetry = { detailVM.load(path) })
                is UiState.Success -> DetailContent(
                    item = s.data,
                    mark = mark,
                    community = community,
                    onSearchTag = onSearchTag,
                    onEditMark = { showSheet = true }
                )
            }
        }
    }

    val current = itemState
    if (showSheet && current is UiState.Success) {
        val item = current.data
        val uuid = item.uuid
        if (uuid != null) {
            val category = Category.fromApi(item.category ?: item.type)
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showSheet = false },
                sheetState = sheetState
            ) {
                MarkEditor(
                    category = category,
                    existing = mark?.let {
                        MarkDraft(
                            shelf = ShelfType.fromApi(it.shelfType) ?: ShelfType.WISHLIST,
                            grade = it.ratingGrade ?: 0,
                            comment = it.commentText.orEmpty(),
                            visibility = Visibility.fromApi(it.visibility),
                            tags = it.tags,
                            shareToFediverse = false,
                            createdTime = it.createdTime
                        )
                    },
                    hasExisting = mark != null,
                    onSave = { draft ->
                        detailVM.saveMark(
                            uuid,
                            MarkInRequest(
                                shelfType = draft.shelf.apiValue,
                                visibility = draft.visibility.apiValue,
                                commentText = draft.comment.ifBlank { null },
                                ratingGrade = draft.grade.takeIf { it > 0 },
                                tags = draft.tags,
                                postToFediverse = draft.shareToFediverse,
                                createdTime = draft.createdTime
                            ),
                            savedMessage = strings.saved
                        )
                        showSheet = false
                    },
                    onDelete = {
                        detailVM.deleteMark(uuid, deletedMessage = strings.markDeleted)
                        showSheet = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailContent(
    item: ItemBrief,
    mark: MarkSchema?,
    community: UiState<List<CommunityEntry>>?,
    onSearchTag: (String) -> Unit,
    onEditMark: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val sources = remember(item.externalResources) {
        item.externalResources.orEmpty().mapNotNull { it.url }.filter { it.isNotBlank() }
    }
    val year = remember(item) { Format.titleYear(item) }
    val origTitle = remember(item) { Format.originalTitle(item) }
    val metaRows = remember(item, strings) { Format.detailRows(item, strings) }
    val tags = remember(item.tags) { item.tags.orEmpty().filter { it.isNotBlank() } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // 页面顺序：标题 (年份) → 原名 → 居中封面 → 信息/评分分布与我的标记/标签 → 来源 → 简介 → 社区
        Text(
            text = buildAnnotatedString {
                append(item.bestTitle)
                if (!year.isNullOrBlank()) {
                    append(" ")
                    withStyle(
                        SpanStyle(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Normal,
                            fontSize = MaterialTheme.typography.titleMedium.fontSize
                        )
                    ) {
                        append("($year)")
                    }
                }
            },
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        if (!origTitle.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = origTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                shadowElevation = 4.dp
            ) {
                CoverImage(
                    url = item.coverImageUrl,
                    modifier = Modifier.width(156.dp).height(218.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            val markTouchPadding = 6.dp
            val hasMarkSection = mark != null && (
                ShelfType.fromApi(mark.shelfType) != null ||
                    mark.ratingGrade?.takeIf { it > 0 } != null ||
                    !mark.commentText.isNullOrBlank()
                )
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(16.dp))
                if (metaRows.isNotEmpty()) {
                    val separator = if (strings.uiLanguage == AppLanguage.EN) ": " else "："
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        metaRows.forEach { row ->
                            Row(verticalAlignment = Alignment.Top) {
                                Text(
                                    text = "${row.label}$separator",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                                )
                                Text(
                                    text = row.value,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = dividerColor)
                    Spacer(Modifier.height(14.dp))
                }

                RatingHistogramBlock(item = item)

                if (hasMarkSection && mark != null) {
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = dividerColor)
                    Spacer(Modifier.height(14.dp - markTouchPadding))
                    MyMarkBlock(
                        item = item,
                        mark = mark,
                        touchPadding = markTouchPadding,
                        onEditMark = onEditMark
                    )
                }

                if (tags.isNotEmpty()) {
                    Spacer(Modifier.height(if (hasMarkSection) 14.dp - markTouchPadding else 14.dp))
                    HorizontalDivider(color = dividerColor)
                    Spacer(Modifier.height(14.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tags.forEach { tag ->
                            Surface(
                                modifier = Modifier.clickable { onSearchTag(tag) },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(if (hasMarkSection && tags.isEmpty()) 16.dp - markTouchPadding else 16.dp))
            }
        }

        if (sources.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        text = strings.sources,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sources.forEach { url ->
                            Surface(
                                modifier = Modifier.clickable { Browser.open(context, url) },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = "${sourceLabel(url)} ↗",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item.brief?.takeIf { it.isNotBlank() }?.let { brief ->
            Spacer(Modifier.height(12.dp))
            var briefExpanded by remember(item.uuid) { mutableStateOf(false) }
            // 简介是否真的超过折叠行数：只有溢出（或已展开）才显示折叠箭头。
            var briefOverflowing by remember(item.uuid) { mutableStateOf(false) }
            val briefCollapsible = briefOverflowing || briefExpanded
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (briefCollapsible) Modifier.clickable { briefExpanded = !briefExpanded }
                                else Modifier
                            )
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.intro,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (briefCollapsible) {
                            val briefArrowRotation by animateFloatAsState(
                                targetValue = if (briefExpanded) 90f else 0f,
                                label = "briefArrowRotation"
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = if (briefExpanded) strings.collapse else strings.expand,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.rotate(briefArrowRotation)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = brief,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = if (briefExpanded) Int.MAX_VALUE else 5,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = { layout ->
                            // 展开状态不会溢出，此时保持标记不变，避免折叠按钮消失导致无法收起。
                            if (!briefExpanded) briefOverflowing = layout.hasVisualOverflow
                        }
                    )
                }
            }
        }

        val browserUrl = remember(item) { itemWebUrl(item) }

        CommunitySection(community = community, browserUrl = browserUrl)
        Spacer(Modifier.height(32.dp))
    }
}

/** 对齐 NeoDB 官方的评分分布块：左侧展示分数与人数，右侧 5 根柱状图展示 1~5 星占比。 */
@Composable
private fun RatingHistogramBlock(item: ItemBrief) {
    val strings = LocalAppStrings.current
    val hasRating = item.rating != null && item.rating > 0.0
    val rawDist = item.ratingDistribution?.takeIf { it.size == 5 }
    val hasDistribution = hasRating && rawDist != null && rawDist.any { it > 0 }
    val bars = if (hasDistribution) rawDist!! else List(5) { 0 }
    val baselineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val barColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom
    ) {
        Column {
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            fontSize = MaterialTheme.typography.headlineMedium.fontSize,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        append(if (hasRating) Format.ratingText(item.rating) else "--")
                    }
                    if (hasRating) {
                        withStyle(
                            SpanStyle(
                                fontSize = MaterialTheme.typography.bodySmall.fontSize,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            append(" / 10")
                        }
                    }
                }
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (!hasRating) {
                    strings.noRating
                } else {
                    item.ratingCount?.let { "$it${strings.peopleCountSuffix}" } ?: strings.rating
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.width(20.dp))

        Row(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .drawBehind {
                    val strokeWidth = 1.dp.toPx()
                    val y = size.height - strokeWidth / 2f
                    val dash = 2.dp.toPx()
                    drawLine(
                        color = baselineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = strokeWidth,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash), 0f)
                    )
                }
                .padding(bottom = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            bars.forEach { pct ->
                val clampedPct = pct.coerceIn(0, 100)
                if (clampedPct == 0) {
                    Spacer(Modifier.weight(1f))
                } else {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height((42.dp * (clampedPct / 100f)).coerceAtLeast(2.dp))
                            .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                            .background(barColor)
                    )
                }
            }
        }
    }
}

/** 展示当前账号对条目的标记状态、评分、日期及短评，点击可编辑标记，超长短评支持展开收起。 */
@Composable
private fun MyMarkBlock(
    item: ItemBrief,
    mark: MarkSchema,
    touchPadding: Dp,
    onEditMark: () -> Unit
) {
    val strings = LocalAppStrings.current
    val cat = Category.fromApi(item.category ?: item.type)
    val shelf = ShelfType.fromApi(mark.shelfType)
    val grade = mark.ratingGrade?.takeIf { it > 0 }
    val comment = mark.commentText?.takeIf { it.isNotBlank() }
    val date = mark.createdTime?.takeIf { it.length >= 10 }?.substring(0, 10)
    var commentExpanded by remember(item.uuid, comment) { mutableStateOf(false) }
    var commentOverflowing by remember(item.uuid, comment) { mutableStateOf(false) }
    val commentCollapsible = comment != null && (commentOverflowing || commentExpanded)
    val hasHeaderInfo = shelf != null || grade != null || date != null

    if (!commentCollapsible) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraSmall)
                .clickable(onClick = onEditMark)
                .padding(vertical = touchPadding)
        ) {
            if (hasHeaderInfo) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MarkHeaderContent(cat = cat, shelf = shelf, grade = grade, date = date)
                }
            }
            if (comment != null) {
                if (hasHeaderInfo) {
                    Spacer(Modifier.height(8.dp))
                }
                Text(
                    text = comment,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = if (commentExpanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { layout ->
                        if (!commentExpanded) commentOverflowing = layout.hasVisualOverflow
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (hasHeaderInfo) {
                    Row(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.extraSmall)
                            .clickable(onClick = onEditMark)
                            .padding(vertical = touchPadding),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MarkHeaderContent(cat = cat, shelf = shelf, grade = grade, date = date)
                    }
                }
                val commentArrowRotation by animateFloatAsState(
                    targetValue = if (commentExpanded) 90f else 0f,
                    label = "commentArrowRotation"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 24.dp + touchPadding * 2)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .clickable { commentExpanded = !commentExpanded }
                        .padding(start = 12.dp, top = touchPadding, bottom = touchPadding),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = if (commentExpanded) strings.collapse else strings.expand,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.rotate(commentArrowRotation)
                    )
                }
            }
            Spacer(Modifier.height((8.dp - touchPadding).coerceAtLeast(0.dp)))
            if (comment != null) {
                Text(
                    text = comment,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = if (commentExpanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { layout ->
                        if (!commentExpanded) commentOverflowing = layout.hasVisualOverflow
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.extraSmall)
                        .clickable(onClick = onEditMark)
                        .padding(bottom = touchPadding)
                )
            }
        }
    }
}

@Composable
private fun MarkHeaderContent(
    cat: Category?,
    shelf: ShelfType?,
    grade: Int?,
    date: String?
) {
    val strings = LocalAppStrings.current
    if (shelf != null) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 24.dp)
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.shelfLabel(shelf, cat),
                    style = MaterialTheme.typography.labelMedium.centeredControlLabel(),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1
                )
            }
        }
    }
    if (grade != null) {
        if (shelf != null) Spacer(Modifier.width(8.dp))
        RatingStars(rating = grade.toDouble())
    }
    if (date != null) {
        if (shelf != null || grade != null) Spacer(Modifier.width(8.dp))
        Text(
            text = date,
            style = MaterialTheme.typography.labelSmall.centeredControlLabel(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun CommunitySection(
    community: UiState<List<CommunityEntry>>?,
    browserUrl: String?
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    Spacer(Modifier.height(20.dp))
    Text(strings.communityContent, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
    Spacer(Modifier.height(8.dp))
    when (community) {
        null, is UiState.Loading -> Text(
            text = strings.loading,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        is UiState.Error -> Text(
            text = strings.communityLoadFailed,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        is UiState.Success -> {
            val entries = community.data
            if (entries.isEmpty()) {
                Text(
                    text = strings.noCommunityContent,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                entries.forEachIndexed { index, entry ->
                    CommunityEntryCard(entry = entry)
                    if (index < entries.lastIndex) {
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
    if (!browserUrl.isNullOrBlank()) {
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { Browser.open(context, browserUrl) },
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape
        ) {
            Text(strings.openCommunityInBrowser)
        }
    }
}

/**
 * 计算社区条目头部中作者名可用的最大像素宽度；仅在剩余宽度 <= 0 时返回 null，
 * 确保状态（看过/想看等）、评分星与时间完整展示，有剩余空间时就按该宽度截断作者名。
 */
internal fun resolveCommunityHeaderAuthorWidth(
    maxWidth: Int,
    typeWidth: Int,
    actionWidth: Int,
    ratingWidth: Int,
    dateWidth: Int,
    separatorWidth: Int,
    gapDefault: Int,
    gapRating: Int
): Int? {
    var fixedWidth = typeWidth
    if (actionWidth > 0) fixedWidth += gapDefault + actionWidth
    if (ratingWidth > 0) fixedWidth += gapRating + ratingWidth
    if (dateWidth > 0) fixedWidth += gapDefault + dateWidth
    val authorOverhead = if (actionWidth > 0) separatorWidth else gapDefault
    val available = maxWidth - fixedWidth - authorOverhead
    return available.takeIf { it > 0 }
}

@Composable
private fun CommunityEntryHeader(entry: CommunityEntry) {
    val strings = LocalAppStrings.current
    val metaStyle = MaterialTheme.typography.labelSmall.centeredControlLabel()
    val hasAuthor = entry.author.isNotBlank()
    val hasAction = entry.action.isNotBlank()
    val rating = entry.rating?.takeIf { it > 0.0 }
    val date = entry.date?.takeIf { it.isNotBlank() }

    Layout(
        modifier = Modifier.fillMaxWidth(),
        content = {
            Text(
                text = when (entry.type) {
                    CommunityEntryType.COMMENT -> strings.comments
                    CommunityEntryType.REVIEW -> strings.reviews
                    CommunityEntryType.NOTE -> strings.notes
                },
                style = MaterialTheme.typography.labelMedium.centeredControlLabel(),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.layoutId("type")
            )
            if (hasAuthor) {
                Text(
                    text = entry.author,
                    style = metaStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.layoutId("author")
                )
            }
            if (hasAuthor && hasAction) {
                Text(
                    text = " · ",
                    style = metaStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.layoutId("separator")
                )
            }
            if (hasAction) {
                Text(
                    text = entry.action,
                    style = metaStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.layoutId("action")
                )
            }
            if (rating != null) {
                RatingStars(
                    rating = rating,
                    modifier = Modifier.layoutId("rating")
                )
            }
            if (date != null) {
                Text(
                    text = date,
                    style = metaStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.layoutId("date")
                )
            }
        }
    ) { measurables, constraints ->
        val gapDefault = 8.dp.roundToPx()
        val gapRating = 6.dp.roundToPx()
        val looseConstraints = Constraints(
            minWidth = 0,
            maxWidth = constraints.maxWidth,
            minHeight = 0,
            maxHeight = constraints.maxHeight
        )

        val typePlaceable = measurables.first { it.layoutId == "type" }.measure(looseConstraints)
        val actionPlaceable = measurables.firstOrNull { it.layoutId == "action" }?.measure(looseConstraints)
        val ratingPlaceable = measurables.firstOrNull { it.layoutId == "rating" }?.measure(looseConstraints)
        val datePlaceable = measurables.firstOrNull { it.layoutId == "date" }?.measure(looseConstraints)
        val sepPlaceable = measurables.firstOrNull { it.layoutId == "separator" }?.measure(looseConstraints)

        val authorMeasurable = measurables.firstOrNull { it.layoutId == "author" }
        val fixedWidth = typePlaceable.width +
            (actionPlaceable?.let { gapDefault + it.width } ?: 0) +
            (ratingPlaceable?.let { gapRating + it.width } ?: 0) +
            (datePlaceable?.let { gapDefault + it.width } ?: 0)
        if (constraints.hasBoundedWidth && fixedWidth > constraints.maxWidth) {
            val author = authorMeasurable?.measure(looseConstraints)
            val items = listOfNotNull(typePlaceable, author, actionPlaceable, ratingPlaceable, datePlaceable)
            val rows = mutableListOf<MutableList<Placeable>>()
            var rowWidth = 0
            for (item in items) {
                if (rows.isEmpty() || rowWidth + gapDefault + item.width > constraints.maxWidth) {
                    rows.add(mutableListOf(item))
                    rowWidth = item.width
                } else {
                    rows.last().add(item)
                    rowWidth += gapDefault + item.width
                }
            }
            val heights = rows.map { row -> row.maxOf { it.height } }
            val rowGap = 4.dp.roundToPx()
            val totalHeight = (heights.sum() + rowGap * (rows.size - 1))
                .coerceIn(constraints.minHeight, constraints.maxHeight)
            layout(constraints.maxWidth, totalHeight) {
                var y = 0
                rows.forEachIndexed { index, row ->
                    var x = 0
                    row.forEach { item ->
                        val itemX = if (item === datePlaceable) maxOf(x, constraints.maxWidth - item.width) else x
                        item.placeRelative(itemX, y + (heights[index] - item.height) / 2)
                        x = itemX + item.width + gapDefault
                    }
                    y += heights[index] + rowGap
                }
            }
        } else {
        val authorPlaceable = if (authorMeasurable != null) {
            if (constraints.hasBoundedWidth) {
                val authorMaxWidth = resolveCommunityHeaderAuthorWidth(
                    maxWidth = constraints.maxWidth,
                    typeWidth = typePlaceable.width,
                    actionWidth = actionPlaceable?.width ?: 0,
                    ratingWidth = ratingPlaceable?.width ?: 0,
                    dateWidth = datePlaceable?.width ?: 0,
                    separatorWidth = sepPlaceable?.width ?: 0,
                    gapDefault = gapDefault,
                    gapRating = gapRating
                )
                authorMaxWidth
                    ?.let { authorMeasurable.measure(looseConstraints.copy(maxWidth = it)) }
                    ?.takeIf { it.width > 0 }
            } else {
                authorMeasurable.measure(looseConstraints).takeIf { it.width > 0 }
            }
        } else {
            null
        }

        var leftWidth = typePlaceable.width
        if (authorPlaceable != null) {
            leftWidth += gapDefault + authorPlaceable.width
        }
        if (actionPlaceable != null) {
            leftWidth += if (authorPlaceable != null && sepPlaceable != null) sepPlaceable.width else gapDefault
            leftWidth += actionPlaceable.width
        }
        if (ratingPlaceable != null) {
            leftWidth += gapRating + ratingPlaceable.width
        }

        val activeSepPlaceable = if (authorPlaceable != null) sepPlaceable else null
        val rowHeight = listOfNotNull(
            typePlaceable,
            authorPlaceable,
            activeSepPlaceable,
            actionPlaceable,
            ratingPlaceable,
            datePlaceable
        ).maxOf { it.height }.coerceIn(constraints.minHeight, constraints.maxHeight)

        val layoutWidth = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            (leftWidth + (datePlaceable?.let { gapDefault + it.width } ?: 0))
                .coerceAtLeast(constraints.minWidth)
        }

        layout(layoutWidth, rowHeight) {
            fun placeCentered(placeable: Placeable, xPos: Int) {
                placeable.placeRelative(xPos, (rowHeight - placeable.height) / 2)
            }
            var x = 0
            placeCentered(typePlaceable, x)
            x += typePlaceable.width
            if (authorPlaceable != null) {
                x += gapDefault
                placeCentered(authorPlaceable, x)
                x += authorPlaceable.width
            }
            if (actionPlaceable != null) {
                if (activeSepPlaceable != null) {
                    placeCentered(activeSepPlaceable, x)
                    x += activeSepPlaceable.width
                } else {
                    x += gapDefault
                }
                placeCentered(actionPlaceable, x)
                x += actionPlaceable.width
            }
            if (ratingPlaceable != null) {
                x += gapRating
                placeCentered(ratingPlaceable, x)
                x += ratingPlaceable.width
            }
            if (datePlaceable != null) {
                val dateX = (layoutWidth - datePlaceable.width).coerceAtLeast(x + gapDefault)
                placeCentered(datePlaceable, dateX)
            }
        }
        }
    }
}

@Composable
private fun CommunityEntryCard(entry: CommunityEntry) {
    val context = LocalContext.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                entry.url?.takeIf { it.isNotBlank() }?.let { url ->
                    Modifier.clickable { Browser.open(context, url) }
                } ?: Modifier
            ),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            CommunityEntryHeader(entry = entry)
            Spacer(Modifier.height(6.dp))
            Text(
                text = entry.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
