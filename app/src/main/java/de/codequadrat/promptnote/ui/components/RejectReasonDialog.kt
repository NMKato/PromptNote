/**
 * RejectReasonDialog.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 * Updated: 22.01.26 - Ultra Thin Glass Design mit hohem Kontrast
 *
 * Beschreibung: Dialog zur Auswahl des Ablehnungsgrundes.
 * Wichtig fuer Learning Loop - versteht WARUM eine Suggestion abgelehnt wurde.
 * Design: Ultra Thin Glass mit Light/Dark Mode Support.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import de.codequadrat.promptnote.domain.model.RejectReasonCode
import de.codequadrat.promptnote.ui.theme.GlassError
import de.codequadrat.promptnote.ui.theme.GlassPrimary

// MARK: - RejectReasonDialog
/**
 * Dialog zur Auswahl des Ablehnungsgrundes.
 * Ultra Thin Glass Design mit Light/Dark Mode Support.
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
    val isDarkTheme = isSystemInDarkTheme()
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val useVerticalLayout = screenWidth < 360
    
    // Farben fuer hohen Kontrast - Light/Dark Mode
    val dialogBackground = if (isDarkTheme) {
        Color(0xFF1A1F2E) // Dunkles Blau-Grau
    } else {
        Color(0xFFFFFFFF) // Weiss
    }
    
    val optionBackground = if (isDarkTheme) {
        Color(0xFF252B3B) // Etwas heller als Dialog
    } else {
        Color(0xFFF5F7FA) // Helles Grau
    }
    
    val optionSelectedBackground = if (isDarkTheme) {
        GlassError.copy(alpha = 0.15f)
    } else {
        GlassError.copy(alpha = 0.1f)
    }
    
    val textPrimary = if (isDarkTheme) Color.White else Color(0xFF1A1F2E)
    val textSecondary = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else Color(0xFF64748B)
    val borderColor = if (isDarkTheme) Color.White.copy(alpha = 0.1f) else Color(0xFFE2E8F0)
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(28.dp))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            borderColor,
                            borderColor.copy(alpha = 0.5f)
                        )
                    ),
                    shape = RoundedCornerShape(28.dp)
                ),
            color = dialogBackground,
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // MARK: - Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Icon
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        GlassError.copy(alpha = 0.3f),
                                        GlassError.copy(alpha = 0.1f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = GlassError.copy(alpha = 0.3f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp),
                            tint = GlassError
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Column {
                        Text(
                            text = "Warum passt es nicht?",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        
                        Text(
                            text = "Dein Feedback verbessert die Vorschläge",
                            style = MaterialTheme.typography.bodySmall,
                            color = textSecondary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // MARK: - Reason Options
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RejectReasonCode.all.forEach { reason ->
                        ReasonOptionStyled(
                            reason = reason,
                            isSelected = selectedReason == reason,
                            onClick = { selectedReason = reason },
                            isDarkTheme = isDarkTheme,
                            optionBackground = optionBackground,
                            optionSelectedBackground = optionSelectedBackground,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            borderColor = borderColor
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // MARK: - Action Buttons (Responsive)
                if (useVerticalLayout) {
                    // Vertikales Layout für kleine Bildschirme
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Confirm Button (oben)
                        Button(
                            onClick = { onConfirm(selectedReason) },
                            enabled = selectedReason != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GlassError,
                                contentColor = Color.White,
                                disabledContainerColor = GlassError.copy(alpha = 0.3f),
                                disabledContentColor = Color.White.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Bestätigen",
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        
                        // Skip Button
                        OutlinedButton(
                            onClick = { onConfirm(null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = textSecondary
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Ohne Grund ablehnen",
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    // Horizontales Layout (Standard)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Skip Button
                        OutlinedButton(
                            onClick = { onConfirm(null) },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = textSecondary
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Ohne Grund",
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        
                        // Confirm Button
                        Button(
                            onClick = { onConfirm(selectedReason) },
                            enabled = selectedReason != null,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GlassError,
                                contentColor = Color.White,
                                disabledContainerColor = GlassError.copy(alpha = 0.3f),
                                disabledContentColor = Color.White.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Bestätigen",
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// MARK: - ReasonOptionStyled
/**
 * Einzelne Auswahl-Option mit Ultra Thin Glass Design.
 */
@Composable
private fun ReasonOptionStyled(
    reason: RejectReasonCode,
    isSelected: Boolean,
    onClick: () -> Unit,
    isDarkTheme: Boolean,
    optionBackground: Color,
    optionSelectedBackground: Color,
    textPrimary: Color,
    textSecondary: Color,
    borderColor: Color
) {
    val backgroundColor = if (isSelected) optionSelectedBackground else optionBackground
    val iconColor = if (isSelected) GlassError else textSecondary
    val textColor = if (isSelected) textPrimary else textPrimary.copy(alpha = 0.85f)
    val currentBorderColor = if (isSelected) {
        GlassError.copy(alpha = 0.5f)
    } else {
        borderColor
    }
    
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = currentBorderColor,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick),
        color = backgroundColor,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected) GlassError.copy(alpha = 0.15f)
                        else if (isDarkTheme) Color.White.copy(alpha = 0.05f)
                        else Color(0xFF1A1F2E).copy(alpha = 0.05f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getIconForReason(reason),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = iconColor
                )
            }
            
            Spacer(modifier = Modifier.width(14.dp))
            
            // Text
            Text(
                text = reason.displayName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = textColor,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            
            // Radio Button
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = GlassError,
                    unselectedColor = textSecondary.copy(alpha = 0.5f)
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
