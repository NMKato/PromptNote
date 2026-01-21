/**
 * AnimationConstants.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 20.01.26
 *
 * Beschreibung: Zentrale Konstanten fuer alle Animationen.
 * Alle Werte sind optimiert fuer 60fps Performance.
 */

package de.codequadrat.promptnote.ui.theme

// MARK: - Duration Constants

/**
 * Schnelle Animationen fuer Micro-Interactions
 * Beispiel: Button Press, Ripple
 */
const val ANIMATION_DURATION_FAST = 150

/**
 * Standard-Animationen fuer UI-Elemente
 * Beispiel: Card Scale, Fade
 */
const val ANIMATION_DURATION_MEDIUM = 300

/**
 * Langsame Animationen fuer Screen-Transitions
 * Beispiel: Navigation, Modal
 */
const val ANIMATION_DURATION_SLOW = 450

// MARK: - Scale Constants

/**
 * Scale-Wert bei Press-State
 * Subtil genug fuer professionelles Gefuehl
 */
const val SCALE_PRESSED = 0.96f

/**
 * Scale-Wert fuer Normal-State
 */
const val SCALE_NORMAL = 1f

/**
 * Scale-Wert fuer Emphasis (z.B. FAB Expand)
 */
const val SCALE_EMPHASIS = 1.1f

// MARK: - Rotation Constants

/**
 * FAB Rotation bei Expand (Plus zu X)
 */
const val FAB_ROTATION_EXPANDED = 45f

/**
 * FAB Rotation bei Collapsed
 */
const val FAB_ROTATION_COLLAPSED = 0f

// MARK: - Offset Constants

/**
 * Slide-Offset fuer Screen-Transitions (in Prozent)
 */
const val SLIDE_OFFSET_PERCENT = 0.1f

/**
 * Swipe-Threshold fuer Action-Trigger (in dp)
 */
const val SWIPE_THRESHOLD_DP = 100

// MARK: - Alpha Constants

/**
 * Alpha fuer Fade-In Start
 */
const val ALPHA_INVISIBLE = 0f

/**
 * Alpha fuer Fade-In End
 */
const val ALPHA_VISIBLE = 1f

/**
 * Alpha fuer Disabled-State
 */
const val ALPHA_DISABLED = 0.5f

// MARK: - Shimmer Constants

/**
 * Shimmer Animation Dauer
 */
const val SHIMMER_DURATION = 1200

/**
 * Shimmer Gradient Start Alpha
 */
const val SHIMMER_ALPHA_START = 0.2f

/**
 * Shimmer Gradient End Alpha
 */
const val SHIMMER_ALPHA_END = 0.6f
