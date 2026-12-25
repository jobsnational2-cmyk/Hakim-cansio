package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.signOutUser
import com.example.data.GameType
import com.example.data.HakimRepository
import com.example.data.UiState
import com.example.ui.HakimViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BlackjackScreen
import com.example.ui.screens.DiceScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RouletteScreen
import com.example.ui.screens.SlotsScreen
import com.example.ui.theme.CardEmerald
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.HakimCasinoTheme
import com.example.ui.theme.HakimGold
import com.example.ui.theme.HakimGoldBright
import com.example.ui.theme.HakimGoldContainer
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.MutedSage
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RubyCrimson
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private const val ROUTE_LOBBY = "lobby"
private const val ROUTE_RANKS = "ranks"
private const val ROUTE_PROFILE = "profile"

private data class TopTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TOP_TABS = listOf(
    TopTab(ROUTE_LOBBY, R.string.nav_lobby, Icons.Filled.Casino, Icons.Outlined.Casino),
    TopTab(ROUTE_RANKS, R.string.nav_ranks, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    TopTab(ROUTE_PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HakimCasinoTheme {
                HakimAppRoot()
            }
        }
    }
}

@Composable
private fun HakimAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = currentUser!!.uid
        val displayName = currentUser!!.displayName
        key(uid) {
            HakimAuthenticatedShell(
                currentUserId = uid,
                initialDisplayName = displayName
            )
        }
    }
}

@Composable
private fun HakimAuthenticatedShell(
    currentUserId: String,
    initialDisplayName: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: HakimViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                HakimViewModel(
                    userId = currentUserId,
                    initialDisplayName = initialDisplayName,
                    repository = HakimRepository(context)
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val roundsState by viewModel.roundsState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val myBoardEntry by viewModel.myLeaderboardEntry.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showChrome = currentRoute in setOf(ROUTE_LOBBY, ROUTE_RANKS, ROUTE_PROFILE)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianEmerald)
    ) {
        val useRail = maxWidth >= 600.dp && showChrome

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianEmerald,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CardEmerald,
                        contentColor = HakimGoldBright
                    )
                }
            },
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        containerColor = DeepEmerald,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        TOP_TABS.forEach { tab ->
                            val selected = navBackStackEntry?.destination?.hierarchy?.any {
                                it.route == tab.route
                            } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = HakimGoldBright,
                                    selectedTextColor = HakimGoldBright,
                                    indicatorColor = HakimGoldContainer,
                                    unselectedIconColor = MutedSage,
                                    unselectedTextColor = MutedSage
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = DeepEmerald,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        TOP_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = HakimGoldBright,
                                    selectedTextColor = HakimGoldBright,
                                    indicatorColor = HakimGoldContainer,
                                    unselectedIconColor = MutedSage,
                                    unselectedTextColor = MutedSage
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (val pState = profileState) {
                        is UiState.Loading -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = HakimGoldBright)
                                Text(
                                    text = "Opening your Hakim vault…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSage,
                                    modifier = Modifier.padding(top = 14.dp)
                                )
                            }
                        }
                        is UiState.Error -> {
                            Text(
                                text = pState.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = RubyCrimson,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp)
                            )
                        }
                        is UiState.Success -> {
                            val profile = pState.data
                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_LOBBY,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                composable(ROUTE_LOBBY) {
                                    LobbyScreen(
                                        profile = profile,
                                        dailyBonusAvailable = viewModel.isDailyBonusAvailable(profile),
                                        isBusy = isBusy,
                                        onClaimDailyBonus = { viewModel.claimDailyBonus() },
                                        onClaimRefill = { viewModel.claimEmergencyRefill() },
                                        onOpenGame = { game -> navController.navigate(game.route) }
                                    )
                                }
                                composable(ROUTE_RANKS) {
                                    LeaderboardScreen(
                                        currentUserId = currentUserId,
                                        leaderboardState = leaderboardState
                                    )
                                }
                                composable(ROUTE_PROFILE) {
                                    ProfileScreen(
                                        profile = profile,
                                        roundsState = roundsState,
                                        myLeaderboardEntry = myBoardEntry,
                                        onUpdateDisplayName = { viewModel.updateDisplayName(it) },
                                        onTogglePublic = { viewModel.setLeaderboardVisibility(it) },
                                        onSignOut = {
                                            signOutUser(credentialManager, scope)
                                        }
                                    )
                                }
                                composable(GameType.SLOTS.route) {
                                    SlotsScreen(
                                        profile = profile,
                                        onBack = { navController.popBackStack() },
                                        onRecordRound = { game, bet, payout, summary, outcome ->
                                            viewModel.recordRound(game, bet, payout, summary, outcome)
                                        }
                                    )
                                }
                                composable(GameType.BLACKJACK.route) {
                                    BlackjackScreen(
                                        profile = profile,
                                        onBack = { navController.popBackStack() },
                                        onRecordRound = { game, bet, payout, summary, outcome ->
                                            viewModel.recordRound(game, bet, payout, summary, outcome)
                                        }
                                    )
                                }
                                composable(GameType.ROULETTE.route) {
                                    RouletteScreen(
                                        profile = profile,
                                        onBack = { navController.popBackStack() },
                                        onRecordRound = { game, bet, payout, summary, outcome ->
                                            viewModel.recordRound(game, bet, payout, summary, outcome)
                                        }
                                    )
                                }
                                composable(GameType.DICE.route) {
                                    DiceScreen(
                                        profile = profile,
                                        onBack = { navController.popBackStack() },
                                        onRecordRound = { game, bet, payout, summary, outcome ->
                                            viewModel.recordRound(game, bet, payout, summary, outcome)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
