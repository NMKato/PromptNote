/**
 * MainActivity.kt
 * PromptNote
 *
 * Beschreibung:
 * - Haupt-Activity der App
 * - Setzt Compose Content + Theme
 * - Fragt Notification-Permission an (Android 13+)
 * - Start-Destination abhängig vom Onboarding-Status
 */

package de.codequadrat.promptnote

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import de.codequadrat.promptnote.data.local.datastore.UserPreferencesDataStore
import de.codequadrat.promptnote.ui.components.PromptNoteFAB
import de.codequadrat.promptnote.ui.navigation.BottomNavBar
import de.codequadrat.promptnote.ui.navigation.NavGraph
import de.codequadrat.promptnote.ui.navigation.Screen
import de.codequadrat.promptnote.ui.navigation.isBottomNavRoute
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme

// MARK: - MainActivity
/**
 * Haupt-Activity der App.
 * Initialisiert Edge-to-Edge Display und setzt das Compose-Content.
 */
class MainActivity : ComponentActivity() {

    // MARK: - Lifecycle
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PromptNoteTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PromptNoteApp()
                }
            }
        }
    }
}

// MARK: - App Composable
/**
 * Haupt-Composable der App.
 * Enthält Scaffold mit Bottom Navigation, FAB und NavHost.
 *
 * ✅ Fragt beim Start die Notification-Permission an (Android 13+),
 * sonst kommen keine Benachrichtigungen.
 */
@Composable
fun PromptNoteApp() {
    val context = LocalContext.current
    val userPreferencesDataStore = remember { UserPreferencesDataStore.getInstance(context) }

    // ---------------------------------------------------------------------
    // ✅ Notification Permission (Android 13+)
    // ---------------------------------------------------------------------

    val requestNotificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* result:Boolean -> optional auswerten */ }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // ---------------------------------------------------------------------
    // Onboarding
    // ---------------------------------------------------------------------

    // Boolean? (kann am Anfang null sein, bis DataStore geladen ist)
    val hasCompletedOnboarding by userPreferencesDataStore
        .hasCompletedOnboarding
        .collectAsState(initial = null)

    // Warte auf DataStore-Initialisierung
    if (hasCompletedOnboarding == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    // ✅ KORREKT: KEIN "; Boolean" – einfach so:
    val startDestination = if (hasCompletedOnboarding == true) {
        Screen.Home.route
    } else {
        Screen.Onboarding.route
    }

    val navController = rememberNavController()

    // Beobachte aktuelle Route für Bottom Bar Sichtbarkeit
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Bottom Bar nur auf Bottom Nav Screens anzeigen
    val showBottomBar = currentRoute?.isBottomNavRoute() == true

    // FAB nur auf Home und Notes Screen anzeigen
    val showFab = currentRoute in listOf(Screen.Home.route, Screen.Notes.route)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                BottomNavBar(navController = navController)
            }
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = showFab,
                enter = slideInVertically(initialOffsetY = { it * 2 }),
                exit = slideOutVertically(targetOffsetY = { it * 2 })
            ) {
                PromptNoteFAB(
                    onClick = {
                        navController.navigate(Screen.QuickCapture.route)
                    }
                )
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { innerPadding ->
        NavGraph(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

// MARK: - Preview
@Preview(showBackground = true)
@Composable
fun PromptNoteAppPreview() {
    PromptNoteTheme {
        PromptNoteApp()
    }
}

@Preview(showBackground = true)
@Composable
fun PromptNoteAppDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        PromptNoteApp()
    }
}