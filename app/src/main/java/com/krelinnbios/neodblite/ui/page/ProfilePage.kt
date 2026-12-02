package com.krelinnbios.neodblite.ui.page

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.krelinnbios.neodblite.BuildConfig
import com.krelinnbios.neodblite.data.model.Collection
import com.krelinnbios.neodblite.data.model.ItemBrief
import com.krelinnbios.neodblite.data.model.NeoUser
import com.krelinnbios.neodblite.data.model.ShelfType
import com.krelinnbios.neodblite.ui.UiState
import com.krelinnbios.neodblite.ui.component.AppUpdateDialog
import com.krelinnbios.neodblite.ui.component.AppUpdateFailureDialog
import com.krelinnbios.neodblite.ui.component.AppToast
import com.krelinnbios.neodblite.ui.component.CoverImage
import com.krelinnbios.neodblite.ui.component.EmptyBox
import com.krelinnbios.neodblite.ui.component.ErrorBox
import com.krelinnbios.neodblite.ui.component.LoadingBox
import com.krelinnbios.neodblite.ui.component.SupportProjectDialog
import com.krelinnbios.neodblite.ui.i18n.AppLanguage
import com.krelinnbios.neodblite.ui.i18n.LocalAppStrings
import com.krelinnbios.neodblite.ui.theme.AppTheme
import com.krelinnbios.neodblite.ui.theme.AppThemeMode
import com.krelinnbios.neodblite.ui.theme.AppThemeSettings
import com.krelinnbios.neodblite.ui.vm.FeaturedCollectionTarget
import com.krelinnbios.neodblite.ui.vm.ProfileViewModel
import com.krelinnbios.neodblite.util.AppUpdateCheckResult
import com.krelinnbios.neodblite.util.AppUpdateInfo
import com.krelinnbios.neodblite.util.AppUpdateManager
import com.krelinnbios.neodblite.util.Browser
import com.krelinnbios.neodblite.util.profileWebUrl
import kotlinx.coroutines.launch

private const val FEEDBACK_URL = "https://github.com/KrelinnBios/NeoDBLite/issues/new"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilePage(
    user: NeoUser,
    host: String,
    profileVM: ProfileViewModel,
    onOpenItem: (ItemBrief) -> Unit,
    onOpenShelf: (ShelfType) -> Unit,
    onOpenCollections: () -> Unit,
    onOpenCollection: (Collection) -> Unit,
    currentTheme: AppThemeSettings,
    onThemeChange: (AppThemeSettings) -> Unit,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onLogout: () -> Unit
) {
    val state by profileVM.state.collectAsState()
    val refreshing by profileVM.refreshing.collectAsState()
    var showSettings by remember { mutableStateOf(false) }
    val profileBio = when (val s = state) {
        is UiState.Success -> s.data.bio ?: user.bioText
        else -> user.bioText
    }

    LaunchedEffect(user.url, user.username, user.externalAcct, host) {
        profileVM.bind(user, host)
    }
    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = { profileVM.refresh() },
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
        ) {
            item { ProfileHeader(user = user, host = host, bio = profileBio, onOpenSettings = { showSettings = true }) }

            when (val s = state) {
                is UiState.Loading -> item {
                    Box(modifier = Modifier.fillMaxWidth().height(180.dp)) { LoadingBox() }
                }
                is UiState.Error -> item {
                    Box(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                        ErrorBox(s.message, onRetry = { profileVM.load() })
                    }
                }
                is UiState.Success -> {
                    item {
                        ShelfSummary(
                            counts = s.data.counts,
                            onOpenShelf = onOpenShelf
                        )
                    }
                    item { CollectionsEntry(onClick = onOpenCollections) }
                    if (s.data.targets.isNotEmpty()) {
                        item {
                            TargetsSection(
                                targets = s.data.targets,
                                onOpenCollection = onOpenCollection
                            )
                        }
                    }
                    item {
                        RecentSection(
                            items = s.data.recent,
                            onOpenItem = onOpenItem
                        )
                    }
                }
            }
        }
    }

    if (showSettings) {
        ProfileSettingsDialog(
            currentTheme = currentTheme,
            onThemeChange = onThemeChange,
            currentLanguage = currentLanguage,
            onLanguageChange = onLanguageChange,
            onLogout = onLogout,
            onDismiss = { showSettings = false }
        )
    }
}

@Composable
private fun ProfileHeader(
    user: NeoUser,
    host: String,
    bio: String?,
    onOpenSettings: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val url = remember(user.url, user.username, user.externalAcct, host) {
        profileWebUrl(user, host)
    }
    var bioExpanded by remember(user.url, user.username, user.externalAcct) { mutableStateOf(false) }
    Surface(
        modifier = Modifier.padding(horizontal = 12.dp).fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val avatar = user.avatar
                if (!avatar.isNullOrBlank()) {
                    AsyncImage(
                        model = avatar,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                } else {
                    Spacer(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.bestName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = user.externalAcct?.takeIf { it.isNotBlank() } ?: host,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = strings.navSettings,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { bioExpanded = !bioExpanded }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.bio,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            val bioArrowRotation by animateFloatAsState(
                targetValue = if (bioExpanded) 90f else 0f,
                label = "bioArrowRotation"
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.rotate(bioArrowRotation)
                )
            }
            if (bioExpanded) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = bio?.takeIf { it.isNotBlank() } ?: strings.noBio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            url?.takeIf { it.isNotBlank() }?.let {
                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = { Browser.open(context, it) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape
                ) {
                    Text(strings.openHomepage)
                }
            }
        }
    }
}

@Composable
private fun ProfileSettingsDialog(
    currentTheme: AppThemeSettings,
    onThemeChange: (AppThemeSettings) -> Unit,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onLogout: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isDark = currentTheme.mode.isDark(isSystemInDarkTheme())
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var updateInfo by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var manualUpdateFailure by remember { mutableStateOf<String?>(null) }
    var showSupport by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var isAutoUpdateEnabled by remember {
        mutableStateOf(AppUpdateManager.isAutoUpdateEnabled(context))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(0.88f),
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp)
            ) {
                Text(
                    text = strings.navSettings,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))

                SettingDropdownRow(
                    label = strings.language,
                    valueLabel = strings.languageLabel(currentLanguage),
                    menuLabels = AppLanguage.entries.map { strings.languageLabel(it) }
                ) { dismiss ->
                    AppLanguage.entries.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text(strings.languageLabel(lang), style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                            contentPadding = PaddingValues(horizontal = settingsMenuItemPadding),
                            onClick = { onLanguageChange(lang); dismiss() }
                        )
                    }
                }

                SettingDropdownRow(
                    label = strings.themeAppearance,
                    valueLabel = strings.themeModeLabel(currentTheme.mode),
                    menuLabels = AppThemeMode.entries.map { strings.themeModeLabel(it) }
                ) { dismiss ->
                    AppThemeMode.entries.forEach { mode ->
                        DropdownMenuItem(
                            text = { Text(strings.themeModeLabel(mode), style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                            contentPadding = PaddingValues(horizontal = settingsMenuItemPadding),
                            onClick = {
                                onThemeChange(currentTheme.copy(mode = mode))
                                dismiss()
                            }
                        )
                    }
                }

                SettingDropdownRow(
                    label = strings.themeColor,
                    valueLabel = strings.themeLabel(currentTheme.color),
                    menuLabels = AppTheme.entries.map { strings.themeLabel(it) },
                    valueLeading = { ColorDot(MaterialTheme.colorScheme.primary) }
                ) { dismiss ->
                    AppTheme.entries.forEach { theme ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable {
                                    onThemeChange(currentTheme.copy(color = theme))
                                    dismiss()
                                }
                                .padding(horizontal = settingsMenuItemPadding),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ColorDot(theme.scheme(isDark).primary)
                            Spacer(Modifier.width(settingsMenuIconSpacing))
                            Text(
                                text = strings.themeLabel(theme),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                AutoUpdateRow(
                    enabled = isAutoUpdateEnabled,
                    onEnabledChange = { enabled ->
                        isAutoUpdateEnabled = enabled
                        AppUpdateManager.setAutoUpdateEnabled(context, enabled)
                    }
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

                ClickRow(
                    title = strings.checkUpdate,
                    subtitle = if (checking) strings.checking
                    else "${strings.currentVersionPrefix}${BuildConfig.VERSION_NAME}"
                ) {
                    if (checking) return@ClickRow
                    checking = true
                    scope.launch {
                        when (val result = AppUpdateManager.checkForUpdate()) {
                            AppUpdateCheckResult.NoUpdate ->
                                AppToast.show(strings.alreadyLatest)
                            is AppUpdateCheckResult.UpdateAvailable -> updateInfo = result.info
                            is AppUpdateCheckResult.Failed ->
                                manualUpdateFailure = result.reason
                        }
                        checking = false
                    }
                }

                ClickRow(title = strings.feedback) {
                    Browser.open(context, FEEDBACK_URL)
                }

                ClickRow(title = strings.supportProject) { showSupport = true }

                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

                ClickRow(title = strings.logout) { showLogoutConfirm = true }
                ClickRow(title = strings.close) { onDismiss() }
            }
        }
    }

    updateInfo?.let { info ->
        AppUpdateDialog(info = info, onDismiss = { updateInfo = null })
    }

    manualUpdateFailure?.let {
        AppUpdateFailureDialog(reason = it, onDismiss = { manualUpdateFailure = null })
    }

    if (showSupport) {
        SupportProjectDialog(onDismiss = { showSupport = false })
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text(strings.logoutTitle) },
            text = { Text(strings.logoutMessage) },
            confirmButton = {
                TextButton(
                    shape = CircleShape,
                    onClick = {
                        showLogoutConfirm = false
                        onDismiss()
                        onLogout()
                    }
                ) { Text(strings.logout) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }, shape = CircleShape) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

private val settingsMenuItemPadding = 12.dp
private val settingsMenuIconSize = 14.dp
private val settingsMenuIconSpacing = 8.dp

@Composable
private fun ColorDot(color: Color) {
    Box(
        modifier = Modifier
            .size(settingsMenuIconSize)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun SettingDropdownRow(
    label: String,
    valueLabel: String,
    menuLabels: List<String>,
    valueLeading: (@Composable () -> Unit)? = null,
    menuContent: @Composable (dismiss: () -> Unit) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val menuStyle = MaterialTheme.typography.labelLarge
    val leadingWidth = if (valueLeading != null) settingsMenuIconSize + settingsMenuIconSpacing else 0.dp
    // 与页码菜单一致：测量最长选项，再计入实际内边距和前置图标。
    val menuWidth = remember(textMeasurer, density, menuStyle, menuLabels, leadingWidth, configuration.screenWidthDp) {
        val textWidth = menuLabels.maxOfOrNull {
            textMeasurer.measure(it, style = menuStyle, maxLines = 1, softWrap = false).size.width
        } ?: 0
        val maxWidth = (configuration.screenWidthDp.dp - 32.dp).coerceAtLeast(48.dp)
        (with(density) { textWidth.toDp() } + settingsMenuItemPadding * 2 + leadingWidth)
            .coerceIn(48.dp, maxWidth)
    }
    var anchorWidthPx by remember { mutableStateOf(0) }
    val anchorWidth = with(density) { anchorWidthPx.toDp() }
    // 菜单项高 48 dp，菜单上下各有 8 dp 内边距。
    val maxMenuHeight = minOf((configuration.screenHeightDp * 0.45f).dp, (6 * 48 + 2 * 8).dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = true }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Box {
            Row(
                modifier = Modifier.onSizeChanged { anchorWidthPx = it.width },
                verticalAlignment = Alignment.CenterVertically
            ) {
                valueLeading?.invoke()
                if (valueLeading != null) Spacer(Modifier.width(6.dp))
                Text(
                    text = valueLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.width(menuWidth).heightIn(max = maxMenuHeight),
                offset = DpOffset(anchorWidth - menuWidth, 0.dp)
            ) {
                menuContent { expanded = false }
            }
        }
    }
}

@Composable
private fun ClickRow(
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        if (subtitle != null) {
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AutoUpdateRow(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEnabledChange(!enabled) }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(strings.autoUpdateCheck, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(2.dp))
            Text(strings.autoUpdateCheckSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = enabled, onCheckedChange = onEnabledChange)
    }
}

@Composable
private fun CollectionsEntry(onClick: () -> Unit) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.collections,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TargetsSection(
    targets: List<FeaturedCollectionTarget>,
    onOpenCollection: (Collection) -> Unit
) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = Modifier.padding(horizontal = 12.dp).fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = strings.targets,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            targets.forEachIndexed { index, target ->
                if (index > 0) Spacer(Modifier.height(12.dp))
                val complete = target.stats?.complete ?: 0
                val total = target.stats?.total ?: target.collection.totalItemCount ?: 0
                val fraction = if (total > 0) (complete.toFloat() / total).coerceIn(0f, 1f) else 0f
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenCollection(target.collection) }
                        .padding(vertical = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = target.collection.bestTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "$complete / $total",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                }
            }
        }
    }
}

@Composable
private fun ShelfSummary(
    counts: Map<ShelfType, Int>,
    onOpenShelf: (ShelfType) -> Unit
) {
    val total = ShelfType.entries.sumOf { counts[it] ?: 0 }
    Surface(
        modifier = Modifier.padding(horizontal = 12.dp).fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(
                text = LocalAppStrings.current.shelfOverview,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 8.dp, bottom = 10.dp)
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = LocalAppStrings.current.totalMarks,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = LocalAppStrings.current.shelfSynced,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                        )
                    }
                    Text(
                        text = total.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            val rows = listOf(
                listOf(ShelfType.WISHLIST, ShelfType.PROGRESS),
                listOf(ShelfType.COMPLETE, ShelfType.DROPPED)
            )
            rows.forEachIndexed { index, row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { type ->
                        StatTile(
                            type = type,
                            count = counts[type] ?: 0,
                            onClick = { onOpenShelf(type) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(if (index == 0) 10.dp else 8.dp))
            }
        }
    }
}

@Composable
private fun StatTile(
    type: ShelfType,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = LocalAppStrings.current.shelfLabel(type, null),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RecentSection(
    items: List<ItemBrief>,
    onOpenItem: (ItemBrief) -> Unit
) {
    Surface(
        modifier = Modifier.padding(horizontal = 12.dp).fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Text(
                text = LocalAppStrings.current.recentComplete,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 10.dp)
            )
            if (items.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                    EmptyBox(LocalAppStrings.current.noCompleteItems)
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items) { item ->
                        RecentCover(item = item, onClick = { onOpenItem(item) })
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentCover(item: ItemBrief, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(96.dp).clickable(onClick = onClick)
    ) {
        CoverImage(url = item.coverImageUrl, modifier = Modifier.width(96.dp).height(136.dp))
        Spacer(Modifier.height(6.dp))
        Text(
            text = item.bestTitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
