// the single launcher icon Reosha ships. The original Reosha's switchable activity-alias icons are
// gone; AppIcon only remains so the launch intro can draw the mark it flies into Home's logo.

package com.reosha.player.utils

import android.content.Intent
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import com.reosha.player.R

/** the icon in use; kept as a type so LaunchIntro's state can carry it */
class AppIcon private constructor(
    /** what's saved for the icon in use, so it must never change */
    val name: String,
    @DrawableRes val foreground: Int,
    @ColorRes val background: Int?,
) {
    companion object {
        val Default = AppIcon("Default", R.drawable.ic_launcher_mark, R.color.ic_launcher_background)
    }
}

object AppIcons {
    /** the icon a launch came from; with no aliases left a launch always starts from the default */
    fun launchedFrom(intent: Intent?): AppIcon? = null
}
