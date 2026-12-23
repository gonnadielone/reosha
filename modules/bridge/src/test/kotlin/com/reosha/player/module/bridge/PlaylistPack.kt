package com.reosha.player.module.bridge

import com.reosha.player.module.LibExpose
import com.reosha.player.module.MochyModule
import com.reosha.player.module.ModuleFeature
import com.reosha.player.module.ModuleHost
import com.reosha.player.module.ModuleInfo

class PlaylistPack : MochyModule, LibExpose.Provider {
    override val info = ModuleInfo("example", "Example", "1.0", "Playlist bridge test")
    override val adds = emptySet<ModuleFeature>()
    private lateinit var host: ModuleHost

    override fun attach(host: ModuleHost) {
        this.host = host
    }

    override fun onAppStart() {
        host.log((host as LibExpose.Host).playlists("list"))
    }
}
