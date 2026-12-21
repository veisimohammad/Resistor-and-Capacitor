package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserPreferencesState
import com.example.domain.model.AppLanguage
import com.example.domain.model.ColorPalettePreset
import com.example.domain.model.RecentLookup
import com.example.domain.model.ThemeMode
import com.example.feature.about.AboutScreen
import com.example.feature.capacitor.CapacitorCalcType
import com.example.feature.capacitor.CapacitorScreen
import com.example.feature.capacitor.CapacitorViewModel
import com.example.feature.dashboard.DashboardScreen
import com.example.feature.education.EducationScreen
import com.example.feature.resistor.ResistorCalcType
import com.example.feature.resistor.ResistorScreen
import com.example.feature.resistor.ResistorTab
import com.example.feature.resistor.ResistorViewModel
import com.example.feature.settings.SettingsSheet
import com.example.ui.MainViewModel
import com.example.ui.theme.SmdToolkitTheme
import com.example.ui.util.createLocalizedContext

enum class TopDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    RESISTOR(R.string.nav_resistor, Icons.Filled.Memory, Icons.Outlined.Memory),
    CAPACITOR(R.string.nav_capacitor, Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq),
    LEARN(R.string.nav_learn, Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    ABOUT(R.string.settings_about_me, Icons.Outlined.Info, Icons.Outlined.Info)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val preferencesRepository = UserPreferencesRepository(applicationContext)
        setContent {
            val mainViewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(preferencesRepository)
            )
            val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()

            SmdToolkitApp(
                preferences = preferences,
                onToggleLanguage = mainViewModel::toggleLanguage,
                onSelectLanguage = mainViewModel::setLanguage,
                onSelectTheme = mainViewModel::setThemeMode,
                onSelectPalette = mainViewModel::setPalettePreset,
                onRecordRecent = mainViewModel::recordLookup,
                onClearHistory = mainViewModel::clearHistory
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmdToolkitApp(
    preferences: UserPreferencesState,
    onToggleLanguage: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectPalette: (ColorPalettePreset) -> Unit,
    onRecordRecent: (Boolean, String, String) -> Unit,
    onClearHistory: () -> Unit,
    resistorViewModel: ResistorViewModel = viewModel(),
    capacitorViewModel: CapacitorViewModel = viewModel()
) {
    val baseContext = LocalContext.current
    val localizedContext = remember(baseContext, preferences.language) {
        baseContext.createLocalizedContext(preferences.language)
    }

    var currentDestination by rememberSaveable { mutableStateOf(TopDestination.HOME) }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = showSettings || currentDestination != TopDestination.HOME) {
        if (showSettings) {
            showSettings = false
        } else {
            currentDestination = TopDestination.HOME
        }
    }

    val resistorState by resistorViewModel.uiState.collectAsStateWithLifecycle()
    val capacitorState by capacitorViewModel.uiState.collectAsStateWithLifecycle()

    CompositionLocalProvider(LocalContext provides localizedContext) {
        SmdToolkitTheme(
            language = preferences.language,
            themeMode = preferences.themeMode,
            palettePreset = preferences.palettePreset
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = stringResource(
                                        when (currentDestination) {
                                            TopDestination.HOME -> R.string.app_full_title
                                            TopDestination.RESISTOR -> R.string.module_resistor_title
                                            TopDestination.CAPACITOR -> R.string.module_capacitor_title
                                            TopDestination.LEARN -> R.string.learn_banner_title
                                            TopDestination.ABOUT -> R.string.about_screen_title
                                        }
                                    ),
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1
                                )
                            },
                            actions = {
                                TextButton(
                                    onClick = onToggleLanguage,
                                    modifier = Modifier.testTag("lang_toggle_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_toggle_lang),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(
                                    onClick = { currentDestination = if (currentDestination == TopDestination.ABOUT) TopDestination.HOME else TopDestination.ABOUT },
                                    modifier = Modifier.testTag("about_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Info,
                                        contentDescription = stringResource(R.string.settings_about_me)
                                    )
                                }
                                IconButton(
                                    onClick = { showSettings = true },
                                    modifier = Modifier.testTag("settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Settings,
                                        contentDescription = stringResource(R.string.action_settings)
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background,
                                titleContentColor = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    },
                    bottomBar = {
                        if (!useNavRail) {
                            NavigationBar {
                                TopDestination.entries.filter { it != TopDestination.ABOUT }.forEach { dest ->
                                    val selected = currentDestination == dest
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentDestination = dest },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                        modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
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
                        if (useNavRail) {
                            NavigationRail {
                                TopDestination.entries.filter { it != TopDestination.ABOUT }.forEach { dest ->
                                    val selected = currentDestination == dest
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentDestination = dest },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                        modifier = Modifier.testTag("nav_rail_${dest.name.lowercase()}")
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            Crossfade(
                                targetState = currentDestination,
                                label = "main_nav_crossfade"
                            ) { dest ->
                                when (dest) {
                                    TopDestination.HOME -> DashboardScreen(
                                        recentLookups = preferences.recentLookups,
                                        onOpenResistor = { currentDestination = TopDestination.RESISTOR },
                                        onOpenCapacitor = { currentDestination = TopDestination.CAPACITOR },
                                        onOpenLearning = { currentDestination = TopDestination.LEARN },
                                        onOpenOhmsLaw = {
                                            resistorViewModel.openQuickTool(ResistorCalcType.OHMS_LAW)
                                            currentDestination = TopDestination.RESISTOR
                                        },
                                        onOpenDivider = {
                                            resistorViewModel.openQuickTool(ResistorCalcType.DIVIDER)
                                            currentDestination = TopDestination.RESISTOR
                                        },
                                        onOpenRcFilter = {
                                            capacitorViewModel.openQuickTool(CapacitorCalcType.RC_FC)
                                            currentDestination = TopDestination.CAPACITOR
                                        },
                                        onOpenESeries = {
                                            resistorViewModel.selectTab(ResistorTab.E_SERIES)
                                            currentDestination = TopDestination.RESISTOR
                                        },
                                        onSelectRecent = { item: RecentLookup ->
                                            if (item.isResistor) {
                                                resistorViewModel.loadExample(item.code)
                                                currentDestination = TopDestination.RESISTOR
                                            } else {
                                                capacitorViewModel.loadExample(item.code)
                                                currentDestination = TopDestination.CAPACITOR
                                            }
                                        }
                                    )

                                    TopDestination.RESISTOR -> ResistorScreen(
                                        state = resistorState,
                                        viewModel = resistorViewModel,
                                        onRecordRecent = { code, value -> onRecordRecent(true, code, value) }
                                    )

                                    TopDestination.CAPACITOR -> CapacitorScreen(
                                        state = capacitorState,
                                        viewModel = capacitorViewModel,
                                        onRecordRecent = { code, value -> onRecordRecent(false, code, value) }
                                    )

                                    TopDestination.LEARN -> EducationScreen(
                                        onTryExample = { code, isResistor ->
                                            if (isResistor) {
                                                resistorViewModel.loadExample(code)
                                                currentDestination = TopDestination.RESISTOR
                                            } else {
                                                capacitorViewModel.loadExample(code)
                                                currentDestination = TopDestination.CAPACITOR
                                            }
                                        }
                                    )
                                    TopDestination.ABOUT -> AboutScreen(
                                        onBack = { currentDestination = TopDestination.HOME }
                                    )
                                }
                            }
                        }
                    }
                }

                if (showSettings) {
                    SettingsSheet(
                        preferences = preferences,
                        onSelectLanguage = onSelectLanguage,
                        onSelectTheme = onSelectTheme,
                        onSelectPalette = onSelectPalette,
                        onClearHistory = onClearHistory,
                        onOpenAbout = {
                            showSettings = false
                            currentDestination = TopDestination.ABOUT
                        },
                        onDismiss = { showSettings = false }
                    )
                }
            }
        }
    }
}
