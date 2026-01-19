/**
 * MainActivity.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Haupt-Activity für PromptNote.
 * Setzt das Compose-Theme und die Navigation auf.
 */

package de.codequadrat.promptnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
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
 * Wird später durch NavHost ersetzt.
 */
@Composable
fun PromptNoteApp() {
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Text(
            text = "PromptNote - Setup erfolgreich! ✅",
            modifier = Modifier.padding(innerPadding),
            style = MaterialTheme.typography.headlineMedium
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
