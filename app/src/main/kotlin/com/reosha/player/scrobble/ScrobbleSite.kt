package com.reosha.player.scrobble

import androidx.datastore.preferences.core.Preferences
import com.reosha.player.BuildConfig
import com.reosha.player.constants.EnableLastFMScrobblingKey
import com.reosha.player.constants.EnableLibreFmScrobblingKey
import com.reosha.player.constants.EnableListenBrainzScrobblingKey
import com.reosha.player.constants.LastFMSessionKey
import com.reosha.player.constants.LastFMUsernameKey
import com.reosha.player.constants.LibreFmSessionKey
import com.reosha.player.constants.LibreFmUsernameKey
import com.reosha.player.constants.ListenBrainzTokenKey
import com.reosha.player.constants.ListenBrainzUsernameKey
import com.music.lastfm.Audioscrobbler

// the services reosha scrobbles to, each carrying its settings keys, profile links and api client
enum class ScrobbleSite(
    val label: String,
    val sessionKey: Preferences.Key<String>,
    val usernameKey: Preferences.Key<String>,
    val enabledKey: Preferences.Key<Boolean>,
    val authMode: ScrobbleAuthMode,
    private val profilePage: String,
    val signUpUrl: String,
    val tokenUrl: String?,
    val backend: ScrobbleBackend,
) {
    LASTFM(
        label = "Last.fm",
        sessionKey = LastFMSessionKey,
        usernameKey = LastFMUsernameKey,
        enabledKey = EnableLastFMScrobblingKey,
        authMode = ScrobbleAuthMode.PASSWORD,
        profilePage = "https://www.last.fm/user/",
        signUpUrl = "https://www.last.fm/join",
        tokenUrl = null,
        backend = AudioscrobblerBackend(
            Audioscrobbler(
                apiRoot = "https://ws.audioscrobbler.com/2.0/",
                apiKey = BuildConfig.LASTFM_API_KEY,
                secret = BuildConfig.LASTFM_SECRET,
            ),
        ),
    ),
    LIBREFM(
        label = "Libre.fm",
        sessionKey = LibreFmSessionKey,
        usernameKey = LibreFmUsernameKey,
        enabledKey = EnableLibreFmScrobblingKey,
        authMode = ScrobbleAuthMode.PASSWORD,
        profilePage = "https://libre.fm/user/",
        signUpUrl = "https://libre.fm/register.php",
        tokenUrl = null,
        backend = AudioscrobblerBackend(
            Audioscrobbler(
                apiRoot = "https://libre.fm/2.0/",
                apiKey = BuildConfig.LIBREFM_API_KEY,
                secret = BuildConfig.LIBREFM_SECRET,
                signsInWithToken = true,
            ),
        ),
    ),
    LISTENBRAINZ(
        label = "ListenBrainz",
        sessionKey = ListenBrainzTokenKey,
        usernameKey = ListenBrainzUsernameKey,
        enabledKey = EnableListenBrainzScrobblingKey,
        authMode = ScrobbleAuthMode.TOKEN,
        profilePage = "https://listenbrainz.org/user/",
        signUpUrl = "https://listenbrainz.org/login/",
        tokenUrl = "https://listenbrainz.org/settings/",
        backend = ListenBrainzClient(),
    );

    fun profileUrl(username: String) = profilePage + username
}
