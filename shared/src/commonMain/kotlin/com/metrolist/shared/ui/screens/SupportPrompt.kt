/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.screens

import androidx.compose.runtime.Composable
import com.metrolist.shared.settings.Settings
import kotlin.random.Random

private val SupportPromptLaunchRange = 8..20

internal object SupportPromptSchedule {
    private var dueThisLaunch: Boolean? = null

    /** Counts one app launch per process and reports whether the prompt is due. */
    fun claimLaunch(settings: Settings = Settings.shared): Boolean =
        !settings.supportPromptDismissed && (dueThisLaunch ?: isDue(settings).also { dueThisLaunch = it })

    fun dismissForLaunch() {
        dueThisLaunch = false
    }

    internal fun isDue(
        settings: Settings,
        random: Random = Random.Default,
    ): Boolean {
        if (settings.supportPromptDismissed) return false
        if (settings.supportPromptLaunchThreshold !in SupportPromptLaunchRange) {
            settings.supportPromptLaunchThreshold = SupportPromptLaunchRange.random(random)
        }
        val launches = settings.supportPromptLaunches + 1
        if (launches < settings.supportPromptLaunchThreshold) {
            settings.supportPromptLaunches = launches
            return false
        }
        // Dismissing without the button waits another random stretch of launches.
        settings.supportPromptLaunches = 0
        settings.supportPromptLaunchThreshold = SupportPromptLaunchRange.random(random)
        return true
    }
}

// Keep the shared entry point compatible with existing platform hosts.
@Composable
fun SupportPrompt() = Unit
