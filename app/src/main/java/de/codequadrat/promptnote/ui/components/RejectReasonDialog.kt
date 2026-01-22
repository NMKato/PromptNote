/**
 * RejectReasonDialog.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 *
 * Beschreibung: Dialog zur Auswahl des Ablehnungsgrundes.
 * Wichtig fuer Learning Loop - versteht WARUM eine Suggestion abgelehnt wurde.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import de.codequadrat.promptnote.domain.model.RejectReasonCode
import de.codequadrat.promptnote.ui.theme.GlassError
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.GlassSurface

// MARK: - RejectReasonDialog
/**
 * Dialog zur Auswahl des Ablehnungsgrundes.
 *
 * @param onConfirm Callback mit ausgewaehltem Grund (oder null fuer "Ohne Grund")
 * @param onDismiss Callback wenn Dialog geschlossen wird
 */
@Composable
fun RejectReasonDialog(
    onConfirm: (RejectReasonCode?) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedReason by remember { mutableStateOf<RejectReasonCode?>(null) }
    
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp)),
            color = GlassSurface.darkBackground,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = GlassError
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Text(
                        text = "Warum passt der Vorschlag nicht?",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Dein Feedback hilft uns, bessere Vorschlaege zu machen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Reason Options
                RejectReasonCode.all.forEach { reason ->
                    ReasonOption(
                        reason = reason,
                        isSelected = selectedReason == reason,
                        onClick = { selectedReason = reason }
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Skip Button
                    TextButton(
                        onClick = { onConfirm(null) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Ohne Grund",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    // Confirm Button
                    TextButton(
                        onClick = { onConfirm(selectedReason) },
                        enabled = selectedReason != null,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = if (selectedReason != null) GlassPrimary 
                                   else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Bestaetigen",
                            color = if (selectedReason != null) GlassPrimary 
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    }
                }
            }
        }
    }
}

// MARK: - ReasonOption

@Composable
private fun ReasonOption(
    reason: RejectReasonCode,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = if (isSelected) {
            GlassPrimary.copy(alpha = 0.15f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)
        },
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = getIconForReason(reason),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (isSelected) GlassPrimary 
                       else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Text(
                text = reason.displayName,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) MaterialTheme.colorScheme.onSurface 
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                modifier = Modifier.weight(1f)
            )
            
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = GlassPrimary,
                    unselectedColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            )
        }
    }
}

// MARK: - Icon Helper

private fun getIconForReason(reason: RejectReasonCode): ImageVector {
    return when (reason) {
        RejectReasonCode.TOO_LONG -> Icons.Default.AccessTime
        RejectReasonCode.TOO_HARD -> Icons.Default.Help
        RejectReasonCode.NOT_RELEVANT -> Icons.Default.Close
        RejectReasonCode.WRONG_MOOD -> Icons.Default.Mood
        RejectReasonCode.DUPLICATE -> Icons.Default.Repeat
        RejectReasonCode.OTHER -> Icons.Default.MoreHoriz
    }
}
