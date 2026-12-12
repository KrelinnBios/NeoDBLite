package com.krelinnbios.neodblite.ui.page

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.krelinnbios.neodblite.data.model.Category
import com.krelinnbios.neodblite.data.model.ItemBrief
import com.krelinnbios.neodblite.ui.UiState
import com.krelinnbios.neodblite.ui.component.AppToast
import com.krelinnbios.neodblite.ui.component.EmptyBox
import com.krelinnbios.neodblite.ui.component.ErrorBox
import com.krelinnbios.neodblite.ui.component.ItemGridCard
import com.krelinnbios.neodblite.ui.component.LoadingBox
import com.krelinnbios.neodblite.ui.component.QuickMarkSheet
import com.krelinnbios.neodblite.ui.i18n.LocalAppStrings
import com.krelinnbios.neodblite.ui.vm.DiscoverFeed
import com.krelinnbios.neodblite.ui.vm.DiscoverViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverPage(
    discoverVM: DiscoverViewModel,
    onOpenSearch: () -> Unit,
    onOpenItem: (ItemBrief) -> Unit,
    onOpenOriginalPodcasts: () -> Unit,
    onOpenFeaturedCollections: () -> Unit
) {
    val strings = LocalAppStrings.current
    val feed by discoverVM.feed.collectAsState()
    val state by discoverVM.state.collectAsState()
    val refreshing by discoverVM.refreshing.collectAsState()
    var quickMarkItem by remember { mutableStateOf<ItemBrief?>(null) }

    val listState = rememberLazyListState()
    val selectedIndex = when (val f = feed) {
        DiscoverFeed.TrendingNow -> 0
        DiscoverFeed.ForYou -> 1
        is DiscoverFeed.CategoryFeed -> {
            val idx = discoverCategories.indexOf(f.category)
            if (idx >= 0) idx + 2 else -1
        }
    }
    LaunchedEffect(selectedIndex) {
        if (selectedIndex < 0) return@LaunchedEffect
        val info = listState.layoutInfo
        val item = info.visibleItemsInfo.firstOrNull { it.index == selectedIndex }
        if (item == null) {
            listState.animateScrollToItem(selectedIndex)
        } else {
            val visibleEnd = info.viewportEndOffset - info.afterContentPadding
            val visibleStart = info.viewportStartOffset + info.beforeContentPadding
            if (item.offset + item.size > visibleEnd) {
                listState.animateScrollBy((item.offset + item.size - visibleEnd).toFloat())
            } else if (item.offset < visibleStart) {
                listState.animateScrollBy((item.offset - visibleStart).toFloat())
            }
        }
    }

    val selectFeedWithHint: (DiscoverFeed, String) -> Unit = { target, label ->
        val switched = feed != target
        discoverVM.selectFeed(target)
        if (switched) {
            AppToast.show(label, durationMillis = 1_200L)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // 折叠后的单行顶栏：左右边距与下方海报网格（12dp）对齐，放得下时均匀铺开，窄屏时保持固定间距横向滚动。
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                state = listState,
                modifier = Modifier.weight(1f),
                horizontalArrangement = evenlySpacedOrCompact,
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    DiscoverIconTab(
                        icon = Icons.Filled.LocalFireDepartment,
                        contentDescription = strings.trendingNow,
                        selected = feed == DiscoverFeed.TrendingNow,
                        onClick = { selectFeedWithHint(DiscoverFeed.TrendingNow, strings.trendingNow) }
                    )
                }
                item {
                    DiscoverIconTab(
                        icon = Icons.Filled.AutoAwesome,
                        contentDescription = strings.forYou,
                        selected = feed == DiscoverFeed.ForYou,
                        onClick = { selectFeedWithHint(DiscoverFeed.ForYou, strings.forYou) }
                    )
                }
                items(discoverCategories) { cat ->
                    val label = strings.categoryLabel(cat)
                    DiscoverIconTab(
                        icon = categoryIcon(cat),
                        contentDescription = label,
                        selected = feed == DiscoverFeed.CategoryFeed(cat),
                        onClick = { selectFeedWithHint(DiscoverFeed.CategoryFeed(cat), label) }
                    )
                }
            }
            VerticalDivider(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .height(20.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DiscoverActionIcon(
                    icon = Icons.Filled.CollectionsBookmark,
                    contentDescription = strings.featuredCollections,
                    onClick = onOpenFeaturedCollections
                )
                DiscoverActionIcon(
                    icon = Icons.Filled.Podcasts,
                    contentDescription = strings.originalPodcasts,
                    onClick = onOpenOriginalPodcasts
                )
                DiscoverActionIcon(
                    icon = Icons.Filled.Search,
                    contentDescription = strings.searchPlaceholder,
                    onClick = onOpenSearch
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when (val s = state) {
                is UiState.Loading -> LoadingBox()
                is UiState.Error -> ErrorBox(s.message, onRetry = { discoverVM.load() })
                is UiState.Success -> {
                    PullToRefreshBox(
                        isRefreshing = refreshing,
                        onRefresh = { discoverVM.refresh() },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (s.data.isEmpty()) {
                            EmptyBox(strings.noContent)
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                gridItems(s.data) { item ->
                                    ItemGridCard(
                                        item = item,
                                        onClick = { onOpenItem(item) },
                                        onLongClick = { quickMarkItem = item }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    quickMarkItem?.let { item ->
        QuickMarkSheet(item = item, onDismiss = { quickMarkItem = null })
    }
}

/** 放得下时均匀铺开消除末尾留白；窄屏超出时退回 4dp 固定间距以便横向滚动。 */
private val evenlySpacedOrCompact = object : Arrangement.Horizontal {
    override val spacing = 4.dp
    override fun Density.arrange(
        totalSize: Int,
        sizes: IntArray,
        layoutDirection: LayoutDirection,
        outPositions: IntArray
    ) {
        if (sizes.isEmpty()) return
        val minSpacingPx = 4.dp.roundToPx()
        val minRequired = sizes.sum() + minSpacingPx * (sizes.size - 1)
        if (minRequired <= totalSize && sizes.size > 1) {
            with(Arrangement.SpaceBetween) {
                arrange(totalSize, sizes, layoutDirection, outPositions)
            }
        } else {
            with(Arrangement.spacedBy(4.dp)) {
                arrange(totalSize, sizes, layoutDirection, outPositions)
            }
        }
    }
}

/** 首页顶栏纯图标切换按钮：固定 36dp 圆形热区，避免在窄屏边缘被裁切。 */
@Composable
private fun DiscoverIconTab(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable(role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(23.dp)
        )
    }
}

/** 顶栏右侧固定图标按钮。 */
@Composable
private fun DiscoverActionIcon(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(23.dp)
        )
    }
}

private val discoverCategories = listOf(
    Category.BOOK,
    Category.MOVIE,
    Category.TV,
    Category.GAME,
    Category.MUSIC,
    Category.PODCAST
)

private fun categoryIcon(category: Category): ImageVector = when (category) {
    Category.BOOK -> Icons.AutoMirrored.Filled.MenuBook
    Category.MOVIE -> Icons.Filled.Movie
    Category.TV -> Icons.Filled.Tv
    Category.MUSIC -> Icons.Filled.MusicNote
    Category.GAME -> Icons.Filled.SportsEsports
    Category.PODCAST -> Icons.Filled.Mic
    Category.PERFORMANCE -> Icons.Filled.TheaterComedy
}
