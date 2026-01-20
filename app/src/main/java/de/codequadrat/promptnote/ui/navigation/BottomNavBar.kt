/**
 * BottomNavBar.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Bottom Navigation Bar für PromptNote.
 * Material 3 Design mit Glassmorphism-Effekt.
 */

package de.codequadrat.promptnote.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme

// MARK: - BottomNavBar
/**
 * Bottom Navigation Bar für die Haupt-Navigation.
 *
 * Features:
 * - 4 Tabs: Home, Notes, Reminders, Settings
 * - State-Preservation bei Tab-Wechsel
 * - Material 3 Design mit App-Theme
 *
 * @param navController NavController für Navigation
 * @param modifier Optionaler Modifier
 */
@Composable
fun BottomNavBar(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    // Aktuellen Backstack-Eintrag beobachten
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentDestination?.hierarchy?.any { 
                it.route == item.screen.route 
            } == true
            
            NavigationBarItem(
                selected = selected,
                onClick = {
                    // Navigiere nur wenn nicht bereits auf diesem Screen
                    if (!selected) {
                        navController.navigate(item.screen.route) {
                            // Pop up zum Start-Destination um Back-Stack klein zu halten
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            // Verhindere mehrfache Kopien des gleichen Destinations
                            launchSingleTop = true
                            // State wiederherstellen wenn möglich
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}

// MARK: - Preview
@Preview(showBackground = true)
@Composable
private fun BottomNavBarPreview() {
    PromptNoteTheme {
        BottomNavBar(
            navController = rememberNavController()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BottomNavBarDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        BottomNavBar(
            navController = rememberNavController()
        )
    }
}
