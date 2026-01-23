/**
 * Screen.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 * Updated: 21.01.26 - NotesFromHome Route fuer Back-Navigation
 *
 * Beschreibung: Sealed Class fuer alle App-Screens.
 * Definiert Routes fuer Navigation-Compose.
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
 * Sealed Class fuer alle App-Screens.
 *
 * Unterteilt in:
 * - Bottom Navigation Screens (mit Bottom Bar sichtbar)
 * - Full Screen Destinations (ohne Bottom Bar)
 *
 * @property route Eindeutige Route fuer Navigation
 */
sealed class Screen(val route: String) {
    
    // MARK: - Bottom Navigation Screens
    
    /**
     * Home Screen - Uebersicht mit letzten Notizen und Quick Actions.
     */
    data object Home : Screen("home")
    
    /**
     * Notes Screen - Liste aller Notizen mit Suche und Filter.
     * Wird ueber Bottom Tab erreicht (ohne Back-Button).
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
     * Splash Screen - Logo und App-Name beim Start.
     */
    data object Splash : Screen("splash")
    
    /**
     * Onboarding Screen - Mood-Auswahl beim ersten Start.
     */
    data object Onboarding : Screen("onboarding")
    
    /**
     * Quick Capture Screen - Schnelle Notiz-Erstellung.
     */
    data object QuickCapture : Screen("quick_capture")
    
    /**
     * Notes von Home - Liste aller Notizen MIT Back-Button.
     * Wird ueber "Alle anzeigen" auf Home erreicht.
     */
    data object NotesFromHome : Screen("notes_from_home")
    
    /**
     * Note Detail Screen - Notiz anzeigen/bearbeiten.
     *
     * @param noteId ID der Notiz (0 fuer neue Notiz)
     */
    data object NoteDetail : Screen("note_detail/{noteId}") {
        fun createRoute(noteId: Long): String = "note_detail/$noteId"
        const val ARG_NOTE_ID = "noteId"
    }
    
    /**
     * Tag Notes Screen - Notizen fuer einen bestimmten Tag.
     *
     * @param tagId ID des Tags
     */
    data object TagNotes : Screen("tag_notes/{tagId}") {
        fun createRoute(tagId: Long): String = "tag_notes/$tagId"
        const val ARG_TAG_ID = "tagId"
    }

    data object CompletedNotes : Screen("completed_notes")
    
    /**
     * Calendar Screen - Kalender-Dashboard mit Statistiken.
     */
    data object Calendar : Screen("calendar")
}

// MARK: - Bottom Navigation Item
/**
 * Datenklasse fuer Bottom Navigation Items.
 *
 * @property screen Der zugehoerige Screen
 * @property label Anzeige-Label
 * @property selectedIcon Icon wenn ausgewaehlt
 * @property unselectedIcon Icon wenn nicht ausgewaehlt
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
 * Prueft ob ein Screen zur Bottom Navigation gehoert.
 */
fun Screen.isBottomNavScreen(): Boolean {
    return this in listOf(Screen.Home, Screen.Notes, Screen.Reminders, Screen.Settings)
}

/**
 * Prueft ob eine Route zur Bottom Navigation gehoert.
 * NotesFromHome zeigt auch die Bottom Bar, aber mit Back-Button.
 */
fun String.isBottomNavRoute(): Boolean {
    return this in listOf(
        Screen.Home.route,
        Screen.Notes.route,
        Screen.NotesFromHome.route,
        Screen.Reminders.route,
        Screen.Settings.route
    )
}
