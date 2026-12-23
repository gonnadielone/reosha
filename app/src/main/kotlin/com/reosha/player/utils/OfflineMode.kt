// offline mode state shared across playback, lyrics, and any installed catalog backend

package com.reosha.player.utils

import com.reosha.player.backend.CatalogBackend

object OfflineMode {
    @Volatile
    var isOn: Boolean = false
        private set

    fun set(on: Boolean) {
        isOn = on
        CatalogBackend.offline = on
    }
}
