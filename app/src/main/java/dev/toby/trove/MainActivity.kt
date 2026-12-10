package dev.toby.trove

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.toby.trove.ui.AboutScreen
import dev.toby.trove.ui.DetailScreen
import dev.toby.trove.ui.Entry
import dev.toby.trove.ui.HomeScreen
import dev.toby.trove.ui.SavedScreen
import dev.toby.trove.ui.TroveTheme
import dev.toby.trove.ui.copyEntry
import dev.toby.trove.ui.openEntry
import dev.toby.trove.ui.shareEntry
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val vm: TroveViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mode by vm.themeMode.collectAsStateWithLifecycle()
            val dynamic by vm.dynamicColor.collectAsStateWithLifecycle()
            val dark = when (mode) {
                1 -> false
                2 -> true
                else -> isSystemInDarkTheme()
            }
            val view = LocalView.current
            val activity = LocalContext.current.findActivity()
            SideEffect {
                if (!view.isInEditMode && activity != null) {
                    val controller = WindowCompat.getInsetsController(activity.window, view)
                    controller.isAppearanceLightStatusBars = !dark
                    controller.isAppearanceLightNavigationBars = !dark
                }
            }
            TroveTheme(darkTheme = dark, dynamicColor = dynamic) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    TroveApp(vm)
                }
            }
        }
    }
}

private enum class Tab(val label: String) {
    HOME("Home"),
    SAVED("Saved"),
    ABOUT("About"),
}

@Composable
private fun TroveApp(vm: TroveViewModel) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val syncMessage by vm.syncMessage.collectAsStateWithLifecycle()
    val all by vm.all.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(syncMessage) {
        syncMessage?.let {
            snackbar.showSnackbar(it)
            vm.clearSyncMessage()
        }
    }

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var detail by remember { mutableStateOf<Entry?>(null) }
    var shown by remember { mutableStateOf<Entry?>(null) }

    fun openDetail(entry: Entry) {
        shown = entry
        detail = entry
    }

    fun notify(message: String) {
        scope.launch { snackbar.showSnackbar(message) }
    }

    BackHandler(enabled = detail != null) { detail = null }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                NavigationBar(containerColor = scheme.surfaceContainer) {
                    Tab.entries.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = {
                                tab = index
                                detail = null
                            },
                            icon = {
                                Icon(
                                    imageVector = when (item) {
                                        Tab.HOME -> Icons.Rounded.Home
                                        Tab.SAVED -> if (tab == 1) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder
                                        Tab.ABOUT -> Icons.Rounded.Info
                                    },
                                    contentDescription = item.label,
                                )
                            },
                            label = { Text(item.label) },
                        )
                    }
                }
            },
            floatingActionButton = {
                if (tab == 0 && detail == null) {
                    ExtendedFloatingActionButton(
                        onClick = { vm.surprise()?.let { openDetail(it) } },
                        icon = { Icon(Icons.Rounded.Casino, null) },
                        text = { Text("Surprise me") },
                        containerColor = scheme.primaryContainer,
                        contentColor = scheme.onPrimaryContainer,
                    )
                }
            },
        ) { inner ->
            Box(Modifier.padding(inner)) {
                when (tab) {
                    0 -> HomeScreen(
                        vm = vm,
                        onOpenEntry = ::openDetail,
                        onCopy = { copyEntry(context, it.url); notify("Link copied") },
                        onShare = { shareEntry(context, it) },
                    )
                    1 -> SavedScreen(
                        vm = vm,
                        onOpenEntry = ::openDetail,
                        onCopy = { copyEntry(context, it.url); notify("Link copied") },
                        onShare = { shareEntry(context, it) },
                    )
                    else -> AboutScreen(vm = vm)
                }
            }
        }

        AnimatedVisibility(
            visible = detail != null,
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it / 4 }) + fadeOut(),
        ) {
            shown?.let { entry ->
                DetailScreen(
                    entry = entry,
                    favorite = entry.id in favorites,
                    all = all,
                    onBack = { detail = null },
                    onToggleFavorite = { vm.toggleFavorite(entry.id) },
                    onOpen = { openEntry(context, entry.url) },
                    onCopy = { copyEntry(context, entry.url); notify("Link copied") },
                    onShare = { shareEntry(context, entry) },
                    onOpenEntry = { openDetail(it) },
                )
            }
        }
    }
}

private fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}
