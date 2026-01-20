/**
 * NavGraph.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Navigation Graph für PromptNote.
 * Definiert alle Routes und Screen-Composables.
 *
 * ✅ Anpassung:
 * - NoteRepositoryImpl benötigt jetzt Context (für Reminder/AlarmManager)
 * - Reminder Screen ist eingebunden (T-017)
 */

package de.codequadrat.promptnote.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import de.codequadrat.promptnote.data.local.database.PromptNoteDatabase
import de.codequadrat.promptnote.data.local.datastore.UserPreferencesDataStore
import de.codequadrat.promptnote.data.repository.NoteRepositoryImpl
import de.codequadrat.promptnote.data.repository.TagRepositoryImpl
import de.codequadrat.promptnote.ui.screens.home.HomeScreen
import de.codequadrat.promptnote.ui.screens.home.HomeViewModel
import de.codequadrat.promptnote.ui.screens.notedetail.NoteDetailScreen
import de.codequadrat.promptnote.ui.screens.notedetail.NoteDetailViewModel
import de.codequadrat.promptnote.ui.screens.noteslist.NotesListScreen
import de.codequadrat.promptnote.ui.screens.noteslist.NotesListViewModel
import de.codequadrat.promptnote.ui.screens.onboarding.OnboardingScreen
import de.codequadrat.promptnote.ui.screens.onboarding.OnboardingViewModel
import de.codequadrat.promptnote.ui.screens.quickcapture.QuickCaptureScreen
import de.codequadrat.promptnote.ui.screens.quickcapture.QuickCaptureViewModel

// ✅ T-017: Reminder Screen + ViewModel
import de.codequadrat.promptnote.ui.screens.reminder.ReminderScreen
import de.codequadrat.promptnote.ui.screens.reminder.ReminderViewModel

// MARK: - NavGraph
/**
 * Navigation Graph für die gesamte App.
 *
 * @param navController NavHostController für Navigation
 * @param startDestination Start-Screen (Home oder Onboarding)
 * @param modifier Optionaler Modifier
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    // Dependencies
    val context = LocalContext.current
    val userPreferencesDataStore = remember { UserPreferencesDataStore.getInstance(context) }
    val database = remember { PromptNoteDatabase.getInstance(context) }

    // Repository braucht jetzt Context (fuer ReminderScheduler/AlarmManager)
    val noteRepository = remember {
        NoteRepositoryImpl(
            context = context.applicationContext,
            noteDao = database.noteDao(),
            tagDao = database.tagDao()
        )
    }
    
    // T-016: TagRepository
    val tagRepository = remember {
        TagRepositoryImpl(database.tagDao())
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {

        // MARK: - Onboarding

        composable(route = Screen.Onboarding.route) {
            val viewModel: OnboardingViewModel = viewModel(
                factory = OnboardingViewModel.provideFactory(userPreferencesDataStore)
            )

            OnboardingScreen(
                viewModel = viewModel,
                onOnboardingComplete = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // MARK: - Bottom Navigation Screens

        composable(route = Screen.Home.route) {
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.provideFactory(noteRepository, userPreferencesDataStore)
            )

            HomeScreen(
                viewModel = viewModel,
                onNoteClick = { noteId ->
                    navController.navigate(Screen.NoteDetail.createRoute(noteId))
                },
                onCreateNoteClick = {
                    navController.navigate(Screen.QuickCapture.route)
                },
                onSeeAllNotesClick = {
                    navController.navigate(Screen.Notes.route)
                }
            )
        }

        composable(route = Screen.Notes.route) {
            val viewModel: NotesListViewModel = viewModel(
                factory = NotesListViewModel.provideFactory(noteRepository)
            )

            NotesListScreen(
                viewModel = viewModel,
                onNoteClick = { noteId ->
                    navController.navigate(Screen.NoteDetail.createRoute(noteId))
                }
            )
        }

        // ✅ T-017: Reminders Screen (anstatt Placeholder)
        composable(route = Screen.Reminders.route) {
            val viewModel: ReminderViewModel = viewModel(
                factory = ReminderViewModel.provideFactory(noteRepository)
            )

            ReminderScreen(
                viewModel = viewModel,
                onNoteClick = { noteId ->
                    navController.navigate(Screen.NoteDetail.createRoute(noteId))
                }
            )
        }

        composable(route = Screen.Settings.route) {
            // Placeholder - wird später implementiert
            PlaceholderScreen(
                title = "Einstellungen",
                subtitle = "App-Konfiguration"
            )
        }

        // MARK: - Full Screen Destinations

        composable(route = Screen.QuickCapture.route) {
            val viewModel: QuickCaptureViewModel = viewModel(
                factory = QuickCaptureViewModel.provideFactory(noteRepository, userPreferencesDataStore)
            )

            QuickCaptureScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNoteSaved = { noteId ->
                    // Optional: Zur gespeicherten Notiz navigieren
                    // navController.navigate(Screen.NoteDetail.createRoute(noteId))
                }
            )
        }

        composable(
            route = Screen.NoteDetail.route,
            arguments = listOf(
                navArgument(Screen.NoteDetail.ARG_NOTE_ID) {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) {
            val viewModel: NoteDetailViewModel = viewModel(
                factory = NoteDetailViewModel.provideFactory(noteRepository, tagRepository)
            )

            NoteDetailScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.TagNotes.route,
            arguments = listOf(
                navArgument(Screen.TagNotes.ARG_TAG_ID) {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val tagId = backStackEntry.arguments?.getLong(Screen.TagNotes.ARG_TAG_ID) ?: 0L

            // Placeholder - wird später implementiert
            PlaceholderScreen(
                title = "Tag #$tagId",
                subtitle = "Notizen mit diesem Tag"
            )
        }
    }
}

// MARK: - Placeholder Screen
/**
 * Placeholder Screen für noch nicht implementierte Screens.
 * Wird durch echte Implementierungen ersetzt.
 */
@Composable
private fun PlaceholderScreen(
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.layout.Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = "Coming soon...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(top = 24.dp)
            )
        }
    }
}
