package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.browser.ChromeStudyLauncher
import com.example.data.BrowserMode
import com.example.data.StudyModule
import com.example.data.StudyRepository
import com.example.ui.StudyViewModel
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassBottomDock
import com.example.ui.components.LiquidNavItem
import com.example.ui.screens.AdminConsoleScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.InAppWebScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedLibraryScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.MidnightDepth
import com.example.ui.theme.StudyGlassTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            StudyGlassTheme {
                StudyGlassAppRoot()
            }
        }
    }
}

private const val TAB_HUB = "hub"
private const val TAB_SAVED = "saved"
private const val TAB_ADMIN = "admin"
private const val TAB_PROFILE = "profile"

@Composable
private fun StudyGlassAppRoot() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedStudyShell(
                currentUserId = user.uid,
                displayName = user.displayName ?: "Learner",
                email = user.email ?: "",
                photoUrl = user.photoUrl?.toString(),
            )
        }
    }
}

@Composable
private fun AuthenticatedStudyShell(
    currentUserId: String,
    displayName: String,
    email: String,
    photoUrl: String?,
) {
    val context = LocalContext.current
    val studyViewModel: StudyViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                StudyViewModel(
                    repository = StudyRepository(db),
                    currentUserId = currentUserId,
                    currentUserEmail = email,
                )
            }
        },
    )

    val accessTier by studyViewModel.accessTier.collectAsStateWithLifecycle()
    val publishedModulesState by studyViewModel.publishedModulesState.collectAsStateWithLifecycle()
    val adminModulesState by studyViewModel.adminModulesState.collectAsStateWithLifecycle()
    val adminRolesState by studyViewModel.adminRolesState.collectAsStateWithLifecycle()
    val appConfig by studyViewModel.appConfig.collectAsStateWithLifecycle()
    val userProfile by studyViewModel.userProfile.collectAsStateWithLifecycle()
    val bookmarks by studyViewModel.bookmarks.collectAsStateWithLifecycle()
    val busyAction by studyViewModel.busyAction.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by rememberSaveable(currentUserId) { mutableStateOf(TAB_HUB) }
    var activeWebPage by remember { mutableStateOf<Pair<String, String>?>(null) }

    DisposableEffect(context) {
        ChromeStudyLauncher.bindChromeService(context)
        onDispose { ChromeStudyLauncher.unbindChromeService(context) }
    }

    LaunchedEffect(publishedModulesState) {
        val urls = (publishedModulesState as? com.example.ui.UiState.Success)
            ?.data
            ?.map { it.url }
            .orEmpty()
        if (urls.isNotEmpty()) {
            ChromeStudyLauncher.prefetchStudyUrls(urls)
        }
    }

    LaunchedEffect(studyViewModel) {
        studyViewModel.statusMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // If privileges are revoked live while on Admin tab, bounce back to Hub cleanly
    LaunchedEffect(accessTier) {
        if (!accessTier.canManageModules && selectedTab == TAB_ADMIN) {
            selectedTab = TAB_HUB
        }
    }

    if (selectedTab != TAB_HUB && activeWebPage == null) {
        BackHandler { selectedTab = TAB_HUB }
    }

    val launchStudyModule: (StudyModule) -> Unit = { module ->
        studyViewModel.recordModuleLaunch(module.id)
        val userPref = userProfile?.resolvedBrowserMode ?: BrowserMode.CHROME_TAB
        val useInAppWeb = module.resolvedBrowserMode == BrowserMode.IN_APP_WEB ||
            userPref == BrowserMode.IN_APP_WEB

        if (useInAppWeb) {
            activeWebPage = module.title to module.url
        } else {
            val launched = ChromeStudyLauncher.openInOriginalChrome(context, module.url)
            if (!launched) {
                activeWebPage = module.title to module.url
            }
        }
    }

    val launchPortalUrl: (String) -> Unit = { url ->
        val userPref = userProfile?.resolvedBrowserMode ?: BrowserMode.CHROME_TAB
        if (userPref == BrowserMode.IN_APP_WEB) {
            activeWebPage = appConfig.appTitle to url
        } else {
            val launched = ChromeStudyLauncher.openInOriginalChrome(context, url)
            if (!launched) {
                activeWebPage = appConfig.appTitle to url
            }
        }
    }

    // Full-screen In-App WebView modal when explicitly chosen
    val webTarget = activeWebPage
    if (webTarget != null) {
        InAppWebScreen(
            title = webTarget.first,
            initialUrl = webTarget.second,
            onClose = { activeWebPage = null },
        )
        return
    }

    val navItems = remember(accessTier) {
        buildList {
            add(LiquidNavItem(TAB_HUB, "Modules", Icons.Rounded.AutoStories, "nav_tab_hub"))
            add(LiquidNavItem(TAB_SAVED, "Saved", Icons.Rounded.Bookmarks, "nav_tab_saved"))
            if (accessTier.canManageModules) {
                add(LiquidNavItem(TAB_ADMIN, "Admin", Icons.Rounded.AdminPanelSettings, "nav_tab_admin"))
            }
            add(LiquidNavItem(TAB_PROFILE, "Profile", Icons.Rounded.Person, "nav_tab_profile"))
        }
    }

    LiquidGlassBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 720.dp

            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = if (useRail) 16.dp else 92.dp),
                    )
                },
            ) { _ ->
                val screenContentPadding = PaddingValues(
                    top = 16.dp,
                    bottom = if (useRail) 28.dp else 112.dp,
                )

                Row(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MidnightDepth.copy(alpha = 0.85f),
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            navItems.forEach { item ->
                                NavigationRailItem(
                                    selected = selectedTab == item.id,
                                    onClick = { selectedTab = item.id },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label) },
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (selectedTab) {
                            TAB_HUB -> StudyHubScreen(
                                modulesState = publishedModulesState,
                                appConfig = appConfig,
                                accessTier = accessTier,
                                userProfile = userProfile,
                                bookmarks = bookmarks,
                                busyAction = busyAction,
                                onLaunchModule = launchStudyModule,
                                onLaunchPortalUrl = launchPortalUrl,
                                onToggleBookmark = studyViewModel::toggleBookmark,
                                onToggleCompleted = studyViewModel::toggleCompleted,
                                onSeedStarterModules = studyViewModel::seedStarterModules,
                                onOpenAdminTab = {
                                    if (accessTier.canManageModules) selectedTab = TAB_ADMIN
                                },
                                contentPadding = screenContentPadding,
                            )

                            TAB_SAVED -> SavedLibraryScreen(
                                modulesState = publishedModulesState,
                                bookmarks = bookmarks,
                                userProfile = userProfile,
                                onLaunchModule = launchStudyModule,
                                onToggleBookmark = studyViewModel::toggleBookmark,
                                onToggleCompleted = studyViewModel::toggleCompleted,
                                contentPadding = screenContentPadding,
                            )

                            TAB_ADMIN -> if (accessTier.canManageModules) {
                                AdminConsoleScreen(
                                    accessTier = accessTier,
                                    adminModulesState = adminModulesState,
                                    adminRolesState = adminRolesState,
                                    appConfig = appConfig,
                                    busyAction = busyAction,
                                    onSaveModule = studyViewModel::saveStudyModule,
                                    onTogglePublished = studyViewModel::toggleModulePublished,
                                    onToggleFeatured = studyViewModel::toggleModuleFeatured,
                                    onDeleteModule = studyViewModel::deleteStudyModule,
                                    onSeedStarterModules = studyViewModel::seedStarterModules,
                                    onLaunchModule = launchStudyModule,
                                    onSaveAppConfig = { input -> studyViewModel.saveAppConfig(input) },
                                    onUpsertAdminEmail = studyViewModel::upsertAdminEmail,
                                    onRemoveAdminEmail = studyViewModel::removeAdminEmail,
                                    contentPadding = screenContentPadding,
                                )
                            }

                            TAB_PROFILE -> ProfileScreen(
                                displayName = displayName,
                                email = email,
                                photoUrl = photoUrl,
                                accessTier = accessTier,
                                userProfile = userProfile,
                                onSelectBrowserMode = studyViewModel::updatePreferredBrowser,
                                onOpenAdminTab = {
                                    if (accessTier.canManageModules) selectedTab = TAB_ADMIN
                                },
                                onSignedOut = { selectedTab = TAB_HUB },
                                contentPadding = screenContentPadding,
                            )
                        }

                        if (!useRail) {
                            LiquidGlassBottomDock(
                                items = navItems,
                                selectedId = selectedTab,
                                onSelect = { selectedTab = it },
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }
                    }
                }
            }
        }
    }
}
