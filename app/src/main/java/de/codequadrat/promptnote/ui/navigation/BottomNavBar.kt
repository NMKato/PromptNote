/**
 * BottomNavBar.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 * Updated: 20.01.26 - Ultra Thin Glass Design
 *
 * Beschreibung: Bottom Navigation Bar fuer PromptNote.
 * Ultra Thin Glass Design mit Glow-Effekt.
 */

package de.codequadrat.promptnote.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import de.codequadrat.promptnote.ui.theme.GlassPrimary
import de.codequadrat.promptnote.ui.theme.PromptNoteTheme
import de.codequadrat.promptnote.ui.theme.glassColors

// MARK: - BottomNavBar
/**
 * Bottom Navigation Bar mit Glass Design.
 *
 * Features:
 * - 4 Tabs: Home, Notes, Reminders, Settings
 * - Glass-Effekt mit Glow
 * - Animierte Selektion
 *
 * @param navController NavController fuer Navigation
 * @param modifier Optionaler Modifier
 */
@Composable
fun BottomNavBar(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val glassTheme = MaterialTheme.glassColors
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues()
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            // Top border glow
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                ambientColor = glassTheme.glassGlow.copy(alpha = 0.1f),
                spotColor = glassTheme.glassGlow.copy(alpha = 0.05f)
            )
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            // Glass Background
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha * 0.9f),
                        glassTheme.glassBackground.copy(alpha = glassTheme.glassBackgroundAlpha)
                    )
                )
            )
            // Top border
            .border(
                width = 0.5.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha),
                        glassTheme.glassBorder.copy(alpha = glassTheme.glassBorderAlpha),
                        Color.Transparent
                    )
                ),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            )
            .padding(navBarPadding)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomNavItems.forEach { item ->
                val selected = currentDestination?.hierarchy?.any { 
                    it.route == item.screen.route 
                } == true
                
                GlassNavItem(
                    item = item,
                    selected = selected,
                    onClick = {
                        if (!selected) {
                            navController.navigate(item.screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    }
}

// MARK: - Glass Nav Item
/**
 * Einzelnes Navigation Item mit Glass Design.
 */
@Composable
private fun GlassNavItem(
    item: BottomNavItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    val glassTheme = MaterialTheme.glassColors
    
    val iconColor by animateColorAsState(
        targetValue = if (selected) GlassPrimary else glassTheme.iconDefault,
        label = "nav_icon_color"
    )
    
    val textColor by animateColorAsState(
        targetValue = if (selected) GlassPrimary else glassTheme.textTertiary,
        label = "nav_text_color"
    )
    
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) {
            GlassPrimary.copy(alpha = 0.15f)
        } else {
            Color.Transparent
        },
        label = "nav_bg_color"
    )
    
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .then(
                if (selected) {
                    Modifier.border(
                        width = 0.5.dp,
                        color = GlassPrimary.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(16.dp)
                    )
                } else Modifier
            )
            .clickable(
                onClick = onClick,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = item.label,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
        
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = textColor
        )
    }
}

// MARK: - Preview
@Preview(showBackground = true, backgroundColor = 0xFF0A0E1A)
@Composable
private fun BottomNavBarDarkPreview() {
    PromptNoteTheme(darkTheme = true) {
        BottomNavBar(
            navController = rememberNavController()
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF0F4FF)
@Composable
private fun BottomNavBarLightPreview() {
    PromptNoteTheme(darkTheme = false) {
        BottomNavBar(
            navController = rememberNavController()
        )
    }
}
