package com.carlosnc.qrdroid.ui.main

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.carlosnc.qrdroid.R
import com.carlosnc.qrdroid.data.repository.ScanRepository
import com.carlosnc.qrdroid.ui.create.CreateQrScreen
import com.carlosnc.qrdroid.ui.create.CreateQrViewModel
import com.carlosnc.qrdroid.ui.history.HistoryScreen
import com.carlosnc.qrdroid.ui.history.HistoryViewModel
import com.carlosnc.qrdroid.ui.scanner.ScannerScreen
import com.carlosnc.qrdroid.ui.scanner.ScannerViewModel
import com.carlosnc.qrdroid.ui.theme.QrdroidTheme

enum class MainTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    SCANNER(
        labelRes = R.string.nav_scanner,
        selectedIcon = Icons.Filled.QrCodeScanner,
        unselectedIcon = Icons.Outlined.QrCodeScanner
    ),
    CREATE(
        labelRes = R.string.nav_create,
        selectedIcon = Icons.Filled.QrCode2,
        unselectedIcon = Icons.Outlined.QrCode2
    ),
    HISTORY(
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History
    )
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    onItemClick: (NavKey) -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val isDarkTheme = isSystemInDarkTheme()
    val extendedColors = QrdroidTheme.extendedColors

    val repository = remember { ScanRepository(context) }
    val scannerViewModel: ScannerViewModel = viewModel { ScannerViewModel(repository) }
    val historyViewModel: HistoryViewModel = viewModel { HistoryViewModel(repository) }
    val createQrViewModel: CreateQrViewModel = viewModel { CreateQrViewModel() }

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.SCANNER) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Standard Android bottom-nav back behavior: return to start destination before exiting
    BackHandler(enabled = selectedTab != MainTab.SCANNER) {
        selectedTab = MainTab.SCANNER
    }

    // Pause camera hardware & torch when not on Scanner to prevent battery drain and overheating
    LaunchedEffect(selectedTab) {
        if (selectedTab != MainTab.SCANNER) {
            scannerViewModel.pauseScanner()
        } else {
            scannerViewModel.resumeScanner()
        }
    }

    // Use dark camera chrome only when live camera preview is actually visible
    val useDarkCameraChrome = selectedTab == MainTab.SCANNER && hasCameraPermission

    // Status bar AND navigation bar icon legibility
    DisposableEffect(useDarkCameraChrome, isDarkTheme) {
        activity?.window?.let { window ->
            val insetsController = WindowInsetsControllerCompat(window, window.decorView)
            val useLightIcons = useDarkCameraChrome || isDarkTheme
            insetsController.isAppearanceLightStatusBars = !useLightIcons
            insetsController.isAppearanceLightNavigationBars = !useLightIcons
        }
        onDispose { }
    }

    val navContainerColor by animateColorAsState(
        targetValue = if (useDarkCameraChrome) {
            extendedColors.scannerBarContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = tween(durationMillis = 200),
        label = "nav_container_color"
    )

    val scannerAccent = if (isDarkTheme) MaterialTheme.colorScheme.primary else extendedColors.scannerAccent

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        val tabContent: @Composable (Modifier) -> Unit = { contentModifier ->
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(durationMillis = 200))
                        .togetherWith(fadeOut(animationSpec = tween(durationMillis = 150)))
                },
                label = "MainTabFadeTransition",
                modifier = contentModifier
            ) { tab ->
                when (tab) {
                    MainTab.SCANNER -> {
                        ScannerScreen(
                            viewModel = scannerViewModel,
                            isActive = (selectedTab == MainTab.SCANNER),
                            onCameraPermissionChanged = { hasCameraPermission = it },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    MainTab.CREATE -> {
                        CreateQrScreen(
                            viewModel = createQrViewModel,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    MainTab.HISTORY -> {
                        HistoryScreen(
                            viewModel = historyViewModel,
                            onOpenScanner = { selectedTab = MainTab.SCANNER },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        if (useNavRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = navContainerColor,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    val railColors = if (useDarkCameraChrome) {
                        NavigationRailItemDefaults.colors(
                            selectedIconColor = scannerAccent,
                            selectedTextColor = scannerAccent,
                            indicatorColor = scannerAccent.copy(alpha = 0.24f),
                            unselectedIconColor = Color.White.copy(alpha = 0.72f),
                            unselectedTextColor = Color.White.copy(alpha = 0.72f)
                        )
                    } else {
                        NavigationRailItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    MainTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = { selectedTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = null
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(tab.labelRes),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = railColors
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }

                if (!useDarkCameraChrome) {
                    VerticalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        thickness = 0.8.dp
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    tabContent(Modifier.fillMaxSize())
                }
            }
        } else {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    Column {
                        if (!useDarkCameraChrome) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                thickness = 0.8.dp
                            )
                        }
                        NavigationBar(
                            containerColor = navContainerColor,
                            tonalElevation = 0.dp
                        ) {
                            val itemColors = if (useDarkCameraChrome) {
                                NavigationBarItemDefaults.colors(
                                    selectedIconColor = scannerAccent,
                                    selectedTextColor = scannerAccent,
                                    indicatorColor = scannerAccent.copy(alpha = 0.24f),
                                    unselectedIconColor = Color.White.copy(alpha = 0.72f),
                                    unselectedTextColor = Color.White.copy(alpha = 0.72f)
                                )
                            } else {
                                NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            MainTab.entries.forEach { tab ->
                                val isSelected = selectedTab == tab
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { selectedTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = null
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = itemColors
                                )
                            }
                        }
                    }
                },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                modifier = Modifier.fillMaxSize()
            ) { innerPadding ->
                tabContent(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                )
            }
        }
    }
}
