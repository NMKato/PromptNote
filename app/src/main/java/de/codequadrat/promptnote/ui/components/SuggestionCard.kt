/**
 * SuggestionCard.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 * Updated: 22.01.26 - Fix: Vollständiger Prompt wird kopiert, scrollbare Preview
 *
 * Beschreibung: Wiederverwendbare UI-Komponente für AI Suggestions.
 * Design: Weiße Card mit farbigem linken Streifen (volle Höhe).
 * Features: Löschen-Button, Accept/Reject Aktionen, Prompt kopieren.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.codequadrat.promptnote.domain.model.Suggestion
import de.codequadrat.promptnote.domain.model.SuggestionEffort
import de.codequadrat.promptnote.domain.model.SuggestionType
import de.codequadrat.promptnote.ui.theme.GlassError
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.GlassSuccess
import de.codequadrat.promptnote.ui.theme.MoodCreative
import de.codequadrat.promptnote.ui.theme.MoodFocused
import de.codequadrat.promptnote.ui.theme.MoodNeutral
import de.codequadrat.promptnote.ui.theme.MoodStressed

// MARK: - SuggestionCard
/**
 * Card-Komponente für eine AI Suggestion.
 * Design: Weiße Card mit farbigem linken Streifen (volle Höhe).
 * 
 * @param suggestion Die anzuzeigende Suggestion
 * @param onAccept Callback wenn User akzeptiert
 * @param onReject Callback wenn User ablehnt
 * @param onCopyPrompt Callback wenn User Prompt kopiert (erhält vollständigen promptText)
 * @param onDelete Callback wenn User löscht (optional)
 * @param modifier Modifier für die Card
 */
@Composable
fun SuggestionCard(
    suggestion: Suggestion,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onCopyPrompt: () -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    // Lösch-Bestätigungs-Dialog
    if (showDeleteDialog && onDelete != null) {
        DeleteSuggestionDialog(
            title = suggestion.title,
            onConfirm = {
                onDelete()
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
    
    val isDarkTheme = isSystemInDarkTheme()
    val typeColor = getColorForType(suggestion.type)
    val typeIcon = getIconForType(suggestion.type)
    val isProcessed = suggestion.isProcessed
    
    // Card Farben
    val cardBackground = if (isDarkTheme) Color(0xFF1E2433) else Color.White
    val textPrimary = if (isDarkTheme) Color.White else Color(0xFF1A1F2E)
    val textSecondary = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else Color(0xFF64748B)
    
    // Elevation Animation
    val elevation by animateDpAsState(
        targetValue = if (isExpanded) 8.dp else 4.dp,
        animationSpec = tween(200),
        label = "elevation"
    )
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(16.dp),
                ambientColor = typeColor.copy(alpha = 0.1f),
                spotColor = typeColor.copy(alpha = 0.2f)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(cardBackground)
            .animateContentSize(animationSpec = tween(200))
    ) {
        // IntrinsicSize.Min sorgt dafür dass Row die Höhe der Content-Column hat
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // MARK: - Farbiger linker Streifen (volle Höhe)
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                typeColor,
                                typeColor.copy(alpha = 0.7f)
                            )
                        )
                    )
            )
            
            // MARK: - Card Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Icon + Titel
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        // Modernes Icon
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(typeColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = typeIcon,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                                tint = typeColor
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        // Titel + Typ
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = suggestion.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isProcessed) textPrimary.copy(alpha = 0.5f) else textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = suggestion.type.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = typeColor
                                )
                                
                                Text(
                                    text = " • ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = textSecondary
                                )
                                
                                EffortBadge(effort = suggestion.effort)
                            }
                        }
                    }
                    
                    // Löschen + Expand Buttons
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Löschen Button (öffnet Dialog)
                        if (onDelete != null) {
                            IconButton(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Löschen",
                                    modifier = Modifier.size(18.dp),
                                    tint = GlassError.copy(alpha = 0.7f)
                                )
                            }
                        }
                        
                        // Expand Button
                        IconButton(
                            onClick = { isExpanded = !isExpanded },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (isExpanded) "Einklappen" else "Ausklappen",
                                tint = textSecondary
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Suggestion Text
                Text(
                    text = suggestion.suggestion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isProcessed) textPrimary.copy(alpha = 0.5f) else textPrimary
                )
                
                // Expanded Content
                if (isExpanded) {
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    if (suggestion.why.isNotBlank()) {
                        DetailRow(label = "Warum", value = suggestion.why, textSecondary = textSecondary, textPrimary = textPrimary)
                    }
                    
                    if (suggestion.nextStep.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        DetailRow(label = "Nächster Schritt", value = suggestion.nextStep, textSecondary = textSecondary, textPrimary = textPrimary)
                    }
                    
                    if (suggestion.promptText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        PromptPreview(
                            prompt = suggestion.promptText,
                            isDarkTheme = isDarkTheme,
                            textSecondary = textSecondary,
                            textPrimary = textPrimary
                        )
                    }
                }
                
                // Action Buttons
                Spacer(modifier = Modifier.height(16.dp))
                
                if (!isProcessed) {
                    // Alle Buttons für unverarbeitete Suggestions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ActionChip(
                            icon = Icons.Default.Close,
                            label = "Ablehnen",
                            color = GlassError,
                            onClick = onReject
                        )
                        
                        ActionChip(
                            icon = Icons.Default.ContentCopy,
                            label = "Prompt",
                            color = GlassPrimary,
                            onClick = onCopyPrompt
                        )
                        
                        ActionChip(
                            icon = Icons.Default.Check,
                            label = "Annehmen",
                            color = GlassSuccess,
                            onClick = onAccept
                        )
                    }
                } else {
                    // Status + Prompt Button für verarbeitete Suggestions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Status Badge
                        val (statusText, statusColor) = when {
                            suggestion.isAccepted -> Pair("✓ Angenommen", GlassSuccess)
                            suggestion.isRejected -> Pair("✗ Abgelehnt", GlassError)
                            else -> Pair("○ Ignoriert", textSecondary)
                        }
                        
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor.copy(alpha = 0.7f)
                        )
                        
                        // Prompt Button bleibt immer verfügbar
                        ActionChip(
                            icon = Icons.Default.ContentCopy,
                            label = "Prompt",
                            color = GlassPrimary,
                            onClick = onCopyPrompt
                        )
                    }
                }
            }
        }
    }
}

// MARK: - Helper Components

@Composable
private fun DetailRow(
    label: String,
    value: String,
    textSecondary: Color,
    textPrimary: Color
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = textSecondary
        )
        
        Spacer(modifier = Modifier.height(2.dp))
        
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = textPrimary.copy(alpha = 0.8f)
        )
    }
}

/**
 * Scrollbare Prompt-Vorschau mit vollständigem Text.
 * V2.1: Zeigt den kompletten Prompt in einem scrollbaren Bereich.
 */
@Composable
private fun PromptPreview(
    prompt: String,
    isDarkTheme: Boolean,
    textSecondary: Color,
    textPrimary: Color
) {
    val scrollState = rememberScrollState()
    
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LLM Prompt",
                style = MaterialTheme.typography.labelSmall,
                color = textSecondary
            )
            
            // Zeichen-Zähler
            Text(
                text = "${prompt.length} Zeichen",
                style = MaterialTheme.typography.labelSmall,
                color = textSecondary.copy(alpha = 0.6f)
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Scrollbarer Prompt-Bereich mit max. Höhe
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 200.dp) // Maximale Höhe, scrollbar wenn mehr
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (isDarkTheme) Color.Black.copy(alpha = 0.3f) 
                    else Color(0xFFF1F5F9)
                )
                .padding(12.dp)
        ) {
            Text(
                text = prompt, // VOLLSTÄNDIGER Prompt, nicht mehr abgeschnitten!
                style = MaterialTheme.typography.bodySmall,
                color = textPrimary.copy(alpha = 0.85f),
                modifier = Modifier.verticalScroll(scrollState)
            )
        }
        
        // Scroll-Hinweis wenn Prompt lang ist
        if (prompt.length > 400) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "↕ Scrollen für mehr",
                style = MaterialTheme.typography.labelSmall,
                color = textSecondary.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun EffortBadge(effort: SuggestionEffort) {
    val (color, text) = when (effort) {
        SuggestionEffort.SMALL -> Pair(GlassSuccess, "S")
        SuggestionEffort.MEDIUM -> Pair(MoodCreative, "M")
        SuggestionEffort.LARGE -> Pair(MoodStressed, "L")
    }
    
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun ActionChip(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.1f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(14.dp),
            tint = color
        )
        
        Spacer(modifier = Modifier.width(4.dp))
        
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// MARK: - Icon Helper

private fun getIconForType(type: SuggestionType): ImageVector {
    return when (type) {
        SuggestionType.LOW_EFFORT_WIN -> Icons.Outlined.Speed
        SuggestionType.SPLIT_TASK -> Icons.Outlined.ViewList
        SuggestionType.PLAN_STEPS -> Icons.Outlined.ListAlt
        SuggestionType.CREATIVE_TWIST -> Icons.Outlined.Palette
        SuggestionType.TEMPLATE_APPLY -> Icons.Outlined.Lightbulb
        SuggestionType.ASK_CLARIFYING_QUESTION -> Icons.Outlined.QuestionAnswer
    }
}

// MARK: - Color Helper

private fun getColorForType(type: SuggestionType): Color {
    return when (type) {
        SuggestionType.LOW_EFFORT_WIN -> MoodStressed
        SuggestionType.SPLIT_TASK -> MoodFocused
        SuggestionType.PLAN_STEPS -> MoodFocused
        SuggestionType.CREATIVE_TWIST -> MoodCreative
        SuggestionType.TEMPLATE_APPLY -> MoodNeutral
        SuggestionType.ASK_CLARIFYING_QUESTION -> MoodNeutral
    }
}

// MARK: - DeleteSuggestionDialog
/**
 * Bestätigungs-Dialog zum Löschen einer einzelnen Suggestion.
 * Responsive Buttons ohne Textumbruch.
 */
@Composable
private fun DeleteSuggestionDialog(
    title: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val useVerticalLayout = screenWidth < 360
    
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                tint = GlassError,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Vorschlag löschen?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Text(
                text = "Möchtest du \"$title\" wirklich löschen?",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            if (useVerticalLayout) {
                // Vertikales Layout für kleine Bildschirme
                androidx.compose.foundation.layout.Column(
                    horizontalAlignment = androidx.compose.ui.Alignment.End
                ) {
                    androidx.compose.material3.TextButton(onClick = onConfirm) {
                        Text(
                            text = "Löschen",
                            color = GlassError,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    androidx.compose.material3.TextButton(onClick = onDismiss) {
                        Text(
                            text = "Abbrechen",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                androidx.compose.material3.TextButton(onClick = onConfirm) {
                    Text(
                        text = "Löschen",
                        color = GlassError,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        dismissButton = {
            // Nur bei horizontalem Layout
            if (!useVerticalLayout) {
                androidx.compose.material3.TextButton(onClick = onDismiss) {
                    Text(
                        text = "Abbrechen",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    )
}
