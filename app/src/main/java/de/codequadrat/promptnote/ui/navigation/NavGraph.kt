/**
 * NavGraph.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 * Updated: 20.01.26 - Screen Transitions mit AnimationTokens (T-019)
 * Updated: 21.01.26 - Settings Screen + NotesFromHome Route (Bug-Fix)
 * Updated: 21.01.26 - AI Suggestions Support
 *
 * Beschreibung: Navigation Graph mit animierten Screen-Transitions.
 * Fade + Slide kombiniert fuer professionelles Gefuehl.
 * Optimiert fuer 60fps.
 */

package de.codequadrat.promptnote.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import de.codequadrat.promptnote.ui.screens.completed.components.CompletedNotesScreen
import de.codequadrat.promptnote.ui.screens.completed.components.CompletedNotesViewModel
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
import de.codequadrat.promptnote.ui.screens.reminder.ReminderScreen
import de.codequadrat.promptnote.ui.screens.reminder.ReminderViewModel
import de.codequadrat.promptnote.ui.screens.settings.SettingsScreen
import de.codequadrat.promptnote.ui.screens.settings.SettingsViewModel
import de.codequadrat.promptnote.ui.screens.splash.SplashScreen
import de.codequadrat.promptnote.ui.screens.calendar.CalendarScreen
import de.codequadrat.promptnote.ui.screens.calendar.CalendarViewModel
import de.codequadrat.promptnote.ui.theme.AnimationDuration
import de.codequadrat.promptnote.ui.theme.AnimationEasing

// =============================================================================
// MARK: - ANIMATION CONSTANTS
// =============================================================================

private val TRANSITION_DURATION = AnimationDuration.medium
private val TRANSITION_DURATION_FAST = AnimationDuration.fast
private const val SLIDE_OFFSET = 100

// =============================================================================
// MARK: - ENTER TRANSITIONS
// =============================================================================

/** Fade + Slide von rechts (Standard Navigation vorwaerts) */
private fun enterSlideFromRight(): EnterTransition {
    return fadeIn(
        animationSpec = tween(
            durationMillis = TRANSITION_DURATION,
            easing = AnimationEasing.EmphasizedDecelerate
        )
    ) + slideInHorizontally(
        animationSpec = tween(
            durationMillis = TRANSITION_DURATION,
            easing = AnimationEasing.EmphasizedDecelerate
        ),
        initialOffsetX = { SLIDE_OFFSET }
    )
}

/** Fade + Slide von links (Back Navigation) */
private fun enterSlideFromLeft(): EnterTransition {
    return fadeIn(
        animationSpec = tween(
            durationMillis = TRANSITION_DURATION,
            easing = AnimationEasing.EmphasizedDecelerate
        )
    ) + slideInHorizontally(
        animationSpec = tween(
            durationMillis = TRANSITION_DURATION,
            easing = AnimationEasing.EmphasizedDecelerate
        ),
        initialOffsetX = { -SLIDE_OFFSET }
    )
}

/** Fade + Slide von unten (Modal/Sheet/QuickCapture) */
private fun enterSlideFromBottom(): EnterTransition {
    return fadeIn(
        animationSpec = tween(
            durationMillis = TRANSITION_DURATION,
            easing = AnimationEasing.EmphasizedDecelerate
        )
    ) + slideInVertically(
        animationSpec = tween(
            durationMillis = TRANSITION_DURATION,
            easing = AnimationEasing.EmphasizedDecelerate
        ),
        initialOffsetY = { SLIDE_OFFSET }
    )
}

/** Nur Fade (Tab-Wechsel in BottomNav) */
private fun enterFadeOnly(): EnterTransition {
    return fadeIn(
        animationSpec = tween(
            durationMillis = TRANSITION_DURATION_FAST,
            easing = AnimationEasing.Standard
        )
    )
}

// =============================================================================
// MARK: - EXIT TRANSITIONS
// =============================================================================

/** Fade + Slide nach links (Standard Navigation vorwaerts) */
private fun exitSlideToLeft(): ExitTransition {
    return fadeOut(
        animationSpec = tween(
            durationMillis = TRANSITION_DURATION,
            easing = AnimationEasing.EmphasizedAccelerate
        )
    ) + slideOutHorizontally(
        animationSpec = tween(
            durationMillis = TRANSITION_DURATION,
            easing = AnimationEasing.EmphasizedAccelerate
        ),
        targetOffsetX = { -SLIDE_OFFSET }
    )
}

/** Fade + Slide nach rechts (Back Navigation) */
private fun exitSlideToRight(): ExitTransition {
    return fadeOut(
        animationSpec = tween(
            durationMillis = TRANSITION_DURATION,
            easing = AnimationEasing.EmphasizedAccelerate
        )
    ) + slideOutHorizontally(
        animationSpec = tween(
            durationMillis = TRANSITION_DURATION,
            easing = AnimationEasing.EmphasizedAccelerate
        ),
        targetOffsetX = { SLIDE_OFFSET }
    )
}

/** Fade + Slide nach unten (Modal/Sheet schliessen) */
private fun exitSlideToBottom(): ExitTransition {
    return fadeOut(
        animationSpec = tween(
            durationMillis = TRANSITION_DURATION,
            easing = AnimationEasing.EmphasizedAccelerate
        )
    ) + slideOutVertically(
        animationSpec = tween(
            durationMillis = TRANSITION_DURATION,
            easing = AnimationEasing.EmphasizedAccelerate
        ),
        targetOffsetY = { SLIDE_OFFSET }
    )
}

/** Nur Fade (Tab-Wechsel in BottomNav) */
private fun exitFadeOnly(): ExitTransition {
    return fadeOut(
        animationSpec = tween(
            durationMillis = TRANSITION_DURATION_FAST,
            easing = AnimationEasing.Standard
        )
    )
}

// =============================================================================
// MARK: - NAV GRAPH
// =============================================================================

/**
 * Navigation Graph mit animierten Screen-Transitions.
 *
 * Transitions:
 * - Standard: Fade + Slide horizontal (vorwaerts/zurueck)
 * - Bottom Tabs: Nur Fade (schnell, subtil)
 * - Modal/Sheet: Fade + Slide vertikal (von/nach unten)
 *
 * @param navController NavHostController fuer Navigation
 * @param startDestination Start-Screen (Home oder Onboarding)
 * @param modifier Optionaler Modifier
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    // MARK: - Dependencies
    
    val context = LocalContext.current
    val userPreferencesDataStore = remember { UserPreferencesDataStore.getInstance(context) }
    val database = remember { PromptNoteDatabase.getInstance(context) }

    val noteRepository = remember {
        NoteRepositoryImpl(
            context = context.applicationContext,
            noteDao = database.noteDao(),
            tagDao = database.tagDao()
        )
    }
    
    val tagRepository = remember {
        TagRepositoryImpl(database.tagDao())
    }

    // MARK: - NavHost
    
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        // Default Transitions fuer alle Screens
        enterTransition = { enterSlideFromRight() },
        exitTransition = { exitSlideToLeft() },
        popEnterTransition = { enterSlideFromLeft() },
        popExitTransition = { exitSlideToRight() }
    ) {

        // =================================================================
        // MARK: - Splash Screen (Fade only)
        // =================================================================
        
        composable(
            route = Screen.Splash.route,
            enterTransition = { enterFadeOnly() },
            exitTransition = { exitFadeOnly() }
        ) {
            // Hole Onboarding-Status aus DataStore
            val hasCompletedOnboarding by userPreferencesDataStore
                .hasCompletedOnboarding
                .collectAsState(initial = null)
            
            SplashScreen(
                onSplashComplete = {
                    // Navigiere basierend auf Onboarding-Status
                    val destination = if (hasCompletedOnboarding == true) {
                        Screen.Home.route
                    } else {
                        Screen.Onboarding.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                splashDuration = 3000L
            )
        }

        // =================================================================
        // MARK: - Onboarding (Slide von unten - erstes Erscheinen)
        // =================================================================
        
        composable(
            route = Screen.Onboarding.route,
            enterTransition = { enterSlideFromBottom() },
            exitTransition = { exitFadeOnly() }
        ) {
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

        // =================================================================
        // MARK: - Bottom Navigation Screens (Fade only - schneller Wechsel)
        // =================================================================
        
        composable(
            route = Screen.Home.route,
            enterTransition = { enterFadeOnly() },
            exitTransition = { exitFadeOnly() },
            popEnterTransition = { enterFadeOnly() },
            popExitTransition = { exitFadeOnly() }
        ) {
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
                    // Navigiere zu NotesFromHome (mit Back-Button)
                    navController.navigate(Screen.NotesFromHome.route)
                },
                onCompletedClick = {
                    // Navigiere zu CompletedNotes
                    navController.navigate(Screen.CompletedNotes.route)
                },
                onCalendarClick = {
                    // Navigiere zu Calendar
                    navController.navigate(Screen.Calendar.route)
                }
            )
        }

        // Notes ueber Bottom Tab (ohne Back-Button)
        composable(
            route = Screen.Notes.route,
            enterTransition = { enterFadeOnly() },
            exitTransition = { exitFadeOnly() },
            popEnterTransition = { enterFadeOnly() },
            popExitTransition = { exitFadeOnly() }
        ) {
            val viewModel: NotesListViewModel = viewModel(
                factory = NotesListViewModel.provideFactory(noteRepository)
            )

            NotesListScreen(
                viewModel = viewModel,
                onNoteClick = { noteId ->
                    navController.navigate(Screen.NoteDetail.createRoute(noteId))
                },
                onNavigateBack = null  // Kein Back-Button bei Tab-Navigation
            )
        }
        
        // Notes von Home "Alle anzeigen" (MIT Back-Button)
        composable(
            route = Screen.NotesFromHome.route,
            enterTransition = { enterSlideFromRight() },
            exitTransition = { exitSlideToLeft() },
            popEnterTransition = { enterSlideFromLeft() },
            popExitTransition = { exitSlideToRight() }
        ) {
            val viewModel: NotesListViewModel = viewModel(
                factory = NotesListViewModel.provideFactory(noteRepository)
            )

            NotesListScreen(
                viewModel = viewModel,
                onNoteClick = { noteId ->
                    navController.navigate(Screen.NoteDetail.createRoute(noteId))
                },
                onNavigateBack = { navController.popBackStack() }  // Back zu Home
            )
        }

        composable(
            route = Screen.Reminders.route,
            enterTransition = { enterFadeOnly() },
            exitTransition = { exitFadeOnly() },
            popEnterTransition = { enterFadeOnly() },
            popExitTransition = { exitFadeOnly() }
        ) {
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

        composable(
            route = Screen.Settings.route,
            enterTransition = { enterFadeOnly() },
            exitTransition = { exitFadeOnly() },
            popEnterTransition = { enterFadeOnly() },
            popExitTransition = { exitFadeOnly() }
        ) {
            val viewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.provideFactory(userPreferencesDataStore)
            )

            SettingsScreen(
                viewModel = viewModel
            )
        }

        // =================================================================
        // MARK: - Full Screen Destinations (Slide Transitions)
        // =================================================================

        // QuickCapture: Slide von unten (Modal-Stil)
        composable(
            route = Screen.QuickCapture.route,
            enterTransition = { enterSlideFromBottom() },
            exitTransition = { exitSlideToBottom() },
            popEnterTransition = { enterSlideFromBottom() },
            popExitTransition = { exitSlideToBottom() }
        ) {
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
                }
            )
        }

        // NoteDetail: Slide horizontal (Standard-Navigation)
        composable(
            route = Screen.NoteDetail.route,
            arguments = listOf(
                navArgument(Screen.NoteDetail.ARG_NOTE_ID) {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            ),
            enterTransition = { enterSlideFromRight() },
            exitTransition = { exitSlideToLeft() },
            popEnterTransition = { enterSlideFromLeft() },
            popExitTransition = { exitSlideToRight() }
        ) {
            val viewModel: NoteDetailViewModel = viewModel(
                factory = NoteDetailViewModel.provideFactory(
                    noteRepository = noteRepository,
                    tagRepository = tagRepository,
                    userPreferencesDataStore = userPreferencesDataStore,
                    context = context.applicationContext
                )
            )

            NoteDetailScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // TagNotes: Slide horizontal (Standard-Navigation)
        composable(
            route = Screen.TagNotes.route,
            arguments = listOf(
                navArgument(Screen.TagNotes.ARG_TAG_ID) {
                    type = NavType.LongType
                }
            ),
            enterTransition = { enterSlideFromRight() },
            exitTransition = { exitSlideToLeft() },
            popEnterTransition = { enterSlideFromLeft() },
            popExitTransition = { exitSlideToRight() }
        ) { backStackEntry ->
            val tagId = backStackEntry.arguments?.getLong(Screen.TagNotes.ARG_TAG_ID) ?: 0L

            PlaceholderScreen(
                title = "Tag #$tagId",
                subtitle = "Notizen mit diesem Tag"
            )
        }

        composable(
            route = Screen.CompletedNotes.route,
            enterTransition = { enterSlideFromRight() },
            exitTransition = { exitSlideToLeft() },
            popEnterTransition = { enterSlideFromLeft() },
            popExitTransition = { exitSlideToRight() }
        ) {
            val viewModel: CompletedNotesViewModel = viewModel(
                factory = CompletedNotesViewModel.provideFactory(noteRepository)
            )

            CompletedNotesScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNoteClick = { noteId ->
                    navController.navigate(Screen.NoteDetail.createRoute(noteId))
                }
            )
        }

        // =================================================================
        // MARK: - Calendar Screen
        // =================================================================
        
        composable(
            route = Screen.Calendar.route,
            enterTransition = { enterSlideFromRight() },
            exitTransition = { exitSlideToLeft() },
            popEnterTransition = { enterSlideFromLeft() },
            popExitTransition = { exitSlideToRight() }
        ) {
            val viewModel: CalendarViewModel = viewModel(
                factory = CalendarViewModel.provideFactory(noteRepository)
            )

            CalendarScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNoteClick = { noteId ->
                    navController.navigate(Screen.NoteDetail.createRoute(noteId))
                }
            )
        }
    }
}

// =============================================================================
// MARK: - Placeholder Screen
// =============================================================================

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
        Column(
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
