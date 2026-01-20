/**
 * Screen.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Sealed Class für alle App-Screens.
 * Definiert Routes für Navigation-Compose.
 */

package de.codequadrat.promptnote.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.outlined.Description

// MARK: - Screen Sealed Class
/**
 * Sealed Class für alle App-Screens.
 *
 * Unterteilt in:
 * - Bottom Navigation Screens (mit Bottom Bar sichtbar)
 * - Full Screen Destinations (ohne Bottom Bar)
 *
 * @property route Eindeutige Route für Navigation
 */
sealed class Screen(val route: String) {
    
    // MARK: - Bottom Navigation Screens
    
    /**
     * Home Screen - Übersicht mit letzten Notizen und Quick Actions.
     */
    data object Home : Screen("home")
    
    /**
     * Notes Screen - Liste aller Notizen mit Suche und Filter.
     */
    data object Notes : Screen("notes")
    
    /**
     * Reminders Screen - Notizen mit aktiven Remindern.
     */
    data object Reminders : Screen("reminders")
    
    /**
     * Settings Screen - App-Einstellungen.
     */
    data object Settings : Screen("settings")
    
    // MARK: - Full Screen Destinations (ohne Bottom Bar)
    
    /**
     * Onboarding Screen - Mood-Auswahl beim ersten Start.
     */
    data object Onboarding : Screen("onboarding")
    
    /**
     * Quick Capture Screen - Schnelle Notiz-Erstellung.
     */
    data object QuickCapture : Screen("quick_capture")
    
    /**
     * Note Detail Screen - Notiz anzeigen/bearbeiten.
     *
     * @param noteId ID der Notiz (0 für neue Notiz)
     */
    data object NoteDetail : Screen("note_detail/{noteId}") {
        fun createRoute(noteId: Long): String = "note_detail/$noteId"
        const val ARG_NOTE_ID = "noteId"
    }
    
    /**
     * Tag Notes Screen - Notizen für einen bestimmten Tag.
     *
     * @param tagId ID des Tags
     */
    data object TagNotes : Screen("tag_notes/{tagId}") {
        fun createRoute(tagId: Long): String = "tag_notes/$tagId"
        const val ARG_TAG_ID = "tagId"
    }
}

// MARK: - Bottom Navigation Item
/**
 * Datenklasse für Bottom Navigation Items.
 *
 * @property screen Der zugehörige Screen
 * @property label Anzeige-Label
 * @property selectedIcon Icon wenn ausgewählt
 * @property unselectedIcon Icon wenn nicht ausgewählt
 */
data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

// MARK: - Bottom Navigation Items List
/**
 * Liste aller Bottom Navigation Items.
 */
val bottomNavItems = listOf(
    BottomNavItem(
        screen = Screen.Home,
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavItem(
        screen = Screen.Notes,
        label = "Notizen",
        selectedIcon = Icons.Filled.Description,
        unselectedIcon = Icons.Outlined.Description
    ),
    BottomNavItem(
        screen = Screen.Reminders,
        label = "Reminder",
        selectedIcon = Icons.Filled.Notifications,
        unselectedIcon = Icons.Outlined.Notifications
    ),
    BottomNavItem(
        screen = Screen.Settings,
        label = "Einstellungen",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)

// MARK: - Helper Functions
/**
 * Prüft ob ein Screen zur Bottom Navigation gehört.
 */
fun Screen.isBottomNavScreen(): Boolean {
    return this in listOf(Screen.Home, Screen.Notes, Screen.Reminders, Screen.Settings)
}

/**
 * Prüft ob eine Route zur Bottom Navigation gehört.
 */
fun String.isBottomNavRoute(): Boolean {
    return this in listOf(
        Screen.Home.route,
        Screen.Notes.route,
        Screen.Reminders.route,
        Screen.Settings.route
    )
}
