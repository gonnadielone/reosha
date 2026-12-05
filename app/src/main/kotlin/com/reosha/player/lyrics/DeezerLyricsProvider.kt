// DeezerLyricsProvider.kt

package com.reosha.player.lyrics

import android.content.Context
import com.music.directlyrics.Deezer
import com.reosha.player.constants.EnableDeezerKey
import com.reosha.player.utils.dataStore
import com.reosha.player.utils.get

object DeezerLyricsProvider : LyricsProvider {
    override val name = "Deezer"
    override fun isEnabled(context: Context): Boolean = context.dataStore[EnableDeezerKey] ?: true

    override suspend fun getLyrics(
        id: String,
        title: String,
        artist: String,
        duration: Int,
        album: String?,
    ): Result<String> = Deezer.getLyrics(title, artist, duration)
}
