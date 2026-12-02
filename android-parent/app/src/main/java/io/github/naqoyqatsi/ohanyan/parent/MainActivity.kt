package io.github.naqoyqatsi.ohanyan.parent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.github.naqoyqatsi.ohanyan.parent.ui.about.AboutScreen
import io.github.naqoyqatsi.ohanyan.parent.ui.add.AddChildScreen
import io.github.naqoyqatsi.ohanyan.parent.ui.child.ChildScreen
import io.github.naqoyqatsi.ohanyan.parent.ui.children.ChildrenScreen
import io.github.naqoyqatsi.ohanyan.parent.ui.notifications.NotificationsScreen
import io.github.naqoyqatsi.ohanyan.parent.ui.LocalLanguage
import io.github.naqoyqatsi.ohanyan.parent.ui.settings.SettingsScreen
import io.github.naqoyqatsi.ohanyan.parent.ui.theme.OhanyanTheme
import io.github.naqoyqatsi.ohanyan.parent.ui.theme.isDark

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Only a fresh launch opens the chosen child; a recreated activity keeps its back stack.
        val startChild = if (savedInstanceState != null) null else {
            val app = application as SchoolApp
            app.settings.startChild.value?.takeIf { id -> app.repository.children.value.any { it.id == id } }
        }
        setContent {
            val settings = (application as SchoolApp).settings
            val language by settings.language.collectAsStateWithLifecycle()
            val theme by settings.theme.collectAsStateWithLifecycle()
            val dark = theme.isDark()
            // Status-bar icons follow the app theme, which may differ from the system mode.
            LaunchedEffect(dark) {
                val transparent = android.graphics.Color.TRANSPARENT
                val style = if (dark) SystemBarStyle.dark(transparent)
                else SystemBarStyle.light(transparent, transparent)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            CompositionLocalProvider(LocalLanguage provides language) {
                OhanyanTheme(theme) {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        AppNav(startChild)
                    }
                }
            }
        }
    }
}

/** [startChild]: a child to open over the children list at launch, if any. */
@Composable
private fun AppNav(startChild: String?) {
    val nav = rememberNavController()
    LaunchedEffect(Unit) {
        startChild?.let { nav.navigate("child/$it") }
    }
    NavHost(
        navController = nav,
        startDestination = "children",
        enterTransition = { slideInHorizontally { it / 6 } + fadeIn() },
        exitTransition = { fadeOut() },
        popEnterTransition = { fadeIn() },
        popExitTransition = { slideOutHorizontally { it / 6 } + fadeOut() },
    ) {
        composable("children") {
            ChildrenScreen(
                vm = viewModel(),
                onOpen = { id -> nav.navigate("child/$id") },
                onAdd = { nav.navigate("add") },
                onSettings = { nav.navigate("settings") },
                onAbout = { nav.navigate("about") },
                onShowAll = { nav.navigate("notifications") },
            )
        }
        composable("notifications") { entry ->
            // The children screen's model, so both show the same list and refresh.
            val owner = remember(entry) { nav.getBackStackEntry("children") }
            NotificationsScreen(vm = viewModel(owner), onBack = { nav.navigateUp() })
        }
        composable("settings") {
            SettingsScreen(onBack = { nav.navigateUp() })
        }
        composable("about") {
            AboutScreen(onBack = { nav.navigateUp() })
        }
        composable("add") {
            AddChildScreen(onBack = { nav.navigateUp() }, onDone = { nav.navigateUp() })
        }
        composable("edit/{childId}") {
            AddChildScreen(onBack = { nav.navigateUp() }, onDone = { nav.navigateUp() })
        }
        composable("child/{childId}") { entry ->
            val childId = entry.arguments?.getString("childId")
            ChildScreen(onBack = { nav.navigateUp() }, onEdit = { nav.navigate("edit/$childId") })
        }
    }
}
