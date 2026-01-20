/**
 * MainActivity.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Haupt-Activity für PromptNote.
 * Enthält Scaffold mit Bottom Navigation und FAB.
 */

package de.codequadrat.promptnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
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
 */
@Composable
fun PromptNoteApp() {
    val context = LocalContext.current
    val userPreferencesDataStore = remember { UserPreferencesDataStore.getInstance(context) }
    
    // Beobachte Onboarding-Status
    val hasCompletedOnboarding by userPreferencesDataStore.hasCompletedOnboarding.collectAsState(initial = null)
    
    // Warte auf DataStore-Initialisierung
    if (hasCompletedOnboarding == null) {
        // Loading State
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary
            )
        }
        return
    }
    
    // Start-Destination basierend auf Onboarding-Status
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
            // Animierte Bottom Bar
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                BottomNavBar(navController = navController)
            }
        },
        floatingActionButton = {
            // Animierter FAB
            AnimatedVisibility(
                visible = showFab,
                enter = slideInVertically(initialOffsetY = { it * 2 }),
                exit = slideOutVertically(targetOffsetY = { it * 2 })
            ) {
                PromptNoteFAB(
                    onClick = {
                        // Navigiere zu Quick Capture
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
