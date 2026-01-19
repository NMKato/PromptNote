/**
 * Shape.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Shape-Definitionen für PromptNote.
 */

package de.codequadrat.promptnote.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// MARK: - Shape Constants
object ShapeDefaults {
    val extraSmall = 4.dp
    val small = 8.dp
    val medium = 12.dp
    val large = 16.dp
    val extraLarge = 20.dp
    val extraLarge2 = 24.dp
    val fab = 28.dp
    val circular = 50
}

// MARK: - Material 3 Shapes
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(ShapeDefaults.extraSmall),
    small = RoundedCornerShape(ShapeDefaults.small),
    medium = RoundedCornerShape(ShapeDefaults.medium),
    large = RoundedCornerShape(ShapeDefaults.large),
    extraLarge = RoundedCornerShape(ShapeDefaults.extraLarge2)
)

// MARK: - Custom Shapes
object PromptNoteShapes {
    val glassCard = RoundedCornerShape(ShapeDefaults.large)
    val noteCard = RoundedCornerShape(ShapeDefaults.medium)
    val moodChip = RoundedCornerShape(ShapeDefaults.small)
    val tagChip = RoundedCornerShape(percent = ShapeDefaults.circular)
    val fab = RoundedCornerShape(ShapeDefaults.fab)
    val bottomSheet = RoundedCornerShape(
        topStart = ShapeDefaults.extraLarge2,
        topEnd = ShapeDefaults.extraLarge2,
        bottomStart = 0.dp,
        bottomEnd = 0.dp
    )
    val searchBar = RoundedCornerShape(percent = ShapeDefaults.circular)
    val button = RoundedCornerShape(ShapeDefaults.medium)
    val textField = RoundedCornerShape(ShapeDefaults.medium)
}
