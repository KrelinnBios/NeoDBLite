package com.krelinnbios.neodblite

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.krelinnbios.neodblite.data.model.ItemBrief
import com.krelinnbios.neodblite.data.model.ShelfType
import com.krelinnbios.neodblite.global.OAuthBus
import com.krelinnbios.neodblite.ui.component.AppUpdateDialog
import com.krelinnbios.neodblite.ui.component.AppToastHost
import com.krelinnbios.neodblite.ui.component.LoadingBox
import com.krelinnbios.neodblite.ui.component.SupportProjectDialog
import com.krelinnbios.neodblite.ui.i18n.AppLanguage
import com.krelinnbios.neodblite.ui.i18n.AppLanguagePreference
import com.krelinnbios.neodblite.ui.i18n.AppStrings
import com.krelinnbios.neodblite.ui.i18n.LocalAppStrings
import com.krelinnbios.neodblite.ui.i18n.appStringsFor
import com.krelinnbios.neodblite.ui.page.CollectionDetailPage
import com.krelinnbios.neodblite.ui.page.CollectionsPage
import com.krelinnbios.neodblite.ui.page.DiscoverPage
import com.krelinnbios.neodblite.ui.page.FeaturedCollectionsPage
import com.krelinnbios.neodblite.ui.page.ItemDetailPage
import com.krelinnbios.neodblite.ui.page.LoginPage
import com.krelinnbios.neodblite.ui.page.OriginalPodcastsPage
import com.krelinnbios.neodblite.ui.page.ProfilePage
import com.krelinnbios.neodblite.ui.page.SearchPage
import com.krelinnbios.neodblite.ui.page.ShelfPage
import com.krelinnbios.neodblite.ui.theme.AppThemePreference
import com.krelinnbios.neodblite.ui.theme.AppThemeSettings
import com.krelinnbios.neodblite.ui.theme.NeoDBLiteTheme
import com.krelinnbios.neodblite.ui.vm.AuthState
import com.krelinnbios.neodblite.ui.vm.AuthViewModel
import com.krelinnbios.neodblite.ui.vm.CollectionDetailViewModel
import com.krelinnbios.neodblite.ui.vm.CollectionsViewModel
import com.krelinnbios.neodblite.ui.vm.DetailViewModel
import com.krelinnbios.neodblite.ui.vm.DiscoverViewModel
import com.krelinnbios.neodblite.ui.vm.FeaturedCollectionsViewModel
import com.krelinnbios.neodblite.ui.vm.OriginalPodcastsViewModel
import com.krelinnbios.neodblite.ui.vm.ProfileViewModel
import com.krelinnbios.neodblite.ui.vm.SearchViewModel
import com.krelinnbios.neodblite.ui.vm.ShelfViewModel
import com.krelinnbios.neodblite.util.AppUpdateCheckResult
import com.krelinnbios.neodblite.util.AppUpdateInfo
import com.krelinnbios.neodblite.util.AppUpdateManager
import java.net.URLDecoder
import java.net.URLEncoder

private const val STARTUP_SUPPORT_PREFS = "startup_support"
private const val STARTUP_SUPPORT_DISMISSED_VERSION = "dismissed_version"

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleOAuthRedirect(intent)
        setContent {
            val context = LocalContext.current
            var appTheme by androidx.compose.runtime.remember {
                androidx.compose.runtime.mutableStateOf(AppThemePreference.load(context))
            }
            var appLanguage by androidx.compose.runtime.remember {
                androidx.compose.runtime.mutableStateOf(AppLanguagePreference.load(context))
            }
            NeoDBLiteTheme(appTheme = appTheme) {
                CompositionLocalProvider(LocalAppStrings provides appStringsFor(appLanguage)) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            NeoDBLiteApp(
                                currentTheme = appTheme,
                                onThemeChange = { theme ->
                                    appTheme = theme
                                    AppThemePreference.save(context, theme)
                                },
                                currentLanguage = appLanguage,
                                onLanguageChange = { language ->
                                    appLanguage = language
                                    AppLanguagePreference.save(context, language)
                                }
                            )
                            AppToastHost(modifier = Modifier.padding(bottom = 50.dp))
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleOAuthRedirect(intent)
    }

    /** 解析 neodblite://oauth/callback?code=... 中的授权 code。 */
    private fun handleOAuthRedirect(intent: Intent?) {
        val data: Uri = intent?.data ?: return
        if (data.scheme != "neodblite") return
        val code = data.getQueryParameter("code") ?: return
        OAuthBus.pendingCode.value = code
    }
}

private data class BottomDestination(
    val route: String,
    val icon: ImageVector
)

private val bottomDestinations = listOf(
    BottomDestination("discover", Icons.Filled.Home),
    BottomDestination("shelf", Icons.AutoMirrored.Filled.List),
    BottomDestination("profile", Icons.Filled.Person)
)

@Composable
private fun NeoDBLiteApp(
    currentTheme: AppThemeSettings,
    onThemeChange: (AppThemeSettings) -> Unit,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit
) {
    val authVM: AuthViewModel = viewModel()
    val authState by authVM.authState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val startupSupportPrefs = remember(context) {
        context.getSharedPreferences(STARTUP_SUPPORT_PREFS, Context.MODE_PRIVATE)
    }
    // 每个应用版本首次启动时展示；关闭后按版本记录，不受账号或登录状态影响。
    var showStartupSupport by remember(startupSupportPrefs) {
        mutableStateOf(
            startupSupportPrefs.getString(STARTUP_SUPPORT_DISMISSED_VERSION, null) != BuildConfig.VERSION_NAME
        )
    }

    // 消费 OAuth 回调 code。
    val pendingCode by OAuthBus.pendingCode.collectAsStateWithLifecycle()
    LaunchedEffect(pendingCode) {
        pendingCode?.let {
            authVM.handleAuthCode(it)
            OAuthBus.pendingCode.value = null
        }
    }

    when (val state = authState) {
        is AuthState.Loading -> LoadingBox()
        is AuthState.LoggedOut -> LoginPage(authVM)
        is AuthState.LoggedIn -> MainScaffold(
            authVM = authVM,
            userName = state.user,
            currentTheme = currentTheme,
            onThemeChange = onThemeChange,
            currentLanguage = currentLanguage,
            onLanguageChange = onLanguageChange,
            showStartupSupport = showStartupSupport
        )
    }

    if (showStartupSupport) {
        SupportProjectDialog(onDismiss = {
            startupSupportPrefs.edit()
                .putString(STARTUP_SUPPORT_DISMISSED_VERSION, BuildConfig.VERSION_NAME)
                .apply()
            showStartupSupport = false
        })
    }
}

@Composable
private fun MainScaffold(
    authVM: AuthViewModel,
    userName: com.krelinnbios.neodblite.data.model.NeoUser,
    currentTheme: AppThemeSettings,
    onThemeChange: (AppThemeSettings) -> Unit,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    showStartupSupport: Boolean
) {
    val navController = rememberNavController()
    val discoverVM: DiscoverViewModel = viewModel()
    val searchVM: SearchViewModel = viewModel()
    val shelfVM: ShelfViewModel = viewModel()
    val profileVM: ProfileViewModel = viewModel()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomDestinations.map { it.route }

    // 语言切换后重新拉取主要页面数据，服务端会按新的 Accept-Language 返回本地化标题。
    var refreshedLanguage by remember { mutableStateOf(currentLanguage) }
    LaunchedEffect(currentLanguage) {
        if (refreshedLanguage != currentLanguage) {
            refreshedLanguage = currentLanguage
            discoverVM.refresh(clearCache = true)
            shelfVM.refresh()
            profileVM.refresh()
        }
    }

    var updateInfo by remember { mutableStateOf<AppUpdateInfo?>(null) }
    // 用 remember 而非 rememberSaveable:进程被杀后从最近任务恢复时应重新检查,
    // 否则恢复的 true 会让这次冷启动跳过检查;频率控制交给 checkForUpdateAuto 的节流。
    var hasCheckedAppUpdate by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val isAutoUpdateEnabled = remember { AppUpdateManager.isAutoUpdateEnabled(context) }
    LaunchedEffect(isAutoUpdateEnabled) {
        if (isAutoUpdateEnabled && !hasCheckedAppUpdate) {
            hasCheckedAppUpdate = true
            when (val result = AppUpdateManager.checkForUpdateAuto(context)) {
                is AppUpdateCheckResult.UpdateAvailable -> updateInfo = result.info
                else -> Unit
            }
        }
    }

    val openItem: (ItemBrief) -> Unit = { item ->
        val path = item.fetchPath
        if (!path.isNullOrBlank()) {
            val encoded = URLEncoder.encode(path, "utf-8")
            navController.navigate("detail?path=$encoded")
        }
    }

    // 从我的主页的统计卡片跳到书架，并选中对应状态。
    val openShelf: (ShelfType) -> Unit = { type ->
        shelfVM.selectShelf(type)
        if (currentRoute != "shelf") {
            navController.navigate("shelf") {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    modifier = Modifier.height(52.dp),
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    bottomDestinations.forEach { dest ->
                        NavigationBarItem(
                            selected = currentRoute == dest.route,
                            onClick = {
                                if (currentRoute != dest.route) {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(dest.icon, contentDescription = dest.route) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "discover",
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            composable("discover") {
                DiscoverPage(
                    discoverVM = discoverVM,
                    // 打开的是新的搜索界面，先清掉上次残留的关键词和结果；从详情返回不经过这里。
                    onOpenSearch = { searchVM.resetForNewScreen(); navController.navigate("search") },
                    onOpenItem = openItem,
                    onOpenFeaturedCollections = { navController.navigate("featuredCollections") },
                    onOpenOriginalPodcasts = { navController.navigate("originalPodcasts") }
                )
            }
            composable("featuredCollections") {
                val featuredVM: FeaturedCollectionsViewModel = viewModel()
                FeaturedCollectionsPage(
                    listVM = featuredVM,
                    onBack = { navController.popBackStack() },
                    onOpenCollection = { c ->
                        c.uuid?.let { navController.navigate("collectionDetail?uuid=$it") }
                    },
                    onOpenMyCollections = { navController.navigate("collections") }
                )
            }
            composable("originalPodcasts") {
                val podcastsVM: OriginalPodcastsViewModel = viewModel()
                OriginalPodcastsPage(
                    listVM = podcastsVM,
                    onBack = { navController.popBackStack() },
                    onOpenItem = openItem
                )
            }
            composable("search") {
                SearchPage(
                    searchVM = searchVM,
                    onOpenItem = openItem
                )
            }
            composable("shelf") {
                ShelfPage(shelfVM, onOpenItem = openItem)
            }
            composable("profile") {
                ProfilePage(
                    user = userName,
                    host = authVM.currentHost,
                    profileVM = profileVM,
                    onOpenItem = openItem,
                    onOpenShelf = openShelf,
                    onOpenCollections = { navController.navigate("collections") },
                    onOpenCollection = { c ->
                        c.uuid?.let { navController.navigate("collectionDetail?uuid=$it") }
                    },
                    currentTheme = currentTheme,
                    onThemeChange = onThemeChange,
                    currentLanguage = currentLanguage,
                    onLanguageChange = onLanguageChange,
                    onLogout = { authVM.logout() }
                )
            }
            composable("collections") {
                val collectionsVM: CollectionsViewModel = viewModel()
                CollectionsPage(
                    collectionsVM = collectionsVM,
                    userHandle = userName.username
                        ?.trim()
                        ?.removePrefix("@")
                        ?.substringBefore('@')
                        ?.takeIf { it.isNotBlank() }
                        ?: userName.externalAcct
                            ?.trim()
                            ?.removePrefix("@")
                            ?.substringBefore('@')
                            ?.takeIf { it.isNotBlank() }
                            .orEmpty(),
                    onBack = { navController.popBackStack() },
                    onOpenCollection = { c ->
                        c.uuid?.let { navController.navigate("collectionDetail?uuid=$it") }
                    }
                )
            }
            composable(
                route = "collectionDetail?uuid={uuid}",
                arguments = listOf(navArgument("uuid") { type = NavType.StringType; defaultValue = "" })
            ) { entry ->
                val uuid = entry.arguments?.getString("uuid").orEmpty()
                val collectionDetailVM: CollectionDetailViewModel = viewModel()
                CollectionDetailPage(
                    uuid = uuid,
                    detailVM = collectionDetailVM,
                    onBack = { navController.popBackStack() },
                    onOpenItem = openItem
                )
            }
            composable(
                route = "detail?path={path}",
                arguments = listOf(navArgument("path") { type = NavType.StringType; defaultValue = "" })
            ) { entry ->
                val encoded = entry.arguments?.getString("path").orEmpty()
                val path = if (encoded.isBlank()) "" else URLDecoder.decode(encoded, "utf-8")
                val detailVM: DetailViewModel = viewModel()
                ItemDetailPage(
                    path = path,
                    detailVM = detailVM,
                    onBack = { navController.popBackStack() },
                    onSearchTag = { tag ->
                        searchVM.searchFor(tag)
                        navController.navigate("search") {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }

    if (!showStartupSupport) {
        updateInfo?.let { info ->
            AppUpdateDialog(info = info, onDismiss = { updateInfo = null })
        }
    }
}
