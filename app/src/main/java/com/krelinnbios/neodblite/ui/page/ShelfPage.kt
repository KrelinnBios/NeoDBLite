package com.krelinnbios.neodblite.ui.page

import com.krelinnbios.neodblite.ui.component.SearchFieldInput
import com.krelinnbios.neodblite.ui.component.compactMenuPadding
import com.krelinnbios.neodblite.ui.component.contentMenuWidth
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import com.krelinnbios.neodblite.ui.theme.neoDBSheetShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.krelinnbios.neodblite.data.model.Category
import com.krelinnbios.neodblite.data.model.ItemBrief
import com.krelinnbios.neodblite.data.model.MarkInRequest
import com.krelinnbios.neodblite.data.model.MarkSchema
import com.krelinnbios.neodblite.data.model.ShelfType
import com.krelinnbios.neodblite.data.model.Tag
import com.krelinnbios.neodblite.data.model.Visibility
import com.krelinnbios.neodblite.ui.UiState
import com.krelinnbios.neodblite.ui.component.AdaptiveTabRow
import com.krelinnbios.neodblite.ui.component.AppToast
import com.krelinnbios.neodblite.ui.component.EmptyBox
import com.krelinnbios.neodblite.ui.component.ErrorBox
import com.krelinnbios.neodblite.ui.component.LoadingBox
import com.krelinnbios.neodblite.ui.component.MarkDraft
import com.krelinnbios.neodblite.ui.component.MarkEditor
import com.krelinnbios.neodblite.ui.component.MarkRow
import com.krelinnbios.neodblite.ui.component.SearchFieldSurface
import com.krelinnbios.neodblite.ui.component.ShelfCalendar
import com.krelinnbios.neodblite.ui.i18n.AppStrings
import com.krelinnbios.neodblite.ui.i18n.LocalAppStrings
import com.krelinnbios.neodblite.ui.vm.ShelfViewModel
import com.krelinnbios.neodblite.ui.vm.TagItemsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShelfPage(
    shelfVM: ShelfViewModel,
    onOpenItem: (ItemBrief) -> Unit
) {
    val strings = LocalAppStrings.current
    val keyboard = LocalSoftwareKeyboardController.current
    val tagItemsVM: TagItemsViewModel = viewModel()

    val shelfType by shelfVM.shelfType.collectAsState()
    val category by shelfVM.category.collectAsState()
    val toast by shelfVM.toast.collectAsState()
    val userTags by shelfVM.userTags.collectAsState()
    val categoryCounts by shelfVM.categoryCounts.collectAsState()
    val allCategoryCount = categoryCounts.takeIf { it.size == Category.entries.size }?.values?.sum()

    var showCalendar by remember { mutableStateOf(false) }
    var selectedDay by remember(shelfType, category) { mutableStateOf<String?>(null) }
    // 选中标签后进入「标签模式」，展示该标签下的全部条目；切换书架状态会退出标签模式。
    var selectedTag by remember(shelfType) { mutableStateOf<Tag?>(null) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember(shelfType, category, selectedTag) { mutableStateOf(TextFieldValue("")) }
    var editingMark by remember { mutableStateOf<MarkSchema?>(null) }
    val query = searchQuery.text.trim()
    val calendarVisible = selectedTag == null && showCalendar
    val date = selectedDay.takeIf { selectedTag == null }
    val showAll = query.isNotBlank() || calendarVisible || date != null
    val pagination = if (selectedTag == null) shelfVM.pagination else tagItemsVM.pagination
    val loadingAll by pagination.loadingAll.collectAsState()

    DisposableEffect(shelfVM) {
        onDispose {
            shelfVM.closeTagMenu()
            shelfVM.invalidateTagCounts()
        }
    }
    LaunchedEffect(shelfVM) {
        shelfVM.ensureLoaded()
    }
    LaunchedEffect(toast) {
        toast?.let {
            AppToast.show(it)
            shelfVM.consumeToast()
        }
    }
    LaunchedEffect(selectedTag?.uuid, category, shelfType) {
        selectedTag?.uuid?.let { tagItemsVM.loadOnce(it, category, shelfType) }
    }
    LaunchedEffect(pagination, showAll, query, calendarVisible) {
        shelfVM.pagination.setNeedsAll(selectedTag == null && showAll)
        tagItemsVM.pagination.setNeedsAll(selectedTag != null && showAll)
    }
    LaunchedEffect(pagination) {
        pagination.errors.collect { AppToast.show(it) }
    }

    val shelves = ShelfType.entries

    Column(modifier = Modifier.fillMaxSize()) {
        // 自适应页签：标签短就等宽铺满，长（英文/日文）才横向滚动。
        AdaptiveTabRow(
            tabs = shelves,
            selectedIndex = shelves.indexOf(shelfType),
            label = { strings.shelfLabel(it, category) },
            onSelect = { shelfVM.selectShelf(it) }
        )

        // 工具栏：四个按钮均匀分布，顺序为 日历 / 类型 / 标签 / 搜索。
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = { showCalendar = !showCalendar }) {
                    Icon(
                        imageVector = Icons.Filled.DateRange,
                        contentDescription = null,
                        tint = if (showCalendar) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                var catExpanded by remember { mutableStateOf(false) }
                LaunchedEffect(catExpanded, shelfType) {
                    if (catExpanded) shelfVM.loadCategoryCounts()
                }
                IconButton(onClick = { catExpanded = true }) {
                    Icon(
                        imageVector = Icons.Filled.Category,
                        contentDescription = null,
                        tint = if (category != null) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CompactDropdownMenu(
                    expanded = catExpanded,
                    onDismissRequest = { catExpanded = false },
                    labels = listOf(menuLabel(strings.all, allCategoryCount)) +
                        Category.entries.map { menuLabel(strings.categoryLabel(it), categoryCounts[it]) }
                ) {
                    CompactMenuItem(
                        label = menuLabel(strings.all, allCategoryCount),
                        color = if (category == null) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                        onClick = { shelfVM.selectCategory(null); catExpanded = false }
                    )
                    Category.entries.forEach { cat ->
                        CompactMenuItem(
                            label = menuLabel(strings.categoryLabel(cat), categoryCounts[cat]),
                            color = if (cat == category) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface,
                            onClick = { shelfVM.selectCategory(cat); catExpanded = false }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                var tagsExpanded by remember { mutableStateOf(false) }
                if (tagsExpanded) {
                    DisposableEffect(shelfVM, shelfType, category) {
                        shelfVM.loadTags()
                        onDispose { shelfVM.closeTagMenu() }
                    }
                }
                IconButton(onClick = { tagsExpanded = true }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Label,
                        contentDescription = null,
                        tint = if (selectedTag != null) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CompactDropdownMenu(
                    expanded = tagsExpanded,
                    onDismissRequest = { tagsExpanded = false },
                    labels = listOf(strings.all) + userTags.tags.map { menuLabel(it.bestTitle, it.itemCount) } +
                        listOfNotNull(when {
                            userTags.loading -> strings.loading
                            userTags.failed -> strings.networkError
                            userTags.tags.isEmpty() -> strings.noContent
                            else -> null
                        })
                ) {
                    CompactMenuItem(
                        label = strings.all,
                        color = if (selectedTag == null) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                        onClick = { selectedTag = null; tagsExpanded = false }
                    )
                    userTags.tags.forEach { tag ->
                        CompactMenuItem(
                            label = menuLabel(tag.bestTitle, tag.itemCount),
                            color = if (tag.uuid == selectedTag?.uuid) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface,
                            onClick = { selectedTag = tag; tagsExpanded = false }
                        )
                    }
                    if (userTags.loading || userTags.failed || userTags.tags.isEmpty()) {
                        CompactMenuItem(
                            label = when {
                                userTags.loading -> strings.loading
                                userTags.failed -> strings.networkError
                                else -> strings.noContent
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                            onClick = { if (userTags.failed && !userTags.loading) shelfVM.loadTags() }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = {
                    val next = !showSearch
                    showSearch = next
                    if (!next) keyboard?.hide()
                }) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = if (showSearch) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (showSearch) {
            var searchFocused by remember { mutableStateOf(false) }
            val focusRequester = remember { FocusRequester() }
            val colors = MaterialTheme.colorScheme
            LaunchedEffect(Unit) {
                focusRequester.requestFocus()
                keyboard?.show()
            }
            SearchFieldSurface(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                focused = searchFocused
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SearchFieldInput(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = strings.searchPlaceholder,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                            .focusRequester(focusRequester)
                            .onFocusChanged { searchFocused = it.isFocused }
                    )
                    if (searchQuery.text.isNotEmpty()) {
                        IconButton(onClick = {
                            searchQuery = TextFieldValue("")
                            focusRequester.requestFocus()
                        }) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = strings.clearInput,
                                tint = colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            if (query.isNotEmpty() && loadingAll) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            key(shelfType, category, selectedTag?.uuid) {
                val state by pagination.state.collectAsState()
                val loadingPage by pagination.loadingPage.collectAsState()
                when (val s = state) {
                    is UiState.Loading -> LoadingBox()
                    is UiState.Error -> ErrorBox(s.message, onRetry = pagination::refresh)
                    is UiState.Success -> {
                        val page = s.data
                        val marks = if (showAll) page.allMarks ?: page.marks else page.marks
                        val displayed = remember(marks, date, query) {
                            marks.filter { mark ->
                                (date == null || mark.createdTime?.startsWith(date) == true) &&
                                    (query.isBlank() || mark.item?.bestTitle?.contains(query, ignoreCase = true) == true)
                            }
                        }
                        Column(modifier = Modifier.fillMaxSize()) {
                            if (calendarVisible) {
                                ShelfCalendar(
                                    marks = marks,
                                    selectedDay = selectedDay,
                                    onSelectDay = { selectedDay = it }
                                )
                                if (loadingAll) {
                                    LinearProgressIndicator(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                                    )
                                }
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                // 只有翻页或切换视图时重建列表，原页刷新保留滚动位置。
                                key(if (showAll) 0 else page.number) {
                                    if (selectedTag == null) {
                                        PullToRefreshBox(
                                            isRefreshing = loadingPage,
                                            onRefresh = shelfVM::refresh,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            ShelfMarkList(displayed, onOpenItem, { editingMark = it }, strings)
                                        }
                                    } else {
                                        ShelfMarkList(displayed, onOpenItem, { editingMark = it }, strings)
                                    }
                                }
                            }
                            if (!showAll && page.totalPages > 0) {
                                ShelfPageControls(
                                    page = page.number,
                                    totalPages = page.totalPages,
                                    loading = loadingPage,
                                    onSelectPage = pagination::turnPage,
                                    strings = strings
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editingMark?.let { mark ->
        val item = mark.item
        val uuid = item?.uuid
        if (item != null && !uuid.isNullOrBlank()) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { editingMark = null },
                sheetState = sheetState,
                shape = neoDBSheetShape()
            ) {
                MarkEditor(
                    category = Category.fromApi(item.category ?: item.type),
                    existing = MarkDraft(
                        shelf = ShelfType.fromApi(mark.shelfType) ?: shelfType,
                        grade = mark.ratingGrade ?: 0,
                        comment = mark.commentText.orEmpty(),
                        visibility = Visibility.fromApi(mark.visibility),
                        tags = mark.tags,
                        shareToFediverse = false,
                        createdTime = mark.createdTime
                    ),
                    hasExisting = true,
                    onSave = { draft ->
                        shelfVM.saveMark(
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
                            savedMessage = strings.saved,
                            onSuccess = { if (selectedTag != null) tagItemsVM.pagination.refresh() }
                        )
                        editingMark = null
                    },
                    onDelete = {
                        shelfVM.deleteMark(
                            uuid,
                            deletedMessage = strings.markDeleted,
                            onSuccess = { if (selectedTag != null) tagItemsVM.pagination.refresh() }
                        )
                        editingMark = null
                    }
                )
            }
        }
    }
}

@Composable
private fun ShelfMarkList(
    marks: List<MarkSchema>,
    onOpenItem: (ItemBrief) -> Unit,
    onEdit: (MarkSchema) -> Unit,
    strings: AppStrings
) {
    val rowKeys = remember(marks) {
        val seen = mutableSetOf<String>()
        marks.mapIndexed { index, mark ->
            val uuid = mark.item?.uuid
            if (!uuid.isNullOrBlank() && seen.add(uuid)) "item:$uuid" else "row:$index"
        }
    }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        itemsIndexed(marks, key = { index, _ -> rowKeys[index] }) { _, mark ->
            mark.item?.let { item ->
                MarkRow(
                    mark = mark,
                    onClick = { onOpenItem(item) },
                    onEdit = if (item.uuid.isNullOrBlank()) null else { { onEdit(mark) } }
                )
            }
        }
        if (marks.isEmpty()) {
            item { EmptyBox(strings.noContent, modifier = Modifier.fillParentMaxHeight()) }
        }
    }
}

@Composable
private fun ShelfPageControls(
    page: Int,
    totalPages: Int,
    loading: Boolean,
    onSelectPage: (Int) -> Unit,
    strings: AppStrings
) {
    val canSelectPage = !loading && totalPages > 1
    var expanded by remember(page, totalPages, canSelectPage) { mutableStateOf(false) }
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val pageLabelStyle = MaterialTheme.typography.labelLarge
    val digits = totalPages.toString().length
    val horizontalPadding = 12.dp
    val menuWidth = remember(textMeasurer, density, pageLabelStyle, digits) {
        val textWidth = ('0'..'9').maxOf { digit ->
            textMeasurer.measure(digit.toString().repeat(digits), style = pageLabelStyle).size.width
        }
        maxOf(48.dp, with(density) { textWidth.toDp() } + horizontalPadding * 2)
    }
    val anchorWidth = maxOf(112.dp, menuWidth)
    val menuHeight = minOf(
        (LocalConfiguration.current.screenHeightDp * 0.45f).dp,
        (minOf(totalPages, 6) * 48).dp
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { onSelectPage(page - 1) }, enabled = !loading && page > 1) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = strings.previousPage)
        }
        Box(modifier = Modifier.width(anchorWidth), contentAlignment = Alignment.Center) {
            TextButton(
                onClick = { expanded = true },
                enabled = canSelectPage,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                shape = CircleShape,
                modifier = Modifier.semantics { onClick(label = strings.selectPage, action = null) }
            ) {
                Text(page.toString())
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                offset = DpOffset((anchorWidth - menuWidth) / 2, 0.dp)
            ) {
                // 下拉菜单测量固有宽度，外层固定尺寸使内部列表可以独立滚动。
                Box(modifier = Modifier.width(menuWidth).height(menuHeight)) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        state = rememberLazyListState(initialFirstVisibleItemIndex = page - 1)
                    ) {
                        items(count = totalPages) { index ->
                            val number = index + 1
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = number.toString(),
                                        modifier = Modifier.fillMaxWidth(),
                                        style = pageLabelStyle,
                                        textAlign = TextAlign.Center,
                                        color = if (number == page) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    expanded = false
                                    onSelectPage(number)
                                },
                                contentPadding = PaddingValues(horizontal = horizontalPadding),
                                modifier = Modifier.semantics { selected = number == page }
                            )
                        }
                    }
                }
            }
        }
        IconButton(onClick = { onSelectPage(page + 1) }, enabled = !loading && page < totalPages) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = strings.nextPage)
        }
    }
}

@Composable
private fun CompactDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    labels: List<String>,
    content: @Composable ColumnScope.() -> Unit
) {
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.45f).dp
    val menuWidth = contentMenuWidth(labels, MaterialTheme.typography.labelLarge)
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = Modifier.width(menuWidth).heightIn(max = maxHeight)
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
private fun CompactMenuItem(
    label: String,
    color: Color,
    onClick: () -> Unit,
    style: TextStyle? = null
) {
    Text(
        text = label,
        style = style ?: MaterialTheme.typography.labelLarge,
        color = color,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = compactMenuPadding, vertical = 8.dp)
    )
}

private fun menuLabel(label: String, count: Int?): String =
    count?.let { "$label ($it)" } ?: label
