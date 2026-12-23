// where the app manager lives, and a way in that opens it on one slot's node

package com.reosha.player.ui.screens.settings.appmanager

import com.reosha.player.modules.graph.Slot

const val AppManagerRoute = "app_manager"
const val AppManagerRoutePattern = "$AppManagerRoute?focus={focus}"

fun appManagerRoute(focus: Slot? = null): String = if (focus == null) AppManagerRoute else "$AppManagerRoute?focus=${focus.wire}"
