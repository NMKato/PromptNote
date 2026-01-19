/**
 * build.gradle.kts (Project Level)
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Top-Level Build-Konfiguration für PromptNote
 */

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}
