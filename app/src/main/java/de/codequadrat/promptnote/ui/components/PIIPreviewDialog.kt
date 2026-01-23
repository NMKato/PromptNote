/**
 * PIIPreviewDialog.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 21.01.26
 * Updated: 22.01.26 - Responsive Buttons ohne Textumbruch
 *
 * Beschreibung: Dialog der zeigt was an die AI gesendet wird.
 * Transparenz für den User - zeigt anonymisierten Inhalt.
 * Ultra Thin Glass Design mit hohem Kontrast.
 */

package de.codequadrat.promptnote.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import de.codequadrat.promptnote.domain.model.AnonymizedDigest
import de.codequadrat.promptnote.domain.model.PIIMapping
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.GlassSuccess
import de.codequadrat.promptnote.ui.theme.GlassWarning
import de.codequadrat.promptnote.ui.theme.glassColors

// MARK: - PIIPreviewDialog
/**
 * Dialog der den anonymisierten Inhalt zeigt bevor er an AI gesendet wird.
 * Ultra Thin Glass Design mit hohem Kontrast.
 * Responsive Buttons ohne Textumbruch.
 *
 * @param digest Der anonymisierte Digest
 * @param piiMappings Liste der gefundenen PII-Ersetzungen
 * @param onConfirm Callback wenn User bestätigt
 * @param onCancel Callback wenn User abbricht
 */
@Composable
fun PIIPreviewDialog(
    digest: AnonymizedDigest,
    piiMappings: List<PIIMapping>,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val isDarkTheme = isSystemInDarkTheme()
    val glassTheme = MaterialTheme.glassColors
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val useVerticalLayout = screenWidth < 360
    
    // Farben fuer hohen Kontrast
    val dialogBackground = if (isDarkTheme) {
        Color(0xFF1A1F2E) // Dunkles Blau-Grau
    } else {
        Color(0xFFFFFFFF) // Weiss
    }
    
    val contentBackground = if (isDarkTheme) {
        Color(0xFF252B3B) // Etwas heller als Dialog
    } else {
        Color(0xFFF5F7FA) // Helles Grau
    }
    
    val textPrimary = if (isDarkTheme) Color.White else Color(0xFF1A1F2E)
    val textSecondary = if (isDarkTheme) Color.White.copy(alpha = 0.7f) else Color(0xFF64748B)
    val borderColor = if (isDarkTheme) Color.White.copy(alpha = 0.1f) else Color(0xFFE2E8F0)
    
    Dialog(
        onDismissRequest = onCancel,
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
                                        GlassPrimary.copy(alpha = 0.3f),
                                        GlassPrimary.copy(alpha = 0.1f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = GlassPrimary.copy(alpha = 0.3f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp),
                            tint = GlassPrimary
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Column {
                        Text(
                            text = "Was wird gesendet?",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        
                        Text(
                            text = "Vorschau des anonymisierten Inhalts",
                            style = MaterialTheme.typography.bodySmall,
                            color = textSecondary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // MARK: - PII Summary (wenn vorhanden)
                if (piiMappings.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = GlassSuccess.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                                tint = GlassSuccess
                            )
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            Column {
                                Text(
                                    text = "${piiMappings.size} persönliche Daten anonymisiert",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GlassSuccess
                                )
                                
                                val examples = piiMappings.take(3)
                                if (examples.isNotEmpty()) {
                                    Text(
                                        text = examples.joinToString(", ") { it.placeholder },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = textSecondary,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                // MARK: - Anonymized Content Section
                Text(
                    text = "Anonymisierter Inhalt",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = textSecondary
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                // Content Box mit hohem Kontrast
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .border(
                            width = 1.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(14.dp)
                        ),
                    color = contentBackground,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Title
                        digest.anonymizedTitle?.let { title ->
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        
                        // Body
                        Text(
                            text = digest.anonymizedBody.take(400) + 
                                if (digest.anonymizedBody.length > 400) "..." else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = textPrimary.copy(alpha = 0.85f),
                            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.3f
                        )
                        
                        // Key Points
                        if (digest.keyPoints.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            
                            Text(
                                text = "Erkannte Punkte:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = textSecondary
                            )
                            
                            Spacer(modifier = Modifier.height(6.dp))
                            
                            digest.keyPoints.take(3).forEach { point ->
                                Text(
                                    text = "• $point",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = textPrimary.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // MARK: - Metadata Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetadataChipStyled(
                        label = "${digest.wordCount} Wörter",
                        isDarkTheme = isDarkTheme
                    )
                    MetadataChipStyled(
                        label = "${digest.bulletCount} Bullets",
                        isDarkTheme = isDarkTheme
                    )
                    MetadataChipStyled(
                        label = "Mood: ${digest.mood.displayName}",
                        isDarkTheme = isDarkTheme
                    )
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // MARK: - Privacy Notice
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = GlassWarning.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = GlassWarning
                        )
                        
                        Spacer(modifier = Modifier.width(10.dp))
                        
                        Text(
                            text = "Nur der anonymisierte Inhalt wird an OpenAI gesendet. " +
                                "Originale persönliche Daten verlassen niemals dein Gerät.",
                            style = MaterialTheme.typography.bodySmall,
                            color = textPrimary.copy(alpha = 0.8f),
                            lineHeight = MaterialTheme.typography.bodySmall.lineHeight * 1.3f
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // MARK: - Action Buttons (Responsive Layout)
                if (useVerticalLayout) {
                    // Vertikales Layout für kleine Bildschirme
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Confirm Button (oben, prominenter)
                        Button(
                            onClick = onConfirm,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GlassPrimary,
                                contentColor = Color.White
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
                                text = "Senden",
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        
                        // Cancel Button
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = textPrimary
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Abbrechen",
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    // Horizontales Layout für normale Bildschirme
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Cancel Button
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = textPrimary
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Abbrechen",
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        
                        // Confirm Button
                        Button(
                            onClick = onConfirm,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GlassPrimary,
                                contentColor = Color.White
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
                                text = "Senden",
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

// MARK: - Metadata Chip

@Composable
private fun MetadataChipStyled(
    label: String,
    isDarkTheme: Boolean
) {
    val chipBackground = if (isDarkTheme) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0xFF1A1F2E).copy(alpha = 0.06f)
    }
    
    val chipText = if (isDarkTheme) {
        Color.White.copy(alpha = 0.7f)
    } else {
        Color(0xFF64748B)
    }
    
    Surface(
        color = chipBackground,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = chipText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
