// NetEaseLyricsProvider.kt

package com.reosha.player.lyrics

import android.content.Context
import com.music.directlyrics.NetEase
import com.reosha.player.constants.EnableNetEaseKey
import com.reosha.player.utils.dataStore
import com.reosha.player.utils.get

object NetEaseLyricsProvider : LyricsProvider {
    override val name = "NetEase"
    override fun isEnabled(context: Context): Boolean = context.dataStore[EnableNetEaseKey] ?: true

    override suspend fun getLyrics(
        id: String,
        title: String,
        artist: String,
        duration: Int,
        album: String?,
    ): Result<String> = NetEase.getLyrics(title, artist, duration)
}
