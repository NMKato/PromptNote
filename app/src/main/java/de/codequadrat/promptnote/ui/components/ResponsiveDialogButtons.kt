/**
 * ResponsiveDialogButtons.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 22.01.26
 *
 * Beschreibung: Wiederverwendbare Button-Komponenten für Dialoge.
 * Smart Layout: Horizontal wenn Platz, vertikal bei kleinen Bildschirmen.
 * Kein Textumbruch - Text wird auf eine Zeile beschränkt.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.ui.theme.GlassError
import de.codequadrat.promptnote.ui.theme.GlassPrimary

// MARK: - Constants

/**
 * Bildschirmbreite unter der Buttons vertikal angeordnet werden.
 */
private const val VERTICAL_LAYOUT_THRESHOLD_DP = 360

/**
 * Minimale Button-Breite.
 */
private val MIN_BUTTON_WIDTH = 100.dp

/**
 * Maximale Button-Breite.
 */
private val MAX_BUTTON_WIDTH = 180.dp

/**
 * Standard Button-Höhe.
 */
private val BUTTON_HEIGHT = 48.dp

// MARK: - ResponsiveDialogButtons
/**
 * Responsive Button-Leiste für Dialoge.
 * Wechselt automatisch zwischen horizontal und vertikal je nach Bildschirmbreite.
 *
 * @param confirmText Text für den Bestätigungs-Button
 * @param dismissText Text für den Abbrechen-Button
 * @param onConfirm Callback für Bestätigung
 * @param onDismiss Callback für Abbrechen
 * @param confirmIcon Optionales Icon für Bestätigung
 * @param dismissIcon Optionales Icon für Abbrechen
 * @param confirmColor Farbe des Bestätigungs-Buttons
 * @param isDestructive Ob die Aktion destruktiv ist (z.B. Löschen)
 * @param confirmEnabled Ob der Bestätigungs-Button aktiviert ist
 * @param modifier Modifier für die Button-Leiste
 */
@Composable
fun ResponsiveDialogButtons(
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmIcon: ImageVector? = null,
    dismissIcon: ImageVector? = null,
    confirmColor: Color = GlassPrimary,
    isDestructive: Boolean = false,
    confirmEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    
    // Entscheide ob vertikal oder horizontal
    val useVerticalLayout = screenWidth < VERTICAL_LAYOUT_THRESHOLD_DP
    
    // Tatsächliche Farbe (rot für destruktive Aktionen)
    val actualConfirmColor = if (isDestructive) GlassError else confirmColor
    
    if (useVerticalLayout) {
        // Vertikales Layout für kleine Bildschirme
        Column(
            modifier = modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Confirm Button (oben, prominenter)
            ResponsiveButton(
                text = confirmText,
                onClick = onConfirm,
                icon = confirmIcon,
                color = actualConfirmColor,
                isPrimary = true,
                enabled = confirmEnabled,
                modifier = Modifier.fillMaxWidth()
            )
            
            // Dismiss Button (unten)
            ResponsiveButton(
                text = dismissText,
                onClick = onDismiss,
                icon = dismissIcon,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                isPrimary = false,
                enabled = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else {
        // Horizontales Layout für normale Bildschirme
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Dismiss Button (links)
            ResponsiveButton(
                text = dismissText,
                onClick = onDismiss,
                icon = dismissIcon,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                isPrimary = false,
                enabled = true,
                modifier = Modifier.weight(1f)
            )
            
            // Confirm Button (rechts)
            ResponsiveButton(
                text = confirmText,
                onClick = onConfirm,
                icon = confirmIcon,
                color = actualConfirmColor,
                isPrimary = true,
                enabled = confirmEnabled,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// MARK: - ResponsiveButton
/**
 * Einzelner responsiver Button.
 * Text wird NICHT umgebrochen.
 */
@Composable
private fun ResponsiveButton(
    text: String,
    onClick: () -> Unit,
    icon: ImageVector?,
    color: Color,
    isPrimary: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (isPrimary) {
        // Filled Button für primäre Aktion
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier
                .height(BUTTON_HEIGHT)
                .widthIn(min = MIN_BUTTON_WIDTH, max = MAX_BUTTON_WIDTH),
            colors = ButtonDefaults.buttonColors(
                containerColor = color,
                contentColor = Color.White,
                disabledContainerColor = color.copy(alpha = 0.5f),
                disabledContentColor = Color.White.copy(alpha = 0.7f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            ButtonContent(
                text = text,
                icon = icon,
                color = Color.White
            )
        }
    } else {
        // Outlined Button für sekundäre Aktion
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier
                .height(BUTTON_HEIGHT)
                .widthIn(min = MIN_BUTTON_WIDTH, max = MAX_BUTTON_WIDTH),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = color
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            ButtonContent(
                text = text,
                icon = icon,
                color = color
            )
        }
    }
}

// MARK: - ButtonContent
/**
 * Innerer Content eines Buttons (Icon + Text).
 * Text wird auf eine Zeile beschränkt.
 */
@Composable
private fun ButtonContent(
    text: String,
    icon: ImageVector?,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = color
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        
        Text(
            text = text,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// MARK: - AlertDialogButtons
/**
 * Vereinfachte Button-Komponente für Material AlertDialogs.
 * Verwendet TextButtons wie vom Material Design empfohlen.
 *
 * @param confirmText Text für Bestätigung
 * @param dismissText Text für Abbrechen
 * @param onConfirm Callback für Bestätigung
 * @param onDismiss Callback für Abbrechen
 * @param isDestructive Ob die Aktion destruktiv ist
 * @param confirmEnabled Ob Bestätigung aktiviert ist
 */
@Composable
fun AlertDialogTextButtons(
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = false,
    confirmEnabled: Boolean = true
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val useVerticalLayout = screenWidth < VERTICAL_LAYOUT_THRESHOLD_DP
    
    val confirmColor = if (isDestructive) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }
    
    if (useVerticalLayout) {
        // Vertikal für kleine Bildschirme
        Column(
            horizontalAlignment = Alignment.End
        ) {
            TextButton(
                onClick = onConfirm,
                enabled = confirmEnabled
            ) {
                Text(
                    text = confirmText,
                    color = if (confirmEnabled) confirmColor else confirmColor.copy(alpha = 0.5f),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            TextButton(onClick = onDismiss) {
                Text(
                    text = dismissText,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    } else {
        // Horizontal (Standard)
        Row {
            TextButton(onClick = onDismiss) {
                Text(
                    text = dismissText,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            TextButton(
                onClick = onConfirm,
                enabled = confirmEnabled
            ) {
                Text(
                    text = confirmText,
                    color = if (confirmEnabled) confirmColor else confirmColor.copy(alpha = 0.5f),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// MARK: - Preset Buttons

/**
 * Vordefinierte Löschen-Bestätigung Buttons.
 */
@Composable
fun DeleteConfirmButtons(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    ResponsiveDialogButtons(
        confirmText = "Löschen",
        dismissText = "Abbrechen",
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        confirmIcon = Icons.Default.Delete,
        dismissIcon = Icons.Default.Close,
        isDestructive = true,
        modifier = modifier
    )
}

/**
 * Vordefinierte Senden/Abbrechen Buttons.
 */
@Composable
fun SendCancelButtons(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    ResponsiveDialogButtons(
        confirmText = "Senden",
        dismissText = "Abbrechen",
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        confirmIcon = Icons.Default.Check,
        dismissIcon = Icons.Default.Close,
        confirmEnabled = confirmEnabled,
        modifier = modifier
    )
}

/**
 * Vordefinierte Speichern/Abbrechen Buttons.
 */
@Composable
fun SaveCancelButtons(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    ResponsiveDialogButtons(
        confirmText = "Speichern",
        dismissText = "Abbrechen",
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        confirmIcon = Icons.Default.Check,
        dismissIcon = Icons.Default.Close,
        confirmEnabled = confirmEnabled,
        modifier = modifier
    )
}
