package com.oem.collagekmpapp.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import com.oem.collagekmpapp.BackHandler
import com.oem.collagekmpapp.LightThemeIsland
import com.oem.collagekmpapp.LogScreenFile
import com.oem.collagekmpapp.NeuColors
import com.oem.collagekmpapp.model.Screen

/**
 * @param tabBackStack deduplicated tab back stack; the LAST entry is the visible tab and the FIRST is always Home.
 *                     App hoists it so the active tab (e.g. Settings) survives a pushed screen such as SavePath
 *                     (AnimatedContent disposes HomeContainer while another screen is on top).
 *                     The default keeps every other caller (previews, ...) working unchanged.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeContainer(
    selectedSavePath: String,
    onNavigate: (Screen) -> Unit,
    shortcutAction: String? = null,
    onShortcutActionConsumed: () -> Unit = {},
    tabBackStack: SnapshotStateList<AppTab> = remember { mutableStateListOf(AppTab.Home) }
) {
    LogScreenFile("HomeContainer.kt")
    val currentTab = tabBackStack.lastOrNull() ?: AppTab.Home

    /**
     * Home      -> reset the stack to [Home].
     * Other tab -> drop its older position (no duplicates), then push it on top.
     */
    fun selectTab(tab: AppTab) {
        if (tab == AppTab.Home) {
            tabBackStack.clear()
            tabBackStack.add(AppTab.Home)
        } else {
            if (tabBackStack.isEmpty()) tabBackStack.add(AppTab.Home)
            tabBackStack.remove(tab)
            tabBackStack.add(tab)
        }
    }

    // System back pops the tab stack. With only [Home] left it switches off, so Back closes the app
    // (App's own BackHandler is off too, its back stack is just [HomeContainer]).
    // LocalIsTopScreen: while a pushed screen is still sliding in, back belongs to that screen, not to the tabs.
    BackHandler(enabled = tabBackStack.size > 1 && LocalIsTopScreen.current) {
        tabBackStack.removeLastOrNull()
    }

    LaunchedEffect(shortcutAction) {
        if (shortcutAction == "resume_draft") {
            selectTab(AppTab.Creations)
            onShortcutActionConsumed()
        }
    }

    Scaffold(
        // themed backdrop: in Dark mode the floating tab bar no longer sits on a white strip
        containerColor = NeuColors.Background,
        bottomBar = {
            AppBottomBar(
                current = currentTab,
                onNavigate = { screen ->
                    when (screen) {
                        is Screen.Home -> selectTab(AppTab.Home)
                        is Screen.Creations -> selectTab(AppTab.Creations)
                        is Screen.Settings -> selectTab(AppTab.Settings)
                        else -> onNavigate(screen)
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                // the tabs have their own Scaffold / status-bar padding -> don't add the system bars twice
                .consumeWindowInsets(innerPadding)
        ) {
            when (currentTab) {
                AppTab.Home -> HomeScreen(
                    onNavigate = { screen ->
                        when (screen) {
                            // "My Creations" card -> Creations TAB (bottom bar + active indicator),
                            // not a standalone screen pushed on the app back stack
                            is Screen.Creations -> selectTab(AppTab.Creations)
                            else -> onNavigate(screen)   // editors, pickers, ... unchanged
                        }
                    },
                    shortcutAction = shortcutAction,
                    onShortcutActionConsumed = onShortcutActionConsumed
                )
                // Creations is themed (NeuColors) -> follows the active app theme
                AppTab.Creations -> CreationsScreen(savePath = selectedSavePath, onNavigate = onNavigate)
                AppTab.Settings -> SettingsScreen(
                    selectedSavePath = selectedSavePath,
                    onNavigate = { screen ->
                        when (screen) {
                            // top-bar back arrow inside the tab -> Home TAB (with bottom bar),
                            // not a second, standalone HomeScreen pushed on the app back stack
                            is Screen.Home -> selectTab(AppTab.Home)
                            else -> onNavigate(screen)   // SavePath, Feedback, ... unchanged
                        }
                    }
                )
            }
        }
    }
}