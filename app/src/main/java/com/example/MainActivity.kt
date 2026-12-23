package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CandlestickChart
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.auth.signOut
import com.example.data.firebase.TradeJournalRepository
import com.example.data.firebase.WatchlistRepository
import com.example.data.offline.LocalGuestStore
import com.example.data.offline.NetworkMonitor
import com.example.data.offline.OfflineCacheStore
import com.example.data.settings.AppSettingsRepository
import com.example.data.settings.LearningProgressRepository
import com.example.domain.AcademyPracticeTarget
import com.example.domain.TechnicalIndicators
import com.example.domain.TradingAcademyCatalog
import com.example.security.BiometricHelper
import com.example.ui.PipLuxeViewModel
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AppLockScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChartTerminalScreen
import com.example.ui.screens.ExchangeRateScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LotCalculatorScreen
import com.example.ui.screens.MarketsScreen
import com.example.ui.screens.PinScreenMode
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.TradeFormSheet
import com.example.ui.screens.TradingJournalScreen
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.IsDarkGlassTheme
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonBlueContainer
import com.example.ui.theme.NeonElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRose
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnNeonDark
import com.example.ui.theme.PipLuxeTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private const val ROUTE_CALCULATOR = "calculator"
private const val ROUTE_RATES = "rates"
private const val ROUTE_MARKETS = "markets"
private const val ROUTE_TOOLS = "tools"
private const val ROUTE_AI = "ai"
private const val ROUTE_JOURNAL = "journal"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_CHART = "chart"
private const val ROUTE_ABOUT = "about"
private const val ROUTE_LEARN = "learn"

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val accentProvider: () -> Color
)

private val primaryDestinations = listOf(
    NavDestination(
        route = ROUTE_CALCULATOR,
        label = "Lots",
        selectedIcon = Icons.Filled.Calculate,
        unselectedIcon = Icons.Outlined.Calculate,
        testTag = "nav_calculator",
        accentProvider = { NeonElectricBlue }
    ),
    NavDestination(
        route = ROUTE_RATES,
        label = "Rates",
        selectedIcon = Icons.Filled.CurrencyExchange,
        unselectedIcon = Icons.Outlined.CurrencyExchange,
        testTag = "nav_rates",
        accentProvider = { NeonEmerald }
    ),
    NavDestination(
        route = ROUTE_MARKETS,
        label = "Markets",
        selectedIcon = Icons.Filled.CandlestickChart,
        unselectedIcon = Icons.Outlined.CandlestickChart,
        testTag = "nav_markets",
        accentProvider = { NeonAmber }
    ),
    NavDestination(
        route = ROUTE_TOOLS,
        label = "Tools",
        selectedIcon = Icons.Filled.Build,
        unselectedIcon = Icons.Outlined.Build,
        testTag = "nav_tools",
        accentProvider = { NeonRose }
    ),
    NavDestination(
        route = ROUTE_AI,
        label = "AI",
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_ai",
        accentProvider = { NeonPurple }
    )
)

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure App Check with launch intent before any UI, ViewModel, or Firebase call
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val settingsRepo = remember(context) { AppSettingsRepository(context.applicationContext) }
            val appSettings by settingsRepo.settings.collectAsStateWithLifecycle()

            PipLuxeTheme(themeMode = appSettings.themeMode) {
                AppContent(
                    activity = this,
                    settingsRepository = settingsRepo
                )
            }
        }
    }
}

@Composable
private fun AppContent(
    activity: FragmentActivity,
    settingsRepository: AppSettingsRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val appSettings by settingsRepository.settings.collectAsStateWithLifecycle()
    val biometricAvailable = remember(context) { BiometricHelper.isDeviceUnlockAvailable(context) }

    val auth = remember {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        if (FirebaseApp.getApps(context).isNotEmpty()) Firebase.auth else null
    }
    var currentUser by remember { mutableStateOf(auth?.currentUser) }
    var showOptionalAuth by remember { mutableStateOf(false) }
    var isLocked by remember { mutableStateOf(appSettings.appLockEnabled) }
    var wasBackgrounded by remember { mutableStateOf(false) }

    DisposableEffect(auth) {
        if (auth == null) return@DisposableEffect onDispose {}
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    DisposableEffect(lifecycleOwner, appSettings.appLockEnabled, appSettings.lockOnResume) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    wasBackgrounded = true
                }
                Lifecycle.Event.ON_START -> {
                    if (wasBackgrounded && appSettings.appLockEnabled && appSettings.lockOnResume) {
                        isLocked = true
                    }
                    wasBackgrounded = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (isLocked && appSettings.appLockEnabled) {
        AppLockScreen(
            mode = PinScreenMode.UNLOCK,
            hasPinSet = appSettings.hasPinSet,
            biometricEnabled = appSettings.biometricEnabled,
            biometricAvailable = biometricAvailable,
            securityQuestion = appSettings.securityQuestion,
            hasSecurityQuestion = appSettings.hasSecurityQuestion,
            onVerifyPin = { pin -> settingsRepository.verifyPin(pin) },
            onVerifySecurityAnswer = { ans -> settingsRepository.verifySecurityAnswer(ans) },
            onTriggerBiometric = { onSuccess, onError ->
                BiometricHelper.promptUnlock(
                    activity = activity,
                    title = "Unlock PipLuxe",
                    subtitle = "Use fingerprint, face, or your device screen lock",
                    onSuccess = onSuccess,
                    onError = onError
                )
            },
            onPinCreated = { newPin -> settingsRepository.savePinAndEnable(newPin) },
            onUnlocked = { isLocked = false },
            onForgotPinSignOut = {
                settingsRepository.clearAllLocks()
                isLocked = false
                if (currentUser != null) {
                    try {
                        val cm = CredentialManager.create(context)
                        signOut(credentialManager = cm, scope = scope)
                    } catch (_: Exception) {
                        auth?.signOut()
                    }
                }
            }
        )
    } else if (showOptionalAuth) {
        AuthScreen(
            onAuthSuccess = {
                showOptionalAuth = false
                currentUser = auth?.currentUser
            },
            onDismiss = { showOptionalAuth = false }
        )
    } else {
        val isSignedIn = currentUser != null
        val uid = currentUser?.uid ?: "guest"
        val email = currentUser?.email
        key(uid) {
            PipLuxeMainScaffold(
                activity = activity,
                currentUserId = uid,
                userEmail = email,
                isSignedIn = isSignedIn,
                biometricAvailable = biometricAvailable,
                settingsRepository = settingsRepository,
                onRequestSignIn = { showOptionalAuth = true },
                onLockNow = { isLocked = true }
            )
        }
    }
}

@Composable
private fun PipLuxeMainScaffold(
    activity: FragmentActivity,
    currentUserId: String,
    userEmail: String?,
    isSignedIn: Boolean,
    biometricAvailable: Boolean,
    settingsRepository: AppSettingsRepository,
    onRequestSignIn: () -> Unit,
    onLockNow: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        try {
            CredentialManager.create(context)
        } catch (_: Exception) {
            null
        }
    }

    val networkMonitor = remember(context) { NetworkMonitor(context.applicationContext) }
    DisposableEffect(networkMonitor) {
        networkMonitor.start()
        onDispose { networkMonitor.stop() }
    }
    val offlineCacheStore = remember(context) { OfflineCacheStore(context.applicationContext) }
    val localGuestStore = remember(context) { LocalGuestStore(context.applicationContext) }

    val vm: PipLuxeViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                PipLuxeViewModel(
                    journalRepository = TradeJournalRepository(context.applicationContext),
                    watchlistRepository = WatchlistRepository(context.applicationContext),
                    settingsRepository = settingsRepository,
                    learningProgressRepository = LearningProgressRepository(context.applicationContext, currentUserId),
                    networkMonitor = networkMonitor,
                    offlineCacheStore = offlineCacheStore,
                    localGuestStore = localGuestStore,
                    isSignedIn = isSignedIn
                )
            }
        }
    )

    val appSettings by vm.settings.collectAsStateWithLifecycle()
    val learningProgress by vm.learningProgress.collectAsStateWithLifecycle()
    val syncStatus by vm.syncStatus.collectAsStateWithLifecycle()
    val lotState by vm.lotState.collectAsStateWithLifecycle()
    val rateState by vm.converterState.collectAsStateWithLifecycle()
    val marketsState by vm.marketsState.collectAsStateWithLifecycle()
    val chartState by vm.chartState.collectAsStateWithLifecycle()
    val watchlistItems by vm.watchlistItems.collectAsStateWithLifecycle()
    val aiState by vm.aiState.collectAsStateWithLifecycle()
    val tradesState by vm.tradesState.collectAsStateWithLifecycle()
    val summary by vm.journalSummary.collectAsStateWithLifecycle()
    val isSaving by vm.journalSaving.collectAsStateWithLifecycle()
    val journalMessage by vm.journalMessage.collectAsStateWithLifecycle()
    val prefill by vm.prefillForJournal.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_CALCULATOR

    val snackbarHostState = remember { SnackbarHostState() }
    var showProfileMenu by remember { mutableStateOf(false) }
    var showQuickAddSheet by remember { mutableStateOf(false) }
    var showPinSetup by remember { mutableStateOf(false) }

    LaunchedEffect(journalMessage) {
        journalMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearJournalMessage()
        }
    }

    val performSignOut: () -> Unit = {
        val cm = credentialManager
        if (cm != null) {
            signOut(credentialManager = cm, scope = scope)
        } else {
            Firebase.auth.signOut()
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val isFullScreenRoute = currentRoute == ROUTE_CHART ||
        currentRoute == ROUTE_SETTINGS ||
        currentRoute == ROUTE_ABOUT ||
        currentRoute == ROUTE_LEARN

    val screenTitle = when (currentRoute) {
        ROUTE_RATES -> "Rates"
        ROUTE_MARKETS -> "Markets"
        ROUTE_TOOLS -> "Tools"
        ROUTE_AI -> "AI"
        ROUTE_JOURNAL -> "Journal"
        ROUTE_SETTINGS -> "Settings"
        ROUTE_ABOUT -> "About"
        ROUTE_LEARN -> "Learn"
        ROUTE_CHART -> chartState.instrument?.displayCode ?: "Chart"
        else -> "Lots"
    }

    if (showPinSetup) {
        AppLockScreen(
            mode = PinScreenMode.SET_NEW_PIN,
            onPinCreated = { pin ->
                vm.savePinAndEnable(pin)
                showPinSetup = false
                Toast.makeText(context, "App Lock PIN saved.", Toast.LENGTH_SHORT).show()
            },
            onCancel = { showPinSetup = false }
        )
        return
    }

    LiquidGlassBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        containerColor = ObsidianVoid.copy(alpha = 0.85f),
                        contentColor = TextPrimary,
                        modifier = Modifier
                            .fillMaxHeight()
                            .border(width = 0.8.dp, color = GlassBorderSubtle)
                    ) {
                        Spacer(modifier = Modifier.size(16.dp))
                        primaryDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val tabColor = dest.accentProvider()
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelMedium) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = tabColor,
                                    selectedTextColor = tabColor,
                                    indicatorColor = tabColor.copy(alpha = 0.16f),
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = {
                            SnackbarHost(
                                hostState = snackbarHostState,
                                modifier = Modifier
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                                    .padding(bottom = if (!useRail && !isFullScreenRoute) 88.dp else 8.dp)
                            ) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = GlassSurfaceElevated,
                                    contentColor = TextPrimary,
                                    actionColor = NeonElectricBlue,
                                    shape = RoundedCornerShape(16.dp)
                                )
                            }
                        },
                        topBar = {
                            if (!isFullScreenRoute) {
                                Column(modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_pipluxe_fg_1798026060279),
                                                contentDescription = "PipLuxe",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .border(1.dp, NeonElectricBlue.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = screenTitle,
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = {
                                                    navController.navigate(ROUTE_LEARN) {
                                                        launchSingleTop = true
                                                    }
                                                },
                                                modifier = Modifier.testTag("nav_learn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.School,
                                                    contentDescription = "Learn to Trade",
                                                    tint = NeonEmerald
                                                )
                                            }
                                            IconButton(
                                                onClick = { navigateToTab(ROUTE_JOURNAL) },
                                                modifier = Modifier.testTag("nav_journal")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                                    contentDescription = "Trading Journal",
                                                    tint = if (currentRoute == ROUTE_JOURNAL) NeonElectricBlue else TextSecondary
                                                )
                                            }
                                        IconButton(
                                            onClick = {
                                                navController.navigate(ROUTE_SETTINGS) {
                                                    launchSingleTop = true
                                                }
                                            },
                                            modifier = Modifier.testTag("nav_settings")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Settings,
                                                contentDescription = "Settings",
                                                tint = TextSecondary
                                            )
                                        }
                                        Box {
                                            IconButton(
                                                onClick = { showProfileMenu = true },
                                                modifier = Modifier.testTag("profile_menu_button")
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            Brush.linearGradient(
                                                                listOf(
                                                                    NeonElectricBlue.copy(alpha = 0.35f),
                                                                    NeonPurple.copy(alpha = 0.35f)
                                                                )
                                                            )
                                                        )
                                                        .border(1.dp, GlassBorderSubtle, CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    val initial = userEmail?.firstOrNull()?.uppercase() ?: "T"
                                                    Text(
                                                        text = initial,
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = TextPrimary
                                                    )
                                                }
                                            }
                                            DropdownMenu(
                                                expanded = showProfileMenu,
                                                onDismissRequest = { showProfileMenu = false },
                                                containerColor = GlassSurface
                                            ) {
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = if (isSignedIn) (userEmail ?: "Signed in") else "Guest Mode (Local)",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = TextSecondary
                                                        )
                                                    },
                                                    onClick = { showProfileMenu = false },
                                                    enabled = false
                                                )
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = "Learn to Trade",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = TextPrimary
                                                        )
                                                    },
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Outlined.School,
                                                            contentDescription = null,
                                                            tint = NeonEmerald
                                                        )
                                                    },
                                                    onClick = {
                                                        showProfileMenu = false
                                                        navController.navigate(ROUTE_LEARN) {
                                                            launchSingleTop = true
                                                        }
                                                    }
                                                )
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = "About & Contact",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = TextPrimary
                                                        )
                                                    },
                                                    leadingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Outlined.Info,
                                                            contentDescription = null,
                                                            tint = NeonElectricBlue
                                                        )
                                                    },
                                                    onClick = {
                                                        showProfileMenu = false
                                                        navController.navigate(ROUTE_ABOUT) {
                                                            launchSingleTop = true
                                                        }
                                                    }
                                                )
                                                if (appSettings.appLockEnabled) {
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                text = "Lock app now",
                                                                style = MaterialTheme.typography.labelLarge,
                                                                color = TextPrimary
                                                            )
                                                        },
                                                        leadingIcon = {
                                                            Icon(
                                                                imageVector = Icons.Outlined.Lock,
                                                                contentDescription = null,
                                                                tint = NeonElectricBlue
                                                            )
                                                        },
                                                        onClick = {
                                                            showProfileMenu = false
                                                            onLockNow()
                                                        }
                                                    )
                                                }
                                                if (isSignedIn) {
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                text = "Sign out",
                                                                style = MaterialTheme.typography.labelLarge,
                                                                color = NeonRose
                                                            )
                                                        },
                                                        leadingIcon = {
                                                            Icon(
                                                                imageVector = Icons.AutoMirrored.Outlined.Logout,
                                                                contentDescription = null,
                                                                tint = NeonRose
                                                            )
                                                        },
                                                        onClick = {
                                                            showProfileMenu = false
                                                            performSignOut()
                                                        }
                                                    )
                                                } else {
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                text = "Sign in for Cloud Backup",
                                                                style = MaterialTheme.typography.labelLarge,
                                                                color = NeonEmerald
                                                            )
                                                        },
                                                        leadingIcon = {
                                                            Icon(
                                                                imageVector = Icons.AutoMirrored.Outlined.Login,
                                                                contentDescription = null,
                                                                tint = NeonEmerald
                                                            )
                                                        },
                                                        onClick = {
                                                            showProfileMenu = false
                                                            onRequestSignIn()
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    }

                                    // Compact Offline / Pending Cloud Sync Banner
                                    if (!syncStatus.isOnline || syncStatus.hasPendingWrites || syncStatus.isSyncingNow) {
                                        val label = when {
                                            syncStatus.isSyncingNow -> "Syncing pending changes to cloud..."
                                            !syncStatus.isOnline && syncStatus.hasPendingWrites -> "Offline Mode · Changes queued for cloud upload"
                                            !syncStatus.isOnline && !isSignedIn -> "Offline Mode · All tools, Learn Academy & local journal ready"
                                            !syncStatus.isOnline -> "Offline Mode · Cached data & Learn Academy ready"
                                            else -> "Pending changes queued · Tap to sync now"
                                        }
                                        val accent = if (!syncStatus.isOnline) NeonAmber else NeonEmerald
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 2.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(accent.copy(alpha = 0.14f))
                                                .border(0.8.dp, accent.copy(alpha = 0.40f), RoundedCornerShape(12.dp))
                                                .clickable { vm.syncNow(showFeedback = true) }
                                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                                .testTag("offline_sync_banner"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (!syncStatus.isOnline) Icons.Outlined.CloudOff else Icons.Outlined.Sync,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars))
                            }
                        },
                        floatingActionButton = {
                            if (currentRoute == ROUTE_JOURNAL) {
                                FloatingActionButton(
                                    onClick = { showQuickAddSheet = true },
                                    containerColor = NeonElectricBlue,
                                    contentColor = OnNeonDark,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .windowInsetsPadding(WindowInsets.navigationBars)
                                        .padding(bottom = if (!useRail) 88.dp else 0.dp)
                                        .testTag("add_trade_fab")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "Log new trade"
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_CALCULATOR,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            composable(ROUTE_CALCULATOR) {
                                LotCalculatorScreen(
                                    state = lotState,
                                    rateState = rateState,
                                    onBalanceChange = vm::onBalanceChange,
                                    onRiskChange = vm::onRiskPercentChange,
                                    onStopLossChange = vm::onStopLossChange,
                                    onTakeProfitChange = vm::onTakeProfitChange,
                                    onApplyRiskRewardPreset = vm::applyRiskRewardPreset,
                                    onLeverageSelected = vm::onLeverageSelected,
                                    onPairSelected = vm::onPairSelected,
                                    onAccountCurrencySelected = vm::onAccountCurrencySelected,
                                    onRefreshRates = { vm.refreshRates(forceRefresh = true) },
                                    onLogToJournal = {
                                        vm.stageCurrentLotForJournal()
                                        navigateToTab(ROUTE_JOURNAL)
                                    }
                                )
                            }
                            composable(ROUTE_RATES) {
                                ExchangeRateScreen(
                                    state = rateState,
                                    onAmountChange = vm::onConvertAmountChange,
                                    onFromCurrencySelected = vm::onFromCurrencySelected,
                                    onToCurrencySelected = vm::onToCurrencySelected,
                                    onSwap = vm::swapCurrencies,
                                    onSelectCrossPair = vm::setConverterPair,
                                    onRefresh = { vm.refreshRates(forceRefresh = true) }
                                )
                            }
                            composable(ROUTE_MARKETS) {
                                MarketsScreen(
                                    state = marketsState,
                                    watchlist = watchlistItems,
                                    onToggleFavorite = vm::toggleWatchlistFavorite,
                                    onAddCustomSymbol = vm::addCustomWatchlistInstrument,
                                    onRefreshQuotes = { vm.refreshMarketQuotes(forceRefresh = true) },
                                    onOpenChart = { instrument ->
                                        vm.openChart(instrument)
                                        navController.navigate(ROUTE_CHART) {
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                            composable(ROUTE_TOOLS) {
                                ToolsScreen(
                                    defaultPair = lotState.selectedPair.label,
                                    defaultLots = lotState.result?.recommendedLots?.let {
                                        String.format(java.util.Locale.US, "%.2f", it.coerceAtLeast(0.01))
                                    } ?: "0.10",
                                    completedLessonsCount = learningProgress.completedLessonIds.size,
                                    totalLessonsCount = TradingAcademyCatalog.lessons.size,
                                    onOpenLearn = {
                                        navController.navigate(ROUTE_LEARN) {
                                            launchSingleTop = true
                                        }
                                    },
                                    onOpenJournal = { navigateToTab(ROUTE_JOURNAL) },
                                    onStageTicketToJournal = { pair, dir, lots, notes ->
                                        vm.stageTicketForJournal(pair, dir, lots, notes)
                                        navigateToTab(ROUTE_JOURNAL)
                                    }
                                )
                            }
                            composable(ROUTE_CHART) {
                                val isFav = chartState.instrument?.let { inst ->
                                    watchlistItems.any { it.symbol.equals(inst.symbol, ignoreCase = true) }
                                } ?: false
                                ChartTerminalScreen(
                                    state = chartState,
                                    isFavorite = isFav,
                                    onBack = { navController.popBackStack() },
                                    onSelectTimeframe = vm::selectChartTimeframe,
                                    onRefresh = vm::refreshChartCandles,
                                    onToggleFavorite = vm::toggleWatchlistFavorite,
                                    onAnalyzeWithAi = { inst, tf, candles ->
                                        vm.analyzeInstrumentWithAi(inst, tf, candles)
                                        navigateToTab(ROUTE_AI)
                                    },
                                    onDraftTradePlan = { inst, tf, candles ->
                                        val summaryCtx = if (candles.isNotEmpty()) {
                                            TechnicalIndicators.buildMarketSummaryForAi(inst, tf, candles)
                                        } else {
                                            "No live candles available for ${inst.symbol}; draft an educational risk plan using distances/percentages without inventing prices."
                                        }
                                        vm.requestAiTradePlan(
                                            symbolHint = inst.displayCode,
                                            marketContextOverride = summaryCtx
                                        )
                                        navigateToTab(ROUTE_AI)
                                    }
                                )
                            }
                            composable(ROUTE_AI) {
                                AiAssistantScreen(
                                    state = aiState,
                                    onSendMessage = vm::sendAiMessage,
                                    onRequestTradePlan = { hint -> vm.requestAiTradePlan(symbolHint = hint) },
                                    onApproveTradePlan = { plan ->
                                        vm.stageTradePlanForJournal(plan)
                                        navigateToTab(ROUTE_JOURNAL)
                                    },
                                    onDismissTradePlan = vm::dismissPendingTradePlan,
                                    onClearConversation = vm::clearAiConversation,
                                    modifier = if (!useRail) {
                                        Modifier
                                            .windowInsetsPadding(WindowInsets.navigationBars)
                                            .padding(bottom = 86.dp)
                                    } else {
                                        Modifier
                                    }
                                )
                            }
                            composable(ROUTE_JOURNAL) {
                                BackHandler { navigateToTab(ROUTE_CALCULATOR) }
                                TradingJournalScreen(
                                    tradesState = tradesState,
                                    summary = summary,
                                    isSaving = isSaving,
                                    pendingPrefill = prefill,
                                    onPrefillConsumed = { vm.consumeJournalPrefill() },
                                    onPersistScreenshot = vm::persistScreenshot,
                                    onAddTrade = vm::addTrade,
                                    onUpdateTrade = vm::updateTrade,
                                    onDeleteTrade = vm::deleteTrade,
                                    isSignedIn = isSignedIn,
                                    onRequestSignIn = onRequestSignIn
                                )
                            }
                            composable(ROUTE_SETTINGS) {
                                SettingsScreen(
                                    settings = appSettings,
                                    userEmail = userEmail,
                                    biometricAvailable = biometricAvailable,
                                    onBack = { navController.popBackStack() },
                                    onOpenAbout = {
                                        navController.navigate(ROUTE_ABOUT) {
                                            launchSingleTop = true
                                        }
                                    },
                                    onThemeModeChange = vm::setThemeMode,
                                    onToggleAppLock = vm::setAppLockEnabled,
                                    onToggleBiometric = { enable ->
                                        if (enable) {
                                            BiometricHelper.promptUnlock(
                                                activity = activity,
                                                title = "Enable Biometric Lock",
                                                subtitle = "Confirm with fingerprint, face, or device lock",
                                                onSuccess = {
                                                    vm.setBiometricEnabled(true)
                                                    Toast.makeText(context, "Biometric & screen lock enabled.", Toast.LENGTH_SHORT).show()
                                                },
                                                onError = { msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                }
                                            )
                                        } else {
                                            vm.setBiometricEnabled(false)
                                        }
                                    },
                                    onRequestSetPin = { showPinSetup = true },
                                    onRemovePin = vm::clearPin,
                                    onSaveSecurityQuestion = { q, a ->
                                        vm.saveSecurityQuestion(q, a)
                                        Toast.makeText(context, "Security question saved.", Toast.LENGTH_SHORT).show()
                                    },
                                    onRemoveSecurityQuestion = {
                                        vm.clearSecurityQuestion()
                                        Toast.makeText(context, "Security question removed.", Toast.LENGTH_SHORT).show()
                                    },
                                    onToggleLockOnResume = vm::setLockOnResume,
                                    onLockNow = onLockNow,
                                    onDefaultCurrencyChange = vm::setDefaultAccountCurrency,
                                    onDefaultLeverageChange = vm::setDefaultLeverage,
                                    onDefaultRiskChange = vm::setDefaultRiskPercent,
                                    syncIsOnline = syncStatus.isOnline,
                                    syncHasPendingWrites = syncStatus.hasPendingWrites,
                                    syncCacheSizeKb = syncStatus.cacheSizeKb,
                                    onSyncNow = { vm.syncNow(showFeedback = true) },
                                    onClearOfflineCache = vm::clearOfflineCache,
                                    isSignedIn = isSignedIn,
                                    onRequestSignIn = onRequestSignIn,
                                    onSignOut = performSignOut
                                )
                            }
                            composable(ROUTE_ABOUT) {
                                AboutScreen(onBack = { navController.popBackStack() })
                            }
                            composable(ROUTE_LEARN) {
                                LearnScreen(
                                    progress = learningProgress,
                                    isOnline = syncStatus.isOnline,
                                    onBack = { navController.popBackStack() },
                                    onMarkLessonComplete = vm::markLessonComplete,
                                    onRecordQuizScore = vm::recordQuizScore,
                                    onAskAiTutor = { prompt ->
                                        vm.sendAiMessage(prompt)
                                        navigateToTab(ROUTE_AI)
                                    },
                                    onOpenPracticeTarget = { target ->
                                        val dest = when (target) {
                                            AcademyPracticeTarget.LOT_CALCULATOR -> ROUTE_CALCULATOR
                                            AcademyPracticeTarget.RATES -> ROUTE_RATES
                                            AcademyPracticeTarget.MARKETS_NSE -> ROUTE_MARKETS
                                            AcademyPracticeTarget.TOOLS -> ROUTE_TOOLS
                                            AcademyPracticeTarget.JOURNAL -> ROUTE_JOURNAL
                                        }
                                        navigateToTab(dest)
                                    }
                                )
                            }
                        }
                    }

                    // Detached Floating Liquid Glass Capsule Bottom Navigation Bar (Instagram / iOS 26 style)
                    if (!useRail && !isFullScreenRoute) {
                        FloatingGlassCapsuleBar(
                            destinations = primaryDestinations,
                            currentRoute = currentRoute,
                            onSelect = navigateToTab,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }

    if (showQuickAddSheet) {
        TradeFormSheet(
            existingTrade = null,
            initialPair = lotState.selectedPair.label,
            initialLotSize = lotState.result?.recommendedLots?.let {
                String.format(java.util.Locale.US, "%.2f", it.coerceAtLeast(0.01))
            } ?: "0.10",
            isSaving = isSaving,
            onPersistScreenshot = vm::persistScreenshot,
            onDismiss = { showQuickAddSheet = false },
            onSubmit = { pair, dir, entryTime, exitTime, lots, pnl, notes, screenshot ->
                vm.addTrade(pair, dir, entryTime, exitTime, lots, pnl, notes, screenshot) {
                    showQuickAddSheet = false
                }
            }
        )
    }
}

@Composable
private fun FloatingGlassCapsuleBar(
    destinations: List<NavDestination>,
    currentRoute: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = IsDarkGlassTheme
    val capsuleBrush = Brush.linearGradient(
        colors = if (isDark) {
            listOf(
                Color(0xFF282B33).copy(alpha = 0.88f),
                Color(0xFF14161B).copy(alpha = 0.90f),
                Color(0xFF1B1E24).copy(alpha = 0.88f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.90f),
                Color(0xFFEBF1F7).copy(alpha = 0.86f),
                Color.White.copy(alpha = 0.92f)
            )
        }
    )
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isDark) 0.40f else 0.96f),
            Color.White.copy(alpha = if (isDark) 0.14f else 0.45f),
            Color.White.copy(alpha = if (isDark) 0.24f else 0.78f)
        )
    )

    Box(
        modifier = modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .height(64.dp)
            .shadow(
                elevation = if (isDark) 18.dp else 14.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.55f),
                spotColor = Color.Black.copy(alpha = 0.55f)
            )
            .clip(CircleShape)
            .background(brush = capsuleBrush)
            .border(width = 1.dp, brush = rimBrush, shape = CircleShape)
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            destinations.forEach { dest ->
                val selected = currentRoute == dest.route
                val tabAccent = dest.accentProvider()
                val pillBg by animateColorAsState(
                    targetValue = when {
                        selected && isDark -> tabAccent.copy(alpha = 0.22f)
                        selected && !isDark -> tabAccent.copy(alpha = 0.16f)
                        else -> Color.Transparent
                    },
                    animationSpec = tween(durationMillis = 180),
                    label = "capsule_pill_bg"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (selected) {
                        tabAccent
                    } else {
                        if (isDark) Color.White.copy(alpha = 0.62f) else TextMuted
                    },
                    animationSpec = tween(durationMillis = 180),
                    label = "capsule_icon_tint"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(pillBg)
                        .clickable(
                            role = Role.Tab,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true, color = tabAccent.copy(alpha = 0.28f)),
                            onClick = { onSelect(dest.route) }
                        )
                        .semantics { contentDescription = dest.label }
                        .testTag(dest.testTag),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
