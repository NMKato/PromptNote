/**
 * AnimationTokens.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Zusaetzliche Animation-Konstanten fuer konsistente
 * Animationen in der gesamten App. Alle Animationen sind auf
 * 60fps optimiert.
 * 
 * Hinweis: AnimationDuration befindet sich in Dimensions.kt
 */

package de.codequadrat.promptnote.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

// MARK: - Easing-Kurven

/**
 * Easing-Kurven nach Material Design 3 Guidelines.
 * Optimiert fuer natuerliche, fluessige Bewegungen.
 */
object AnimationEasing {
    /** Standard - fuer die meisten Animationen */
    val Standard: Easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    
    /** Decelerate - fuer eingehende Elemente */
    val Decelerate: Easing = CubicBezierEasing(0.0f, 0.0f, 0.0f, 1.0f)
    
    /** Accelerate - fuer ausgehende Elemente */
    val Accelerate: Easing = CubicBezierEasing(0.3f, 0.0f, 1.0f, 1.0f)
    
    /** Emphasized - fuer wichtige Animationen */
    val Emphasized: Easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    
    /** EmphasizedDecelerate - fuer eingehende wichtige Elemente */
    val EmphasizedDecelerate: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    
    /** EmphasizedAccelerate - fuer ausgehende wichtige Elemente */
    val EmphasizedAccelerate: Easing = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
}

// MARK: - Scale-Werte

/**
 * Scale-Werte fuer Press-Feedback und Hover-Effekte.
 */
object AnimationScale {
    /** Leichtes Druecken - fuer Cards */
    const val PRESSED = 0.97f
    
    /** Normaler Zustand */
    const val NORMAL = 1.0f
    
    /** Leichte Vergroesserung - fuer Hover */
    const val HOVER = 1.02f
    
    /** FAB gedrueckt */
    const val FAB_PRESSED = 0.92f
}

// MARK: - Rotation-Werte

/**
 * Rotations-Werte fuer FAB und Icons.
 */
object AnimationRotation {
    /** FAB geschlossen */
    const val FAB_CLOSED = 0f
    
    /** FAB geoeffnet (Plus wird zu X) */
    const val FAB_OPEN = 45f
    
    /** Volle Rotation */
    const val FULL = 360f
}

// MARK: - Offset-Werte

/**
 * Offset-Werte fuer Slide-Animationen.
 */
object AnimationOffset {
    /** Slide von rechts */
    const val SLIDE_IN_RIGHT = 100
    
    /** Slide von unten */
    const val SLIDE_IN_BOTTOM = 50
    
    /** Swipe-Threshold fuer Actions */
    const val SWIPE_THRESHOLD = 150
}

// MARK: - Alpha-Werte

/**
 * Alpha-Werte fuer Fade-Animationen.
 */
object AnimationAlpha {
    /** Vollstaendig sichtbar */
    const val VISIBLE = 1f
    
    /** Halb transparent */
    const val SEMI_TRANSPARENT = 0.5f
    
    /** Unsichtbar */
    const val INVISIBLE = 0f
    
    /** Disabled State */
    const val DISABLED = 0.38f
}
